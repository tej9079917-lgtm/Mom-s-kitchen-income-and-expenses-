package com.example.ui

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.ui.components.formatDisplayTime
import com.example.ui.components.formatLe
import java.lang.ref.WeakReference

object ReceiptPrinter {
    // Keep a weak reference only while print document is preparing
    private var activeWebViewRef: WeakReference<WebView>? = null

    fun buildReceiptShareText(
        receipt: SaleReceiptData,
        shopTagline: String,
        shopPhone: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("MOM'S KITCHEN")
        if (shopTagline.isNotBlank()) sb.appendLine(shopTagline.trim())
        if (shopPhone.isNotBlank()) sb.appendLine("Tel: ${shopPhone.trim()}")
        sb.appendLine("--------------------------------")
        sb.appendLine("Receipt #: ${receipt.receiptNumber}")
        val displayTime = formatDisplayTime(receipt.time)
        sb.appendLine(
            if (displayTime != null) "Date: ${receipt.date} at $displayTime"
            else "Date: ${receipt.date}"
        )
        sb.appendLine("Payment: ${receipt.paymentMethod}")
        sb.appendLine("--------------------------------")
        if (receipt.items.isNotEmpty()) {
            receipt.items.forEach { item ->
                val totalStr = item.lineTotal?.let { " — ${formatLe(it)}" } ?: ""
                sb.appendLine("${item.qty}x ${item.name}$totalStr")
            }
        } else {
            sb.appendLine("${receipt.totalQty}x ${receipt.productSummary}")
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("TOTAL: ${formatLe(receipt.grandTotal)}")
        if (receipt.cashReceived != null) {
            sb.appendLine("Cash Tendered: ${formatLe(receipt.cashReceived)}")
            val change = receipt.changeDue ?: (receipt.cashReceived - receipt.grandTotal)
            if (change >= 0.0) {
                sb.appendLine("Change Due: ${formatLe(change)}")
            }
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("Thank you for dining with Mom's Kitchen!")
        return sb.toString().trim()
    }

    fun buildReceiptHtml(
        receipt: SaleReceiptData,
        shopTagline: String,
        shopPhone: String
    ): String {
        val displayTime = formatDisplayTime(receipt.time)
        val dateTimeLine = if (displayTime != null) "${receipt.date} • $displayTime" else receipt.date
        val rowsHtml = if (receipt.items.isNotEmpty()) {
            receipt.items.joinToString("") { item ->
                val safeName = escapeHtml(item.name)
                val priceCol = item.lineTotal?.let { formatLe(it) } ?: "—"
                val subMeta = if (item.unitPrice != null) {
                    "<div class='sub'>${formatLe(item.unitPrice)} × ${item.qty}</div>"
                } else {
                    "<div class='sub'>Qty: ${item.qty}</div>"
                }
                """
                <tr>
                    <td>
                        <div class='item-name'>$safeName</div>
                        $subMeta
                    </td>
                    <td class='amt'>$priceCol</td>
                </tr>
                """.trimIndent()
            }
        } else {
            """
            <tr>
                <td>
                    <div class='item-name'>${escapeHtml(receipt.productSummary)}</div>
                    <div class='sub'>Qty: ${receipt.totalQty}</div>
                </td>
                <td class='amt'>${formatLe(receipt.grandTotal)}</td>
            </tr>
            """.trimIndent()
        }

        val cashHtml = if (receipt.cashReceived != null) {
            val change = receipt.changeDue ?: (receipt.cashReceived - receipt.grandTotal)
            val changeRow = if (change >= 0.0) {
                "<div class='summary-row'><span>Change Due</span><span>${formatLe(change)}</span></div>"
            } else {
                ""
            }
            """
            <div class='summary-row'><span>Cash Tendered</span><span>${formatLe(receipt.cashReceived)}</span></div>
            $changeRow
            """.trimIndent()
        } else {
            ""
        }

        val phoneHtml = if (shopPhone.isNotBlank()) {
            "<div class='meta'>Tel: ${escapeHtml(shopPhone)}</div>"
        } else {
            ""
        }
        val taglineHtml = if (shopTagline.isNotBlank()) {
            "<div class='meta'>${escapeHtml(shopTagline)}</div>"
        } else {
            ""
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8" />
                <style>
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                        color: #0f172a;
                        margin: 0;
                        padding: 16px;
                        max-width: 320px;
                    }
                    .header { text-align: center; border-bottom: 1px dashed #94a3b8; padding-bottom: 10px; margin-bottom: 10px; }
                    .title { font-size: 20px; font-weight: 800; letter-spacing: 0.4px; }
                    .meta { font-size: 12px; color: #475569; margin-top: 2px; }
                    .badge {
                        display: inline-block;
                        margin-top: 6px;
                        padding: 3px 10px;
                        border-radius: 999px;
                        background: #ecfdf5;
                        color: #047857;
                        font-size: 11px;
                        font-weight: 700;
                    }
                    .info { font-size: 12px; margin-bottom: 10px; border-bottom: 1px dashed #94a3b8; padding-bottom: 8px; }
                    .info-row { display: flex; justify-content: space-between; margin: 2px 0; }
                    table { width: 100%; border-collapse: collapse; margin-bottom: 10px; }
                    td { padding: 5px 0; vertical-align: top; }
                    .item-name { font-size: 13px; font-weight: 600; }
                    .sub { font-size: 11px; color: #64748b; }
                    .amt { text-align: right; font-size: 13px; font-weight: 700; white-space: nowrap; }
                    .totals { border-top: 1px dashed #94a3b8; padding-top: 8px; }
                    .summary-row { display: flex; justify-content: space-between; font-size: 12px; margin: 3px 0; color: #334155; }
                    .grand-total { display: flex; justify-content: space-between; font-size: 16px; font-weight: 800; margin: 6px 0; color: #0f172a; }
                    .footer { text-align: center; margin-top: 14px; padding-top: 8px; border-top: 1px dashed #94a3b8; font-size: 11px; color: #64748b; }
                </style>
            </head>
            <body>
                <div class="header">
                    <div class="title">MOM'S KITCHEN</div>
                    $taglineHtml
                    $phoneHtml
                    <div class="badge">${escapeHtml(receipt.paymentMethod)}</div>
                </div>
                <div class="info">
                    <div class="info-row"><span>Receipt #</span><strong>${escapeHtml(receipt.receiptNumber)}</strong></div>
                    <div class="info-row"><span>Date</span><span>${escapeHtml(dateTimeLine)}</span></div>
                    <div class="info-row"><span>Items</span><span>${receipt.totalQty}</span></div>
                </div>
                <table>$rowsHtml</table>
                <div class="totals">
                    <div class="grand-total"><span>GRAND TOTAL</span><span>${formatLe(receipt.grandTotal)}</span></div>
                    $cashHtml
                </div>
                <div class="footer">Thank you for your patronage!</div>
            </body>
            </html>
        """.trimIndent()
    }

    fun printReceiptHtml(
        context: Context,
        receipt: SaleReceiptData,
        shopTagline: String,
        shopPhone: String
    ) {
        val webView = WebView(context)
        activeWebViewRef = WeakReference(webView)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val jobName = "MomsKitchen_Receipt_${receipt.receiptNumber}"
                    val printAdapter = view.createPrintDocumentAdapter(jobName)
                    printManager.print(
                        jobName,
                        printAdapter,
                        PrintAttributes.Builder().build()
                    )
                }
                activeWebViewRef = null
            }
        }
        val html = buildReceiptHtml(receipt, shopTagline, shopPhone)
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
}
