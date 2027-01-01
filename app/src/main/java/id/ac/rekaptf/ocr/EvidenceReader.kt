package id.ac.rekaptf.ocr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import androidx.annotation.StringRes
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.Income
import id.ac.rekaptf.modeldata.matches
import id.ac.rekaptf.repository.RekapRepository
import id.ac.rekaptf.repository.SessionExpired
import id.ac.rekaptf.service.EvidenceUpload
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

internal class EvidenceError(@StringRes val text: Int, val knownKind: SupportedEvidenceKind? = null) : IOException()

internal class EvidenceReader(context: Context) {
    private val resolver = context.applicationContext.contentResolver
    private val lowMemory = context.getSystemService(android.app.ActivityManager::class.java).let {
        it.isLowRamDevice || it.memoryClass <= 192
    }

    suspend fun preview(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        decode(uri, maxSide = 1200, maxPixels = if (lowMemory) 650_000L else 1_200_000L)
    }

    suspend fun extract(uri: Uri, repository: RekapRepository): Income {
        val recognised = readLocal(uri) ?: throw EvidenceError(R.string.evidence_no_text)
        val fields = recognised.fields
        if (fields.complete) return repository.extractStructured(fields)
        if (!fields.hasPrimaryField) {
            throw EvidenceError(R.string.evidence_ai_required, recognised.kind)
        }
        val resolved = withContext(Dispatchers.IO) {
            fillMissingFields(uri, fields, repository, recognised.kind, recognised.text, recognised.sample)
        }
        if (resolved.hasPrimaryField) return repository.extractStructured(resolved)
        throw EvidenceError(R.string.evidence_ai_required, recognised.kind)
    }

    private suspend fun readLocal(uri: Uri): LocalText? {
        return withContext(Dispatchers.IO) {
            val bounds = imageBounds(uri)
            if (bounds.outMimeType !in setOf("image/jpeg", "image/png")) throw EvidenceError(R.string.evidence_format_error)
            val sample = sampleSize(bounds, 3072, if (lowMemory) 1_400_000L else 2_500_000L)
            val first = scan(uri, sample)
            val detail = if (lowMemory) sample else sampleSize(bounds, 4096, 3_500_000L)
            if (first?.fields?.complete == true || sample == detail) first else {
                val second = try {
                    scan(uri, detail)
                } catch (error: EvidenceError) {
                    if (first == null || error.text == R.string.evidence_unsupported_error) throw error
                    first
                }
                when {
                    second == null -> first
                    first == null -> second
                    first.kind != second.kind -> if (first.fields.hasPrimaryField) first else second
                    else -> combineScans(first, second)
                }
            }
        }
    }

