package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AppDefaults
import com.example.ui.MainTab
import com.example.ui.SyncBadgeState
import com.example.ui.SyncVisualStatus
import com.example.ui.theme.KitchenColors
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

fun formatLe(amount: Double): String = String.format(Locale.US, "Le %.2f", amount)

fun formatDisplayTime(time24: String?): String? {
    if (time24.isNullOrBlank()) return null
    return runCatching {
        LocalTime.parse(time24.trim(), DateTimeFormatter.ofPattern("HH:mm", Locale.US))
            .format(DateTimeFormatter.ofPattern("hh:mm a", Locale.US))
    }.getOrElse { time24.trim() }
}

@Composable
fun MomsKitchenTopBar(
    currentDateDisplay: String,
    syncBadge: SyncBadgeState,
    onRetrySync: () -> Unit,
    onOpenSheetsSync: () -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = KitchenColors.White.copy(alpha = 0.96f),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(12.dp),
                                ambientColor = KitchenColors.Amber500,
                                spotColor = KitchenColors.Amber500
                            )
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(KitchenColors.Amber500, KitchenColors.Orange500)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = stringResource(R.string.app_name),
                            tint = KitchenColors.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium,
                            color = KitchenColors.Slate900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentDateDisplay,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp
                                ),
                                color = KitchenColors.Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            SyncStatusPill(
                                syncBadge = syncBadge,
                                onClick = onRetrySync
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenSheetsSync,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sheets_sync_header_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Emerald600,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TableChart,
                            contentDescription = "Google Sheets Sync",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_sheets),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    Button(
                        onClick = onOpenQuickAdd,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("quick_add_header_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KitchenColors.Amber500,
                            contentColor = KitchenColors.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Quick Add",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_add),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(KitchenColors.Slate200)
            )
        }
    }
}

@Composable
fun SyncStatusPill(
    syncBadge: SyncBadgeState,
    onClick: (() -> Unit)? = null
) {
    val (bgColor, fgColor, icon) = when (syncBadge.status) {
        SyncVisualStatus.Ready -> Triple(KitchenColors.Slate100, KitchenColors.Slate500, Icons.Filled.Cloud)
        SyncVisualStatus.Syncing -> Triple(KitchenColors.Amber100, KitchenColors.Amber700, Icons.Filled.Sync)
        SyncVisualStatus.Synced -> Triple(KitchenColors.Emerald100, KitchenColors.Emerald700, Icons.Filled.Check)
        SyncVisualStatus.Pending -> Triple(KitchenColors.Amber100, KitchenColors.Amber800, Icons.Filled.CloudQueue)
        SyncVisualStatus.Error -> Triple(KitchenColors.Rose100, KitchenColors.Rose700, Icons.Filled.Warning)
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .testTag("sync_status_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = syncBadge.label,
            tint = fgColor,
            modifier = Modifier.size(10.dp)
        )
        Text(
            text = syncBadge.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = fgColor,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentMethodPillRow(
    selected: String,
    onSelect: (String) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AppDefaults.paymentMethods.forEach { method ->
            val isSelected = selected.equals(method, ignoreCase = true)
            Surface(
                onClick = { onSelect(method) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_${method.lowercase().replace(" ", "_")}"),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) KitchenColors.Slate900 else KitchenColors.Slate50,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) KitchenColors.Slate900 else KitchenColors.Slate200
                )
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = method,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) KitchenColors.White else KitchenColors.Slate700
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentMethodBadge(
    method: String?,
    modifier: Modifier = Modifier
) {
    val label = method?.takeIf { it.isNotBlank() } ?: AppDefaults.DEFAULT_PAYMENT_METHOD
    val (bg, fg) = when (label) {
        "Orange Money" -> KitchenColors.Amber100 to KitchenColors.Amber900
        "Afrimoney" -> KitchenColors.Amber50 to KitchenColors.Amber700
        "Bank Transfer" -> KitchenColors.Slate100 to KitchenColors.Slate700
        else -> KitchenColors.Emerald50 to KitchenColors.Emerald700
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = KitchenColors.Slate900
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = KitchenColors.Slate600
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KitchenColors.Rose600,
                    contentColor = KitchenColors.White
                ),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text("Delete", style = MaterialTheme.typography.labelMedium)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_delete_button")
            ) {
                Text("Cancel", color = KitchenColors.Slate600)
            }
        }
    )
}

@Composable
fun MomsKitchenBottomNav(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = KitchenColors.White.copy(alpha = 0.96f),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(KitchenColors.Slate200)
            )
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                val items = listOf(
                    Triple(MainTab.Dashboard, R.string.nav_home, Pair(Icons.Filled.Home, Icons.Outlined.Home)),
                    Triple(MainTab.Transactions, R.string.nav_transactions, Pair(Icons.Filled.Wallet, Icons.Outlined.Wallet)),
                    Triple(MainTab.Balances, R.string.nav_balances, Pair(Icons.Filled.Group, Icons.Outlined.Group)),
                    Triple(MainTab.Summary, R.string.nav_monthly, Pair(Icons.Filled.PieChart, Icons.Outlined.PieChart))
                )
                items.forEach { (tab, labelRes, icons) ->
                    val selected = activeTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (selected) icons.first else icons.second,
                                contentDescription = stringResource(labelRes)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = KitchenColors.Amber600,
                            selectedTextColor = KitchenColors.Amber600,
                            unselectedIconColor = KitchenColors.Slate400,
                            unselectedTextColor = KitchenColors.Slate400,
                            indicatorColor = KitchenColors.Amber50
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun MomsKitchenNavigationRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.navigationBarsPadding(),
        containerColor = KitchenColors.White
    ) {
        val items = listOf(
            Triple(MainTab.Dashboard, R.string.nav_home, Pair(Icons.Filled.Home, Icons.Outlined.Home)),
            Triple(MainTab.Transactions, R.string.nav_transactions, Pair(Icons.Filled.Wallet, Icons.Outlined.Wallet)),
            Triple(MainTab.Balances, R.string.nav_balances, Pair(Icons.Filled.Group, Icons.Outlined.Group)),
            Triple(MainTab.Summary, R.string.nav_monthly, Pair(Icons.Filled.PieChart, Icons.Outlined.PieChart))
        )
        Spacer(modifier = Modifier.height(16.dp))
        items.forEach { (tab, labelRes, icons) ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = KitchenColors.Amber600,
                    selectedTextColor = KitchenColors.Amber600,
                    unselectedIconColor = KitchenColors.Slate400,
                    unselectedTextColor = KitchenColors.Slate400,
                    indicatorColor = KitchenColors.Amber50
                )
            )
        }
    }
}

