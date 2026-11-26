package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.QuickMenuItemEntity
import com.example.data.remote.GoogleSheetsSyncClient
import com.example.ui.components.DatePickerField
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KitchenModalSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = KitchenColors.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ModalHeader(
    title: String,
    icon: ImageVector?,
    iconBg: Color,
    iconTint: Color,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = KitchenColors.Slate900
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .clip(CircleShape)
                .background(KitchenColors.Slate100)
                .size(40.dp)
                .testTag("modal_close_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = KitchenColors.Slate500,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun QuickAddBottomSheet(
    onDismiss: () -> Unit,
    onSelectSale: () -> Unit,
    onSelectExpense: () -> Unit,
    onSelectBalance: () -> Unit
) {
    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Select Action",
            icon = null,
            iconBg = Color.Transparent,
            iconTint = Color.Transparent,
            onDismiss = onDismiss
        )
        HorizontalDivider(color = KitchenColors.Slate100)

        QuickHubOption(
            title = "Record Daily Sale",
            subtitle = "Add restaurant earnings",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            containerColor = KitchenColors.Emerald50,
            iconBgColor = KitchenColors.Emerald600,
            titleColor = KitchenColors.Emerald800,
            subtitleColor = KitchenColors.Emerald600,
            onClick = onSelectSale,
            testTag = "hub_record_sale"
        )
        QuickHubOption(
            title = "Record Daily Expenditure",
            subtitle = "Add ingredients, utilities, or supplies",
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            containerColor = KitchenColors.Rose50,
            iconBgColor = KitchenColors.Rose600,
            titleColor = KitchenColors.Rose800,
            subtitleColor = KitchenColors.Rose600,
            onClick = onSelectExpense,
            testTag = "hub_record_expense"
        )
        QuickHubOption(
            title = "Record Customer Balance",
            subtitle = "Add credit or tab payment",
            icon = Icons.Filled.PersonAdd,
            containerColor = KitchenColors.Amber50,
            iconBgColor = KitchenColors.Amber500,
            titleColor = KitchenColors.Amber800,
            subtitleColor = KitchenColors.Amber600,
            onClick = onSelectBalance,
            testTag = "hub_record_balance"
        )
    }
}

@Composable
private fun QuickHubOption(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    iconBgColor: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = KitchenColors.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = titleColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subtitleColor
                )
            }
        }
    }
}

