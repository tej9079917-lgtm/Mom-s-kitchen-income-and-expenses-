package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.MomsKitchenUiState
import com.example.ui.TxFilter
import com.example.ui.components.SegmentedFilterRow
import com.example.ui.components.formatDisplayTime
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors

@Composable
fun TransactionsScreen(
    uiState: MomsKitchenUiState,
    onAddSale: () -> Unit,
    onAddExpense: () -> Unit,
    onSelectFilter: (TxFilter) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.sales_and_expenditure),
                    style = MaterialTheme.typography.titleLarge,
                    color = KitchenColors.Slate900,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAddSale,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tx_add_sale_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Emerald600,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sale", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onAddExpense,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tx_add_expense_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Rose600,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Expense", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            SegmentedFilterRow(
                options = listOf(
                    TxFilter.All to "All",
                    TxFilter.Sale to "Sales",
                    TxFilter.Expense to "Expenses"
                ),
                selected = uiState.txFilter,
                onSelect = onSelectFilter,
                tagPrefix = "tx_filter"
            )
        }

        if (uiState.filteredTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
                    border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = "No transactions found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            items(uiState.filteredTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    tx = tx,
                    onDelete = { onDeleteTransaction(tx.id) }
                )
            }
        }
    }
}

@Composable
private fun TransactionRowCard(
    tx: TransactionEntity,
    onDelete: () -> Unit
) {
    val isSale = tx.type == "sale"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tx_card_${tx.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
        border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSale) KitchenColors.Emerald50 else KitchenColors.Rose50),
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
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tx.product,
                            style = MaterialTheme.typography.labelLarge,
                            color = KitchenColors.Slate900,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!isSale && !tx.category.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(KitchenColors.Rose50)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = tx.category,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = KitchenColors.Rose700,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    val displayTime = formatDisplayTime(tx.time)
                    val meta = if (displayTime != null) {
                        "${tx.date} • $displayTime • Qty: ${tx.qty}"
                    } else {
                        "${tx.date} • Qty: ${tx.qty}"
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = KitchenColors.Slate400
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${if (isSale) "+" else "-"}${formatLe(tx.amount)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isSale) KitchenColors.Emerald600 else KitchenColors.Rose600
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_tx_${tx.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete transaction",
                        tint = KitchenColors.Slate300,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
