package id.ac.rekaptf.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import id.ac.rekaptf.R
import id.ac.rekaptf.modeldata.Recap
import id.ac.rekaptf.modeldata.displayDate
import id.ac.rekaptf.modeldata.money
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal class RecapPdf(context: Context) {
    private val app = context.applicationContext

    suspend fun save(uri: Uri, recap: Recap, walletLabel: String): Unit = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        try {
            val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(0, 38, 43)
                textSize = 11f
            }
            val strong = Paint(body).apply { typeface = Typeface.DEFAULT_BOLD }
            val title = Paint(strong).apply { textSize = 22f }
            val amount = Paint(body).apply { textAlign = Paint.Align.RIGHT }
            val line = Paint().apply { color = Color.rgb(206, 217, 214) }
            var index = 0
            var pageNumber = 1
            val walletText = app.getString(R.string.recap_pdf_wallet, walletLabel.replace(Whitespace, " ").trim())
            do {
                ensureActive()
                val page = document.startPage(
                    PdfDocument.PageInfo.Builder(PageWidth, PageHeight, pageNumber).create(),
                )
                try {
                    val canvas = page.canvas
                    canvas.drawText(app.getString(R.string.recap_pdf_title), Left, 58f, title)
                    canvas.drawText(
                        app.getString(R.string.work_range, displayDate(recap.range.from), displayDate(recap.range.to)),
                        Left, 80f, body,
                    )
                    canvas.drawText(app.getString(R.string.work_count, recap.count), Left, 102f, body)
                    canvas.drawText(
                        app.getString(R.string.recap_pdf_total, money(recap.total)),
                        Left, 122f, strong,
                    )
                    val walletLayout = StaticLayout.Builder.obtain(walletText, 0, walletText.length, body, (AmountX - Left).toInt())
                        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                        .setMaxLines(2)
                        .setEllipsize(android.text.TextUtils.TruncateAt.END)
                        .setIncludePad(false)
                        .build()
                    canvas.drawLayout(walletLayout, Left, 144f)
                    val tableTop = 144f + walletLayout.height + 14f
                    if (recap.items.isEmpty()) {
                        canvas.drawText(app.getString(R.string.work_empty_recap), Left, tableTop, body)
                    } else {
                        canvas.drawText(app.getString(R.string.design_income_date), Left, tableTop, strong)
                        canvas.drawText(app.getString(R.string.work_payer_name), PayerX, tableTop, strong)
                        canvas.drawText(app.getString(R.string.work_amount), AmountX - 52f, tableTop, strong)
                        canvas.drawLine(Left, tableTop + 11f, AmountX, tableTop + 11f, line)
                    }
                    var y = tableTop + 20f
                    val rowFloor = if (recap.items.isEmpty()) tableTop + 20f else tableTop + 20f
                    while (index < recap.items.size) {
                        ensureActive()
                        val income = recap.items[index]
                        val payer = income.payerName.ifBlank { app.getString(R.string.design_income_no_payer) }
                            .replace(Whitespace, " ").trim()
                        val layout = StaticLayout.Builder.obtain(payer, 0, payer.length, body, PayerWidth)
                            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                            .setIncludePad(false)
                            .build()
                        val rowHeight = maxOf(24f, layout.height + 12f)
                        if (y + rowHeight > 780f && y > rowFloor) break
                        canvas.drawText(displayDate(income.paidOn), Left, y + 11f, body)
                        canvas.drawPayer(layout, y)
                        canvas.drawText(money(income.amount), AmountX, y + 11f, amount)
                        y += rowHeight
                        canvas.drawLine(Left, y - 5f, AmountX, y - 5f, line)
                        index++
                    }
                    canvas.drawText(app.getString(R.string.recap_pdf_page, pageNumber), Left, 808f, body)
                } finally {
                    document.finishPage(page)
                }
                pageNumber++
            } while (index < recap.items.size)

            ensureActive()
            val output = app.contentResolver.openOutputStream(uri, "wt") ?: throw IOException()
            output.use(document::writeTo)
        } finally {
            document.close()
        }
    }

    private fun Canvas.drawPayer(layout: StaticLayout, y: Float) {
        drawLayout(layout, PayerX, y)
    }

    private fun Canvas.drawLayout(layout: StaticLayout, x: Float, y: Float) {
        val saved = save()
        translate(x, y)
        layout.draw(this)
        restoreToCount(saved)
    }

    private companion object {
        const val PageWidth = 595
        const val PageHeight = 842
        const val Left = 40f
        const val PayerX = 153f
        const val PayerWidth = 247
        const val AmountX = 555f
        val Whitespace = Regex("""\s+""")
    }
}