@Composable
fun AddSaleBottomSheet(
    menuItems: List<QuickMenuItemEntity>,
    onDismiss: () -> Unit,
    onOpenMenuManager: () -> Unit,
    onSaveSale: (date: String, product: String, qty: Int, amount: Double) -> Unit
) {
    var date by remember { mutableStateOf(GoogleSheetsSyncClient.todayString()) }
    var product by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var amountText by remember { mutableStateOf("") }
    var activeUnitPrice by remember { mutableStateOf<Double?>(null) }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Add Daily Sale",
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            iconBg = KitchenColors.Emerald100,
            iconTint = KitchenColors.Emerald600,
            onDismiss = onDismiss
        )

        // Quick Menu Tap (Auto-Fill)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Menu Tap (Auto-Fill)",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Slate600
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenMenuManager() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("edit_quick_menu_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = KitchenColors.Emerald600,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Edit Menu",
                        style = MaterialTheme.typography.labelSmall,
                        color = KitchenColors.Emerald600
                    )
                }
            }

            if (menuItems.isNotEmpty()) {
                val rows = menuItems.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { item ->
                                Surface(
                                    onClick = {
                                        activeUnitPrice = item.price
                                        product = item.name
                                        val q = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                                        amountText = String.format(Locale.US, "%.2f", item.price * q)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_menu_item_${item.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = KitchenColors.Emerald50.copy(alpha = 0.75f),
                                    border = BorderStroke(1.dp, KitchenColors.Emerald200)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = KitchenColors.Slate800,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatLe(item.price),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KitchenColors.Emerald700
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        DatePickerField(
            label = "Date (Auto-filled)",
            date = date,
            onDateSelected = { date = it },
            accentColor = KitchenColors.Emerald600,
            testTag = "sale_date_field"
        )

        LabeledTextField(
            label = "Product / Item Name",
            value = product,
            onValueChange = {
                product = it
                activeUnitPrice = null
            },
            placeholder = "e.g., Jollof Rice & Chicken",
            accentColor = KitchenColors.Emerald600,
            testTag = "sale_product_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabeledTextField(
                label = "Quantity",
                value = qtyText,
                onValueChange = { newQty ->
                    qtyText = newQty.filter { it.isDigit() }
                    val unit = activeUnitPrice
                    if (unit != null) {
                        val q = (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                        amountText = String.format(Locale.US, "%.2f", unit * q)
                    }
                },
                placeholder = "1",
                keyboardType = KeyboardType.Number,
                accentColor = KitchenColors.Emerald600,
                testTag = "sale_qty_input",
                modifier = Modifier.weight(1f)
            )
            LabeledTextField(
                label = "Total Amount (Le)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                accentColor = KitchenColors.Emerald600,
                testTag = "sale_amount_input",
                modifier = Modifier.weight(1f)
            )
        }

        val amount = amountText.toDoubleOrNull()
        val isValid = product.isNotBlank() && amount != null && amount >= 0.0
        Button(
            onClick = {
                if (isValid && amount != null) {
                    onSaveSale(
                        date,
                        product.trim(),
                        (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1),
                        amount
                    )
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_sale_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Emerald600,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Save Sale", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun MenuManagerBottomSheet(
    menuItems: List<QuickMenuItemEntity>,
    onDismiss: () -> Unit,
    onAddMenuItem: (String, Double) -> Unit,
    onDeleteMenuItem: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Quick Menu Items",
            icon = Icons.Filled.Restaurant,
            iconBg = KitchenColors.Amber100,
            iconTint = KitchenColors.Amber600,
            onDismiss = onDismiss
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier
                    .weight(2f)
                    .testTag("new_menu_name_input"),
                placeholder = { Text("Dish Name", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KitchenColors.Slate50,
                    unfocusedContainerColor = KitchenColors.Slate50,
                    focusedBorderColor = KitchenColors.Amber500,
                    unfocusedBorderColor = KitchenColors.Slate200
                )
            )
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("new_menu_price_input"),
                placeholder = { Text("Price (Le)", style = MaterialTheme.typography.bodySmall) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KitchenColors.Slate50,
                    unfocusedContainerColor = KitchenColors.Slate50,
                    focusedBorderColor = KitchenColors.Amber500,
                    unfocusedBorderColor = KitchenColors.Slate200
                )
            )
        }

        val price = priceText.toDoubleOrNull()
        Button(
            onClick = {
                if (name.isNotBlank() && price != null && price > 0.0) {
                    onAddMenuItem(name.trim(), price)
                    name = ""
                    priceText = ""
                }
            },
            enabled = name.isNotBlank() && price != null && price > 0.0,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("add_menu_item_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Slate900,
                contentColor = KitchenColors.White
            )
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Dish to Quick Menu", style = MaterialTheme.typography.labelMedium)
        }

        HorizontalDivider(color = KitchenColors.Slate100)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            menuItems.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(KitchenColors.Slate50)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = KitchenColors.Slate800
                        )
                        Text(
                            text = formatLe(item.price),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = KitchenColors.Emerald700
                        )
                    }
                    IconButton(
                        onClick = { onDeleteMenuItem(item.id) },
                        modifier = Modifier.testTag("delete_menu_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete menu item",
                            tint = KitchenColors.Slate400,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    onDismiss: () -> Unit,
    onSaveExpense: (date: String, category: String, product: String, qty: Int, amount: Double) -> Unit
) {
    var date by remember { mutableStateOf(GoogleSheetsSyncClient.todayString()) }
    var selectedCategory by remember { mutableStateOf(AppDefaults.expenseCategories.first()) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var product by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var amountText by remember { mutableStateOf("") }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Add Daily Expenditure",
            icon = Icons.AutoMirrored.Filled.TrendingDown,
            iconBg = KitchenColors.Rose100,
            iconTint = KitchenColors.Rose600,
            onDismiss = onDismiss
        )

        DatePickerField(
            label = "Date (Auto-filled)",
            date = date,
            onDateSelected = { date = it },
            accentColor = KitchenColors.Rose600,
            testTag = "expense_date_field"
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
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .testTag("expense_category_dropdown"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KitchenColors.Slate50,
                        unfocusedContainerColor = KitchenColors.Slate50,
                        focusedBorderColor = KitchenColors.Rose600,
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

        LabeledTextField(
            label = "Expense Item / Description",
            value = product,
            onValueChange = { product = it },
            placeholder = "e.g., Fresh Vegetables, Gas Refill",
            accentColor = KitchenColors.Rose600,
            testTag = "expense_product_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LabeledTextField(
                label = "Quantity / Units",
                value = qtyText,
                onValueChange = { qtyText = it.filter { ch -> ch.isDigit() } },
                placeholder = "1",
                keyboardType = KeyboardType.Number,
                accentColor = KitchenColors.Rose600,
                testTag = "expense_qty_input",
                modifier = Modifier.weight(1f)
            )
            LabeledTextField(
                label = "Amount (Le)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                accentColor = KitchenColors.Rose600,
                testTag = "expense_amount_input",
                modifier = Modifier.weight(1f)
            )
        }

        val amount = amountText.toDoubleOrNull()
        val isValid = product.isNotBlank() && amount != null && amount >= 0.0
        Button(
            onClick = {
                if (isValid && amount != null) {
                    onSaveExpense(
                        date,
                        selectedCategory.first,
                        product.trim(),
                        (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1),
                        amount
                    )
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_expense_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Rose600,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Save Expenditure", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AddBalanceBottomSheet(
    onDismiss: () -> Unit,
    onSaveBalance: (name: String, date: String, product: String, qty: Int, amount: Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(GoogleSheetsSyncClient.todayString()) }
    var product by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var amountText by remember { mutableStateOf("") }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Add Customer Payment Balance",
            icon = Icons.Filled.PersonAdd,
            iconBg = KitchenColors.Amber100,
            iconTint = KitchenColors.Amber600,
            onDismiss = onDismiss
        )

        LabeledTextField(
            label = "Customer Name",
            value = name,
            onValueChange = { name = it },
            placeholder = "e.g., John Doe",
            accentColor = KitchenColors.Amber500,
            testTag = "balance_name_input"
        )

        DatePickerField(
            label = "Date (Auto-filled)",
            date = date,
            onDateSelected = { date = it },
            accentColor = KitchenColors.Amber500,
            testTag = "balance_date_field"
        )

        LabeledTextField(
            label = "Product / Order Description",
            value = product,
            onValueChange = { product = it },
            placeholder = "e.g., 2x Family Pizza & Drinks",
            accentColor = KitchenColors.Amber500,
            testTag = "balance_product_input"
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
                testTag = "balance_qty_input",
                modifier = Modifier.weight(1f)
            )
            LabeledTextField(
                label = "Amount Owed (Le)",
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = "0.00",
                keyboardType = KeyboardType.Decimal,
                accentColor = KitchenColors.Amber500,
                testTag = "balance_amount_input",
                modifier = Modifier.weight(1f)
            )
        }

        val amount = amountText.toDoubleOrNull()
        val isValid = name.isNotBlank() && product.isNotBlank() && amount != null && amount >= 0.0
        Button(
            onClick = {
                if (isValid && amount != null) {
                    onSaveBalance(
                        name.trim(),
                        date,
                        product.trim(),
                        (qtyText.toIntOrNull() ?: 1).coerceAtLeast(1),
                        amount
                    )
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_balance_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Amber500,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Save Balance Tab", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun PartialPaymentBottomSheet(
    balance: CustomerBalanceEntity,
    onDismiss: () -> Unit,
    onConfirmPayment: (Long, Double) -> Unit
) {
    var amountText by remember { mutableStateOf("") }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Record Partial Payment",
            icon = Icons.Filled.Payments,
            iconBg = KitchenColors.Emerald100,
            iconTint = KitchenColors.Emerald600,
            onDismiss = onDismiss
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = KitchenColors.Amber50,
            border = BorderStroke(1.dp, KitchenColors.Amber200.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = balance.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = KitchenColors.Slate800
                )
                Text(
                    text = "${balance.product} (${balance.qty}x)",
                    style = MaterialTheme.typography.bodySmall,
                    color = KitchenColors.Slate600
                )
                Text(
                    text = "Remaining Balance: ${formatLe(balance.amount)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = KitchenColors.Amber800,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        LabeledTextField(
            label = "Amount Paid Now (Le)",
            value = amountText,
            onValueChange = { amountText = it },
            placeholder = "0.00",
            keyboardType = KeyboardType.Decimal,
            accentColor = KitchenColors.Emerald600,
            testTag = "partial_pay_amount_input"
        )

        val payAmt = amountText.toDoubleOrNull()
        val isValid = payAmt != null && payAmt > 0.0
        Button(
            onClick = {
                if (isValid && payAmt != null) {
                    onConfirmPayment(balance.id, payAmt)
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("confirm_partial_pay_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Emerald600,
                contentColor = KitchenColors.White
            )
        ) {
            Text("Confirm Payment", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun GoogleSheetsSyncBottomSheet(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit,
    onPushToSheet: (String) -> Unit,
    onPullFromSheet: (String) -> Unit,
    onOpenLiveSheet: () -> Unit,
    onDownloadCsv: () -> Unit
) {
    var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = "Google Sheets Real-Time Sync",
            icon = Icons.Filled.TableChart,
            iconBg = KitchenColors.Emerald100,
            iconTint = KitchenColors.Emerald600,
            onDismiss = onDismiss
        )

        Text(
            text = "Make sure your Apps Script Web App is deployed with Access set to \"Anyone\" and a New Version is published.",
            style = MaterialTheme.typography.bodySmall,
            color = KitchenColors.Slate500
        )

        LabeledTextField(
            label = "Google Apps Script Web App URL",
            value = urlInput,
            onValueChange = { urlInput = it },
            placeholder = "https://script.google.com/macros/s/.../exec",
            keyboardType = KeyboardType.Uri,
            accentColor = KitchenColors.Emerald600,
            testTag = "script_url_input"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onSaveUrl(urlInput) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("save_script_url_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Slate900,
                    contentColor = KitchenColors.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text("Save URL", style = MaterialTheme.typography.labelMedium)
            }

            Button(
                onClick = { onPushToSheet(urlInput) },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("push_to_sheet_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Emerald600,
                    contentColor = KitchenColors.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Push to Sheet", style = MaterialTheme.typography.labelMedium)
            }
        }

        Button(
            onClick = { onPullFromSheet(urlInput) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("pull_from_sheet_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Amber500,
                contentColor = KitchenColors.White
            )
        ) {
            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pull Data from Google Sheet", style = MaterialTheme.typography.labelMedium)
        }

        Surface(
            onClick = onOpenLiveSheet,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("open_live_sheet_button"),
            shape = RoundedCornerShape(12.dp),
            color = KitchenColors.Emerald50,
            border = BorderStroke(1.dp, KitchenColors.Emerald200)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    tint = KitchenColors.Emerald800,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Open Live Google Sheet View",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Emerald800
                )
            }
        }

        Button(
            onClick = onDownloadCsv,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("download_csv_backup_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = KitchenColors.Slate100,
                contentColor = KitchenColors.Slate700
            )
        ) {
            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Download CSV Backup", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = KitchenColors.Slate600,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KitchenColors.Slate400
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = KitchenColors.Slate50,
                unfocusedContainerColor = KitchenColors.Slate50,
                focusedBorderColor = accentColor,
                unfocusedBorderColor = KitchenColors.Slate200
            )
        )
    }
}
