package com.example.ui.screens.audit

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.TransactionWithItems
import com.example.ui.components.CupertinoModalBottomSheet
import com.example.ui.components.CupertinoSegmentedControl
import com.example.ui.components.SegmentedOption
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.components.cupertinoTextFieldColors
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
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSearchFill
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleLarge
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PriceStyleSmall
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.util.formatDateShort
import com.example.util.formatRm
import com.example.util.formatTimeShort
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun OwnerPinEntryDialog(
    subtitleOverride: String? = null,
    isCustomPin: Boolean = false,
    onResetPinToDefault: () -> Unit = {},
    onVerifyPin: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    val shakeOffsetX = remember { Animatable(0f) }

    fun pushDigit(digit: String) {
        if (pin.length >= 4) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = pin + digit
        pin = next
        isError = false
        if (next.length == 4) {
            val valid = onVerifyPin(next)
            if (!valid) {
                isError = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch {
                    listOf(-14f, 14f, -10f, 10f, -5f, 0f).forEach { target ->
                        shakeOffsetX.animateTo(target, animationSpec = tween(durationMillis = 36))
                    }
                    delay(120)
                    pin = ""
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhiteCard,
            border = BorderStroke(0.5.dp, IosHairlineBorder),
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffsetX.value }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = WareBahNavy,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = strings.enterOwnerPinTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                val subtitleText = when {
                    isError -> strings.wrongPinError
                    subtitleOverride != null && !isCustomPin -> "$subtitleOverride\n(${strings.defaultPinHint})"
                    subtitleOverride != null -> subtitleOverride
                    !isCustomPin -> strings.defaultPinHint
                    else -> null
                }
                if (subtitleText != null) {
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) CrimsonAlert else IosSecondaryGray,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    repeat(4) { idx ->
                        val filled = idx < pin.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) WareBahNavy else IosHairlineBorder
                                )
                        )
                    }
                }

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { key ->
                                Surface(
                                    onClick = {
                                        when (key) {
                                            "C" -> {
                                                pin = ""
                                                isError = false
                                            }
                                            "DEL" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            else -> pushDigit(key)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp)
                                        .testTag("pin_key_$key"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = IosSearchFill,
                                    border = BorderStroke(0.5.dp, IosHairlineBorder),
                                    shadowElevation = 0.dp
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                contentDescription = "Backspace"
                                            )
                                        } else {
                                            Text(text = key, style = PriceStyleMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, IosBarHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhiteCard,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(strings.cancel)
                }

                if (isCustomPin) {
                    TextButton(
                        onClick = { showResetConfirmDialog = true },
                        modifier = Modifier.testTag("owner_pin_forgot_button")
                    ) {
                        Text(
                            text = strings.forgotPinAction,
                            style = MaterialTheme.typography.labelMedium,
                            color = IosSecondaryGray
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(
                    text = strings.resetPinDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = WareBahNavy
                )
            },
            text = {
                Text(
                    text = strings.resetPinDialogBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetPinToDefault()
                        pin = ""
                        isError = false
                        showResetConfirmDialog = false
                    },
                    modifier = Modifier.testTag("owner_pin_reset_confirm_button")
                ) {
                    Text(
                        text = strings.resetPinConfirmButton,
                        color = CrimsonAlert,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptDetailSheet(
    txWithItems: TransactionWithItems,
    isOwnerPinUnlocked: Boolean,
    shopName: String = "Kedai Runcit WareBah",
    onRequestChangePayment: () -> Unit,
    onRequestVoidReceipt: () -> Unit,
    onDismiss: () -> Unit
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

    CupertinoModalBottomSheet(onDismiss = onDismiss) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "${strings.receiptDetailTitle} #${tx.receiptCode}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = formatTimeShort(tx.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = IosSecondaryGray
                            )
                            Surface(color = methodBg, shape = CircleShape) {
                                Text(
                                    text = methodLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = methodFg,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = formatRm(tx.totalAmountRm),
                        style = PriceStyleLarge.copy(
                            textDecoration = if (tx.isVoided) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (tx.isVoided) IosSecondaryGray else WareBahNavy,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End,
                        modifier = Modifier.testTag("receipt_detail_total_price")
                    )
                }
            }

            if (tx.isVoided) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CrimsonAlertContainer,
                    border = BorderStroke(0.5.dp, CrimsonAlert.copy(alpha = 0.4f)),
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.voidedBadge,
                                style = MaterialTheme.typography.labelLarge,
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                            if (tx.voidReason.isNotBlank()) {
                                Text(
                                    text = "• ${tx.voidReason}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrimsonAlert
                                )
                            }
                        }
                        Text(
                            text = strings.voidedReceiptInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert
                        )
                    }
                }
            }

            // Inset Grouped Card: Receipt Line Items + Payment Details
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    txWithItems.items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.productName,
                                    style = MaterialTheme.typography.titleSmall,
                                    textDecoration = if (tx.isVoided) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${item.quantity} × ${formatRm(item.unitPriceRm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IosSecondaryGray
                                )
                            }
                            Text(
                                text = formatRm(item.unitPriceRm * item.quantity),
                                style = PriceStyleSmall,
                                maxLines = 1,
                                softWrap = false,
                                textAlign = TextAlign.End
                            )
                        }
                        if (index < txWithItems.items.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = IosHairlineBorder,
                                modifier = Modifier.padding(start = 16.dp)
                            )
                        }
                    }

                    if (method == PaymentMethod.CASH) {
                        HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    strings.cashTendered,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IosSecondaryGray
                                )
                                Text(formatRm(tx.cashTenderedRm), style = PriceStyleSmall)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    strings.changeDue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldCash
                                )
                                Text(formatRm(tx.changeRm), style = PriceStyleSmall, color = EmeraldCash)
                            }
                        }
                    } else if (!tx.customerName.isNullOrBlank()) {
                        HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                strings.methodHutang,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IosSecondaryGray
                            )
                            Text(tx.customerName, style = MaterialTheme.typography.titleSmall, color = AmberWarning)
                        }
                    }

                    // 1-Tap Share Receipt (WhatsApp / Android Share Sheet)
                    val context = LocalContext.current
                    HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val receiptText = buildString {
                                    appendLine("$shopName • #${tx.receiptCode}")
                                    appendLine("${formatDateShort(tx.timestamp)} • ${formatTimeShort(tx.timestamp)}")
                                    appendLine("------------------------")
                                    txWithItems.items.forEach { item ->
                                        appendLine("${item.quantity}x ${item.productName}  ${formatRm(item.unitPriceRm * item.quantity)}")
                                    }
                                    appendLine("------------------------")
                                    appendLine("${strings.totalLabel}: ${formatRm(tx.totalAmountRm)}")
                                    append("${methodLabel}")
                                    if (!tx.customerName.isNullOrBlank()) append(" (${tx.customerName})")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, receiptText)
                                }
                                context.startActivity(Intent.createChooser(intent, strings.shareReceipt))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WareBahNavy.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                tint = WareBahNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.shareReceipt,
                                style = MaterialTheme.typography.labelLarge,
                                color = WareBahNavy
                            )
                        }
                    }
                }
            }

            // Owner Actions Footer Card (Protected by Owner PIN)
            if (!tx.isVoided) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhiteCard,
                    border = BorderStroke(0.5.dp, IosHairlineBorder),
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isOwnerPinUnlocked) EmeraldCash else WareBahNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.ownerActionsTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (!isOwnerPinUnlocked) {
                                Text(
                                    text = "• ${strings.ownerActionsSubtitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IosSecondaryGray
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRequestChangePayment,
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(48.dp)
                                    .testTag("receipt_change_payment_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, WareBahNavy.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PureWhiteCard,
                                    contentColor = WareBahNavy
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.changePaymentMethod,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = onRequestVoidReceipt,
                                modifier = Modifier
                                    .weight(0.85f)
                                    .height(48.dp)
                                    .testTag("receipt_void_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, CrimsonAlert.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PureWhiteCard,
                                    contentColor = CrimsonAlert
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = strings.voidReceipt,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePaymentMethodSheet(
    txWithItems: TransactionWithItems,
    customers: List<CustomerEntity>,
    onConfirmChange: (PaymentMethod, CustomerEntity?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val tx = txWithItems.transaction

    var selectedMethod by remember { mutableStateOf(PaymentMethod.fromKey(tx.paymentMethod)) }
    var selectedCustomerId by remember {
        mutableStateOf(tx.customerId ?: customers.firstOrNull()?.id)
    }
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }

    val methodOptions = remember(strings) {
        listOf(
            SegmentedOption(
                value = PaymentMethod.CASH,
                label = strings.methodCash,
                icon = Icons.Filled.Payments,
                activeColor = EmeraldCash,
                testTag = "change_pay_cash"
            ),
            SegmentedOption(
                value = PaymentMethod.DUITNOW_QR,
                label = strings.methodDuitNow,
                icon = Icons.Filled.QrCode2,
                activeColor = DuitNowMagenta,
                testTag = "change_pay_duitnow"
            ),
            SegmentedOption(
                value = PaymentMethod.HUTANG,
                label = strings.methodHutang,
                icon = Icons.Filled.MenuBook,
                activeColor = AmberWarning,
                testTag = "change_pay_hutang"
            )
        )
    }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.changePaymentSheetTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "#${tx.receiptCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IosSecondaryGray
                        )
                    }
                    Text(
                        text = formatRm(tx.totalAmountRm),
                        style = PriceStyleMedium,
                        color = WareBahNavy,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            CupertinoSegmentedControl(
                options = methodOptions,
                selectedValue = selectedMethod,
                onSelect = { selectedMethod = it }
            )

            if (selectedMethod == PaymentMethod.HUTANG) {
                Text(
                    text = strings.selectBuku555Customer,
                    style = MaterialTheme.typography.titleSmall
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    customers.forEach { customer ->
                        val isPicked = customer.id == selectedCustomerId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedCustomerId = customer.id },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isPicked) AmberWarningContainer else PureWhiteCard,
                            border = BorderStroke(
                                width = if (isPicked) 1.5.dp else 0.5.dp,
                                color = if (isPicked) AmberWarning else IosHairlineBorder
                            ),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = customer.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = formatRm(customer.balanceRm),
                                    style = PriceStyleSmall,
                                    color = AmberWarning
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onConfirmChange(
                        selectedMethod,
                        if (selectedMethod == PaymentMethod.HUTANG) selectedCustomer else null
                    )
                    dismissSheet()
                },
                enabled = selectedMethod != PaymentMethod.HUTANG || selectedCustomer != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_change_payment_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation(),
                colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
            ) {
                Text(strings.savePaymentMethod, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoidReceiptConfirmSheet(
    txWithItems: TransactionWithItems,
    onConfirmVoid: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val tx = txWithItems.transaction
    var selectedReason by remember { mutableStateOf("") }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CrimsonAlertContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = CrimsonAlert
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.voidReceiptSheetTitle} #${tx.receiptCode}",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrimsonAlert
                            )
                            Text(
                                text = formatRm(tx.totalAmountRm),
                                style = PriceStyleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonAlertContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.voidReceiptWarning,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAlert,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.selectVoidReasonLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        strings.voidReasons.forEach { reason ->
                            val isSelected = selectedReason == reason
                            Surface(
                                onClick = { selectedReason = reason },
                                shape = CircleShape,
                                color = if (isSelected) CrimsonAlert else IosSearchFill,
                                border = if (isSelected) null else BorderStroke(0.5.dp, IosHairlineBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("void_reason_${reason.replace(" ", "_")}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = reason,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = dismissSheet,
                    modifier = Modifier
                        .weight(0.4f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, IosBarHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhiteCard,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(strings.cancel)
                }
                Button(
                    onClick = {
                        if (selectedReason.isNotBlank()) {
                            onConfirmVoid(selectedReason)
                            dismissSheet()
                        }
                    },
                    enabled = selectedReason.isNotBlank(),
                    modifier = Modifier
                        .weight(0.6f)
                        .height(52.dp)
                        .testTag("confirm_void_receipt_button"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = cupertinoFlatButtonElevation(),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                ) {
                    Text(strings.confirmVoidReceipt, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopSettingsSheet(
    currentShopName: String,
    currentDuitNowQrPath: String? = null,
    onUpdateDuitNowQrPath: (String?) -> Unit = {},
    onSave: (shopName: String, newPin: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val context = LocalContext.current
    var shopNameInput by remember(currentShopName) { mutableStateOf(currentShopName) }
    var newPinInput by remember { mutableStateOf("") }
    var confirmPinInput by remember { mutableStateOf("") }
    var localQrPath by remember(currentDuitNowQrPath) { mutableStateOf(currentDuitNowQrPath) }

    val qrBitmap = remember(localQrPath) {
        localQrPath?.let { path ->
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
        }
    }

    val qrPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val destFile = File(context.filesDir, "shop_duitnow_qr_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                }
                localQrPath?.let { oldPath ->
                    runCatching { File(oldPath).delete() }
                }
                localQrPath = destFile.absolutePath
                onUpdateDuitNowQrPath(destFile.absolutePath)
            }
        }
    }

    val cleanShopName = shopNameInput.trim()
    val wantsPinChange = newPinInput.isNotEmpty() || confirmPinInput.isNotEmpty()
    val pinError: String? = when {
        !wantsPinChange -> null
        newPinInput.length != 4 -> strings.pinLengthError
        newPinInput != confirmPinInput -> strings.pinMismatchError
        else -> null
    }
    val canSave = cleanShopName.isNotEmpty() && pinError == null

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.shopSettingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = WareBahNavy
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = shopNameInput,
                        onValueChange = { shopNameInput = it },
                        label = { Text(strings.shopNameLabel) },
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_settings_name_input")
                    )

                    HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)

                    // Shop DuitNow QR Photo Upload Section
                    Text(
                        text = strings.duitNowQrSectionTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = IosSecondaryGray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = strings.duitNowQrSectionTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(IosSearchFill)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DuitNowMagentaContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    tint = DuitNowMagenta,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (qrBitmap != null) strings.duitNowQrUploadedLabel else strings.duitNowQrNotSetLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (qrBitmap != null) EmeraldCash else IosSecondaryGray
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        qrPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(0.8.dp, WareBahNavy.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .height(38.dp)
                                        .testTag("shop_settings_upload_qr_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = WareBahNavy,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (qrBitmap != null) strings.duitNowQrChangeButton else strings.duitNowQrUploadButton,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WareBahNavy,
                                        maxLines = 1
                                    )
                                }

                                if (qrBitmap != null) {
                                    OutlinedButton(
                                        onClick = {
                                            localQrPath?.let { oldPath ->
                                                runCatching { File(oldPath).delete() }
                                            }
                                            localQrPath = null
                                            onUpdateDuitNowQrPath(null)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(0.8.dp, CrimsonAlert.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert),
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("shop_settings_remove_qr_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = strings.duitNowQrRemoveButton,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)

                    Text(
                        text = strings.changeOwnerPinSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = IosSecondaryGray
                    )

                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { input ->
                            newPinInput = input.filter { it.isDigit() }.take(4)
                        },
                        label = { Text(strings.newOwnerPinLabel) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = cupertinoTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_settings_new_pin_input")
                    )

                    OutlinedTextField(
                        value = confirmPinInput,
                        onValueChange = { input ->
                            confirmPinInput = input.filter { it.isDigit() }.take(4)
                        },
                        label = { Text(strings.confirmOwnerPinLabel) },
                        singleLine = true,
                        isError = pinError != null,
                        supportingText = pinError?.let { err -> { Text(err, color = CrimsonAlert) } },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = cupertinoTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_settings_confirm_pin_input")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = dismissSheet,
                    modifier = Modifier
                        .weight(0.4f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, IosHairlineBorder)
                ) {
                    Text(strings.cancel, style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = {
                        if (canSave) {
                            onSave(cleanShopName, if (wantsPinChange) newPinInput else null)
                            dismissSheet()
                        }
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .weight(0.6f)
                        .height(50.dp)
                        .testTag("shop_settings_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = cupertinoFlatButtonElevation(),
                    colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
                ) {
                    Text(strings.save, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
