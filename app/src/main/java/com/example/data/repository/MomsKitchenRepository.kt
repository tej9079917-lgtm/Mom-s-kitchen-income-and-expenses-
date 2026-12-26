package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.MomsKitchenDatabase
import com.example.data.local.QuickMenuItemEntity
import com.example.data.local.TransactionEntity
import com.example.data.remote.GoogleSheetsSyncClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.min

class MomsKitchenRepository(
    context: Context,
    private val database: MomsKitchenDatabase = MomsKitchenDatabase.getInstance(context),
    private val syncClient: GoogleSheetsSyncClient = GoogleSheetsSyncClient()
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "moms_kitchen_prefs",
        Context.MODE_PRIVATE
    )

    private val transactionDao = database.transactionDao()
    private val balanceDao = database.customerBalanceDao()
    private val menuDao = database.quickMenuDao()

    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val balances: Flow<List<CustomerBalanceEntity>> = balanceDao.observeAll()
    val menuItems: Flow<List<QuickMenuItemEntity>> = menuDao.observeAll()

    suspend fun ensureDefaultMenuInitialized() {
        if (!prefs.getBoolean(KEY_MENU_INITIALIZED, false) && menuDao.count() == 0) {
            menuDao.insertAll(AppDefaults.defaultMenuItems)
            prefs.edit().putBoolean(KEY_MENU_INITIALIZED, true).apply()
        } else if (!prefs.getBoolean(KEY_MENU_INITIALIZED, false)) {
            prefs.edit().putBoolean(KEY_MENU_INITIALIZED, true).apply()
        }
    }

    fun getScriptUrl(): String {
        val saved = prefs.getString(KEY_SCRIPT_URL, null)
        if (saved == null) {
            prefs.edit().putString(KEY_SCRIPT_URL, AppDefaults.DEFAULT_SCRIPT_URL).apply()
            return AppDefaults.DEFAULT_SCRIPT_URL
        }
        return saved
    }

    fun saveScriptUrl(url: String) {
        prefs.edit().putString(KEY_SCRIPT_URL, url.trim()).apply()
    }

    suspend fun addSale(date: String, time: String, product: String, qty: Int, amount: Double) {
        val entity = TransactionEntity(
            id = System.currentTimeMillis(),
            type = "sale",
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            category = null,
            time = time.trim().ifBlank { GoogleSheetsSyncClient.currentTimeString() }
        )
        transactionDao.insert(entity)
    }

    suspend fun addExpense(
        date: String,
        category: String,
        product: String,
        qty: Int,
        amount: Double
    ) {
        val entity = TransactionEntity(
            id = System.currentTimeMillis(),
            type = "expense",
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            category = category
        )
        transactionDao.insert(entity)
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    suspend fun addBalance(
        name: String,
        date: String,
        product: String,
        qty: Int,
        amount: Double
    ) {
        val entity = CustomerBalanceEntity(
            id = System.currentTimeMillis(),
            name = name.trim(),
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            status = "Unpaid"
        )
        balanceDao.insert(entity)
    }

    suspend fun markBalancePaid(id: Long): CustomerBalanceEntity? {
        val balance = balanceDao.getById(id) ?: return null
        val paidAmt = balance.amount
        val updated = balance.copy(amount = 0.0, status = "Paid")
        balanceDao.update(updated)
        transactionDao.insert(
            TransactionEntity(
                id = System.currentTimeMillis(),
                type = "sale",
                date = GoogleSheetsSyncClient.todayString(),
                product = "Tab Payment (${balance.name} - ${balance.product})",
                qty = balance.qty,
                amount = paidAmt,
                category = null,
                time = GoogleSheetsSyncClient.currentTimeString()
            )
        )
        return balance
    }

    suspend fun recordPartialPayment(id: Long, payAmount: Double): Pair<CustomerBalanceEntity, Double>? {
        val balance = balanceDao.getById(id) ?: return null
        if (payAmount <= 0.0) return null
        val actualPaid = min(payAmount, balance.amount)
        val remaining = Math.round((balance.amount - actualPaid) * 100.0) / 100.0
        val updated = if (remaining <= 0.0) {
            balance.copy(amount = 0.0, status = "Paid")
        } else {
            balance.copy(amount = remaining)
        }
        balanceDao.update(updated)
        transactionDao.insert(
            TransactionEntity(
                id = System.currentTimeMillis(),
                type = "sale",
                date = GoogleSheetsSyncClient.todayString(),
                product = "Partial Tab Payment (${balance.name})",
                qty = 1,
                amount = actualPaid,
                category = null,
                time = GoogleSheetsSyncClient.currentTimeString()
            )
        )
        return updated to actualPaid
    }

    suspend fun deleteBalance(id: Long) {
        balanceDao.deleteById(id)
    }

    suspend fun addMenuItem(name: String, price: Double) {
        menuDao.insert(
            QuickMenuItemEntity(
                id = System.currentTimeMillis(),
                name = name.trim(),
                price = price
            )
        )
    }

    suspend fun deleteMenuItem(id: Long) {
        menuDao.deleteById(id)
    }

    suspend fun pushToCloud(urlOverride: String? = null): Result<Unit> {
        val url = (urlOverride ?: getScriptUrl()).trim()
        if (url.isBlank()) return Result.failure(IllegalArgumentException("Blank script URL"))
        val tx = transactionDao.getAllOnce()
        val bal = balanceDao.getAllOnce()
        return syncClient.pushToSheet(url, tx, bal)
    }

    suspend fun pullFromCloud(urlOverride: String? = null): Result<Unit> {
        val url = (urlOverride ?: getScriptUrl()).trim()
        if (url.isBlank()) return Result.failure(IllegalArgumentException("Blank script URL"))
        return syncClient.pullFromSheet(url).map { payload ->
            transactionDao.replaceAll(payload.transactions)
            balanceDao.replaceAll(payload.balances)
        }
    }

    suspend fun syncOnRefresh(): Result<Boolean> {
        val url = getScriptUrl().trim()
        if (url.isBlank()) return Result.success(false)

        val localTx = transactionDao.getAllOnce()
        val localBal = balanceDao.getAllOnce()

        val pullResult = syncClient.pullFromSheet(url)
        return pullResult.fold(
            onSuccess = { sheet ->
                if (sheet.transactions.isNotEmpty() || sheet.balances.isNotEmpty()) {
                    val sheetTxIds = sheet.transactions.map { it.id.toString() }.toSet()
                    val unsyncedTx = localTx.filter { it.id.toString() !in sheetTxIds }
                    val mergedTx = sheet.transactions + unsyncedTx

                    val sheetBalIds = sheet.balances.map { it.id.toString() }.toSet()
                    val unsyncedBal = localBal.filter { it.id.toString() !in sheetBalIds }
                    val mergedBal = sheet.balances + unsyncedBal

                    transactionDao.replaceAll(mergedTx)
                    balanceDao.replaceAll(mergedBal)

                    if (unsyncedTx.isNotEmpty() || unsyncedBal.isNotEmpty()) {
                        syncClient.pushToSheet(url, mergedTx, mergedBal)
                    }
                    Result.success(true)
                } else if (localTx.isNotEmpty() || localBal.isNotEmpty()) {
                    syncClient.pushToSheet(url, localTx, localBal).map { true }
                } else {
                    Result.success(true)
                }
            },
            onFailure = { err ->
                if (localTx.isNotEmpty() || localBal.isNotEmpty()) {
                    syncClient.pushToSheet(url, localTx, localBal).map { true }
                } else {
                    Result.failure(err)
                }
            }
        )
    }

    suspend fun exportCsvFile(context: Context): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val tx = transactionDao.getAllOnce()
            val bal = balanceDao.getAllOnce()
            val sb = StringBuilder()
            sb.append("Type,Date,Time,Name/Product,Quantity,Amount/Status\n")
            tx.forEach { t ->
                val safeProduct = t.product.replace("\"", "\"\"")
                val timeCol = t.time.orEmpty()
                sb.append("${t.type},${t.date},$timeCol,\"$safeProduct\",${t.qty},${t.amount}\n")
            }
            bal.forEach { b ->
                val safeDesc = "${b.name} - ${b.product}".replace("\"", "\"\"")
                sb.append("Balance,${b.date},,\"$safeDesc\",${b.qty},${b.amount} (${b.status})\n")
            }

            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(
                exportDir,
                "moms_kitchen_financials_${GoogleSheetsSyncClient.todayString()}.csv"
            )
            file.writeText(sb.toString())
            file
        }
    }

    companion object {
        private const val KEY_SCRIPT_URL = "moms_kitchen_sheet_url"
        private const val KEY_MENU_INITIALIZED = "moms_kitchen_menu_initialized"
    }
}
