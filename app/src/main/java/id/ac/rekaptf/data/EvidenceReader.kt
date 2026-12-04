package id.ac.rekaptf.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import androidx.annotation.StringRes
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import id.ac.rekaptf.BuildConfig
import id.ac.rekaptf.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

internal class EvidenceError(@StringRes val text: Int) : IOException()

internal class EvidenceReader(context: Context) {
    private val resolver = context.applicationContext.contentResolver

    suspend fun preview(uri: Uri): Bitmap = withContext(Dispatchers.IO) {
        decode(uri, maxSide = 1400, maxPixels = 1_500_000L)
    }

    suspend fun extract(uri: Uri, repository: RekapRepository): Income {
        var rawText = ""
        val recognised = try {
            withContext(Dispatchers.IO) {
                val bounds = imageBounds(uri)
                val sample = sampleSize(bounds, maxSide = 4096, maxPixels = 2_500_000L)
                val detailedSample = sampleSize(bounds, maxSide = 8192, maxPixels = 5_000_000L)
                var firstPass: LocalText? = null
                try {
                    firstPass = extractText(uri, sample)
                    rawText = firstPass.raw
                } catch (error: EvidenceTextError) {
                    if (sample == detailedSample) throw error
                }
                if (firstPass != null && (sample == detailedSample || keyFieldCount(firstPass.relevant) == 2)) {
                    firstPass
                } else {
                    try {
                        val detailed = extractText(uri, detailedSample)
                        rawText = detailed.raw
                        if (firstPass == null || keyFieldCount(detailed.relevant) > keyFieldCount(firstPass.relevant)) detailed else firstPass
                    } catch (error: EvidenceTextError) {
                        firstPass ?: throw error
                    } catch (error: EvidenceError) {
                        firstPass ?: throw error
                    }
                }
            }
        } catch (error: EvidenceTextError) {
            rawText = error.raw ?: rawText
            val kind = if (error.unsupported) null else classifySupportedEvidence(rawText)
            when {
                kind == null -> throw EvidenceError(
                    if (error.unsupported) R.string.evidence_unsupported_error else R.string.evidence_ocr_error,
                )
                hasMappedEvidenceFields(rawText) -> LocalText(rawText, canonicalMappedEvidenceText(rawText), kind)
                else -> {
                    val image = withContext(Dispatchers.IO) { originalImage(uri) }
                    return repository.extractEvidence(image.bytes, image.mimeType)
                }
            }
        }
        var fields = parseEvidenceFields(recognised.relevant)
        if (!fields.complete) {
            fields = try {
                withContext(Dispatchers.IO) { fillMissingFields(uri, fields, repository, recognised.kind) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: SessionExpired) {
                throw error
            } catch (_: Exception) {
                fields
            }
        }
        if (fields.complete || fields.hasPrimaryField) return repository.extractStructured(fields)
        throw EvidenceError(R.string.evidence_ocr_error)
    }

    private fun keyFieldCount(text: String): Int = text.lineSequence().count {
        it.startsWith("Nominal: ") || it.startsWith("Total Bayar: ") || it.startsWith("Tanggal: ")
    }

    private suspend fun extractText(uri: Uri, sample: Int): LocalText {
        val raw = recognize(decode(uri, sample)).text
        val relevant = try {
            withContext(Dispatchers.Default) {
                relevantEvidenceText(raw) { markers ->
                    if (BuildConfig.DEBUG) Log.d(EvidenceTag, "penanda bukti " + markers.describe())
                }
            }
        } catch (error: EvidenceTextError) {
            throw EvidenceTextError(error.unsupported, raw)
        }
        val kind = classifySupportedEvidence(raw) ?: throw EvidenceTextError(unsupported = false, raw = raw)
        return LocalText(raw, relevant, kind)
    }

    private data class LocalText(
        val raw: String,
        val relevant: String,
        val kind: SupportedEvidenceKind,
    )

    private suspend fun fillMissingFields(
        uri: Uri,
        fields: EvidenceFields,
        repository: RekapRepository,
        kind: SupportedEvidenceKind,
    ): EvidenceFields {
        val bitmap = decode(uri, maxSide = 4096, maxPixels = 2_500_000L)
        val text = try {
            recognize(bitmap)
        } catch (error: CancellationException) {
            throw error
        } catch (error: SessionExpired) {
            throw error
        } catch (_: Exception) {
            return fields
        } finally {
            bitmap.recycle()
        }
        var resolved = fields
        if (resolved.amount == null) {
            val value = recoverField(uri, text, repository, "amount", kind)
            if (value is Number && value.toLong() > 0) resolved = resolved.copy(amount = value.toLong())
        }
        if (resolved.paidOn.isEmpty()) {
            val value = recoverField(uri, text, repository, "paidOn", kind)
            if (value is String) normalizeEvidenceDate(value)?.let { resolved = resolved.copy(paidOn = it) }
        }
        return resolved
    }

    private suspend fun recoverField(
        uri: Uri,
        text: Text,
        repository: RekapRepository,
        field: String,
        kind: SupportedEvidenceKind,
    ): Any? {
        return try {
            val crop = cropField(uri, text, field) ?: return null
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
        val context = if (kind == SupportedEvidenceKind.STORE_RECEIPT) {
            "Struk belanja"
        } else {
            "Bukti transfer Livin’"
        }
        return repository.extractField(crop, "image/png", field, context).opt(field)
    }

    private fun cropField(uri: Uri, text: Text, field: String): ByteArray? {
        val image = decode(uri, maxSide = 4096, maxPixels = 2_500_000L)
        try {
            val labels = if (field == "amount") {
                Regex("""(?i)\b(?:nominal(?:\s+transfer)?|jumlah(?:\s+(?:transfer|bayar))?|grand\s+total|total\s+(?:bayar|pembayaran|belanja|transfer|transaksi))\b""")
            } else {
                Regex("""(?i)\b(?:tanggal|waktu)\b""")
            }
            val matches = mutableListOf<Rect>()
            val plainTotals = mutableListOf<Rect>()
            for (block in text.textBlocks) for ((index, line) in block.lines.withIndex()) {
                val explicit = labels.containsMatchIn(line.text)
                val plainTotal = field == "amount" && Regex("""(?i)^\s*total\s*[:\-]?\s*$""").matches(line.text)
                if (!explicit && !plainTotal) continue
                val box = Rect(line.boundingBox ?: continue)
                block.lines.getOrNull(index + 1)?.boundingBox?.let { box.union(it) }
                if (explicit) matches += box else plainTotals += box
            }
            // Several candidate fields are ambiguous. Never merge distant regions
            // into a large upload; let the user correct or reselect the evidence.
            val candidates = if (matches.isEmpty()) plainTotals else matches
            if (candidates.size != 1) return null
            val area = candidates.single()
            area.inset(-8, -8)
            area.intersect(0, 0, image.width, image.height)
            if (area.width() < 15 || area.height() < 15) return null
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

    private fun originalImage(uri: Uri): EvidenceUpload {
        val bytes = try {
            resolver.openInputStream(uri)?.use { it.readAtMost(4 * 1024 * 1024) }
                ?: throw EvidenceError(R.string.evidence_read_error)
        } catch (_: FileLimitExceeded) {
            throw EvidenceError(R.string.evidence_size_error)
        } catch (_: IOException) {
            throw EvidenceError(R.string.evidence_read_error)
        } catch (_: SecurityException) {
            throw EvidenceError(R.string.evidence_read_error)
        }
        val format = when {
            bytes.startsWith(JpegSignature) -> "image/jpeg"
            bytes.startsWith(PngSignature) -> "image/png"
            else -> throw EvidenceError(R.string.evidence_format_error)
        }
        return EvidenceUpload(bytes, format)
    }

    private fun ByteArray.startsWith(signature: ByteArray): Boolean =
        size >= signature.size && signature.indices.all { this[it] == signature[it] }

    private suspend fun recognize(image: Bitmap): Text = suspendCancellableCoroutine { continuation ->
        if (!continuation.isActive) {
            image.recycle()
            return@suspendCancellableCoroutine
        }
        val recognizer = try {
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        } catch (_: Exception) {
            image.recycle()
            continuation.resumeWith(Result.failure(EvidenceError(R.string.evidence_ocr_error)))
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
                        Result.failure(EvidenceError(R.string.evidence_ocr_error))
                    }
                    continuation.resumeWith(result)
                }
            }
        } catch (_: Exception) {
            recognizer.close()
            image.recycle()
            if (continuation.isActive) {
                continuation.resumeWith(Result.failure(EvidenceError(R.string.evidence_ocr_error)))
            }
        }
    }

    private companion object {
        const val EvidenceTag = "RekapTF-Evidence"

        val JpegSignature = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())
        val PngSignature = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    }
}
