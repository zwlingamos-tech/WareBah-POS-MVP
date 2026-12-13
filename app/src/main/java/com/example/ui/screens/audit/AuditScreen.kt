package com.example.ui.screens.audit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionWithItems
import com.example.ui.DailyAuditSummary
import com.example.ui.DailySalesPoint
import com.example.ui.ProFeatureGate
import com.example.ui.components.ProMiniBadge
import com.example.ui.components.WareBahCard
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertContainer
import com.example.ui.theme.DuitNowMagenta
import com.example.ui.theme.DuitNowMagentaContainer
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosBarHairline
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleLarge
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PriceStyleSmall
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.util.formatDateShort
import com.example.util.formatRm
import com.example.util.formatTimeShort
import com.example.util.localStartOfDayToUtcPickerMillis
import com.example.util.shiftDayStartMillis
import com.example.util.startOfTodayMillis
import com.example.util.utcPickerMillisToLocalStartOfDay
import java.util.Calendar
import java.util.Locale

private enum class PendingOwnerAction {
    UNLOCK_PROFIT,
    CHANGE_PAYMENT,
    VOID_RECEIPT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditScreen(
    summary: DailyAuditSummary,
    sevenDaySales: List<DailySalesPoint> = emptyList(),
    transactions: List<TransactionWithItems>,
    customers: List<CustomerEntity>,
    selectedDayStartMillis: Long,
    shopName: String = "Kedai Runcit WareBah",
    duitNowQrPath: String? = null,
    isProEnabled: Boolean,
    isProfitUnlocked: Boolean,
    isCustomPin: Boolean = false,
    bottomBarClearance: Dp = 0.dp,
    onSelectDate: (Long) -> Unit,
    onStepDate: (Int) -> Unit,
    onRequestPro: (ProFeatureGate) -> Unit,
    onVerifyOwnerPin: (String) -> Boolean,
    onResetOwnerPin: () -> Unit = {},
    onLockProfit: () -> Unit,
    onUpdateShopSettings: (String, String?) -> Unit = { _, _ -> },
    onUpdateDuitNowQrPath: (String?) -> Unit = {},
    onChangePaymentMethod: (TransactionWithItems, PaymentMethod, CustomerEntity?) -> Unit,
    onVoidReceipt: (TransactionWithItems, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current

    var pendingAction by remember { mutableStateOf<PendingOwnerAction?>(null) }
    var selectedReceiptId by remember { mutableStateOf<Long?>(null) }
    var showChangePaymentSheet by remember { mutableStateOf(false) }
    var showVoidConfirmSheet by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showShopSettings by remember { mutableStateOf(false) }

    val todayStart = remember { startOfTodayMillis() }
    val yesterdayStart = remember(todayStart) { shiftDayStartMillis(todayStart, -1) }
    val isViewingToday = selectedDayStartMillis >= todayStart
    val isViewingYesterday = selectedDayStartMillis == yesterdayStart
    val formattedSelectedDate = remember(selectedDayStartMillis) {
        formatDateShort(selectedDayStartMillis)
    }
    val dateDisplayLabel = when {
        isViewingToday -> "${strings.todayWord}, $formattedSelectedDate"
        isViewingYesterday -> "${strings.yesterdayWord}, $formattedSelectedDate"
        else -> formattedSelectedDate
    }

    val selectedReceipt = remember(transactions, selectedReceiptId) {
        transactions.firstOrNull { it.transaction.id == selectedReceiptId }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IosGroupedBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomBarClearance + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date Selector Bar (<  Today, 2 Dec 2026  Calendar  >)
        item(key = "audit_date_selector") {
            AuditDateSelectorBar(
                dateLabel = dateDisplayLabel,
                canGoNext = !isViewingToday,
                isProEnabled = isProEnabled,
                onPreviousDay = {
                    if (!isProEnabled) {
                        onRequestPro(ProFeatureGate.AUDIT_HISTORY)
                    } else {
                        onStepDate(-1)
                    }
                },
                onNextDay = { onStepDate(1) },
                onOpenCalendar = {
                    if (!isProEnabled) {
                        onRequestPro(ProFeatureGate.AUDIT_HISTORY)
                    } else {
                        showDatePickerDialog = true
                    }
                }
            )
        }

        // Hero Card: Selected Date Total Sales (Deep Navy #0F3561 -> Ocean Blue #1572B6)
        item(key = "audit_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = WareBahNavy.copy(alpha = 0.14f),
                        spotColor = WareBahNavy.copy(alpha = 0.14f)
                    )
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(WareBahNavy, WareBahOceanBlue))
                    )
                    .padding(20.dp)
                    .testTag("audit_total_sales_card")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = Color(0xFF86EFAC),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isViewingToday) {
                                strings.todaysTotalSales
                            } else {
                                strings.salesForDateTitle(formattedSelectedDate)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = formatRm(summary.totalSalesRm),
                        style = PriceStyleLarge,
                        color = Color.White
                    )
                    Text(
                        text = if (isViewingToday) {
                            strings.transactionsCount(summary.totalTransactions)
                        } else {
                            strings.transactionsForDateCount(summary.totalTransactions)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // 3-Way Payment Breakdown
        item(key = "audit_payment_breakdown") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuditMetricTile(
                    label = strings.cashCollected,
                    amount = formatRm(summary.cashCollectedRm),
                    icon = Icons.Filled.Payments,
                    accent = EmeraldCash,
                    bg = EmeraldCashContainer,
                    modifier = Modifier.weight(1f)
                )
                AuditMetricTile(
                    label = strings.duitNowCollected,
                    amount = formatRm(summary.duitNowRm),
                    icon = Icons.Filled.QrCode2,
                    accent = DuitNowMagenta,
                    bg = DuitNowMagentaContainer,
                    modifier = Modifier.weight(1f)
                )
                AuditMetricTile(
                    label = strings.newHutangCredit,
                    amount = formatRm(summary.newHutangRm),
                    icon = Icons.Filled.MenuBook,
                    accent = AmberWarning,
                    bg = AmberWarningContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7-Day Sales Compact Bar Chart Card (Pro only)
        if (isProEnabled && sevenDaySales.isNotEmpty()) {
            item(key = "audit_seven_day_sales_chart") {
                SevenDaySalesChartCard(
                    dailyPoints = sevenDaySales,
                    selectedDayStartMillis = selectedDayStartMillis
                )
            }
        }

        // Owner PIN Lock & Profit Protection Card
        item(key = "audit_owner_pin_card") {
            OwnerProfitProtectionCard(
                summary = summary,
                isProEnabled = isProEnabled,
                isProfitUnlocked = isProfitUnlocked,
                onToggleRequest = {
                    if (isProfitUnlocked) {
                        onLockProfit()
                    } else {
                        pendingAction = PendingOwnerAction.UNLOCK_PROFIT
                    }
                },
                onRequestProProfit = { onRequestPro(ProFeatureGate.OWNER_PIN_PROFIT) },
                onOpenShopSettings = { showShopSettings = true }
            )
        }

        // Section Header: Completed Receipts (Dynamic Date Title)
        item(key = "audit_receipts_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 2.dp, end = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isViewingToday) {
                        strings.todaysReceiptsTitle
                    } else {
                        strings.receiptsForDateTitle(formattedSelectedDate)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${transactions.size}",
                    style = PriceStyleSmall,
                    color = IosSecondaryGray
                )
            }
        }

        if (transactions.isEmpty()) {
            item(key = "audit_empty_receipts") {
                WareBahCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = IosSecondaryGray,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isViewingToday) strings.noReceiptsYet else strings.noReceiptsForDate,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IosSecondaryGray
                        )
                    }
                }
            }
        } else {
            items(
                items = transactions,
                key = { it.transaction.id },
                contentType = { "receipt_row" }
            ) { txWithItems ->
                ReceiptRowCard(
                    txWithItems = txWithItems,
                    onClick = { selectedReceiptId = txWithItems.transaction.id }
                )
            }
        }
    }

    if (showShopSettings && isProfitUnlocked) {
        ShopSettingsSheet(
            currentShopName = shopName,
            currentDuitNowQrPath = duitNowQrPath,
            onUpdateDuitNowQrPath = onUpdateDuitNowQrPath,
            onSave = { newName, newPin ->
                onUpdateShopSettings(newName, newPin)
                showShopSettings = false
            },
            onDismiss = { showShopSettings = false }
        )
    }

    if (showDatePickerDialog) {
        val todayUtcMillis = remember(todayStart) { localStartOfDayToUtcPickerMillis(todayStart) }
        val initialUtcMillis = remember(selectedDayStartMillis) {
            localStartOfDayToUtcPickerMillis(selectedDayStartMillis)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtc ->
                            onSelectDate(utcPickerMillisToLocalStartOfDay(pickedUtc))
                        }
                        showDatePickerDialog = false
                    },
                    modifier = Modifier.testTag("audit_date_picker_confirm")
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    selectedReceipt?.let { receipt ->
        ReceiptDetailSheet(
            txWithItems = receipt,
            isOwnerPinUnlocked = isProfitUnlocked,
            shopName = shopName,
            onRequestChangePayment = {
                if (isProfitUnlocked) {
                    showChangePaymentSheet = true
                } else {
                    pendingAction = PendingOwnerAction.CHANGE_PAYMENT
                }
            },
            onRequestVoidReceipt = {
                if (isProfitUnlocked) {
                    showVoidConfirmSheet = true
                } else {
                    pendingAction = PendingOwnerAction.VOID_RECEIPT
                }
            },
            onDismiss = { selectedReceiptId = null }
        )
    }

    if (showChangePaymentSheet && selectedReceipt != null) {
        ChangePaymentMethodSheet(
            txWithItems = selectedReceipt,
            customers = customers,
            onConfirmChange = { newMethod, newCustomer ->
                onChangePaymentMethod(selectedReceipt, newMethod, newCustomer)
            },
            onDismiss = { showChangePaymentSheet = false }
        )
    }

    if (showVoidConfirmSheet && selectedReceipt != null) {
        VoidReceiptConfirmSheet(
            txWithItems = selectedReceipt,
            onConfirmVoid = { reason ->
                onVoidReceipt(selectedReceipt, reason)
                showVoidConfirmSheet = false
                selectedReceiptId = null
            },
            onDismiss = { showVoidConfirmSheet = false }
        )
    }

    pendingAction?.let { action ->
        OwnerPinEntryDialog(
            subtitleOverride = if (action != PendingOwnerAction.UNLOCK_PROFIT) {
                strings.pinRequiredForOwnerAction
            } else {
                null
            },
            isCustomPin = isCustomPin,
            onResetPinToDefault = onResetOwnerPin,
            onVerifyPin = { entered ->
                val ok = onVerifyOwnerPin(entered)
                if (ok) {
                    when (action) {
                        PendingOwnerAction.UNLOCK_PROFIT -> Unit
                        PendingOwnerAction.CHANGE_PAYMENT -> showChangePaymentSheet = true
                        PendingOwnerAction.VOID_RECEIPT -> showVoidConfirmSheet = true
                    }
                    pendingAction = null
                }
                ok
            },
            onDismiss = { pendingAction = null }
        )
    }
}

