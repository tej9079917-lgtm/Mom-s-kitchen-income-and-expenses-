package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CustomerBalanceEntity
import com.example.ui.BalanceFilter
import com.example.ui.MomsKitchenUiState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.SegmentedFilterRow
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors

@Composable
fun BalancesScreen(
    uiState: MomsKitchenUiState,
    onAddBalance: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (BalanceFilter) -> Unit,
    onOpenPartialPayment: (CustomerBalanceEntity) -> Unit,
    onEditBalance: (CustomerBalanceEntity) -> Unit,
    onMarkPaid: (Long) -> Unit,
    onDeleteBalance: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDeleteBalance by remember { mutableStateOf<CustomerBalanceEntity?>(null) }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.customer_balances),
                        style = MaterialTheme.typography.titleLarge,
                        color = KitchenColors.Slate900
                    )
                    Text(
                        text = stringResource(R.string.customer_balances_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500
                    )
                }
                Button(
                    onClick = onAddBalance,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("balances_add_tab_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KitchenColors.Amber500,
                        contentColor = KitchenColors.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.add_tab), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Total Outstanding Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = KitchenColors.Amber50,
                border = BorderStroke(1.dp, KitchenColors.Amber200.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.total_outstanding),
                            style = MaterialTheme.typography.labelMedium,
                            color = KitchenColors.Amber800
                        )
                        Text(
                            text = formatLe(uiState.totalOutstanding),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = KitchenColors.Amber900,
                            modifier = Modifier.testTag("total_outstanding_amount")
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(KitchenColors.Amber500),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = "Total Outstanding",
                            tint = KitchenColors.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Search & Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = uiState.balanceSearchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("balance_search_input"),
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_balances_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = KitchenColors.Slate400
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search balances",
                            tint = KitchenColors.Slate400,
                            modifier = Modifier.size(18.dp)
                        )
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

                SegmentedFilterRow(
                    options = listOf(
                        BalanceFilter.All to "All",
                        BalanceFilter.Unpaid to "Unpaid",
                        BalanceFilter.Paid to "Paid"
                    ),
                    selected = uiState.balanceFilter,
                    onSelect = onSelectFilter,
                    tagPrefix = "bal_filter"
                )
            }
        }

        if (uiState.filteredBalances.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = KitchenColors.White),
                    border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.85f))
                ) {
                    Text(
                        text = "No matching customer balance tabs found.",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate400,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            }
        } else {
            items(uiState.filteredBalances, key = { it.id }) { balance ->
                CustomerBalanceCard(
                    balance = balance,
                    onPartPay = { onOpenPartialPayment(balance) },
                    onEdit = { onEditBalance(balance) },
                    onFullPaid = { onMarkPaid(balance.id) },
                    onDelete = { pendingDeleteBalance = balance }
                )
            }
        }
    }

    pendingDeleteBalance?.let { bal ->
        ConfirmDeleteDialog(
            title = "Delete Customer Tab?",
            message = "Remove ${bal.name}'s credit record (${bal.product})? This deletion will sync safely across devices.",
            onDismiss = { pendingDeleteBalance = null },
            onConfirm = {
                onDeleteBalance(bal.id)
                pendingDeleteBalance = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomerBalanceCard(
    balance: CustomerBalanceEntity,
    onPartPay: () -> Unit,
    onEdit: () -> Unit,
    onFullPaid: () -> Unit,
    onDelete: () -> Unit
) {
    val isUnpaid = balance.status == "Unpaid"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("balance_card_${balance.id}"),
        shape = RoundedCornerShape(18.dp),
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = balance.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Slate900
                    )
                    Text(
                        text = "Date: ${balance.date}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = KitchenColors.Slate400
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isUnpaid) KitchenColors.Amber100 else KitchenColors.Emerald100)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = balance.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnpaid) KitchenColors.Amber800 else KitchenColors.Emerald800
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(KitchenColors.Slate50)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Item: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500
                    )
                    Text(
                        text = "${balance.product} (${balance.qty}x)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = KitchenColors.Slate800
                    )
                }
                Row {
                    Text(
                        text = "Balance: ",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500
                    )
                    Text(
                        text = formatLe(balance.amount),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = KitchenColors.Slate900
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isUnpaid) {
                    Button(
                        onClick = onPartPay,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("part_pay_${balance.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Amber500,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Part Pay", style = MaterialTheme.typography.labelMedium)
                    }

                    Button(
                        onClick = onFullPaid,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("full_paid_${balance.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Emerald600,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Full Paid", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Button(
                    onClick = onEdit,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("edit_balance_${balance.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KitchenColors.Slate100,
                        contentColor = KitchenColors.Slate700
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", style = MaterialTheme.typography.labelMedium)
                }

                Button(
                    onClick = onDelete,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("delete_balance_${balance.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KitchenColors.Rose50,
                        contentColor = KitchenColors.Rose700
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
