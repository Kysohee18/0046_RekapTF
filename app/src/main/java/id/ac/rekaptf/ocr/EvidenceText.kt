package id.ac.rekaptf.ocr

import id.ac.rekaptf.modeldata.matches
import java.time.LocalDate
import java.util.Locale

internal class EvidenceTextError(val unsupported: Boolean, val raw: String? = null) : IllegalArgumentException()

/**
 * Penanda format yang ditemukan pada satu pemindaian. Isinya hanya boolean agar
 * log diagnostik tidak memuat teks OCR, nominal, rekening, referensi, atau gambar.
 */
internal data class EvidenceMarkers(
    val brand: Boolean,
    val success: Boolean,
    val transferLabel: Boolean,
    val qrBayar: Boolean,
    val pembayaranQr: Boolean,
    val referensiQris: Boolean,
    val transferRupiahTitle: Boolean,
) {
    fun describe(): String =
        "merek=$brand berhasil=$success labelTransfer=$transferLabel qrBayar=$qrBayar " +
            "pembayaranQr=$pembayaranQr referensiQris=$referensiQris " +
            "judulTransferRupiah=$transferRupiahTitle"
}

private val successPattern = Regex("""\b(?:transfer(?:\s+bi[- ]fast)?\s+(?:berhasil|sukses|successful)|successful\s+transfer)\b""")
private val transactionSuccessPattern = Regex("""\btransaksi\s+berhasil\b""")
private val transferDetailPattern = Regex("""(?im)^[ \t]*(?:nominal|jumlah|total|jenis|metode)[ \t]+transfer\b""")
private val transferRupiah = Regex("""^transfer\s+rupiah\b""")
private val brandTail = Regex("""\bby\s+mandiri\b""")
private val failurePattern = Regex(
    """(?m)^[^\S\r\n]*(?:(?:status(?:[ \t]+(?:transfer|transaksi|pembayaran))?[ \t]*[:=\-]?[ \t]*|(?:transfer|transaksi|pembayaran)[ \t]+))?(?:(?:tidak|belum|not)[ \t]+(?:berhasil|sukses|successful)|gagal|failed|unsuccessful|tertunda|pending)[!.]?[ \t\r]*$""",
)
private val qrBayar = Regex("""\bq\s*r\s*(?:is\s*)?bayar\b""")
private val qrMetadata = Regex("""\b(?:merchant\s*pan|customer\s*pan|pengakuisisi|referensi\s*q\s*r\s*[i1l]\s*s)\b""")
private val pembayaranQr = Regex("""\bpembayaran\s+qr(?:is)?\b""")
private val referensiQris = Regex("""\breferensi\s+qris\b""")
private val currency = Regex("""(?:idr|rp)\.?\s*\d[\d.,]{0,24}""", RegexOption.IGNORE_CASE)
private val bareAmount = Regex("""\d[\d.,]{0,24}""")
private val principalLabel = Regex("""^(?:jumlah|nominal)(?: transfer)?(?:\s*[:\-]\s*|\s+|$)(.*)$""", RegexOption.IGNORE_CASE)
private val totalLabel = Regex("""^total(?: transfer| transaksi| pembayaran)?(?:\s*[:\-]\s*|\s+|$)(.*)$""", RegexOption.IGNORE_CASE)
private val feeOrBalanceLabel = Regex("""^(?:biaya|fee|saldo)\b""", RegexOption.IGNORE_CASE)
private val transferFeeLabel = Regex("""^(?:biaya|fee)\b(?!\s+transaksi\s+termasuk\b)""", RegexOption.IGNORE_CASE)
private val livinBillHeading = Regex("""^bayar$""")
private val datePattern = Regex("""\b(?:\d{4}[-/]\d{1,2}[-/]\d{1,2}|\d{1,2}[-/]\d{1,2}[-/]\d{4}|\d{1,2}\s+\p{L}{3,12}\s+\d{4})\b""", RegexOption.IGNORE_CASE)
private val dateLabel = Regex("""^(?:tanggal|tgl\.?|waktu)(?: transaksi| transfer)?(?:\s*[:\-]\s*|\s+|$)(.*)$""", RegexOption.IGNORE_CASE)
private val nonTransactionDate = Regex(
    """^(?:dicetak|(?:tanggal\s+)?(?:cetak|jatuh\s+tempo|kedaluwarsa|kadaluarsa)|berlaku\s+(?:sampai|hingga))\b""",
    RegexOption.IGNORE_CASE,
)
private val headerTime = Regex("""\b(?:wib|wita|wit)\b""", RegexOption.IGNORE_CASE)
private val payerLabel = Regex("""^(?:nama )?(?:pengirim|pembayar|dari|sumber\s+dana|rekening\s+sumber)\b\s*[:\-]?\s*(.*)$""", RegexOption.IGNORE_CASE)
private val referenceLabel = Regex("""^(?:(?:no\.?|nomor)\s+)?(?:referensi|ref)\b\.?\s*[:\-]?\s*(.*)$""", RegexOption.IGNORE_CASE)
private val inlineReference = Regex("""[•·|]\s*(?:no\.?|nomor)\s+(?:referensi|ref)\b\.?\s*[:\-]?\s*([A-Za-z0-9][A-Za-z0-9\-/.]{2,79})$""", RegexOption.IGNORE_CASE)
private val payerName = Regex("""[\p{L}][\p{L}\p{M} .’'\-]{0,119}""")
private val reference = Regex("""[A-Za-z0-9][A-Za-z0-9\-/.]{2,79}""")
private val storeReceiptTitle = Regex("""^(?:struk|nota|k[uw]itansi|receipt)\b""", RegexOption.IGNORE_CASE)
private val storeReceiptField = Regex("""^(kasir|total\s+[b38][ea]lan\s*ja|total\s+disc|harga\s+jual|non\s+tunai|total\s+ite[mnr]|subtotal|sub\s+total|ppn|tunai|kembali(?:an)?)\b""", RegexOption.IGNORE_CASE)
private val unpaidReceipt = Regex(
    """\b(?:belum\s+(?:dibayar|lunas)|menunggu\s+pembayaran|unpaid|payment\s+pending)\b""",
    RegexOption.IGNORE_CASE,
)
private val payableLabel = Regex(
    """^(?:grand\s+total|total\s+(?:bayar|pembayaran|belanja)|jumlah\s+bayar)\b[ \t:=\-]*(.*)$""",
    RegexOption.IGNORE_CASE,
)
private val storeTotalLabel = Regex("""^total\b[ \t:=\-]*(.*)$""", RegexOption.IGNORE_CASE)
private val receiptRupiah = Regex(
    """^(?:rp\.?|idr)?\s*(?:(\d+|\d{1,3}(?:[. ]\d{3})+)(?:,00)?|(\d{1,3}(?:,\d{3})+)(?:\.00)?|(\d+)\.00)$""",
    RegexOption.IGNORE_CASE,
)
private val relevantFieldLabel = Regex(
    """(?i)\b(?:nominal|jumlah(?:\s+transfer|\s+bayar)?|grand\s+total|total(?:\s+bayar|\s+pembayaran|\s+belanja|\s+transfer|\s+transaksi)?|tanggal(?:\s+transaksi|\s+transfer)?|waktu(?:\s+transaksi|\s+transfer)?)\b""",
)

