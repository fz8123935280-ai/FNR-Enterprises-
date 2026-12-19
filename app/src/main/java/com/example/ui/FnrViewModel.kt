package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BannerSettingsEntity
import com.example.data.CategoryEntity
import com.example.data.FnrDatabase
import com.example.data.FnrRepository
import com.example.data.ProductEntity
import com.example.util.CatalogPdfExporter
import com.example.util.PdfExportResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    CATEGORIES
}

enum class AdminSection {
    DASHBOARD,
    MANAGE_PRODUCTS,
    ADD_EDIT_PRODUCT,
    CATEGORIES,
    PDF_EXPORT,
    BANNER_CUSTOMIZATION
}

data class PdfUiState(
    val isExporting: Boolean = false,
    val lastResult: PdfExportResult? = null,
    val errorMessage: String? = null
)

data class CatalogUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val allProducts: List<ProductEntity> = emptyList(),
    val filteredProducts: List<ProductEntity> = emptyList(),
    val bannerSettings: BannerSettingsEntity = BannerSettingsEntity(),
    val selectedCategoryId: Long? = null,
    val searchQuery: String = "",
    val isSearchActive: Boolean = false
)

class FnrViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FnrRepository(FnrDatabase.getInstance(application).fnrDao())

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isSearchActive = MutableStateFlow(false)

    private val _showSplash = MutableStateFlow(true)
    val showSplash: StateFlow<Boolean> = _showSplash.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.HOME)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _isAdminOpen = MutableStateFlow(false)
    val isAdminOpen: StateFlow<Boolean> = _isAdminOpen.asStateFlow()

    private val _adminSection = MutableStateFlow(AdminSection.DASHBOARD)
    val adminSection: StateFlow<AdminSection> = _adminSection.asStateFlow()

    private val _editingProduct = MutableStateFlow<ProductEntity?>(null)
    val editingProduct: StateFlow<ProductEntity?> = _editingProduct.asStateFlow()

    private val _selectedDetailProduct = MutableStateFlow<ProductEntity?>(null)
    val selectedDetailProduct: StateFlow<ProductEntity?> = _selectedDetailProduct.asStateFlow()

    private val _pdfUiState = MutableStateFlow(PdfUiState())
    val pdfUiState: StateFlow<PdfUiState> = _pdfUiState.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val catalogState: StateFlow<CatalogUiState> = combine(
        repository.categories,
        repository.products,
        repository.bannerSettings,
        _selectedCategoryId,
        _searchQuery,
        _isSearchActive
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val categories = values[0] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val products = values[1] as List<ProductEntity>
        val banner = values[2] as BannerSettingsEntity
        val selectedCatId = values[3] as Long?
        val query = values[4] as String
        val searchActive = values[5] as Boolean

        val validCatId = if (selectedCatId != null && categories.any { it.id == selectedCatId }) {
            selectedCatId
        } else null

        val trimmed = query.trim().lowercase()
        val filtered = products.filter { product ->
            val matchesCategory = validCatId == null || product.categoryId == validCatId
            val matchesQuery = trimmed.isEmpty() ||
                product.title.lowercase().contains(trimmed) ||
                product.sku.lowercase().contains(trimmed) ||
                product.categoryName.lowercase().contains(trimmed) ||
                product.description.lowercase().contains(trimmed)
            matchesCategory && matchesQuery
        }

        CatalogUiState(
            categories = categories,
            allProducts = products,
            filteredProducts = filtered,
            bannerSettings = banner,
            selectedCategoryId = validCatId,
            searchQuery = query,
            isSearchActive = searchActive
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun finishSplash() {
        _showSplash.value = false
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun selectCategoryFilter(categoryId: Long?, switchToHome: Boolean = false) {
        _selectedCategoryId.value = categoryId
        if (switchToHome) {
            _activeTab.value = MainTab.HOME
        }
    }

    fun toggleSearch() {
        val next = !_isSearchActive.value
        _isSearchActive.value = next
        if (!next) {
            _searchQuery.value = ""
        } else {
            _activeTab.value = MainTab.HOME
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openProductDetail(product: ProductEntity?) {
        _selectedDetailProduct.value = product
    }

    fun openAdminPanel(section: AdminSection = AdminSection.DASHBOARD) {
        _editingProduct.value = null
        _adminSection.value = section
        _isAdminOpen.value = true
    }

    fun closeAdminPanel() {
        _editingProduct.value = null
        _isAdminOpen.value = false
        _adminSection.value = AdminSection.DASHBOARD
    }

    fun navigateAdmin(section: AdminSection) {
        if (section != AdminSection.ADD_EDIT_PRODUCT) {
            _editingProduct.value = null
        }
        _adminSection.value = section
    }

    fun startEditProduct(product: ProductEntity) {
        _editingProduct.value = product
        _adminSection.value = AdminSection.ADD_EDIT_PRODUCT
    }

    fun startAddProduct() {
        _editingProduct.value = null
        _adminSection.value = AdminSection.ADD_EDIT_PRODUCT
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch {
            if (product.id == 0L) {
                repository.addProduct(product)
                _feedbackMessage.value = "Product added to catalog"
            } else {
                repository.updateProduct(product)
                _feedbackMessage.value = "Product updated"
            }
            _editingProduct.value = null
            _adminSection.value = AdminSection.MANAGE_PRODUCTS
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            _feedbackMessage.value = "Product deleted"
        }
    }

    fun toggleProductStock(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product.copy(inStock = !product.inStock))
        }
    }

    fun toggleProductFeatured(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateProduct(product.copy(isFeatured = !product.isFeatured))
        }
    }

    fun addCategory(name: String, description: String, iconKey: String) {
        viewModelScope.launch {
            val nextOrder = (catalogState.value.categories.maxOfOrNull { it.sortOrder } ?: -1) + 1
            repository.addCategory(name, description, iconKey, nextOrder)
            _feedbackMessage.value = "Category created"
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.updateCategory(category)
            _feedbackMessage.value = "Category updated"
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            val fallback = catalogState.value.categories.firstOrNull { it.id != category.id }
            repository.deleteCategory(category, fallback)
            if (_selectedCategoryId.value == category.id) {
                _selectedCategoryId.value = null
            }
            _feedbackMessage.value = "Category deleted"
        }
    }

    fun saveBannerSettings(settings: BannerSettingsEntity) {
        viewModelScope.launch {
            repository.saveBannerSettings(settings)
            _feedbackMessage.value = "Banner & store settings saved"
        }
    }

    fun exportPdf(
        context: Context,
        categoryId: Long?,
        includePrices: Boolean
    ) {
        val snapshot = catalogState.value
        val items = if (categoryId == null) {
            snapshot.allProducts
        } else {
            snapshot.allProducts.filter { it.categoryId == categoryId }
        }
        val catLabel = if (categoryId == null) {
            "Full Catalog"
        } else {
            snapshot.categories.firstOrNull { it.id == categoryId }?.name ?: "Selected Category"
        }

        _pdfUiState.value = PdfUiState(isExporting = true)
        viewModelScope.launch {
            val result = CatalogPdfExporter.generateCatalogPdf(
                context = context,
                products = items,
                bannerSettings = snapshot.bannerSettings,
                categoryLabel = catLabel,
                includePrices = includePrices
            )
            result.onSuccess { export ->
                _pdfUiState.value = PdfUiState(isExporting = false, lastResult = export)
                _feedbackMessage.value = "PDF exported (${export.productCount} products)"
            }.onFailure { err ->
                _pdfUiState.value = PdfUiState(
                    isExporting = false,
                    errorMessage = err.message ?: "Failed to generate PDF"
                )
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun clearPdfError() {
        _pdfUiState.value = _pdfUiState.value.copy(errorMessage = null)
    }
}
