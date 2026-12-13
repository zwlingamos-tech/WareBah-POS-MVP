package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.local.ProductEntity
import com.example.ui.components.BarcodeScannerDialog
import com.example.ui.components.ProUpgradePromptSheet
import com.example.ui.components.WareBahTutorialOverlay
import com.example.ui.i18n.LocalWareBahStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.audit.AuditScreen
import com.example.ui.screens.buku555.Buku555Screen
import com.example.ui.screens.checkout.CheckoutScreen
import com.example.ui.screens.plans.SubscriptionPlanScreen
import com.example.ui.screens.stock.ProductEditorSheet
import com.example.ui.screens.stock.StockScreen
import com.example.ui.theme.BottomNavInactiveSlate
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldCash
import com.example.ui.theme.EmeraldCashContainer
import com.example.ui.theme.IosGroupedBackground
import com.example.ui.theme.IosHairlineBorder
import com.example.ui.theme.IosSecondaryGray
import com.example.ui.theme.LiquidGlassActivePillBottom
import com.example.ui.theme.LiquidGlassActivePillTop
import com.example.ui.theme.LiquidGlassBadgeFill
import com.example.ui.theme.LiquidGlassCapsuleBorder
import com.example.ui.theme.LiquidGlassCartBottom
import com.example.ui.theme.LiquidGlassCartTop
import com.example.ui.theme.LiquidGlassOrangeBottom
import com.example.ui.theme.LiquidGlassOrangeTop
import com.example.ui.theme.LiquidGlassRimBottom
import com.example.ui.theme.LiquidGlassRimMid
import com.example.ui.theme.LiquidGlassRimTop
import com.example.ui.theme.LiquidGlassTopBarBottom
import com.example.ui.theme.LiquidGlassTopBarTop
import com.example.ui.theme.LiquidGlassWhite82
import com.example.ui.theme.LiquidGlassWhite93
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.ScanLabelDarkOrange
import com.example.ui.theme.WareBahNavy
import com.example.ui.theme.WareBahOceanBlue
import com.example.ui.theme.WareBahOnOrangeContainer
import com.example.ui.theme.WareBahOrange
import com.example.ui.theme.WareBahSkyContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

object WareBahRoutes {
    const val MAIN_TABS = "main_tabs"
    const val CHECKOUT = "checkout"
    const val STOCK = "stock"
    const val BUKU_555 = "buku555"
    const val AUDIT = "audit"
    const val PLANS = "plans"
}