private val ocrRupiah = Regex("""^(?:rp\.?|idr)\s*[0-9o][0-9o.,]{0,24}$""", RegexOption.IGNORE_CASE)

internal fun transferCurrencyValue(text: String): String? {
    if (!ocrRupiah.matches(text) || text.none(Char::isDigit)) return null
    return text.replace('O', '0').replace('o', '0').takeIf { parseWholeRupiah(it) != null }
}

private fun transferAmount(value: String): String? =
    receiptAmount(transferCurrencyValue(value) ?: value)

internal fun isPrincipalRow(text: String): Boolean = principalLabel.matches(text.trim())

internal fun isTransferAmountRowLabel(text: String): Boolean =
    principalLabel.matchEntire(text)?.groupValues?.get(1)?.isBlank() == true ||
        totalLabel.matchEntire(text)?.groupValues?.get(1)?.isBlank() == true ||
        (transferFeeLabel.containsMatchIn(text) && text.none(Char::isDigit))

private fun receiptAmount(value: String): String? =
    when {
        currency.matches(value) ->
            "Rp" + value.dropWhile { !it.isDigit() }
        bareAmount.matches(value) -> "Rp" + value
        else -> null
    }

private val shopTotal = Regex("""(?i)^t?otal\s+[b38][ea]lan\s*ja\b""")
private val itemHeading = Regex("""(?i)^t?otal\s+[il]te[mnr]?\b""")
private val spacedThousands = Regex("""(?<=\d)([.,])\s+(?=\d{3}\b)""")
private val footerStamp = Regex(
    """(?i)^(?:[ti1]?[ga][l1i]|al|[l1])[.,]?\s*[:\-]?\s*(\d{2}[-/]\d{2}[-/]\d{4})\s+(?:[01]\d|2[0-3]):[0-5]\d""",
)

