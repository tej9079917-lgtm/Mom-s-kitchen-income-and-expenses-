package com.example.ui.modals

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDefaults
import com.example.data.local.QuickMenuItemEntity
import com.example.data.remote.GoogleSheetsSyncClient
import com.example.ui.ReceiptLineItem
import com.example.ui.components.DatePickerField
import com.example.ui.components.TimePickerField
import com.example.ui.components.formatLe
import com.example.ui.theme.KitchenColors
import java.util.Locale
import kotlin.math.ceil

data class OrderCartLine(
    val id: Long,
    val name: String,
    val unitPrice: Double,
    val qty: Int
) {
    val lineTotal: Double get() = unitPrice * qty
}

private const val MODE_CHARGE_TO_TAB = "Charge to Tab"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddSaleBottomSheet(
    menuItems: List<QuickMenuItemEntity>,
    existingCustomerNames: List<String>,
    onDismiss: () -> Unit,
    onOpenMenuManager: () -> Unit,
    onSaveSale: (
        date: String,
        time: String,
        product: String,
        qty: Int,
        amount: Double,
        paymentMethod: String,
        lineItems: List<ReceiptLineItem>,
        cashReceived: Double?,
        changeDue: Double?
    ) -> Unit,
    onChargeToTab: (
        customerName: String,
        date: String,
        product: String,
        qty: Int,
        amount: Double
    ) -> Unit
) {
    var date by remember { mutableStateOf(GoogleSheetsSyncClient.todayString()) }
    var time by remember { mutableStateOf(GoogleSheetsSyncClient.currentTimeString()) }
    var cartItems by remember { mutableStateOf<List<OrderCartLine>>(emptyList()) }
    var nextLineId by remember { mutableLongStateOf(1L) }

    var customName by remember { mutableStateOf("") }
    var customPriceText by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(AppDefaults.DEFAULT_PAYMENT_METHOD) }
    var cashReceivedText by remember { mutableStateOf("") }
    var tabCustomerName by remember { mutableStateOf("") }

    fun addOrIncrementItem(name: String, unitPrice: Double) {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || unitPrice < 0.0) return
        val existingIndex = cartItems.indexOfFirst {
            it.name.equals(cleanName, ignoreCase = true) && it.unitPrice == unitPrice
        }
        cartItems = if (existingIndex >= 0) {
            cartItems.mapIndexed { idx, line ->
                if (idx == existingIndex) line.copy(qty = line.qty + 1) else line
            }
        } else {
            val id = nextLineId++
            cartItems + OrderCartLine(id = id, name = cleanName, unitPrice = unitPrice, qty = 1)
        }
    }

    fun updateLineQty(lineId: Long, delta: Int) {
        cartItems = cartItems.mapNotNull { line ->
            if (line.id == lineId) {
                val updatedQty = line.qty + delta
                if (updatedQty <= 0) null else line.copy(qty = updatedQty)
            } else {
                line
            }
        }
    }

    fun removeLine(lineId: Long) {
        cartItems = cartItems.filterNot { it.id == lineId }
    }

    val pendingCustomPrice = customPriceText.toDoubleOrNull()
    val pendingCustomLine: OrderCartLine? = if (
        cartItems.isEmpty() &&
        customName.isNotBlank() &&
        pendingCustomPrice != null &&
        pendingCustomPrice >= 0.0
    ) {
        OrderCartLine(id = -1L, name = customName.trim(), unitPrice = pendingCustomPrice, qty = 1)
    } else {
        null
    }

    val effectiveItems = if (cartItems.isNotEmpty()) cartItems else listOfNotNull(pendingCustomLine)
    val totalQty = effectiveItems.sumOf { it.qty }
    val grandTotal = effectiveItems.sumOf { it.lineTotal }
    val isChargeToTab = selectedMode == MODE_CHARGE_TO_TAB
    val isCashPayment = selectedMode == "Cash"
    val cashReceived = if (isCashPayment) cashReceivedText.toDoubleOrNull() else null
    val changeDue = if (cashReceived != null) cashReceived - grandTotal else null

    val summaryProductText = remember(effectiveItems) {
        when {
            effectiveItems.isEmpty() -> ""
            effectiveItems.size == 1 -> effectiveItems.first().name
            else -> effectiveItems.joinToString(", ") { "${it.qty}x ${it.name}" }
        }
    }

    KitchenModalSheet(onDismiss = onDismiss) {
        ModalHeader(
            title = if (isChargeToTab) "Charge Order to Tab" else "Add Daily Sale",
            icon = if (isChargeToTab) Icons.Filled.PersonAdd else Icons.AutoMirrored.Filled.TrendingUp,
            iconBg = if (isChargeToTab) KitchenColors.Amber100 else KitchenColors.Emerald100,
            iconTint = if (isChargeToTab) KitchenColors.Amber600 else KitchenColors.Emerald600,
            onDismiss = onDismiss
        )

        // Date & Sale Time side-by-side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DatePickerField(
                label = "Date (Auto-filled)",
                date = date,
                onDateSelected = { date = it },
                accentColor = KitchenColors.Emerald600,
                testTag = "sale_date_field",
                modifier = Modifier.weight(1f)
            )
            TimePickerField(
                label = "Sale Time",
                time24 = time,
                onTimeSelected = { time = it },
                accentColor = KitchenColors.Emerald600,
                testTag = "sale_time_field",
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Menu Tap -> Adds to Order Cart
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Menu (Tap to Add to Order)",
                    style = MaterialTheme.typography.labelMedium,
                    color = KitchenColors.Slate600
                )
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenMenuManager() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("edit_quick_menu_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit Quick Menu",
                        tint = KitchenColors.Emerald600,
                        modifier = Modifier.size(14.dp)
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
                                val qtyInCart = cartItems
                                    .filter { it.name.equals(item.name, ignoreCase = true) && it.unitPrice == item.price }
                                    .sumOf { it.qty }
                                Surface(
                                    onClick = { addOrIncrementItem(item.name, item.price) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .testTag("quick_menu_item_${item.id}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (qtyInCart > 0) KitchenColors.Emerald100 else KitchenColors.Emerald50.copy(alpha = 0.75f),
                                    border = BorderStroke(
                                        width = if (qtyInCart > 0) 1.5.dp else 1.dp,
                                        color = if (qtyInCart > 0) KitchenColors.Emerald600 else KitchenColors.Emerald200
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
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
                                        if (qtyInCart > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(start = 6.dp)
                                                    .clip(CircleShape)
                                                    .background(KitchenColors.Emerald600)
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${qtyInCart}x",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = KitchenColors.White
                                                )
                                            }
                                        }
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

        // Custom Item Entry Bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Add Custom Item",
                style = MaterialTheme.typography.labelMedium,
                color = KitchenColors.Slate600
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = customName,
                    onValueChange = { customName = it },
                    modifier = Modifier
                        .weight(1.7f)
                        .testTag("custom_item_name_input"),
                    placeholder = {
                        Text(
                            text = "Item name",
                            style = MaterialTheme.typography.bodySmall,
                            color = KitchenColors.Slate400
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KitchenColors.Slate50,
                        unfocusedContainerColor = KitchenColors.Slate50,
                        focusedBorderColor = KitchenColors.Emerald600,
                        unfocusedBorderColor = KitchenColors.Slate200
                    )
                )
                OutlinedTextField(
                    value = customPriceText,
                    onValueChange = { customPriceText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("custom_item_price_input"),
                    placeholder = {
                        Text(
                            text = "Le 0",
                            style = MaterialTheme.typography.bodySmall,
                            color = KitchenColors.Slate400
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KitchenColors.Slate50,
                        unfocusedContainerColor = KitchenColors.Slate50,
                        focusedBorderColor = KitchenColors.Emerald600,
                        unfocusedBorderColor = KitchenColors.Slate200
                    )
                )
                val canAddCustom = customName.isNotBlank() &&
                    pendingCustomPrice != null &&
                    pendingCustomPrice >= 0.0
                Button(
                    onClick = {
                        if (canAddCustom && pendingCustomPrice != null) {
                            addOrIncrementItem(customName, pendingCustomPrice)
                            customName = ""
                            customPriceText = ""
                        }
                    },
                    enabled = canAddCustom,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("add_custom_item_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KitchenColors.Slate900,
                        contentColor = KitchenColors.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Add custom item to order",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Order Cart List
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = KitchenColors.Slate50,
            border = BorderStroke(1.dp, KitchenColors.Slate200)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = KitchenColors.Slate700,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Order Items ($totalQty)",
                            style = MaterialTheme.typography.labelLarge,
                            color = KitchenColors.Slate800
                        )
                    }
                    if (cartItems.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                cartItems = emptyList()
                                cashReceivedText = ""
                            },
                            modifier = Modifier.testTag("cart_clear_button")
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = KitchenColors.Rose600
                            )
                        }
                    }
                }

                if (cartItems.isEmpty()) {
                    Text(
                        text = if (pendingCustomLine != null) {
                            "1 item ready: ${pendingCustomLine.name} (${formatLe(pendingCustomLine.unitPrice)})"
                        } else {
                            "Tap dishes above or add a custom item to build the order."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate500,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    cartItems.forEach { line ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = KitchenColors.White,
                            border = BorderStroke(1.dp, KitchenColors.Slate200.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = line.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = KitchenColors.Slate900,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatLe(line.unitPrice)} × ${line.qty} = ${formatLe(line.lineTotal)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = KitchenColors.Emerald700
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { updateLineQty(line.id, -1) },
                                        modifier = Modifier.testTag("cart_dec_${line.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Remove,
                                            contentDescription = "Decrease quantity",
                                            tint = KitchenColors.Slate700,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Text(
                                        text = line.qty.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = KitchenColors.Slate900
                                    )
                                    IconButton(
                                        onClick = { updateLineQty(line.id, 1) },
                                        modifier = Modifier.testTag("cart_inc_${line.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Increase quantity",
                                            tint = KitchenColors.Emerald600,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { removeLine(line.id) },
                                        modifier = Modifier.testTag("cart_remove_${line.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Remove item",
                                            tint = KitchenColors.Slate400,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Payment Method & Charge-to-Tab Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.labelMedium,
                color = KitchenColors.Slate600
            )
            val allOptions = AppDefaults.paymentMethods + MODE_CHARGE_TO_TAB
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allOptions.forEach { method ->
                    val selected = selectedMode == method
                    val isTabOption = method == MODE_CHARGE_TO_TAB
                    val chipBg = when {
                        selected && isTabOption -> KitchenColors.Amber500
                        selected -> KitchenColors.Slate900
                        isTabOption -> KitchenColors.Amber50
                        else -> KitchenColors.Slate50
                    }
                    val chipBorder = when {
                        selected && isTabOption -> KitchenColors.Amber600
                        selected -> KitchenColors.Slate900
                        isTabOption -> KitchenColors.Amber200
                        else -> KitchenColors.Slate200
                    }
                    val chipFg = when {
                        selected -> KitchenColors.White
                        isTabOption -> KitchenColors.Amber800
                        else -> KitchenColors.Slate700
                    }
                    val chipIcon = when (method) {
                        "Cash" -> Icons.Filled.Payments
                        "Orange Money", "Afrimoney" -> Icons.Filled.PhoneAndroid
                        "Bank Transfer" -> Icons.Filled.AccountBalance
                        else -> Icons.Filled.PersonAdd
                    }
                    Surface(
                        onClick = { selectedMode = method },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pay_mode_${method.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(12.dp),
                        color = chipBg,
                        border = BorderStroke(1.dp, chipBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = chipIcon,
                                contentDescription = null,
                                tint = chipFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = method,
                                style = MaterialTheme.typography.labelMedium,
                                color = chipFg
                            )
                        }
                    }
                }
            }
        }

        // Customer Name Input when Charge to Tab is active
        AnimatedVisibility(visible = isChargeToTab) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = KitchenColors.Amber50,
                border = BorderStroke(1.dp, KitchenColors.Amber200)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledTextField(
                        label = "Customer Name (for Credit Tab)",
                        value = tabCustomerName,
                        onValueChange = { tabCustomerName = it },
                        placeholder = "e.g., Mohamed Kamara",
                        accentColor = KitchenColors.Amber600,
                        testTag = "cart_tab_customer_input"
                    )
                    if (existingCustomerNames.isNotEmpty()) {
                        Text(
                            text = "Recent Customers",
                            style = MaterialTheme.typography.labelSmall,
                            color = KitchenColors.Amber800
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            existingCustomerNames.take(6).forEach { customer ->
                                Surface(
                                    onClick = { tabCustomerName = customer },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = KitchenColors.White,
                                    border = BorderStroke(1.dp, KitchenColors.Amber200)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = customer,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KitchenColors.Amber900
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pre-Confirmation Total & Change Calculator Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = KitchenColors.Slate900
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = KitchenColors.Amber400,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "TOTAL CALCULATOR",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = KitchenColors.Amber400
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(KitchenColors.Slate800)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "$totalQty ${if (totalQty == 1) "item" else "items"} • $selectedMode",
                            style = MaterialTheme.typography.labelSmall,
                            color = KitchenColors.Slate300
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = if (isChargeToTab) "Tab Total" else "Grand Total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KitchenColors.Slate400
                    )
                    Text(
                        text = formatLe(grandTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        color = KitchenColors.White,
                        modifier = Modifier.testTag("calc_grand_total")
                    )
                }

                if (isCashPayment) {
                    HorizontalDivider(color = KitchenColors.Slate700.copy(alpha = 0.7f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Cash Received (Optional — Calculate Change)",
                            style = MaterialTheme.typography.labelSmall,
                            color = KitchenColors.Slate400
                        )
                        OutlinedTextField(
                            value = cashReceivedText,
                            onValueChange = { cashReceivedText = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_cash_received_input"),
                            placeholder = {
                                Text(
                                    text = "Enter amount paid by customer (Le)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = KitchenColors.Slate400
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = KitchenColors.Slate800,
                                unfocusedContainerColor = KitchenColors.Slate800,
                                focusedTextColor = KitchenColors.White,
                                unfocusedTextColor = KitchenColors.White,
                                focusedBorderColor = KitchenColors.Amber400,
                                unfocusedBorderColor = KitchenColors.Slate700
                            )
                        )

                        if (grandTotal > 0.0) {
                            val quickAmounts = remember(grandTotal) {
                                val next50 = (ceil(grandTotal / 50.0) * 50.0).coerceAtLeast(50.0)
                                val next100 = (ceil(grandTotal / 100.0) * 100.0).coerceAtLeast(100.0)
                                val next200 = (ceil(grandTotal / 200.0) * 200.0).coerceAtLeast(200.0)
                                listOf(grandTotal, next50, next100, next200).distinct()
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickAmounts.forEachIndexed { idx, amt ->
                                    val label = if (idx == 0) "Exact" else "Le ${amt.toInt()}"
                                    Surface(
                                        onClick = {
                                            cashReceivedText = String.format(Locale.US, "%.2f", amt)
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag(if (idx == 0) "calc_exact_cash_chip" else "calc_quick_cash_${amt.toInt()}"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = KitchenColors.Slate800,
                                        border = BorderStroke(1.dp, KitchenColors.Slate700)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = KitchenColors.Amber400
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (changeDue != null && grandTotal > 0.0) {
                            val isEnough = changeDue >= 0.0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isEnough) KitchenColors.Emerald400.copy(alpha = 0.16f)
                                        else KitchenColors.Rose400.copy(alpha = 0.16f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("calc_change_due_label"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isEnough) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = if (isEnough) KitchenColors.Emerald400 else KitchenColors.Rose400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isEnough) "Change Due" else "Remaining Balance",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isEnough) KitchenColors.Emerald400 else KitchenColors.Rose400
                                    )
                                }
                                Text(
                                    text = formatLe(if (isEnough) changeDue else -changeDue),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isEnough) KitchenColors.Emerald400 else KitchenColors.Rose400
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (isChargeToTab) {
                            "Order will be added to Customer Balances as an unpaid credit tab."
                        } else {
                            "Exact digital transfer via $selectedMode — receipt opens after confirmation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = KitchenColors.Slate300
                    )
                }
            }
        }

        // Confirm Button
        val isValid = effectiveItems.isNotEmpty() && grandTotal >= 0.0 && (!isChargeToTab || tabCustomerName.isNotBlank())
        Button(
            onClick = {
                if (isValid) {
                    if (isChargeToTab) {
                        onChargeToTab(
                            tabCustomerName.trim(),
                            date,
                            summaryProductText,
                            totalQty.coerceAtLeast(1),
                            grandTotal
                        )
                    } else {
                        val receiptLines = effectiveItems.map { line ->
                            ReceiptLineItem(
                                name = line.name,
                                qty = line.qty,
                                unitPrice = line.unitPrice,
                                lineTotal = line.lineTotal
                            )
                        }
                        onSaveSale(
                            date,
                            time,
                            summaryProductText,
                            totalQty.coerceAtLeast(1),
                            grandTotal,
                            selectedMode,
                            receiptLines,
                            cashReceived,
                            changeDue
                        )
                    }
                }
            },
            enabled = isValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .testTag("save_sale_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isChargeToTab) KitchenColors.Amber500 else KitchenColors.Emerald600,
                contentColor = KitchenColors.White
            )
        ) {
            Text(
                text = when {
                    !isValid && isChargeToTab && effectiveItems.isNotEmpty() -> "Enter Customer Name to Charge Tab"
                    !isValid -> "Add Items to Calculate Total"
                    isChargeToTab -> "Charge to ${tabCustomerName.trim()}'s Tab (${formatLe(grandTotal)})"
                    else -> "Confirm Sale & Receipt (${formatLe(grandTotal)})"
                },
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
