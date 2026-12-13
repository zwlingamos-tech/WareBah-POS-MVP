package com.example.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.ProductCategory
import com.example.data.preferences.AppLanguage

@Immutable
interface WareBahStrings {
    // Navigation & Top Bar
    val appTitle: String
    val tabCheckout: String
    val tabStock: String
    val tabScan: String
    val tabBuku555: String
    val tabAudit: String
    val badgeFree: String
    val badgePro: String

    // Categories
    val catAll: String
    val catDrinks: String
    val catPantry: String
    val catFreshDairy: String
    val catSnacks: String
    val catHousehold: String

    // Checkout Screen
    val scanBarcode: String
    val simulateScan: String
    val manualPrice: String
    val searchProductsHint: String
    val todaysGlanceSales: (String) -> String
    val salesTodayCount: (Int) -> String
    val lowStockGlanceBadge: (Int) -> String
    val stockAllGoodBadge: String
    val noProductsFound: String
    val noProductsHint: String
    val noStockMatchHint: String
    val inStockShort: String
    val lowStockShort: String
    val outOfStock: String
    val itemsInCart: (Int) -> String
    val payButton: String
    val cartTitle: String
    val clearCart: String
    val totalLabel: String
    val manualPriceTitle: String
    val looseItemDefaultName: String
    val itemLabelOptional: String
    val addToCart: String
    val cancel: String
    val save: String
    val confirm: String

    // Checkout Payment Sheet
    val checkoutTitle: String
    val methodCash: String
    val methodDuitNow: String
    val methodHutang: String
    val cashTendered: String
    val exactCash: String
    val changeDue: String
    val insufficientCash: String
    val completeCashSale: String
    val duitNowBannerTitle: String
    val duitNowHeader: String
    val duitNowSubtext: String
    val confirmDuitNowReceived: String
    val selectBuku555Customer: String
    val currentBalance: String
    val newBalanceAfterSale: String
    val addToBuku555: String
    val quickAddCustomer: String
    val saleSuccessToast: (String, String) -> String
    val scannedAddedToast: (String) -> String
    val barcodeNotFoundToast: (String) -> String
    val outOfStockDialogTitle: String
    val outOfStockDialogMessage: (String) -> String
    val restockActionLabel: String
    val maxStockReachedToast: String
    val saleCompletedBannerTitle: String
    val changeShortLabel: String
    val cartMoreItemsSuffix: (Int) -> String
    val clearCartConfirmTitle: String
    val clearCartConfirmBody: (Int) -> String

    // Camera Scanner
    val scannerTitle: String
    val scannerHint: String
    val cameraPermissionTitle: String
    val cameraPermissionBody: String
    val grantCameraPermission: String
    val useSimulateScanInstead: String
    val cameraUnavailableError: String
    val scannerContinuousMode: String
    val scannerTorchOn: String
    val scannerTorchOff: String
    val scannerScannedCount: (Int) -> String
    val scannerDoneButton: String
    val unknownBarcodeTitle: String
    val unknownBarcodeMessage: (String) -> String
    val addAsNewProductButton: String
    val duitNowQrSectionTitle: String
    val duitNowQrUploadButton: String
    val duitNowQrChangeButton: String
    val duitNowQrRemoveButton: String
    val duitNowQrUploadedLabel: String
    val duitNowQrNotSetLabel: String

    // Stock Screen
    val lowStockAlertsTitle: String
    val lowStockLockedSubtitle: (Int) -> String
    val unlockProAlerts: String
    val restockButton: String
    val searchStockHint: String
    val addItemButton: String
    val addProductTitle: String
    val editProductTitle: String
    val productNameLabel: String
    val barcodeLabel: String
    val scanFieldButton: String
    val categoryLabel: String
    val sellingPriceLabel: String
    val costPriceLabel: String
    val stockQtyLabel: String
    val lowStockThresholdLabel: String
    val editorBasicInfoSection: String
    val editorPricingSection: String
    val editorStockAlertsSection: String
    val profitUnitLabel: (String) -> String
    val ownerPinShortcutLabel: String
    val setCostBadge: String
    val setCostPillWithCount: (Int) -> String
    val lockShortLabel: String
    val expiryAlertTitle: String
    val expiryAlertSubtitle: String
    val expiryDateLabelHint: String
    val selectExpiryDatePlaceholder: String
    val datePickerClear: String
    val datePickerConfirmOk: String
    val cartonConverterTitle: String
    val cartonConverterSubtitle: String
    val cartonsCountLabel: String
    val unitsPerCartonLabel: String
    val addLooseUnitsButton: (Int) -> String
    val quickRestockTitle: String
    val looseUnitsLabel: String
    val restockSuccessToast: (Int, String) -> String
    val productSavedToast: (String) -> String
    val deleteProduct: String
    val deleteProductButton: String
    val deleteProductConfirmTitle: (String) -> String
    val deleteProductConfirmBody: String

    // Buku 555 Screen
    val totalOutstandingCredit: String
    val activeAccountsCount: (Int) -> String
    val lastPurchaseLabel: String
    val recordPayment: String
    val whatsappRemind: String
    val remindShort: String
    val addCustomer: String
    val addCustomerTitle: String
    val editCustomerTitle: String
    val saveChanges: String
    val removeCustomer: String
    val removeCustomerConfirmTitle: String
    val removeCustomerBalanceWarning: (String, String) -> String
    val removeCustomerZeroConfirm: (String) -> String
    val confirmRemove: String
    val customerUpdatedToast: (String) -> String
    val customerRemovedToast: (String) -> String
    val customerNameLabel: String
    val phoneNumberLabel: String
    val openingBalanceOptional: String
    val recordPaymentTitle: String
    val paymentAmountLabel: String
    val fullBalanceChip: String
    val paymentRecordedToast: (String, String) -> String
    val customerAddedToast: (String) -> String
    val settledBadge: String
    val whatsappFallbackToast: String
    val sendReminderChooserTitle: String
    val whatsappReminderMessage: (String, String, String) -> String
    val searchCustomersHint: String
    val bukuFilterAll: String
    val bukuFilterOwes: String
    val bukuFilterSettled: String
    val noCustomersYetTitle: String
    val noCustomersYetHint: String
    val noMatchingCustomersTitle: String
    val noMatchingCustomersHint: String
    val repaymentHistoryTitle: String
    val noRepaymentsYet: String

    // Audit Screen
    val todaysTotalSales: String
    val transactionsCount: (Int) -> String
    val cashCollected: String
    val duitNowCollected: String
    val newHutangCredit: String
    val topBarOwnerPill: String
    val staffModeTitle: String
    val staffModeSubtitle: String
    val ownerModeActiveTitle: String
    val ownerPinLockTitle: String
    val ownerPinLockedSubtitle: String
    val ownerPinUnlockedSubtitle: String
    val ownerModeUnlockedFreeSubtitle: String
    val profitReportProGateTitle: String
    val unlockOwnerModeButton: String
    val lockToStaffModeButton: String
    val unlockProfit: String
    val lockProfit: String
    val estimatedProfit: String
    val totalCostGoods: String
    val profitMargin: String
    val auditExcludesNoCostNote: (Int) -> String
    val enterOwnerPinTitle: String
    val defaultPinHint: String
    val wrongPinError: String
    val forgotPinAction: String
    val resetPinDialogTitle: String
    val resetPinDialogBody: String
    val resetPinConfirmButton: String
    val pinResetSuccessToast: String
    val todaysReceiptsTitle: String
    val noReceiptsYet: String
    val receiptDetailTitle: String
    val shareReceipt: String
    val itemsCountShort: (Int) -> String
    val ownerActionsTitle: String
    val ownerActionsSubtitle: String
    val changePaymentMethod: String
    val voidReceipt: String
    val voidedBadge: String
    val voidedReceiptInfo: String
    val changePaymentSheetTitle: String
    val savePaymentMethod: String
    val paymentMethodUpdatedToast: (String, String) -> String
    val voidReceiptSheetTitle: String
    val voidReceiptWarning: String
    val selectVoidReasonLabel: String
    val voidReasons: List<String>
    val confirmVoidReceipt: String
    val receiptVoidedToast: (String) -> String
    val pinRequiredForOwnerAction: String
    val todayWord: String
    val yesterdayWord: String
    val salesForDateTitle: (String) -> String
    val receiptsForDateTitle: (String) -> String
    val transactionsForDateCount: (Int) -> String
    val noReceiptsForDate: String
    val showAllItems: (Int) -> String
    val showLessItems: String
    val addUnitsToStockButton: (Int) -> String
    val proFeatureAuditHistoryDesc: String
    val sevenDaySalesTitle: String
    val shortWeekdays: List<String>
    val shopSettingsTitle: String
    val shopNameLabel: String
    val changeOwnerPinSection: String
    val newOwnerPinLabel: String
    val confirmOwnerPinLabel: String
    val pinMismatchError: String
    val pinLengthError: String
    val shopSettingsSavedToast: String

