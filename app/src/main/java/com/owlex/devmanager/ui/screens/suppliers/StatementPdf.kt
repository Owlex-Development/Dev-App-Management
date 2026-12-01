package com.owlex.devmanager.ui.screens.suppliers

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.SupplierAccount
import com.owlex.devmanager.domain.model.SupplierStatement
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity

/** Writes the supplier statement as a PDF in the cache folder, laid out like the printed page (headings, ruled tables). */
object StatementPdf {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val COL_2 = 250f
    private const val COL_3 = 410f

    private val ink = Color.parseColor("#111111")
    private val grey = Color.parseColor("#555555")
    private val rule = Color.parseColor("#CCCCCC")
    private val red = Color.parseColor("#B91C1C")

    private fun paint(size: Float, bold: Boolean = false, color: Int = ink) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        isFakeBoldText = bold
        this.color = color
    }

    /** Page cursor: moves down and starts a new page when the content does not fit. */
    private class Sheet(val doc: PdfDocument) {
        var number = 0
        lateinit var page: PdfDocument.Page
        var y = 0f
        val canvas: Canvas get() = page.canvas

        init { newPage() }

        fun newPage() {
            if (number > 0) doc.finishPage(page)
            number++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, number).create())
            y = MARGIN
        }

        fun ensure(height: Float) {
            if (y + height > PAGE_H - MARGIN) newPage()
        }

        fun finish() = doc.finishPage(page)
    }

    fun create(context: Context, account: SupplierAccount, statement: SupplierStatement): File {
        fun s(id: Int) = com.owlex.devmanager.LocaleHelper.english(context).getString(id)
        val doc = PdfDocument()
        val sheet = Sheet(doc)
        val title = paint(22f, bold = true)
        val h2 = paint(16f, bold = true)
        val head = paint(12f, bold = true)
        val body = paint(12f)
        val small = paint(10f, color = grey)
        val linePaint = Paint().apply { color = rule; strokeWidth = 0.8f }

        fun rule() = sheet.canvas.drawLine(MARGIN, sheet.y, PAGE_W - MARGIN, sheet.y, linePaint)

        /** One ruled table row; each cell is placed at its own x position. */
        fun row(cells: List<Pair<Float, String>>, p: Paint, height: Float = 22f) {
            sheet.ensure(height)
            cells.forEach { (x, text) -> sheet.canvas.drawText(text, x, sheet.y + 15f, p) }
            sheet.y += height
            rule()
        }

        sheet.y += 22f
        sheet.canvas.drawText(s(R.string.stmt_title), MARGIN, sheet.y, title)
        sheet.y += 20f
        sheet.canvas.drawText(account.supplier.name + (account.supplier.phone?.let { " · $it" } ?: ""), MARGIN, sheet.y, body)
        sheet.y += 26f

        sheet.ensure(60f)
        sheet.canvas.drawText(s(R.string.stmt_purchases), MARGIN, sheet.y, h2)
        sheet.y += 8f
        row(listOf(MARGIN to s(R.string.stmt_date), COL_2 to s(R.string.stmt_total), COL_3 to s(R.string.stmt_paid)), head)
        if (statement.purchases.isEmpty()) row(listOf(MARGIN to s(R.string.stmt_none)), body)
        statement.purchases.forEach { p ->
            row(
                listOf(MARGIN to formatDate(p.dateMillis), COL_2 to formatMoney(p.totalCents), COL_3 to formatMoney(p.paidCents)),
                body,
            )
            p.items.forEach {
                sheet.ensure(16f)
                sheet.canvas.drawText("${it.name} × ${formatQuantity(it.quantity)} @ ${formatMoney(it.unitCostCents)}", MARGIN + 14f, sheet.y + 12f, small)
                sheet.y += 16f
            }
            if (p.items.isNotEmpty()) { sheet.y += 4f; rule() }
        }

        sheet.y += 26f
        sheet.ensure(60f)
        sheet.canvas.drawText(s(R.string.stmt_payments), MARGIN, sheet.y, h2)
        sheet.y += 8f
        row(listOf(MARGIN to s(R.string.stmt_date), COL_2 to s(R.string.stmt_amount)), head)
        if (statement.payments.isEmpty()) row(listOf(MARGIN to s(R.string.stmt_none)), body)
        statement.payments.forEach { row(listOf(MARGIN to formatDate(it.dateMillis), COL_2 to formatMoney(it.amountCents)), body) }

        sheet.y += 26f
        sheet.ensure(110f)
        sheet.canvas.drawText(s(R.string.stmt_summary), MARGIN, sheet.y, h2)
        sheet.y += 8f
        row(listOf(MARGIN to s(R.string.stmt_summary_purchased), COL_3 to formatMoney(account.purchasedCents)), body)
        row(listOf(MARGIN to s(R.string.stmt_summary_paid), COL_3 to formatMoney(account.paidCents)), body)
        val owed = account.creditCents > 0
        row(
            listOf(
                MARGIN to s(if (owed) R.string.acc_credit else R.string.acc_debt),
                COL_3 to formatMoney(if (owed) account.creditCents else account.debtCents),
            ),
            paint(12f, bold = true, color = red),
        )

        sheet.finish()
        val dir = File(context.cacheDir, "statements").also { it.mkdirs() }
        val safeName = account.supplier.name.filter { it.isLetterOrDigit() }.ifEmpty { "supplier" }
        val file = File(dir, "statement-$safeName.pdf")
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }
}