internal fun normalizeReceiptRow(line: String): String {
    val text = dateSpacing.replace(line.trim(), "$1")
    if (text.startsWith("TOTAL.", true)) return "Total " + text.drop(6).trim()
    if (text.startsWith("total", true) || text.startsWith("otal", true)) {
        return shopTotal.replace(itemHeading.replace(text, "Total Item"), "Total Belanja")
    }
    return text
}

private fun receiptValue(text: String): Long? =
    parseWholeRupiah(spacedThousands.replace(text, "$1"))

private fun receiptFieldKinds(lines: List<String>): Set<String> =
    lines.mapNotNull { storeReceiptField.find(it)?.groupValues?.get(1)?.lowercase(Locale.ROOT) }
        .map { if (it == "sub total") "subtotal" else if (it == "kembalian") "kembali" else it }
        .toSet()

// Register headers print dd.MM.yy-HH:mm followed by terminal metadata.
private val dateSpacing = Regex("""(?<=\d)([-/])\s+(?=\d{4}\b)""")
private val registerStamp = Regex(
    """^(\d{2})[. ](\d{2})[. ](\d{2})\s*-\s*(?:[01]\d|2[0-3]):[0-5]\d(?:/|\s|$)""",
)
private val deliveryNote = Regex("""(?im)^\s*surat\s+jalan\s*$""")
private val receiptTotalRow = Regex("""(?i)^total\s*[:=]?\s*(?:rp\.?\s*)?(?:\d|$)""")
private val receiptTender = Regex("""(?i)^(?:non\s+)?tunai\b|^kembali(?:an)?\b|^ppn\b""")

private fun registerDate(line: String): String? {
    val (day, month, year) = registerStamp.find(line)?.destructured ?: return null
    return isoDate(2000 + year.toInt(), month.toInt(), day.toInt())
}

private val itemTotal = Regex("""^total\s+item\s+\d+\s+(.+)$""", RegexOption.IGNORE_CASE)
private val discountRow = Regex("""^(?:total\s+)?(?:disc|diskon|voucher|potongan)\b""", RegexOption.IGNORE_CASE)
private val receiptAmountLabel = Regex("""^(?:grand\s+total|total(?:\s+(?:bayar|belanja|pembayaran|item\s+\d+))?|jumlah\s+bayar)\s*[:=]?$""", RegexOption.IGNORE_CASE)

internal fun isReceiptAmountLabel(text: String) = receiptAmountLabel.matches(text)
internal fun isReceiptAmountValue(text: String) = receiptValue(text) != null

private fun hasRegisterLayout(lines: List<String>): Boolean =
    lines.any(receiptTotalRow::containsMatchIn) && lines.any(receiptTender::containsMatchIn) &&
        lines.any { registerDate(it) != null }

private fun storeReceiptText(rawLines: List<String>): String {
    val lines = rawLines.map(::normalizeReceiptRow)
    val itemTotals = linkedSetOf<Long>()
    val payable = linkedSetOf<Long>()
    val totals = linkedSetOf<Long>()
    val labeledDates = linkedSetOf<String>()
    val headerDates = linkedSetOf<String>()
    var hasPayableLabel = false
    for ((index, line) in lines.withIndex()) {
        val next = lines.getOrNull(index + 1).orEmpty()
        itemTotal.matchEntire(line)?.groupValues?.get(1)?.let(::receiptValue)?.let(itemTotals::add)
        val payableValue = payableLabel.matchEntire(line)?.groupValues?.get(1)
        val totalValue = payableValue ?: storeTotalLabel.matchEntire(line)?.groupValues?.get(1)
        if (payableValue != null) hasPayableLabel = true
        if (totalValue != null) {
            val value = totalValue.trim().ifBlank { next }
            val parsed = receiptValue(value)
            parsed?.let { if (payableValue != null) payable.add(it) else totals.add(it) }
        }

        val previous = lines.getOrNull(index - 1).orEmpty()
        if (nonTransactionDate.containsMatchIn(line) ||
            (nonTransactionDate.containsMatchIn(previous) && !datePattern.containsMatchIn(previous))
        ) continue
        val labeled = dateLabel.matchEntire(line)?.groupValues?.get(1)?.trim()
        if (labeled != null) {
            datePattern.find(labeled.ifBlank { next })?.takeIf { it.range.first == 0 }
                ?.value?.let(labeledDates::add)
        } else {
            footerStamp.find(line)?.groupValues?.get(1)?.let(labeledDates::add)
            registerDate(line)?.let(headerDates::add)
            if (index < 8) {
                datePattern.find(line)?.takeIf { it.range.first == 0 }?.value
                    ?.let(headerDates::add)
            }
        }
    }

    val amount = when {
        hasPayableLabel -> payable.singleOrNull()
        totals.isNotEmpty() -> totals.singleOrNull()
        lines.any(discountRow::containsMatchIn) || lines.any { storeTotalLabel.matches(it) && !itemTotal.matches(it) } -> null
        else -> itemTotals.singleOrNull()
    }
    val date = (if (labeledDates.isEmpty()) headerDates else labeledDates).singleOrNull()
    return listOfNotNull("Struk", amount?.let { "Total Bayar: Rp$it" }, date?.let { "Tanggal: $it" })
        .joinToString("\n")
}