    // Subscription & Plan Screen
    val planScreenTitle: String
    val planHeroHeadline: String
    val planHeroSubhead: String
    val betaPilotCardTitle: String
    val betaPilotCardSubtitle: String
    val betaPilotActiveLabel: String
    val betaPilotInactiveLabel: String
    val freeTierTitle: String
    val freeTierPrice: String
    val proTierTitle: String
    val proTierPrice: String
    val proTierNote: String
    val currentPlanBadge: String
    val proFeatureSheetTitle: String
    val proFeatureSheetSubtitle: String
    val activateBetaNow: String
    val viewPlanDetails: String
    val proUnlockedToast: String
    val switchedToFreeToast: String
    val proFeatureLowStockDesc: String
    val proFeatureWhatsAppDesc: String
    val proFeatureCartonDesc: String
    val proFeatureExpiryDesc: String
    val proFeatureAuditPinDesc: String
    val freeFeatureScanner: String
    val freeFeatureManualPrice: String
    val freeFeatureOfflineStock: String
    val freeFeatureSalesSummary: String

    // 3-Step On-Screen Tutorial Overlay
    val tutorialStep1Title: String
    val tutorialStep1Body: String
    val tutorialStep2Title: String
    val tutorialStep2Body: String
    val tutorialStep3Title: String
    val tutorialStep3Body: String
    val tutorialSkip: String
    val tutorialNext: String
    val tutorialDone: String

    fun categoryLabel(category: ProductCategory): String = when (category) {
        ProductCategory.ALL -> catAll
        ProductCategory.DRINKS -> catDrinks
        ProductCategory.PANTRY -> catPantry
        ProductCategory.FRESH_DAIRY -> catFreshDairy
        ProductCategory.SNACKS -> catSnacks
        ProductCategory.HOUSEHOLD -> catHousehold
    }
}

object EnglishStrings : WareBahStrings {
    override val appTitle = "WareBah"
    override val tabCheckout = "Home"
    override val tabStock = "Stock"
    override val tabScan = "Scan"
    override val tabBuku555 = "Buku 555"
    override val tabAudit = "Audit"
    override val badgeFree = "FREE"
    override val badgePro = "PRO — RM39/mo"

    override val catAll = "All"
    override val catDrinks = "Drinks"
    override val catPantry = "Pantry"
    override val catFreshDairy = "Fresh & Dairy"
    override val catSnacks = "Snacks"
    override val catHousehold = "Household"

    override val scanBarcode = "Scan Barcode"
    override val simulateScan = "Simulate Scan"
    override val manualPrice = "Manual Price"
    override val searchProductsHint = "Search item..."
    override val todaysGlanceSales: (String) -> String = { rm -> "Today: $rm" }
    override val salesTodayCount: (Int) -> String = { n -> if (n == 1) "1 sale today" else "$n sales today" }
    override val lowStockGlanceBadge: (Int) -> String = { n -> "$n Low Stock" }
    override val stockAllGoodBadge = "Stock OK"
    override val noProductsFound = "No matching products"
    override val noProductsHint = "Try another keyword or tap Manual Price for loose items."
    override val noStockMatchHint = "Try another search keyword or switch category filter."
    override val inStockShort = "left"
    override val lowStockShort = "Low"
    override val outOfStock = "Out"
    override val itemsInCart: (Int) -> String = { n -> if (n == 1) "1 item" else "$n items" }
    override val payButton = "Pay"
    override val cartTitle = "Current Basket"
    override val clearCart = "Clear"
    override val totalLabel = "Total"
    override val manualPriceTitle = "Manual Price Keypad"
    override val looseItemDefaultName = "Loose Item"
    override val itemLabelOptional = "Item name (optional)"
    override val addToCart = "Add to Cart"
    override val cancel = "Cancel"
    override val save = "Save"
    override val confirm = "Confirm"

    override val checkoutTitle = "Complete Sale"
    override val methodCash = "Cash"
    override val methodDuitNow = "DuitNow QR"
    override val methodHutang = "Hutang"
    override val cashTendered = "Cash Received"
    override val exactCash = "Exact"
    override val changeDue = "Customer Change (Baki)"
    override val insufficientCash = "Cash received is less than total"
    override val completeCashSale = "Complete Cash Sale"
    override val duitNowBannerTitle = "DuitNow QR  •  Malaysia National QR"
    override val duitNowHeader = "Scan with any DuitNow Banking / eWallet App"
    override val duitNowSubtext = "Show this QR to customer and confirm once payment arrives."
    override val confirmDuitNowReceived = "Confirm Payment Received"
    override val selectBuku555Customer = "Select Buku 555 Customer"
    override val currentBalance = "Current"
    override val newBalanceAfterSale = "New balance"
    override val addToBuku555 = "Add to Buku 555"
    override val quickAddCustomer = "+ New Customer"
    override val saleSuccessToast: (String, String) -> String = { code, total -> "Sale $code completed ($total)" }
    override val scannedAddedToast: (String) -> String = { name -> "Scanned & added: $name" }
    override val barcodeNotFoundToast: (String) -> String = { code -> "Barcode $code not found in stock" }
    override val outOfStockDialogTitle = "Out of Stock"
    override val outOfStockDialogMessage: (String) -> String = { name -> "$name has 0 stock left. Restock now?" }
    override val restockActionLabel = "Restock"
    override val maxStockReachedToast = "Max stock reached"
    override val saleCompletedBannerTitle = "Sale Completed"
    override val changeShortLabel = "Change"
    override val cartMoreItemsSuffix: (Int) -> String = { n -> "+$n more" }
    override val clearCartConfirmTitle = "Clear Basket?"
    override val clearCartConfirmBody: (Int) -> String = { n -> "Remove all $n items from the current basket?" }

    override val scannerTitle = "Scan Product Barcode"
    override val scannerHint = "Point camera at the EAN / product barcode"
    override val cameraPermissionTitle = "Camera Access Needed"
    override val cameraPermissionBody = "Allow camera permission to scan item barcodes, or use Simulate Scan for quick testing."
    override val grantCameraPermission = "Allow Camera"
    override val useSimulateScanInstead = "Simulate Scan Now"
    override val cameraUnavailableError = "Camera unavailable on this device. Use Simulate Scan below."
    override val scannerContinuousMode = "Multi-Scan"
    override val scannerTorchOn = "Flash On"
    override val scannerTorchOff = "Flash"
    override val scannerScannedCount: (Int) -> String = { n -> if (n == 1) "1 scanned" else "$n scanned" }
    override val scannerDoneButton = "Done"
    override val unknownBarcodeTitle = "Barcode Not Found"
    override val unknownBarcodeMessage: (String) -> String = { code -> "Barcode $code is not in your stock yet. Add it as a new product?" }
    override val addAsNewProductButton = "Add as New Product"
    override val duitNowQrSectionTitle = "Shop DuitNow QR Image"
    override val duitNowQrUploadButton = "Upload QR Photo"
    override val duitNowQrChangeButton = "Change QR"
    override val duitNowQrRemoveButton = "Remove"
    override val duitNowQrUploadedLabel = "Custom shop QR active"
    override val duitNowQrNotSetLabel = "No QR photo uploaded (using placeholder)"

