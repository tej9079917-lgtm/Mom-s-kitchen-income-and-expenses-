package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDefaults
import com.example.data.local.CustomerBalanceEntity
import com.example.data.local.QuickMenuItemEntity
import com.example.data.local.TransactionEntity
import com.example.data.repository.MomsKitchenRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class MainTab {
    Dashboard,
    Transactions,
    Balances,
    Summary
}

enum class TxFilter {
    All,
    Sale,
    Expense
}

enum class BalanceFilter {
    All,
    Unpaid,
    Paid
}

enum class SyncVisualStatus {
    Ready,
    Syncing,
    Synced,
    Pending,
    Error
}

data class SyncBadgeState(
    val status: SyncVisualStatus = SyncVisualStatus.Ready,
    val label: String = "Ready"
)

sealed interface ActiveModal {
    data object None : ActiveModal
    data object QuickAdd : ActiveModal
    data object AddSale : ActiveModal
    data object MenuManager : ActiveModal
    data object AddExpense : ActiveModal
    data object AddBalance : ActiveModal
    data class EditTransaction(val transaction: TransactionEntity) : ActiveModal
    data class EditBalance(val balance: CustomerBalanceEntity) : ActiveModal
    data class PartialPayment(val balance: CustomerBalanceEntity) : ActiveModal
    data class SaleReceipt(val receipt: SaleReceiptData) : ActiveModal
    data object SpreadsheetSync : ActiveModal
}