internal fun relevantEvidenceText(text: String, onMarkers: (EvidenceMarkers) -> Unit = {}): String {
    if (text.isBlank()) throw EvidenceTextError(unsupported = false)
    val lines = text.take(32_768).lineSequence()
        .map { it.replace('\u00a0', ' ').replace('\u202f', ' ').trim() }
        .filter(String::isNotBlank).toList()
    val lowerLines = lines.map { it.lowercase(Locale.ROOT) }
    val joined = lowerLines.joinToString(" ")
    val transferLabels = lowerLines.any(transferDetailPattern::containsMatchIn)
    val transfers = successPattern.containsMatchIn(joined) ||
        (transactionSuccessPattern.containsMatchIn(joined) && transferLabels)
    // ML Kit can miss the stylized logo. Require the remaining brand text
    // together with two receipt-specific transfer labels in that case.
    val transferRupiahTitle = lowerLines.take(8).any(transferRupiah::containsMatchIn)
    val brand = "livin" in joined ||
        (brandTail.containsMatchIn(lowerLines.take(5).joinToString(" ")) &&
            transferRupiahTitle &&
            lowerLines.any { it.startsWith("metode transfer") })
    val qrisBayar = qrBayar.containsMatchIn(joined)
    val qrisPembayaran = pembayaranQr.containsMatchIn(joined)
    val qrisReferensi = referensiQris.containsMatchIn(joined)
    // Satu pemindaian: penanda dilaporkan sekali dari hasil yang sama, sebelum penolakan.
    onMarkers(
        EvidenceMarkers(
            brand = brand,
            success = transfers,
            transferLabel = transferLabels,
            qrBayar = qrisBayar,
            pembayaranQr = qrisPembayaran,
            referensiQris = qrisReferensi,
            transferRupiahTitle = transferRupiahTitle,
        ),
    )
    when (classifySupportedEvidence(text)) {
        null -> throw EvidenceTextError(unsupported = true)
        SupportedEvidenceKind.STORE_RECEIPT -> return storeReceiptText(lines)
        SupportedEvidenceKind.LIVIN_QRIS -> return livinQrText(lines)
        SupportedEvidenceKind.LIVIN_TRANSFER -> Unit
    }

    val principal = linkedSetOf<String>()
    val totals = linkedSetOf<String>()
    val standalones = linkedSetOf<String>()
    val datedHeader = linkedSetOf<String>()
    val labeledDates = linkedSetOf<String>()
    val payers = linkedSetOf<String>()
    val references = linkedSetOf<String>()
    var hasFees = false
    var hasPrincipalLabel = false

    for ((index, line) in lines.withIndex()) {
        val next = lines.getOrNull(index + 1).orEmpty()
        val previous = lines.getOrNull(index - 1).orEmpty()
        fun labeled(label: Regex, format: Regex): String? {
            val value = label.matchEntire(line)?.groupValues?.get(1)?.trim() ?: return null
            return value.ifBlank { next }.takeIf(format::matches)
        }

        if (feeOrBalanceLabel.containsMatchIn(line)) {
            hasFees = hasFees || transferFeeLabel.containsMatchIn(line)
            continue
        }
        // A bare currency value on the line after a fee or balance label
        // cannot be promoted to the transfer amount.
        if (feeOrBalanceLabel.containsMatchIn(previous) && currency.matches(line)) continue

        val principalValue = principalLabel.matchEntire(line)?.groupValues?.get(1)
        hasPrincipalLabel = hasPrincipalLabel || principalValue != null
        val totalValue = totalLabel.matchEntire(line)?.groupValues?.get(1)
        when {
            principalValue != null -> transferAmount(principalValue.trim().ifBlank { next })?.let(principal::add)
            totalValue != null -> transferAmount(totalValue.trim().ifBlank { next })?.let(totals::add)
            currency.matches(line) && !totalLabel.matches(previous) && !principalLabel.matches(previous) ->
                receiptAmount(line)?.let(standalones::add)
        }

        val metadataReference = inlineReference.find(line)?.groupValues?.get(1)
        val followsUnrelatedDateLabel = nonTransactionDate.containsMatchIn(previous) &&
            !datePattern.containsMatchIn(previous) &&
            datePattern.find(line)?.range?.first == 0
        val dateLine = line.takeUnless { followsUnrelatedDateLabel || nonTransactionDate.containsMatchIn(it) }
        val date = dateLine?.let { datePattern.find(it)?.value }
        val explicitDate = dateLine?.let { dateLabel.matchEntire(it)?.groupValues?.get(1) }
        when {
            date != null && index < 8 && datePattern.find(line)?.range?.first == 0 &&
                (metadataReference != null || headerTime.containsMatchIn(line) ||
                    lowerLines.take(index).takeLast(3).any(successPattern::containsMatchIn)) -> datedHeader += date
            explicitDate != null -> {
                val value = if (explicitDate.isBlank()) datePattern.matchEntire(next) else datePattern.find(explicitDate)
                value?.value?.let(labeledDates::add)
            }
            date != null && datePattern.matches(line) && index <= 8 &&
                (successPattern.containsMatchIn(lowerLines.getOrNull(index - 1).orEmpty()) ||
                    transactionSuccessPattern.containsMatchIn(lowerLines.getOrNull(index - 1).orEmpty())) ->
                datedHeader += date
        }
        if (date != null && metadataReference != null) references += metadataReference

        labeled(payerLabel, payerName)?.takeUnless { name ->
            val key = name.lowercase(Locale.ROOT)
            key == "ke" || listOf("rekening", "bank", "mandiri", "livin", "tujuan", "penerima", "nomor",
                "referensi", "jumlah", "nominal", "tanggal", "transfer", "ke ", "email", "telepon", "sesama bank").any(key::startsWith)
        }?.let(payers::add)
        labeled(referenceLabel, reference)?.let(references::add)
    }

    val amount = when {
        hasPrincipalLabel -> principal.singleOrNull()
        hasFees -> null
        else -> (totals + standalones).singleOrNull()
    }
    val date = if (datedHeader.isNotEmpty()) datedHeader.singleOrNull() else labeledDates.singleOrNull()
    val fields = listOfNotNull(
        amount?.let { "Nominal: $it" },
        date?.let { "Tanggal: $it" },
        payers.singleOrNull()?.let { "Pengirim: $it" },
        references.singleOrNull()?.let { "Referensi: $it" },
    )
    if (fields.isEmpty() && !lines.any(relevantFieldLabel::containsMatchIn)) {
        throw EvidenceTextError(unsupported = false)
    }
    return (listOf("Livin’ by Mandiri", "Transfer Berhasil") + fields).joinToString("\n")
}