    override val lowStockAlertsTitle = "Low Stock Alerts"
    override val lowStockLockedSubtitle: (Int) -> String = { count -> "$count items are at or below minimum stock. Unlock Pro for instant 1-tap restock alerts." }
    override val unlockProAlerts = "Unlock Pro"
    override val restockButton = "+ Restock"
    override val searchStockHint = "Search inventory..."
    override val addItemButton = "Add Item"
    override val addProductTitle = "Add Product"
    override val editProductTitle = "Edit Product"
    override val productNameLabel = "Product Name"
    override val barcodeLabel = "Barcode (EAN-13)"
    override val scanFieldButton = "Scan"
    override val categoryLabel = "Category"
    override val sellingPriceLabel = "Selling Price (RM)"
    override val costPriceLabel = "Cost Price (RM)"
    override val stockQtyLabel = "Current Stock"
    override val lowStockThresholdLabel = "Alert At"
    override val editorBasicInfoSection = "Basic Info"
    override val editorPricingSection = "Pricing"
    override val editorStockAlertsSection = "Stock & Alerts"
    override val profitUnitLabel: (String) -> String = { rm -> "Profit: $rm" }
    override val ownerPinShortcutLabel = "Owner PIN"
    override val setCostBadge = "Set Cost"
    override val setCostPillWithCount: (Int) -> String = { count -> "Set Cost ($count)" }
    override val lockShortLabel = "Lock"
    override val expiryAlertTitle = "Expiry Date Alert"
    override val expiryAlertSubtitle = "Track freshness for bread, milk & dairy"
    override val expiryDateLabelHint = "e.g. 15 Dec 2026 or 3 days left"
    override val selectExpiryDatePlaceholder = "Select expiry date"
    override val datePickerClear = "Clear"
    override val datePickerConfirmOk = "OK"
    override val cartonConverterTitle = "Carton-to-Loose Restock"
    override val cartonConverterSubtitle = "Convert bulk supplier cartons into loose shop units"
    override val cartonsCountLabel = "Cartons"
    override val unitsPerCartonLabel = "Units / Carton"
    override val addLooseUnitsButton: (Int) -> String = { units -> "+$units Loose Units" }
    override val quickRestockTitle = "Quick Restock"
    override val looseUnitsLabel = "Add Loose Units"
    override val restockSuccessToast: (Int, String) -> String = { qty, name -> "Added +$qty units to $name" }
    override val productSavedToast: (String) -> String = { name -> "Saved $name" }
    override val deleteProduct = "Delete"
    override val deleteProductButton = "Delete Product"
    override val deleteProductConfirmTitle: (String) -> String = { name -> "Delete $name?" }
    override val deleteProductConfirmBody = "This item will be permanently removed from your store inventory."

    override val totalOutstandingCredit = "Total Outstanding Credit"
    override val activeAccountsCount: (Int) -> String = { n -> "$n regular customers in Buku 555" }
    override val lastPurchaseLabel = "Last purchase"
    override val recordPayment = "Record Payment"
    override val whatsappRemind = "WhatsApp Remind"
    override val remindShort = "Remind"
    override val addCustomer = "Add Customer"
    override val addCustomerTitle = "New Buku 555 Customer"
    override val editCustomerTitle = "Edit Customer"
    override val saveChanges = "Save Changes"
    override val removeCustomer = "Remove Customer"
    override val removeCustomerConfirmTitle = "Remove Customer?"
    override val removeCustomerBalanceWarning: (String, String) -> String = { name, balance ->
        "$name still has an unpaid balance of $balance. Removing them will delete their Buku 555 record and reduce Total Outstanding Credit."
    }
    override val removeCustomerZeroConfirm: (String) -> String = { name -> "Remove $name from Buku 555? This cannot be undone." }
    override val confirmRemove = "Remove"
    override val customerUpdatedToast: (String) -> String = { name -> "Updated $name" }
    override val customerRemovedToast: (String) -> String = { name -> "Removed $name" }
    override val customerNameLabel = "Customer Name"
    override val phoneNumberLabel = "Malaysian Phone Number"
    override val openingBalanceOptional = "Opening Balance RM (optional)"
    override val recordPaymentTitle = "Record Cash Repayment"
    override val paymentAmountLabel = "Amount Paid (RM)"
    override val fullBalanceChip = "Full Balance"
    override val paymentRecordedToast: (String, String) -> String = { amount, name -> "Recorded $amount payment from $name" }
    override val customerAddedToast: (String) -> String = { name -> "Added $name to Buku 555" }
    override val settledBadge = "Settled"
    override val whatsappFallbackToast = "Opening share sheet (WhatsApp app not installed on device)"
    override val sendReminderChooserTitle = "Send Reminder"
    override val whatsappReminderMessage: (String, String, String) -> String = { name, formattedAmt, shopName ->
        "Hi $name, friendly reminder from $shopName regarding your Buku 555 balance of RM$formattedAmt. Terima kasih!"
    }
    override val searchCustomersHint = "Search customer or phone..."
    override val bukuFilterAll = "All"
    override val bukuFilterOwes = "Owes Money"
    override val bukuFilterSettled = "Settled"
    override val noCustomersYetTitle = "No Buku 555 customers yet"
    override val noCustomersYetHint = "Tap + Add Customer above to start tracking credit accounts."
    override val noMatchingCustomersTitle = "No matching customers"
    override val noMatchingCustomersHint = "Try another name, phone number, or filter."
    override val repaymentHistoryTitle = "Repayment History"
    override val noRepaymentsYet = "No repayments recorded yet."

    override val todaysTotalSales = "Today's Total Sales"
    override val transactionsCount: (Int) -> String = { n -> if (n == 1) "1 transaction today" else "$n transactions today" }
    override val cashCollected = "Cash Collected"
    override val duitNowCollected = "DuitNow QR"
    override val newHutangCredit = "New Hutang"
    override val topBarOwnerPill = "Owner"
    override val staffModeTitle = "Staff Mode"
    override val staffModeSubtitle = "Cost prices & delete hidden"
    override val ownerModeActiveTitle = "Owner Mode Active"
    override val ownerPinLockTitle = "Owner PIN Lock & Profit Protection"
    override val ownerPinLockedSubtitle = "Profit & cost margins hidden from counter staff"
    override val ownerPinUnlockedSubtitle = "Showing owner-only estimated profit & margins"
    override val ownerModeUnlockedFreeSubtitle = "Cost prices & product deletion unlocked"
    override val profitReportProGateTitle = "Daily Profit & Margin Report"
    override val unlockOwnerModeButton = "Unlock Owner Mode"
    override val lockToStaffModeButton = "Lock to Staff Mode"
    override val unlockProfit = "Unlock PIN"
    override val lockProfit = "Lock Now"
    override val estimatedProfit = "Est. Daily Profit"
    override val totalCostGoods = "Est. Cost (COGS)"
    override val profitMargin = "Gross Margin"
    override val auditExcludesNoCostNote: (Int) -> String = { count ->
        if (count == 1) "Excludes 1 item without cost" else "Excludes $count items without cost"
    }
    override val enterOwnerPinTitle = "Enter Owner PIN"
    override val defaultPinHint = "Default demo PIN: 1234"
    override val wrongPinError = "Incorrect PIN. Please try again."
    override val forgotPinAction = "Forgot PIN?"
    override val resetPinDialogTitle = "Reset Owner PIN?"
    override val resetPinDialogBody = "Reset Owner PIN back to default (1234)? Your sales and stock data will not be affected."
    override val resetPinConfirmButton = "Reset PIN"
    override val pinResetSuccessToast = "Owner PIN reset to default (1234)"
    override val todaysReceiptsTitle = "Today's Completed Receipts"
    override val noReceiptsYet = "No sales recorded yet today."
    override val receiptDetailTitle = "Receipt Details"
    override val shareReceipt = "Share Receipt"
    override val itemsCountShort: (Int) -> String = { n -> if (n == 1) "1 item" else "$n items" }
    override val ownerActionsTitle = "Owner Actions"
    override val ownerActionsSubtitle = "Protected by Owner PIN"
    override val changePaymentMethod = "Change Payment Method"
    override val voidReceipt = "Void Receipt"
    override val voidedBadge = "VOIDED"
    override val voidedReceiptInfo = "Voided • Stock restored & excluded from daily sales"
    override val changePaymentSheetTitle = "Change Payment Method"
    override val savePaymentMethod = "Update Payment Method"
    override val paymentMethodUpdatedToast: (String, String) -> String = { code, method -> "Receipt #$code updated to $method" }
    override val voidReceiptSheetTitle = "Void Receipt"
    override val voidReceiptWarning = "This keeps the receipt marked VOIDED, restores sold quantities to Stock, reverses any Buku 555 Hutang, and excludes it from today's sales & profit."
    override val selectVoidReasonLabel = "Select Void Reason"
    override val voidReasons = listOf("Cashier Error", "Customer Return", "Duplicate Scan", "Wrong Item")
    override val confirmVoidReceipt = "Confirm Void Receipt"
    override val receiptVoidedToast: (String) -> String = { code -> "Receipt #$code voided & stock restored" }
    override val pinRequiredForOwnerAction = "Enter Owner PIN to authorize receipt correction"
    override val todayWord = "Today"
    override val yesterdayWord = "Yesterday"
    override val salesForDateTitle: (String) -> String = { date -> "Total Sales — $date" }
    override val receiptsForDateTitle: (String) -> String = { date -> "Completed Receipts — $date" }
    override val transactionsForDateCount: (Int) -> String = { n -> if (n == 1) "1 transaction" else "$n transactions" }
    override val noReceiptsForDate = "No completed receipts on this date."
    override val showAllItems: (Int) -> String = { n -> "Show all ($n)" }
    override val showLessItems = "Show less"
    override val addUnitsToStockButton: (Int) -> String = { units -> "+ Add $units to Stock" }
    override val proFeatureAuditHistoryDesc = "Browse past daily sales, profit & receipt history via calendar"
    override val sevenDaySalesTitle = "7-Day Sales"
    override val shortWeekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    override val shopSettingsTitle = "Shop Settings"
    override val shopNameLabel = "Shop Name"
    override val changeOwnerPinSection = "Change 4-Digit Owner PIN (Optional)"
    override val newOwnerPinLabel = "New 4-Digit PIN"
    override val confirmOwnerPinLabel = "Confirm New PIN"
    override val pinMismatchError = "PINs do not match"
    override val pinLengthError = "Enter 4 digits"
    override val shopSettingsSavedToast = "Shop settings saved"