data class MomsKitchenUiState(
    val currentDateDisplay: String = "",
    val activeTab: MainTab = MainTab.Dashboard,
    val activeModal: ActiveModal = ActiveModal.None,
    val syncBadge: SyncBadgeState = SyncBadgeState(),
    val pendingSyncCount: Int = 0,
    val lastSyncedAt: String? = null,
    val shopTagline: String = AppDefaults.DEFAULT_SHOP_TAGLINE,
    val shopPhone: String = "",
    val todaySales: Double = 0.0,
    val todayExpense: Double = 0.0,
    val todayNetProfit: Double = 0.0,
    val unpaidBalancesTop3: List<CustomerBalanceEntity> = emptyList(),
    val recentTransactionsTop3: List<TransactionEntity> = emptyList(),
    val txFilter: TxFilter = TxFilter.All,
    val txSearchQuery: String = "",
    val txDatePreset: TxDatePreset = TxDatePreset.All,
    val txCustomStartDate: String = LocalDate.now().minusDays(7).toString(),
    val txCustomEndDate: String = LocalDate.now().toString(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val filteredTxSalesTotal: Double = 0.0,
    val filteredTxExpenseTotal: Double = 0.0,
    val balanceFilter: BalanceFilter = BalanceFilter.All,
    val balanceSearchQuery: String = "",
    val totalOutstanding: Double = 0.0,
    val filteredBalances: List<CustomerBalanceEntity> = emptyList(),
    val existingCustomerNames: List<String> = emptyList(),
    val menuItems: List<QuickMenuItemEntity> = emptyList(),
    val summaryPeriodMode: SummaryPeriodMode = SummaryPeriodMode.Daily,
    val dailySummary: DailySummaryState = KitchenAnalytics.computeDailySummary(emptyList(), LocalDate.now()),
    val monthlySummary: MonthlySummaryState = KitchenAnalytics.computeMonthlySummary(emptyList(), YearMonth.now()),
    val scriptUrl: String = AppDefaults.DEFAULT_SCRIPT_URL
)

sealed interface UiEvent {
    data class Toast(val message: String) : UiEvent
    data class OpenUrl(val url: String) : UiEvent
    data class ShareCsv(val file: File) : UiEvent
    data class ShareText(val text: String, val chooserTitle: String) : UiEvent
    data class PrintReceipt(
        val receipt: SaleReceiptData,
        val shopTagline: String,
        val shopPhone: String
    ) : UiEvent
}

private data class FilterAndNavState(
    val activeTab: MainTab = MainTab.Dashboard,
    val activeModal: ActiveModal = ActiveModal.None,
    val syncBadge: SyncBadgeState = SyncBadgeState(),
    val txFilter: TxFilter = TxFilter.All,
    val txSearchQuery: String = "",
    val txDatePreset: TxDatePreset = TxDatePreset.All,
    val txCustomStartDate: String = LocalDate.now().minusDays(7).toString(),
    val txCustomEndDate: String = LocalDate.now().toString(),
    val balanceFilter: BalanceFilter = BalanceFilter.All,
    val balanceSearchQuery: String = "",
    val summaryPeriodMode: SummaryPeriodMode = SummaryPeriodMode.Daily,
    val selectedDailyDate: LocalDate = LocalDate.now(),
    val selectedMonth: YearMonth = YearMonth.now(),
    val scriptUrl: String = AppDefaults.DEFAULT_SCRIPT_URL
)

private data class RepoMetaState(
    val pendingCount: Int,
    val lastSyncedAt: String?,
    val shopTagline: String,
    val shopPhone: String
)

class MomsKitchenViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MomsKitchenRepository(application)

    private val navAndFilterState = MutableStateFlow(
        FilterAndNavState(scriptUrl = repository.getScriptUrl())
    )

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val repoMetaFlow = combine(
        repository.pendingChanges,
        repository.lastSyncedAt,
        repository.shopTagline,
        repository.shopPhone
    ) { pending, lastSynced, tagline, phone ->
        RepoMetaState(pending, lastSynced, tagline, phone)
    }

    val uiState: StateFlow<MomsKitchenUiState> = combine(
        repository.transactions,
        repository.balances,
        repository.menuItems,
        navAndFilterState,
        repoMetaFlow
    ) { transactions, balances, menuItems, controls, meta ->
        val today = LocalDate.now()
        val todayStr = today.toString()
        val dateDisplay = today.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))

        var todaySales = 0.0
        var todayExpense = 0.0
        transactions.forEach { t ->
            if (t.date == todayStr) {
                if (t.type == "sale") todaySales += t.amount
                if (t.type == "expense") todayExpense += t.amount
            }
        }
        val todayNet = todaySales - todayExpense

        val unpaidTop3 = balances.filter { it.status == "Unpaid" }.take(3)
        val recentTop3 = transactions.asReversed().take(3)

        val txQuery = controls.txSearchQuery.trim().lowercase(Locale.ROOT)
        val sevenDaysAgoStr = today.minusDays(6).toString()
        val currentMonthPrefix = YearMonth.from(today).toString()

        val filteredTx = transactions.filter { tx ->
            val matchesType = when (controls.txFilter) {
                TxFilter.All -> true
                TxFilter.Sale -> tx.type == "sale"
                TxFilter.Expense -> tx.type == "expense"
            }
            val matchesDate = when (controls.txDatePreset) {
                TxDatePreset.All -> true
                TxDatePreset.Today -> tx.date == todayStr
                TxDatePreset.Last7Days -> tx.date >= sevenDaysAgoStr && tx.date <= todayStr
                TxDatePreset.ThisMonth -> tx.date.startsWith(currentMonthPrefix)
                TxDatePreset.Custom -> tx.date >= controls.txCustomStartDate && tx.date <= controls.txCustomEndDate
            }
            val matchesQuery = txQuery.isEmpty() ||
                tx.product.lowercase(Locale.ROOT).contains(txQuery) ||
                (tx.category?.lowercase(Locale.ROOT)?.contains(txQuery) == true) ||
                (tx.paymentMethod?.lowercase(Locale.ROOT)?.contains(txQuery) == true) ||
                tx.date.contains(txQuery)
            matchesType && matchesDate && matchesQuery
        }.asReversed()

        val filteredSalesTotal = filteredTx.filter { it.type == "sale" }.sumOf { it.amount }
        val filteredExpenseTotal = filteredTx.filter { it.type == "expense" }.sumOf { it.amount }

        val totalOutstanding = balances
            .filter { it.status == "Unpaid" }
            .sumOf { it.amount }

        val balQuery = controls.balanceSearchQuery.trim().lowercase(Locale.ROOT)
        val filteredBal = balances.filter { b ->
            val matchesStatus = when (controls.balanceFilter) {
                BalanceFilter.All -> true
                BalanceFilter.Unpaid -> b.status == "Unpaid"
                BalanceFilter.Paid -> b.status == "Paid"
            }
            val matchesQuery = balQuery.isEmpty() ||
                b.name.lowercase(Locale.ROOT).contains(balQuery) ||
                b.product.lowercase(Locale.ROOT).contains(balQuery)
            matchesStatus && matchesQuery
        }.asReversed()

        val customerNames = balances
            .map { it.name.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase(Locale.ROOT) }
            .take(10)

        val dailySummary = KitchenAnalytics.computeDailySummary(
            transactions = transactions,
            selectedDate = controls.selectedDailyDate
        )
        val monthlySummary = KitchenAnalytics.computeMonthlySummary(
            transactions = transactions,
            selectedMonth = controls.selectedMonth
        )

        val effectiveBadge = if (
            controls.syncBadge.status != SyncVisualStatus.Syncing &&
            meta.pendingCount > 0
        ) {
            SyncBadgeState(SyncVisualStatus.Pending, "Pending (${meta.pendingCount})")
        } else {
            controls.syncBadge
        }

        MomsKitchenUiState(
            currentDateDisplay = dateDisplay,
            activeTab = controls.activeTab,
            activeModal = controls.activeModal,
            syncBadge = effectiveBadge,
            pendingSyncCount = meta.pendingCount,
            lastSyncedAt = meta.lastSyncedAt,
            shopTagline = meta.shopTagline,
            shopPhone = meta.shopPhone,
            todaySales = todaySales,
            todayExpense = todayExpense,
            todayNetProfit = todayNet,
            unpaidBalancesTop3 = unpaidTop3,
            recentTransactionsTop3 = recentTop3,
            txFilter = controls.txFilter,
            txSearchQuery = controls.txSearchQuery,
            txDatePreset = controls.txDatePreset,
            txCustomStartDate = controls.txCustomStartDate,
            txCustomEndDate = controls.txCustomEndDate,
            filteredTransactions = filteredTx,
            filteredTxSalesTotal = filteredSalesTotal,
            filteredTxExpenseTotal = filteredExpenseTotal,
            balanceFilter = controls.balanceFilter,
            balanceSearchQuery = controls.balanceSearchQuery,
            totalOutstanding = totalOutstanding,
            filteredBalances = filteredBal,
            existingCustomerNames = customerNames,
            menuItems = menuItems,
            summaryPeriodMode = controls.summaryPeriodMode,
            dailySummary = dailySummary,
            monthlySummary = monthlySummary,
            scriptUrl = controls.scriptUrl
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MomsKitchenUiState(
            currentDateDisplay = LocalDate.now()
                .format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultMenuInitialized()
            autoSmartSync()
        }
    }

    fun switchTab(tab: MainTab) {
        navAndFilterState.value = navAndFilterState.value.copy(activeTab = tab)
    }

    fun openTodayDailyReport() {
        navAndFilterState.value = navAndFilterState.value.copy(
            activeTab = MainTab.Summary,
            summaryPeriodMode = SummaryPeriodMode.Daily,
            selectedDailyDate = LocalDate.now()
        )
    }

    fun openModal(modal: ActiveModal) {
        navAndFilterState.value = navAndFilterState.value.copy(activeModal = modal)
    }

    fun closeModal() {
        navAndFilterState.value = navAndFilterState.value.copy(activeModal = ActiveModal.None)
    }

    fun setTxFilter(filter: TxFilter) {
        navAndFilterState.value = navAndFilterState.value.copy(txFilter = filter)
    }

    fun setTxSearchQuery(query: String) {
        navAndFilterState.value = navAndFilterState.value.copy(txSearchQuery = query)
    }

    fun setTxDatePreset(preset: TxDatePreset) {
        navAndFilterState.value = navAndFilterState.value.copy(txDatePreset = preset)
    }

    fun setTxCustomDateRange(startDate: String, endDate: String) {
        val orderedStart = if (startDate <= endDate) startDate else endDate
        val orderedEnd = if (startDate <= endDate) endDate else startDate
        navAndFilterState.value = navAndFilterState.value.copy(
            txDatePreset = TxDatePreset.Custom,
            txCustomStartDate = orderedStart,
            txCustomEndDate = orderedEnd
        )
    }

    fun clearTxFilters() {
        navAndFilterState.value = navAndFilterState.value.copy(
            txFilter = TxFilter.All,
            txSearchQuery = "",
            txDatePreset = TxDatePreset.All
        )
    }

    fun setBalanceFilter(filter: BalanceFilter) {
        navAndFilterState.value = navAndFilterState.value.copy(balanceFilter = filter)
    }

    fun setBalanceSearchQuery(query: String) {
        navAndFilterState.value = navAndFilterState.value.copy(balanceSearchQuery = query)
    }

    fun setSummaryPeriodMode(mode: SummaryPeriodMode) {
        navAndFilterState.value = navAndFilterState.value.copy(summaryPeriodMode = mode)
    }

    fun previousDailyDate() {
        val current = navAndFilterState.value.selectedDailyDate
        navAndFilterState.value = navAndFilterState.value.copy(selectedDailyDate = current.minusDays(1))
    }

    fun nextDailyDate() {
        val current = navAndFilterState.value.selectedDailyDate
        navAndFilterState.value = navAndFilterState.value.copy(selectedDailyDate = current.plusDays(1))
    }

    fun selectDailyDate(dateStr: String) {
        runCatching { LocalDate.parse(dateStr) }.getOrNull()?.let { parsed ->
            navAndFilterState.value = navAndFilterState.value.copy(selectedDailyDate = parsed)
        }
    }

    fun previousMonth() {
        val current = navAndFilterState.value.selectedMonth
        navAndFilterState.value = navAndFilterState.value.copy(selectedMonth = current.minusMonths(1))
    }

    fun nextMonth() {
        val current = navAndFilterState.value.selectedMonth
        navAndFilterState.value = navAndFilterState.value.copy(selectedMonth = current.plusMonths(1))
    }

    fun selectMonth(yearMonth: YearMonth) {
        navAndFilterState.value = navAndFilterState.value.copy(selectedMonth = yearMonth)
    }

    fun saveSale(
        date: String,
        time: String,
        product: String,
        qty: Int,
        amount: Double,
        paymentMethod: String,
        lineItems: List<ReceiptLineItem> = emptyList(),
        cashReceived: Double? = null,
        changeDue: Double? = null
    ) {
        viewModelScope.launch {
            val saved = repository.addSale(
                date = date,
                time = time,
                product = product,
                qty = qty,
                amount = amount,
                paymentMethod = paymentMethod
            )
            val receipt = SaleReceiptData(
                receiptNumber = "MK-${saved.id.toString().takeLast(6)}",
                date = saved.date,
                time = saved.time,
                items = lineItems.ifEmpty { KitchenAnalytics.formatReceiptFromTransaction(saved).items },
                productSummary = saved.product,
                totalQty = saved.qty,
                grandTotal = saved.amount,
                paymentMethod = saved.paymentMethod ?: AppDefaults.DEFAULT_PAYMENT_METHOD,
                cashReceived = cashReceived,
                changeDue = changeDue
            )
            openModal(ActiveModal.SaleReceipt(receipt))
            emitToast("Sale recorded via ${receipt.paymentMethod}!")
            autoSmartSync()
        }
    }

    fun chargeCartToTab(
        customerName: String,
        date: String,
        product: String,
        qty: Int,
        amount: Double
    ) {
        viewModelScope.launch {
            repository.addBalance(customerName, date, product, qty, amount)
            closeModal()
            emitToast("Charged order to ${customerName.trim()}'s credit tab!")
            autoSmartSync()
        }
    }

    fun openReceiptForTransaction(tx: TransactionEntity) {
        if (tx.type != "sale") return
        val receipt = KitchenAnalytics.formatReceiptFromTransaction(tx)
        openModal(ActiveModal.SaleReceipt(receipt))
    }

    fun shareReceiptText(receipt: SaleReceiptData) {
        viewModelScope.launch {
            val text = ReceiptPrinter.buildReceiptShareText(
                receipt = receipt,
                shopTagline = repository.shopTagline.value,
                shopPhone = repository.shopPhone.value
            )
            _events.emit(UiEvent.ShareText(text = text, chooserTitle = "Share Customer Receipt"))
        }
    }

    fun printReceipt(receipt: SaleReceiptData) {
        viewModelScope.launch {
            _events.emit(
                UiEvent.PrintReceipt(
                    receipt = receipt,
                    shopTagline = repository.shopTagline.value,
                    shopPhone = repository.shopPhone.value
                )
            )
        }
    }

    fun saveShopDetails(tagline: String, phone: String) {
        repository.saveShopDetails(tagline, phone)
        emitToast("Receipt header details saved!")
    }

    fun shareDailyReport() {
        viewModelScope.launch {
            val text = KitchenAnalytics.formatDailyReportShareText(uiState.value.dailySummary)
            _events.emit(UiEvent.ShareText(text = text, chooserTitle = "Share Daily Closing Report"))
        }
    }

    fun saveExpense(date: String, category: String, product: String, qty: Int, amount: Double) {
        viewModelScope.launch {
            repository.addExpense(date, category, product, qty, amount)
            closeModal()
            emitToast("Daily expenditure recorded successfully!")
            autoSmartSync()
        }
    }

    fun updateTransaction(updated: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(updated)
            closeModal()
            emitToast("Transaction updated!")
            autoSmartSync()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            emitToast("Transaction deleted.")
            autoSmartSync()
        }
    }

    fun saveBalance(name: String, date: String, product: String, qty: Int, amount: Double) {
        viewModelScope.launch {
            repository.addBalance(name, date, product, qty, amount)
            closeModal()
            emitToast("Customer payment balance recorded!")
            autoSmartSync()
        }
    }

    fun updateBalance(updated: CustomerBalanceEntity) {
        viewModelScope.launch {
            repository.updateBalance(updated)
            closeModal()
            emitToast("Customer tab updated!")
            autoSmartSync()
        }
    }

    fun markBalancePaid(id: Long, paymentMethod: String = AppDefaults.DEFAULT_PAYMENT_METHOD) {
        viewModelScope.launch {
            val result = repository.markBalancePaid(id, paymentMethod)
            if (result != null) {
                val (paid, _) = result
                emitToast("Marked ${paid.name}'s tab as Paid & added to Sales!")
                autoSmartSync()
            }
        }
    }

    fun recordPartialPayment(
        id: Long,
        payAmount: Double,
        paymentMethod: String = AppDefaults.DEFAULT_PAYMENT_METHOD
    ) {
        viewModelScope.launch {
            val result = repository.recordPartialPayment(id, payAmount, paymentMethod)
            if (result != null) {
                val (updated, actualPaid, _) = result
                closeModal()
                emitToast(
                    String.format(
                        Locale.US,
                        "Recorded Le %.2f (%s) from %s!",
                        actualPaid,
                        paymentMethod,
                        updated.name
                    )
                )
                autoSmartSync()
            }
        }
    }

    fun deleteBalance(id: Long) {
        viewModelScope.launch {
            repository.deleteBalance(id)
            emitToast("Customer balance record deleted.")
            autoSmartSync()
        }
    }

    fun addMenuItem(name: String, price: Double) {
        viewModelScope.launch {
            repository.addMenuItem(name, price)
            emitToast("Dish added to Quick Menu!")
        }
    }

    fun deleteMenuItem(id: Long) {
        viewModelScope.launch {
            repository.deleteMenuItem(id)
            emitToast("Menu item removed.")
        }
    }

    fun saveScriptUrl(url: String) {
        val trimmed = url.trim()
        repository.saveScriptUrl(trimmed)
        navAndFilterState.value = navAndFilterState.value.copy(scriptUrl = trimmed)
        emitToast("Google Sheet Web App URL saved successfully!")
    }

    fun smartSyncNow(urlInput: String? = null, closeSheetOnSuccess: Boolean = false) {
        val trimmed = (urlInput ?: repository.getScriptUrl()).trim()
        if (trimmed.isBlank()) {
            emitToast("Please enter a valid Google Apps Script Web App URL.")
            return
        }
        viewModelScope.launch {
            repository.saveScriptUrl(trimmed)
            navAndFilterState.value = navAndFilterState.value.copy(scriptUrl = trimmed)
            updateSyncBadge(SyncVisualStatus.Syncing, "Merging...")
            val result = repository.smartSync(trimmed)
            result.fold(
                onSuccess = { summary ->
                    updateSyncBadge(SyncVisualStatus.Synced, "Synced")
                    if (closeSheetOnSuccess) closeModal()
                    emitToast(
                        "Merged & synced (${summary.mergedTransactionCount} entries, ${summary.mergedBalanceCount} tabs)!"
                    )
                },
                onFailure = {
                    val pending = repository.pendingChanges.value
                    if (pending > 0) {
                        updateSyncBadge(SyncVisualStatus.Pending, "Pending ($pending)")
                        emitToast("Offline — $pending local change(s) queued safely.")
                    } else {
                        updateSyncBadge(SyncVisualStatus.Error, "Sync Error")
                        emitToast("Could not reach Google Sheet. Check connection & URL.")
                    }
                }
            )
        }
    }

    fun pushToCloud(urlInput: String) {
        val trimmed = urlInput.trim()
        if (trimmed.isBlank()) {
            emitToast("Please enter a valid Google Apps Script Web App URL.")
            return
        }
        viewModelScope.launch {
            repository.saveScriptUrl(trimmed)
            navAndFilterState.value = navAndFilterState.value.copy(scriptUrl = trimmed)
            updateSyncBadge(SyncVisualStatus.Syncing, "Pushing...")
            val result = repository.pushToCloud(trimmed)
            closeModal()
            result.fold(
                onSuccess = {
                    updateSyncBadge(SyncVisualStatus.Synced, "Synced")
                    emitToast("Successfully pushed data to Google Sheet!")
                },
                onFailure = {
                    updateSyncBadge(SyncVisualStatus.Error, "Sync Error")
                    emitToast("Sync error. Check your Google Sheet URL & access.")
                }
            )
        }
    }

    fun pullFromCloud(urlInput: String) {
        val trimmed = urlInput.trim()
        if (trimmed.isBlank()) {
            emitToast("Please enter your Google Apps Script Web App URL first.")
            return
        }
        viewModelScope.launch {
            repository.saveScriptUrl(trimmed)
            navAndFilterState.value = navAndFilterState.value.copy(scriptUrl = trimmed)
            updateSyncBadge(SyncVisualStatus.Syncing, "Pulling...")
            val result = repository.pullFromCloud(trimmed)
            result.fold(
                onSuccess = {
                    updateSyncBadge(SyncVisualStatus.Synced, "Synced")
                    closeModal()
                    emitToast("Successfully loaded data from Google Sheet!")
                },
                onFailure = {
                    updateSyncBadge(SyncVisualStatus.Error, "Pull Failed")
                    emitToast("Error connecting to Google Sheet. Check if access is set to \"Anyone\".")
                }
            )
        }
    }

    fun openLiveSheetView() {
        viewModelScope.launch {
            _events.emit(UiEvent.OpenUrl(AppDefaults.LIVE_SHEET_VIEW_URL))
        }
    }

    fun exportCsvBackup(context: Context) {
        viewModelScope.launch {
            val result = repository.exportCsvFile(context)
            result.fold(
                onSuccess = { file ->
                    closeModal()
                    _events.emit(UiEvent.ShareCsv(file))
                    emitToast("CSV backup ready!")
                },
                onFailure = {
                    emitToast("Could not export CSV backup.")
                }
            )
        }
    }

    private fun autoSmartSync() {
        viewModelScope.launch {
            val url = repository.getScriptUrl()
            if (url.isBlank()) return@launch
            updateSyncBadge(SyncVisualStatus.Syncing, "Syncing...")
            val result = repository.smartSync(url)
            result.fold(
                onSuccess = { updateSyncBadge(SyncVisualStatus.Synced, "Synced") },
                onFailure = {
                    val pending = repository.pendingChanges.value
                    if (pending > 0) {
                        updateSyncBadge(SyncVisualStatus.Pending, "Pending ($pending)")
                    } else {
                        updateSyncBadge(SyncVisualStatus.Error, "Offline")
                    }
                }
            )
        }
    }

    private fun updateSyncBadge(status: SyncVisualStatus, label: String) {
        navAndFilterState.value = navAndFilterState.value.copy(
            syncBadge = SyncBadgeState(status = status, label = label)
        )
    }

    private fun emitToast(message: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.Toast(message))
        }
    }
}
