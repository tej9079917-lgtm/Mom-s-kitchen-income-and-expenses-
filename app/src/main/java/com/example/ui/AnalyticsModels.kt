package com.example.ui

import com.example.data.local.AppDefaults
import com.example.data.local.TransactionEntity
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class TxDatePreset {
    All,
    Today,
    Last7Days,
    ThisMonth,
    Custom
}

enum class SummaryPeriodMode {
    Daily,
    Monthly
}

data class CategoryBreakdownItem(
    val category: String,
    val amount: Double,
    val percentage: Int
)

data class PaymentMethodBreakdown(
    val method: String,
    val amount: Double,
    val count: Int,
    val percentage: Int
)

data class TopDishItem(
    val name: String,
    val qty: Int,
    val estimatedRevenue: Double,
    val sharePercent: Int
)

data class PeakHourBucket(
    val hour24: Int,
    val label: String,
    val salesTotal: Double,
    val orderCount: Int,
    val barFraction: Float
)

data class ReceiptLineItem(
    val name: String,
    val qty: Int,
    val unitPrice: Double? = null,
    val lineTotal: Double? = null
)

data class SaleReceiptData(
    val receiptNumber: String,
    val date: String,
    val time: String?,
    val items: List<ReceiptLineItem>,
    val productSummary: String,
    val totalQty: Int,
    val grandTotal: Double,
    val paymentMethod: String,
    val cashReceived: Double? = null,
    val changeDue: Double? = null
)

data class DailySummaryState(
    val date: String,
    val dateLabel: String,
    val totalSales: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val profitMarginFormatted: String,
    val salesCount: Int,
    val expenseCount: Int,
    val paymentBreakdown: List<PaymentMethodBreakdown>,
    val topDishes: List<TopDishItem>,
    val hourlyBreakdown: List<PeakHourBucket>,
    val peakHourLabel: String?
)

data class MonthlySummaryState(
    val yearMonth: String,
    val monthLabel: String,
    val totalEarnings: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val profitMarginFormatted: String,
    val salesCount: Int,
    val expenseCount: Int,
    val categoryBreakdown: List<CategoryBreakdownItem>,
    val paymentBreakdown: List<PaymentMethodBreakdown> = emptyList(),
    val topDishes: List<TopDishItem> = emptyList()
)

object KitchenAnalytics {
    private val multiItemRegex = Regex("^(\\d+)\\s*[xX×]\\s*(.+)$")