    override val planScreenTitle = "Subscription & Plan"
    override val planHeroHeadline = "Built for Malaysian Kedai Runcit"
    override val planHeroSubhead = "Simple flat rate per outlet for 1–5 counter staff. Zero hardware required."
    override val betaPilotCardTitle = "14-Day Free Beta Pilot"
    override val betaPilotCardSubtitle = "Toggle Pro features on or off anytime during store demos — no credit card required."
    override val betaPilotActiveLabel = "Beta Pilot Active (Pro Unlocked)"
    override val betaPilotInactiveLabel = "Activate 14-Day Free Beta Pilot (Unlock Pro)"
    override val freeTierTitle = "Free Tier"
    override val freeTierPrice = "RM 0 / month"
    override val proTierTitle = "WareBah Pro"
    override val proTierPrice = "RM 39 / outlet / month"
    override val proTierNote = "Flat rate for 1–5 staff • Offline ready"
    override val currentPlanBadge = "CURRENT PLAN"
    override val proFeatureSheetTitle = "Unlock with WareBah Pro"
    override val proFeatureSheetSubtitle = "Try all Pro tools free with the 1-tap 14-Day Beta Pilot — switch back anytime."
    override val activateBetaNow = "Activate 14-Day Free Beta Pilot"
    override val viewPlanDetails = "Compare Free vs Pro"
    override val proUnlockedToast = "WareBah Pro Beta Pilot activated!"
    override val switchedToFreeToast = "Switched to WareBah Free Tier"
    override val proFeatureLowStockDesc = "Automated Low-Stock Alerts & 1-tap restocking"
    override val proFeatureWhatsAppDesc = "1-tap Digital Buku 555 WhatsApp debt reminders"
    override val proFeatureCartonDesc = "Carton-to-Loose supplier restock converter"
    override val proFeatureExpiryDesc = "Expiry Date alerts for fresh bread & dairy"
    override val proFeatureAuditPinDesc = "Owner PIN Lock to hide profit & cost margins from staff"
    override val freeFeatureScanner = "Camera Barcode Checkout + Simulate Scan"
    override val freeFeatureManualPrice = "Manual Price Calculator Keypad"
    override val freeFeatureOfflineStock = "Basic Offline Stock List"
    override val freeFeatureSalesSummary = "Today's Sales Summary & Receipts"

    override val tutorialStep1Title = "Scan or Tap Items"
    override val tutorialStep1Body = "Tap any product or use Scan to add to basket."
    override val tutorialStep2Title = "No Barcode? Use Manual Price"
    override val tutorialStep2Body = "Key in prices directly for loose items."
    override val tutorialStep3Title = "Track Hutang & Daily Sales"
    override val tutorialStep3Body = "Manage customer credit in Buku 555 and check profits in Audit."
    override val tutorialSkip = "Skip"
    override val tutorialNext = "Next"
    override val tutorialDone = "Done"
}

object BahasaMalaysiaStrings : WareBahStrings {
    override val appTitle = "WareBah"
    override val tabCheckout = "Utama"
    override val tabStock = "Stok"
    override val tabScan = "Imbas"
    override val tabBuku555 = "Buku 555"
    override val tabAudit = "Audit"
    override val badgeFree = "PERCUMA"
    override val badgePro = "PRO — RM39/bln"

    override val catAll = "Semua"
    override val catDrinks = "Minuman"
    override val catPantry = "Barang Dapur"
    override val catFreshDairy = "Segar & Tenusu"
    override val catSnacks = "Snek"
    override val catHousehold = "Rumah"

    override val scanBarcode = "Imbas Kod Bar"
    override val simulateScan = "Simulasi Imbas"
    override val manualPrice = "Harga Manual"
    override val searchProductsHint = "Cari barang..."
    override val todaysGlanceSales: (String) -> String = { rm -> "Hari Ini: $rm" }
    override val salesTodayCount: (Int) -> String = { n -> "$n jualan hari ini" }
    override val lowStockGlanceBadge: (Int) -> String = { n -> "$n Stok Rendah" }
    override val stockAllGoodBadge = "Stok OK"
    override val noProductsFound = "Tiada barang dijumpai"
    override val noProductsHint = "Cuba kata kunci lain atau tekan Harga Manual untuk barang runcit."
    override val noStockMatchHint = "Cuba kata kunci lain atau tukar penapis kategori."
    override val inStockShort = "baki"
    override val lowStockShort = "Rendah"
    override val outOfStock = "Habis"
    override val itemsInCart: (Int) -> String = { n -> "$n barang" }
    override val payButton = "Bayar"
    override val cartTitle = "Bakul Semasa"
    override val clearCart = "Kosongkan"
    override val totalLabel = "Jumlah"
    override val manualPriceTitle = "Pad Harga Manual"
    override val looseItemDefaultName = "Barang Runcit"
    override val itemLabelOptional = "Nama barang (pilihan)"
    override val addToCart = "Tambah ke Bakul"
    override val cancel = "Batal"
    override val save = "Simpan"
    override val confirm = "Sahkan"

    override val checkoutTitle = "Selesaikan Jualan"
    override val methodCash = "Tunai"
    override val methodDuitNow = "DuitNow QR"
    override val methodHutang = "Hutang"
    override val cashTendered = "Tunai Diterima"
    override val exactCash = "Tepat"
    override val changeDue = "Baki Pelanggan"
    override val insufficientCash = "Tunai diterima kurang daripada jumlah"
    override val completeCashSale = "Sahkan Bayaran Tunai"
    override val duitNowBannerTitle = "DuitNow QR  •  QR Nasional Malaysia"
    override val duitNowHeader = "Imbas dengan Aplikasi Bank / eWallet DuitNow"
    override val duitNowSubtext = "Tunjukkan QR ini kepada pelanggan dan sahkan selepas bayaran masuk."
    override val confirmDuitNowReceived = "Sahkan Bayaran Diterima"
    override val selectBuku555Customer = "Pilih Pelanggan Buku 555"
    override val currentBalance = "Baki semasa"
    override val newBalanceAfterSale = "Baki baharu"
    override val addToBuku555 = "Rekod ke Buku 555"
    override val quickAddCustomer = "+ Pelanggan Baru"
    override val saleSuccessToast: (String, String) -> String = { code, total -> "Jualan $code selesai ($total)" }
    override val scannedAddedToast: (String) -> String = { name -> "Diimbas & ditambah: $name" }
    override val barcodeNotFoundToast: (String) -> String = { code -> "Kod bar $code tiada dalam stok" }
    override val outOfStockDialogTitle = "Stok Habis"
    override val outOfStockDialogMessage: (String) -> String = { name -> "Stok $name telah habis. Tambah stok sekarang?" }
    override val restockActionLabel = "Tambah Stok"
    override val maxStockReachedToast = "Had stok dicapai"
    override val saleCompletedBannerTitle = "Jualan Selesai"
    override val changeShortLabel = "Baki"
    override val cartMoreItemsSuffix: (Int) -> String = { n -> "+$n lagi" }
    override val clearCartConfirmTitle = "Kosongkan Bakul?"
    override val clearCartConfirmBody: (Int) -> String = { n -> "Buang semua $n barang daripada bakul semasa?" }