private data class BottomTabSpec(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WareBahApp(
    viewModel: WareBahViewModel = viewModel()
) {
    val hasShownSplash by viewModel.hasShownSplash.collectAsStateWithLifecycle()

    LaunchedEffect(hasShownSplash) {
        if (!hasShownSplash) {
            val startMs = System.currentTimeMillis()
            withTimeoutOrNull(2200L) {
                viewModel.isInitialSeedReady.first { it }
            }
            val elapsed = System.currentTimeMillis() - startMs
            val remainingHoldMs = (1800L - elapsed).coerceAtLeast(0L)
            if (remainingHoldMs > 0L) {
                delay(remainingHoldMs)
            }
            viewModel.markSplashShown()
        }
    }

    // Compose WareBahMainShell immediately underneath so Room data, product grid, and Compose
    // warm-up finish completely while hidden behind the splash overlay.
    Box(modifier = Modifier.fillMaxSize()) {
        WareBahMainShell(viewModel = viewModel)

        AnimatedVisibility(
            visible = !hasShownSplash,
            enter = EnterTransition.None,
            exit = fadeOut(animationSpec = tween(durationMillis = 450)),
            label = "warebah_splash_overlay"
        ) {
            WareBahSplashScreen()
        }
    }
}

@Composable
private fun WareBahSplashScreen() {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val logoScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splash_logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "splash_logo_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .testTag("warebah_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.warebah_logo_square),
            contentDescription = stringResource(R.string.cd_warebah_logo),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(232.dp)
                .scale(logoScale)
                .alpha(logoAlpha)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WareBahMainShell(
    viewModel: WareBahViewModel
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val lowStockProducts by viewModel.lowStockProducts.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val totalOutstandingCredit by viewModel.totalOutstandingCreditRm.collectAsStateWithLifecycle()
    val todayTransactions by viewModel.todayTransactions.collectAsStateWithLifecycle()
    val auditSummary by viewModel.auditSummary.collectAsStateWithLifecycle()
    val sevenDaySales by viewModel.sevenDaySalesPoints.collectAsStateWithLifecycle()
    val todaysLiveGlance by viewModel.todaysLiveGlance.collectAsStateWithLifecycle()
    val selectedAuditDayStartMillis by viewModel.selectedAuditDayStartMillis.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val checkoutSearch by viewModel.checkoutSearchQuery.collectAsStateWithLifecycle()
    val stockSearch by viewModel.stockSearchQuery.collectAsStateWithLifecycle()
    val selectedStockCategory by viewModel.selectedStockCategory.collectAsStateWithLifecycle()
    val isProfitUnlocked by viewModel.isProfitUnlocked.collectAsStateWithLifecycle()
    val proGatePrompt by viewModel.proGatePrompt.collectAsStateWithLifecycle()
    val outOfStockPromptProduct by viewModel.outOfStockPromptProduct.collectAsStateWithLifecycle()
    val unknownScannedBarcode by viewModel.unknownScannedBarcode.collectAsStateWithLifecycle()
    val lastCompletedSale by viewModel.lastCompletedSale.collectAsStateWithLifecycle()

    val strings = remember(settings.language) { stringsFor(settings.language) }
    var activeTabRoute by rememberSaveable { mutableStateOf(WareBahRoutes.CHECKOUT) }
    var showPlanScreen by rememberSaveable { mutableStateOf(false) }
    var showTutorial by rememberSaveable { mutableStateOf(false) }
    var tutorialStep by rememberSaveable { mutableIntStateOf(0) }
    var scanOrbBounds by remember { mutableStateOf<Rect?>(null) }
    var manualPriceBounds by remember { mutableStateOf<Rect?>(null) }
    var bukuAuditBounds by remember { mutableStateOf<Rect?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showGlobalScannerDialog by remember { mutableStateOf(false) }
    var restockEditingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var quickAddBarcode by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val tabs = listOf(
        BottomTabSpec(
            route = WareBahRoutes.CHECKOUT,
            label = strings.tabCheckout,
            selectedIcon = Icons.Filled.PointOfSale,
            unselectedIcon = Icons.Outlined.PointOfSale
        ),
        BottomTabSpec(
            route = WareBahRoutes.STOCK,
            label = strings.tabStock,
            selectedIcon = Icons.Filled.Inventory2,
            unselectedIcon = Icons.Outlined.Inventory2,
            badgeCount = lowStockProducts.size
        ),
        BottomTabSpec(
            route = WareBahRoutes.BUKU_555,
            label = strings.tabBuku555,
            selectedIcon = Icons.Filled.MenuBook,
            unselectedIcon = Icons.Outlined.MenuBook
        ),
        BottomTabSpec(
            route = WareBahRoutes.AUDIT,
            label = strings.tabAudit,
            selectedIcon = Icons.Filled.Assessment,
            unselectedIcon = Icons.Outlined.Assessment
        )
    )

    fun navigateToTab(route: String) {
        activeTabRoute = route
        showPlanScreen = false
    }

    BackHandler(enabled = showTutorial) {
        showTutorial = false
    }

    BackHandler(enabled = !showTutorial && !showPlanScreen && activeTabRoute != WareBahRoutes.CHECKOUT) {
        activeTabRoute = WareBahRoutes.CHECKOUT
    }

    CompositionLocalProvider(LocalWareBahStrings provides strings) {
        // Root Box keeps the main Scaffold permanently mounted as the base layer so
        // opening/closing the Subscription & Plan overlay never unmounts or flickers Home.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(IosGroupedBackground)
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val useNavigationRail = maxWidth >= 680.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = LiquidGlassWhite82,
                        modifier = Modifier.fillMaxHeight(),
                        header = {
                            LiquidGlassScanOrb(
                                sizeDp = 54.dp,
                                iconSizeDp = 26.dp,
                                onClick = { showGlobalScannerDialog = true },
                                modifier = Modifier
                                    .padding(top = 12.dp, bottom = 8.dp)
                                    .onGloballyPositioned { coords ->
                                        scanOrbBounds = coords.boundsInRoot()
                                    }
                                    .testTag("nav_center_scan_button")
                            )
                        }
                    ) {
                        Spacer(modifier = Modifier.size(8.dp))
                        tabs.forEach { tab ->
                            val selected = activeTabRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    TabIconWithBadge(
                                        selected = selected,
                                        tab = tab
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = WareBahOceanBlue,
                                    selectedTextColor = WareBahOceanBlue,
                                    indicatorColor = WareBahSkyContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = IosGroupedBackground,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                LiquidGlassTopBarTop,
                                                LiquidGlassTopBarBottom
                                            )
                                        )
                                    )
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    TopAppBar(
                                        title = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        if (activeTabRoute != WareBahRoutes.CHECKOUT) {
                                                            navigateToTab(WareBahRoutes.CHECKOUT)
                                                        }
                                                        tutorialStep = 0
                                                        showTutorial = true
                                                    }
                                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                                    .testTag("top_bar_logo_tutorial_trigger")
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = PureWhiteCard,
                                                    border = BorderStroke(0.8.dp, LiquidGlassRimBottom.copy(alpha = 0.45f)),
                                                    shadowElevation = 1.dp,
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.warebah_logo_launcher),
                                                        contentDescription = stringResource(R.string.cd_warebah_logo),
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(2.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                    )
                                                }
                                                Text(
                                                    text = strings.appTitle,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = WareBahNavy,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        },
                                        actions = {
                                            // Global 1-tap Owner Mode status & quick-lock pill
                                            if (isProfitUnlocked) {
                                                Surface(
                                                    onClick = { viewModel.lockOwnerProfit() },
                                                    shape = CircleShape,
                                                    color = EmeraldCashContainer,
                                                    border = BorderStroke(1.dp, EmeraldCash.copy(alpha = 0.45f)),
                                                    shadowElevation = 0.dp,
                                                    modifier = Modifier
                                                        .padding(end = 6.dp)
                                                        .testTag("top_bar_owner_mode_pill")
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.LockOpen,
                                                            contentDescription = stringResource(R.string.cd_owner_pin_lock),
                                                            tint = EmeraldCash,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Text(
                                                            text = strings.topBarOwnerPill,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = EmeraldCash,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }

                                            // Translucent Frosted Glass [EN] / [BM] / [中文] Language Pill
                                            Box(
                                                modifier = Modifier
                                                    .padding(end = 6.dp)
                                                    .shadow(
                                                        elevation = 2.dp,
                                                        shape = CircleShape,
                                                        ambientColor = WareBahNavy.copy(alpha = 0.08f),
                                                        spotColor = WareBahNavy.copy(alpha = 0.08f)
                                                    )
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color.White.copy(alpha = 0.88f),
                                                                LiquidGlassBadgeFill
                                                            )
                                                        )
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        brush = Brush.verticalGradient(
                                                            colors = listOf(
                                                                LiquidGlassRimTop,
                                                                LiquidGlassRimBottom
                                                            )
                                                        ),
                                                        shape = CircleShape
                                                    )
                                                    .clickable { viewModel.toggleLanguage() }
                                                    .testTag("top_bar_language_toggle")
                                            ) {
                                                Text(
                                                    text = settings.language.displayLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = WareBahNavy,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }

                                            // Translucent Frosted Glass [FREE] / [PRO] Plan Badge
                                            TopBarPlanPillButton(
                                                isProEnabled = settings.isProEnabled,
                                                label = if (settings.isProEnabled) "PRO" else strings.badgeFree,
                                                onClick = { showPlanScreen = true }
                                            )
                                        },
                                        colors = TopAppBarDefaults.topAppBarColors(
                                            containerColor = Color.Transparent
                                        )
                                    )
                                    // Crisp 1.dp Liquid Glass specular bottom separator
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        LiquidGlassRimBottom.copy(alpha = 0.45f),
                                                        Color.White.copy(alpha = 0.85f),
                                                        LiquidGlassRimBottom.copy(alpha = 0.45f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            if (!useNavigationRail) {
                                WareBahBottomBar(
                                    leftTabs = tabs.take(2),
                                    rightTabs = tabs.drop(2),
                                    currentRoute = activeTabRoute,
                                    scanLabel = strings.tabScan,
                                    onSelectTab = ::navigateToTab,
                                    onOpenScanner = { showGlobalScannerDialog = true },
                                    onScanOrbPositioned = { scanOrbBounds = it },
                                    onRightTabsPositioned = { bukuAuditBounds = it }
                                )
                            }
                        }
                    ) { innerPadding ->
                        val layoutDirection = LocalLayoutDirection.current
                        val floatingBottomClearance = if (!useNavigationRail) {
                            innerPadding.calculateBottomPadding()
                        } else {
                            0.dp
                        }

                        val density = LocalDensity.current
                        val tabSlideOffsetPx = remember(density) { with(density) { 12.dp.roundToPx() } }

                        // Keep bottom = 0.dp on tab container so lists scroll cleanly BEHIND the floating
                        // translucent Liquid Glass capsule, while screens pad their list contentPadding.
                        AnimatedContent(
                            targetState = activeTabRoute,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    top = innerPadding.calculateTopPadding(),
                                    start = innerPadding.calculateStartPadding(layoutDirection),
                                    end = innerPadding.calculateEndPadding(layoutDirection)
                                ),
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(durationMillis = 200)) +
                                    slideInVertically(animationSpec = tween(durationMillis = 200)) { tabSlideOffsetPx })
                                    .togetherWith(fadeOut(animationSpec = tween(durationMillis = 150)))
                            },
                            label = "warebah_tab_transition"
                        ) { tabRoute ->
                            when (tabRoute) {
                                    WareBahRoutes.CHECKOUT -> {
                                        CheckoutScreen(
                                            products = products,
                                            customers = customers,
                                            cartItems = cartItems,
                                            lastCompletedSale = lastCompletedSale,
                                            todaysSalesRm = todaysLiveGlance.totalSalesRm,
                                            todaysSalesCount = todaysLiveGlance.salesCount,
                                            lowStockCount = lowStockProducts.size,
                                            searchQuery = checkoutSearch,
                                            selectedCategory = selectedCategory,
                                            shopName = settings.shopName,
                                            duitNowQrPath = settings.duitNowQrPath,
                                            isProEnabled = settings.isProEnabled,
                                            bottomBarClearance = floatingBottomClearance,
                                            onSearchChange = viewModel::updateCheckoutSearch,
                                            onSelectCategory = viewModel::selectCategory,
                                            onAddProductToCart = viewModel::addProductToCart,
                                            onAddManualPrice = viewModel::addManualPriceToCart,
                                            onIncrementCart = viewModel::incrementCartEntry,
                                            onDecrementCart = viewModel::decrementCartEntry,
                                            onClearCart = viewModel::clearCart,
                                            onDismissLastCompletedSale = viewModel::dismissLastCompletedSale,
                                            onNavigateToStock = { navigateToTab(WareBahRoutes.STOCK) },
                                            onNavigateToAudit = { navigateToTab(WareBahRoutes.AUDIT) },
                                            onQuickAddCustomer = { name, phone, onCreated ->
                                                viewModel.addCustomer(name, phone, 0.0, onCreated)
                                            },
                                            onCompleteSale = { method, cash, customer ->
                                                viewModel.completeSale(method, cash, customer)
                                            },
                                            onManualPriceBoundsChanged = { manualPriceBounds = it }
                                        )
                                    }

                                    WareBahRoutes.STOCK -> {
                                        StockScreen(
                                            products = products,
                                            lowStockProducts = lowStockProducts,
                                            searchQuery = stockSearch,
                                            selectedCategory = selectedStockCategory,
                                            isProEnabled = settings.isProEnabled,
                                            isOwnerUnlocked = isProfitUnlocked,
                                            isCustomPin = settings.ownerPin != "1234",
                                            onVerifyOwnerPin = viewModel::verifyAndUnlockOwnerPin,
                                            onResetOwnerPin = viewModel::resetOwnerPinToDefault,
                                            bottomBarClearance = floatingBottomClearance,
                                            onSearchChange = viewModel::updateStockSearch,
                                            onSelectCategory = viewModel::selectStockCategory,
                                            onRequestPro = viewModel::requestProFeature,
                                            onSaveProduct = { product -> viewModel.saveProduct(product) },
                                            onDeleteProduct = { id -> viewModel.deleteProduct(id) },
                                            onRestockProduct = { product, qty ->
                                                viewModel.restockProduct(product, qty)
                                            }
                                        )
                                    }

                                    WareBahRoutes.BUKU_555 -> {
                                        Buku555Screen(
                                            customers = customers,
                                            totalOutstandingCreditRm = totalOutstandingCredit,
                                            shopName = settings.shopName,
                                            isProEnabled = settings.isProEnabled,
                                            bottomBarClearance = floatingBottomClearance,
                                            onRequestPro = viewModel::requestProFeature,
                                            onAddCustomer = { name, phone, opening ->
                                                viewModel.addCustomer(name, phone, opening)
                                            },
                                            onUpdateCustomer = { id, name, phone ->
                                                viewModel.updateCustomer(id, name, phone)
                                            },
                                            onDeleteCustomer = { customer ->
                                                viewModel.deleteCustomer(customer)
                                            },
                                            onRecordPayment = { customer, amount ->
                                                viewModel.recordCreditPayment(customer, amount)
                                            },
                                            observeCustomerPayments = viewModel::observeCustomerPayments
                                        )
                                    }

                                    WareBahRoutes.AUDIT -> {
                                        AuditScreen(
                                            summary = auditSummary,
                                            sevenDaySales = sevenDaySales,
                                            transactions = todayTransactions,
                                            customers = customers,
                                            selectedDayStartMillis = selectedAuditDayStartMillis,
                                            shopName = settings.shopName,
                                            duitNowQrPath = settings.duitNowQrPath,
                                            isProEnabled = settings.isProEnabled,
                                            isProfitUnlocked = isProfitUnlocked,
                                            isCustomPin = settings.ownerPin != "1234",
                                            bottomBarClearance = floatingBottomClearance,
                                            onSelectDate = viewModel::selectAuditDate,
                                            onStepDate = viewModel::stepAuditDate,
                                            onRequestPro = viewModel::requestProFeature,
                                            onVerifyOwnerPin = viewModel::verifyAndUnlockOwnerPin,
                                            onResetOwnerPin = viewModel::resetOwnerPinToDefault,
                                            onLockProfit = viewModel::lockOwnerProfit,
                                            onUpdateShopSettings = { name, pin ->
                                                viewModel.updateShopSettings(name, pin)
                                            },
                                            onUpdateDuitNowQrPath = viewModel::updateDuitNowQrPath,
                                            onChangePaymentMethod = viewModel::changeReceiptPaymentMethod,
                                            onVoidReceipt = viewModel::voidReceipt
                                        )
                                    }
                            }
                        }
                    }
                }
            }

            // Smooth Subscription & Plan overlay mounted on top of the permanently mounted Scaffold
            AnimatedVisibility(
                visible = showPlanScreen,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = tween(durationMillis = 200)),
                exit = slideOutVertically(
                    targetOffsetY = { it }
                ) + fadeOut(animationSpec = tween(durationMillis = 160)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(IosGroupedBackground)
                        // Block touches from passing through to tabs behind without consuming child scroll/tap gestures
                        .pointerInput(Unit) {}
                ) {
                    SubscriptionPlanScreen(
                        isProEnabled = settings.isProEnabled,
                        onTogglePro = { viewModel.setProEnabled(it) },
                        onBack = { showPlanScreen = false }
                    )
                }
            }

            // Lightweight 3-step on-screen tutorial overlay triggered by tapping the top-left WareBah logo
            AnimatedVisibility(
                visible = showTutorial,
                enter = fadeIn(animationSpec = tween(durationMillis = 220)),
                exit = fadeOut(animationSpec = tween(durationMillis = 180)),
                modifier = Modifier.fillMaxSize()
            ) {
                WareBahTutorialOverlay(
                    stepIndex = tutorialStep,
                    scanOrbBounds = scanOrbBounds,
                    manualPriceBounds = manualPriceBounds,
                    bukuAuditBounds = bukuAuditBounds,
                    onNext = {
                        if (tutorialStep < 2) {
                            tutorialStep += 1
                        } else {
                            showTutorial = false
                            tutorialStep = 0
                        }
                    },
                    onSkip = {
                        showTutorial = false
                        tutorialStep = 0
                    }
                )
            }
        }

        if (showGlobalScannerDialog) {
            BarcodeScannerDialog(
                allowContinuousMode = true,
                onBarcodeScanned = { code ->
                    viewModel.handleScannedBarcode(code) {
                        if (activeTabRoute != WareBahRoutes.CHECKOUT) {
                            navigateToTab(WareBahRoutes.CHECKOUT)
                        }
                    }
                },
                onSimulateScan = {
                    viewModel.simulateBarcodeScan {
                        if (activeTabRoute != WareBahRoutes.CHECKOUT) {
                            navigateToTab(WareBahRoutes.CHECKOUT)
                        }
                    }
                },
                onDismiss = { showGlobalScannerDialog = false }
            )
        }

        proGatePrompt?.let { gatedFeature ->
            ProUpgradePromptSheet(
                feature = gatedFeature,
                onDismiss = viewModel::dismissProGatePrompt,
                onActivateBetaPilot = { viewModel.setProEnabled(true) },
                onViewFullPlan = { showPlanScreen = true }
            )
        }

        outOfStockPromptProduct?.let { outProduct ->
            AlertDialog(
                onDismissRequest = viewModel::dismissOutOfStockPrompt,
                containerColor = PureWhiteCard,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = strings.outOfStockDialogTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = WareBahNavy
                    )
                },
                text = {
                    Text(
                        text = strings.outOfStockDialogMessage(outProduct.name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::dismissOutOfStockPrompt,
                        modifier = Modifier.testTag("out_of_stock_cancel_button")
                    ) {
                        Text(
                            text = strings.cancel,
                            color = IosSecondaryGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissOutOfStockPrompt()
                            restockEditingProduct = outProduct
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WareBahNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("out_of_stock_restock_button")
                    ) {
                        Text(
                            text = strings.restockActionLabel,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }

        restockEditingProduct?.let { targetProduct ->
            ProductEditorSheet(
                existingProduct = targetProduct,
                isProEnabled = settings.isProEnabled,
                isOwnerUnlocked = isProfitUnlocked,
                isCustomPin = settings.ownerPin != "1234",
                onVerifyOwnerPin = viewModel::verifyAndUnlockOwnerPin,
                onResetOwnerPin = viewModel::resetOwnerPinToDefault,
                onRequestPro = viewModel::requestProFeature,
                onSave = { updated -> viewModel.saveProduct(updated) },
                onDelete = { id -> viewModel.deleteProduct(id) },
                onDismiss = { restockEditingProduct = null }
            )
        }

        unknownScannedBarcode?.let { unknownCode ->
            AlertDialog(
                onDismissRequest = viewModel::dismissUnknownScannedBarcode,
                containerColor = PureWhiteCard,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Text(
                        text = strings.unknownBarcodeTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = WareBahNavy
                    )
                },
                text = {
                    Text(
                        text = strings.unknownBarcodeMessage(unknownCode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = viewModel::dismissUnknownScannedBarcode,
                        modifier = Modifier.testTag("unknown_barcode_cancel_button")
                    ) {
                        Text(
                            text = strings.cancel,
                            color = IosSecondaryGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dismissUnknownScannedBarcode()
                            showGlobalScannerDialog = false
                            quickAddBarcode = unknownCode
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WareBahNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("unknown_barcode_add_button")
                    ) {
                        Text(
                            text = strings.addAsNewProductButton,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }

        quickAddBarcode?.let { scannedCode ->
            ProductEditorSheet(
                existingProduct = null,
                initialBarcode = scannedCode,
                isProEnabled = settings.isProEnabled,
                isOwnerUnlocked = isProfitUnlocked,
                isCustomPin = settings.ownerPin != "1234",
                onVerifyOwnerPin = viewModel::verifyAndUnlockOwnerPin,
                onResetOwnerPin = viewModel::resetOwnerPinToDefault,
                onRequestPro = viewModel::requestProFeature,
                onSave = { newProduct -> viewModel.saveProduct(newProduct) },
                onDismiss = { quickAddBarcode = null }
            )
        }
    }
}

@Composable
private fun TopBarPlanPillButton(
    isProEnabled: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "plan_pill_press_scale"
    )

    val bgTopColor by animateColorAsState(
        targetValue = if (isProEnabled) LiquidGlassCartTop else Color(0xDEFFF6EC),
        animationSpec = tween(durationMillis = 220),
        label = "plan_pill_bg_top"
    )
    val bgBottomColor by animateColorAsState(
        targetValue = if (isProEnabled) LiquidGlassCartBottom else Color(0xC9FFE5C6),
        animationSpec = tween(durationMillis = 220),
        label = "plan_pill_bg_bottom"
    )
    val rimTopColor by animateColorAsState(
        targetValue = if (isProEnabled) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.92f),
        animationSpec = tween(durationMillis = 220),
        label = "plan_pill_rim_top"
    )
    val rimBottomColor by animateColorAsState(
        targetValue = if (isProEnabled) WareBahOrange.copy(alpha = 0.72f) else WareBahOrange.copy(alpha = 0.55f),
        animationSpec = tween(durationMillis = 220),
        label = "plan_pill_rim_bottom"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isProEnabled) Color.White else WareBahOnOrangeContainer,
        animationSpec = tween(durationMillis = 220),
        label = "plan_pill_label_color"
    )

    Box(
        modifier = Modifier
            .padding(end = 12.dp)
            .scale(pressScale)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.84f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .shadow(
                elevation = 2.dp,
                shape = CircleShape,
                ambientColor = WareBahOrange.copy(alpha = 0.16f),
                spotColor = WareBahOrange.copy(alpha = 0.16f)
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTopColor, bgBottomColor)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(rimTopColor, rimBottomColor)
                ),
                shape = CircleShape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("top_bar_plan_badge")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isProEnabled) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = WareBahOrange,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun WareBahBottomBar(
    leftTabs: List<BottomTabSpec>,
    rightTabs: List<BottomTabSpec>,
    currentRoute: String,
    scanLabel: String,
    onSelectTab: (String) -> Unit,
    onOpenScanner: () -> Unit,
    onScanOrbPositioned: (Rect) -> Unit = {},
    onRightTabsPositioned: (Rect) -> Unit = {}
) {
    // Floating 93% white frosted capsule inset 16.dp from sides & 12.dp from bottom,
    // with 33.dp top overhang so the raised 74.dp glossy orange Scan orb stands out unmistakably.
    val orbOverhang = 33.dp
    val capsuleShape = RoundedCornerShape(32.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .testTag("warebah_bottom_bar")
    ) {
        // Floating 93% White Frosted Capsule with crisp 1.dp #D8D8DF Border & Soft Drop Shadow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = orbOverhang)
                .height(64.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = capsuleShape,
                    ambientColor = WareBahNavy.copy(alpha = 0.16f),
                    spotColor = WareBahNavy.copy(alpha = 0.14f)
                )
                .clip(capsuleShape)
                .background(LiquidGlassWhite93)
                .border(
                    width = 1.dp,
                    color = LiquidGlassCapsuleBorder,
                    shape = capsuleShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leftTabs.forEach { tab ->
                    BottomNavSlot(
                        tab = tab,
                        selected = currentRoute == tab.route,
                        onClick = { onSelectTab(tab.route) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Center slot aligned directly under the raised 74.dp glossy Scan orb
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onOpenScanner
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        text = scanLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ScanLabelDarkOrange,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(2f)
                        .fillMaxHeight()
                        .onGloballyPositioned { coords ->
                            onRightTabsPositioned(coords.boundsInRoot())
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rightTabs.forEach { tab ->
                        BottomNavSlot(
                            tab = tab,
                            selected = currentRoute == tab.route,
                            onClick = { onSelectTab(tab.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Raised Center Glossy Orange Liquid Glass Orb (74.dp with 32.dp scanner icon)
        LiquidGlassScanOrb(
            sizeDp = 74.dp,
            iconSizeDp = 32.dp,
            onClick = onOpenScanner,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onGloballyPositioned { coords ->
                    onScanOrbPositioned(coords.boundsInRoot())
                }
                .testTag("nav_center_scan_button")
        )
    }
}

@Composable
private fun LiquidGlassScanOrb(
    sizeDp: androidx.compose.ui.unit.Dp,
    iconSizeDp: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scan_orb_press_scale"
    )

    Box(
        modifier = modifier.scale(pressScale),
        contentAlignment = Alignment.Center
    ) {
        // Soft orange ambient glow halo beneath the orb
        Box(
            modifier = Modifier
                .size(sizeDp + 10.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WareBahOrange.copy(alpha = 0.34f),
                            WareBahOrange.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(sizeDp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = WareBahOrange.copy(alpha = 0.55f),
                    spotColor = WareBahOrange.copy(alpha = 0.65f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LiquidGlassOrangeTop,
                            WareBahOrange,
                            LiquidGlassOrangeBottom
                        )
                    )
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .border(
                    width = 3.dp,
                    color = Color.White.copy(alpha = 0.78f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            // Subtle curved white top Liquid Glass specular reflection + inner bottom bounce
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.50f),
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        startY = h * 0.05f,
                        endY = h * 0.48f
                    ),
                    topLeft = Offset(w * 0.15f, h * 0.06f),
                    size = Size(w * 0.70f, h * 0.40f)
                )
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f)
                        )
                    ),
                    radius = (minOf(w, h) / 2f) - 4.dp.toPx(),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            Icon(
                imageVector = Icons.Filled.QrCodeScanner,
                contentDescription = stringResource(R.string.cd_scan_barcode),
                tint = Color.White,
                modifier = Modifier.size(iconSizeDp)
            )
        }
    }
}

@Composable
private fun BottomNavSlot(
    tab: BottomTabSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = 0.65f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_tab_press_scale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) WareBahNavy else BottomNavInactiveSlate,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bottom_nav_tint"
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.80f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_tab_pill_alpha"
    )
    val pillScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = 0.68f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_tab_pill_scale"
    )
    val pillShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .minimumInteractiveComponentSize()
            .padding(horizontal = 3.dp, vertical = 5.dp)
            .scale(pressScale)
            .clip(pillShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .testTag("nav_tab_${tab.route}"),
        contentAlignment = Alignment.Center
    ) {
        // Smoothly animated tinted glass pill indicator behind icon & label
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = pillAlpha
                    scaleX = pillScale
                    scaleY = pillScale
                }
                .clip(pillShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LiquidGlassActivePillTop,
                            LiquidGlassActivePillBottom
                        )
                    )
                )
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.92f),
                            WareBahOceanBlue.copy(alpha = 0.24f)
                        )
                    ),
                    shape = pillShape
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
        ) {
            TabIconWithBadge(
                selected = selected,
                tab = tab,
                tint = contentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    selected: Boolean,
    tab: BottomTabSpec,
    tint: Color = LocalContentColor.current
) {
    if (tab.badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = CrimsonAlert, contentColor = Color.White) {
                    Text("${tab.badgeCount}")
                }
            }
        ) {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