    fun computeDailySummary(
        transactions: List<TransactionEntity>,
        selectedDate: LocalDate
    ): DailySummaryState {
        val dateStr = selectedDate.toString()
        val dateLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))
        val dayTx = transactions.filter { it.date == dateStr }
        val sales = dayTx.filter { it.type == "sale" }
        val expenses = dayTx.filter { it.type == "expense" }

        val totalSales = sales.sumOf { it.amount }
        val totalExpense = expenses.sumOf { it.amount }
        val netProfit = totalSales - totalExpense
        val marginFormatted = if (totalSales > 0.0) {
            String.format(Locale.US, "%.1f%%", (netProfit / totalSales) * 100.0)
        } else {
            "0%"
        }

        val paymentBreakdown = buildPaymentBreakdown(sales, totalSales)
        val topDishes = buildTopDishes(sales)
        val hourly = buildHourlyBreakdown(sales)
        val peakHour = hourly.maxByOrNull { it.salesTotal }?.takeIf { it.salesTotal > 0.0 }?.label

        return DailySummaryState(
            date = dateStr,
            dateLabel = dateLabel,
            totalSales = totalSales,
            totalExpense = totalExpense,
            netProfit = netProfit,
            profitMarginFormatted = marginFormatted,
            salesCount = sales.size,
            expenseCount = expenses.size,
            paymentBreakdown = paymentBreakdown,
            topDishes = topDishes,
            hourlyBreakdown = hourly,
            peakHourLabel = peakHour
        )
    }

    fun computeMonthlySummary(
        transactions: List<TransactionEntity>,
        selectedMonth: YearMonth
    ): MonthlySummaryState {
        val ymStr = selectedMonth.toString()
        val monthLabel = selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US))
        val monthTx = transactions.filter { it.date.startsWith(ymStr) }
        val sales = monthTx.filter { it.type == "sale" }
        val expenses = monthTx.filter { it.type == "expense" }

        val totalEarnings = sales.sumOf { it.amount }
        val totalExpense = expenses.sumOf { it.amount }
        val netProfit = totalEarnings - totalExpense
        val marginFormatted = if (totalEarnings > 0.0) {
            String.format(Locale.US, "%.1f%%", (netProfit / totalEarnings) * 100.0)
        } else {
            "0%"
        }

        val categoryTotals = linkedMapOf<String, Double>()
        expenses.forEach { t ->
            val cat = t.category?.takeIf { it.isNotBlank() } ?: "Uncategorized"
            categoryTotals[cat] = (categoryTotals[cat] ?: 0.0) + t.amount
        }
        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (cat, amt) ->
                val pct = if (totalExpense > 0.0) ((amt / totalExpense) * 100.0).roundToInt() else 0
                CategoryBreakdownItem(category = cat, amount = amt, percentage = pct)
            }

        return MonthlySummaryState(
            yearMonth = ymStr,
            monthLabel = monthLabel,
            totalEarnings = totalEarnings,
            totalExpense = totalExpense,
            netProfit = netProfit,
            profitMarginFormatted = marginFormatted,
            salesCount = sales.size,
            expenseCount = expenses.size,
            categoryBreakdown = breakdown,
            paymentBreakdown = buildPaymentBreakdown(sales, totalEarnings),
            topDishes = buildTopDishes(sales)
        )
    }

    fun buildPaymentBreakdown(
        sales: List<TransactionEntity>,
        totalSales: Double
    ): List<PaymentMethodBreakdown> {
        val totals = linkedMapOf<String, Pair<Double, Int>>()
        AppDefaults.paymentMethods.forEach { method ->
            totals[method] = 0.0 to 0
        }
        sales.forEach { sale ->
            val method = sale.paymentMethod?.takeIf { it.isNotBlank() }
                ?: AppDefaults.DEFAULT_PAYMENT_METHOD
            val current = totals[method] ?: (0.0 to 0)
            totals[method] = (current.first + sale.amount) to (current.second + 1)
        }
        return totals.entries.map { (method, pair) ->
            val (amt, count) = pair
            val pct = if (totalSales > 0.0) ((amt / totalSales) * 100.0).roundToInt() else 0
            PaymentMethodBreakdown(method = method, amount = amt, count = count, percentage = pct)
        }
    }

    fun buildTopDishes(sales: List<TransactionEntity>, limit: Int = 6): List<TopDishItem> {
        val dishStats = linkedMapOf<String, Pair<Int, Double>>()
        val canonicalNames = linkedMapOf<String, String>()

        sales.forEach { sale ->
            val parsed = parseSaleDishes(sale.product, sale.qty)
            val totalParsedQty = parsed.sumOf { it.second }.coerceAtLeast(1)
            parsed.forEach { (dishName, qty) ->
                val clean = dishName.trim()
                if (clean.isNotEmpty()) {
                    val key = clean.lowercase(Locale.ROOT)
                    if (key !in canonicalNames) canonicalNames[key] = clean
                    val share = sale.amount * (qty.toDouble() / totalParsedQty.toDouble())
                    val prev = dishStats[key] ?: (0 to 0.0)
                    dishStats[key] = (prev.first + qty) to (prev.second + share)
                }
            }
        }

        val sorted = dishStats.entries
            .sortedWith(compareByDescending<Map.Entry<String, Pair<Int, Double>>> { it.value.first }
                .thenByDescending { it.value.second })
            .take(limit)

        val maxQty = sorted.maxOfOrNull { it.value.first }?.coerceAtLeast(1) ?: 1
        return sorted.map { (key, stats) ->
            TopDishItem(
                name = canonicalNames[key] ?: key,
                qty = stats.first,
                estimatedRevenue = stats.second,
                sharePercent = ((stats.first.toDouble() / maxQty.toDouble()) * 100.0).roundToInt()
            )
        }
    }

    fun parseSaleDishes(product: String, fallbackQty: Int): List<Pair<String, Int>> {
        val trimmed = product.trim()
        if (trimmed.isEmpty()) return emptyList()
        if (trimmed.startsWith("Tab Payment (") || trimmed.startsWith("Partial Tab Payment (")) {
            return listOf("Tab Settlements" to fallbackQty.coerceAtLeast(1))
        }
        val parts = trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parts.size == 1) {
            val match = multiItemRegex.matchEntire(parts[0])
            return if (match != null) {
                val qty = match.groupValues[1].toIntOrNull()?.coerceAtLeast(1) ?: fallbackQty
                listOf(match.groupValues[2].trim() to qty)
            } else {
                listOf(parts[0] to fallbackQty.coerceAtLeast(1))
            }
        }
        return parts.map { part ->
            val match = multiItemRegex.matchEntire(part)
            if (match != null) {
                val qty = match.groupValues[1].toIntOrNull()?.coerceAtLeast(1) ?: 1
                match.groupValues[2].trim() to qty
            } else {
                part to 1
            }
        }
    }

    fun buildHourlyBreakdown(sales: List<TransactionEntity>): List<PeakHourBucket> {
        val byHour = mutableMapOf<Int, Pair<Double, Int>>()
        sales.forEach { sale ->
            val hour = parseHour24(sale.time) ?: return@forEach
            val prev = byHour[hour] ?: (0.0 to 0)
            byHour[hour] = (prev.first + sale.amount) to (prev.second + 1)
        }
        if (byHour.isEmpty()) return emptyList()

        val maxSales = byHour.values.maxOfOrNull { it.first }?.coerceAtLeast(0.01) ?: 1.0
        return byHour.entries
            .sortedBy { it.key }
            .map { (hour, pair) ->
                val startLabel = formatHourLabel(hour)
                val endLabel = formatHourLabel((hour + 1) % 24)
                PeakHourBucket(
                    hour24 = hour,
                    label = "$startLabel - $endLabel",
                    salesTotal = pair.first,
                    orderCount = pair.second,
                    barFraction = (pair.first / maxSales).toFloat().coerceIn(0.08f, 1f)
                )
            }
    }

    private fun parseHour24(time: String?): Int? {
        if (time.isNullOrBlank()) return null
        val trimmed = time.trim()
        runCatching {
            return LocalTime.parse(trimmed, DateTimeFormatter.ofPattern("HH:mm", Locale.US)).hour
        }
        runCatching {
            return LocalTime.parse(trimmed.uppercase(Locale.US), DateTimeFormatter.ofPattern("h:mm a", Locale.US)).hour
        }
        val colonIdx = trimmed.indexOf(':')
        if (colonIdx > 0) {
            return trimmed.substring(0, colonIdx).toIntOrNull()?.takeIf { it in 0..23 }
        }
        return null
    }

    private fun formatHourLabel(hour24: Int): String {
        val h = hour24 % 24
        return when {
            h == 0 -> "12 AM"
            h < 12 -> "$h AM"
            h == 12 -> "12 PM"
            else -> "${h - 12} PM"
        }
    }

    fun formatReceiptFromTransaction(tx: TransactionEntity): SaleReceiptData {
        val parsed = parseSaleDishes(tx.product, tx.qty)
        val lineItems = if (parsed.size == 1 && tx.qty > 0) {
            val unitPrice = tx.amount / tx.qty.toDouble()
            listOf(
                ReceiptLineItem(
                    name = parsed.first().first,
                    qty = tx.qty,
                    unitPrice = unitPrice,
                    lineTotal = tx.amount
                )
            )
        } else {
            parsed.map { (name, qty) ->
                ReceiptLineItem(name = name, qty = qty, unitPrice = null, lineTotal = null)
            }
        }
        return SaleReceiptData(
            receiptNumber = "MK-${tx.id.toString().takeLast(6)}",
            date = tx.date,
            time = tx.time,
            items = lineItems,
            productSummary = tx.product,
            totalQty = tx.qty,
            grandTotal = tx.amount,
            paymentMethod = tx.paymentMethod?.takeIf { it.isNotBlank() }
                ?: AppDefaults.DEFAULT_PAYMENT_METHOD
        )
    }

    fun formatDailyReportShareText(daily: DailySummaryState): String {
        val sb = StringBuilder()
        sb.appendLine("MOM'S KITCHEN — DAILY CLOSING REPORT")
        sb.appendLine("Date: ${daily.dateLabel}")
        sb.appendLine("--------------------------------")
        sb.appendLine("Total Sales (${daily.salesCount}): ${formatLePlain(daily.totalSales)}")
        sb.appendLine("Total Expenses (${daily.expenseCount}): ${formatLePlain(daily.totalExpense)}")
        sb.appendLine("Net Profit: ${formatLePlain(daily.netProfit)} (${daily.profitMarginFormatted})")
        sb.appendLine()
        sb.appendLine("Payment Breakdown:")
        daily.paymentBreakdown.forEach { pm ->
            sb.appendLine("- ${pm.method}: ${formatLePlain(pm.amount)} (${pm.count} orders)")
        }
        if (daily.topDishes.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Top Dishes:")
            daily.topDishes.take(5).forEachIndexed { idx, dish ->
                sb.appendLine("${idx + 1}. ${dish.name} — ${dish.qty}x (~${formatLePlain(dish.estimatedRevenue)})")
            }
        }
        if (!daily.peakHourLabel.isNullOrBlank()) {
            sb.appendLine()
            sb.appendLine("Peak Sales Hour: ${daily.peakHourLabel}")
        }
        return sb.toString().trim()
    }

    private fun formatLePlain(amount: Double): String = String.format(Locale.US, "Le %.2f", amount)
}
