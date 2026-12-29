package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.ArrowCircleUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DailySummaryState
import com.example.ui.PaymentMethodBreakdown
import com.example.ui.PeakHourBucket
import com.example.ui.TopDishItem
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyReportHeader(
    daily: DailySummaryState,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Daily Closing Report",
                style = MaterialTheme.typography.titleLarge,
                color = KitchenColors.Slate900
            )
            Text(
                text = "Cash reconciliation, top dishes & peak hours",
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
                onClick = onPreviousDay,
                modifier = Modifier.testTag("daily_prev_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = "Previous day",
                    tint = KitchenColors.Slate700
                )
            }
            Text(
                text = daily.date,
                style = MaterialTheme.typography.labelMedium,
                color = KitchenColors.Slate800,
                modifier = Modifier
                    .clickable { showDatePicker = true }
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .testTag("daily_date_picker_button")
            )
            IconButton(
                onClick = onNextDay,
                modifier = Modifier.testTag("daily_next_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Next day",
                    tint = KitchenColors.Slate700
                )
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(daily.date) {
            runCatching {
                LocalDate.parse(daily.date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrElse { System.currentTimeMillis() }
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                            onSelectDate(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = KitchenColors.Amber600)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = KitchenColors.Slate600)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
fun DailyProfitCard(
    daily: DailySummaryState,
    onShareDailyReport: () -> Unit
) {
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
                    text = "REPORT DATE",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Slate400
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KitchenColors.Amber50)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = daily.dateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Amber800,
                        modifier = Modifier.testTag("daily_date_label")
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
                                text = "Day Sales (${daily.salesCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = KitchenColors.Emerald700
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatLe(daily.totalSales),
                            style = MaterialTheme.typography.titleMedium,
                            color = KitchenColors.Emerald800,
                            modifier = Modifier.testTag("daily_total_sales")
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
                                text = "Day Expenses (${daily.expenseCount})",
                                style = MaterialTheme.typography.labelSmall,
                                color = KitchenColors.Rose700
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = formatLe(daily.totalExpense),
                            style = MaterialTheme.typography.titleMedium,
                            color = KitchenColors.Rose800,
                            modifier = Modifier.testTag("daily_total_expense")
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
                        text = "NET DAILY PROFIT",
                        style = MaterialTheme.typography.labelSmall,
                        color = KitchenColors.Slate400
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatLe(daily.netProfit),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KitchenColors.White,
                        modifier = Modifier.testTag("daily_net_profit")
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Profit Margin",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400
                    )
                    Text(
                        text = daily.profitMarginFormatted,
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Amber400
                    )
                }
            }

            Button(
                onClick = onShareDailyReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("share_daily_report_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Emerald600,
                    contentColor = KitchenColors.White
                )
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Daily Closing Report (WhatsApp / Text)", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun PaymentMethodBreakdownCard(
    title: String,
    items: List<PaymentMethodBreakdown>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Payments,
                    contentDescription = null,
                    tint = KitchenColors.Emerald600,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = KitchenColors.Slate900
                )
            }

            items.forEach { pm ->
                val barColor = when (pm.method) {
                    "Orange Money" -> KitchenColors.Orange500
                    "Afrimoney" -> KitchenColors.Amber500
                    "Bank Transfer" -> KitchenColors.Slate700
                    else -> KitchenColors.Emerald600
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pm.method} (${pm.count})",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = KitchenColors.Slate700
                        )
                        Text(
                            text = "${formatLe(pm.amount)} (${pm.percentage}%)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = KitchenColors.Slate900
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
                                .fillMaxWidth((pm.percentage / 100f).coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopDishesCard(
    title: String,
    dishes: List<TopDishItem>,
    emptyMessage: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Restaurant,
                    contentDescription = null,
                    tint = KitchenColors.Amber600,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = KitchenColors.Slate900
                )
            }

            if (dishes.isEmpty()) {
                Text(
                    text = emptyMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = KitchenColors.Slate400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                dishes.forEachIndexed { idx, dish ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (idx == 0) KitchenColors.Amber100 else KitchenColors.Slate100)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (idx == 0) KitchenColors.Amber900 else KitchenColors.Slate600
                                    )
                                }
                                Text(
                                    text = dish.name,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = KitchenColors.Slate800,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${dish.qty}x • ${formatLe(dish.estimatedRevenue)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = KitchenColors.Emerald700
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(KitchenColors.Slate100)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((dish.sharePercent / 100f).coerceIn(0.06f, 1f))
                                    .height(7.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) KitchenColors.Amber500 else KitchenColors.Emerald600)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeakHoursCard(
    peakHourLabel: String?,
    hourly: List<PeakHourBucket>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = KitchenColors.Slate700,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Peak Sales Hours",
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Slate900
                    )
                }

                if (!peakHourLabel.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KitchenColors.Amber100)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Peak: $peakHourLabel",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = KitchenColors.Amber900
                        )
                    }
                }
            }

            if (hourly.isEmpty()) {
                Text(
                    text = "No timed sales recorded for this date yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KitchenColors.Slate400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                hourly.forEach { bucket ->
                    val isPeak = bucket.label == peakHourLabel
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${bucket.label} (${bucket.orderCount} ${if (bucket.orderCount == 1) "order" else "orders"})",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isPeak) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isPeak) KitchenColors.Amber800 else KitchenColors.Slate700
                            )
                            Text(
                                text = formatLe(bucket.salesTotal),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isPeak) KitchenColors.Amber800 else KitchenColors.Slate900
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
                                    .fillMaxWidth(bucket.barFraction)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isPeak) KitchenColors.Amber500 else KitchenColors.Slate700)
                            )
                        }
                    }
                }
            }
        }
    }
}