@Composable
fun <T> SegmentedFilterRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KitchenColors.Slate200.copy(alpha = 0.7f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) KitchenColors.White else Color.Transparent)
                    .clickable { onSelect(value) }
                    .testTag("${tagPrefix}_${label.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = if (isSelected) KitchenColors.Slate800 else KitchenColors.Slate600,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    date: String,
    onDateSelected: (String) -> Unit,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = KitchenColors.Slate600,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KitchenColors.Slate50)
                .border(BorderStroke(1.dp, KitchenColors.Slate200), RoundedCornerShape(12.dp))
                .clickable { showPicker = true }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = date,
                style = MaterialTheme.typography.bodyLarge,
                color = KitchenColors.Slate900
            )
            Icon(
                imageVector = Icons.Filled.CalendarToday,
                contentDescription = "Select Date",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showPicker) {
        val initialMillis = remember(date) {
            runCatching {
                LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            }.getOrElse { System.currentTimeMillis() }
        }
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                            onDateSelected(picked)
                        }
                        showPicker = false
                    }
                ) {
                    Text("OK", color = accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel", color = KitchenColors.Slate600)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    label: String,
    time24: String,
    onTimeSelected: (String) -> Unit,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    val displayTime = remember(time24) { formatDisplayTime(time24) ?: time24 }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = KitchenColors.Slate600,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KitchenColors.Slate50)
                .border(BorderStroke(1.dp, KitchenColors.Slate200), RoundedCornerShape(12.dp))
                .clickable { showPicker = true }
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = displayTime,
                style = MaterialTheme.typography.bodyLarge,
                color = KitchenColors.Slate900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = "Select Sale Time",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    if (showPicker) {
        val parsed = remember(time24) {
            runCatching {
                LocalTime.parse(time24, DateTimeFormatter.ofPattern("HH:mm", Locale.US))
            }.getOrElse { LocalTime.now() }
        }
        val state = rememberTimePickerState(
            initialHour = parsed.hour,
            initialMinute = parsed.minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = {
                Text(
                    text = "Select Sale Time",
                    style = MaterialTheme.typography.titleMedium,
                    color = KitchenColors.Slate900
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = state)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(Locale.US, "%02d:%02d", state.hour, state.minute)
                        onTimeSelected(formatted)
                        showPicker = false
                    }
                ) {
                    Text("OK", color = accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel", color = KitchenColors.Slate600)
                }
            }
        )
    }
}
