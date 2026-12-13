package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.util.formatDateShort
import com.example.util.shiftDayStartMillis
import com.example.util.startOfDayMillis

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        CreditPaymentEntity::class,
        SaleTransactionEntity::class,
        SaleLineItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class WareBahDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun salesDao(): SalesDao

    companion object {
        @Volatile
        private var INSTANCE: WareBahDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sale_transactions ADD COLUMN isVoided INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sale_transactions ADD COLUMN voidReason TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): WareBahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WareBahDatabase::class.java,
                    "warebah_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object WareBahSeedData {
    fun initialProducts(nowMillis: Long = System.currentTimeMillis()): List<ProductEntity> {
        val todayStart = startOfDayMillis(nowMillis)
        val exp2Days = "Exp ${formatDateShort(shiftDayStartMillis(todayStart, 2))} (2d)"
        val exp5Days = "Exp ${formatDateShort(shiftDayStartMillis(todayStart, 5))} (5d)"
        val exp9Days = "Exp ${formatDateShort(shiftDayStartMillis(todayStart, 9))} (9d)"

        return listOf(
            // Drinks (4)
            ProductEntity(
                name = "100Plus 325ml",
                barcode = "9556123450012",
                category = ProductCategory.DRINKS.key,
                costPriceRm = 1.70,
                sellingPriceRm = 2.50,
                stockQty = 5, // Low Stock #1 (<= 12)
                lowStockThreshold = 12
            ),
            ProductEntity(
                name = "Milo UHT 200ml",
                barcode = "9556001123468",
                category = ProductCategory.DRINKS.key,
                costPriceRm = 2.10,
                sellingPriceRm = 3.00,
                stockQty = 18,
                lowStockThreshold = 6,
                expiryAlertEnabled = true,
                expiryDateLabel = exp9Days
            ),
            ProductEntity(
                name = "Sabah Tea 200g",
                barcode = "9556288002153",
                category = ProductCategory.DRINKS.key,
                costPriceRm = 6.80,
                sellingPriceRm = 8.90,
                stockQty = 14,
                lowStockThreshold = 5
            ),
            ProductEntity(
                name = "Nescafe Can 240ml",
                barcode = "9556001240014",
                category = ProductCategory.DRINKS.key,
                costPriceRm = 2.40,
                sellingPriceRm = 3.50,
                stockQty = 24,
                lowStockThreshold = 8
            ),

            // Pantry & Staples (4)
            ProductEntity(
                name = "Beras Super 5kg",
                barcode = "9556101005001",
                category = ProductCategory.PANTRY.key,
                costPriceRm = 17.50,
                sellingPriceRm = 21.50,
                stockQty = 12,
                lowStockThreshold = 4
            ),
            ProductEntity(
                name = "Minyak Masak Buruh 2kg",
                barcode = "9556108020028",
                category = ProductCategory.PANTRY.key,
                costPriceRm = 10.50,
                sellingPriceRm = 12.90,
                stockQty = 4, // Low Stock #2 (<= 6)
                lowStockThreshold = 6
            ),
            ProductEntity(
                name = "Gula Prai 1kg",
                barcode = "9556109001003",
                category = ProductCategory.PANTRY.key,
                costPriceRm = 2.50,
                sellingPriceRm = 3.20,
                stockQty = 22,
                lowStockThreshold = 8
            ),
            ProductEntity(
                name = "Kicap Manis Kipas Udang",
                barcode = "9556112003456",
                category = ProductCategory.PANTRY.key,
                costPriceRm = 4.80,
                sellingPriceRm = 6.50,
                stockQty = 15,
                lowStockThreshold = 5
            ),

            // Fresh & Dairy (2)
            ProductEntity(
                name = "Gardenia Original Bread",
                barcode = "9556156001014",
                category = ProductCategory.FRESH_DAIRY.key,
                costPriceRm = 2.70,
                sellingPriceRm = 3.50,
                stockQty = 3, // Low Stock #3 (<= 6)
                lowStockThreshold = 6,
                expiryAlertEnabled = true,
                expiryDateLabel = exp2Days
            ),
            ProductEntity(
                name = "Telur Ayam Grade B (10s)",
                barcode = "9556158000102",
                category = ProductCategory.FRESH_DAIRY.key,
                costPriceRm = 4.60,
                sellingPriceRm = 6.00,
                stockQty = 14,
                lowStockThreshold = 5,
                expiryAlertEnabled = true,
                expiryDateLabel = exp5Days
            ),

            // Instant & Snacks (3)
            ProductEntity(
                name = "Maggi Kari 5-Pack",
                barcode = "9556001123451",
                category = ProductCategory.SNACKS.key,
                costPriceRm = 4.20,
                sellingPriceRm = 5.50,
                stockQty = 20,
                lowStockThreshold = 6
            ),
            ProductEntity(
                name = "Munchy's Cream Crackers",
                barcode = "9556117001020",
                category = ProductCategory.SNACKS.key,
                costPriceRm = 3.50,
                sellingPriceRm = 5.00,
                stockQty = 16,
                lowStockThreshold = 6
            ),
            ProductEntity(
                name = "Super Ring",
                barcode = "9556106010205",
                category = ProductCategory.SNACKS.key,
                costPriceRm = 1.40,
                sellingPriceRm = 2.20,
                stockQty = 25,
                lowStockThreshold = 8
            ),

            // Household (3)
            ProductEntity(
                name = "Colgate Toothpaste",
                barcode = "8850006312345",
                category = ProductCategory.HOUSEHOLD.key,
                costPriceRm = 5.50,
                sellingPriceRm = 7.50,
                stockQty = 12,
                lowStockThreshold = 4
            ),
            ProductEntity(
                name = "Dettol Soap Bar",
                barcode = "9556091002341",
                category = ProductCategory.HOUSEHOLD.key,
                costPriceRm = 3.20,
                sellingPriceRm = 4.50,
                stockQty = 18,
                lowStockThreshold = 6
            ),
            ProductEntity(
                name = "Sunlight Dishwash 900ml",
                barcode = "9556126009007",
                category = ProductCategory.HOUSEHOLD.key,
                costPriceRm = 5.80,
                sellingPriceRm = 7.90,
                stockQty = 10,
                lowStockThreshold = 4
            )
        )
    }

    fun initialCustomers(nowMillis: Long): List<CustomerEntity> {
        val dayMs = 86_400_000L
        return listOf(
            CustomerEntity(
                name = "Pakcik Salleh",
                phoneNumber = "60123456789",
                balanceRm = 48.50,
                lastPurchaseAt = nowMillis - dayMs
            ),
            CustomerEntity(
                name = "Aunty Mei Ling",
                phoneNumber = "60163456780",
                balanceRm = 25.00,
                lastPurchaseAt = nowMillis - (2 * dayMs)
            ),
            CustomerEntity(
                name = "Encik Azman",
                phoneNumber = "60193456781",
                balanceRm = 12.00,
                lastPurchaseAt = nowMillis
            ),
            CustomerEntity(
                name = "Kak Siti",
                phoneNumber = "60133456782",
                balanceRm = 0.00,
                lastPurchaseAt = nowMillis - (3 * dayMs)
            ),
            CustomerEntity(
                name = "Abang Johnny",
                phoneNumber = "60143456783",
                balanceRm = 0.00,
                lastPurchaseAt = nowMillis - (5 * dayMs)
            )
        )
    }
}
