package com.example.ui.screens.checkout

import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartEntry
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.roundMoney
import com.example.ui.components.CupertinoModalBottomSheet
import com.example.ui.components.CupertinoSegmentedControl
import com.example.ui.components.SegmentedOption
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.components.cupertinoTextFieldColors
import com.example.ui.i18n.LocalWareBahStrings
import java.io.File
import java.math.RoundingMode
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DuitNowMagenta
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
import com.example.util.formatRm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualPriceKeypadSheet(
    onDismiss: () -> Unit,
    onAddManualItem: (Double, String) -> Unit
) {
    val strings = LocalWareBahStrings.current

    var rawInput by remember { mutableStateOf("") }
    var itemLabel by remember { mutableStateOf("") }
    val parsedAmount = rawInput.toDoubleOrNull() ?: 0.0

    fun appendKey(key: String) {
        if (key == "." && rawInput.contains(".")) return
        val dotIndex = rawInput.indexOf('.')
        if (dotIndex != -1 && rawInput.length - dotIndex > 2) return
        if (rawInput.length >= 8) return
        rawInput = if (key == "." && rawInput.isEmpty()) "0." else rawInput + key
    }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.manualPriceTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Inset Grouped White Card: Calculator Display + Item Label
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "RM",
                                style = MaterialTheme.typography.titleLarge,
                                color = WareBahNavy
                            )
                            Text(
                                text = if (rawInput.isEmpty()) "0.00" else rawInput,
                                style = PriceStyleLarge,
                                color = WareBahNavy,
                                modifier = Modifier.testTag("manual_price_display")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = itemLabel,
                        onValueChange = { itemLabel = it },
                        label = { Text(strings.itemLabelOptional) },
                        placeholder = { Text(strings.looseItemDefaultName) },
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_price_label_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "DEL")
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
                                    if (key == "DEL") {
                                        if (rawInput.isNotEmpty()) rawInput = rawInput.dropLast(1)
                                    } else {
                                        appendKey(key)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("keypad_btn_$key"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (key == "DEL") IosSearchFill else PureWhiteCard,
                                border = BorderStroke(0.5.dp, IosHairlineBorder),
                                shadowElevation = 0.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Backspace",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = PriceStyleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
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
                    onClick = { rawInput = "" },
                    modifier = Modifier
                        .weight(0.35f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.8.dp, IosBarHairline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureWhiteCard,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(strings.clearCart)
                }
                Button(
                    onClick = {
                        if (parsedAmount > 0.0) {
                            onAddManualItem(parsedAmount, itemLabel)
                            dismissSheet()
                        }
                    },
                    enabled = parsedAmount > 0.0,
                    modifier = Modifier
                        .weight(0.65f)
                        .height(52.dp)
                        .testTag("manual_price_add_button"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = cupertinoFlatButtonElevation(),
                    colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
                ) {
                    Text(
                        text = "${strings.addToCart} (${formatRm(parsedAmount)})",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartReviewSheet(
    cartItems: List<CartEntry>,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onClear: () -> Unit,
    onProceedToPay: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val context = LocalContext.current
    val totalRm = remember(cartItems) { roundMoney(cartItems.sumOf { it.subtotalRm }) }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.cartTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = {
                        onClear()
                        dismissSheet()
                    },
                    modifier = Modifier.testTag("cart_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.clearCart, color = CrimsonAlert)
                }
            }

            // Inset Grouped White List Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    itemsIndexed(cartItems, key = { _, item -> item.key }) { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatRm(item.unitPriceRm)} × ${item.quantity} = ${formatRm(item.subtotalRm)}",
                                    style = PriceStyleSmall,
                                    color = IosSecondaryGray
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = IosSearchFill,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    IconButton(
                                        onClick = { onDecrement(item.key) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Remove,
                                            contentDescription = "Decrease",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.quantity}",
                                    style = PriceStyleMedium,
                                    modifier = Modifier.width(28.dp),
                                    textAlign = TextAlign.Center
                                )
                                val isAtStockLimit = item.productId != null &&
                                    item.maxAvailableStock != null &&
                                    item.quantity >= item.maxAvailableStock
                                Surface(
                                    shape = CircleShape,
                                    color = if (isAtStockLimit) IosSearchFill else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isAtStockLimit) {
                                                Toast.makeText(
                                                    context,
                                                    strings.maxStockReachedToast,
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                onIncrement(item.key)
                                            }
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Add,
                                            contentDescription = "Increase",
                                            tint = if (isAtStockLimit) IosSecondaryGray else WareBahNavy,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (index < cartItems.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = IosHairlineBorder,
                                modifier = Modifier.padding(start = 14.dp)
                            )
                        }
                    }
                }
            }

            // Total Summary Inset Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.totalLabel, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = formatRm(totalRm),
                        style = PriceStyleLarge,
                        color = WareBahNavy
                    )
                }
            }

            Button(
                onClick = {
                    dismissSheet()
                    onProceedToPay()
                },
                enabled = cartItems.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("cart_sheet_pay_button"),
                shape = RoundedCornerShape(14.dp),
                elevation = cupertinoFlatButtonElevation(),
                colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
            ) {
                Text(
                    text = "${strings.payButton} ${formatRm(totalRm)}",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutPaymentSheet(
    totalRm: Double,
    itemCount: Int,
    shopName: String,
    duitNowQrPath: String? = null,
    customers: List<CustomerEntity>,
    onQuickAddCustomer: (String, String, (Long) -> Unit) -> Unit,
    onCompleteSale: (PaymentMethod, Double, CustomerEntity?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current

    var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
    var cashInput by remember { mutableStateOf(String.format(Locale.US, "%.2f", totalRm)) }
    var selectedCustomerId by remember { mutableStateOf(customers.firstOrNull()?.id) }
    var showInlineAddCustomer by remember { mutableStateOf(false) }
    var newCustomerName by remember { mutableStateOf("") }
    var newCustomerPhone by remember { mutableStateOf("+60 ") }

    val totalSen = (totalRm * 100.0).roundToLong()
    val tenderedSen = cashInput
        .takeIf { it.isNotBlank() && it != "." }
        ?.toBigDecimalOrNull()
        ?.movePointRight(2)
        ?.setScale(0, RoundingMode.HALF_UP)
        ?.toLong()
        ?: 0L
    val tenderedAmount = tenderedSen / 100.0
    val diffSen = tenderedSen - totalSen
    val isSufficientCash = diffSen >= 0L
    val absDiffSen = abs(diffSen)
    val formattedDelta = String.format(Locale.US, "RM %d.%02d", absDiffSen / 100L, absDiffSen % 100L)
    val cashDeltaDisplay = if (isSufficientCash) formattedDelta else "-$formattedDelta"
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId }

    val paymentSegments = remember(strings) {
        listOf(
            SegmentedOption(
                value = PaymentMethod.CASH,
                label = strings.methodCash,
                icon = Icons.Filled.Payments,
                activeColor = EmeraldCash,
                testTag = "pay_method_cash"
            ),
            SegmentedOption(
                value = PaymentMethod.DUITNOW_QR,
                label = strings.methodDuitNow,
                icon = Icons.Filled.QrCode2,
                activeColor = DuitNowMagenta,
                testTag = "pay_method_duitnow"
            ),
            SegmentedOption(
                value = PaymentMethod.HUTANG,
                label = strings.methodHutang,
                icon = Icons.Filled.MenuBook,
                activeColor = AmberWarning,
                testTag = "pay_method_hutang"
            )
        )
    }

    CupertinoModalBottomSheet(onDismiss = onDismiss) { _ ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.checkoutTitle,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = strings.itemsInCart(itemCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = IosSecondaryGray
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = formatRm(totalRm),
                            style = PriceStyleLarge,
                            color = WareBahNavy,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // iOS-style 3-Way Segmented Payment Control
            CupertinoSegmentedControl(
                options = paymentSegments,
                selectedValue = selectedMethod,
                onSelect = { selectedMethod = it }
            )

            when (selectedMethod) {
                PaymentMethod.CASH -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhiteCard,
                        border = BorderStroke(0.5.dp, IosHairlineBorder),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Dynamic Malaysian Ringgit Quick-Cash Pill Buttons
                            val haptic = LocalHapticFeedback.current
                            val quickOptions = remember(totalRm, strings.exactCash) {
                                val standardNotes = listOf(5.0, 10.0, 20.0, 50.0, 100.0, 150.0, 200.0)
                                val candidates = standardNotes.filter { it > totalRm + 0.005 }.take(3).toMutableList()
                                if (candidates.size < 3) {
                                    var nextNote = ((totalRm / 50.0).toInt() + 1) * 50.0
                                    while (candidates.size < 3) {
                                        if (nextNote > totalRm + 0.005 && nextNote !in candidates) {
                                            candidates.add(nextNote)
                                        }
                                        nextNote += 50.0
                                    }
                                }
                                listOf(strings.exactCash to totalRm) + candidates.map { "RM ${it.toInt()}" to it }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickOptions.forEach { (label, amount) ->
                                    val optionSen = (amount * 100.0).roundToLong()
                                    val isSelected = tenderedSen == optionSen
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            cashInput = String.format(Locale.US, "%.2f", amount)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("quick_cash_${label.replace(" ", "_")}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) WareBahNavy else IosSearchFill,
                                        border = if (isSelected) null else BorderStroke(0.5.dp, IosHairlineBorder),
                                        shadowElevation = 0.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = cashInput,
                                onValueChange = { input ->
                                    if (input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                        cashInput = input
                                    }
                                },
                                label = { Text(strings.cashTendered) },
                                prefix = { Text("RM ", style = PriceStyleMedium) },
                                textStyle = PriceStyleMedium,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                colors = cupertinoTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cash_tendered_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Change / Shortfall Display Card
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSufficientCash) EmeraldCashContainer else MaterialTheme.colorScheme.errorContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isSufficientCash) strings.changeDue else strings.insufficientCash,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSufficientCash) EmeraldCash else CrimsonAlert
                                    )
                                    Text(
                                        text = cashDeltaDisplay,
                                        style = PriceStyleLarge,
                                        color = if (isSufficientCash) EmeraldCash else CrimsonAlert,
                                        modifier = Modifier.testTag("cash_change_display")
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onCompleteSale(PaymentMethod.CASH, tenderedAmount, null) },
                        enabled = isSufficientCash,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_cash_sale_button"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.completeCashSale, style = MaterialTheme.typography.titleMedium)
                    }
                }

                PaymentMethod.DUITNOW_QR -> {
                    // Styled Shop DuitNow QR Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhiteCard,
                        border = BorderStroke(1.dp, DuitNowMagenta.copy(alpha = 0.35f)),
                        shadowElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(DuitNowMagenta)
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.duitNowBannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = shopName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = formatRm(totalRm),
                                    style = PriceStyleLarge,
                                    color = DuitNowMagenta
                                )
                                val customQrBitmap = remember(duitNowQrPath) {
                                    duitNowQrPath?.let { path ->
                                        val file = File(path)
                                        if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
                                    }
                                }
                                if (customQrBitmap != null) {
                                    Image(
                                        bitmap = customQrBitmap,
                                        contentDescription = strings.duitNowBannerTitle,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(196.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .testTag("checkout_custom_duitnow_qr")
                                    )
                                } else {
                                    StaticShopQrGraphic(
                                        modifier = Modifier
                                            .size(176.dp)
                                            .padding(6.dp)
                                    )
                                }
                                Text(
                                    text = strings.duitNowHeader,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = strings.duitNowSubtext,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = IosSecondaryGray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onCompleteSale(PaymentMethod.DUITNOW_QR, totalRm, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_duitnow_sale_button"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(containerColor = DuitNowMagenta)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.confirmDuitNowReceived, style = MaterialTheme.typography.titleMedium)
                    }
                }

                PaymentMethod.HUTANG -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.selectBuku555Customer,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = { showInlineAddCustomer = !showInlineAddCustomer },
                            modifier = Modifier.testTag("checkout_quick_add_customer")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.quickAddCustomer)
                        }
                    }

                    if (showInlineAddCustomer) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhiteCard,
                            border = BorderStroke(0.5.dp, IosHairlineBorder),
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = newCustomerName,
                                    onValueChange = { newCustomerName = it },
                                    label = { Text(strings.customerNameLabel) },
                                    singleLine = true,
                                    colors = cupertinoTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = newCustomerPhone,
                                    onValueChange = { newCustomerPhone = it },
                                    label = { Text(strings.phoneNumberLabel) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    colors = cupertinoTextFieldColors(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (newCustomerName.isNotBlank()) {
                                            onQuickAddCustomer(newCustomerName, newCustomerPhone) { newId ->
                                                selectedCustomerId = newId
                                                newCustomerName = ""
                                                newCustomerPhone = "+60 "
                                                showInlineAddCustomer = false
                                            }
                                        }
                                    },
                                    enabled = newCustomerName.isNotBlank(),
                                    shape = RoundedCornerShape(14.dp),
                                    elevation = cupertinoFlatButtonElevation(),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text(strings.save)
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        customers.forEach { customer ->
                            val isSelected = customer.id == selectedCustomerId
                            val projectedBalance = roundMoney(customer.balanceRm + totalRm)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { selectedCustomerId = customer.id }
                                    .testTag("hutang_customer_${customer.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) AmberWarningContainer else PureWhiteCard,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 0.5.dp,
                                    color = if (isSelected) AmberWarning else IosHairlineBorder
                                ),
                                shadowElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) AmberWarning else MaterialTheme.colorScheme.primaryContainer
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = customer.name.take(1).uppercase(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isSelected) Color.White else WareBahNavy
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = customer.name,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = "${strings.currentBalance}: ${formatRm(customer.balanceRm)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = IosSecondaryGray
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = strings.newBalanceAfterSale,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AmberWarning
                                        )
                                        Text(
                                            text = formatRm(projectedBalance),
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
                            if (selectedCustomer != null) {
                                onCompleteSale(PaymentMethod.HUTANG, 0.0, selectedCustomer)
                            }
                        },
                        enabled = selectedCustomer != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_hutang_sale_button"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberWarning)
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${strings.addToBuku555} (${selectedCustomer?.name ?: ""})",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StaticShopQrGraphic(modifier: Modifier = Modifier) {
    // Deterministic crisp 21x21 QR-style visual pattern representing the shop's static DuitNow QR
    Canvas(modifier = modifier) {
        val grid = 21
        val cell = size.minDimension / grid

        fun drawModule(col: Int, row: Int, color: Color = Color(0xFF1A1523)) {
            drawRect(
                color = color,
                topLeft = Offset(col * cell, row * cell),
                size = Size(cell + 0.5f, cell + 0.5f)
            )
        }

        fun drawFinder(startCol: Int, startRow: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    if (isBorder || isCenter) {
                        drawModule(startCol + c, startRow + r)
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(grid - 7, 0)
        drawFinder(0, grid - 7)

        for (r in 0 until grid) {
            for (c in 0 until grid) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= grid - 8
                val inBottomLeft = r >= grid - 8 && c < 8
                val inCenterLogo = r in 8..12 && c in 8..12
                if (!inTopLeft && !inTopRight && !inBottomLeft && !inCenterLogo) {
                    val hash = (r * 31 + c * 17 + (r xor c) * 7) % 11
                    if (hash < 5) {
                        drawModule(c, r)
                    }
                }
            }
        }

        // Center DuitNow Magenta badge
        drawRoundRect(
            color = DuitNowMagenta,
            topLeft = Offset(8.3f * cell, 8.3f * cell),
            size = Size(4.4f * cell, 4.4f * cell)
        )
        drawCircle(
            color = Color.White,
            radius = 1.25f * cell,
            center = Offset(10.5f * cell, 10.5f * cell)
        )
    }
}
