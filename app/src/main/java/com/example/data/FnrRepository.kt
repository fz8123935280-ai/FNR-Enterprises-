package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FnrRepository(private val dao: FnrDao) {
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val bannerSettings: Flow<BannerSettingsEntity> = dao.observeBannerSettings()
        .map { it ?: BannerSettingsEntity() }

    suspend fun ensureSeeded() {
        FnrDatabase.seedInitialData(dao)
    }

    suspend fun addProduct(product: ProductEntity): Long {
        val now = System.currentTimeMillis()
        return dao.insertProduct(product.copy(createdAt = now, updatedAt = now))
    }

    suspend fun updateProduct(product: ProductEntity) {
        dao.updateProduct(product.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProduct(product: ProductEntity) {
        dao.deleteProduct(product)
    }

    suspend fun addCategory(name: String, description: String, iconKey: String, sortOrder: Int): Long {
        return dao.insertCategory(
            CategoryEntity(
                name = name.trim(),
                description = description.trim(),
                iconKey = iconKey,
                sortOrder = sortOrder
            )
        )
    }

    suspend fun updateCategory(category: CategoryEntity) {
        dao.updateCategory(category.copy(name = category.name.trim(), description = category.description.trim()))
        dao.syncProductCategoryName(category.id, category.name.trim())
    }

    suspend fun deleteCategory(category: CategoryEntity, fallbackCategory: CategoryEntity?) {
        if (fallbackCategory != null && fallbackCategory.id != category.id) {
            dao.reassignProductsCategory(category.id, fallbackCategory.id, fallbackCategory.name)
        } else {
            dao.deleteProductsByCategory(category.id)
        }
        dao.deleteCategory(category)
    }

    suspend fun saveBannerSettings(settings: BannerSettingsEntity) {
        dao.upsertBannerSettings(settings.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }
}
