package com.example.ui.modals

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.TransactionEntity
import com.example.data.remote.GoogleSheetsSyncClient
import com.example.ui.SaleReceiptData
import com.example.ui.components.DatePickerField
import com.example.ui.components.PaymentMethodPillRow
import com.example.ui.components.SegmentedFilterRow
import com.example.ui.components.TimePickerField
import com.example.ui.components.formatDisplayTime
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors
import java.util.Locale

@Composable
fun SaleReceiptBottomSheet(
    receipt: SaleReceiptData,
    shopTagline: String,
    shopPhone: String,
    onDismiss: () -> Unit,
    onPrint: () -> Unit,
    onShareText: () -> Unit,
    onSaveShopDetails: (tagline: String, phone: String) -> Unit
) {
    var editingShop by remember { mutableStateOf(false) }
    var taglineInput by remember(shopTagline) { mutableStateOf(shopTagline) }
    var phoneInput by remember(shopPhone) { mutableStateOf(shopPhone) }
    val displayTime = remember(receipt.time) { formatDisplayTime(receipt.time) }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Customer Receipt",
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            iconBg = KitchenColors.Emerald100,
            iconTint = KitchenColors.Emerald600,
            onDismiss = onDismiss
        )

        // Thermal-inspired receipt card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("receipt_preview_card"),
            shape = RoundedCornerShape(20.dp),
            color = KitchenColors.Slate50,
            border = BorderStroke(1.dp, KitchenColors.Slate200)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "MOM'S KITCHEN",
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.8.sp),
                        color = KitchenColors.Slate900
                    )
                    if (shopTagline.isNotBlank()) {
                        Text(
                            text = shopTagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = KitchenColors.Slate500
                        )
                    }
                    if (shopPhone.isNotBlank()) {
                        Text(
                            text = "Tel: $shopPhone",
                            style = MaterialTheme.typography.labelSmall,
                            color = KitchenColors.Slate600
                        )
                    }
                    Spacer(modifier = Modifier.size(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KitchenColors.Emerald100)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Paid via ${receipt.paymentMethod}",
                            style = MaterialTheme.typography.labelSmall,
                            color = KitchenColors.Emerald800
                        )
                    }
                }

                HorizontalDivider(color = KitchenColors.Slate200)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Receipt #",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500
                    )
                    Text(
                        text = receipt.receiptNumber,
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Slate800
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Date & Time",
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500
                    )
                    Text(
                        text = if (displayTime != null) "${receipt.date} • $displayTime" else receipt.date,
                        style = MaterialTheme.typography.labelMedium,
                        color = KitchenColors.Slate800
                    )
                }

                HorizontalDivider(color = KitchenColors.Slate200)

                if (receipt.items.isNotEmpty()) {
                    receipt.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.qty}x ${item.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KitchenColors.Slate900
                                )
                                if (item.unitPrice != null) {
                                    Text(
                                        text = "${formatLe(item.unitPrice)} each",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = KitchenColors.Slate500
                                    )
                                }
                            }
                            if (item.lineTotal != null) {
                                Text(
                                    text = formatLe(item.lineTotal),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KitchenColors.Slate900
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${receipt.totalQty}x ${receipt.productSummary}",
                            style = MaterialTheme.typography.labelLarge,
                            color = KitchenColors.Slate900,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatLe(receipt.grandTotal),
                            style = MaterialTheme.typography.labelLarge,
                            color = KitchenColors.Slate900
                        )
                    }
                }

                HorizontalDivider(color = KitchenColors.Slate200)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GRAND TOTAL",
                        style = MaterialTheme.typography.titleSmall,
                        color = KitchenColors.Slate900
                    )
                    Text(
                        text = formatLe(receipt.grandTotal),
                        style = MaterialTheme.typography.titleLarge,
                        color = KitchenColors.Emerald700
                    )
                }

                if (receipt.cashReceived != null) {
                    val change = receipt.changeDue ?: (receipt.cashReceived - receipt.grandTotal)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cash Tendered", style = MaterialTheme.typography.bodySmall, color = KitchenColors.Slate500)
                        Text(formatLe(receipt.cashReceived), style = MaterialTheme.typography.labelMedium, color = KitchenColors.Slate800)
                    }
                    if (change >= 0.0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Change Due", style = MaterialTheme.typography.bodySmall, color = KitchenColors.Slate500)
                            Text(formatLe(change), style = MaterialTheme.typography.labelMedium, color = KitchenColors.Emerald700)
                        }
                    }
                }

                Text(
                    text = "Thank you for dining with Mom's Kitchen!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                    color = KitchenColors.Slate500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }

        // Customize Receipt Header Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = { editingShop = !editingShop },
                modifier = Modifier.testTag("receipt_edit_header_toggle")
            ) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = null,
                    tint = KitchenColors.Slate600,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (editingShop) "Hide Shop Header Settings" else "Edit Shop Tagline / Phone",
                    style = MaterialTheme.typography.labelSmall,
                    color = KitchenColors.Slate600
                )
            }
        }

        AnimatedVisibility(visible = editingShop) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = KitchenColors.Slate50,
                border = BorderStroke(1.dp, KitchenColors.Slate200)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledTextField(
                        label = "Shop Tagline / Address",
                        value = taglineInput,
                        onValueChange = { taglineInput = it },
                        placeholder = "Fresh Home-Cooked Meals",
                        accentColor = KitchenColors.Amber500,
                        testTag = "shop_tagline_input"
                    )
                    LabeledTextField(
                        label = "Shop Phone (Optional)",
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        placeholder = "+232 ...",
                        keyboardType = KeyboardType.Phone,
                        accentColor = KitchenColors.Amber500,
                        testTag = "shop_phone_input"
                    )
                    Button(
                        onClick = {
                            onSaveShopDetails(taglineInput, phoneInput)
                            editingShop = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_shop_header_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Slate900,
                            contentColor = KitchenColors.White
                        )
                    ) {
                        Text("Save Receipt Header", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Primary Receipt Actions: Print + Share WhatsApp/Text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onPrint,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("receipt_print_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Slate900,
                    contentColor = KitchenColors.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Print", style = MaterialTheme.typography.labelLarge)
            }

            Button(
                onClick = onShareText,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("receipt_share_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Emerald600,
                    contentColor = KitchenColors.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("WhatsApp / Text", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("receipt_done_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, KitchenColors.Slate200)
        ) {
            Text("Done", style = MaterialTheme.typography.labelLarge, color = KitchenColors.Slate700)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditTransactionBottomSheet(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    onSave: (TransactionEntity) -> Unit
) {
    val isSale = transaction.type == "sale"
    var date by remember(transaction.id) { mutableStateOf(transaction.date) }
    var time by remember(transaction.id) {
        mutableStateOf(transaction.time?.takeIf { it.isNotBlank() } ?: GoogleSheetsSyncClient.currentTimeString())
    }
    var product by remember(transaction.id) { mutableStateOf(transaction.product) }
    var qtyText by remember(transaction.id) { mutableStateOf(transaction.qty.toString()) }
    var amountText by remember(transaction.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", transaction.amount))
    }
    var paymentMethod by remember(transaction.id) {
        mutableStateOf(transaction.paymentMethod?.takeIf { it.isNotBlank() } ?: AppDefaults.DEFAULT_PAYMENT_METHOD)
    }
    val initialCat = remember(transaction.id) {
        AppDefaults.expenseCategories.find { it.first == transaction.category }
            ?: AppDefaults.expenseCategories.first()
    }
    var selectedCategory by remember(transaction.id) { mutableStateOf(initialCat) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val accent = if (isSale) KitchenColors.Emerald600 else KitchenColors.Rose600

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = if (isSale) "Edit Sale Entry" else "Edit Expense Entry",
            icon = Icons.Filled.Edit,
            iconBg = if (isSale) KitchenColors.Emerald100 else KitchenColors.Rose100,
            iconTint = accent,
            onDismiss = onDismiss
        )

        if (isSale) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerField(
                    label = "Date",
                    date = date,
                    onDateSelected = { date = it },
                    accentColor = accent,
                    testTag = "edit_tx_date_field",
                    modifier = Modifier.weight(1f)
                )
                TimePickerField(
                    label = "Sale Time",
                    time24 = time,
                    onTimeSelected = { time = it },
                    accentColor = accent,
                    testTag = "edit_tx_time_field",
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            DatePickerField(
                label = "Date",
                date = date,
                onDateSelected = { date = it },
                accentColor = accent,
                testTag = "edit_tx_date_field"
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Expense Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Slate600,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory.second,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .testTag("edit_expense_category_dropdown"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = KitchenColors.Slate50,
                            unfocusedContainerColor = KitchenColors.Slate50,
                            focusedBorderColor = accent,
                            unfocusedBorderColor = KitchenColors.Slate200
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        AppDefaults.expenseCategories.forEach { pair ->
                            DropdownMenuItem(
                                text = { Text(pair.second) },
                                onClick = {
                                    selectedCategory = pair
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        LabeledTextField(
            label = if (isSale) "Dish / Order Description" else "Expense Description",
            value = product,
            onValueChange = { product = it },
            placeholder = if (isSale) "Dish name" else "Expense item",
            accentColor = accent,
            testTag = "edit_tx_product_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabeledTextField(
                label = "Quantity",
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                placeholder = "1",
                keyboardType = KeyboardType.Number,
                accentColor = accent,
                testTag = "edit_tx_qty_input",
                modifier = Modifier.weight(1f)
            )
            LabeledTextField(
                label = "Amount (Le)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                accentColor = accent,
                testTag = "edit_tx_amount_input",
                modifier = Modifier.weight(1f)
            )
        }

        if (isSale) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Payment Method",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Slate600
                )
                PaymentMethodPillRow(
                    selected = paymentMethod,
                    onSelect = { paymentMethod = it },
                    tagPrefix = "edit_tx_pay"
                )
            }
        }

        val amount = amountText.toDoubleOrNull()
        val isValid = product.isNotBlank() && amount != null && amount >= 0.0
        Button(
            onClick = {
                if (isValid && amount != null) {
                    onSave(
                        transaction.copy(
                            date = date,
                            time = if (isSale) time else null,
                            product = product.trim(),
                            qty = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1),
                            amount = amount,
                            category = if (isSale) null else selectedCategory.first,
                            paymentMethod = if (isSale) paymentMethod else null
                        )
                    )
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_edit_tx_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Save Changes", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun EditBalanceBottomSheet(
    balance: CustomerBalanceEntity,
    onDismiss: () -> Unit,
    onSave: (CustomerBalanceEntity) -> Unit
) {
    var name by remember(balance.id) { mutableStateOf(balance.name) }
    var date by remember(balance.id) { mutableStateOf(balance.date) }
    var product by remember(balance.id) { mutableStateOf(balance.product) }
    var qtyText by remember(balance.id) { mutableStateOf(balance.qty.toString()) }
    var amountText by remember(balance.id) {
        mutableStateOf(String.format(Locale.US, "%.2f", balance.amount))
    }
    var status by remember(balance.id) { mutableStateOf(balance.status) }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Edit Customer Tab",
            icon = Icons.Filled.Edit,
            iconBg = KitchenColors.Amber100,
            iconTint = KitchenColors.Amber600,
            onDismiss = onDismiss
        )

        LabeledTextField(
            label = "Customer Name",
            value = name,
            onValueChange = { name = it },
            placeholder = "Customer Name",
            accentColor = KitchenColors.Amber500,
            testTag = "edit_balance_name_input"
        )

        DatePickerField(
            label = "Date",
            date = date,
            onDateSelected = { date = it },
            accentColor = KitchenColors.Amber500,
            testTag = "edit_balance_date_field"
        )

        LabeledTextField(
            label = "Order Description",
            value = product,
            onValueChange = { product = it },
            placeholder = "Order items",
            accentColor = KitchenColors.Amber500,
            testTag = "edit_balance_product_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabeledTextField(
                label = "Quantity",
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                placeholder = "1",
                keyboardType = KeyboardType.Number,
                accentColor = KitchenColors.Amber500,
                testTag = "edit_balance_qty_input",
                modifier = Modifier.weight(1f)
            )
            LabeledTextField(
                label = "Amount Owed (Le)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                accentColor = KitchenColors.Amber500,
                testTag = "edit_balance_amount_input",
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Status",
                style = MaterialTheme.typography.labelMedium,
                color = KitchenColors.Slate600
            )
            SegmentedFilterRow(
                options = listOf("Unpaid" to "Unpaid", "Paid" to "Paid"),
                selected = status,
                onSelect = { status = it },
                tagPrefix = "edit_balance_status"
            )
        }

        val amount = amountText.toDoubleOrNull()
        val isValid = name.isNotBlank() && product.isNotBlank() && amount != null && amount >= 0.0
        Button(
            onClick = {
                if (isValid && amount != null) {
                    onSave(
                        balance.copy(
                            name = name.trim(),
                            date = date,
                            product = product.trim(),
                            qty = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1),
                            amount = if (status == "Paid") 0.0 else amount,
                            status = status
                        )
                    )
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_edit_balance_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Amber500,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Save Tab Changes", style = MaterialTheme.typography.labelLarge)
        }
    }
}
