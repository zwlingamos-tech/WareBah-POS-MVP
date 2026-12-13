package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class ProductCategory(val key: String) {
    ALL("ALL"),
    DRINKS("DRINKS"),
    PANTRY("PANTRY"),
    FRESH_DAIRY("FRESH_DAIRY"),
    SNACKS("SNACKS"),
    HOUSEHOLD("HOUSEHOLD");

    companion object {
        fun fromKey(key: String): ProductCategory =
            entries.firstOrNull { it.key == key } ?: PANTRY
    }
}

enum class PaymentMethod(val key: String) {
    CASH("CASH"),
    DUITNOW_QR("DUITNOW_QR"),
    HUTANG("HUTANG");

    companion object {
        fun fromKey(key: String): PaymentMethod =
            entries.firstOrNull { it.key == key } ?: CASH
    }
}

@Immutable
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String,
    val category: String,
    val costPriceRm: Double,
    val sellingPriceRm: Double,
    val stockQty: Int,
    val lowStockThreshold: Int,
    val expiryAlertEnabled: Boolean = false,
    val expiryDateLabel: String = ""
) {
    val isLowStock: Boolean
        get() = stockQty <= lowStockThreshold
}

@Immutable
@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val balanceRm: Double,
    val lastPurchaseAt: Long
)

@Immutable
@Entity(
    tableName = "credit_payments",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class CreditPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amountRm: Double,
    val timestamp: Long,
    val note: String = ""
)

@Immutable
@Entity(tableName = "sale_transactions")
data class SaleTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptCode: String,
    val timestamp: Long,
    val totalAmountRm: Double,
    val totalCostRm: Double,
    val paymentMethod: String,
    val cashTenderedRm: Double = 0.0,
    val changeRm: Double = 0.0,
    val customerId: Long? = null,
    val customerName: String? = null,
    val isVoided: Boolean = false,
    val voidReason: String = ""
)

@Immutable
@Entity(
    tableName = "sale_line_items",
    foreignKeys = [
        ForeignKey(
            entity = SaleTransactionEntity::class,
            parentColumns = ["id"],
            childColumns = ["transactionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("transactionId")]
)
data class SaleLineItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val transactionId: Long,
    val productId: Long?,
    val productName: String,
    val quantity: Int,
    val unitPriceRm: Double,
    val unitCostRm: Double
)

@Immutable
data class TransactionWithItems(
    @Embedded val transaction: SaleTransactionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "transactionId"
    )
    val items: List<SaleLineItemEntity>
)