    override val scannerTitle = "Imbas Kod Bar Produk"
    override val scannerHint = "Halakan kamera ke kod bar produk"
    override val cameraPermissionTitle = "Kebenaran Kamera Diperlukan"
    override val cameraPermissionBody = "Benarkan akses kamera untuk imbas kod bar, atau guna Simulasi Imbas."
    override val grantCameraPermission = "Benarkan Kamera"
    override val useSimulateScanInstead = "Simulasi Imbas Sekarang"
    override val cameraUnavailableError = "Kamera tidak tersedia pada peranti ini. Guna Simulasi Imbas di bawah."
    override val scannerContinuousMode = "Imbas Berterusan"
    override val scannerTorchOn = "Lampu Hidup"
    override val scannerTorchOff = "Lampu"
    override val scannerScannedCount: (Int) -> String = { n -> "$n diimbas" }
    override val scannerDoneButton = "Selesai"
    override val unknownBarcodeTitle = "Kod Bar Tidak Dijumpai"
    override val unknownBarcodeMessage: (String) -> String = { code -> "Kod bar $code tiada dalam stok lagi. Tambah sebagai produk baru?" }
    override val addAsNewProductButton = "Tambah Produk Baru"
    override val duitNowQrSectionTitle = "Gambar DuitNow QR Kedai"
    override val duitNowQrUploadButton = "Muat Naik Gambar QR"
    override val duitNowQrChangeButton = "Tukar QR"
    override val duitNowQrRemoveButton = "Buang"
    override val duitNowQrUploadedLabel = "QR kedai aktif"
    override val duitNowQrNotSetLabel = "Tiada gambar QR dimuat naik (guna contoh)"

    override val lowStockAlertsTitle = "Amaran Stok Rendah"
    override val lowStockLockedSubtitle: (Int) -> String = { count -> "$count barang hampir habis stok. Buka Pro untuk amaran & tambah stok pantas." }
    override val unlockProAlerts = "Buka Pro"
    override val restockButton = "+ Tambah Stok"
    override val searchStockHint = "Cari stok kedai..."
    override val addItemButton = "Tambah Barang"
    override val addProductTitle = "Tambah Barang"
    override val editProductTitle = "Edit Barang"
    override val productNameLabel = "Nama Barang"
    override val barcodeLabel = "Kod Bar (EAN-13)"
    override val scanFieldButton = "Imbas"
    override val categoryLabel = "Kategori"
    override val sellingPriceLabel = "Harga Jual (RM)"
    override val costPriceLabel = "Harga Kos (RM)"
    override val stockQtyLabel = "Stok Semasa"
    override val lowStockThresholdLabel = "Had Amaran"
    override val editorBasicInfoSection = "Maklumat Asas"
    override val editorPricingSection = "Harga"
    override val editorStockAlertsSection = "Stok & Amaran"
    override val profitUnitLabel: (String) -> String = { rm -> "Untung: $rm" }
    override val ownerPinShortcutLabel = "PIN Pemilik"
    override val setCostBadge = "Set Kos"
    override val setCostPillWithCount: (Int) -> String = { count -> "Set Kos ($count)" }
    override val lockShortLabel = "Kunci"
    override val expiryAlertTitle = "Amaran Tarikh Luput"
    override val expiryAlertSubtitle = "Pantau kesegaran roti, susu & tenusu"
    override val expiryDateLabelHint = "cth. 15 Dis 2026 atau 3 hari lagi"
    override val selectExpiryDatePlaceholder = "Pilih tarikh luput"
    override val datePickerClear = "Padam"
    override val datePickerConfirmOk = "Sahkan"
    override val cartonConverterTitle = "Penukar Karton ke Unit"
    override val cartonConverterSubtitle = "Tukar karton pembekal kepada unit runcit"
    override val cartonsCountLabel = "Karton"
    override val unitsPerCartonLabel = "Unit / Karton"
    override val addLooseUnitsButton: (Int) -> String = { units -> "+$units Unit Runcit" }
    override val quickRestockTitle = "Tambah Stok Pantas"
    override val looseUnitsLabel = "Tambah Unit Runcit"
    override val restockSuccessToast: (Int, String) -> String = { qty, name -> "Ditambah +$qty unit ke $name" }
    override val productSavedToast: (String) -> String = { name -> "$name disimpan" }
    override val deleteProduct = "Padam"
    override val deleteProductButton = "Padam Produk"
    override val deleteProductConfirmTitle: (String) -> String = { name -> "Padam $name?" }
    override val deleteProductConfirmBody = "Barang ini akan dipadam secara kekal daripada senarai stok kedai anda."

    override val totalOutstandingCredit = "Jumlah Baki Hutang"
    override val activeAccountsCount: (Int) -> String = { n -> "$n pelanggan Buku 555" }
    override val lastPurchaseLabel = "Belian terakhir"
    override val recordPayment = "Rekod Bayaran"
    override val whatsappRemind = "Ingat WhatsApp"
    override val remindShort = "Peringatan"
    override val addCustomer = "Pelanggan"
    override val addCustomerTitle = "Pelanggan Buku 555 Baru"
    override val editCustomerTitle = "Edit Pelanggan"
    override val saveChanges = "Simpan Perubahan"
    override val removeCustomer = "Buang Pelanggan"
    override val removeCustomerConfirmTitle = "Buang Pelanggan?"
    override val removeCustomerBalanceWarning: (String, String) -> String = { name, balance ->
        "$name masih mempunyai baki hutang $balance. Membuang rekod ini akan mengurangkan Jumlah Baki Hutang Buku 555."
    }
    override val removeCustomerZeroConfirm: (String) -> String = { name -> "Buang $name daripada Buku 555? Tindakan ini tidak boleh diundur." }
    override val confirmRemove = "Buang"
    override val customerUpdatedToast: (String) -> String = { name -> "$name dikemaskini" }
    override val customerRemovedToast: (String) -> String = { name -> "$name dibuang" }
    override val customerNameLabel = "Nama Pelanggan"
    override val phoneNumberLabel = "Nombor Telefon Malaysia"
    override val openingBalanceOptional = "Baki Awal RM (pilihan)"
    override val recordPaymentTitle = "Rekod Bayaran Tunai"
    override val paymentAmountLabel = "Jumlah Dibayar (RM)"
    override val fullBalanceChip = "Bayar Penuh"
    override val paymentRecordedToast: (String, String) -> String = { amount, name -> "Bayaran $amount daripada $name direkodkan" }
    override val customerAddedToast: (String) -> String = { name -> "$name ditambah ke Buku 555" }
    override val settledBadge = "Selesai"
    override val whatsappFallbackToast = "Membuka menu kongsi (WhatsApp tiada pada peranti)"
    override val sendReminderChooserTitle = "Hantar Peringatan"
    override val whatsappReminderMessage: (String, String, String) -> String = { name, formattedAmt, shopName ->
        "Hai $name, peringatan mesra dari $shopName mengenai baki Buku 555 anda sebanyak RM$formattedAmt. Terima kasih!"
    }
    override val searchCustomersHint = "Cari pelanggan atau telefon..."
    override val bukuFilterAll = "Semua"
    override val bukuFilterOwes = "Ada Hutang"
    override val bukuFilterSettled = "Selesai"
    override val noCustomersYetTitle = "Belum ada pelanggan Buku 555"
    override val noCustomersYetHint = "Tekan + Pelanggan di atas untuk mula rekod akaun hutang."
    override val noMatchingCustomersTitle = "Tiada pelanggan sepadan"
    override val noMatchingCustomersHint = "Cuba nama, nombor telefon, atau penapis lain."
    override val repaymentHistoryTitle = "Sejarah Bayaran"
    override val noRepaymentsYet = "Belum ada bayaran direkodkan."

