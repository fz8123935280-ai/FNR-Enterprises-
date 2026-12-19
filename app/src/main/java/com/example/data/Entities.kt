package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R
import java.io.File

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val iconKey: String = "inventory",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sku: String = "",
    val categoryId: Long,
    val categoryName: String,
    val retailPrice: Double = 0.0,
    val wholesalePrice: Double = 0.0,
    val unitLabel: String = "Per Unit",
    val description: String = "",
    val imageRef: String = DEFAULT_PRODUCT_IMAGE_HOMEWARE,
    val inStock: Boolean = true,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "banner_settings")
data class BannerSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val headline: String = "Direct Wholesale & Retail Supply",
    val subtitle: String = "Bulk rates on fast-moving goods with instant WhatsApp ordering.",
    val badgeText: String = "FNR TRADE CATALOG",
    val ctaLabel: String = "Order Bulk",
    val imageRef: String = DEFAULT_BANNER_IMAGE,
    val themeKey: String = "forest",
    val isVisible: Boolean = false,
    val phoneNumber: String = "+919876543210",
    val whatsappNumber: String = "+919876543210",
    val shareMessage: String = "Explore FNR Enterprise Retail & Wholesale catalog for quality products. Contact us on WhatsApp or call us to place your order!",
    val updatedAt: Long = System.currentTimeMillis()
)

const val DEFAULT_BANNER_IMAGE = "res:img_hero_banner"
const val DEFAULT_PRODUCT_IMAGE_ELECTRONICS = "res:img_prod_electronics"
const val DEFAULT_PRODUCT_IMAGE_HOMEWARE = "res:img_prod_homeware"
const val DEFAULT_PRODUCT_IMAGE_ESSENTIALS = "res:img_prod_essentials"

val BUNDLED_PRODUCT_IMAGES = listOf(
    DEFAULT_PRODUCT_IMAGE_HOMEWARE to "Homeware",
    DEFAULT_PRODUCT_IMAGE_ELECTRONICS to "Electronics",
    DEFAULT_PRODUCT_IMAGE_ESSENTIALS to "Essentials",
    DEFAULT_BANNER_IMAGE to "Showroom"
)

fun resolveDrawableRes(imageRef: String): Int? = when (imageRef) {
    DEFAULT_BANNER_IMAGE -> R.drawable.img_hero_banner
    DEFAULT_PRODUCT_IMAGE_ELECTRONICS -> R.drawable.img_prod_electronics
    DEFAULT_PRODUCT_IMAGE_HOMEWARE -> R.drawable.img_prod_homeware
    DEFAULT_PRODUCT_IMAGE_ESSENTIALS -> R.drawable.img_prod_essentials
    "res:img_fnr_logo" -> R.drawable.img_fnr_logo
    else -> null
}

fun resolveImageModel(imageRef: String): Any {
    resolveDrawableRes(imageRef)?.let { return it }
    if (imageRef.startsWith("file://")) {
        val path = imageRef.removePrefix("file://")
        val f = File(path)
        if (f.exists()) return f
    }
    val f = File(imageRef)
    if (f.exists()) return f
    return R.drawable.img_prod_homeware
}

data class BannerThemePreset(
    val key: String,
    val label: String,
    val hex: Long
)

val BANNER_THEME_PRESETS = listOf(
    BannerThemePreset("forest", "Deep Green", 0xFF075E54),
    BannerThemePreset("emerald", "Forest Dark", 0xFF04342C),
    BannerThemePreset("slate", "Royal Slate", 0xFF1B3042),
    BannerThemePreset("charcoal", "Charcoal", 0xFF26292B),
    BannerThemePreset("bronze", "Olive Trade", 0xFF334229)
)

val CATEGORY_ICON_KEYS = listOf(
    "devices" to "Electronics",
    "kitchen" to "Homeware",
    "spa" to "Essentials",
    "inventory" to "Wholesale",
    "local_shipping" to "Logistics",
    "storefront" to "Retail"
)
