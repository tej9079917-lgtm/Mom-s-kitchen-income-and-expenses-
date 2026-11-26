package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ActiveModal
import com.example.ui.MainTab
import com.example.ui.MomsKitchenViewModel
import com.example.ui.UiEvent
import com.example.ui.components.MomsKitchenBottomNav
import com.example.ui.components.MomsKitchenNavigationRail
import com.example.ui.components.MomsKitchenTopBar
import com.example.ui.modals.AddBalanceBottomSheet
import com.example.ui.modals.AddExpenseBottomSheet
import com.example.ui.modals.AddSaleBottomSheet
import com.example.ui.modals.GoogleSheetsSyncBottomSheet
import com.example.ui.modals.MenuManagerBottomSheet
import com.example.ui.modals.PartialPaymentBottomSheet
import com.example.ui.modals.QuickAddBottomSheet
import com.example.ui.screens.BalancesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MonthlySummaryScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.KitchenColors
import com.example.ui.theme.MomsKitchenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MomsKitchenTheme {
                MomsKitchenApp()
            }
        }
    }
}

@Composable
fun MomsKitchenApp(
    viewModel: MomsKitchenViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Toast -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(event.message)
                }

                is UiEvent.OpenUrl -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(event.url))
                    context.startActivity(intent)
                }

                is UiEvent.ShareCsv -> {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        event.file
                    )
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Export CSV Backup"))
                }
            }
        }
    }

    // Return to Dashboard on Back press when viewing secondary tabs
    BackHandler(enabled = uiState.activeTab != MainTab.Dashboard && uiState.activeModal == ActiveModal.None) {
        viewModel.switchTab(MainTab.Dashboard)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(KitchenColors.Slate50)
    ) {
        val isCompactWidth = maxWidth < 600.dp

        Scaffold(
            containerColor = KitchenColors.Slate50,
            topBar = {
                MomsKitchenTopBar(
                    currentDateDisplay = uiState.currentDateDisplay,
                    syncBadge = uiState.syncBadge,
                    onOpenSheetsSync = { viewModel.openModal(ActiveModal.SpreadsheetSync) },
                    onOpenQuickAdd = { viewModel.openModal(ActiveModal.QuickAdd) }
                )
            },
            bottomBar = {
                if (isCompactWidth) {
                    MomsKitchenBottomNav(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::switchTab
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = KitchenColors.Slate900,
                        contentColor = KitchenColors.White
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = KitchenColors.Emerald400,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(text = data.visuals.message)
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (!isCompactWidth) {
                    MomsKitchenNavigationRail(
                        activeTab = uiState.activeTab,
                        onSelectTab = viewModel::switchTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                    ) {
                        when (uiState.activeTab) {
                            MainTab.Dashboard -> DashboardScreen(
                                uiState = uiState,
                                onAddSale = { viewModel.openModal(ActiveModal.AddSale) },
                                onAddExpense = { viewModel.openModal(ActiveModal.AddExpense) },
                                onAddBalance = { viewModel.openModal(ActiveModal.AddBalance) },
                                onViewAllBalances = { viewModel.switchTab(MainTab.Balances) },
                                onViewAllTransactions = { viewModel.switchTab(MainTab.Transactions) },
                                onMarkBalancePaid = viewModel::markBalancePaid
                            )

                            MainTab.Transactions -> TransactionsScreen(
                                uiState = uiState,
                                onAddSale = { viewModel.openModal(ActiveModal.AddSale) },
                                onAddExpense = { viewModel.openModal(ActiveModal.AddExpense) },
                                onSelectFilter = viewModel::setTxFilter,
                                onDeleteTransaction = viewModel::deleteTransaction
                            )

                            MainTab.Balances -> BalancesScreen(
                                uiState = uiState,
                                onAddBalance = { viewModel.openModal(ActiveModal.AddBalance) },
                                onSearchChange = viewModel::setBalanceSearchQuery,
                                onSelectFilter = viewModel::setBalanceFilter,
                                onOpenPartialPayment = { bal ->
                                    viewModel.openModal(ActiveModal.PartialPayment(bal))
                                },
                                onMarkPaid = viewModel::markBalancePaid,
                                onDeleteBalance = viewModel::deleteBalance
                            )

                            MainTab.Summary -> MonthlySummaryScreen(
                                uiState = uiState,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onSelectYearMonth = viewModel::selectMonth,
                                onOpenSheetsSync = { viewModel.openModal(ActiveModal.SpreadsheetSync) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Active Modal Bottom Sheets
    when (val modal = uiState.activeModal) {
        ActiveModal.None -> Unit

        ActiveModal.QuickAdd -> QuickAddBottomSheet(
            onDismiss = viewModel::closeModal,
            onSelectSale = { viewModel.openModal(ActiveModal.AddSale) },
            onSelectExpense = { viewModel.openModal(ActiveModal.AddExpense) },
            onSelectBalance = { viewModel.openModal(ActiveModal.AddBalance) }
        )

        ActiveModal.AddSale -> AddSaleBottomSheet(
            menuItems = uiState.menuItems,
            onDismiss = viewModel::closeModal,
            onOpenMenuManager = { viewModel.openModal(ActiveModal.MenuManager) },
            onSaveSale = viewModel::saveSale
        )

        ActiveModal.MenuManager -> MenuManagerBottomSheet(
            menuItems = uiState.menuItems,
            onDismiss = { viewModel.openModal(ActiveModal.AddSale) },
            onAddMenuItem = viewModel::addMenuItem,
            onDeleteMenuItem = viewModel::deleteMenuItem
        )

        ActiveModal.AddExpense -> AddExpenseBottomSheet(
            onDismiss = viewModel::closeModal,
            onSaveExpense = viewModel::saveExpense
        )

        ActiveModal.AddBalance -> AddBalanceBottomSheet(
            onDismiss = viewModel::closeModal,
            onSaveBalance = viewModel::saveBalance
        )

        is ActiveModal.PartialPayment -> PartialPaymentBottomSheet(
            balance = modal.balance,
            onDismiss = viewModel::closeModal,
            onConfirmPayment = viewModel::recordPartialPayment
        )

        ActiveModal.SpreadsheetSync -> GoogleSheetsSyncBottomSheet(
            currentUrl = uiState.scriptUrl,
            onDismiss = viewModel::closeModal,
            onSaveUrl = viewModel::saveScriptUrl,
            onPushToSheet = viewModel::pushToCloud,
            onPullFromSheet = viewModel::pullFromCloud,
            onOpenLiveSheet = viewModel::openLiveSheetView,
            onDownloadCsv = { viewModel.exportCsvBackup(context) }
        )
    }
}