@Composable
private fun AuditDateSelectorBar(
    dateLabel: String,
    canGoNext: Boolean,
    isProEnabled: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    WareBahCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_date_selector_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier.testTag("audit_prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous day",
                    tint = WareBahNavy
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCalendar)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("audit_calendar_picker_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = "Select date",
                    tint = WareBahNavy,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!isProEnabled) {
                    Spacer(modifier = Modifier.width(6.dp))
                    ProMiniBadge(locked = true)
                }
            }

            IconButton(
                onClick = onNextDay,
                enabled = canGoNext,
                modifier = Modifier.testTag("audit_next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next day",
                    tint = if (canGoNext) WareBahNavy else IosBarHairline
                )
            }
        }
    }
}

@Composable
private fun AuditMetricTile(
    label: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    WareBahCard(
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = IosSecondaryGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = amount,
                style = PriceStyleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun OwnerProfitProtectionCard(
    summary: DailyAuditSummary,
    isProEnabled: Boolean,
    isProfitUnlocked: Boolean,
    onToggleRequest: () -> Unit,
    onRequestProProfit: () -> Unit,
    onOpenShopSettings: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val showProfitNumbers = isProEnabled && isProfitUnlocked

    WareBahCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_owner_pin_card"),
        border = BorderStroke(
            width = 1.dp,
            color = if (isProfitUnlocked) EmeraldCash.copy(alpha = 0.45f) else IosCardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isProfitUnlocked) EmeraldCashContainer else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isProfitUnlocked) Icons.Filled.LockOpen else Icons.Filled.Shield,
                        contentDescription = stringResource(R.string.cd_owner_pin_lock),
                        tint = if (isProfitUnlocked) EmeraldCash else WareBahNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (isProfitUnlocked) strings.ownerModeActiveTitle else strings.staffModeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            showProfitNumbers -> strings.ownerPinUnlockedSubtitle
                            isProfitUnlocked -> strings.ownerModeUnlockedFreeSubtitle
                            else -> strings.staffModeSubtitle
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = IosSecondaryGray
                    )
                }
            }

            if (isProfitUnlocked) {
                if (showProfitNumbers) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldCashContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audit_revealed_profit_panel")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = strings.estimatedProfit,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldCash
                                )
                                Text(
                                    text = formatRm(summary.estimatedProfitRm),
                                    style = PriceStyleMedium,
                                    color = EmeraldCash
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.totalCostGoods,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldCash.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = formatRm(summary.totalCostRm),
                                    style = PriceStyleSmall,
                                    color = EmeraldCash
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = strings.profitMargin,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldCash.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.1f%%", summary.grossMarginPercent),
                                    style = PriceStyleMedium,
                                    color = EmeraldCash
                                )
                            }
                        }
                    }

                    if (summary.excludedWithoutCostCount > 0) {
                        Text(
                            text = strings.auditExcludesNoCostNote(summary.excludedWithoutCostCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = IosSecondaryGray,
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .testTag("audit_excluded_no_cost_note")
                        )
                    }
                } else {
                    // Detailed Profit & Margin reports remain gated to Pro on Free plan
                    Surface(
                        onClick = onRequestProProfit,
                        shape = RoundedCornerShape(14.dp),
                        color = AmberWarningContainer,
                        border = BorderStroke(0.8.dp, AmberWarning.copy(alpha = 0.4f)),
                        shadowElevation = 0.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("audit_profit_pro_gate_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.profitReportProGateTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberWarning,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                ProMiniBadge(locked = true)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.unlockProAlerts,
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenShopSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("audit_shop_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WareBahNavy.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = WareBahNavy,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.shopSettingsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = WareBahNavy
                    )
                }

                OutlinedButton(
                    onClick = onToggleRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("audit_lock_profit_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, IosBarHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhiteCard,
                        contentColor = WareBahNavy
                    )
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.lockToStaffModeButton,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Button(
                    onClick = onToggleRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("audit_unlock_pin_button"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = cupertinoFlatButtonElevation(),
                    colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.unlockOwnerModeButton,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptRowCard(
    txWithItems: TransactionWithItems,
    onClick: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val tx = txWithItems.transaction
    val method = PaymentMethod.fromKey(tx.paymentMethod)

    val (methodLabel, methodFg, methodBg) = when (method) {
        PaymentMethod.CASH -> Triple(strings.methodCash, EmeraldCash, EmeraldCashContainer)
        PaymentMethod.DUITNOW_QR -> Triple(strings.methodDuitNow, DuitNowMagenta, DuitNowMagentaContainer)
        PaymentMethod.HUTANG -> Triple(
            tx.customerName?.let { "${strings.methodHutang} • $it" } ?: strings.methodHutang,
            AmberWarning,
            AmberWarningContainer
        )
    }

    val totalUnits = txWithItems.items.sumOf { it.quantity }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_receipt_card_${tx.id}"),
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhiteCard,
        border = BorderStroke(
            width = 1.dp,
            color = if (tx.isVoided) CrimsonAlert.copy(alpha = 0.45f) else IosCardBorder
        ),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${tx.receiptCode}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (tx.isVoided) IosSecondaryGray else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatTimeShort(tx.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = IosSecondaryGray
                    )
                    if (tx.isVoided) {
                        Surface(
                            color = CrimsonAlertContainer,
                            shape = CircleShape
                        ) {
                            Text(
                                text = strings.voidedBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = methodBg, shape = CircleShape) {
                        Text(
                            text = methodLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = methodFg,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = if (tx.isVoided && tx.voidReason.isNotBlank()) {
                            tx.voidReason
                        } else {
                            strings.itemsCountShort(totalUnits)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (tx.isVoided) CrimsonAlert else IosSecondaryGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = formatRm(tx.totalAmountRm),
                style = PriceStyleMedium.copy(
                    textDecoration = if (tx.isVoided) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (tx.isVoided) IosSecondaryGray else WareBahNavy,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.End
            )
        }
    }
}

@Composable
private fun SevenDaySalesChartCard(
    dailyPoints: List<DailySalesPoint>,
    selectedDayStartMillis: Long,
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current
    val barDeepNavy = Color(0xFF0F3561)
    val barSoftSlate = Color(0xFFCBD5E1)

    // Local chart-only inspected day; resets whenever the top date selector changes
    var inspectedDayStartMillis by remember(selectedDayStartMillis) {
        mutableStateOf(selectedDayStartMillis)
    }

    val inspectedPoint = remember(dailyPoints, inspectedDayStartMillis) {
        dailyPoints.firstOrNull { it.dayStartMillis == inspectedDayStartMillis }
            ?: dailyPoints.lastOrNull()
    }

    val maxSales = remember(dailyPoints) {
        dailyPoints.maxOfOrNull { it.totalSalesRm }?.coerceAtLeast(1.0) ?: 1.0
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audit_seven_day_sales_card"),
        shape = RoundedCornerShape(16.dp),
        color = PureWhiteCard,
        border = BorderStroke(0.5.dp, IosCardBorder),
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.sevenDaySalesTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = WareBahNavy,
                    fontWeight = FontWeight.SemiBold
                )
                ProMiniBadge()
            }

            // Uncropped single-line summary pill for the currently inspected bar
            if (inspectedPoint != null) {
                val inspectedDayIndex = remember(inspectedPoint.dayStartMillis) {
                    val cal = Calendar.getInstance().apply { timeInMillis = inspectedPoint.dayStartMillis }
                    (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
                }
                val inspectedDayShort = strings.shortWeekdays.getOrElse(inspectedDayIndex) { "" }
                val inspectedDateText = formatDateShort(inspectedPoint.dayStartMillis)

                Surface(
                    shape = CircleShape,
                    color = barDeepNavy.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = "$inspectedDayShort, $inspectedDateText • ${formatRm(inspectedPoint.totalSalesRm)}",
                        style = PriceStyleSmall,
                        color = barDeepNavy,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            val haptic = LocalHapticFeedback.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                dailyPoints.forEach { point ->
                    val isInspected = point.dayStartMillis == inspectedPoint?.dayStartMillis
                    val dayIndex = remember(point.dayStartMillis) {
                        val cal = Calendar.getInstance().apply { timeInMillis = point.dayStartMillis }
                        (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
                    }
                    val dayLabel = strings.shortWeekdays.getOrElse(dayIndex) { "" }
                    val fraction = if (point.totalSalesRm <= 0.0) {
                        0.06f
                    } else {
                        (point.totalSalesRm / maxSales).toFloat().coerceIn(0.10f, 1f)
                    }
                    val maxBarHeight = 76.dp
                    val animatedBarHeight by animateDpAsState(
                        targetValue = maxBarHeight * fraction,
                        animationSpec = tween(durationMillis = 260),
                        label = "bar_height"
                    )
                    val animatedBarColor by animateColorAsState(
                        targetValue = if (isInspected) barDeepNavy else barSoftSlate,
                        animationSpec = tween(durationMillis = 200),
                        label = "bar_color"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                inspectedDayStartMillis = point.dayStartMillis
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(animatedBarHeight)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(animatedBarColor)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isInspected) barDeepNavy else IosSecondaryGray,
                            fontWeight = if (isInspected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
