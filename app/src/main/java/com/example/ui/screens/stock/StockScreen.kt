package com.example.ui.screens.stock

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.ui.ProFeatureGate
import com.example.ui.components.CupertinoCategoryPillRow
import com.example.ui.components.CupertinoSearchBar
import com.example.ui.components.ProMiniBadge
import com.example.ui.components.WareBahCard
import com.example.ui.components.categoryVisualFor
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.screens.audit.OwnerPinEntryDialog
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertContainer
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.util.formatRm

@Composable
fun StockScreen(
    products: List<ProductEntity>,
    lowStockProducts: List<ProductEntity>,
    searchQuery: String,
    selectedCategory: ProductCategory,
    isProEnabled: Boolean,
    isOwnerUnlocked: Boolean = false,
    isCustomPin: Boolean = false,
    onVerifyOwnerPin: (String) -> Boolean = { false },
    onResetOwnerPin: () -> Unit = {},
    bottomBarClearance: Dp = 0.dp,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ProductCategory) -> Unit,
    onRequestPro: (ProFeatureGate) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (Long) -> Unit,
    onRestockProduct: (ProductEntity, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()

    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddProduct by remember { mutableStateOf(false) }
    var restockingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var filterMissingCostOnly by remember { mutableStateOf(false) }
    var showSetCostPinDialog by remember { mutableStateOf(false) }

    // Auto-dismiss keyboard as soon as the user starts scrolling the inventory list
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    // Auto scroll back to top when switching category or missing-cost filter
    LaunchedEffect(selectedCategory, filterMissingCostOnly) {
        listState.scrollToItem(0)
    }

    val missingCostCount by remember(products) {
        derivedStateOf { products.count { it.costPriceRm <= 0.0 } }
    }

    LaunchedEffect(isOwnerUnlocked, missingCostCount) {
        if (!isOwnerUnlocked || missingCostCount == 0) {
            filterMissingCostOnly = false
        }
    }

    val filteredProducts by remember(products, searchQuery, selectedCategory, filterMissingCostOnly) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            products.filter { item ->
                val matchesCat = selectedCategory == ProductCategory.ALL ||
                    item.category == selectedCategory.key
                val matchesQuery = q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.barcode.lowercase().contains(q)
                val matchesCost = !filterMissingCostOnly || item.costPriceRm <= 0.0
                matchesCat && matchesQuery && matchesCost
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IosGroupedBackground)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = bottomBarClearance + 40.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Filter Row: Amber "Set Cost (X)" Pill whenever any product has costPrice <= 0.0
            if (missingCostCount > 0) {
                item(key = "stock_missing_cost_pill", contentType = "missing_cost_pill") {
                    val isFilterActive = isOwnerUnlocked && filterMissingCostOnly
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            onClick = {
                                if (!isOwnerUnlocked) {
                                    showSetCostPinDialog = true
                                } else {
                                    val nextState = !filterMissingCostOnly
                                    filterMissingCostOnly = nextState
                                    if (nextState && selectedCategory != ProductCategory.ALL) {
                                        onSelectCategory(ProductCategory.ALL)
                                    }
                                }
                            },
                            shape = CircleShape,
                            color = if (isFilterActive) AmberWarning else AmberWarningContainer,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isFilterActive) AmberWarning else AmberWarning.copy(alpha = 0.55f)
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("stock_set_cost_top_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (!isOwnerUnlocked) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = AmberWarning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = strings.setCostPillWithCount(missingCostCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isFilterActive) Color.White else AmberWarning,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (isFilterActive) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Low Stock Alerts Banner (Pro Feature)
            if (lowStockProducts.isNotEmpty()) {
                item(key = "low_stock_banner", contentType = "low_stock_banner") {
                    LowStockAlertsBanner(
                        lowStockProducts = lowStockProducts,
                        isProEnabled = isProEnabled,
                        onUnlockPro = { onRequestPro(ProFeatureGate.LOW_STOCK_ALERTS) },
                        onTapRestock = { restockingProduct = it }
                    )
                }
            }

            // Soft-Filled iOS Search Inventory Bar + Compact Deep Navy "+ Add Item" Pill Button
            item(key = "stock_search_bar", contentType = "search_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CupertinoSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = strings.searchStockHint,
                        inputTestTag = "stock_search_input",
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        onClick = { showAddProduct = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("stock_add_product_fab"),
                        shape = RoundedCornerShape(14.dp),
                        color = WareBahNavy,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_add_product),
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = strings.addItemButton,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Category Filter Pills ("All", "Drinks", "Pantry", "Fresh & Dairy", "Snacks", "Household")
            item(key = "stock_category_chips", contentType = "category_pills") {
                CupertinoCategoryPillRow(
                    items = ProductCategory.entries,
                    selectedItem = selectedCategory,
                    onSelect = onSelectCategory,
                    labelProvider = { strings.categoryLabel(it) },
                    keyProvider = { it.key },
                    testTagPrefix = "stock_category_chip",
                    modifier = Modifier.testTag("stock_category_filter_row")
                )
            }

            // Inventory Product List
            if (filteredProducts.isEmpty()) {
                item(key = "stock_empty_state", contentType = "empty_state") {
                    WareBahCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stock_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = IosSecondaryGray,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.noProductsFound,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.noStockMatchHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = IosSecondaryGray
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredProducts,
                    key = { it.id },
                    contentType = { "stock_item" }
                ) { product ->
                    StockInventoryCard(
                        product = product,
                        isProEnabled = isProEnabled,
                        isOwnerUnlocked = isOwnerUnlocked,
                        onClick = { editingProduct = product },
                        onQuickRestock = { restockingProduct = product }
                    )
                }
            }
        }
    }

    if (showSetCostPinDialog) {
        OwnerPinEntryDialog(
            isCustomPin = isCustomPin,
            onResetPinToDefault = onResetOwnerPin,
            onVerifyPin = { entered ->
                val ok = onVerifyOwnerPin(entered)
                if (ok) {
                    showSetCostPinDialog = false
                    filterMissingCostOnly = true
                    if (selectedCategory != ProductCategory.ALL) {
                        onSelectCategory(ProductCategory.ALL)
                    }
                }
                ok
            },
            onDismiss = { showSetCostPinDialog = false }
        )
    }

    if (showAddProduct) {
        ProductEditorSheet(
            existingProduct = null,
            isProEnabled = isProEnabled,
            isOwnerUnlocked = isOwnerUnlocked,
            isCustomPin = isCustomPin,
            onVerifyOwnerPin = onVerifyOwnerPin,
            onResetOwnerPin = onResetOwnerPin,
            onRequestPro = onRequestPro,
            onSave = onSaveProduct,
            onDismiss = { showAddProduct = false }
        )
    }

    editingProduct?.let { target ->
        ProductEditorSheet(
            existingProduct = target,
            isProEnabled = isProEnabled,
            isOwnerUnlocked = isOwnerUnlocked,
            isCustomPin = isCustomPin,
            onVerifyOwnerPin = onVerifyOwnerPin,
            onResetOwnerPin = onResetOwnerPin,
            onRequestPro = onRequestPro,
            onSave = onSaveProduct,
            onDelete = onDeleteProduct,
            onDismiss = { editingProduct = null }
        )
    }

    restockingProduct?.let { target ->
        QuickRestockSheet(
            product = target,
            isProEnabled = isProEnabled,
            onRequestPro = onRequestPro,
            onRestock = { qty -> onRestockProduct(target, qty) },
            onDismiss = { restockingProduct = null }
        )
    }
}

@Composable
private fun LowStockAlertsBanner(
    lowStockProducts: List<ProductEntity>,
    isProEnabled: Boolean,
    onUnlockPro: () -> Unit,
    onTapRestock: (ProductEntity) -> Unit
) {
    val strings = LocalWareBahStrings.current
    var isCollapsed by remember { mutableStateOf(false) }
    var showAllItems by remember { mutableStateOf(false) }

    val previewLimit = 2
    val visibleItems = if (showAllItems) lowStockProducts else lowStockProducts.take(previewLimit)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("low_stock_alerts_banner"),
        shape = RoundedCornerShape(18.dp),
        color = if (isProEnabled) CrimsonAlertContainer else AmberWarningContainer,
        border = BorderStroke(
            width = 1.dp,
            color = if (isProEnabled) CrimsonAlert.copy(alpha = 0.35f) else AmberWarning.copy(alpha = 0.4f)
        ),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { isCollapsed = !isCollapsed }
                    .testTag("low_stock_collapse_toggle"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = if (isProEnabled) CrimsonAlert else AmberWarning,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${strings.lowStockAlertsTitle} (${lowStockProducts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isProEnabled) CrimsonAlert else AmberWarning,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!isProEnabled) {
                        ProMiniBadge(locked = true)
                    }
                    Icon(
                        imageVector = if (isCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                        contentDescription = if (isCollapsed) "Expand" else "Collapse",
                        tint = if (isProEnabled) CrimsonAlert else AmberWarning
                    )
                }
            }

            AnimatedVisibility(visible = !isCollapsed) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!isProEnabled) {
                    Text(
                        text = strings.lowStockLockedSubtitle(lowStockProducts.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning
                    )
                    Button(
                        onClick = onUnlockPro,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                        elevation = cupertinoFlatButtonElevation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("low_stock_unlock_pro_button")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.unlockProAlerts, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhiteCard,
                                border = BorderStroke(0.5.dp, CrimsonAlert.copy(alpha = 0.2f)),
                                shadowElevation = 0.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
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
                                            text = "${item.stockQty} / min ${item.lowStockThreshold}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrimsonAlert
                                        )
                                    }
                                    Button(
                                        onClick = { onTapRestock(item) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                                        elevation = cupertinoFlatButtonElevation(),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .height(40.dp)
                                            .testTag("low_stock_restock_${item.id}")
                                    ) {
                                        Text(
                                            text = strings.restockButton,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }

                        if (lowStockProducts.size > previewLimit) {
                            TextButton(
                                onClick = { showAllItems = !showAllItems },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("low_stock_show_all_button")
                            ) {
                                Text(
                                    text = if (showAllItems) {
                                        strings.showLessItems
                                    } else {
                                        strings.showAllItems(lowStockProducts.size)
                                    },
                                    color = CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun StockInventoryCard(
    product: ProductEntity,
    isProEnabled: Boolean,
    isOwnerUnlocked: Boolean,
    onClick: () -> Unit,
    onQuickRestock: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val visual = remember(product.category) { categoryVisualFor(product.category) }

    WareBahCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stock_item_card_${product.id}"),
        onClick = onClick,
        border = BorderStroke(
            width = 1.dp,
            color = if (product.isLowStock) CrimsonAlert.copy(alpha = 0.45f) else IosCardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(visual.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.fgColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatRm(product.sellingPriceRm),
                        style = PriceStyleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (isOwnerUnlocked && product.costPriceRm <= 0.0) {
                        Surface(
                            color = AmberWarningContainer,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.5.dp, AmberWarning.copy(alpha = 0.5f)),
                            modifier = Modifier.testTag("stock_set_cost_badge_${product.id}")
                        ) {
                            Text(
                                text = strings.setCostBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (product.isLowStock) {
                        Surface(
                            color = CrimsonAlertContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = strings.lowStockShort,
                                style = MaterialTheme.typography.labelSmall,
                                color = CrimsonAlert,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    if (isProEnabled && product.expiryAlertEnabled && product.expiryDateLabel.isNotBlank()) {
                        Surface(
                            color = AmberWarningContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Event,
                                    contentDescription = null,
                                    tint = AmberWarning,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = product.expiryDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberWarning
                                )
                            }
                        }
                    }
                }
            }

            // Stock Count Pill (tappable for quick restock)
            Surface(
                onClick = onQuickRestock,
                shape = RoundedCornerShape(12.dp),
                color = if (product.isLowStock) CrimsonAlertContainer else MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${product.stockQty}",
                        style = PriceStyleMedium,
                        color = if (product.isLowStock) CrimsonAlert else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.inStockShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.isLowStock) CrimsonAlert else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
