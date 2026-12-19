package com.example.ui.screens.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.BANNER_THEME_PRESETS
import com.example.data.BUNDLED_PRODUCT_IMAGES
import com.example.data.BannerSettingsEntity
import com.example.data.CATEGORY_ICON_KEYS
import com.example.data.CategoryEntity
import com.example.data.ProductEntity
import com.example.data.resolveImageModel
import com.example.ui.PdfUiState
import com.example.ui.components.HeroBannerCard
import com.example.ui.components.categoryIconVector
import com.example.ui.theme.DangerRed
import com.example.ui.theme.WhatsAppDeepGreen
import com.example.util.CatalogPdfExporter
import com.example.util.copyUriToInternalStorage

@Composable
fun AdminCategoriesSection(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    onAddCategory: (String, String, String) -> Unit,
    onUpdateCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    val countMap = remember(products) { products.groupingBy { it.categoryId }.eachCount() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<CategoryEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(categories, key = { "admin_cat_${it.id}" }) { cat ->
                val count = countMap[cat.id] ?: 0
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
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
                                imageVector = categoryIconVector(cat.iconKey),
                                contentDescription = cat.name,
                                tint = WhatsAppDeepGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium)
                            if (cat.description.isNotBlank()) {
                                Text(
                                    cat.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Text(
                                if (count == 1) "1 product" else "$count products",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = WhatsAppDeepGreen
                            )
                        }
                        IconButton(onClick = { editingCategory = cat }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit category", tint = WhatsAppDeepGreen, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { deleteCandidate = cat }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete category", tint = DangerRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = WhatsAppDeepGreen,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("admin_fab_add_category")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add Category")
        }
    }

    if (showCreateDialog) {
        CategoryFormDialog(
            existing = null,
            onDismiss = { showCreateDialog = false },
            onSave = { name, desc, icon ->
                onAddCategory(name, desc, icon)
                showCreateDialog = false
            }
        )
    }

    editingCategory?.let { cat ->
        CategoryFormDialog(
            existing = cat,
            onDismiss = { editingCategory = null },
            onSave = { name, desc, icon ->
                onUpdateCategory(cat.copy(name = name, description = desc, iconKey = icon))
                editingCategory = null
            }
        )
    }

    deleteCandidate?.let { target ->
        val affected = countMap[target.id] ?: 0
        val hasFallback = categories.any { it.id != target.id }
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = {
                Text(
                    when {
                        affected == 0 -> "This category is empty and will be removed."
                        hasFallback -> "$affected product(s) will be reassigned to another category."
                        else -> "This is the last category. Its $affected product(s) will also be removed."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(target)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CategoryFormDialog(
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var iconKey by remember(existing?.id) { mutableStateOf(existing?.iconKey ?: "inventory") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Category Name *") },
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Icon", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CATEGORY_ICON_KEYS, key = { it.first }) { (key, label) ->
                        val selected = iconKey == key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) WhatsAppDeepGreen else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { iconKey = key }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = categoryIconVector(key),
                                contentDescription = label,
                                tint = if (selected) WhatsAppDeepGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        error = "Name is required"
                    } else {
                        onSave(trimmed, description.trim(), iconKey)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppDeepGreen)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AdminPdfExportSection(
    categories: List<CategoryEntity>,
    products: List<ProductEntity>,
    pdfUiState: PdfUiState,
    onExportPdf: (Long?, Boolean) -> Unit
) {
    val context = LocalContext.current
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }

    val selectedCount = remember(products, selectedCategoryId) {
        if (selectedCategoryId == null) products.size else products.count { it.categoryId == selectedCategoryId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            tint = WhatsAppDeepGreen
                        )
                    }
                    Column {
                        Text("Branded Catalog PDF", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Exports A4 print-ready brochure with thumbnails & contact details",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("Select Scope", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "pdf_all") {
                        FilterChip(
                            selected = selectedCategoryId == null,
                            onClick = { selectedCategoryId = null },
                            label = { Text("Full Catalog (${products.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WhatsAppDeepGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(categories, key = { "pdf_cat_${it.id}" }) { cat ->
                        val catCount = products.count { it.categoryId == cat.id }
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text("${cat.name} ($catCount)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WhatsAppDeepGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Button(
                    onClick = { onExportPdf(selectedCategoryId, false) },
                    enabled = !pdfUiState.isExporting && selectedCount > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppDeepGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("generate_pdf_button")
                ) {
                    if (pdfUiState.isExporting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating PDF…")
                    } else {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate PDF ($selectedCount products)")
                    }
                }

                if (pdfUiState.errorMessage != null) {
                    Text(
                        text = pdfUiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = DangerRed
                    )
                }
            }
        }

        pdfUiState.lastResult?.let { result ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = WhatsAppDeepGreen
                        )
                        Column {
                            Text(
                                "PDF Ready: ${result.categoryLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = WhatsAppDeepGreen
                            )
                            Text(
                                "${result.productCount} products • ${result.pageCount} page(s) • ${result.file.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { CatalogPdfExporter.viewPdf(context, result.uri) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open")
                        }
                        Button(
                            onClick = {
                                CatalogPdfExporter.sharePdf(
                                    context,
                                    result.uri,
                                    "FNR Enterprise — ${result.categoryLabel}"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppDeepGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share PDF")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBannerCustomizationSection(
    currentSettings: BannerSettingsEntity,
    onSaveSettings: (BannerSettingsEntity) -> Unit
) {
    val context = LocalContext.current
    var headline by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.headline) }
    var subtitle by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.subtitle) }
    var badgeText by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.badgeText) }
    var ctaLabel by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.ctaLabel) }
    var imageRef by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.imageRef) }
    var themeKey by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.themeKey) }
    var isVisible by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.isVisible) }
    var phoneNumber by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.phoneNumber) }
    var whatsappNumber by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.whatsappNumber) }
    var shareMessage by remember(currentSettings.updatedAt) { mutableStateOf(currentSettings.shareMessage) }

    val preview = BannerSettingsEntity(
        headline = headline.ifBlank { "FNR Enterprise Catalog" },
        subtitle = subtitle,
        badgeText = badgeText,
        ctaLabel = ctaLabel,
        imageRef = imageRef,
        themeKey = themeKey,
        isVisible = isVisible,
        phoneNumber = phoneNumber,
        whatsappNumber = whatsappNumber,
        shareMessage = shareMessage
    )

    val bannerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyUriToInternalStorage(context, uri, "banner")?.let { path ->
                imageRef = path
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Live Banner Preview", style = MaterialTheme.typography.titleSmall)
        Text(
            text = "Hero banner is removed from the Home screen so products sit directly below the header.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        HeroBannerCard(banner = preview, onBannerClick = {})

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Show Banner on Home", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = isVisible,
                        onCheckedChange = { isVisible = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppDeepGreen)
                    )
                }

                OutlinedTextField(
                    value = badgeText,
                    onValueChange = { badgeText = it },
                    label = { Text("Badge Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text("Banner Headline") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("banner_headline_input")
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Banner Subtitle") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ctaLabel,
                    onValueChange = { ctaLabel = it },
                    label = { Text("CTA Button Text") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Banner Color Theme", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BANNER_THEME_PRESETS, key = { it.key }) { preset ->
                        val selected = themeKey == preset.key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { themeKey = preset.key }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.hex))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(preset.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        bannerPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Custom Banner Photo")
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BUNDLED_PRODUCT_IMAGES, key = { "banner_${it.first}" }) { (ref, label) ->
                        val isSelected = imageRef == ref
                        AsyncImage(
                            model = resolveImageModel(ref),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 76.dp, height = 46.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) WhatsAppDeepGreen else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { imageRef = ref }
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Store Contact & Share Settings", style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Call Button Phone Number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = whatsappNumber,
                    onValueChange = { whatsappNumber = it },
                    label = { Text("WhatsApp Order Number (with country code)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shareMessage,
                    onValueChange = { shareMessage = it },
                    label = { Text("Share App Message") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = { onSaveSettings(preview) },
            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppDeepGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_banner_button")
        ) {
            Text("Save Banner & Store Settings")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
