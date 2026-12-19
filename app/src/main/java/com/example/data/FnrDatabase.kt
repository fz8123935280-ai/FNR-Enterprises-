package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        BannerSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FnrDatabase : RoomDatabase() {
    abstract fun fnrDao(): FnrDao

    companion object {
        @Volatile
        private var INSTANCE: FnrDatabase? = null
        private val seedMutex = Mutex()

        fun getInstance(context: Context): FnrDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FnrDatabase::class.java,
                    "fnr_enterprise.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                getInstance(context).let { database ->
                                    seedInitialData(database.fnrDao())
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedInitialData(dao: FnrDao) = seedMutex.withLock {
            if (dao.getBannerSettingsOnce() == null) {
                dao.upsertBannerSettings(BannerSettingsEntity())
            }
            if (dao.countCategories() == 0) {
                val homewareId = dao.insertCategory(
                    CategoryEntity(
                        name = "Home & Kitchen",
                        description = "Stainless flasks, ceramic sets & storage jars",
                        iconKey = "kitchen",
                        sortOrder = 0
                    )
                )
                val electronicsId = dao.insertCategory(
                    CategoryEntity(
                        name = "Electronics",
                        description = "Audio gear, power banks & charging cables",
                        iconKey = "devices",
                        sortOrder = 1
                    )
                )
                val essentialsId = dao.insertCategory(
                    CategoryEntity(
                        name = "Daily Essentials",
                        description = "Bath linens, dispensers & hotel supplies",
                        iconKey = "spa",
                        sortOrder = 2
                    )
                )

                if (dao.countProducts() == 0) {
                    val now = System.currentTimeMillis()
                    dao.insertProduct(
                        ProductEntity(
                            title = "Brushed Steel Vacuum Flask Set (1L & 750ml)",
                            sku = "FNR-HK-101",
                            categoryId = homewareId,
                            categoryName = "Home & Kitchen",
                            retailPrice = 1499.0,
                            wholesalePrice = 980.0,
                            unitLabel = "MOQ 10 Sets",
                            description = "Double-wall insulated 304 stainless steel flasks with matte cream cup lids. Built for retail gift shelves and corporate supply.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_HOMEWARE,
                            inStock = true,
                            isFeatured = true,
                            createdAt = now - 6000,
                            updatedAt = now - 6000
                        )
                    )
                    dao.insertProduct(
                        ProductEntity(
                            title = "Wireless Audio & 10000mAh Power Kit",
                            sku = "FNR-EL-204",
                            categoryId = electronicsId,
                            categoryName = "Electronics",
                            retailPrice = 2499.0,
                            wholesalePrice = 1690.0,
                            unitLabel = "MOQ 6 Kits",
                            description = "Complete matte black retail combo featuring TWS earbuds, fast-charge 10000mAh power bank, neckband earphones, and braided USB-C cable.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_ELECTRONICS,
                            inStock = true,
                            isFeatured = true,
                            createdAt = now - 5000,
                            updatedAt = now - 5000
                        )
                    )
                    dao.insertProduct(
                        ProductEntity(
                            title = "Cotton Bath Towel Trio & Amber Dispensers",
                            sku = "FNR-DE-308",
                            categoryId = essentialsId,
                            categoryName = "Daily Essentials",
                            retailPrice = 1199.0,
                            wholesalePrice = 740.0,
                            unitLabel = "MOQ 12 Packs",
                            description = "High-GSM plush cotton towels in forest green, charcoal, and ivory paired with refillable amber glass pump bottles.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_ESSENTIALS,
                            inStock = true,
                            isFeatured = true,
                            createdAt = now - 4000,
                            updatedAt = now - 4000
                        )
                    )
                    dao.insertProduct(
                        ProductEntity(
                            title = "Airtight Kitchen Storage Canisters (3-Piece)",
                            sku = "FNR-HK-115",
                            categoryId = homewareId,
                            categoryName = "Home & Kitchen",
                            retailPrice = 1299.0,
                            wholesalePrice = 820.0,
                            unitLabel = "MOQ 12 Sets",
                            description = "Moisture-sealed steel and matte powder-coat dry storage canisters ideal for countertop retail display and pantry bulk orders.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_HOMEWARE,
                            inStock = true,
                            isFeatured = false,
                            createdAt = now - 3000,
                            updatedAt = now - 3000
                        )
                    )
                    dao.insertProduct(
                        ProductEntity(
                            title = "Braided Fast-Charge USB-C Cables (Box of 20)",
                            sku = "FNR-EL-219",
                            categoryId = electronicsId,
                            categoryName = "Electronics",
                            retailPrice = 349.0,
                            wholesalePrice = 165.0,
                            unitLabel = "Box of 20",
                            description = "Heavy-duty woven nylon 65W PD charging cables packaged in compact counter cartons for mobile dealers and wholesalers.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_ELECTRONICS,
                            inStock = true,
                            isFeatured = false,
                            createdAt = now - 2000,
                            updatedAt = now - 2000
                        )
                    )
                    dao.insertProduct(
                        ProductEntity(
                            title = "Hotel-Grade Cotton Towel Bale (Set of 12)",
                            sku = "FNR-DE-322",
                            categoryId = essentialsId,
                            categoryName = "Daily Essentials",
                            retailPrice = 4200.0,
                            wholesalePrice = 2850.0,
                            unitLabel = "Per Bale",
                            description = "Durable commercial-wash cotton towels tailored for hospitality buyers, salons, and household wholesale distributors.",
                            imageRef = DEFAULT_PRODUCT_IMAGE_ESSENTIALS,
                            inStock = true,
                            isFeatured = false,
                            createdAt = now - 1000,
                            updatedAt = now - 1000
                        )
                    )
                }
            }
        }
    }
}
