package com.example.ui.screens.admin

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BannerSettingsEntity
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.ui.AdminSection
import com.example.ui.CatalogUiState
import com.example.ui.PdfUiState
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.WhatsAppDeepGreen

@Composable
fun AdminPanelScreen(
    catalogState: CatalogUiState,
    adminSection: AdminSection,
    editingProduct: ProductEntity?,
    pdfUiState: PdfUiState,
    onNavigateSection: (AdminSection) -> Unit,
    onCloseAdmin: () -> Unit,
    onStartAddProduct: () -> Unit,
    onStartEditProduct: (ProductEntity) -> Unit,
    onSaveProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onToggleStock: (ProductEntity) -> Unit,
    onToggleFeatured: (ProductEntity) -> Unit,
    onAddCategory: (String, String, String) -> Unit,
    onUpdateCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit,
    onExportPdf: (Long?, Boolean) -> Unit,
    onSaveBannerSettings: (BannerSettingsEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val handleBack = {
        if (adminSection == AdminSection.DASHBOARD) {
            onCloseAdmin()
        } else if (adminSection == AdminSection.ADD_EDIT_PRODUCT && editingProduct != null) {
            onNavigateSection(AdminSection.MANAGE_PRODUCTS)
        } else {
            onNavigateSection(AdminSection.DASHBOARD)
        }
    }

    BackHandler(onBack = handleBack)

    val titleText = when (adminSection) {
        AdminSection.DASHBOARD -> stringResource(R.string.admin_panel_title)
        AdminSection.MANAGE_PRODUCTS -> stringResource(R.string.admin_manage_products)
        AdminSection.ADD_EDIT_PRODUCT -> if (editingProduct == null) {
            stringResource(R.string.admin_add_product)
        } else {
            "Edit Product"
        }
        AdminSection.CATEGORIES -> stringResource(R.string.admin_categories)
        AdminSection.PDF_EXPORT -> stringResource(R.string.admin_pdf_export)
        AdminSection.BANNER_CUSTOMIZATION -> stringResource(R.string.admin_banner)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .testTag("admin_panel_screen")
    ) {
        Surface(
            color = WhatsAppDeepGreen,
            contentColor = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(54.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = handleBack,
                    modifier = Modifier.testTag("admin_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.5.sp),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = "FNR Enterprise • Retail & Wholesale",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = BrandGoldSoft
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            when (adminSection) {
                AdminSection.DASHBOARD -> AdminDashboardContent(
                    catalogState = catalogState,
                    onManageProducts = { onNavigateSection(AdminSection.MANAGE_PRODUCTS) },
                    onAddProduct = onStartAddProduct,
                    onCategories = { onNavigateSection(AdminSection.CATEGORIES) },
                    onPdfExport = { onNavigateSection(AdminSection.PDF_EXPORT) },
                    onBannerCustomization = { onNavigateSection(AdminSection.BANNER_CUSTOMIZATION) }
                )

                AdminSection.MANAGE_PRODUCTS -> AdminManageProductsSection(
                    products = catalogState.allProducts,
                    categories = catalogState.categories,
                    onAddProduct = onStartAddProduct,
                    onEditProduct = onStartEditProduct,
                    onDeleteProduct = onDeleteProduct,
                    onToggleStock = onToggleStock,
                    onToggleFeatured = onToggleFeatured
                )

                AdminSection.ADD_EDIT_PRODUCT -> AdminAddEditProductSection(
                    existingProduct = editingProduct,
                    categories = catalogState.categories,
                    onSaveProduct = onSaveProduct,
                    onCancel = handleBack,
                    onQuickAddCategory = onAddCategory
                )

                AdminSection.CATEGORIES -> AdminCategoriesSection(
                    categories = catalogState.categories,
                    products = catalogState.allProducts,
                    onAddCategory = onAddCategory,
                    onUpdateCategory = onUpdateCategory,
                    onDeleteCategory = onDeleteCategory
                )

                AdminSection.PDF_EXPORT -> AdminPdfExportSection(
                    categories = catalogState.categories,
                    products = catalogState.allProducts,
                    pdfUiState = pdfUiState,
                    onExportPdf = onExportPdf
                )

                AdminSection.BANNER_CUSTOMIZATION -> AdminBannerCustomizationSection(
                    currentSettings = catalogState.bannerSettings,
                    onSaveSettings = onSaveBannerSettings
                )
            }
        }
    }
}

@Composable
private fun AdminDashboardContent(
    catalogState: CatalogUiState,
    onManageProducts: () -> Unit,
    onAddProduct: () -> Unit,
    onCategories: () -> Unit,
    onPdfExport: () -> Unit,
    onBannerCustomization: () -> Unit
) {
    val inStockCount = catalogState.allProducts.count { it.inStock }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "stats_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminStatCard(
                    value = catalogState.allProducts.size.toString(),
                    label = "Products",
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    value = catalogState.categories.size.toString(),
                    label = "Categories",
                    modifier = Modifier.weight(1f)
                )
                AdminStatCard(
                    value = inStockCount.toString(),
                    label = "In Stock",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "section_heading") {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Management Tools",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        item(key = "menu_manage_products") {
            AdminMenuCard(
                icon = Icons.Outlined.Inventory2,
                title = stringResource(R.string.admin_manage_products),
                subtitle = "Edit specs, SKUs, stock status, or remove items",
                badge = "${catalogState.allProducts.size}",
                onClick = onManageProducts,
                testTag = "admin_menu_manage_products"
            )
        }

        item(key = "menu_add_product") {
            AdminMenuCard(
                icon = Icons.Outlined.AddBox,
                title = stringResource(R.string.admin_add_product),
                subtitle = "Upload photo and publish a new wholesale item",
                badge = null,
                onClick = onAddProduct,
                testTag = "admin_menu_add_product"
            )
        }

        item(key = "menu_categories") {
            AdminMenuCard(
                icon = Icons.Outlined.Category,
                title = stringResource(R.string.admin_categories),
                subtitle = "Create, rename, organize, or remove categories",
                badge = "${catalogState.categories.size}",
                onClick = onCategories,
                testTag = "admin_menu_categories"
            )
        }

        item(key = "menu_pdf_export") {
            AdminMenuCard(
                icon = Icons.Outlined.PictureAsPdf,
                title = stringResource(R.string.admin_pdf_export),
                subtitle = "Generate and share a branded product catalog PDF",
                badge = "PDF",
                onClick = onPdfExport,
                testTag = "admin_menu_pdf_export"
            )
        }

        item(key = "menu_banner") {
            AdminMenuCard(
                icon = Icons.Outlined.ViewCarousel,
                title = stringResource(R.string.admin_banner),
                subtitle = "Customize hero banner, theme, phone & WhatsApp number",
                badge = if (catalogState.bannerSettings.isVisible) "ON" else "OFF",
                onClick = onBannerCustomization,
                testTag = "admin_menu_banner"
            )
        }

        item(key = "local_notice") {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.local_storage_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = WhatsAppDeepGreen
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String?,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = WhatsAppDeepGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = WhatsAppDeepGreen
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
