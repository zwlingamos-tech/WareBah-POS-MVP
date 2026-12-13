package com.example.ui.screens.checkout

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CartEntry
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.ProductCategory
import com.example.data.local.ProductEntity
import com.example.data.roundMoney
import com.example.ui.CompletedSaleReceipt
import com.example.ui.components.CupertinoCategoryPillRow
import com.example.ui.components.CupertinoSearchBar
import com.example.ui.components.WareBahCard
import com.example.ui.components.categoryVisualFor
import com.example.ui.components.cupertinoFlatButtonElevation
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonAlertContainer
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosCardBorder
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosSearchFill
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.PriceStyleLarge
import com.example.ui.theme.PriceStyleMedium
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahNavyDark
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WareBahOrange
import com.example.ui.theme.WareBahSkyContainer
import com.example.util.formatDateShort
import com.example.util.formatRm
import com.example.util.formatTimeShort
import kotlinx.coroutines.delay

@Composable
fun CheckoutScreen(
    products: List<ProductEntity>,
    customers: List<CustomerEntity>,
    cartItems: List<CartEntry>,
    lastCompletedSale: CompletedSaleReceipt? = null,
    todaysSalesRm: Double,
    todaysSalesCount: Int,
    lowStockCount: Int,
    searchQuery: String,
    selectedCategory: ProductCategory,
    shopName: String,
    duitNowQrPath: String? = null,
    isProEnabled: Boolean,
    bottomBarClearance: Dp = 0.dp,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (ProductCategory) -> Unit,
    onAddProductToCart: (ProductEntity) -> Unit,
    onAddManualPrice: (Double, String) -> Unit,
    onIncrementCart: (String) -> Unit,
    onDecrementCart: (String) -> Unit,
    onClearCart: () -> Unit,
    onDismissLastCompletedSale: () -> Unit = {},
    onNavigateToStock: () -> Unit,
    onNavigateToAudit: () -> Unit,
    onQuickAddCustomer: (String, String, (Long) -> Unit) -> Unit,
    onCompleteSale: (PaymentMethod, Double, CustomerEntity?) -> Unit,
    onManualPriceBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalWareBahStrings.current

    var showManualKeypad by remember { mutableStateOf(false) }
    var showCartReview by remember { mutableStateOf(false) }
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showClearCartConfirm by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val gridState = rememberLazyGridState()

    // Auto-dismiss keyboard as soon as the user starts scrolling the product grid
    LaunchedEffect(gridState.isScrollInProgress) {
        if (gridState.isScrollInProgress) {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    // Auto scroll back to top when switching category pill
    LaunchedEffect(selectedCategory) {
        gridState.scrollToItem(0)
    }

    // Auto-dismiss post-sale quick receipt banner after 6 seconds
    LaunchedEffect(lastCompletedSale?.receiptCode) {
        if (lastCompletedSale != null) {
            delay(6_000L)
            onDismissLastCompletedSale()
        }
    }

    val filteredProducts by remember(products, searchQuery, selectedCategory) {
        derivedStateOf {
            products.filter { item ->
                val matchesCat = selectedCategory == ProductCategory.ALL ||
                    item.category == selectedCategory.key
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.barcode.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }
    }

    val cartQtyByProductId by remember(cartItems) {
        derivedStateOf {
            cartItems.mapNotNull { entry ->
                entry.productId?.let { it to entry.quantity }
            }.toMap()
        }
    }

    val totalItemsCount by remember(cartItems) {
        derivedStateOf { cartItems.sumOf { it.quantity } }
    }
    val totalCartRm by remember(cartItems) {
        derivedStateOf { roundMoney(cartItems.sumOf { it.subtotalRm }) }
    }
    val cartPreviewSubtitle by remember(cartItems, strings) {
        derivedStateOf {
            when {
                cartItems.isEmpty() -> ""
                cartItems.size <= 2 -> cartItems.joinToString(", ") { it.name }
                else -> {
                    val topTwo = cartItems.take(2).joinToString(", ") { it.name }
                    "$topTwo ${strings.cartMoreItemsSuffix(cartItems.size - 2)}"
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(IosGroupedBackground)
    ) {
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = if (cartItems.isNotEmpty()) {
                    bottomBarClearance + 116.dp
                } else {
                    bottomBarClearance + 40.dp
                }
            )
        ) {
            // Prominent WareBah Deep Navy-to-Blue Gradient Today's Sales Hero Card (scrolls away naturally)
            item(
                key = "checkout_hero_card",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "hero"
            ) {
                TodaysSalesHeroCard(
                    todaysSalesRm = todaysSalesRm,
                    todaysSalesCount = todaysSalesCount,
                    lowStockCount = lowStockCount,
                    isPro = isProEnabled,
                    isCompact = cartItems.isNotEmpty(),
                    onTapSales = onNavigateToAudit,
                    onTapLowStock = onNavigateToStock
                )
            }

            // iOS Soft-Filled Search Bar + Manual Price Pill Button
            item(
                key = "checkout_search_row",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "search_bar"
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CupertinoSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchChange,
                        placeholder = strings.searchProductsHint,
                        inputTestTag = "checkout_search_input",
                        modifier = Modifier.weight(1f)
                    )

                    Surface(
                        onClick = { showManualKeypad = true },
                        modifier = Modifier
                            .height(48.dp)
                            .onGloballyPositioned { coords ->
                                onManualPriceBoundsChanged(coords.boundsInRoot())
                            }
                            .testTag("checkout_manual_price_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = WareBahSkyContainer,
                        border = BorderStroke(0.5.dp, WareBahOceanBlue.copy(alpha = 0.25f)),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = stringResource(R.string.cd_manual_price),
                                tint = WareBahNavy,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.manualPrice,
                                style = MaterialTheme.typography.labelMedium,
                                color = WareBahNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Cupertino Category Pills (Solid Deep Navy Selected, Crisp White Unselected)
            item(
                key = "checkout_category_pills",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "category_pills"
            ) {
                CupertinoCategoryPillRow(
                    items = ProductCategory.entries,
                    selectedItem = selectedCategory,
                    onSelect = onSelectCategory,
                    labelProvider = { strings.categoryLabel(it) },
                    keyProvider = { it.key },
                    testTagPrefix = "checkout_category_pill"
                )
            }

            // Quick-Tap Category-Coded Product Grid or Empty State
            if (filteredProducts.isEmpty()) {
                item(
                    key = "checkout_empty_state",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "empty_state"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp, horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.noProductsFound,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.noProductsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredProducts,
                    key = { it.id },
                    contentType = { "product_tile" }
                ) { product ->
                    val qtyInCart = cartQtyByProductId[product.id] ?: 0
                    ProductGridTile(
                        product = product,
                        qtyInCart = qtyInCart,
                        onTapProduct = onAddProductToCart,
                        onDecrementCartKey = onDecrementCart
                    )
                }
            }
        }

        // Post-Sale Quick Receipt Confirmation Banner (when cart is empty and a sale just completed)
        AnimatedVisibility(
            visible = lastCompletedSale != null && cartItems.isEmpty(),
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium),
                initialOffsetY = { it }
            ) + fadeIn(animationSpec = tween(durationMillis = 180)),
            exit = slideOutVertically(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
                targetOffsetY = { it }
            ) + fadeOut(animationSpec = tween(durationMillis = 140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = bottomBarClearance + 8.dp
                )
        ) {
            lastCompletedSale?.let { receipt ->
                val isCash = receipt.paymentMethod == PaymentMethod.CASH
                val methodLabel = when (receipt.paymentMethod) {
                    PaymentMethod.CASH -> strings.methodCash
                    PaymentMethod.DUITNOW_QR -> strings.methodDuitNow
                    PaymentMethod.HUTANG -> receipt.customerName?.let { "${strings.methodHutang} • $it" }
                        ?: strings.methodHutang
                }
                WareBahCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("post_sale_receipt_banner"),
                    border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.45f)),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldCashContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldCash,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isCash) {
                                            "${strings.totalLabel}: ${formatRm(receipt.totalRm)}"
                                        } else {
                                            strings.saleCompletedBannerTitle
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldCash,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isCash) {
                                            "${strings.changeShortLabel}: ${formatRm(receipt.changeRm)}"
                                        } else {
                                            formatRm(receipt.totalRm)
                                        },
                                        style = PriceStyleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                        color = WareBahNavy,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = "#${receipt.receiptCode} • $methodLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IosSecondaryGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismissLastCompletedSale,
                                modifier = Modifier.testTag("post_sale_banner_dismiss")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = strings.cancel,
                                    tint = IosSecondaryGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val receiptText = buildString {
                                    appendLine("$shopName • #${receipt.receiptCode}")
                                    appendLine("${formatDateShort(receipt.timestamp)} • ${formatTimeShort(receipt.timestamp)}")
                                    appendLine("------------------------")
                                    receipt.items.forEach { item ->
                                        appendLine("${item.quantity}x ${item.name}  ${formatRm(item.unitPriceRm * item.quantity)}")
                                    }
                                    appendLine("------------------------")
                                    appendLine("${strings.totalLabel}: ${formatRm(receipt.totalRm)}")
                                    append(methodLabel)
                                    if (!receipt.customerName.isNullOrBlank()) append(" (${receipt.customerName})")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, receiptText)
                                }
                                context.startActivity(Intent.createChooser(intent, strings.shareReceipt))
                                onDismissLastCompletedSale()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("post_sale_banner_share_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, WareBahNavy.copy(alpha = 0.25f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                tint = WareBahNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.shareReceipt,
                                style = MaterialTheme.typography.labelLarge,
                                color = WareBahNavy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Translucent Frosted Liquid Glass Sticky Bottom Cart Bar (floats cleanly above Scan orb)
        AnimatedVisibility(
            visible = cartItems.isNotEmpty(),
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.74f,
                    stiffness = Spring.StiffnessMedium
                ),
                initialOffsetY = { it }
            ) + fadeIn(animationSpec = tween(durationMillis = 180)),
            exit = slideOutVertically(
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMedium
                ),
                targetOffsetY = { it }
            ) + fadeOut(animationSpec = tween(durationMillis = 140)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = bottomBarClearance + 8.dp
                )
        ) {
            val cartShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 10.dp,
                        shape = cartShape,
                        ambientColor = WareBahNavy.copy(alpha = 0.28f),
                        spotColor = WareBahNavy.copy(alpha = 0.26f)
                    )
                    .clip(cartShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                WareBahNavy.copy(alpha = 0.95f),
                                WareBahNavyDark.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.White.copy(alpha = 0.10f),
                            0.45f to Color.Transparent
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.30f),
                                Color.White.copy(alpha = 0.25f)
                            )
                        ),
                        shape = cartShape
                    )
                    .testTag("checkout_sticky_cart_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCartReview = true }
                        .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(
                                    width = 0.75.dp,
                                    color = Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ShoppingBasket,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = formatRm(totalCartRm),
                                    style = PriceStyleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "• ${strings.itemsInCart(totalItemsCount)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.80f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (cartPreviewSubtitle.isNotEmpty()) {
                                Text(
                                    text = cartPreviewSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("checkout_cart_preview_subtitle")
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            if (totalItemsCount > 1) {
                                showClearCartConfirm = true
                            } else {
                                onClearCart()
                            }
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("checkout_sticky_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = strings.clearCart,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Button(
                        onClick = { showCheckoutSheet = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WareBahOrange,
                            contentColor = Color.White
                        ),
                        elevation = cupertinoFlatButtonElevation(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("checkout_pay_button")
                    ) {
                        Text(
                            text = strings.payButton,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(cartItems.isEmpty()) {
        if (cartItems.isEmpty()) {
            showCartReview = false
            showCheckoutSheet = false
        }
    }

    if (showClearCartConfirm) {
        AlertDialog(
            onDismissRequest = { showClearCartConfirm = false },
            containerColor = PureWhiteCard,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = strings.clearCartConfirmTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = WareBahNavy
                )
            },
            text = {
                Text(
                    text = strings.clearCartConfirmBody(totalItemsCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(onClick = { showClearCartConfirm = false }) {
                    Text(strings.cancel, color = IosSecondaryGray)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearCartConfirm = false
                        onClearCart()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonAlert,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_clear_cart_button")
                ) {
                    Text(strings.clearCart, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showManualKeypad) {
        ManualPriceKeypadSheet(
            onDismiss = { showManualKeypad = false },
            onAddManualItem = onAddManualPrice
        )
    }

    if (showCartReview && cartItems.isNotEmpty()) {
        CartReviewSheet(
            cartItems = cartItems,
            onIncrement = onIncrementCart,
            onDecrement = onDecrementCart,
            onClear = onClearCart,
            onProceedToPay = { showCheckoutSheet = true },
            onDismiss = { showCartReview = false }
        )
    }

    if (showCheckoutSheet && cartItems.isNotEmpty()) {
        CheckoutPaymentSheet(
            totalRm = totalCartRm,
            itemCount = totalItemsCount,
            shopName = shopName,
            duitNowQrPath = duitNowQrPath,
            customers = customers,
            onQuickAddCustomer = onQuickAddCustomer,
            onCompleteSale = { method, cash, customer ->
                onCompleteSale(method, cash, customer)
                showCheckoutSheet = false
            },
            onDismiss = { showCheckoutSheet = false }
        )
    }
}

@Composable
private fun TodaysSalesHeroCard(
    todaysSalesRm: Double,
    todaysSalesCount: Int,
    lowStockCount: Int,
    isPro: Boolean,
    isCompact: Boolean = false,
    onTapSales: () -> Unit,
    onTapLowStock: () -> Unit
) {
    val strings = LocalWareBahStrings.current
    val hasLowStock = lowStockCount > 0
    val heroGradient = remember {
        Brush.linearGradient(colors = listOf(WareBahNavy, WareBahOceanBlue))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("home_todays_glance_strip"),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(brush = heroGradient)
        ) {
            // Minimal geometric concentric arc line art in the top-right corner, clipped to card bounds
            Canvas(modifier = Modifier.matchParentSize()) {
                val strokeWidthPx = 1.5.dp.toPx()
                val arcCenter = Offset(x = size.width + 8.dp.toPx(), y = -10.dp.toPx())
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = 56.dp.toPx(),
                    center = arcCenter,
                    style = Stroke(width = strokeWidthPx)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.09f),
                    radius = 90.dp.toPx(),
                    center = arcCenter,
                    style = Stroke(width = strokeWidthPx)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = 124.dp.toPx(),
                    center = arcCenter,
                    style = Stroke(width = strokeWidthPx)
                )
            }

            val formattedSales = formatRm(todaysSalesRm)

            if (isCompact) {
                // Sleek 1-row glance strip when items are in the cart so more product tiles fit on screen
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onTapSales)
                            .padding(end = 8.dp)
                            .testTag("home_glance_sales_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = WareBahSkyContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.todaysGlanceSales(formattedSales),
                            style = PriceStyleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "• ${strings.salesTodayCount(todaysSalesCount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isPro) {
                        Surface(
                            onClick = onTapLowStock,
                            shape = CircleShape,
                            color = if (hasLowStock) PureWhiteCard else EmeraldCashContainer,
                            border = BorderStroke(
                                width = 0.5.dp,
                                color = if (hasLowStock) CrimsonAlertContainer else EmeraldCash.copy(alpha = 0.3f)
                            ),
                            shadowElevation = 0.dp,
                            modifier = Modifier.testTag("home_glance_low_stock_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasLowStock) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (hasLowStock) CrimsonAlert else EmeraldCash,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (hasLowStock) {
                                        strings.lowStockGlanceBadge(lowStockCount)
                                    } else {
                                        strings.stockAllGoodBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasLowStock) CrimsonAlert else EmeraldCash,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            } else {
                val salesFontSize = when {
                    formattedSales.length <= 10 -> 30.sp
                    formattedSales.length <= 13 -> 26.sp
                    else -> 22.sp
                }
                val salesLineHeight = when {
                    formattedSales.length <= 10 -> 36.sp
                    formattedSales.length <= 13 -> 32.sp
                    else -> 28.sp
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onTapSales)
                            .testTag("home_glance_sales_button"),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // 1. Top row: "Today's Total Sales" label with trend icon
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = WareBahSkyContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.todaysTotalSales,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = WareBahSkyContainer.copy(alpha = 0.94f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // 2. Middle row: Full-width sales amount (auto-scales smoothly for >10 chars)
                        Text(
                            text = formattedSales,
                            style = PriceStyleLarge.copy(
                                fontSize = salesFontSize,
                                lineHeight = salesLineHeight,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 3. Bottom row: sales count on left, Low Stock pill on right
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.salesTodayCount(todaysSalesCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 12.dp)
                                .clickable(onClick = onTapSales)
                        )

                        if (isPro) {
                            Surface(
                                onClick = onTapLowStock,
                                shape = CircleShape,
                                color = if (hasLowStock) PureWhiteCard else EmeraldCashContainer,
                                border = BorderStroke(
                                    width = 0.5.dp,
                                    color = if (hasLowStock) CrimsonAlertContainer else EmeraldCash.copy(alpha = 0.3f)
                                ),
                                shadowElevation = 0.dp,
                                modifier = Modifier.testTag("home_glance_low_stock_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hasLowStock) Icons.Filled.WarningAmber else Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = if (hasLowStock) CrimsonAlert else EmeraldCash,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (hasLowStock) {
                                            strings.lowStockGlanceBadge(lowStockCount)
                                        } else {
                                            strings.stockAllGoodBadge
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (hasLowStock) CrimsonAlert else EmeraldCash,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = if (hasLowStock) CrimsonAlert else EmeraldCash,
                                        modifier = Modifier.size(15.dp)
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
private fun ProductGridTile(
    product: ProductEntity,
    qtyInCart: Int,
    onTapProduct: (ProductEntity) -> Unit,
    onDecrementCartKey: (String) -> Unit
) {
    val strings = LocalWareBahStrings.current
    val haptic = LocalHapticFeedback.current
    val visual = remember(product.category) { categoryVisualFor(product.category) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "product_card_press_scale"
    )
    val badgeScale by animateFloatAsState(
        targetValue = if (qtyInCart > 0) 1f else 0.7f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cart_badge_scale"
    )

    val isOutOfStock = product.stockQty <= 0
    val dimmedAlpha = if (isOutOfStock) 0.55f else 1f

    val stockBg = when {
        isOutOfStock -> CrimsonAlertContainer
        product.isLowStock -> AmberWarningContainer
        else -> IosSearchFill
    }
    val stockFg = when {
        isOutOfStock -> CrimsonAlert
        product.isLowStock -> AmberWarning
        else -> IosSecondaryGray
    }

    Surface(
        onClick = {
            if (!isOutOfStock) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onTapProduct(product)
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .scale(cardScale)
            .testTag("product_tile_${product.id}"),
        shape = RoundedCornerShape(18.dp),
        color = PureWhiteCard,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = if (qtyInCart > 0) 1.5.dp else 1.dp,
            color = if (qtyInCart > 0) WareBahOceanBlue else IosCardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .alpha(dimmedAlpha)
                        .clip(RoundedCornerShape(10.dp))
                        .background(visual.bgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.fgColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                if (qtyInCart > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDecrementCartKey("prod_${product.id}")
                            },
                            shape = CircleShape,
                            color = IosSearchFill,
                            border = BorderStroke(0.5.dp, IosCardBorder),
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("product_tile_decrement_${product.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = WareBahNavy,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .scale(badgeScale)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(WareBahOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$qtyInCart",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Surface(
                        color = stockBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isOutOfStock) {
                                strings.outOfStock
                            } else {
                                "${product.stockQty} ${strings.inStockShort}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = stockFg,
                            fontWeight = if (isOutOfStock) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.alpha(dimmedAlpha)
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = formatRm(product.sellingPriceRm),
                style = PriceStyleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.alpha(dimmedAlpha)
            )
        }
    }
}
