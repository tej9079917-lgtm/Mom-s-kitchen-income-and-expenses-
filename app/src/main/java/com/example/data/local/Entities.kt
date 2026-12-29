package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: Long,
    val type: String, // "sale" or "expense"
    val date: String, // YYYY-MM-DD
    val product: String,
    val qty: Int,
    val amount: Double,
    val category: String? = null,
    val time: String? = null, // HH:mm (24-hour local time)
    val paymentMethod: String? = null, // Cash, Orange Money, Afrimoney, Bank Transfer
    val updatedAt: Long = 0L
)

@Entity(tableName = "balances")
data class CustomerBalanceEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val date: String, // YYYY-MM-DD
    val product: String,
    val qty: Int,
    val amount: Double,
    val status: String, // "Unpaid" or "Paid"
    val updatedAt: Long = 0L
)

@Entity(tableName = "menu_items")
data class QuickMenuItemEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val price: Double
)

@Entity(tableName = "sync_tombstones")
data class SyncTombstoneEntity(
    @PrimaryKey val key: String, // "${entityType}_${entityId}"
    val entityType: String, // "transaction" or "balance"
    val entityId: Long,
    val deletedAt: Long
)

object AppDefaults {
    const val DEFAULT_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbwojylnsoCuy5nGj-F9GOylS7NI64wFPDeIn8IrQrQx3bamS9r3hegLM2CAYIFGuShy/exec"

    const val LIVE_SHEET_VIEW_URL =
        "https://docs.google.com/spreadsheets/d/e/2PACX-1vT01NDZ7jX62zqMlPVN2pVyF8_cbSA3KXtZY00Koh0mtN3Yy8C5bZWHw7nRTHa-tsiFlNNguyRVaXJT/pubhtml"

    const val DEFAULT_PAYMENT_METHOD = "Cash"
    const val DEFAULT_SHOP_TAGLINE = "Fresh Home-Cooked Meals"

    val paymentMethods = listOf(
        "Cash",
        "Orange Money",
        "Afrimoney",
        "Bank Transfer"
    )

    val defaultMenuItems = listOf(
        QuickMenuItemEntity(id = 1L, name = "Jollof Rice & Chicken", price = 50.0),
        QuickMenuItemEntity(id = 2L, name = "Cassava Leaves & Rice", price = 45.0),
        QuickMenuItemEntity(id = 3L, name = "Fried Rice & Fish", price = 55.0),
        QuickMenuItemEntity(id = 4L, name = "Plasasas & Rice", price = 40.0),
        QuickMenuItemEntity(id = 5L, name = "Grilled Chicken", price = 35.0),
        QuickMenuItemEntity(id = 6L, name = "Soft Drink / Water", price = 10.0)
    )

    val expenseCategories = listOf(
        "Ingredients" to "Ingredients & Food Supplies",
        "Gas & Fuel" to "Gas, Charcoal & Fuel",
        "Staff Wages" to "Staff Wages & Allowances",
        "Utilities & Rent" to "Utilities, Water & Rent",
        "Packaging & Other" to "Packaging & Miscellaneous"
    )
}
