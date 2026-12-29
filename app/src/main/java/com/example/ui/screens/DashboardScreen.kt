package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.TransactionEntity
import com.example.ui.MomsKitchenUiState
import com.example.ui.components.PaymentMethodBadge
import com.example.ui.components.formatDisplayTime
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors

@Composable
fun DashboardScreen(
    uiState: MomsKitchenUiState,
    onAddSale: () -> Unit,
    onAddExpense: () -> Unit,
    onAddBalance: () -> Unit,
    onOpenDailyReport: () -> Unit,
    onRetrySync: () -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit,
    onViewAllBalances: () -> Unit,
    onViewAllTransactions: () -> Unit,
    onMarkBalancePaid: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (uiState.pendingSyncCount > 0) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = KitchenColors.Amber50,
                    border = BorderStroke(1.dp, KitchenColors.Amber200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudQueue,
                                contentDescription = null,
                                tint = KitchenColors.Amber700,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${uiState.pendingSyncCount} offline change(s) queued to merge",
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Amber900
                            )
                        }
                        TextButton(
                            onClick = onRetrySync,
                            modifier = Modifier.testTag("dash_retry_sync_button")
                        ) {
                            Text(
                                text = "Sync Now",
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Amber700
                            )
                        }
                    }
                }
            }
        }

        // 1. Today's Quick Overview Banner
        item {
            TodaySummaryBanner(
                netProfit = uiState.todayNetProfit,
                todaySales = uiState.todaySales,
                todayExpense = uiState.todayExpense,
                onOpenDailyReport = onOpenDailyReport
            )
        }

        // 2. Quick Action Grid (3 columns)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    label = stringResource(R.string.add_sale),
                    iconBg = KitchenColors.Emerald50,
                    iconTint = KitchenColors.Emerald600,
                    onClick = onAddSale,
                    testTag = "dash_add_sale_button",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    label = stringResource(R.string.add_expense),
                    iconBg = KitchenColors.Rose50,
                    iconTint = KitchenColors.Rose600,
                    onClick = onAddExpense,
                    testTag = "dash_add_expense_button",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    label = stringResource(R.string.customer_tab),
                    iconBg = KitchenColors.Amber50,
                    iconTint = KitchenColors.Amber600,
                    onClick = onAddBalance,
                    testTag = "dash_add_balance_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Unpaid Customer Balances Widget
        item {
            UnpaidBalancesWidget(
                balances = uiState.unpaidBalancesTop3,
                onViewAll = onViewAllBalances,
                onMarkPaid = onMarkBalancePaid
            )
        }

        // 4. Recent Activity List
        item {
            RecentTransactionsWidget(
                transactions = uiState.recentTransactionsTop3,
                onViewAll = onViewAllTransactions,
                onOpenReceipt = onOpenReceipt
            )
        }
    }
}