    override val todaysTotalSales = "Jualan Hari Ini"
    override val transactionsCount: (Int) -> String = { n -> "$n transaksi hari ini" }
    override val cashCollected = "Tunai Dikutip"
    override val duitNowCollected = "DuitNow QR"
    override val newHutangCredit = "Hutang Baru"
    override val topBarOwnerPill = "Pemilik"
    override val staffModeTitle = "Mod Staf"
    override val staffModeSubtitle = "Harga kos & padam disembunyikan"
    override val ownerModeActiveTitle = "Mod Pemilik Aktif"
    override val ownerPinLockTitle = "Kunci PIN & Untung Pemilik"
    override val ownerPinLockedSubtitle = "Untung & margin kos disembunyikan daripada staf kaunter"
    override val ownerPinUnlockedSubtitle = "Memaparkan anggaran untung & margin pemilik"
    override val ownerModeUnlockedFreeSubtitle = "Harga kos & padam produk dibuka"
    override val profitReportProGateTitle = "Laporan Untung & Margin Harian"
    override val unlockOwnerModeButton = "Buka Mod Pemilik"
    override val lockToStaffModeButton = "Kunci ke Mod Staf"
    override val unlockProfit = "Buka PIN"
    override val lockProfit = "Kunci Semula"
    override val estimatedProfit = "Anggaran Untung"
    override val totalCostGoods = "Anggaran Kos"
    override val profitMargin = "Margin Kasar"
    override val auditExcludesNoCostNote: (Int) -> String = { count -> "Tidak termasuk $count barang tanpa kos" }
    override val enterOwnerPinTitle = "Masukkan PIN Pemilik"
    override val defaultPinHint = "PIN demo lalai: 1234"
    override val wrongPinError = "PIN salah. Sila cuba lagi."
    override val forgotPinAction = "Lupa PIN?"
    override val resetPinDialogTitle = "Tetapkan Semula PIN Pemilik?"
    override val resetPinDialogBody = "Tetapkan semula PIN Pemilik kepada lalai (1234)? Data jualan dan stok anda tidak akan terjejas."
    override val resetPinConfirmButton = "Tetapkan Semula"
    override val pinResetSuccessToast = "PIN Pemilik ditetapkan semula ke 1234"
    override val todaysReceiptsTitle = "Resit Hari Ini"
    override val noReceiptsYet = "Belum ada jualan hari ini."
    override val receiptDetailTitle = "Butiran Resit"
    override val shareReceipt = "Kongsi Resit"
    override val itemsCountShort: (Int) -> String = { n -> "$n barang" }
    override val ownerActionsTitle = "Tindakan Pemilik"
    override val ownerActionsSubtitle = "Dilindungi PIN Pemilik"
    override val changePaymentMethod = "Tukar Kaedah Bayaran"
    override val voidReceipt = "Batal Resit"
    override val voidedBadge = "DIBATALKAN"
    override val voidedReceiptInfo = "Dibatalkan • Stok dipulihkan & dikecualikan daripada jualan"
    override val changePaymentSheetTitle = "Tukar Kaedah Bayaran"
    override val savePaymentMethod = "Kemaskini Kaedah Bayaran"
    override val paymentMethodUpdatedToast: (String, String) -> String = { code, method -> "Resit #$code ditukar ke $method" }
    override val voidReceiptSheetTitle = "Batal Resit"
    override val voidReceiptWarning = "Resit akan ditanda DIBATALKAN, kuantiti stok dipulihkan, hutang Buku 555 dibatalkan, dan dikecualikan daripada jualan & untung hari ini."
    override val selectVoidReasonLabel = "Pilih Sebab Pembatalan"
    override val voidReasons = listOf("Kesilapan Juruwang", "Pulangan Pelanggan", "Imbasan Berganda", "Barang Salah")
    override val confirmVoidReceipt = "Sahkan Batal Resit"
    override val receiptVoidedToast: (String) -> String = { code -> "Resit #$code dibatalkan & stok dipulihkan" }
    override val pinRequiredForOwnerAction = "Masukkan PIN Pemilik untuk sahkan pembetulan resit"
    override val todayWord = "Hari Ini"
    override val yesterdayWord = "Semalam"
    override val salesForDateTitle: (String) -> String = { date -> "Jualan — $date" }
    override val receiptsForDateTitle: (String) -> String = { date -> "Resit — $date" }
    override val transactionsForDateCount: (Int) -> String = { n -> "$n transaksi" }
    override val noReceiptsForDate = "Tiada resit selesai pada tarikh ini."
    override val showAllItems: (Int) -> String = { n -> "Lihat semua ($n)" }
    override val showLessItems = "Tunjuk ringkas"
    override val addUnitsToStockButton: (Int) -> String = { units -> "+ Tambah $units ke Stok" }
    override val proFeatureAuditHistoryDesc = "Semak sejarah jualan, untung & resit harian melalui kalendar"
    override val sevenDaySalesTitle = "Jualan 7 Hari"
    override val shortWeekdays = listOf("Ahd", "Isn", "Sel", "Rab", "Kha", "Jum", "Sab")
    override val shopSettingsTitle = "Tetapan Kedai"
    override val shopNameLabel = "Nama Kedai"
    override val changeOwnerPinSection = "Tukar PIN Pemilik 4-Digit (Pilihan)"
    override val newOwnerPinLabel = "PIN Baru 4-Digit"
    override val confirmOwnerPinLabel = "Sahkan PIN Baru"
    override val pinMismatchError = "PIN tidak sepadan"
    override val pinLengthError = "Masukkan 4 digit"
    override val shopSettingsSavedToast = "Tetapan kedai disimpan"

    override val planScreenTitle = "Pelan & Langganan"
    override val planHeroHeadline = "Direka Khas Untuk Kedai Runcit"
    override val planHeroSubhead = "Kadar rata setiap kedai untuk 1–5 staf. Tanpa mesin tambahan."
    override val betaPilotCardTitle = "Beta Pilot Percuma 14 Hari"
    override val betaPilotCardSubtitle = "Aktifkan atau matikan ciri PRO bila-bila masa untuk demo — tiada kad kredit."
    override val betaPilotActiveLabel = "Beta Pilot Aktif (PRO Dibuka)"
    override val betaPilotInactiveLabel = "Aktifkan Beta Pilot 14 Hari (Buka Pro)"
    override val freeTierTitle = "Pelan Percuma"
    override val freeTierPrice = "RM 0 / bulan"
    override val proTierTitle = "WareBah PRO"
    override val proTierPrice = "RM 39 / kedai / bulan"
    override val proTierNote = "Kadar rata 1–5 staf • Boleh guna luar talian"
    override val currentPlanBadge = "PELAN SEMASA"
    override val proFeatureSheetTitle = "Buka Dengan WareBah PRO"
    override val proFeatureSheetSubtitle = "Cuba semua fungsi PRO secara percuma dengan Beta Pilot 14 Hari."
    override val activateBetaNow = "Aktifkan Beta Pilot 14 Hari"
    override val viewPlanDetails = "Bandingkan Percuma vs PRO"
    override val proUnlockedToast = "WareBah PRO Beta Pilot diaktifkan!"
    override val switchedToFreeToast = "Ditukar ke Pelan Percuma WareBah"
    override val proFeatureLowStockDesc = "Amaran Stok Rendah automatik & tambah stok 1-tekan"
    override val proFeatureWhatsAppDesc = "Peringatan hutang Buku 555 terus ke WhatsApp"
    override val proFeatureCartonDesc = "Penukar stok Karton ke Unit runcit"
    override val proFeatureExpiryDesc = "Amaran Tarikh Luput untuk roti & tenusu"
    override val proFeatureAuditPinDesc = "Kunci PIN Pemilik untuk lindungi angka untung"
    override val freeFeatureScanner = "Imbas Kod Bar Kamera + Simulasi Imbas"
    override val freeFeatureManualPrice = "Pad Harga Manual untuk Barang Runcit"
    override val freeFeatureOfflineStock = "Senarai Stok Luar Talian Asas"
    override val freeFeatureSalesSummary = "Ringkasan Jualan & Resit Hari Ini"

    override val tutorialStep1Title = "Imbas atau Tekan Barang"
    override val tutorialStep1Body = "Tekan produk atau guna Imbas untuk masuk bakul."
    override val tutorialStep2Title = "Tiada Barkod? Guna Harga Manual"
    override val tutorialStep2Body = "Masukkan harga terus untuk barang timbang/longgar."
    override val tutorialStep3Title = "Rekod Hutang & Jualan"
    override val tutorialStep3Body = "Urus hutang pelanggan di Buku 555 dan semak untung di Audit."
    override val tutorialSkip = "Langkau"
    override val tutorialNext = "Seterusnya"
    override val tutorialDone = "Selesai"
}

object ChineseStrings : WareBahStrings {
    override val appTitle = "WareBah"
    override val tabCheckout = "首页"
    override val tabStock = "库存"
    override val tabScan = "扫码"
    override val tabBuku555 = "555账本"
    override val tabAudit = "账目"
    override val badgeFree = "免费版"
    override val badgePro = "专业版 — RM39/月"

    override val catAll = "全部"
    override val catDrinks = "饮品"
    override val catPantry = "干粮杂货"
    override val catFreshDairy = "生鲜乳品"
    override val catSnacks = "零食"
    override val catHousehold = "日用品"

    override val scanBarcode = "扫描条码"
    override val simulateScan = "模拟扫码"
    override val manualPrice = "手动输入价格"
    override val searchProductsHint = "搜索商品..."
    override val todaysGlanceSales: (String) -> String = { rm -> "今日：$rm" }
    override val salesTodayCount: (Int) -> String = { n -> "今日 $n 笔销售" }
    override val lowStockGlanceBadge: (Int) -> String = { n -> "$n 件低库存" }
    override val stockAllGoodBadge = "库存充足"
    override val noProductsFound = "未找到匹配商品"
    override val noProductsHint = "请尝试其他关键词，或点击“手动输入价格”添加散装商品。"
    override val noStockMatchHint = "请尝试其他搜索关键词或切换分类筛选。"
    override val inStockShort = "剩"
    override val lowStockShort = "偏低"
    override val outOfStock = "缺货"
    override val itemsInCart: (Int) -> String = { n -> "$n 件商品" }
    override val payButton = "结账"
    override val cartTitle = "当前购物篮"
    override val clearCart = "清空"
    override val totalLabel = "合计"
    override val manualPriceTitle = "手动输入价格"
    override val looseItemDefaultName = "散装商品"
    override val itemLabelOptional = "商品名称（选填）"
    override val addToCart = "加入购物篮"
    override val cancel = "取消"
    override val save = "保存"
    override val confirm = "确认"