internal data class EvidenceFields(
    val amount: Long? = null,
    val paidOn: String = "",
    val payerName: String = "",
    val reference: String = "",
) {
    fun fillFromDetail(detail: EvidenceFields): EvidenceFields = copy(
        amount = amount ?: detail.amount,
        paidOn = paidOn.ifBlank { detail.paidOn },
        payerName = payerName.ifBlank { detail.payerName },
        reference = reference.ifBlank { detail.reference },
    )

    val complete: Boolean get() = amount != null && amount > 0 && paidOn.isNotEmpty()
    val hasPrimaryField: Boolean get() = (amount != null && amount > 0) || paidOn.isNotEmpty()
}

/**
 * Membaca kembali hasil [relevantEvidenceText] yang sudah dibatasi. Hanya baris
 * berlabel kontrak yang diterima; nilai lain tidak boleh menjadi isian draf.
 */
internal fun parseEvidenceFields(text: String): EvidenceFields {
    var amount: Long? = null
    var paidOn = ""
    var payerName = ""
    var reference = ""
    for (line in text.lineSequence()) {
        when {
            line.startsWith("Nominal: ") || line.startsWith("Total Bayar: ") -> line.substringAfter(": ")
                .let(::parseWholeRupiah)?.let { amount = it }
            line.startsWith("Tanggal: ") -> toIsoEvidenceDate(line.removePrefix("Tanggal: ").trim())?.let { paidOn = it }
            line.startsWith("Pengirim: ") -> payerName = line.removePrefix("Pengirim: ").trim().take(120)
            line.startsWith("Referensi: ") -> reference = line.removePrefix("Referensi: ").trim().take(80)
        }
    }
    return EvidenceFields(amount, paidOn, payerName, reference)
}

