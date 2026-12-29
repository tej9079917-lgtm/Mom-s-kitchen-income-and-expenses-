package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TransactionEntity
import com.example.ui.MomsKitchenUiState
import com.example.ui.TxDatePreset
import com.example.ui.TxFilter
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.DatePickerField
import com.example.ui.components.PaymentMethodBadge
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
    onSearchChange: (String) -> Unit,
    onSelectDatePreset: (TxDatePreset) -> Unit,
    onSelectCustomDateRange: (String, String) -> Unit,
    onClearFilters: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onOpenReceipt: (TransactionEntity) -> Unit,
    onDeleteTransaction: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDeleteTx by remember { mutableStateOf<TransactionEntity?>(null) }

    val hasActiveFilters = uiState.txFilter != TxFilter.All ||
        uiState.txSearchQuery.isNotBlank() ||
        uiState.txDatePreset != TxDatePreset.All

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

        // Search Bar
        item {
            OutlinedTextField(
                value = uiState.txSearchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_search_input"),
                placeholder = {
                    Text(
                        text = "Search dish, expense, payment method, or date…",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search transactions",
                        tint = KitchenColors.Slate400,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (uiState.txSearchQuery.isNotBlank()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = KitchenColors.Slate400,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KitchenColors.White,
                    unfocusedContainerColor = KitchenColors.White,
                    focusedBorderColor = KitchenColors.Amber500,
                    unfocusedBorderColor = KitchenColors.Slate200
                )
            )
        }

        // Type Filter Tabs + Date Range Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                val datePresets = listOf(
                    TxDatePreset.All to "All Dates",
                    TxDatePreset.Today to "Today",
                    TxDatePreset.Last7Days to "7 Days",
                    TxDatePreset.ThisMonth to "This Month",
                    TxDatePreset.Custom to "Custom"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    datePresets.forEach { (preset, label) ->
                        val selected = uiState.txDatePreset == preset
                        Surface(
                            onClick = { onSelectDatePreset(preset) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tx_date_${preset.name.lowercase()}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) KitchenColors.Slate900 else KitchenColors.White,
                            border = BorderStroke(
                                1.dp,
                                if (selected) KitchenColors.Slate900 else KitchenColors.Slate200
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) KitchenColors.White else KitchenColors.Slate700
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.txDatePreset == TxDatePreset.Custom) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DatePickerField(
                            label = "From Date",
                            date = uiState.txCustomStartDate,
                            onDateSelected = { onSelectCustomDateRange(it, uiState.txCustomEndDate) },
                            accentColor = KitchenColors.Amber500,
                            testTag = "tx_custom_start_date",
                            modifier = Modifier.weight(1f)
                        )
                        DatePickerField(
                            label = "To Date",
                            date = uiState.txCustomEndDate,
                            onDateSelected = { onSelectCustomDateRange(uiState.txCustomStartDate, it) },
                            accentColor = KitchenColors.Amber500,
                            testTag = "tx_custom_end_date",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Filtered Totals Strip
        if (hasActiveFilters) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = KitchenColors.Slate100,
                    border = BorderStroke(1.dp, KitchenColors.Slate200)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.filteredTransactions.size} matching entries",
                                style = MaterialTheme.typography.labelMedium,
                                color = KitchenColors.Slate800
                            )
                            Text(
                                text = "Sales: ${formatLe(uiState.filteredTxSalesTotal)} • Exp: ${formatLe(uiState.filteredTxExpenseTotal)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                color = KitchenColors.Slate600
                            )
                        }
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.testTag("tx_clear_filters_button")
                        ) {
                            Text("Clear", style = MaterialTheme.typography.labelMedium, color = KitchenColors.Amber700)
                        }
                    }
                }
            }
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
                        text = if (hasActiveFilters) {
                            "No transactions match your search or date filter."
                        } else {
                            "No transactions found."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(uiState.filteredTransactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    tx = tx,
                    onEdit = { onEditTransaction(tx) },
                    onReceipt = { onOpenReceipt(tx) },
                    onDelete = { pendingDeleteTx = tx }
                )
            }
        }
    }

    pendingDeleteTx?.let { tx ->
        ConfirmDeleteDialog(
            title = "Delete Transaction?",
            message = "Remove \"${tx.product}\" (${formatLe(tx.amount)}) from your records? This deletion will also sync safely across devices.",
            onDismiss = { pendingDeleteTx = null },
            onConfirm = {
                onDeleteTransaction(tx.id)
                pendingDeleteTx = null
            }
        )
    }
}

@Composable
private fun TransactionRowCard(
    tx: TransactionEntity,
    onEdit: () -> Unit,
    onReceipt: () -> Unit,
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = tx.product,
                            style = MaterialTheme.typography.labelLarge,
                            color = KitchenColors.Slate900,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            if (isSale) {
                                PaymentMethodBadge(method = tx.paymentMethod)
                            } else if (!tx.category.isNullOrBlank()) {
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
                            val displayTime = formatDisplayTime(tx.time)
                            val meta = if (displayTime != null) {
                                "${tx.date} • $displayTime • Qty: ${tx.qty}"
                            } else {
                                "${tx.date} • Qty: ${tx.qty}"
                            }
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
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
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isSale) KitchenColors.Emerald600 else KitchenColors.Rose600
                )
            }

            // Action row with full 48dp touch targets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSale) {
                    IconButton(
                        onClick = onReceipt,
                        modifier = Modifier.testTag("receipt_tx_${tx.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = "View customer receipt",
                            tint = KitchenColors.Emerald600,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_tx_${tx.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit transaction",
                        tint = KitchenColors.Slate500,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_tx_${tx.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Delete transaction",
                        tint = KitchenColors.Slate400,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