    override val checkoutTitle = "完成结账"
    override val methodCash = "现金"
    override val methodDuitNow = "DuitNow 二维码"
    override val methodHutang = "赊账"
    override val cashTendered = "实收现金"
    override val exactCash = "正好"
    override val changeDue = "应找零钱"
    override val insufficientCash = "实收现金不足"
    override val completeCashSale = "确认现金收款"
    override val duitNowBannerTitle = "DuitNow 二维码  •  马来西亚国家二维码"
    override val duitNowHeader = "使用任意 DuitNow 银行或电子钱包扫码"
    override val duitNowSubtext = "请向顾客出示此二维码，确认到账后点击完成。"
    override val confirmDuitNowReceived = "确认已收到付款"
    override val selectBuku555Customer = "选择 555账本 顾客"
    override val currentBalance = "当前欠款"
    override val newBalanceAfterSale = "结账后欠款"
    override val addToBuku555 = "记入 555账本"
    override val quickAddCustomer = "+ 新增顾客"
    override val saleSuccessToast: (String, String) -> String = { code, total -> "交易 $code 已完成（$total）" }
    override val scannedAddedToast: (String) -> String = { name -> "已扫码加入：$name" }
    override val barcodeNotFoundToast: (String) -> String = { code -> "库存中未找到条码 $code" }
    override val outOfStockDialogTitle = "缺货"
    override val outOfStockDialogMessage: (String) -> String = { name -> "$name 当前库存为 0，是否立即补货？" }
    override val restockActionLabel = "补货"
    override val maxStockReachedToast = "已达最大库存"
    override val saleCompletedBannerTitle = "交易完成"
    override val changeShortLabel = "找零"
    override val cartMoreItemsSuffix: (Int) -> String = { n -> "等另 $n 件" }
    override val clearCartConfirmTitle = "清空购物篮？"
    override val clearCartConfirmBody: (Int) -> String = { n -> "确定要移除当前购物篮中的全部 $n 件商品吗？" }

    override val scannerTitle = "扫描商品条码"
    override val scannerHint = "将摄像头对准商品 EAN 条码"
    override val cameraPermissionTitle = "需要摄像头权限"
    override val cameraPermissionBody = "请允许摄像头权限以扫描条码，或使用下方“模拟扫码”进行快速测试。"
    override val grantCameraPermission = "允许摄像头"
    override val useSimulateScanInstead = "立即模拟扫码"
    override val cameraUnavailableError = "此设备无法使用摄像头，请使用下方模拟扫码。"
    override val scannerContinuousMode = "连续扫码"
    override val scannerTorchOn = "闪光灯开"
    override val scannerTorchOff = "闪光灯"
    override val scannerScannedCount: (Int) -> String = { n -> "已扫 $n 件" }
    override val scannerDoneButton = "完成"
    override val unknownBarcodeTitle = "未找到条码"
    override val unknownBarcodeMessage: (String) -> String = { code -> "库存中暂无条码 $code，是否添加为新商品？" }
    override val addAsNewProductButton = "添加为新商品"
    override val duitNowQrSectionTitle = "店铺 DuitNow 二维码图片"
    override val duitNowQrUploadButton = "上传二维码图片"
    override val duitNowQrChangeButton = "更换二维码"
    override val duitNowQrRemoveButton = "移除"
    override val duitNowQrUploadedLabel = "已启用自定义店铺二维码"
    override val duitNowQrNotSetLabel = "尚未上传二维码（当前显示示例）"

    override val lowStockAlertsTitle = "低库存提醒"
    override val lowStockLockedSubtitle: (Int) -> String = { count -> "有 $count 件商品低于最低库存。升级专业版即可开启一键补货提醒。" }
    override val unlockProAlerts = "解锁专业版"
    override val restockButton = "+ 补货"
    override val searchStockHint = "搜索库存商品..."
    override val addItemButton = "新增商品"
    override val addProductTitle = "新增商品"
    override val editProductTitle = "编辑商品"
    override val productNameLabel = "商品名称"
    override val barcodeLabel = "条码 (EAN-13)"
    override val scanFieldButton = "扫码"
    override val categoryLabel = "分类"
    override val sellingPriceLabel = "售价 (RM)"
    override val costPriceLabel = "成本价 (RM)"
    override val stockQtyLabel = "当前库存"
    override val lowStockThresholdLabel = "低库存提醒"
    override val editorBasicInfoSection = "基本信息"
    override val editorPricingSection = "价格设置"
    override val editorStockAlertsSection = "库存与提醒"
    override val profitUnitLabel: (String) -> String = { rm -> "利润：$rm" }
    override val ownerPinShortcutLabel = "老板密码"
    override val setCostBadge = "设置成本"
    override val setCostPillWithCount: (Int) -> String = { count -> "设置成本 ($count)" }
    override val lockShortLabel = "锁定"
    override val expiryAlertTitle = "保质期提醒"
    override val expiryAlertSubtitle = "追踪面包、牛奶与乳制品新鲜度"
    override val expiryDateLabelHint = "例如 2026年12月15日 或 剩3天"
    override val selectExpiryDatePlaceholder = "选择保质期日期"
    override val datePickerClear = "清除"
    override val datePickerConfirmOk = "确定"
    override val cartonConverterTitle = "整箱拆散补货"
    override val cartonConverterSubtitle = "将供应商整箱货品自动换算为散卖数量"
    override val cartonsCountLabel = "箱数"
    override val unitsPerCartonLabel = "每箱数量"
    override val addLooseUnitsButton: (Int) -> String = { units -> "+$units 件散装" }
    override val quickRestockTitle = "快速补货"
    override val looseUnitsLabel = "增加散装数量"
    override val restockSuccessToast: (Int, String) -> String = { qty, name -> "已为 $name 补货 +$qty 件" }
    override val productSavedToast: (String) -> String = { name -> "已保存 $name" }
    override val deleteProduct = "删除"
    override val deleteProductButton = "删除商品"
    override val deleteProductConfirmTitle: (String) -> String = { name -> "删除 $name？" }
    override val deleteProductConfirmBody = "此商品将从店铺库存中永久删除。"

    override val totalOutstandingCredit = "总未结赊账"
    override val activeAccountsCount: (Int) -> String = { n -> "555账本 共 $n 位常客" }
    override val lastPurchaseLabel = "最近消费"
    override val recordPayment = "记录还款"
    override val whatsappRemind = "WhatsApp 提醒"
    override val remindShort = "提醒"
    override val addCustomer = "新增顾客"
    override val addCustomerTitle = "新增 555账本 顾客"
    override val editCustomerTitle = "编辑顾客"
    override val saveChanges = "保存修改"
    override val removeCustomer = "移除顾客"
    override val removeCustomerConfirmTitle = "移除顾客？"
    override val removeCustomerBalanceWarning: (String, String) -> String = { name, balance ->
        "$name 仍有 $balance 未还欠款。移除后将删除其 555账本 记录并扣减总未结赊账。"
    }
    override val removeCustomerZeroConfirm: (String) -> String = { name -> "确定将 $name 从 555账本 移除？此操作无法撤销。" }
    override val confirmRemove = "移除"
    override val customerUpdatedToast: (String) -> String = { name -> "已更新 $name" }
    override val customerRemovedToast: (String) -> String = { name -> "已移除 $name" }
    override val customerNameLabel = "顾客姓名"
    override val phoneNumberLabel = "马来西亚手机号码"
    override val openingBalanceOptional = "初始欠款 RM（选填）"
    override val recordPaymentTitle = "记录现金还款"
    override val paymentAmountLabel = "还款金额 (RM)"
    override val fullBalanceChip = "全额结清"
    override val paymentRecordedToast: (String, String) -> String = { amount, name -> "已记录 $name 还款 $amount" }
    override val customerAddedToast: (String) -> String = { name -> "已将 $name 加入 555账本" }
    override val settledBadge = "已结清"
    override val whatsappFallbackToast = "正在打开分享菜单（设备未安装 WhatsApp）"
    override val sendReminderChooserTitle = "发送提醒"
    override val whatsappReminderMessage: (String, String, String) -> String = { name, formattedAmt, shopName ->
        "您好 $name，来自 $shopName 的温馨提醒：您在本店 555账本 的未结余额为 RM$formattedAmt。谢谢惠顾！"
    }
    override val searchCustomersHint = "搜索顾客姓名或电话..."
    override val bukuFilterAll = "全部"
    override val bukuFilterOwes = "未结清"
    override val bukuFilterSettled = "已结清"
    override val noCustomersYetTitle = "暂无 555账本 顾客"
    override val noCustomersYetHint = "点击上方 + 新增顾客 开始记录常客赊账。"
    override val noMatchingCustomersTitle = "未找到匹配顾客"
    override val noMatchingCustomersHint = "请尝试其他姓名、电话或筛选条件。"
    override val repaymentHistoryTitle = "还款记录"
    override val noRepaymentsYet = "暂无还款记录。"

