package id.ac.rekaptf.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EvidenceTextTest {
    @Test
    fun registerTimestampAndDiscountedTotalFromReceiptAnnotations() {
        val receipt = """
            07.07.21-10:05/2.1.89/REG
            HARGA JUAL : 91,200
            VC PRODUK : (4,300)
            VC PRODUK : (3,000)
            TOTAL : 83,900
            TUNAI : 100,000
            KEMBALI : 16,100
        """.trimIndent()
        val fields = parseEvidenceFields(relevantEvidenceText(receipt))
        assertEquals(83900L, fields.amount)
        assertEquals("2021-07-07", fields.paidOn)
        assertEquals("", parseEvidenceFields(relevantEvidenceText(receipt.replace("07.07.21", "31.02.21"))).paidOn)
    }

    @Test
    fun receiptFooterDateWinsOverPointsExpiryAndCash() {
        val receipt = "Total Item 5 26,300\nTotal Disc. 900\nTotal Belanja 25,400\nTunai 30,000\nKembalian 4,600\nTgl. 23-07-2023 12:58:34\n31-Jul-2025"
        val fields = parseEvidenceFields(relevantEvidenceText(receipt))
        assertEquals(25400L, fields.amount)
        assertEquals("2023-07-23", fields.paidOn)
        assertTrue(isClearlyUnsupportedEvidence("SURAT JALAN\nTanggal : 19/11/2024\nJumlah 3"))
    }

    @Test
    fun detailScanPreservesValidLocalFields() {
        val first = EvidenceFields(amount = 350000L, payerName = "PENGIRIM")
        val detail = EvidenceFields(352500L, "2026-10-25", "PENERIMA", "REF01")
        assertEquals(EvidenceFields(350000L, "2026-10-25", "PENGIRIM", "REF01"), first.fillFromDetail(detail))
    }

    @Test
    fun unreadableSuccessfulTransferCanRequestAi() {
        val raw = "Livin by Mandiri\nTransfer Berhasil!\nNominal Transfer ?\nTanggal ?"
        assertEquals(SupportedEvidenceKind.LIVIN_TRANSFER, classifySupportedEvidence(raw))
        assertFalse(isClearlyUnsupportedEvidence(raw))
        assertFalse(parseEvidenceFields(relevantEvidenceText(raw)).hasPrimaryField)
    }

    @Test
    fun livinReadsSourceAccountHolderPrincipalAndHeaderDate() {
        val text = """
            Livin by Mandiri
            Transfer Rupiah
            Transfer Berhasil!
            25 Okt 2026 • 18:33:22
            Penerima
            NAMA PENERIMA
            Nominal Transfer
            Rp 350.000
            Biaya Transaksi Rp 2.500
            Total Transaksi Rp 352.500
            Rekening Sumber
            NAMA PENGIRIM
            Bank Mandiri - 0000
        """.trimIndent()
        val fields = parseEvidenceFields(relevantEvidenceText(text))
        assertEquals(350_000L, fields.amount)
        assertEquals("2026-10-25", fields.paidOn)
        assertEquals("NAMA PENGIRIM", fields.payerName)
        assertEquals(null, parseEvidenceFields(relevantEvidenceText(text.replace("Rp 350.000", ""))).amount)
    }

    @Test
    fun livinFooterDoesNotMakeFeeFreeTransferAmbiguous() {
        val text = "Livin\nTransfer Berhasil\nTotal Transaksi Rp45O.000\nBiaya transaksi termasuk PPN (bila ada)"
        assertEquals(450_000L, parseEvidenceFields(relevantEvidenceText(text)).amount)
        val bill = "Livin by Mandiri\nBayar\nPembayaran Berhasil\nPenyedia Jasa\nDetail Pembayaran\nTotal Rp450.000"
        assertTrue(isClearlyUnsupportedEvidence(bill))
        assertEquals(null, classifySupportedEvidence(bill))
    }

    @Test
    fun footerPaymentLabelsDoNotRejectUnrecognizedReceipt() {
        val unrecognizedReceipt = "TOKO CONTOH\nTotal Bayar Rp12.000\nQRIS\nQR Bayar"
        assertEquals(null, classifySupportedEvidence(unrecognizedReceipt))
        assertFalse(isClearlyUnsupportedEvidence(unrecognizedReceipt))
        assertEquals(SupportedEvidenceKind.STORE_RECEIPT, classifySupportedEvidence("Struk\n$unrecognizedReceipt"))
        assertTrue(isClearlyUnsupportedEvidence("QR Bayar\nRp12.000"))
        assertTrue(isClearlyUnsupportedEvidence("Livin\nQR Bayar\nTotal Rp12.000"))
        assertTrue(isClearlyUnsupportedEvidence("Transfer gagal"))
    }

    @Test
    fun ambiguousQrisPaymentLabelAllowsChoiceButClearQrProofDoesNot() {
        val receiptWithoutHeading = "TOKO CONTOH\nTotal Bayar Rp12.000\nPembayaran QRIS\nReferensi QRIS: CONTOH"
        assertEquals(null, classifySupportedEvidence(receiptWithoutHeading))
        assertFalse(isClearlyUnsupportedEvidence(receiptWithoutHeading))
        assertTrue(isClearlyUnsupportedEvidence("QR Bayar\nTotal Rp12.000"))
        assertTrue(isClearlyUnsupportedEvidence("Pembayaran QRIS berhasil"))
        assertTrue(isClearlyUnsupportedEvidence("Livin\nReferensi QRIS: CONTOH"))
        assertTrue(isClearlyUnsupportedEvidence("Merchant PAN"))
    }

    @Test
    fun failureDisclaimerIsNotTransactionStatus() {
        val disclaimer = "Hubungi kami jika transaksi gagal"
        assertFalse(isClearlyUnsupportedEvidence(disclaimer))
        assertEquals(SupportedEvidenceKind.STORE_RECEIPT, classifySupportedEvidence("Struk\nTotal Bayar Rp12.000\n$disclaimer"))
        assertTrue(isClearlyUnsupportedEvidence("Status transaksi: Gagal"))
        assertTrue(isClearlyUnsupportedEvidence("Transfer tertunda"))
    }

    @Test
    fun repeatedReceiptMarkersLeaveKindUnknownAndAllowManualAiChoice() {
        val sample = "TOKO CONTOH\nKasir A\nKasir A\nTotal Bayar Rp12.000"
        assertEquals(null, classifySupportedEvidence(sample))
        assertFalse(isClearlyUnsupportedEvidence(sample))
    }

    @Test
    fun recognizableBlockedEvidenceStaysOutsideAiFallback() {
        for (sample in listOf("QR Bayar", "Livin\nTransfer gagal", "Transfer tertunda", "Belum lunas")) {
            assertEquals(null, classifySupportedEvidence(sample))
            assertTrue(isClearlyUnsupportedEvidence(sample))
        }
    }
    @Test
    fun readsSuccessfulLivinQrWithoutUsingPanAsAmount() {
        val sample = "Livin’ by Mandiri\nQR Bayar\nPembayaran Berhasil!\n06 Nov 2026 13:34:15 WIB\n" +
            "Penerima\nToko Contoh\nTotal Transaksi\nRp 5.000\nSumber Dana\nNo. Referensi QRIS\nMerchant PAN"
        assertEquals(SupportedEvidenceKind.LIVIN_QRIS, classifySupportedEvidence(sample))
        assertFalse(isClearlyUnsupportedEvidence(sample))
        val fields = parseEvidenceFields(relevantEvidenceText(sample))
        assertEquals(5000L, fields.amount)
        assertEquals("2026-11-06", fields.paidOn)
        assertEquals("", fields.reference)
        assertFalse(isSupportedEvidence(sample.replace("Pembayaran Berhasil!", "Pembayaran gagal")))
        assertFalse(isSupportedEvidence("Livin\nTransfer Berhasil\nMerchant PAN\nTotal Rp5.000"))
        assertFalse(isSupportedEvidence("Livin\nTransfer Berhasil\nQ RBayar\nTotal Rp5.000"))
    }

    @Test
    fun readsWholeRupiahWithoutMultiplyingZeroCents() {
        for (amount in listOf("Rp92.000,00", "Rp 92,000.00", "Rp92000", "92.000")) {
            assertEquals(92000L, parseEvidenceFields("Nominal: $amount").amount)
        }
        for (amount in listOf("Rp1.25", "Rp9.000,50", "-100", "Rp12.34.5", "0", "Rp9007199254740992")) {
            assertEquals(null, parseEvidenceFields("Nominal: $amount").amount)
        }
    }

    @Test
    fun mapsLivinHeaderAndPrincipalInsteadOfFeesOrTotal() {
        val sample = "Livin’ by Mandiri\nTransfer Berhasil\n16 Nov 2026 • 16:44:39 WIB • No. Ref. TEST-123\n" +
            "Nominal Transfer\nRp61.100,00\nBiaya Admin\nRp2.500\nTotal Transaksi\nRp63.600"
        val fields = parseEvidenceFields(relevantEvidenceText(sample))
        assertEquals(61100L, fields.amount)
        assertEquals("2026-11-16", fields.paidOn)
        assertTrue(fields.complete)
        assertTrue(kindHasFeeWithoutPrincipal("Biaya Admin\nRp2.500\nTotal Transaksi\nRp63.600"))
        assertFalse(kindHasFeeWithoutPrincipal(sample))
    }

    @Test
    fun acceptsOnlyTheRequestedValidatedJsonValue() {
        assertEquals(61100L, recoveredValue("amount", "amount", 61100))
        assertEquals("2026-11-16", recoveredValue("paidOn", "paidOn", "2026-11-16"))
        assertEquals(null, recoveredValue("amount", "paidOn", 61100))
        assertEquals(null, recoveredValue("paidOn", "paidOn", "2026-02-30"))
        for (bad in listOf(null, "61100", 5.3, -1, 0, Double.NaN)) {
            assertEquals(null, recoveredValue("amount", "amount", bad))
        }
    }

    @Test
    fun offersManualImageRecoveryOnlyForEmptyOcr() {
        assertTrue(needsEvidenceChoice("  \n  "))
        assertTrue(needsEvidenceChoice("... • "))
        assertFalse(needsEvidenceChoice("Transfer gagal"))
        assertFalse(needsEvidenceChoice("QRIS"))
        assertFalse(needsEvidenceChoice("Rp 5000"))
    }

    @Test
    fun sendsOnlyPaidTotalAndTransactionDateFromStoreReceipt() {
        val receipt = """
            TOKO CONTOH
            Struk Belanja
            24/11/2026 14:52
            Kopi x 2 Rp32.000
            Subtotal Rp32.000
            PPN Rp3.520
            TOTAL
            Rp35.520,00
            Tunai Rp50.000
            Kembali Rp14.480
            No. kartu: 0123456789
            Dicetak 26 Nov 2026
        """.trimIndent()

        assertEquals(
            "Struk\nTotal Bayar: Rp35520\nTanggal: 24/11/2026",
            relevantEvidenceText(receipt),
        )
    }

    @Test
    fun recognizesReceiptWithQrPaymentWithoutAcceptingStandaloneQrProof() {
        val receipt = "Nota Penjualan\nTotal Bayar Rp27.000\nPembayaran QRIS\nReferensi QRIS: RAHASIA-123"
        assertEquals("Struk\nTotal Bayar: Rp27000", relevantEvidenceText(receipt))
        assertTrue(
            assertThrows(EvidenceTextError::class.java) {
                relevantEvidenceText("QR Bayar\nTotal Bayar Rp27.000\nPembayaran QRIS")
            }.unsupported,
        )
    }

    @Test
    fun acceptsStoreReceiptWithoutTitleWhenItHasSeveralReceiptFields() {
        val receipt = "TOKO CONTOH\nKasir: A\nSubtotal 20.000\nTOTAL BAYAR   18.000\nTunai 20.000\nKembali 2.000"
        assertEquals("Struk\nTotal Bayar: Rp18000", relevantEvidenceText(receipt))
    }

    @Test
    fun doesNotGuessTotalFromSubtotalCashChangeOrUnpaidReceipt() {
        listOf(
            "Struk\nSubtotal Rp60.000\nTunai Rp100.000\nKembali Rp40.000",
            "Struk\nTotal Bayar Rp60.000\nTotal Bayar Rp70.000",
            "Struk\nTotal Bayar Rp60.500,50",
        ).forEach { receipt ->
            assertFalse(parseEvidenceFields(relevantEvidenceText(receipt)).hasPrimaryField)
        }
        assertTrue(
            assertThrows(EvidenceTextError::class.java) {
                relevantEvidenceText("Struk\nTotal Bayar Rp60.000\nBelum Dibayar")
            }.unsupported,
        )
    }

    @Test
    fun readsReceiptWhenOcrSplitsBrandAndSeparatesLabelsFromValues() {
        val receipt = """
            by
            Mandiri
            Transfer Rupiah
            Transfer Berhasil!
            18 Nov 2026 • WIB • No. Ref. UJI-REKAP-018
            Detail Transaksi
            Metode Transfer
            Total Transaksi
            Rekening Sumber
            Sesama Bank Mandiri
            Rp 97.500
            Bank Mandiri - 000011112222
        """.trimIndent()

        assertEquals(
            """
                Livin’ by Mandiri
                Transfer Berhasil
                Nominal: Rp97.500
                Tanggal: 18 Nov 2026
                Referensi: UJI-REKAP-018
            """.trimIndent(),
            relevantEvidenceText(receipt),
        )
    }

    @Test
    fun prefersPrincipalAndTransactionHeaderToFeesTotalAndOtherDates() {
        val receipt = """
            Livin’ by Mandiri
            Transaksi Berhasil
            21 Nov 2026 • 12:30 WIB • No. Ref. UJI-021
            Nominal Transfer
            Rp 81.500
            Biaya Admin
            Rp 2.500
            Total Transaksi: Rp84.000
            Dicetak 25 Nov 2026
            Pengirim: Pembayar Contoh
        """.trimIndent()

        assertEquals(
            """
                Livin’ by Mandiri
                Transfer Berhasil
                Nominal: Rp81.500
                Tanggal: 21 Nov 2026
                Pengirim: Pembayar Contoh
                Referensi: UJI-021
            """.trimIndent(),
            relevantEvidenceText(receipt),
        )
    }

    @Test
    fun leavesAmountForUserToCheckWhenOnlyFeeInclusiveTotalIsVisible() {
        val receipt = """
            Livin’ by Mandiri
            Transfer berhasil
            Tanggal Transfer: 2026-11-19
            Biaya Admin: Rp2.500
            Total Transaksi: Rp84.000
        """.trimIndent()

        val filtered = relevantEvidenceText(receipt)
        assertTrue("Tanggal: 2026-11-19" in filtered)
        assertFalse("Nominal:" in filtered)
    }

    @Test
    fun rejectsFailedQrPaymentFailedTransferAndBankNameWithoutTransferTemplate() {
        listOf(
            "Livin’ by Mandiri\nQR Bayar\nPembayaran gagal!\nNo. Referensi QRIS\nRp10.000",
            "Livin’ by Mandiri\nTransfer belum berhasil\nNominal Transfer: Rp10.000",
            "Bank Mandiri\nTransfer Rupiah\nTransfer Berhasil\nMetode Transfer\nRp10.000",
            "by Mandiri\nTransfer Berhasil\nRp10.000",
        ).forEach { receipt ->
            assertTrue(assertThrows(EvidenceTextError::class.java) { relevantEvidenceText(receipt) }.unsupported)
        }
    }

    @Test
    fun preservesExistingCurrencyOnlyTransferFormat() {
        assertEquals(
            "Livin’ by Mandiri\nTransfer Berhasil\nNominal: Rp92.000,00",
            relevantEvidenceText("Livin’ by Mandiri\nTransfer BI-FAST Sukses\nRp92.000,00"),
        )
    }

    @Test
    fun doesNotFillTransactionDateFromPrintDate() {
        val receipt = "Livin’ by Mandiri\nTransfer Berhasil\nRp92.000\nDicetak 28 Nov 2026"
        assertFalse("Tanggal:" in relevantEvidenceText(receipt))
    }

    @Test
    fun ignoresUnrelatedDatesSeparatedFromTheirLabel() {
        val receipt = """
            Livin’ by Mandiri
            Transfer Berhasil
            Tanggal Cetak
            28 Nov 2026 • 09:00 WIB
            Berlaku Hingga
            30 Nov 2026
            Rp92.000
        """.trimIndent()
        assertFalse("Tanggal:" in relevantEvidenceText(receipt))
    }

    @Test
    fun readsStandaloneDateDirectlyUnderSuccessHeader() {
        val receipt = "Livin’ by Mandiri\nTransfer Berhasil\n18 Nov 2026\nRp92.000"
        assertTrue("Tanggal: 18 Nov 2026" in relevantEvidenceText(receipt))
    }

    @Test
    fun reportsFormatMarkersWithoutLeakingQrPaymentData() {
        var markers: EvidenceMarkers? = null
        val parsed = relevantEvidenceText("Livin’ by Mandiri\nQR Bayar\nPembayaran Berhasil!\nNo. Referensi QRIS\nRp10.000") {
            markers = it
        }
        assertFalse(parseEvidenceFields(parsed).hasPrimaryField)
        val seen = requireNotNull(markers)
        assertTrue(seen.brand)
        assertTrue(seen.qrBayar)
        assertFalse(seen.pembayaranQr)
        assertTrue(seen.referensiQris)
        assertFalse(seen.describe().any(Char::isDigit))
    }

    @Test
    fun recognizesQrPaymentWithSplitBrandAndUnreadableTotal() {
        val receipt = "by\nmandiri\nQR Bayar\nPembayaran QRIS berhasil\nDetail Transaksi\nTotal Transaksi"
        var markers: EvidenceMarkers? = null
        val parsed = relevantEvidenceText(receipt) { markers = it }
        assertEquals(SupportedEvidenceKind.LIVIN_QRIS, classifySupportedEvidence(receipt))
        assertFalse(parseEvidenceFields(parsed).hasPrimaryField)
        val seen = requireNotNull(markers)
        assertFalse(seen.success)
        assertTrue(seen.qrBayar)
        assertTrue(seen.pembayaranQr)
        assertFalse(seen.referensiQris)
    }

    @Test
    fun confirmsTransferRupiahTitleMarkerWithoutReceiptData() {
        var markers: EvidenceMarkers? = null
        assertThrows(EvidenceTextError::class.java) {
            relevantEvidenceText("Livin’ by Mandiri\nTransfer Rupiah\nQR Bayar\nNominal: Rp10.000") {
                markers = it
            }
        }
        assertTrue(requireNotNull(markers).transferRupiahTitle)
    }


    @Test
    fun parsesCompleteLocalFieldsWithoutAi() {
        val fields = parseEvidenceFields(
            "Struk\nTotal Bayar: Rp35520\nTanggal: 24/11/2026\nPengirim: Toko\nReferensi: REF-1",
        )
        assertTrue(fields.complete)
        assertEquals(35520L, fields.amount)
        assertEquals("2026-11-24", fields.paidOn)
        assertEquals("Toko", fields.payerName)
        assertEquals("REF-1", fields.reference)
    }

    @Test
    fun incompleteOrInvalidLocalFieldsAreNotSentAsStructured() {
        assertFalse(parseEvidenceFields("Struk\nTanggal: 2026-02-30").complete)
        assertFalse(parseEvidenceFields("Struk\nTotal Bayar: Rp0\nTanggal: 2026-11-22").complete)
        assertFalse(parseEvidenceFields("Struk\nTotal Bayar: Rp12500").complete)
    }

    @Test
    fun onlySupportedProofCanUseWholeImageFallback() {
        assertTrue(
            isSupportedEvidence(
                """
                Livin’ by Mandiri
                Transfer Berhasil
                Rp125.000
                Tanggal 2026-11-22
                """.trimIndent(),
            ),
        )
        assertTrue(
            isSupportedEvidence(
                """
                TOKO CONTOH
                Struk Belanja
                Total Bayar Rp35.520
                """.trimIndent(),
            ),
        )
        assertFalse(isSupportedEvidence("Transfer Berhasil\nRp125.000"))
        assertFalse(isSupportedEvidence("Transfer Gagal\nRp125.000"))
        assertFalse(
            isSupportedEvidence(
                """
                QR Bayar
                Total Bayar Rp27.000
                Pembayaran QRIS
                """.trimIndent(),
            ),
        )
        assertFalse(isSupportedEvidence("Tidak ada bukti"))
    }
}
