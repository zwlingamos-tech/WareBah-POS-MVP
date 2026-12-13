package com.example.data

import androidx.compose.runtime.Immutable
import androidx.room.withTransaction
import com.example.data.local.CreditPaymentEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.PaymentMethod
import com.example.data.local.ProductEntity
import com.example.data.local.SaleLineItemEntity
import com.example.data.local.SaleTransactionEntity
import com.example.data.local.TransactionWithItems
import com.example.data.local.WareBahDatabase
import com.example.data.local.WareBahSeedData
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppPreferencesStore
import com.example.data.preferences.AppSettings
import com.example.util.endOfDayExclusiveMillis
import com.example.util.shiftDayStartMillis
import com.example.util.startOfDayMillis
import com.example.util.startOfTodayMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

@Immutable
data class CartEntry(
    val key: String,
    val productId: Long?,
    val name: String,
    val unitPriceRm: Double,
    val unitCostRm: Double,
    val quantity: Int,
    val maxAvailableStock: Int? = null
) {
    val subtotalRm: Double get() = roundMoney(unitPriceRm * quantity)
    val totalCostRm: Double get() = roundMoney(unitCostRm * quantity)
}

fun roundMoney(value: Double): Double =
    if (!value.isFinite()) 0.0 else (value * 100.0).roundToLong() / 100.0

