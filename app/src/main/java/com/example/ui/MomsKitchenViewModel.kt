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
import kotlin.math.roundToInt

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
    data class PartialPayment(val balance: CustomerBalanceEntity) : ActiveModal
    data object SpreadsheetSync : ActiveModal
}

data class CategoryBreakdownItem(
    val category: String,
    val amount: Double,
    val percentage: Int
)

data class MonthlySummaryState(
    val yearMonth: String,
    val monthLabel: String,
    val totalEarnings: Double,
    val totalExpense: Double,
    val netProfit: Double,
    val profitMarginFormatted: String,
    val salesCount: Int,
    val expenseCount: Int,
    val categoryBreakdown: List<CategoryBreakdownItem>
)

data class MomsKitchenUiState(
    val currentDateDisplay: String = "",
    val activeTab: MainTab = MainTab.Dashboard,
    val activeModal: ActiveModal = ActiveModal.None,
    val syncBadge: SyncBadgeState = SyncBadgeState(),
    val todaySales: Double = 0.0,
    val todayExpense: Double = 0.0,
    val todayNetProfit: Double = 0.0,
    val unpaidBalancesTop3: List<CustomerBalanceEntity> = emptyList(),
    val recentTransactionsTop3: List<TransactionEntity> = emptyList(),
    val txFilter: TxFilter = TxFilter.All,
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val balanceFilter: BalanceFilter = BalanceFilter.All,
    val balanceSearchQuery: String = "",
    val totalOutstanding: Double = 0.0,
    val filteredBalances: List<CustomerBalanceEntity> = emptyList(),
    val menuItems: List<QuickMenuItemEntity> = emptyList(),
    val monthlySummary: MonthlySummaryState = MonthlySummaryState(
        yearMonth = YearMonth.now().toString(),
        monthLabel = YearMonth.now().format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)),
        totalEarnings = 0.0,
        totalExpense = 0.0,
        netProfit = 0.0,
        profitMarginFormatted = "0%",
        salesCount = 0,
        expenseCount = 0,
        categoryBreakdown = emptyList()
    ),
    val scriptUrl: String = AppDefaults.DEFAULT_SCRIPT_URL
)

sealed interface UiEvent {
    data class Toast(val message: String) : UiEvent
    data class OpenUrl(val url: String) : UiEvent
    data class ShareCsv(val file: File) : UiEvent
}

private data class FilterAndNavState(
    val activeTab: MainTab = MainTab.Dashboard,
    val activeModal: ActiveModal = ActiveModal.None,
    val syncBadge: SyncBadgeState = SyncBadgeState(),
    val txFilter: TxFilter = TxFilter.All,
    val balanceFilter: BalanceFilter = BalanceFilter.All,
    val balanceSearchQuery: String = "",
    val selectedMonth: YearMonth = YearMonth.now(),
    val scriptUrl: String = AppDefaults.DEFAULT_SCRIPT_URL
)

class MomsKitchenViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MomsKitchenRepository(application)

    private val navAndFilterState = MutableStateFlow(
        FilterAndNavState(scriptUrl = repository.getScriptUrl())
    )

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<MomsKitchenUiState> = combine(
        repository.transactions,
        repository.balances,
        repository.menuItems,
        navAndFilterState
    ) { transactions, balances, menuItems, controls ->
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

        val filteredTx = transactions.let { list ->
            when (controls.txFilter) {
                TxFilter.All -> list
                TxFilter.Sale -> list.filter { it.type == "sale" }
                TxFilter.Expense -> list.filter { it.type == "expense" }
            }
        }.asReversed()

        val totalOutstanding = balances
            .filter { it.status == "Unpaid" }
            .sumOf { it.amount }

        val query = controls.balanceSearchQuery.trim().lowercase(Locale.ROOT)
        val filteredBal = balances.filter { b ->
            val matchesStatus = when (controls.balanceFilter) {
                BalanceFilter.All -> true
                BalanceFilter.Unpaid -> b.status == "Unpaid"
                BalanceFilter.Paid -> b.status == "Paid"
            }
            val matchesQuery = query.isEmpty() ||
                b.name.lowercase(Locale.ROOT).contains(query) ||
                b.product.lowercase(Locale.ROOT).contains(query)
            matchesStatus && matchesQuery
        }.asReversed()

        val ymStr = controls.selectedMonth.toString()
        val monthLabel = controls.selectedMonth.format(
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)
        )
        var monthlyEarnings = 0.0
        var monthlyExpense = 0.0
        var salesCount = 0
        var expenseCount = 0
        val categoryTotals = linkedMapOf<String, Double>()

        transactions.forEach { t ->
            if (t.date.startsWith(ymStr)) {
                if (t.type == "sale") {
                    monthlyEarnings += t.amount
                    salesCount++
                } else if (t.type == "expense") {
                    monthlyExpense += t.amount
                    expenseCount++
                    val cat = t.category?.takeIf { it.isNotBlank() } ?: "Uncategorized"
                    categoryTotals[cat] = (categoryTotals[cat] ?: 0.0) + t.amount
                }
            }
        }
        val monthlyNet = monthlyEarnings - monthlyExpense
        val marginFormatted = if (monthlyEarnings > 0.0) {
            String.format(Locale.US, "%.1f%%", (monthlyNet / monthlyEarnings) * 100.0)
        } else {
            "0%"
        }
        val breakdown = categoryTotals.entries
            .sortedByDescending { it.value }
            .map { (cat, amt) ->
                val pct = if (monthlyExpense > 0.0) {
                    ((amt / monthlyExpense) * 100.0).roundToInt()
                } else {
                    0
                }
                CategoryBreakdownItem(category = cat, amount = amt, percentage = pct)
            }

        MomsKitchenUiState(
            currentDateDisplay = dateDisplay,
            activeTab = controls.activeTab,
            activeModal = controls.activeModal,
            syncBadge = controls.syncBadge,
            todaySales = todaySales,
            todayExpense = todayExpense,
            todayNetProfit = todayNet,
            unpaidBalancesTop3 = unpaidTop3,
            recentTransactionsTop3 = recentTop3,
            txFilter = controls.txFilter,
            filteredTransactions = filteredTx,
            balanceFilter = controls.balanceFilter,
            balanceSearchQuery = controls.balanceSearchQuery,
            totalOutstanding = totalOutstanding,
            filteredBalances = filteredBal,
            menuItems = menuItems,
            monthlySummary = MonthlySummaryState(
                yearMonth = ymStr,
                monthLabel = monthLabel,
                totalEarnings = monthlyEarnings,
                totalExpense = monthlyExpense,
                netProfit = monthlyNet,
                profitMarginFormatted = marginFormatted,
                salesCount = salesCount,
                expenseCount = expenseCount,
                categoryBreakdown = breakdown
            ),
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
            syncOnStartup()
        }
    }

    private fun syncOnStartup() {
        viewModelScope.launch {
            if (repository.getScriptUrl().isBlank()) return@launch
            updateSyncBadge(SyncVisualStatus.Syncing, "Syncing...")
            val result = repository.syncOnRefresh()
            result.fold(
                onSuccess = {
                    updateSyncBadge(SyncVisualStatus.Synced, "Synced")
                },
                onFailure = {
                    updateSyncBadge(SyncVisualStatus.Error, "Sync Error")
                }
            )
        }
    }

    fun switchTab(tab: MainTab) {
        navAndFilterState.value = navAndFilterState.value.copy(activeTab = tab)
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

    fun setBalanceFilter(filter: BalanceFilter) {
        navAndFilterState.value = navAndFilterState.value.copy(balanceFilter = filter)
    }

    fun setBalanceSearchQuery(query: String) {
        navAndFilterState.value = navAndFilterState.value.copy(balanceSearchQuery = query)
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

    fun saveSale(date: String, time: String, product: String, qty: Int, amount: Double) {
        viewModelScope.launch {
            repository.addSale(date, time, product, qty, amount)
            closeModal()
            emitToast("Daily sale recorded successfully!")
            autoSync()
        }
    }

    fun saveExpense(date: String, category: String, product: String, qty: Int, amount: Double) {
        viewModelScope.launch {
            repository.addExpense(date, category, product, qty, amount)
            closeModal()
            emitToast("Daily expenditure recorded successfully!")
            autoSync()
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            emitToast("Transaction deleted.")
            autoSync()
        }
    }

    fun saveBalance(name: String, date: String, product: String, qty: Int, amount: Double) {
        viewModelScope.launch {
            repository.addBalance(name, date, product, qty, amount)
            closeModal()
            emitToast("Customer payment balance recorded!")
            autoSync()
        }
    }

    fun markBalancePaid(id: Long) {
        viewModelScope.launch {
            val paid = repository.markBalancePaid(id)
            if (paid != null) {
                emitToast("Marked ${paid.name}'s tab as Paid & added to Sales!")
                autoSync()
            }
        }
    }

    fun recordPartialPayment(id: Long, payAmount: Double) {
        viewModelScope.launch {
            val result = repository.recordPartialPayment(id, payAmount)
            if (result != null) {
                val (updated, actualPaid) = result
                closeModal()
                emitToast(
                    String.format(
                        Locale.US,
                        "Recorded Le %.2f payment from %s!",
                        actualPaid,
                        updated.name
                    )
                )
                autoSync()
            }
        }
    }

    fun deleteBalance(id: Long) {
        viewModelScope.launch {
            repository.deleteBalance(id)
            emitToast("Customer balance record deleted.")
            autoSync()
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

    fun pushToCloud(urlInput: String) {
        val trimmed = urlInput.trim()
        if (trimmed.isBlank()) {
            emitToast("Please enter a valid Google Apps Script Web App URL.")
            return
        }
        viewModelScope.launch {
            repository.saveScriptUrl(trimmed)
            navAndFilterState.value = navAndFilterState.value.copy(scriptUrl = trimmed)
            updateSyncBadge(SyncVisualStatus.Syncing, "Syncing...")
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

    private fun autoSync() {
        viewModelScope.launch {
            val url = repository.getScriptUrl()
            if (url.isBlank()) return@launch
            updateSyncBadge(SyncVisualStatus.Syncing, "Saving...")
            val result = repository.pushToCloud(url)
            result.fold(
                onSuccess = { updateSyncBadge(SyncVisualStatus.Synced, "Synced") },
                onFailure = { updateSyncBadge(SyncVisualStatus.Error, "Sync Error") }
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
