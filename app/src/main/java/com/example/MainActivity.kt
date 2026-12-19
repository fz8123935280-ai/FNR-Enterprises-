package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FnrViewModel
import com.example.ui.MainTab
import com.example.ui.components.CompactHeader
import com.example.ui.components.FnrBottomNavBar
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeCatalogScreen
import com.example.ui.screens.ProductDetailBottomSheet
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.theme.FnrEnterpriseTheme
import com.example.util.launchDialer
import com.example.util.launchShareApp
import com.example.util.launchWhatsAppOrder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FnrEnterpriseTheme {
                FnrEnterpriseApp()
            }
        }
    }
}

@Composable
fun FnrEnterpriseApp(
    viewModel: FnrViewModel = viewModel()
) {
    val context = LocalContext.current
    val showSplash by viewModel.showSplash.collectAsStateWithLifecycle()
    val catalogState by viewModel.catalogState.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isAdminOpen by viewModel.isAdminOpen.collectAsStateWithLifecycle()
    val adminSection by viewModel.adminSection.collectAsStateWithLifecycle()
    val editingProduct by viewModel.editingProduct.collectAsStateWithLifecycle()
    val selectedDetailProduct by viewModel.selectedDetailProduct.collectAsStateWithLifecycle()
    val pdfUiState by viewModel.pdfUiState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            val useDarkIcons = !showSplash && !isAdminOpen
            controller.isAppearanceLightStatusBars = useDarkIcons
            controller.isAppearanceLightNavigationBars = !showSplash
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 450),
        label = "splash_crossfade"
    ) { splash ->
        if (splash) {
            SplashScreen(onFinished = { viewModel.finishSplash() })
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    containerColor = Color.White,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        if (!isAdminOpen) {
                            CompactHeader(
                                showSearchBar = activeTab == MainTab.HOME,
                                searchQuery = catalogState.searchQuery,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onOpenAdmin = { viewModel.openAdminPanel() }
                            )
                        }
                    },
                    bottomBar = {
                        if (!isAdminOpen) {
                            // Exact 4-item order:
                            // 1. Home (fixed)
                            // 2. Call (where Categories was)
                            // 3. Categories (where Share App was)
                            // 4. Share App (where Call was)
                            FnrBottomNavBar(
                                activeTab = activeTab,
                                onHomeClick = {
                                    viewModel.selectCategoryFilter(null)
                                    viewModel.selectTab(MainTab.HOME)
                                },
                                onCallClick = {
                                    launchDialer(context, catalogState.bannerSettings.phoneNumber)
                                },
                                onCategoriesClick = { viewModel.selectTab(MainTab.CATEGORIES) },
                                onShareAppClick = {
                                    launchShareApp(context, catalogState.bannerSettings.shareMessage)
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    if (isAdminOpen) {
                        AdminPanelScreen(
                            catalogState = catalogState,
                            adminSection = adminSection,
                            editingProduct = editingProduct,
                            pdfUiState = pdfUiState,
                            onNavigateSection = { viewModel.navigateAdmin(it) },
                            onCloseAdmin = { viewModel.closeAdminPanel() },
                            onStartAddProduct = { viewModel.startAddProduct() },
                            onStartEditProduct = { viewModel.startEditProduct(it) },
                            onSaveProduct = { viewModel.saveProduct(it) },
                            onDeleteProduct = { viewModel.deleteProduct(it) },
                            onToggleStock = { viewModel.toggleProductStock(it) },
                            onToggleFeatured = { viewModel.toggleProductFeatured(it) },
                            onAddCategory = { name, desc, icon -> viewModel.addCategory(name, desc, icon) },
                            onUpdateCategory = { viewModel.updateCategory(it) },
                            onDeleteCategory = { viewModel.deleteCategory(it) },
                            onExportPdf = { catId, includePrices ->
                                viewModel.exportPdf(context, catId, includePrices)
                            },
                            onSaveBannerSettings = { viewModel.saveBannerSettings(it) },
                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                        )
                    } else {
                        if (activeTab == MainTab.CATEGORIES) {
                            BackHandler {
                                viewModel.selectCategoryFilter(null)
                                viewModel.selectTab(MainTab.HOME)
                            }
                        }
                        AnimatedContent(
                            targetState = activeTab,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(180)) },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            label = "main_tab_transition"
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeCatalogScreen(
                                    state = catalogState,
                                    onProductClick = { viewModel.openProductDetail(it) },
                                    onOrderClick = { product ->
                                        launchWhatsAppOrder(
                                            context = context,
                                            whatsappNumber = catalogState.bannerSettings.whatsappNumber,
                                            product = product
                                        )
                                    }
                                )

                                MainTab.CATEGORIES -> CategoriesScreen(
                                    categories = catalogState.categories,
                                    products = catalogState.allProducts,
                                    onCategorySelected = { catId ->
                                        viewModel.selectCategoryFilter(catId, switchToHome = true)
                                    }
                                )
                            }
                        }
                    }
                }

                selectedDetailProduct?.let { product ->
                    ProductDetailBottomSheet(
                        product = product,
                        onDismiss = { viewModel.openProductDetail(null) },
                        onOrderClick = {
                            launchWhatsAppOrder(
                                context = context,
                                whatsappNumber = catalogState.bannerSettings.whatsappNumber,
                                product = it
                            )
                        }
                    )
                }
            }
        }
    }
}