class WareBahRepository(
    private val database: WareBahDatabase,
    private val preferencesStore: AppPreferencesStore
) {
    private val productDao = database.productDao()
    private val customerDao = database.customerDao()
    private val salesDao = database.salesDao()

    val settingsFlow: Flow<AppSettings> = preferencesStore.settingsFlow
    val allProductsFlow: Flow<List<ProductEntity>> = productDao.observeAllProducts()
    val lowStockProductsFlow: Flow<List<ProductEntity>> = productDao.observeLowStockProducts()
    val allCustomersFlow: Flow<List<CustomerEntity>> = customerDao.observeAllCustomers()

    fun observePaymentsForCustomer(customerId: Long): Flow<List<CreditPaymentEntity>> =
        customerDao.observePaymentsForCustomer(customerId)

    fun observeTransactionsForDay(dayStartMillis: Long): Flow<List<TransactionWithItems>> =
        salesDao.observeTransactionsInRange(
            startMillis = dayStartMillis,
            endMillis = endOfDayExclusiveMillis(dayStartMillis)
        )

    fun observeTransactionsInRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithItems>> =
        salesDao.observeTransactionsInRange(startMillis = startMillis, endMillis = endMillis)

    fun observeTodayTransactions(): Flow<List<TransactionWithItems>> =
        observeTransactionsForDay(startOfTodayMillis())

    suspend fun seedInitialDataIfEmpty() {
        database.withTransaction {
            val now = System.currentTimeMillis()
            val startOfToday = startOfTodayMillis()
            val dayMs = 86_400_000L
            val hourMs = 3_600_000L
            val dateFmt = SimpleDateFormat("yyyyMMdd", Locale.US)

            if (productDao.getProductCount() == 0) {
                productDao.insertAll(WareBahSeedData.initialProducts(now))
            }

            if (customerDao.getCustomerCount() == 0) {
                customerDao.insertAll(WareBahSeedData.initialCustomers(now))
                val seededCustomers = customerDao.observeAllCustomers().first()
                val pakcikSalleh = seededCustomers.firstOrNull { it.name == "Pakcik Salleh" }
                val auntyMeiLing = seededCustomers.firstOrNull { it.name == "Aunty Mei Ling" }
                val kakSiti = seededCustomers.firstOrNull { it.name == "Kak Siti" }

                pakcikSalleh?.let {
                    customerDao.insertCreditPayment(
                        CreditPaymentEntity(
                            customerId = it.id,
                            amountRm = 20.00,
                            timestamp = now - (2 * dayMs) + (3 * hourMs),
                            note = "Partial cash payment"
                        )
                    )
                }
                auntyMeiLing?.let {
                    customerDao.insertCreditPayment(
                        CreditPaymentEntity(
                            customerId = it.id,
                            amountRm = 15.00,
                            timestamp = now - (3 * dayMs) + (5 * hourMs),
                            note = "DuitNow QR transfer"
                        )
                    )
                }
                kakSiti?.let {
                    customerDao.insertCreditPayment(
                        CreditPaymentEntity(
                            customerId = it.id,
                            amountRm = 30.00,
                            timestamp = now - dayMs + (2 * hourMs),
                            note = "Full settlement - Cash"
                        )
                    )
                }
            }

            val existingCustomers = customerDao.observeAllCustomers().first()
            val encikAzman = existingCustomers.firstOrNull { it.name == "Encik Azman" }
            val pakcikSalleh = existingCustomers.firstOrNull { it.name == "Pakcik Salleh" }
            val auntyMeiLing = existingCustomers.firstOrNull { it.name == "Aunty Mei Ling" }

            suspend fun insertSeedSale(
                dayStartMillis: Long,
                seq: Int,
                timestamp: Long,
                paymentMethod: PaymentMethod,
                items: List<Triple<String, Int, Pair<Double, Double>>>, // name, qty, (price, cost)
                cashTenderedRm: Double? = null,
                customer: CustomerEntity? = null
            ) {
                val totalAmount = roundMoney(items.sumOf { it.second * it.third.first })
                val totalCost = roundMoney(items.sumOf { it.second * it.third.second })
                val tendered = when (paymentMethod) {
                    PaymentMethod.CASH -> roundMoney(cashTenderedRm ?: totalAmount)
                    PaymentMethod.DUITNOW_QR -> totalAmount
                    PaymentMethod.HUTANG -> 0.0
                }
                val change = if (paymentMethod == PaymentMethod.CASH) {
                    roundMoney(maxOf(0.0, tendered - totalAmount))
                } else {
                    0.0
                }
                val receiptCode = String.format(
                    Locale.US,
                    "WB-%s-%03d",
                    dateFmt.format(Date(dayStartMillis)),
                    seq
                )
                val txId = salesDao.insertTransaction(
                    SaleTransactionEntity(
                        receiptCode = receiptCode,
                        timestamp = timestamp,
                        totalAmountRm = totalAmount,
                        totalCostRm = totalCost,
                        paymentMethod = paymentMethod.key,
                        cashTenderedRm = tendered,
                        changeRm = change,
                        customerId = if (paymentMethod == PaymentMethod.HUTANG) customer?.id else null,
                        customerName = if (paymentMethod == PaymentMethod.HUTANG) customer?.name else null
                    )
                )
                salesDao.insertLineItems(
                    items.map { (name, qty, priceCost) ->
                        SaleLineItemEntity(
                            transactionId = txId,
                            productId = null,
                            productName = name,
                            quantity = qty,
                            unitPriceRm = priceCost.first,
                            unitCostRm = priceCost.second
                        )
                    }
                )
            }

            // Seed 3 sales for Today (1 Cash, 1 DuitNow QR, 1 Buku 555) using WB-YYYYMMDD-001..-003
            if (salesDao.getTransactionCount() == 0) {
                val sale1Time = maxOf(startOfToday + 60_000L, now - (3 * hourMs))
                val sale2Time = maxOf(startOfToday + 120_000L, now - (90 * 60_000L))
                val sale3Time = maxOf(startOfToday + 180_000L, now - (30 * 60_000L))

                // WB-YYYYMMDD-001 (Cash - RM 19.40)
                insertSeedSale(
                    dayStartMillis = startOfToday,
                    seq = 1,
                    timestamp = sale1Time,
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 20.00,
                    items = listOf(
                        Triple("Maggi Kari 5-Pack", 1, 5.50 to 4.20),
                        Triple("Sabah Tea 200g", 1, 8.90 to 6.80),
                        Triple("100Plus 325ml", 2, 2.50 to 1.70)
                    )
                )

                // WB-YYYYMMDD-002 (DuitNow QR - RM 31.00)
                insertSeedSale(
                    dayStartMillis = startOfToday,
                    seq = 2,
                    timestamp = sale2Time,
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Beras Super 5kg", 1, 21.50 to 17.50),
                        Triple("Gardenia Original Bread", 1, 3.50 to 2.70),
                        Triple("Telur Ayam Grade B (10s)", 1, 6.00 to 4.60)
                    )
                )

                // WB-YYYYMMDD-003 (Buku 555 / Hutang - RM 12.00)
                insertSeedSale(
                    dayStartMillis = startOfToday,
                    seq = 3,
                    timestamp = sale3Time,
                    paymentMethod = PaymentMethod.HUTANG,
                    customer = encikAzman,
                    items = listOf(
                        Triple("Nescafe Can 240ml", 2, 3.50 to 2.40),
                        Triple("Munchy's Cream Crackers", 1, 5.00 to 3.50)
                    )
                )
            }

            // Seed realistic 6-day historical sales (-6..-1) so the 7-Day Sales chart looks balanced
            if (salesDao.countTransactionsBefore(startOfToday) == 0) {
                // Day -6 (Total: RM 42.70)
                val d6 = shiftDayStartMillis(startOfToday, -6)
                insertSeedSale(
                    dayStartMillis = d6,
                    seq = 1,
                    timestamp = d6 + (9 * hourMs) + (30 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 30.00,
                    items = listOf(
                        Triple("Beras Super 5kg", 1, 21.50 to 17.50),
                        Triple("Gula Prai 1kg", 1, 3.20 to 2.50)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d6,
                    seq = 2,
                    timestamp = d6 + (16 * hourMs) + (15 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Milo UHT 200ml", 3, 3.00 to 2.10),
                        Triple("Dettol Soap Bar", 2, 4.50 to 3.20)
                    )
                )

                // Day -5 (Total: RM 68.30)
                val d5 = shiftDayStartMillis(startOfToday, -5)
                insertSeedSale(
                    dayStartMillis = d5,
                    seq = 1,
                    timestamp = d5 + (10 * hourMs) + (10 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 50.00,
                    items = listOf(
                        Triple("Minyak Masak Buruh 2kg", 2, 12.90 to 10.50),
                        Triple("Kicap Manis Kipas Udang", 2, 6.50 to 4.80)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d5,
                    seq = 2,
                    timestamp = d5 + (17 * hourMs) + (45 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Colgate Toothpaste", 2, 7.50 to 5.50),
                        Triple("Sunlight Dishwash 900ml", 1, 7.90 to 5.80),
                        Triple("Super Ring", 3, 2.20 to 1.40)
                    )
                )

                // Day -4 (Total: RM 54.40)
                val d4 = shiftDayStartMillis(startOfToday, -4)
                insertSeedSale(
                    dayStartMillis = d4,
                    seq = 1,
                    timestamp = d4 + (11 * hourMs) + (20 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Sabah Tea 200g", 2, 8.90 to 6.80),
                        Triple("Maggi Kari 5-Pack", 2, 5.50 to 4.20)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d4,
                    seq = 2,
                    timestamp = d4 + (15 * hourMs) + (50 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 30.00,
                    items = listOf(
                        Triple("Telur Ayam Grade B (10s)", 2, 6.00 to 4.60),
                        Triple("Gardenia Original Bread", 2, 3.50 to 2.70),
                        Triple("Super Ring", 3, 2.20 to 1.40)
                    )
                )

                // Day -3 (Total: RM 88.90)
                val d3 = shiftDayStartMillis(startOfToday, -3)
                insertSeedSale(
                    dayStartMillis = d3,
                    seq = 1,
                    timestamp = d3 + (9 * hourMs) + (45 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 50.00,
                    items = listOf(
                        Triple("Beras Super 5kg", 2, 21.50 to 17.50),
                        Triple("100Plus 325ml", 2, 2.50 to 1.70)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d3,
                    seq = 2,
                    timestamp = d3 + (14 * hourMs) + (5 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Minyak Masak Buruh 2kg", 1, 12.90 to 10.50),
                        Triple("Munchy's Cream Crackers", 2, 5.00 to 3.50),
                        Triple("Milo UHT 200ml", 3, 3.00 to 2.10),
                        Triple("Nescafe Can 240ml", 2, 3.50 to 2.40)
                    )
                )

                // Day -2 (Total: RM 75.50)
                val d2 = shiftDayStartMillis(startOfToday, -2)
                insertSeedSale(
                    dayStartMillis = d2,
                    seq = 1,
                    timestamp = d2 + (10 * hourMs) + (30 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 35.00,
                    items = listOf(
                        Triple("Sunlight Dishwash 900ml", 2, 7.90 to 5.80),
                        Triple("Colgate Toothpaste", 1, 7.50 to 5.50),
                        Triple("Dettol Soap Bar", 2, 4.50 to 3.20)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d2,
                    seq = 2,
                    timestamp = d2 + (16 * hourMs) + (20 * 60_000L),
                    paymentMethod = PaymentMethod.HUTANG,
                    customer = auntyMeiLing,
                    items = listOf(
                        Triple("Beras Super 5kg", 1, 21.50 to 17.50),
                        Triple("Gardenia Original Bread", 1, 3.50 to 2.70)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d2,
                    seq = 3,
                    timestamp = d2 + (19 * hourMs) + (10 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Maggi Kari 5-Pack", 2, 5.50 to 4.20),
                        Triple("100Plus 325ml", 3, 2.50 to 1.70)
                    )
                )

                // Day -1 / Yesterday (Total: RM 96.40)
                val d1 = shiftDayStartMillis(startOfToday, -1)
                insertSeedSale(
                    dayStartMillis = d1,
                    seq = 1,
                    timestamp = d1 + (10 * hourMs) + (15 * 60_000L),
                    paymentMethod = PaymentMethod.CASH,
                    cashTenderedRm = 40.00,
                    items = listOf(
                        Triple("Beras Super 5kg", 1, 21.50 to 17.50),
                        Triple("Telur Ayam Grade B (10s)", 2, 6.00 to 4.60)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d1,
                    seq = 2,
                    timestamp = d1 + (14 * hourMs) + (40 * 60_000L),
                    paymentMethod = PaymentMethod.DUITNOW_QR,
                    items = listOf(
                        Triple("Sabah Tea 200g", 2, 8.90 to 6.80),
                        Triple("Munchy's Cream Crackers", 2, 5.00 to 3.50),
                        Triple("Kicap Manis Kipas Udang", 1, 6.50 to 4.80)
                    )
                )
                insertSeedSale(
                    dayStartMillis = d1,
                    seq = 3,
                    timestamp = d1 + (18 * hourMs) + (5 * 60_000L),
                    paymentMethod = PaymentMethod.HUTANG,
                    customer = pakcikSalleh,
                    items = listOf(
                        Triple("Minyak Masak Buruh 2kg", 1, 12.90 to 10.50),
                        Triple("Gula Prai 1kg", 2, 3.20 to 2.50),
                        Triple("Nescafe Can 240ml", 2, 3.50 to 2.40),
                        Triple("Super Ring", 1, 2.20 to 1.40)
                    )
                )
            }
        }
    }

    suspend fun findProductByBarcode(barcode: String): ProductEntity? =
        productDao.getByBarcode(barcode.trim())

    suspend fun saveProduct(product: ProductEntity): Long = productDao.upsert(product)

    suspend fun deleteProduct(productId: Long) = productDao.deleteById(productId)

    suspend fun restockProduct(productId: Long, addedUnits: Int) {
        if (addedUnits > 0) {
            productDao.incrementStock(productId, addedUnits)
        }
    }

    suspend fun addCustomer(name: String, phoneNumber: String, initialBalanceRm: Double = 0.0): Long {
        return customerDao.upsert(
            CustomerEntity(
                name = name.trim(),
                phoneNumber = phoneNumber.trim(),
                balanceRm = roundMoney(maxOf(0.0, initialBalanceRm)),
                lastPurchaseAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateCustomer(customerId: Long, name: String, phoneNumber: String) {
        customerDao.updateCustomerDetails(
            customerId = customerId,
            name = name.trim(),
            phoneNumber = phoneNumber.trim()
        )
    }

    suspend fun deleteCustomer(customerId: Long) {
        customerDao.deleteById(customerId)
    }

    suspend fun recordCreditRepayment(customerId: Long, amountRm: Double, note: String = ""): Double {
        val requested = roundMoney(amountRm)
        if (requested <= 0.0) return 0.0
        return database.withTransaction {
            val liveCustomer = customerDao.getById(customerId) ?: return@withTransaction 0.0
            val actualPaid = roundMoney(minOf(requested, liveCustomer.balanceRm))
            if (actualPaid <= 0.0) return@withTransaction 0.0
            customerDao.deductBalance(customerId, actualPaid)
            customerDao.insertCreditPayment(
                CreditPaymentEntity(
                    customerId = customerId,
                    amountRm = actualPaid,
                    timestamp = System.currentTimeMillis(),
                    note = note
                )
            )
            actualPaid
        }
    }

    suspend fun completeSale(
        cartItems: List<CartEntry>,
        paymentMethod: PaymentMethod,
        cashTenderedRm: Double = 0.0,
        hutangCustomer: CustomerEntity? = null
    ): String {
        require(paymentMethod != PaymentMethod.HUTANG || hutangCustomer != null) {
            "Hutang sales require a Buku 555 customer"
        }
        val now = System.currentTimeMillis()
        val totalAmount = roundMoney(cartItems.sumOf { it.subtotalRm })
        val totalCost = roundMoney(cartItems.sumOf { it.totalCostRm })
        val change = if (paymentMethod == PaymentMethod.CASH) {
            roundMoney(maxOf(0.0, cashTenderedRm - totalAmount))
        } else {
            0.0
        }
        val storedCashTendered = when (paymentMethod) {
            PaymentMethod.CASH -> roundMoney(cashTenderedRm)
            PaymentMethod.DUITNOW_QR -> totalAmount
            PaymentMethod.HUTANG -> 0.0
        }

        val dayStart = startOfDayMillis(now)
        val dayEnd = endOfDayExclusiveMillis(dayStart)
        val dateStamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(now))

        return database.withTransaction {
            // Sequential daily receipt number including voided receipts so numbers are never reused
            val nextSeq = salesDao.countTransactionsInRange(dayStart, dayEnd) + 1
            val receiptCode = String.format(Locale.US, "WB-%s-%03d", dateStamp, nextSeq)

            val txId = salesDao.insertTransaction(
                SaleTransactionEntity(
                    receiptCode = receiptCode,
                    timestamp = now,
                    totalAmountRm = totalAmount,
                    totalCostRm = totalCost,
                    paymentMethod = paymentMethod.key,
                    cashTenderedRm = storedCashTendered,
                    changeRm = change,
                    customerId = if (paymentMethod == PaymentMethod.HUTANG) hutangCustomer?.id else null,
                    customerName = if (paymentMethod == PaymentMethod.HUTANG) hutangCustomer?.name else null
                )
            )

            val lineItems = cartItems.map { item ->
                SaleLineItemEntity(
                    transactionId = txId,
                    productId = item.productId,
                    productName = item.name,
                    quantity = item.quantity,
                    unitPriceRm = item.unitPriceRm,
                    unitCostRm = item.unitCostRm
                )
            }
            salesDao.insertLineItems(lineItems)

            cartItems.forEach { item ->
                item.productId?.let { pid ->
                    productDao.decrementStock(pid, item.quantity)
                }
            }

            if (paymentMethod == PaymentMethod.HUTANG && hutangCustomer != null) {
                customerDao.addDebt(hutangCustomer.id, totalAmount, now)
            }
            receiptCode
        }
    }

    suspend fun changeReceiptPaymentMethod(
        txWithItems: TransactionWithItems,
        newMethod: PaymentMethod,
        newCustomer: CustomerEntity? = null
    ) {
        if (newMethod == PaymentMethod.HUTANG && newCustomer == null) return

        database.withTransaction {
            val freshTx = salesDao.getTransactionWithItemsById(txWithItems.transaction.id)?.transaction
                ?: return@withTransaction
            if (freshTx.isVoided) return@withTransaction

            val oldMethod = PaymentMethod.fromKey(freshTx.paymentMethod)
            val targetCustomerId = if (newMethod == PaymentMethod.HUTANG) newCustomer?.id else null
            if (oldMethod == newMethod && freshTx.customerId == targetCustomerId) return@withTransaction

            // Reverse debt from previous Buku 555 customer if switching away from Hutang
            if (oldMethod == PaymentMethod.HUTANG && freshTx.customerId != null) {
                customerDao.deductBalance(freshTx.customerId, freshTx.totalAmountRm)
            }

            // Apply debt to selected Buku 555 customer if switching to Hutang
            if (newMethod == PaymentMethod.HUTANG && newCustomer != null) {
                customerDao.addDebt(newCustomer.id, freshTx.totalAmountRm, freshTx.timestamp)
            }

            salesDao.updatePaymentMethod(
                transactionId = freshTx.id,
                paymentMethod = newMethod.key,
                cashTenderedRm = if (newMethod == PaymentMethod.HUTANG) 0.0 else freshTx.totalAmountRm,
                changeRm = 0.0,
                customerId = targetCustomerId,
                customerName = if (newMethod == PaymentMethod.HUTANG) newCustomer?.name else null
            )
        }
    }

    suspend fun voidReceipt(
        txWithItems: TransactionWithItems,
        voidReason: String
    ) {
        database.withTransaction {
            val freshWithItems = salesDao.getTransactionWithItemsById(txWithItems.transaction.id)
                ?: return@withTransaction
            val freshTx = freshWithItems.transaction
            if (freshTx.isVoided) return@withTransaction

            // 1. Atomically mark receipt as VOIDED (prevents double-void on concurrent taps)
            val rowsUpdated = salesDao.markTransactionVoided(freshTx.id, voidReason.trim())
            if (rowsUpdated == 0) return@withTransaction

            // 2. Restore sold line-item quantities back to Stock
            freshWithItems.items.forEach { item ->
                item.productId?.let { pid ->
                    productDao.incrementStock(pid, item.quantity)
                }
            }

            // 3. Reverse Buku 555 customer debt if payment was Hutang
            if (PaymentMethod.fromKey(freshTx.paymentMethod) == PaymentMethod.HUTANG && freshTx.customerId != null) {
                customerDao.deductBalance(freshTx.customerId, freshTx.totalAmountRm)
            }
        }
    }

    suspend fun setProEnabled(enabled: Boolean) = preferencesStore.setProEnabled(enabled)

    suspend fun setLanguage(language: AppLanguage) = preferencesStore.setLanguage(language)

    suspend fun setShopSettings(shopName: String, newPin: String? = null) =
        preferencesStore.setShopSettings(shopName, newPin)

    suspend fun resetOwnerPinToDefault() = preferencesStore.resetOwnerPinToDefault()

    suspend fun setDuitNowQrPath(path: String?) = preferencesStore.setDuitNowQrPath(path)
}
