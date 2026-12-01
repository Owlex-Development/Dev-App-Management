package com.owlex.devmanager.ui.screens.suppliers

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.owlex.devmanager.R
import com.owlex.devmanager.domain.model.SupplierAccount
import com.owlex.devmanager.domain.model.SupplierStatement
import com.owlex.devmanager.ui.formatDate
import com.owlex.devmanager.ui.formatMoney
import com.owlex.devmanager.ui.formatQuantity

/** Builds a simple statement page (latest purchases and payments) and sends it to the system print dialog. */
object StatementPrinter {
    // Kept so the page is not garbage collected before printing starts.
    private var page: WebView? = null

    fun print(context: Context, account: SupplierAccount, statement: SupplierStatement) {
        val html = buildHtml(context, account, statement)
        val web = WebView(context)
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                val name = context.getString(R.string.stmt_title) + " - " + account.supplier.name
                val manager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                manager.print(name, view.createPrintDocumentAdapter(name), PrintAttributes.Builder().build())
                page = null
            }
        }
        page = web
        web.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun escape(text: String) = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

    private fun buildHtml(context: Context, account: SupplierAccount, statement: SupplierStatement): String {
        fun s(id: Int) = context.getString(id)
        val purchases = statement.purchases.joinToString("") { p ->
            val lines = p.items.joinToString("") {
                "<div>${escape(it.name)} × ${formatQuantity(it.quantity)} @ ${formatMoney(it.unitCostCents)}</div>"
            }
            "<tr><td>${formatDate(p.dateMillis)}</td><td>${formatMoney(p.totalCents)}</td><td>${formatMoney(p.paidCents)}</td></tr>" +
                if (lines.isEmpty()) "" else "<tr><td colspan='3' class='items'>$lines</td></tr>"
        }.ifEmpty { "<tr><td colspan='3'>${s(R.string.stmt_none)}</td></tr>" }
        val payments = statement.payments.joinToString("") {
            "<tr><td>${formatDate(it.dateMillis)}</td><td>${formatMoney(it.amountCents)}</td></tr>"
        }.ifEmpty { "<tr><td colspan='2'>${s(R.string.stmt_none)}</td></tr>" }
        return """
            <html dir="${if (context.resources.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL) "rtl" else "ltr"}"><head><meta charset="utf-8"><style>
            body{font-family:sans-serif;color:#111;padding:16px}
            h1{font-size:22px;margin:0 0 4px} h2{font-size:16px;margin:20px 0 6px}
            table{width:100%;border-collapse:collapse} td,th{border-bottom:1px solid #ccc;padding:6px;text-align:start;font-size:14px}
            .debt{color:#b91c1c;font-weight:bold} .items{color:#555;font-size:12px;padding-inline-start:16px}
            </style></head><body>
            <h1>${s(R.string.stmt_title)}</h1>
            <div>${escape(account.supplier.name)}${account.supplier.phone?.let { " · " + escape(it) } ?: ""}</div>
            <h2>${s(R.string.stmt_purchases)}</h2>
            <table><tr><th>${s(R.string.stmt_date)}</th><th>${s(R.string.stmt_total)}</th><th>${s(R.string.stmt_paid)}</th></tr>$purchases</table>
            <h2>${s(R.string.stmt_payments)}</h2>
            <table><tr><th>${s(R.string.stmt_date)}</th><th>${s(R.string.stmt_amount)}</th></tr>$payments</table>
            <h2>${s(R.string.stmt_summary)}</h2>
            <table>
            <tr><td>${s(R.string.stmt_summary_purchased)}</td><td>${formatMoney(account.purchasedCents)}</td></tr>
            <tr><td>${s(R.string.stmt_summary_paid)}</td><td>${formatMoney(account.paidCents)}</td></tr>
            <tr><td>${s(if (account.creditCents > 0) R.string.acc_credit else R.string.acc_debt)}</td>
            <td class="debt">${formatMoney(if (account.creditCents > 0) account.creditCents else account.debtCents)}</td></tr>
            </table></body></html>
        """.trimIndent()
    }
}