    // Called only after the user approves a full-image upload.
    suspend fun extractImage(uri: Uri, repository: RekapRepository): Income {
        val upload = withContext(Dispatchers.IO) {
            val bounds = imageBounds(uri)
            if (bounds.outMimeType !in setOf("image/jpeg", "image/png")) throw EvidenceError(R.string.evidence_format_error)
            val sample = sampleSize(bounds, 1920, if (lowMemory) 1_200_000L else 2_000_000L)
            val bitmap = decode(uri, sample)
            try {
                if (minOf(bitmap.width, bitmap.height) < 15) throw EvidenceError(R.string.evidence_size_error)
                val output = ByteArrayOutputStream()
                if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 88, output)) throw EvidenceError(R.string.evidence_read_error)
                if (output.size() > 4 * 1024 * 1024) throw EvidenceError(R.string.evidence_size_error)
                EvidenceUpload(output.toByteArray(), "image/jpeg")
            } finally {
                bitmap.recycle()
            }
        }
        return repository.extractEvidence(upload.bytes, upload.mimeType)
    }

    private data class LocalText(
        val text: Text,
        val sample: Int,
        val fields: EvidenceFields,
        val kind: SupportedEvidenceKind,
    )

    private fun combineScans(first: LocalText, detail: LocalText): LocalText {
        val merged = first.fields.fillFromDetail(detail.fields)
        if (first.kind != SupportedEvidenceKind.LIVIN_TRANSFER) return detail.copy(fields = merged)

        // A scan that missed the fee row may have mistaken the gross total for the principal.
        val firstHasPrincipal = first.text.text.lineSequence().any(::isPrincipalRow)
        val source = when {
            firstHasPrincipal && first.fields.amount != null -> first
            detail.text.text.lineSequence().any(::isPrincipalRow) -> detail
            firstHasPrincipal -> first
            kindHasFeeWithoutPrincipal(detail.text.text) -> detail
            kindHasFeeWithoutPrincipal(first.text.text) -> first
            else -> return detail.copy(fields = merged)
        }
        return source.copy(fields = merged.copy(amount = source.fields.amount))
    }

    private suspend fun scan(uri: Uri, sample: Int): LocalText? {
        val result = recognize(decode(uri, sample))
        val raw = result.text.take(32_768)
        if (needsEvidenceChoice(raw)) return null
        val kind = classifySupportedEvidence(raw) ?: run {
            if (isClearlyUnsupportedEvidence(raw)) throw EvidenceError(R.string.evidence_unsupported_error)
            return null
        }
        val relevant = try {
            relevantEvidenceText(amountRows(result, kind))
        } catch (error: EvidenceTextError) {
            if (error.unsupported) return null
            ""
        }
        return LocalText(result, sample, parseEvidenceFields(relevant), kind)
    }

    private fun amountRows(text: Text, kind: SupportedEvidenceKind): String {
        val receipt = kind == SupportedEvidenceKind.STORE_RECEIPT
        val lines = text.textBlocks.flatMap { it.lines }
        val amounts = lines.filter {
            val value = it.text.trim()
            if (receipt) isReceiptAmountValue(value) else transferCurrencyValue(value) != null
        }
        if (amounts.isEmpty()) return text.text.take(32_768)
        val paired = mutableMapOf<Text.Line, Text.Line>()
        for (label in lines) {
            val name = if (receipt) normalizeReceiptRow(label.text) else label.text.trim()
            val eligible = if (receipt) isReceiptAmountLabel(name) else isTransferAmountRowLabel(name)
            if (!eligible) continue
            val box = label.boundingBox ?: continue
            val value = amounts.singleOrNull { amount ->
                val other = amount.boundingBox ?: return@singleOrNull false
                other.left >= box.right &&
                    minOf(box.bottom, other.bottom) - maxOf(box.top, other.top) >=
                    maxOf(1, minOf(box.height(), other.height()) / 2)
            } ?: continue
            paired[label] = value
        }
        if (paired.isEmpty()) return text.text.take(32_768)
        val unique = paired.values.groupingBy { it }.eachCount()
        return lines.mapNotNull { line ->
            val value = paired[line]
            when {
                value != null && unique[value] == 1 -> "${line.text} ${value.text}"
                unique[line] == 1 -> null
                else -> line.text
            }
        }.joinToString("\n").take(32_768)
    }

    private suspend fun fillMissingFields(
        uri: Uri,
        fields: EvidenceFields,
        repository: RekapRepository,
        kind: SupportedEvidenceKind,
        text: Text,
        sample: Int,
    ): EvidenceFields {
        var resolved = fields
        if (resolved.amount == null) {
            val value = recoverField(uri, sample, text, repository, "amount", kind)
            if (value is Number && value.toLong() > 0) resolved = resolved.copy(amount = value.toLong())
        }
        if (resolved.paidOn.isEmpty()) {
            val value = recoverField(uri, sample, text, repository, "paidOn", kind)
            if (value is String) normalizeEvidenceDate(value)?.let { resolved = resolved.copy(paidOn = it) }
        }
        return resolved
    }

    private suspend fun recoverField(
        uri: Uri,
        sample: Int,
        text: Text,
        repository: RekapRepository,
        field: String,
        kind: SupportedEvidenceKind,
    ): Any? {
        return try {
            val crop = cropField(uri, sample, text, field, kind) ?: return null
            repositoryField(repository, crop, field, kind)
        } catch (error: CancellationException) {
            throw error
        } catch (error: SessionExpired) {
            throw error
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun repositoryField(
        repository: RekapRepository,
        crop: ByteArray,
        field: String,
        kind: SupportedEvidenceKind,
    ): Any? {
        val context = when (kind) {
            SupportedEvidenceKind.STORE_RECEIPT -> "Struk belanja"
            SupportedEvidenceKind.LIVIN_TRANSFER -> "Bukti transfer Livin’"
            SupportedEvidenceKind.LIVIN_QRIS -> "Pembayaran QRIS Livin’ berhasil"
        }
        val response = repository.extractField(crop, "image/png", field, context)
        return recoveredValue(field, response.optString("field"), response.opt("value"))
    }

    private fun cropField(uri: Uri, sample: Int, text: Text, field: String, kind: SupportedEvidenceKind): ByteArray? {
        val principalOnly = kind == SupportedEvidenceKind.LIVIN_TRANSFER && field == "amount" &&
            text.textBlocks.any { block -> block.lines.any { isPrincipalRow(it.text) } }
        val labels = if (field == "amount") {
            Regex("""(?i)\b(?:nominal(?:\s+transfer)?|jumlah(?:\s+(?:transfer|bayar))?|grand\s+total|total\s+(?:bayar|pembayaran|belanja|transfer|transaksi))\b""")
        } else {
            Regex("""(?i)\b(?:tanggal|waktu)\b""")
        }
        val plainTotalPattern = Regex("""(?i)^\s*total\s*[:\-]?\s*$""")
        val matches = mutableListOf<Rect>()
        val plainTotals = mutableListOf<Rect>()
        for (block in text.textBlocks) for ((index, line) in block.lines.withIndex()) {
            if (principalOnly && !isPrincipalRow(line.text)) continue
            val explicit = labels.containsMatchIn(line.text)
            val plainTotal = field == "amount" && plainTotalPattern.matches(line.text)
            if (!explicit && !plainTotal) continue
            val box = Rect(line.boundingBox ?: continue)
            // OCR often separates the right-aligned amount from its label.
            val pad = box.height().coerceAtLeast(8)
            if (!principalOnly && line.text.none(Char::isDigit)) {
                block.lines.getOrNull(index + 1)?.boundingBox?.takeIf { it.top - box.bottom < pad }
                    ?.let { box.union(it) }
            }
            if (explicit) matches += box else plainTotals += box
        }
        // Several candidate fields are ambiguous. Never merge distant regions
        // into a large upload; let the user correct or reselect the evidence.
        val candidates = if (matches.isEmpty()) plainTotals else matches
        if (candidates.size != 1) return null
        if (field == "amount" && kindHasFeeWithoutPrincipal(text.text)) return null
        val area = candidates.single()
        val image = decode(uri, sample)
        try {
            area.right = image.width
            area.inset(-8, -8)
            if (!area.intersect(0, 0, image.width, image.height)) return null
            if (area.width() < 15 || area.height() < 15 || area.height() > image.height / 3) return null
            val crop = Bitmap.createBitmap(image, area.left, area.top, area.width(), area.height())
            return try {
                ByteArrayOutputStream().use { output ->
                    if (!crop.compress(Bitmap.CompressFormat.PNG, 100, output)) throw EvidenceError(R.string.evidence_read_error)
                    output.toByteArray().takeIf { it.size <= 4 * 1024 * 1024 }
                }
            } finally {
                if (crop !== image) crop.recycle()
            }
        } finally {
            image.recycle()
        }
    }

    private fun imageBounds(uri: Uri): BitmapFactory.Options {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        } catch (_: IOException) {
            throw EvidenceError(R.string.evidence_read_error)
        } catch (_: SecurityException) {
            throw EvidenceError(R.string.evidence_read_error)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw EvidenceError(R.string.evidence_read_error)
        return bounds
    }

    private fun sampleSize(bounds: BitmapFactory.Options, maxSide: Int, maxPixels: Long): Int {
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight).toLong() > maxSide.toLong() * sample ||
            bounds.outWidth.toLong() * bounds.outHeight > maxPixels * sample * sample
        ) {
            sample *= 2
        }
        return sample
    }

    private fun decode(uri: Uri, maxSide: Int, maxPixels: Long): Bitmap =
        decode(uri, sampleSize(imageBounds(uri), maxSide, maxPixels))

    private fun decode(uri: Uri, sample: Int): Bitmap = try {
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw EvidenceError(R.string.evidence_read_error)
        val matrix = orientation(uri)
        if (matrix.isIdentity) {
            decoded
        } else {
            try {
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } catch (error: IllegalArgumentException) {
                decoded.recycle()
                throw EvidenceError(R.string.evidence_read_error)
            }
        }
    } catch (error: EvidenceError) {
        throw error
    } catch (_: IOException) {
        throw EvidenceError(R.string.evidence_read_error)
    } catch (_: SecurityException) {
        throw EvidenceError(R.string.evidence_read_error)
    }

    private fun orientation(uri: Uri): Matrix {
        val value = try {
            resolver.openInputStream(uri)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            }
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
        return Matrix().apply {
            when (value) {
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> setScale(-1f, 1f)
                ExifInterface.ORIENTATION_ROTATE_180 -> setRotate(180f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> setScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    setRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_90 -> setRotate(90f)
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    setRotate(270f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_ROTATE_270 -> setRotate(270f)
            }
        }
    }

    private suspend fun recognize(image: Bitmap): Text = suspendCancellableCoroutine { continuation ->
        if (!continuation.isActive) {
            image.recycle()
            return@suspendCancellableCoroutine
        }
        val recognizer = try {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        } catch (_: Exception) {
            image.recycle()
            continuation.resumeWith(Result.failure(EvidenceError(R.string.evidence_ai_required)))
            return@suspendCancellableCoroutine
        }
        try {
            recognizer.process(InputImage.fromBitmap(image, 0)).addOnCompleteListener { task ->
                recognizer.close()
                image.recycle()
                if (continuation.isActive) {
                    val result = if (task.isSuccessful) {
                        Result.success(task.result)
                    } else {
                        Result.failure(EvidenceError(R.string.evidence_ai_required))
                    }
                    continuation.resumeWith(result)
                }
            }
        } catch (_: Exception) {
            recognizer.close()
            image.recycle()
            if (continuation.isActive) {
                continuation.resumeWith(Result.failure(EvidenceError(R.string.evidence_ai_required)))
            }
        }
    }


}