private fun toIsoEvidenceDate(value: String): String? {
    val normalized = value.trim().replace(Regex("\\s+"), " ")
    val numeric = Regex("""^(\d{1,2})[/-](\d{1,2})[/-](\d{4})$""").matchEntire(normalized)
    if (numeric != null) {
        val (day, month, year) = numeric.destructured
        return isoDate(year.toInt(), month.toInt(), day.toInt())
    }
    val iso = Regex("""^(\d{4})[-/](\d{1,2})[-/](\d{1,2})$""").matchEntire(normalized)
    if (iso != null) {
        val (year, month, day) = iso.destructured
        return isoDate(year.toInt(), month.toInt(), day.toInt())
    }
    val named = Regex("""^(\d{1,2})\s+(\p{L}{3,12})\s+(\d{4})$""", RegexOption.IGNORE_CASE)
        .matchEntire(normalized) ?: return null
    val (day, monthName, year) = named.destructured
    val month = indonesianMonths[monthName.lowercase(Locale.ROOT)] ?: return null
    return isoDate(year.toInt(), month, day.toInt())
}

internal fun normalizeEvidenceDate(value: String): String? = toIsoEvidenceDate(value)

internal enum class SupportedEvidenceKind { LIVIN_TRANSFER, LIVIN_QRIS, STORE_RECEIPT }

internal fun canonicalMappedEvidenceText(text: String): String {
    val lines = text.take(32_768).lineSequence()
        .map { it.replace('\u00a0', ' ').replace('\u202f', ' ').trim() }
        .filter(String::isNotBlank).toList()
    val kind = classifySupportedEvidence(text) ?: throw EvidenceTextError(unsupported = true)
    if (kind == SupportedEvidenceKind.LIVIN_QRIS) return livinQrText(lines)
    val amounts = linkedSetOf<Long>()
    val dates = linkedSetOf<String>()
    for ((index, line) in lines.withIndex()) {
        val next = lines.getOrNull(index + 1).orEmpty()
        val amountValue = sequenceOf(
            principalLabel.matchEntire(line)?.groupValues?.get(1),
            payableLabel.matchEntire(line)?.groupValues?.get(1),
            totalLabel.matchEntire(line)?.groupValues?.get(1),
        ).firstOrNull { it != null }
        if (amountValue != null) {
            val rawAmount = amountValue.trim().ifBlank { next }
            val parsedAmount = if (kind == SupportedEvidenceKind.STORE_RECEIPT) {
                receiptRupiah.matchEntire(rawAmount)?.groupValues?.drop(1)?.firstOrNull(String::isNotEmpty)
                    ?.filter(Char::isDigit)?.toLongOrNull()
            } else {
                parseWholeRupiah(rawAmount)
            }
            parsedAmount?.takeIf { it > 0 }?.let(amounts::add)
        }

        if (nonTransactionDate.containsMatchIn(line)) continue
        val dateValue = dateLabel.matchEntire(line)?.groupValues?.get(1)?.trim()
        val candidate = if (dateValue != null) {
            datePattern.find(dateValue.ifBlank { next })?.value
        } else if (index < 8) {
            datePattern.find(line)?.value
        } else null
        candidate?.let(::toIsoEvidenceDate)?.let(dates::add)
    }
    val fields = listOfNotNull(
        amounts.singleOrNull()?.let { if (kind == SupportedEvidenceKind.STORE_RECEIPT) "Total Bayar: Rp$it" else "Nominal: Rp$it" },
        dates.singleOrNull()?.let { "Tanggal: $it" },
    )
    val prefix = if (kind == SupportedEvidenceKind.STORE_RECEIPT) listOf("Struk")
        else listOf("Livin’ by Mandiri", "Transfer Berhasil")
    return (prefix + fields).joinToString("\n")
}

private val indonesianMonths = mapOf(
    "jan" to 1, "januari" to 1,
    "feb" to 2, "februari" to 2,
    "mar" to 3, "maret" to 3,
    "apr" to 4, "april" to 4,
    "mei" to 5,
    "jun" to 6, "juni" to 6,
    "jul" to 7, "juli" to 7,
    "agu" to 8, "agt" to 8, "agustus" to 8,
    "sep" to 9, "sept" to 9, "september" to 9,
    "okt" to 10, "oktober" to 10,
    "nov" to 11, "november" to 11,
    "des" to 12, "desember" to 12,
)