@Composable
private fun TodaySummaryBanner(
    netProfit: Double,
    todaySales: Double,
    todayExpense: Double,
    onOpenDailyReport: () -> Unit
) {
    val isProfitable = netProfit >= 0.0
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(KitchenColors.Slate900, KitchenColors.Slate800)
                )
            )
            .padding(20.dp)
    ) {
        // Subtle ambient amber glow matching the HTML hero card
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 24.dp, y = 24.dp)
                .size(110.dp)
                .clip(CircleShape)
                .background(KitchenColors.Amber500.copy(alpha = 0.12f))
        )

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KitchenColors.Amber400.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.todays_summary),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = KitchenColors.Amber400
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = formatLe(netProfit),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KitchenColors.White,
                        modifier = Modifier.testTag("dash_net_profit_text")
                    )
                    Text(
                        text = stringResource(R.string.net_balance_today),
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isProfitable) KitchenColors.Emerald400.copy(alpha = 0.20f)
                            else KitchenColors.Rose400.copy(alpha = 0.20f)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isProfitable) {
                            stringResource(R.string.profitable)
                        } else {
                            stringResource(R.string.deficit)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isProfitable) KitchenColors.Emerald400 else KitchenColors.Rose400
                    )
                }
            }

            HorizontalDivider(color = KitchenColors.Slate700.copy(alpha = 0.65f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.today_sales),
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatLe(todaySales),
                        style = MaterialTheme.typography.titleMedium,
                        color = KitchenColors.Emerald400,
                        modifier = Modifier.testTag("dash_today_sales_text")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.today_expenses),
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatLe(todayExpense),
                        style = MaterialTheme.typography.titleMedium,
                        color = KitchenColors.Rose400,
                        modifier = Modifier.testTag("dash_today_expense_text")
                    )
                }
            }

            Surface(
                onClick = onOpenDailyReport,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("dash_daily_report_button"),
                shape = RoundedCornerShape(14.dp),
                color = KitchenColors.Amber500.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, KitchenColors.Amber400.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View Daily Report (Top Dishes & Peak Hours)",
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Amber400
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Daily Report",
                        tint = KitchenColors.Amber400,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 92.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = KitchenColors.White,
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f)),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = KitchenColors.Slate700,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UnpaidBalancesWidget(
    balances: List<CustomerBalanceEntity>,
    onViewAll: () -> Unit,
    onMarkPaid: (Long) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = KitchenColors.Amber500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.unpaid_customer_balances),
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Slate800
                    )
                }
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.testTag("dash_view_all_balances")
                ) {
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Amber600
                    )
                }
            }

            if (balances.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_pending_balances),
                    style = MaterialTheme.typography.bodySmall,
                    color = KitchenColors.Slate400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                balances.forEach { balance ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(KitchenColors.Slate50)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = balance.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = KitchenColors.Slate800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${balance.product} (${balance.qty}x)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Normal
                                ),
                                color = KitchenColors.Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatLe(balance.amount),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = KitchenColors.Amber600
                            )
                            Text(
                                text = "Mark Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = KitchenColors.Emerald600,
                                modifier = Modifier
                                    .clickable { onMarkPaid(balance.id) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp)
                                    .testTag("dash_mark_paid_${balance.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentTransactionsWidget(
    transactions: List<TransactionEntity>,
    onViewAll: () -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = KitchenColors.Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.recent_transactions),
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Slate800
                    )
                }
                TextButton(
                    onClick = onViewAll,
                    modifier = Modifier.testTag("dash_view_all_transactions")
                ) {
                    Text(
                        text = stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Amber600
                    )
                }
            }

            if (transactions.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_transactions_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = KitchenColors.Slate400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                transactions.forEach { tx ->
                    val isSale = tx.type == "sale"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(KitchenColors.Slate50)
                            .then(
                                if (isSale) Modifier.clickable { onOpenReceipt(tx) } else Modifier
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSale) KitchenColors.Emerald100 else KitchenColors.Rose100
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSale) {
                                        Icons.AutoMirrored.Filled.TrendingUp
                                    } else {
                                        Icons.AutoMirrored.Filled.TrendingDown
                                    },
                                    contentDescription = if (isSale) "Sale" else "Expense",
                                    tint = if (isSale) KitchenColors.Emerald600 else KitchenColors.Rose600,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = tx.product,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KitchenColors.Slate800,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSale) {
                                        PaymentMethodBadge(method = tx.paymentMethod)
                                    }
                                    val displayTime = formatDisplayTime(tx.time)
                                    val subtitle = if (displayTime != null) {
                                        "${tx.date} • $displayTime"
                                    } else {
                                        "${tx.date} • Qty: ${tx.qty}"
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = KitchenColors.Slate400,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${if (isSale) "+" else "-"}${formatLe(tx.amount)}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSale) KitchenColors.Emerald600 else KitchenColors.Rose600
                        )
                    }
                }
            }
        }
    }
}
