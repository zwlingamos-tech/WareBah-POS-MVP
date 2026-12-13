package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE stockQty <= lowStockThreshold ORDER BY stockQty ASC, name ASC")
    fun observeLowStockProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)

    @Upsert
    suspend fun upsert(product: ProductEntity): Long

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE products SET stockQty = MAX(0, stockQty - :qty) WHERE id = :productId")
    suspend fun decrementStock(productId: Long, qty: Int)

    @Query("UPDATE products SET stockQty = stockQty + :qty WHERE id = :productId")
    suspend fun incrementStock(productId: Long, qty: Int)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY balanceRm DESC, name ASC")
    fun observeAllCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: Long): CustomerEntity?

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun getCustomerCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(customers: List<CustomerEntity>)

    @Upsert
    suspend fun upsert(customer: CustomerEntity): Long

    @Query("SELECT * FROM customers WHERE id = :customerId LIMIT 1")
    suspend fun getById(customerId: Long): CustomerEntity?

    @Query("UPDATE customers SET balanceRm = ROUND(balanceRm + :amountRm, 2), lastPurchaseAt = MAX(lastPurchaseAt, :timestamp) WHERE id = :customerId")
    suspend fun addDebt(customerId: Long, amountRm: Double, timestamp: Long)

    @Query("UPDATE customers SET balanceRm = ROUND(MAX(0.0, balanceRm - :amountRm), 2) WHERE id = :customerId")
    suspend fun deductBalance(customerId: Long, amountRm: Double)

    @Insert
    suspend fun insertCreditPayment(payment: CreditPaymentEntity): Long

    @Query("UPDATE customers SET name = :name, phoneNumber = :phoneNumber WHERE id = :customerId")
    suspend fun updateCustomerDetails(customerId: Long, name: String, phoneNumber: String)

    @Query("DELETE FROM customers WHERE id = :customerId")
    suspend fun deleteById(customerId: Long)

    @Query("SELECT * FROM credit_payments WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun observePaymentsForCustomer(customerId: Long): Flow<List<CreditPaymentEntity>>
}

@Dao
interface SalesDao {
    @Transaction
    @Query("SELECT * FROM sale_transactions WHERE timestamp >= :startMillis AND timestamp < :endMillis ORDER BY timestamp DESC")
    fun observeTransactionsInRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM sale_transactions WHERE timestamp >= :startOfDayMillis ORDER BY timestamp DESC")
    fun observeTodayTransactionsWithItems(startOfDayMillis: Long): Flow<List<TransactionWithItems>>

    @Transaction
    @Query("SELECT * FROM sale_transactions ORDER BY timestamp DESC")
    fun observeAllTransactionsWithItems(): Flow<List<TransactionWithItems>>

    @Query("SELECT COUNT(*) FROM sale_transactions")
    suspend fun getTransactionCount(): Int

    @Query("SELECT COUNT(*) FROM sale_transactions WHERE timestamp < :beforeMillis")
    suspend fun countTransactionsBefore(beforeMillis: Long): Int

    @Query("SELECT COUNT(*) FROM sale_transactions WHERE timestamp >= :startMillis AND timestamp < :endMillis")
    suspend fun countTransactionsInRange(startMillis: Long, endMillis: Long): Int

    @Insert
    suspend fun insertTransaction(transaction: SaleTransactionEntity): Long

    @Insert
    suspend fun insertLineItems(items: List<SaleLineItemEntity>)

    @Query(
        """
        UPDATE sale_transactions
        SET paymentMethod = :paymentMethod,
            cashTenderedRm = :cashTenderedRm,
            changeRm = :changeRm,
            customerId = :customerId,
            customerName = :customerName
        WHERE id = :transactionId
        """
    )
    suspend fun updatePaymentMethod(
        transactionId: Long,
        paymentMethod: String,
        cashTenderedRm: Double,
        changeRm: Double,
        customerId: Long?,
        customerName: String?
    )

    @Transaction
    @Query("SELECT * FROM sale_transactions WHERE id = :transactionId LIMIT 1")
    suspend fun getTransactionWithItemsById(transactionId: Long): TransactionWithItems?

    @Query("UPDATE sale_transactions SET isVoided = 1, voidReason = :voidReason WHERE id = :transactionId AND isVoided = 0")
    suspend fun markTransactionVoided(transactionId: Long, voidReason: String): Int
}