private fun isoDate(year: Int, month: Int, day: Int): String? = runCatching {
    val date = LocalDate.of(year, month, day)
    if (date.year == year && date.monthValue == month && date.dayOfMonth == day) date.toString() else null
}.getOrNull()

private val qrSuccess = Regex("""(?m)^\s*pembayaran\s+(?:qr(?:is)?\s+)?(?:berhasil|sukses)\b""")
private val qrTotal = Regex("""^total\s+transaksi\b\s*[:\-]?\s*(.*)$""", RegexOption.IGNORE_CASE)
private val qrSource = Regex("""^sumber\s+dana\b\s*[:\-]?\s*(.*)$""", RegexOption.IGNORE_CASE)
private val qrReference = Regex("""^(?:no\.?\s*)?referensi\s+qris\b\s*[:\-]?\s*(.*)$""", RegexOption.IGNORE_CASE)

private fun isLivinQr(lower: String): Boolean =
    (qrBayar.containsMatchIn(lower) || referensiQris.containsMatchIn(lower) || pembayaranQr.containsMatchIn(lower)) &&
        ("livin" in lower || brandTail.containsMatchIn(lower) ||
            ("bank mandiri" in lower && "sumber dana" in lower && qrMetadata.containsMatchIn(lower)))

private fun livinQrText(lines: List<String>): String {
    fun value(label: Regex): String? = lines.mapIndexedNotNull { index, line ->
        label.matchEntire(line)?.groupValues?.get(1)?.trim()?.ifBlank { lines.getOrNull(index + 1).orEmpty() }
    }.singleOrNull()

    val amount = value(qrTotal)?.let(::transferCurrencyValue)?.let(::parseWholeRupiah)
    val date = lines.take(8).mapNotNull { line ->
        datePattern.find(line)?.takeIf { it.range.first == 0 }?.value?.let(::normalizeEvidenceDate)
    }.distinct().singleOrNull()
    val payer = value(qrSource)?.takeIf(payerName::matches)?.takeUnless {
        it.startsWith("Bank ", true) || it.startsWith("No.", true) || it.startsWith("Referensi", true)
    }
    val ref = value(qrReference)?.takeIf { it.length in 6..30 && it.all(Char::isDigit) }
    return listOfNotNull(
        "Livin’ by Mandiri", "QR Bayar", "Pembayaran Berhasil",
        amount?.let { "Nominal: Rp$it" },
        date?.let { "Tanggal: $it" },
        payer?.let { "Pengirim: $it" },
        ref?.let { "Referensi: $it" },
    ).joinToString("\n")
}

internal fun classifySupportedEvidence(text: String): SupportedEvidenceKind? {
    if (text.isBlank()) return null
    val lower = text.lowercase(Locale.ROOT)
    if (failurePattern.containsMatchIn(lower) || unpaidReceipt.containsMatchIn(lower) || deliveryNote.containsMatchIn(lower)) return null
    val qrPayment = qrMetadata.containsMatchIn(lower) ||
        pembayaranQr.containsMatchIn(lower) || referensiQris.containsMatchIn(lower)

    val lines = lower.lineSequence()
        .map { it.replace('\u00a0', ' ').replace('\u202f', ' ').trim() }
        .filter(String::isNotBlank).toList()
    val receiptTitle = lines.take(8).any(storeReceiptTitle::containsMatchIn)
    if (isLivinQr(lower) && qrSuccess.containsMatchIn(lower)) return SupportedEvidenceKind.LIVIN_QRIS
    if (isQrPaymentProof(lower, lines, receiptTitle) || isLivinBillPayment(lower, lines)) return null
    val transferLabels = lines.any(transferDetailPattern::containsMatchIn)
    val successfulTransfer = successPattern.containsMatchIn(lower) ||
        (transactionSuccessPattern.containsMatchIn(lower) && transferLabels)
    val transferRupiahTitle = lines.take(8).any(transferRupiah::containsMatchIn)
    val livinBrand = "livin" in lower ||
        (brandTail.containsMatchIn(lines.take(5).joinToString(" ")) && transferRupiahTitle &&
            lines.any { it.startsWith("metode transfer") })
    if (livinBrand && successfulTransfer && !qrPayment) return SupportedEvidenceKind.LIVIN_TRANSFER

    val receiptFields = receiptFieldKinds(lines).size
    if (!qrPayment && lines.any { footerStamp.containsMatchIn(it) } &&
        lines.any { receiptTender.containsMatchIn(it) || shopTotal.containsMatchIn(it) || itemHeading.containsMatchIn(it) }
    ) return SupportedEvidenceKind.STORE_RECEIPT
    if (!qrPayment && lines.any { registerDate(it) != null } && lines.any { it.startsWith("harga jual") }) return SupportedEvidenceKind.STORE_RECEIPT
    return if (receiptTitle || (!qrPayment && (receiptFields >= 2 || hasRegisterLayout(lines)))) SupportedEvidenceKind.STORE_RECEIPT else null
}