    override val todaysTotalSales = "今日总销售额"
    override val transactionsCount: (Int) -> String = { n -> "今日共 $n 笔交易" }
    override val cashCollected = "现金收款"
    override val duitNowCollected = "DuitNow 二维码"
    override val newHutangCredit = "新增赊账"
    override val topBarOwnerPill = "老板模式"
    override val staffModeTitle = "员工模式"
    override val staffModeSubtitle = "已隐藏成本价与删除功能"
    override val ownerModeActiveTitle = "老板模式已开启"
    override val ownerPinLockTitle = "老板密码锁与利润保护"
    override val ownerPinLockedSubtitle = "已向收银员工隐藏利润与成本"
    override val ownerPinUnlockedSubtitle = "正在显示老板专属预估利润与毛利率"
    override val ownerModeUnlockedFreeSubtitle = "已解锁成本价与删除商品功能"
    override val profitReportProGateTitle = "每日利润与毛利报表"
    override val unlockOwnerModeButton = "解锁老板模式"
    override val lockToStaffModeButton = "锁定为员工模式"
    override val unlockProfit = "解锁"
    override val lockProfit = "锁定"
    override val estimatedProfit = "预估日利润"
    override val totalCostGoods = "预估成本"
    override val profitMargin = "毛利率"
    override val auditExcludesNoCostNote: (Int) -> String = { count -> "不含 $count 件未设成本商品" }
    override val enterOwnerPinTitle = "输入老板密码"
    override val defaultPinHint = "默认演示密码：1234"
    override val wrongPinError = "密码错误，请重试。"
    override val forgotPinAction = "忘记密码？"
    override val resetPinDialogTitle = "重置老板密码？"
    override val resetPinDialogBody = "将老板密码重置为默认 (1234)？您的销售和库存数据不会受影响。"
    override val resetPinConfirmButton = "重置密码"
    override val pinResetSuccessToast = "老板密码已重置为默认 (1234)"
    override val todaysReceiptsTitle = "今日已完成收据"
    override val noReceiptsYet = "今日暂无销售记录。"
    override val receiptDetailTitle = "收据详情"
    override val shareReceipt = "分享收据"
    override val itemsCountShort: (Int) -> String = { n -> "$n 件商品" }
    override val ownerActionsTitle = "老板操作"
    override val ownerActionsSubtitle = "受老板密码保护"
    override val changePaymentMethod = "修改付款方式"
    override val voidReceipt = "作废收据"
    override val voidedBadge = "已作废"
    override val voidedReceiptInfo = "已作废 • 库存已恢复且不计入当日销售"
    override val changePaymentSheetTitle = "修改付款方式"
    override val savePaymentMethod = "更新付款方式"
    override val paymentMethodUpdatedToast: (String, String) -> String = { code, method -> "收据 #$code 已更新为 $method" }
    override val voidReceiptSheetTitle = "作废收据"
    override val voidReceiptWarning = "此操作会将收据标记为已作废，恢复已售库存，撤销相关 555账本 赊账，并从当日销售与利润中扣除。"
    override val selectVoidReasonLabel = "选择作废原因"
    override val voidReasons = listOf("收银员误操作", "顾客退货", "重复扫码", "选错商品")
    override val confirmVoidReceipt = "确认作废收据"
    override val receiptVoidedToast: (String) -> String = { code -> "收据 #$code 已作废并恢复库存" }
    override val pinRequiredForOwnerAction = "请输入老板密码以授权修改收据"
    override val todayWord = "今天"
    override val yesterdayWord = "昨天"
    override val salesForDateTitle: (String) -> String = { date -> "总销售额 — $date" }
    override val receiptsForDateTitle: (String) -> String = { date -> "已完成收据 — $date" }
    override val transactionsForDateCount: (Int) -> String = { n -> "共 $n 笔交易" }
    override val noReceiptsForDate = "该日期暂无已完成收据。"
    override val showAllItems: (Int) -> String = { n -> "展开全部 ($n)" }
    override val showLessItems = "收起"
    override val addUnitsToStockButton: (Int) -> String = { units -> "+ 入库 $units 件" }
    override val proFeatureAuditHistoryDesc = "通过日历查看历史每日销售额、利润与收据记录"
    override val sevenDaySalesTitle = "7天销售额"
    override val shortWeekdays = listOf("日", "一", "二", "三", "四", "五", "六")
    override val shopSettingsTitle = "店铺设置"
    override val shopNameLabel = "店铺名称"
    override val changeOwnerPinSection = "修改 4 位老板密码（选填）"
    override val newOwnerPinLabel = "新 4 位密码"
    override val confirmOwnerPinLabel = "确认新密码"
    override val pinMismatchError = "两次输入的密码不一致"
    override val pinLengthError = "请输入 4 位数字"
    override val shopSettingsSavedToast = "店铺设置已保存"

    override val planScreenTitle = "订阅与方案"
    override val planHeroHeadline = "专为马来西亚杂货店打造"
    override val planHeroSubhead = "每间门店统一月费，支持 1–5 名收银员工，无需额外硬件。"
    override val betaPilotCardTitle = "14 天免费试用"
    override val betaPilotCardSubtitle = "门店演示期间随时开关专业版功能，无需绑定信用卡。"
    override val betaPilotActiveLabel = "免费试用已开启（专业版已解锁）"
    override val betaPilotInactiveLabel = "开启 14 天免费试用（解锁专业版）"
    override val freeTierTitle = "免费版"
    override val freeTierPrice = "RM 0 / 月"
    override val proTierTitle = "专业版"
    override val proTierPrice = "RM 39 / 店 / 月"
    override val proTierNote = "1–5 名员工统一价 • 支持离线使用"
    override val currentPlanBadge = "当前方案"
    override val proFeatureSheetTitle = "使用专业版解锁"
    override val proFeatureSheetSubtitle = "一键开启 14 天免费试用，体验全部专业版工具，随时可切回免费版。"
    override val activateBetaNow = "开启 14 天免费试用"
    override val viewPlanDetails = "对比免费版与专业版"
    override val proUnlockedToast = "已开启专业版免费试用！"
    override val switchedToFreeToast = "已切换回免费版"
    override val proFeatureLowStockDesc = "自动低库存提醒与一键补货"
    override val proFeatureWhatsAppDesc = "555账本 一键发送 WhatsApp 催款提醒"
    override val proFeatureCartonDesc = "整箱拆散供应商补货换算器"
    override val proFeatureExpiryDesc = "面包、乳品等生鲜保质期提醒"
    override val proFeatureAuditPinDesc = "老板密码锁，向员工隐藏利润与成本"
    override val freeFeatureScanner = "摄像头扫码结账 + 模拟扫码"
    override val freeFeatureManualPrice = "散装商品手动输入价格键盘"
    override val freeFeatureOfflineStock = "基础离线库存清单"
    override val freeFeatureSalesSummary = "今日销售汇总与收据记录"

    override val tutorialStep1Title = "扫码或点击商品"
    override val tutorialStep1Body = "点击任意商品或使用扫码加入购物篮。"
    override val tutorialStep2Title = "无条码？手动输入价格"
    override val tutorialStep2Body = "散装称重商品可直接输入金额结账。"
    override val tutorialStep3Title = "管理赊账与每日账目"
    override val tutorialStep3Body = "在 555账本 记录顾客赊账，在账目页查看利润。"
    override val tutorialSkip = "跳过"
    override val tutorialNext = "下一步"
    override val tutorialDone = "完成"
}

fun stringsFor(language: AppLanguage): WareBahStrings = when (language) {
    AppLanguage.EN -> EnglishStrings
    AppLanguage.BM -> BahasaMalaysiaStrings
    AppLanguage.ZH -> ChineseStrings
}

val LocalWareBahStrings = staticCompositionLocalOf<WareBahStrings> { EnglishStrings }
