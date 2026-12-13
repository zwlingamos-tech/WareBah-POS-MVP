package com.example.ui.screens.stock

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.ui.ProFeatureGate
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.CupertinoCategoryPillRow
import com.example.ui.components.CupertinoModalBottomSheet
import com.example.ui.components.CupertinoSwitch
import com.example.ui.components.ProMiniBadge
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.components.cupertinoTextFieldColors
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.screens.audit.OwnerPinEntryDialog
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertContainer
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosBarHairline
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WareBahSkyContainer
import com.example.util.formatRm
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickRestockSheet(
    product: ProductEntity,
    isProEnabled: Boolean,
    onRequestPro: (ProFeatureGate) -> Unit,
    onRestock: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current

    var looseUnitsText by remember { mutableStateOf("10") }
    var cartonsText by remember { mutableStateOf("1") }
    var unitsPerCartonText by remember { mutableStateOf("24") }

    val looseUnits = looseUnitsText.toIntOrNull() ?: 0
    val cartons = cartonsText.toIntOrNull() ?: 0
    val unitsPerCarton = unitsPerCartonText.toIntOrNull() ?: 0
    val cartonTotalUnits = cartons * unitsPerCarton

    CupertinoModalBottomSheet(onDismiss = onDismiss) { dismissSheet ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = strings.quickRestockTitle,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${product.name} • ${product.stockQty} ${strings.inStockShort}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IosSecondaryGray
                )
            }

            // Loose Units Quick Restock Card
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
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = looseUnitsText,
                        onValueChange = { if (it.all(Char::isDigit)) looseUnitsText = it },
                        label = { Text(strings.looseUnitsLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_restock_loose_input"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            if (looseUnits > 0) {
                                onRestock(looseUnits)
                                dismissSheet()
                            }
                        },
                        enabled = looseUnits > 0,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("quick_restock_loose_confirm"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
                    ) {
                        Text("+$looseUnits", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Pro Carton-to-Loose Converter Inset Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isProEnabled) {
                        onRequestPro(ProFeatureGate.CARTON_CONVERTER)
                    },
                shape = RoundedCornerShape(18.dp),
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Inventory2,
                                contentDescription = null,
                                tint = WareBahNavy,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.cartonConverterTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        ProMiniBadge(locked = !isProEnabled)
                    }

                    Text(
                        text = strings.cartonConverterSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = IosSecondaryGray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = cartonsText,
                            onValueChange = { if (it.all(Char::isDigit)) cartonsText = it },
                            label = { Text(strings.cartonsCountLabel) },
                            enabled = isProEnabled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Text("×", style = MaterialTheme.typography.titleLarge, color = IosSecondaryGray)
                        OutlinedTextField(
                            value = unitsPerCartonText,
                            onValueChange = { if (it.all(Char::isDigit)) unitsPerCartonText = it },
                            label = { Text(strings.unitsPerCartonLabel) },
                            enabled = isProEnabled,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (!isProEnabled) {
                                onRequestPro(ProFeatureGate.CARTON_CONVERTER)
                            } else if (cartonTotalUnits > 0) {
                                onRestock(cartonTotalUnits)
                                dismissSheet()
                            }
                        },
                        enabled = !isProEnabled || cartonTotalUnits > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quick_restock_carton_confirm"),
                        shape = RoundedCornerShape(14.dp),
                        elevation = cupertinoFlatButtonElevation(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCash)
                    ) {
                        Text(
                            text = if (isProEnabled) {
                                strings.addLooseUnitsButton(cartonTotalUnits)
                            } else {
                                strings.unlockProAlerts
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductEditorSheet(
    existingProduct: ProductEntity?,
    initialBarcode: String = "",
    isProEnabled: Boolean,
    isOwnerUnlocked: Boolean = false,
    isCustomPin: Boolean = false,
    onVerifyOwnerPin: (String) -> Boolean = { false },
    onResetOwnerPin: () -> Unit = {},
    onRequestPro: (ProFeatureGate) -> Unit,
    onSave: (ProductEntity) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val strings = LocalWareBahStrings.current

    val productKey = existingProduct?.id
    var name by remember(productKey) { mutableStateOf(existingProduct?.name ?: "") }
    var barcode by remember(productKey, initialBarcode) { mutableStateOf(existingProduct?.barcode ?: initialBarcode) }
    var selectedCategory by remember(productKey) {
        mutableStateOf(
            existingProduct?.let { ProductCategory.fromKey(it.category) }
                ?: ProductCategory.PANTRY
        )
    }
    var sellingPrice by remember(productKey) {
        mutableStateOf(existingProduct?.sellingPriceRm?.let { String.format(Locale.US, "%.2f", it) } ?: "")
    }
    var costPrice by remember(productKey) {
        mutableStateOf(existingProduct?.costPriceRm?.let { String.format(Locale.US, "%.2f", it) } ?: "")
    }
    var stockQty by remember(productKey) { mutableStateOf(existingProduct?.stockQty?.toString() ?: "10") }
    var lowStockThreshold by remember(productKey) {
        mutableStateOf(existingProduct?.lowStockThreshold?.toString() ?: "5")
    }
    var expiryEnabled by remember(productKey) { mutableStateOf(existingProduct?.expiryAlertEnabled ?: false) }
    var expiryLabel by remember(productKey) { mutableStateOf(existingProduct?.expiryDateLabel ?: "") }

    // Inline Carton-to-Loose converter
    var cartonsInput by remember { mutableStateOf("1") }
    var unitsPerCartonInput by remember { mutableStateOf("24") }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showOwnerPinDialog by remember { mutableStateOf(false) }
    var showExpiryDatePicker by remember { mutableStateOf(false) }

    val cartons = cartonsInput.toIntOrNull() ?: 0
    val unitsPerCarton = unitsPerCartonInput.toIntOrNull() ?: 0
    val convertedUnits = cartons * unitsPerCarton

    val parsedSell = sellingPrice.toDoubleOrNull() ?: 0.0
    val parsedCost = if (isOwnerUnlocked) {
        costPrice.toDoubleOrNull() ?: 0.0
    } else {
        existingProduct?.costPriceRm ?: 0.0
    }
    val parsedStock = stockQty.toIntOrNull() ?: 0
    val parsedMin = lowStockThreshold.toIntOrNull() ?: 5
    val isValid = name.isNotBlank() && parsedSell > 0.0

    // Exact sen arithmetic for live Owner-mode profit display
    val profitSen = (parsedSell * 100.0).roundToLong() - (parsedCost * 100.0).roundToLong()
    val formattedProfit = if (profitSen < 0L) {
        "-${formatRm(abs(profitSen) / 100.0)}"
    } else {
        formatRm(profitSen / 100.0)
    }

    val editableCategories = remember {
        ProductCategory.entries.filter { it != ProductCategory.ALL }
    }
    val cardShape = RoundedCornerShape(16.dp)

    CupertinoModalBottomSheet(
        onDismiss = onDismiss,
        containerColor = IosGroupedBackground
    ) { dismissSheet ->
        // Fixed Sheet Title Header
        Text(
            text = if (existingProduct == null) strings.addProductTitle else strings.editProductTitle,
            style = MaterialTheme.typography.headlineSmall,
            color = WareBahNavy,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 12.dp)
        )

        // Scrollable 3-Card Grouped Form Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Basic Info Card (Product Name, Category chips, Barcode + Scan)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.editorBasicInfoSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = IosSecondaryGray,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.productNameLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        colors = cupertinoTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_editor_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.categoryLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = IosSecondaryGray
                        )
                        CupertinoCategoryPillRow(
                            items = editableCategories,
                            selectedItem = selectedCategory,
                            onSelect = { selectedCategory = it },
                            labelProvider = { strings.categoryLabel(it) },
                            keyProvider = { it.key }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = barcode,
                            onValueChange = { barcode = it },
                            label = { Text(strings.barcodeLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_editor_barcode_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedButton(
                            onClick = { showBarcodeScanner = true },
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("product_editor_scan_barcode_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.8.dp, IosBarHairline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureWhiteCard,
                                contentColor = WareBahNavy
                            )
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.scanFieldButton, maxLines = 1)
                        }
                    }
                }
            }

            // Card 2: Pricing Card (Selling Price always; Cost Price & Live Profit only when Owner PIN unlocked)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.editorPricingSection,
                            style = MaterialTheme.typography.labelLarge,
                            color = IosSecondaryGray,
                            fontWeight = FontWeight.SemiBold
                        )

                        if (!isOwnerUnlocked) {
                            Surface(
                                onClick = { showOwnerPinDialog = true },
                                shape = CircleShape,
                                color = WareBahSkyContainer,
                                border = BorderStroke(0.6.dp, WareBahOceanBlue.copy(alpha = 0.28f)),
                                shadowElevation = 0.dp,
                                modifier = Modifier.testTag("product_editor_owner_pin_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = WareBahNavy,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = strings.ownerPinShortcutLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WareBahNavy,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = sellingPrice,
                            onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) sellingPrice = it },
                            label = { Text(strings.sellingPriceLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            prefix = { Text("RM ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_editor_sell_price_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        if (isOwnerUnlocked) {
                            OutlinedTextField(
                                value = costPrice,
                                onValueChange = { if (it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) costPrice = it },
                                label = { Text(strings.costPriceLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                prefix = { Text("RM ") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                colors = cupertinoTextFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("product_editor_cost_price_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    if (isOwnerUnlocked) {
                        val isPositive = profitSen >= 0L
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_editor_live_profit_badge"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPositive) EmeraldCashContainer else CrimsonAlertContainer,
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = if (isPositive) EmeraldCash else CrimsonAlert,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = strings.profitUnitLabel(formattedProfit),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isPositive) EmeraldCash else CrimsonAlert,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Card 3: Stock & Alerts Card (Current Stock & Alert At side-by-side + Carton-to-Loose PRO + Expiry Alert PRO)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = cardShape,
                color = PureWhiteCard,
                border = BorderStroke(0.5.dp, IosHairlineBorder),
                shadowElevation = 0.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.editorStockAlertsSection,
                        style = MaterialTheme.typography.labelLarge,
                        color = IosSecondaryGray,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = stockQty,
                            onValueChange = { if (it.all(Char::isDigit)) stockQty = it },
                            label = {
                                Text(
                                    text = strings.stockQtyLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_editor_stock_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = lowStockThreshold,
                            onValueChange = { if (it.all(Char::isDigit)) lowStockThreshold = it },
                            label = {
                                Text(
                                    text = strings.lowStockThresholdLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = cupertinoTextFieldColors(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_editor_threshold_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)

                    // Carton-to-Loose Restock Converter (PRO)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isProEnabled) {
                                onRequestPro(ProFeatureGate.CARTON_CONVERTER)
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AddBox,
                                    contentDescription = null,
                                    tint = WareBahNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.cartonConverterTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ProMiniBadge(locked = !isProEnabled)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = cartonsInput,
                                onValueChange = { if (it.all(Char::isDigit)) cartonsInput = it },
                                label = { Text(strings.cartonsCountLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                enabled = isProEnabled,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = cupertinoTextFieldColors(),
                                modifier = Modifier.weight(0.9f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Text("×", style = MaterialTheme.typography.titleMedium, color = IosSecondaryGray)
                            OutlinedTextField(
                                value = unitsPerCartonInput,
                                onValueChange = { if (it.all(Char::isDigit)) unitsPerCartonInput = it },
                                label = { Text(strings.unitsPerCartonLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                enabled = isProEnabled,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                colors = cupertinoTextFieldColors(),
                                modifier = Modifier.weight(1.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$cartons × $unitsPerCarton = $convertedUnits",
                                style = PriceStyleMedium,
                                color = EmeraldCash
                            )
                            Button(
                                onClick = {
                                    if (!isProEnabled) {
                                        onRequestPro(ProFeatureGate.CARTON_CONVERTER)
                                    } else if (convertedUnits > 0) {
                                        stockQty = (parsedStock + convertedUnits).toString()
                                    }
                                },
                                enabled = !isProEnabled || convertedUnits > 0,
                                shape = RoundedCornerShape(14.dp),
                                elevation = cupertinoFlatButtonElevation(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldCash,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .height(46.dp)
                                    .testTag("editor_apply_carton_button")
                            ) {
                                Text(
                                    text = if (isProEnabled) {
                                        strings.addUnitsToStockButton(convertedUnits)
                                    } else {
                                        strings.unlockProAlerts
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)

                    // Optional Expiry Date Alert Toggle (PRO)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isProEnabled) {
                                onRequestPro(ProFeatureGate.EXPIRY_ALERTS)
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EventAvailable,
                                    contentDescription = null,
                                    tint = WareBahNavy,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(strings.expiryAlertTitle, style = MaterialTheme.typography.titleSmall)
                                        ProMiniBadge(locked = !isProEnabled)
                                    }
                                    Text(
                                        text = strings.expiryAlertSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IosSecondaryGray
                                    )
                                }
                            }
                            CupertinoSwitch(
                                checked = isProEnabled && expiryEnabled,
                                onCheckedChange = { checked ->
                                    if (!isProEnabled) {
                                        onRequestPro(ProFeatureGate.EXPIRY_ALERTS)
                                    } else {
                                        expiryEnabled = checked
                                    }
                                },
                                modifier = Modifier.testTag("editor_expiry_toggle")
                            )
                        }

                        if (isProEnabled && expiryEnabled) {
                            val hasSelectedDate = expiryLabel.isNotBlank()
                            Surface(
                                onClick = { showExpiryDatePicker = true },
                                shape = RoundedCornerShape(12.dp),
                                color = PureWhiteCard,
                                border = BorderStroke(1.dp, IosHairlineBorder),
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("editor_expiry_date_selector")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = WareBahNavy,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (hasSelectedDate) {
                                            expiryLabel
                                        } else {
                                            strings.selectExpiryDatePlaceholder
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (hasSelectedDate) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            IosSecondaryGray
                                        },
                                        fontWeight = if (hasSelectedDate) FontWeight.Medium else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = IosSecondaryGray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Owner-only Delete Product button at the bottom of scroll content (hidden in Staff Mode)
            if (isOwnerUnlocked && existingProduct != null && onDelete != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("product_editor_delete_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonAlert)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.deleteProductButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Sticky Deep Navy Save Footer pinned at the bottom of the sheet
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PureWhiteCard,
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 0.5.dp, color = IosHairlineBorder)
                Button(
                    onClick = {
                        val saved = ProductEntity(
                            id = existingProduct?.id ?: 0L,
                            name = name.trim(),
                            barcode = barcode.trim().ifEmpty { "955${System.currentTimeMillis().toString().takeLast(10)}" },
                            category = selectedCategory.key,
                            costPriceRm = parsedCost,
                            sellingPriceRm = parsedSell,
                            stockQty = parsedStock,
                            lowStockThreshold = parsedMin,
                            expiryAlertEnabled = expiryEnabled,
                            expiryDateLabel = if (expiryEnabled) expiryLabel.trim() else ""
                        )
                        onSave(saved)
                        dismissSheet()
                    },
                    enabled = isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("product_editor_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    elevation = cupertinoFlatButtonElevation(),
                    colors = ButtonDefaults.buttonColors(containerColor = WareBahNavy)
                ) {
                    Text(strings.save, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        if (showDeleteConfirm && isOwnerUnlocked && existingProduct != null && onDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                containerColor = PureWhiteCard,
                title = {
                    Text(
                        text = strings.deleteProductConfirmTitle(existingProduct.name),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Text(
                        text = strings.deleteProductConfirmBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirm = false
                            onDelete(existingProduct.id)
                            dismissSheet()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = CrimsonAlert),
                        modifier = Modifier.testTag("product_editor_confirm_delete_button")
                    ) {
                        Text(
                            text = strings.deleteProduct,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteConfirm = false },
                        modifier = Modifier.testTag("product_editor_cancel_delete_button")
                    ) {
                        Text(strings.cancel)
                    }
                }
            )
        }
    }

    if (showOwnerPinDialog) {
        OwnerPinEntryDialog(
            isCustomPin = isCustomPin,
            onResetPinToDefault = onResetOwnerPin,
            onVerifyPin = { entered ->
                val ok = onVerifyOwnerPin(entered)
                if (ok) {
                    showOwnerPinDialog = false
                }
                ok
            },
            onDismiss = { showOwnerPinDialog = false }
        )
    }

    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onBarcodeScanned = { scanned -> barcode = scanned },
            onSimulateScan = {
                barcode = "9556${(100000000..999999999).random()}"
            },
            onDismiss = { showBarcodeScanner = false }
        )
    }

    if (showExpiryDatePicker) {
        val initialMillis = remember(expiryLabel) {
            parseExpiryDateToUtcMillis(expiryLabel) ?: todayAsUtcMidnightMillis()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis
        )
        DatePickerDialog(
            onDismissRequest = { showExpiryDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = PureWhiteCard),
            confirmButton = {
                Button(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { pickedUtcMillis ->
                            expiryLabel = formatUtcMillisToExpiryDate(pickedUtcMillis)
                        }
                        showExpiryDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WareBahNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("editor_expiry_date_confirm")
                ) {
                    Text(
                        text = strings.datePickerConfirmOk,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        expiryLabel = ""
                        showExpiryDatePicker = false
                    },
                    modifier = Modifier.testTag("editor_expiry_date_clear")
                ) {
                    Text(
                        text = strings.datePickerClear,
                        color = IosSecondaryGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = PureWhiteCard,
                    selectedDayContainerColor = WareBahNavy,
                    selectedDayContentColor = Color.White,
                    todayDateBorderColor = WareBahNavy,
                    todayContentColor = WareBahNavy,
                    selectedYearContainerColor = WareBahNavy,
                    selectedYearContentColor = Color.White
                )
            )
        }
    }
}

private fun formatUtcMillisToExpiryDate(utcMillis: Long): String {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(utcMillis))
}

private fun parseExpiryDateToUtcMillis(label: String): Long? {
    val trimmed = label.trim()
    if (trimmed.isEmpty()) return null
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
        isLenient = false
    }
    return try {
        formatter.parse(trimmed)?.time
    } catch (_: Exception) {
        null
    }
}

private fun todayAsUtcMidnightMillis(): Long {
    val localCal = Calendar.getInstance()
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}