private val standaloneQris = Regex("""^\s*qris\s*$""")
private val qrPaymentStatus = Regex("""\bpembayaran\s+qr(?:is)?\s+(?:berhasil|sukses)\b""")
private val qrTerminalMetadata = Regex("""\b(?:merchant\s*pan|customer\s*pan|pengakuisisi)\b""")

private fun isQrPaymentProof(lower: String, lines: List<String>, receiptTitle: Boolean): Boolean {
    if ("livin" in lower && (qrBayar.containsMatchIn(lower) || qrMetadata.containsMatchIn(lower) ||
            pembayaranQr.containsMatchIn(lower) || referensiQris.containsMatchIn(lower))
    ) return true

    val heading = lines.firstOrNull().orEmpty()
    if (standaloneQris.matches(lower) || qrBayar.containsMatchIn(heading) ||
        (!receiptTitle && standaloneQris.matches(heading))
    ) return true

    // QRIS as a payment method in a receipt is not standalone QR evidence.
    return !receiptTitle && (qrTerminalMetadata.containsMatchIn(lower) || qrPaymentStatus.containsMatchIn(lower))
}

private fun isLivinBillPayment(lower: String, lines: List<String>): Boolean =
    ("livin" in lower || brandTail.containsMatchIn(lines.take(5).joinToString(" "))) &&
        lines.take(8).any(livinBillHeading::matches) &&
        lines.any { it.startsWith("penyedia jasa") } && lines.any { it.startsWith("detail pembayaran") }

internal fun isClearlyUnsupportedEvidence(text: String): Boolean {
    val lower = text.lowercase(Locale.ROOT)
    val lines = lower.lineSequence()
        .map { it.replace('\u00a0', ' ').replace('\u202f', ' ').trim() }
        .filter(String::isNotBlank).toList()
    if (failurePattern.containsMatchIn(lower) || unpaidReceipt.containsMatchIn(lower) || deliveryNote.containsMatchIn(lower)) return true
    if (isLivinQr(lower) && (qrSuccess.containsMatchIn(lower) ||
            ("sumber dana" in lower && "total transaksi" in lower))) return false
    return isQrPaymentProof(lower, lines, lines.take(8).any(storeReceiptTitle::containsMatchIn)) ||
        isLivinBillPayment(lower, lines)
}

internal fun isSupportedEvidence(text: String): Boolean = classifySupportedEvidence(text) != null

/** True when a relevant amount/date label anchors a bounded image crop. */
internal fun hasMappedEvidenceFields(text: String): Boolean =
    text.lineSequence().any(relevantFieldLabel::containsMatchIn)

private fun parseWholeRupiah(value: String): Long? =
    receiptRupiah.matchEntire(value.trim())?.groupValues?.drop(1)?.firstOrNull(String::isNotEmpty)
        ?.filter(Char::isDigit)?.toLongOrNull()?.takeIf { it in 1..9_007_199_254_740_991L }

// Express returns {"field":"amount","value":125000}, never a map keyed by the requested name.
internal fun recoveredValue(requested: String, returned: String, value: Any?): Any? {
    if (requested != returned) return null
    return when (requested) {
        "amount" -> (value as? Number)?.toLong()?.takeIf {
            it in 1..9_007_199_254_740_991L && value.toDouble() == it.toDouble()
        }
        "paidOn" -> (value as? String)?.let(::normalizeEvidenceDate)
        else -> null
    }
}

internal fun needsEvidenceChoice(raw: String): Boolean = raw.none(Char::isLetterOrDigit)

internal fun kindHasFeeWithoutPrincipal(raw: String): Boolean {
    val lines = raw.lineSequence().map(String::trim)
    return lines.any(transferFeeLabel::containsMatchIn) &&
        lines.none(principalLabel::matches)
}
