package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FnrDao {
    // Categories
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Delete
    suspend fun deleteCategory(category: CategoryEntity)

    @Query("UPDATE products SET categoryName = :newName WHERE categoryId = :categoryId")
    suspend fun syncProductCategoryName(categoryId: Long, newName: String)

    @Query("UPDATE products SET categoryId = :fallbackId, categoryName = :fallbackName WHERE categoryId = :oldId")
    suspend fun reassignProductsCategory(oldId: Long, fallbackId: Long, fallbackName: String)

    @Query("DELETE FROM products WHERE categoryId = :categoryId")
    suspend fun deleteProductsByCategory(categoryId: Long)

    // Products
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, updatedAt DESC, id DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProductById(productId: Long)

    // Banner & Store Settings
    @Query("SELECT * FROM banner_settings WHERE id = 1 LIMIT 1")
    fun observeBannerSettings(): Flow<BannerSettingsEntity?>

    @Query("SELECT * FROM banner_settings WHERE id = 1 LIMIT 1")
    suspend fun getBannerSettingsOnce(): BannerSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBannerSettings(settings: BannerSettingsEntity)
}
