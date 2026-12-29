package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.MomsKitchenDatabase
import com.example.data.local.QuickMenuItemEntity
import com.example.data.local.SyncTombstoneEntity
import com.example.data.local.TransactionEntity
import com.example.data.remote.GoogleSheetsSyncClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.min

data class SmartSyncResult(
    val mergedTransactionCount: Int,
    val mergedBalanceCount: Int,
    val pushedChanges: Boolean
)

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
    private val tombstoneDao = database.syncTombstoneDao()

    val transactions: Flow<List<TransactionEntity>> = transactionDao.observeAll()
    val balances: Flow<List<CustomerBalanceEntity>> = balanceDao.observeAll()
    val menuItems: Flow<List<QuickMenuItemEntity>> = menuDao.observeAll()

    private val _pendingChanges = MutableStateFlow(prefs.getInt(KEY_PENDING_CHANGES, 0))
    val pendingChanges: StateFlow<Int> = _pendingChanges.asStateFlow()

    private val _lastSyncedAt = MutableStateFlow(prefs.getString(KEY_LAST_SYNCED_AT, null))
    val lastSyncedAt: StateFlow<String?> = _lastSyncedAt.asStateFlow()

    private val _shopTagline = MutableStateFlow(
        prefs.getString(KEY_SHOP_TAGLINE, AppDefaults.DEFAULT_SHOP_TAGLINE)
            ?: AppDefaults.DEFAULT_SHOP_TAGLINE
    )
    val shopTagline: StateFlow<String> = _shopTagline.asStateFlow()

    private val _shopPhone = MutableStateFlow(prefs.getString(KEY_SHOP_PHONE, "") ?: "")
    val shopPhone: StateFlow<String> = _shopPhone.asStateFlow()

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

    fun saveShopDetails(tagline: String, phone: String) {
        val cleanTagline = tagline.trim().ifBlank { AppDefaults.DEFAULT_SHOP_TAGLINE }
        val cleanPhone = phone.trim()
        prefs.edit()
            .putString(KEY_SHOP_TAGLINE, cleanTagline)
            .putString(KEY_SHOP_PHONE, cleanPhone)
            .apply()
        _shopTagline.value = cleanTagline
        _shopPhone.value = cleanPhone
    }

    private fun incrementPendingChanges() {
        val updated = _pendingChanges.value + 1
        _pendingChanges.value = updated
        prefs.edit().putInt(KEY_PENDING_CHANGES, updated).apply()
    }

    private fun markSyncCompleted() {
        val now = GoogleSheetsSyncClient.currentDisplayDateTime()
        _pendingChanges.value = 0
        _lastSyncedAt.value = now
        prefs.edit()
            .putInt(KEY_PENDING_CHANGES, 0)
            .putString(KEY_LAST_SYNCED_AT, now)
            .apply()
    }

    suspend fun addSale(
        date: String,
        time: String,
        product: String,
        qty: Int,
        amount: Double,
        paymentMethod: String = AppDefaults.DEFAULT_PAYMENT_METHOD
    ): TransactionEntity {
        val now = System.currentTimeMillis()
        val entity = TransactionEntity(
            id = now,
            type = "sale",
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            category = null,
            time = time.trim().ifBlank { GoogleSheetsSyncClient.currentTimeString() },
            paymentMethod = paymentMethod.ifBlank { AppDefaults.DEFAULT_PAYMENT_METHOD },
            updatedAt = now
        )
        transactionDao.insert(entity)
        tombstoneDao.deleteByKey(tombstoneKey(TYPE_TX, entity.id))
        incrementPendingChanges()
        return entity
    }

    suspend fun addExpense(
        date: String,
        category: String,
        product: String,
        qty: Int,
        amount: Double
    ): TransactionEntity {
        val now = System.currentTimeMillis()
        val entity = TransactionEntity(
            id = now,
            type = "expense",
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            category = category,
            time = null,
            paymentMethod = null,
            updatedAt = now
        )
        transactionDao.insert(entity)
        tombstoneDao.deleteByKey(tombstoneKey(TYPE_TX, entity.id))
        incrementPendingChanges()
        return entity
    }

    suspend fun updateTransaction(updated: TransactionEntity) {
        val stamped = updated.copy(
            product = updated.product.trim(),
            qty = updated.qty.coerceAtLeast(1),
            paymentMethod = if (updated.type == "sale") {
                updated.paymentMethod?.ifBlank { AppDefaults.DEFAULT_PAYMENT_METHOD }
                    ?: AppDefaults.DEFAULT_PAYMENT_METHOD
            } else {
                null
            },
            updatedAt = System.currentTimeMillis()
        )
        transactionDao.update(stamped)
        tombstoneDao.deleteByKey(tombstoneKey(TYPE_TX, stamped.id))
        incrementPendingChanges()
    }

    suspend fun deleteTransaction(id: Long) {
        val now = System.currentTimeMillis()
        tombstoneDao.upsert(
            SyncTombstoneEntity(
                key = tombstoneKey(TYPE_TX, id),
                entityType = TYPE_TX,
                entityId = id,
                deletedAt = now
            )
        )
        transactionDao.deleteById(id)
        incrementPendingChanges()
    }

    suspend fun addBalance(
        name: String,
        date: String,
        product: String,
        qty: Int,
        amount: Double
    ): CustomerBalanceEntity {
        val now = System.currentTimeMillis()
        val entity = CustomerBalanceEntity(
            id = now,
            name = name.trim(),
            date = date,
            product = product.trim(),
            qty = qty.coerceAtLeast(1),
            amount = amount,
            status = "Unpaid",
            updatedAt = now
        )
        balanceDao.insert(entity)
        tombstoneDao.deleteByKey(tombstoneKey(TYPE_BAL, entity.id))
        incrementPendingChanges()
        return entity
    }

    suspend fun updateBalance(updated: CustomerBalanceEntity) {
        val stamped = updated.copy(
            name = updated.name.trim(),
            product = updated.product.trim(),
            qty = updated.qty.coerceAtLeast(1),
            amount = updated.amount.coerceAtLeast(0.0),
            status = if (updated.amount <= 0.0) "Paid" else updated.status,
            updatedAt = System.currentTimeMillis()
        )
        balanceDao.update(stamped)
        tombstoneDao.deleteByKey(tombstoneKey(TYPE_BAL, stamped.id))
        incrementPendingChanges()
    }

    suspend fun markBalancePaid(
        id: Long,
        paymentMethod: String = AppDefaults.DEFAULT_PAYMENT_METHOD
    ): Pair<CustomerBalanceEntity, TransactionEntity>? {
        val balance = balanceDao.getById(id) ?: return null
        val now = System.currentTimeMillis()
        val paidAmt = balance.amount
        val updated = balance.copy(amount = 0.0, status = "Paid", updatedAt = now)
        balanceDao.update(updated)
        val sale = TransactionEntity(
            id = now + 1L,
            type = "sale",
            date = GoogleSheetsSyncClient.todayString(),
            product = "Tab Payment (${balance.name} - ${balance.product})",
            qty = balance.qty,
            amount = paidAmt,
            category = null,
            time = GoogleSheetsSyncClient.currentTimeString(),
            paymentMethod = paymentMethod.ifBlank { AppDefaults.DEFAULT_PAYMENT_METHOD },
            updatedAt = now
        )
        transactionDao.insert(sale)
        incrementPendingChanges()
        return balance to sale
    }

    suspend fun recordPartialPayment(
        id: Long,
        payAmount: Double,
        paymentMethod: String = AppDefaults.DEFAULT_PAYMENT_METHOD
    ): Triple<CustomerBalanceEntity, Double, TransactionEntity>? {
        val balance = balanceDao.getById(id) ?: return null
        if (payAmount <= 0.0) return null
        val now = System.currentTimeMillis()
        val actualPaid = min(payAmount, balance.amount)
        val remaining = Math.round((balance.amount - actualPaid) * 100.0) / 100.0
        val updated = if (remaining <= 0.0) {
            balance.copy(amount = 0.0, status = "Paid", updatedAt = now)
        } else {
            balance.copy(amount = remaining, updatedAt = now)
        }
        balanceDao.update(updated)
        val sale = TransactionEntity(
            id = now + 1L,
            type = "sale",
            date = GoogleSheetsSyncClient.todayString(),
            product = "Partial Tab Payment (${balance.name})",
            qty = 1,
            amount = actualPaid,
            category = null,
            time = GoogleSheetsSyncClient.currentTimeString(),
            paymentMethod = paymentMethod.ifBlank { AppDefaults.DEFAULT_PAYMENT_METHOD },
            updatedAt = now
        )
        transactionDao.insert(sale)
        incrementPendingChanges()
        return Triple(updated, actualPaid, sale)
    }

    suspend fun deleteBalance(id: Long) {
        val now = System.currentTimeMillis()
        tombstoneDao.upsert(
            SyncTombstoneEntity(
                key = tombstoneKey(TYPE_BAL, id),
                entityType = TYPE_BAL,
                entityId = id,
                deletedAt = now
            )
        )
        balanceDao.deleteById(id)
        incrementPendingChanges()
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
        return syncClient.pushToSheet(url, tx, bal).onSuccess {
            tombstoneDao.clearAll()
            markSyncCompleted()
        }
    }

    suspend fun pullFromCloud(urlOverride: String? = null): Result<Unit> {
        val url = (urlOverride ?: getScriptUrl()).trim()
        if (url.isBlank()) return Result.failure(IllegalArgumentException("Blank script URL"))
        return syncClient.pullFromSheet(url).map { payload ->
            transactionDao.replaceAll(payload.transactions)
            balanceDao.replaceAll(payload.balances)
            tombstoneDao.clearAll()
            markSyncCompleted()
        }
    }

    /**
     * Conflict-safe Pull -> Merge -> Push synchronization.
     * - Pulls latest records from Google Sheets first so offline work on another device is never clobbered.
     * - Respects local delete tombstones (unless remote has a strictly newer updatedAt).
     * - Resolves same-ID edits using newest updatedAt while preserving locally enriched metadata (time/paymentMethod).
     * - Pushes unified state back to Google Sheets and clears pending queue only after confirmation.
     */
    suspend fun smartSync(urlOverride: String? = null): Result<SmartSyncResult> {
        val url = (urlOverride ?: getScriptUrl()).trim()
        if (url.isBlank()) {
            return Result.failure(IllegalArgumentException("Blank script URL"))
        }

        val localTx = transactionDao.getAllOnce()
        val localBal = balanceDao.getAllOnce()
        val tombstones = tombstoneDao.getAllOnce()
        val hasLocalPending = _pendingChanges.value > 0 || tombstones.isNotEmpty()

        val txTombstones = tombstones.filter { it.entityType == TYPE_TX }.associateBy { it.entityId }
        val balTombstones = tombstones.filter { it.entityType == TYPE_BAL }.associateBy { it.entityId }

        val pullResult = syncClient.pullFromSheet(url)
        return pullResult.fold(
            onSuccess = { remote ->
                val mergedTx = mergeTransactions(
                    local = localTx,
                    remote = remote.transactions,
                    tombstones = txTombstones,
                    preferLocalOnTie = hasLocalPending
                )
                val mergedBal = mergeBalances(
                    local = localBal,
                    remote = remote.balances,
                    tombstones = balTombstones,
                    preferLocalOnTie = hasLocalPending
                )

                transactionDao.replaceAll(mergedTx)
                balanceDao.replaceAll(mergedBal)

                val remoteTxIds = remote.transactions.map { it.id }.toSet()
                val remoteBalIds = remote.balances.map { it.id }.toSet()
                val mergedTxIds = mergedTx.map { it.id }.toSet()
                val mergedBalIds = mergedBal.map { it.id }.toSet()

                val needsPush = hasLocalPending ||
                    mergedTxIds != remoteTxIds ||
                    mergedBalIds != remoteBalIds ||
                    (remote.transactions.isEmpty() && mergedTx.isNotEmpty()) ||
                    (remote.balances.isEmpty() && mergedBal.isNotEmpty())

                if (needsPush) {
                    syncClient.pushToSheet(url, mergedTx, mergedBal).map {
                        tombstoneDao.clearAll()
                        markSyncCompleted()
                        SmartSyncResult(
                            mergedTransactionCount = mergedTx.size,
                            mergedBalanceCount = mergedBal.size,
                            pushedChanges = true
                        )
                    }
                } else {
                    tombstoneDao.clearAll()
                    markSyncCompleted()
                    Result.success(
                        SmartSyncResult(
                            mergedTransactionCount = mergedTx.size,
                            mergedBalanceCount = mergedBal.size,
                            pushedChanges = false
                        )
                    )
                }
            },
            onFailure = { err ->
                Result.failure(err)
            }
        )
    }

    private fun mergeTransactions(
        local: List<TransactionEntity>,
        remote: List<TransactionEntity>,
        tombstones: Map<Long, SyncTombstoneEntity>,
        preferLocalOnTie: Boolean
    ): List<TransactionEntity> {
        val localMap = local.associateBy { it.id }
        val remoteMap = remote.associateBy { it.id }
        val allIds = (localMap.keys + remoteMap.keys).sorted()

        return allIds.mapNotNull { id ->
            val localItem = localMap[id]
            val remoteItem = remoteMap[id]
            val tombstone = tombstones[id]

            if (tombstone != null && localItem == null) {
                if (remoteItem != null && remoteItem.updatedAt > tombstone.deletedAt) {
                    remoteItem
                } else {
                    null
                }
            } else if (localItem != null && remoteItem == null) {
                localItem
            } else if (localItem == null && remoteItem != null) {
                remoteItem
            } else if (localItem != null && remoteItem != null) {
                val winner = when {
                    localItem.updatedAt > remoteItem.updatedAt -> localItem
                    remoteItem.updatedAt > localItem.updatedAt -> remoteItem
                    preferLocalOnTie -> localItem
                    else -> remoteItem
                }
                // Preserve local time / paymentMethod if remote sheet lacks those columns
                winner.copy(
                    time = winner.time ?: localItem.time ?: remoteItem.time,
                    paymentMethod = if (winner.type == "sale") {
                        winner.paymentMethod
                            ?: localItem.paymentMethod
                            ?: remoteItem.paymentMethod
                            ?: AppDefaults.DEFAULT_PAYMENT_METHOD
                    } else {
                        null
                    }
                )
            } else {
                null
            }
        }
    }

    private fun mergeBalances(
        local: List<CustomerBalanceEntity>,
        remote: List<CustomerBalanceEntity>,
        tombstones: Map<Long, SyncTombstoneEntity>,
        preferLocalOnTie: Boolean
    ): List<CustomerBalanceEntity> {
        val localMap = local.associateBy { it.id }
        val remoteMap = remote.associateBy { it.id }
        val allIds = (localMap.keys + remoteMap.keys).sorted()

        return allIds.mapNotNull { id ->
            val localItem = localMap[id]
            val remoteItem = remoteMap[id]
            val tombstone = tombstones[id]

            if (tombstone != null && localItem == null) {
                if (remoteItem != null && remoteItem.updatedAt > tombstone.deletedAt) {
                    remoteItem
                } else {
                    null
                }
            } else if (localItem != null && remoteItem == null) {
                localItem
            } else if (localItem == null && remoteItem != null) {
                remoteItem
            } else if (localItem != null && remoteItem != null) {
                when {
                    localItem.updatedAt > remoteItem.updatedAt -> localItem
                    remoteItem.updatedAt > localItem.updatedAt -> remoteItem
                    preferLocalOnTie -> localItem
                    else -> remoteItem
                }
            } else {
                null
            }
        }
    }

    suspend fun exportCsvFile(context: Context): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val tx = transactionDao.getAllOnce()
            val bal = balanceDao.getAllOnce()
            val sb = StringBuilder()
            sb.append("Type,Date,Time,Name/Product,Quantity,Payment Method,Amount/Status\n")
            tx.forEach { t ->
                val safeProduct = t.product.replace("\"", "\"\"")
                val timeCol = t.time.orEmpty()
                val payCol = if (t.type == "sale") {
                    t.paymentMethod ?: AppDefaults.DEFAULT_PAYMENT_METHOD
                } else {
                    t.category.orEmpty()
                }
                sb.append("${t.type},${t.date},$timeCol,\"$safeProduct\",${t.qty},\"$payCol\",${t.amount}\n")
            }
            bal.forEach { b ->
                val safeDesc = "${b.name} - ${b.product}".replace("\"", "\"\"")
                sb.append("Balance,${b.date},,\"$safeDesc\",${b.qty},Tab,\"${b.amount} (${b.status})\"\n")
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

    private fun tombstoneKey(type: String, id: Long): String = "${type}_$id"

    companion object {
        private const val KEY_SCRIPT_URL = "moms_kitchen_sheet_url"
        private const val KEY_MENU_INITIALIZED = "moms_kitchen_menu_initialized"
        private const val KEY_PENDING_CHANGES = "moms_kitchen_pending_changes"
        private const val KEY_LAST_SYNCED_AT = "moms_kitchen_last_synced_at"
        private const val KEY_SHOP_TAGLINE = "moms_kitchen_shop_tagline"
        private const val KEY_SHOP_PHONE = "moms_kitchen_shop_phone"
        private const val TYPE_TX = "transaction"
        private const val TYPE_BAL = "balance"
    }
}
