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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.BUNDLED_PRODUCT_IMAGES
import com.example.data.CategoryEntity
import com.example.data.DEFAULT_PRODUCT_IMAGE_HOMEWARE
import com.example.data.ProductEntity
import com.example.data.resolveImageModel
import com.example.ui.theme.BrandGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.WhatsAppDeepGreen
import com.example.util.copyUriToInternalStorage

@Composable
fun AdminManageProductsSection(
    products: List<ProductEntity>,
    categories: List<CategoryEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onToggleStock: (ProductEntity) -> Unit,
    onToggleFeatured: (ProductEntity) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var deleteCandidate by remember { mutableStateOf<ProductEntity?>(null) }

    val filtered = remember(products, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) products else products.filter {
            it.title.lowercase().contains(q) ||
                it.sku.lowercase().contains(q) ||
                it.categoryName.lowercase().contains(q)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search products to edit or delete…", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("admin_manage_search")
            )

            if (filtered.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 64.dp, horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No matching products", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (categories.isEmpty()) "Create a category first, then add products."
                        else "Tap the + button below to add a product.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 90.dp, top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { "admin_prod_${it.id}" }) { product ->
                        AdminProductRow(
                            product = product,
                            onEdit = { onEditProduct(product) },
                            onDelete = { deleteCandidate = product },
                            onToggleStock = { onToggleStock(product) },
                            onToggleFeatured = { onToggleFeatured(product) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddProduct,
            containerColor = WhatsAppDeepGreen,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("admin_fab_add_product")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add New Product")
        }
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Delete Product?") },
            text = { Text("Remove \"${target.title}\" from the catalog? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(target)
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
private fun AdminProductRow(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleStock: () -> Unit,
    onToggleFeatured: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(
                    model = resolveImageModel(product.imageRef),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.5.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${product.categoryName}${if (product.sku.isNotBlank()) " • ${product.sku}" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = product.unitLabel.ifBlank { "Standard Pack" },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = WhatsAppDeepGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (product.inStock) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.errorContainer
                            )
                            .clickable(onClick = onToggleStock)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (product.inStock) "In Stock" else "Out of Stock",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (product.inStock) WhatsAppDeepGreen else DangerRed
                        )
                    }
                    IconButton(onClick = onToggleFeatured) {
                        Icon(
                            imageVector = if (product.isFeatured) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Toggle featured",
                            tint = if (product.isFeatured) BrandGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("admin_edit_prod_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit product",
                            tint = WhatsAppDeepGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("admin_delete_prod_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete product",
                            tint = DangerRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddEditProductSection(
    existingProduct: ProductEntity?,
    categories: List<CategoryEntity>,
    onSaveProduct: (ProductEntity) -> Unit,
    onCancel: () -> Unit,
    onQuickAddCategory: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var title by remember(existingProduct?.id) { mutableStateOf(existingProduct?.title ?: "") }
    var sku by remember(existingProduct?.id) { mutableStateOf(existingProduct?.sku ?: "") }
    var wholesaleText by remember(existingProduct?.id) {
        mutableStateOf(
            if (existingProduct != null && existingProduct.wholesalePrice > 0) {
                existingProduct.wholesalePrice.toString().removeSuffix(".0")
            } else ""
        )
    }
    var retailText by remember(existingProduct?.id) {
        mutableStateOf(
            if (existingProduct != null && existingProduct.retailPrice > 0) {
                existingProduct.retailPrice.toString().removeSuffix(".0")
            } else ""
        )
    }
    var unitLabel by remember(existingProduct?.id) { mutableStateOf(existingProduct?.unitLabel ?: "MOQ 10 Units") }
    var description by remember(existingProduct?.id) { mutableStateOf(existingProduct?.description ?: "") }
    var imageRef by remember(existingProduct?.id) {
        mutableStateOf(existingProduct?.imageRef ?: DEFAULT_PRODUCT_IMAGE_HOMEWARE)
    }
    var inStock by remember(existingProduct?.id) { mutableStateOf(existingProduct?.inStock ?: true) }
    var isFeatured by remember(existingProduct?.id) { mutableStateOf(existingProduct?.isFeatured ?: false) }

    var selectedCategoryId by remember(existingProduct?.id, categories) {
        mutableStateOf(
            existingProduct?.categoryId?.takeIf { id -> categories.any { it.id == id } }
                ?: categories.firstOrNull()?.id
                ?: 0L
        )
    }
    var categoryExpanded by remember { mutableStateOf(false) }
    var showQuickCatDialog by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }

    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyUriToInternalStorage(context, uri, "prod")?.let { savedPath ->
                imageRef = savedPath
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
        // Product Image Preview + Picker
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Product Image", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = resolveImageModel(imageRef),
                    contentDescription = "Selected product image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.6f)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pick_product_image")
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Pick Photo from Gallery")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Or choose a studio image:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(BUNDLED_PRODUCT_IMAGES, key = { it.first }) { (ref, label) ->
                        val isSelected = imageRef == ref
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { imageRef = ref }
                        ) {
                            AsyncImage(
                                model = resolveImageModel(ref),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) WhatsAppDeepGreen else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                            )
                            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Core Product Details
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
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text("Product Title *") },
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_title_input")
                )

                if (categories.isEmpty()) {
                    OutlinedButton(
                        onClick = { showQuickCatDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create First Category")
                    }
                } else {
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: "Select category",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        selectedCategoryId = cat.id
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it },
                        label = { Text("SKU Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it },
                        label = { Text("Unit / MOQ") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Specifications & Description") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Available in Stock", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = inStock,
                        onCheckedChange = { inStock = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppDeepGreen)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pin as Featured Item", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = WhatsAppDeepGreen)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        titleError = "Please enter a product title"
                        return@Button
                    }
                    val cat = selectedCategory ?: run {
                        showQuickCatDialog = true
                        return@Button
                    }
                    val product = (existingProduct ?: ProductEntity(
                        title = trimmedTitle,
                        categoryId = cat.id,
                        categoryName = cat.name
                    )).copy(
                        title = trimmedTitle,
                        sku = sku.trim(),
                        categoryId = cat.id,
                        categoryName = cat.name,
                        wholesalePrice = wholesaleText.toDoubleOrNull() ?: 0.0,
                        retailPrice = retailText.toDoubleOrNull() ?: 0.0,
                        unitLabel = unitLabel.trim().ifBlank { "Per Unit" },
                        description = description.trim(),
                        imageRef = imageRef,
                        inStock = inStock,
                        isFeatured = isFeatured
                    )
                    onSaveProduct(product)
                },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppDeepGreen),
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("save_product_button")
            ) {
                Text(if (existingProduct == null) "Publish Product" else "Save Changes")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showQuickCatDialog) {
        CategoryFormDialog(
            existing = null,
            onDismiss = { showQuickCatDialog = false },
            onSave = { name, desc, icon ->
                onQuickAddCategory(name, desc, icon)
                showQuickCatDialog = false
            }
        )
    }
}
