package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MomsKitchenUiState
import com.example.ui.SummaryPeriodMode
import com.example.ui.components.SegmentedFilterRow
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors
import java.time.YearMonth

@Composable
fun MonthlySummaryScreen(
    uiState: MomsKitchenUiState,
    onSelectPeriodMode: (SummaryPeriodMode) -> Unit,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDailyDate: (String) -> Unit,
    onShareDailyReport: () -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectYearMonth: (YearMonth) -> Unit,
    onOpenSheetsSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = uiState.monthlySummary
    val daily = uiState.dailySummary
    var showMonthDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Daily / Monthly Segmented Switcher
        item {
            SegmentedFilterRow(
                options = listOf(
                    SummaryPeriodMode.Daily to "Daily Report",
                    SummaryPeriodMode.Monthly to "Monthly Report"
                ),
                selected = uiState.summaryPeriodMode,
                onSelect = onSelectPeriodMode,
                tagPrefix = "summary_mode"
            )
        }

        if (uiState.summaryPeriodMode == SummaryPeriodMode.Daily) {
            item {
                DailyReportHeader(
                    daily = daily,
                    onPreviousDay = onPreviousDay,
                    onNextDay = onNextDay,
                    onSelectDate = onSelectDailyDate
                )
            }

            item {
                DailyProfitCard(
                    daily = daily,
                    onShareDailyReport = onShareDailyReport
                )
            }

            item {
                PaymentMethodBreakdownCard(
                    title = "Daily Payment Reconciliation",
                    items = daily.paymentBreakdown
                )
            }

            item {
                TopDishesCard(
                    title = "Top-Selling Dishes Today",
                    dishes = daily.topDishes,
                    emptyMessage = "No dishes sold on this date yet."
                )
            }

            item {
                PeakHoursCard(
                    peakHourLabel = daily.peakHourLabel,
                    hourly = daily.hourlyBreakdown
                )
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.monthly_analytics),
                            style = MaterialTheme.typography.titleLarge,
                            color = KitchenColors.Slate900
                        )
                        Text(
                            text = stringResource(R.string.monthly_analytics_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = KitchenColors.Slate500
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(KitchenColors.White)
                            .border(1.dp, KitchenColors.Slate200, RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPreviousMonth,
                            modifier = Modifier.testTag("month_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronLeft,
                                contentDescription = "Previous month",
                                tint = KitchenColors.Slate700
                            )
                        }
                        Text(
                            text = summary.yearMonth,
                            style = MaterialTheme.typography.labelMedium,
                            color = KitchenColors.Slate800,
                            modifier = Modifier
                                .clickable { showMonthDialog = true }
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("month_picker_button")
                        )
                        IconButton(
                            onClick = onNextMonth,
                            modifier = Modifier.testTag("month_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Next month",
                                tint = KitchenColors.Slate700
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
                    border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.report_period),
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Slate400
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(KitchenColors.Slate100)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = summary.monthLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = KitchenColors.Slate700,
                                    modifier = Modifier.testTag("summary_month_label")
                                )
                            }
                        }

                        HorizontalDivider(color = KitchenColors.Slate100)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = KitchenColors.Emerald50.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, KitchenColors.Emerald100)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowCircleUp,
                                            contentDescription = null,
                                            tint = KitchenColors.Emerald700,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.total_earnings),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KitchenColors.Emerald700
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = formatLe(summary.totalEarnings),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KitchenColors.Emerald800,
                                        modifier = Modifier.testTag("monthly_total_earnings")
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = KitchenColors.Rose50.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, KitchenColors.Rose100)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ArrowCircleDown,
                                            contentDescription = null,
                                            tint = KitchenColors.Rose700,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.total_expenditure),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KitchenColors.Rose700
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = formatLe(summary.totalExpense),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = KitchenColors.Rose800,
                                        modifier = Modifier.testTag("monthly_total_expense")
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(KitchenColors.Slate900)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.net_monthly_profit),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KitchenColors.Slate400
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatLe(summary.netProfit),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = KitchenColors.White,
                                    modifier = Modifier.testTag("monthly_net_profit")
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = stringResource(R.string.profit_margin),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KitchenColors.Slate400
                                )
                                Text(
                                    text = summary.profitMarginFormatted,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = KitchenColors.Amber400,
                                    modifier = Modifier.testTag("monthly_profit_margin")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.transaction_counts),
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Slate500
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = KitchenColors.Slate50,
                                    border = BorderStroke(1.dp, KitchenColors.Slate100)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.sales_entries),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KitchenColors.Slate500
                                        )
                                        Text(
                                            text = summary.salesCount.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = KitchenColors.Slate800
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = KitchenColors.Slate50,
                                    border = BorderStroke(1.dp, KitchenColors.Slate100)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.expense_entries),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = KitchenColors.Slate500
                                        )
                                        Text(
                                            text = summary.expenseCount.toString(),
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = KitchenColors.Slate800
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = KitchenColors.Slate100)

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.expense_breakdown_title),
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Slate500
                            )

                            if (summary.categoryBreakdown.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.no_expenses_month),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KitchenColors.Slate400,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            } else {
                                summary.categoryBreakdown.forEach { item ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = KitchenColors.Slate700
                                            )
                                            Text(
                                                text = "${formatLe(item.amount)} (${item.percentage}%)",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = KitchenColors.Rose700
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(CircleShape)
                                                .background(KitchenColors.Slate100)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth((item.percentage / 100f).coerceIn(0f, 1f))
                                                    .height(8.dp)
                                                    .clip(CircleShape)
                                                    .background(KitchenColors.Rose500)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                PaymentMethodBreakdownCard(
                    title = "Monthly Payment Methods",
                    items = summary.paymentBreakdown
                )
            }

            item {
                TopDishesCard(
                    title = "Top Monthly Dishes",
                    dishes = summary.topDishes,
                    emptyMessage = "No dishes recorded for this month."
                )
            }
        }

        // Spreadsheet Synced Banner
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(KitchenColors.Amber500, KitchenColors.Orange500)
                        )
                    )
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.spreadsheet_synced),
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.White
                    )
                    Text(
                        text = if (uiState.pendingSyncCount > 0) {
                            "${uiState.pendingSyncCount} offline change(s) ready to merge"
                        } else {
                            stringResource(R.string.spreadsheet_synced_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Amber100
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onOpenSheetsSync,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("summary_configure_sheets_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KitchenColors.White,
                        contentColor = KitchenColors.Amber700
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.TableChart,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.configure_sheets),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }

    if (showMonthDialog) {
        val currentYm = runCatching { YearMonth.parse(summary.yearMonth) }
            .getOrElse { YearMonth.now() }
        MonthYearPickerDialog(
            initialYearMonth = currentYm,
            onDismiss = { showMonthDialog = false },
            onSelect = {
                onSelectYearMonth(it)
                showMonthDialog = false
            }
        )
    }
}

@Composable
private fun MonthYearPickerDialog(
    initialYearMonth: YearMonth,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(initialYearMonth.year) }
    val monthNames = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedYear-- }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous year")
                }
                Text(
                    text = selectedYear.toString(),
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { selectedYear++ }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next year")
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (rowIdx in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (colIdx in 0 until 3) {
                            val monthNum = rowIdx * 3 + colIdx + 1
                            val isSelected = selectedYear == initialYearMonth.year &&
                                monthNum == initialYearMonth.monthValue
                            Surface(
                                onClick = { onSelect(YearMonth.of(selectedYear, monthNum)) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) KitchenColors.Amber500 else KitchenColors.Slate100
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = monthNames[monthNum - 1],
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) KitchenColors.White else KitchenColors.Slate800
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = KitchenColors.Slate600)
            }
        }
    )
}
