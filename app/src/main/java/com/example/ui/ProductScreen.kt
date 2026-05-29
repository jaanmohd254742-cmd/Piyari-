package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.isSystemInDarkTheme
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Product
import java.text.DecimalFormat

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(
    viewModel: ProductViewModel,
    modifier: Modifier = Modifier
) {
    val products by viewModel.productsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    var showAddEditDialog by remember { mutableStateOf<Product?>(null) } // Non-null means edit, empty Product with empty fields means add
    var showDeleteConfirmDialog by remember { mutableStateOf<Product?>(null) }
    var selectForAdd by remember { mutableStateOf(false) } // Add state flag
    var showSortMenu by remember { mutableStateOf(false) }

    // Aggregate statistics
    val totalProductsCount = products.size
    val totalInventoryValue = products.sumOf { it.price }
    val distinctCategoriesCount = products.map { it.category.lowercase() }.distinct().size

    val decimalFormat = remember { DecimalFormat("#,##0.00") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { selectForAdd = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .testTag("add_product_fab")
                    .navigationBarsPadding()
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Product",
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Product List",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Offline Inventory Control",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                // Sorting Trigger Button
                Box {
                    IconButton(
                        onClick = { showSortMenu = true },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sort,
                            contentDescription = "Sort Products"
                        )
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Newest First") },
                            onClick = {
                                viewModel.setSortOption(ProductSortOption.NEWEST)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.Schedule, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Name: A to Z") },
                            onClick = {
                                viewModel.setSortOption(ProductSortOption.NAME_ASC)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.SortByAlpha, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Name: Z to A") },
                            onClick = {
                                viewModel.setSortOption(ProductSortOption.NAME_DESC)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.SortByAlpha, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: Low to High") },
                            onClick = {
                                viewModel.setSortOption(ProductSortOption.PRICE_ASC)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Price: High to Low") },
                            onClick = {
                                viewModel.setSortOption(ProductSortOption.PRICE_DESC)
                                showSortMenu = false
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.TrendingDown, contentDescription = null)
                            }
                        )
                    }
                }
            }

            // Summary Dashboard Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Total Value segment
                        Column {
                            Text(
                                text = "VALUE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "₹${decimalFormat.format(totalInventoryValue)}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Total products segment
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "PRODUCTS",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$totalProductsCount",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Categories segment
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CATEGORIES",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "$distinctCategoriesCount",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Connected chart visualization
                    SummaryDashboardChart(
                        products = products,
                        selectedCategory = selectedCategory,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Search Bar & Filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                // Search Input Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("search_bar_input"),
                    placeholder = { Text("Search products...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Scrollable category filter list
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == "All",
                            onClick = { viewModel.setSelectedCategory("All") },
                            label = { Text("All") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.List,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                    items(categories) { categoryName ->
                        val isSelected = selectedCategory.lowercase() == categoryName.lowercase()
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setSelectedCategory(categoryName) },
                            label = { Text(categoryName) },
                            leadingIcon = {
                                Icon(
                                    imageVector = getCategoryIcon(categoryName),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            // Product List
            AnimatedContent(
                targetState = products.isEmpty(),
                transitionSpec = {
                    fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                },
                label = "ProductListLayoutState"
            ) { isEmpty ->
                if (isEmpty) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (searchQuery.isNotEmpty()) Icons.Rounded.SearchOff else Icons.Rounded.Inventory,
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No products matched your search" else "No products found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try checking your spelling or search terms." else "Create your first product using the plus action below.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(products, key = { it.id }) { product ->
                            ProductRow(
                                product = product,
                                format = decimalFormat,
                                onEditClick = { showAddEditDialog = product },
                                onDeleteClick = { showDeleteConfirmDialog = product },
                                modifier = Modifier
                                    .animateItemPlacement()
                                    .testTag("product_card_${product.id}")
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal adding dialog
    if (selectForAdd) {
        AddEditProductDialog(
            product = null,
            categories = categories,
            onDismiss = { selectForAdd = false },
            onConfirm = { name, price, category ->
                viewModel.addProduct(name, price, category)
                selectForAdd = false
            }
        )
    }

    // Modal editing dialog
    showAddEditDialog?.let { product ->
        AddEditProductDialog(
            product = product,
            categories = categories,
            onDismiss = { showAddEditDialog = null },
            onConfirm = { name, price, category ->
                viewModel.updateProduct(
                    product.copy(
                        name = name,
                        price = price,
                        category = category
                    )
                )
                showAddEditDialog = null
            }
        )
    }

    // Delete confirm dialogue
    showDeleteConfirmDialog?.let { product ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete Product") },
            text = {
                Text("Are you sure you want to delete \"${product.name}\"? This record cannot be recovered.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(product)
                        showDeleteConfirmDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProductRow(
    product: Product,
    format: DecimalFormat,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual Category Icon with beautiful background color matched to categorisation
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(getCategoryColor(product.category)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(product.category),
                    contentDescription = product.category,
                    modifier = Modifier.size(26.dp),
                    tint = getCategoryTint(product.category)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text information stack
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                // Category pill badge
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Price & Actions block
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "₹${format.format(product.price)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_product_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit product info",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                        )
                    }

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_product_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete product",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditProductDialog(
    product: Product?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var priceStr by remember { mutableStateOf(product?.price?.let { if (it == 0.0) "" else it.toString() } ?: "") }
    var category by remember { mutableStateOf(product?.category ?: "") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (product == null) "Add New Product" else "Edit Product Details",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Name text input field
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError != null && it.isNotBlank()) nameError = null
                    },
                    label = { Text("Product Name") },
                    placeholder = { Text("e.g. Fresh Milk") },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_name_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Price text input field
                OutlinedTextField(
                    value = priceStr,
                    onValueChange = {
                        priceStr = it
                        if (priceError != null) priceError = null
                    },
                    label = { Text("Price (₹)") },
                    placeholder = { Text("e.g. 199.00") },
                    isError = priceError != null,
                    supportingText = priceError?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_price_input"),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                // Category selection & text input field
                Column {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {
                            category = it
                            if (categoryError != null && it.isNotBlank()) categoryError = null
                        },
                        label = { Text("Category") },
                        placeholder = { Text("e.g. Dairy, Bakery") },
                        isError = categoryError != null,
                        supportingText = categoryError?.let { { Text(it) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("product_category_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Suggestion pills of categories
                    Text(
                        text = "Suggested Categories:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { suggestion ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (category.lowercase() == suggestion.lowercase())
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    )
                                    .clickable {
                                        category = suggestion
                                        if (categoryError != null) categoryError = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (category.lowercase() == suggestion.lowercase())
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val isNameBlank = name.isBlank()
                    val priceVal = priceStr.toDoubleOrNull()
                    val isPriceInvalid = priceVal == null || priceVal < 0
                    val isCategoryBlank = category.isBlank()

                    if (isNameBlank) nameError = "Product name cannot be empty"
                    if (isPriceInvalid) priceError = "Enter a valid positive price"
                    if (isCategoryBlank) categoryError = "Category is required"

                    if (!isNameBlank && !isPriceInvalid && !isCategoryBlank) {
                        onConfirm(name, priceVal ?: 0.0, category)
                    }
                },
                modifier = Modifier.testTag("save_product_button")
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

// FlowRow implementation for dialog suggested lists
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0)) }
        val layoutWidth = constraints.maxWidth
        val rows = mutableListOf<List<androidx.compose.ui.layout.Placeable>>()
        var currentRow = mutableListOf<androidx.compose.ui.layout.Placeable>()
        var currentRowWidth = 0

        placeables.forEach { placeable ->
            val spacing = 8.dp.roundToPx()
            if (currentRowWidth + placeable.width + spacing > layoutWidth && currentRow.isNotEmpty()) {
                rows.add(currentRow)
                currentRow = mutableListOf()
                currentRowWidth = 0
            }
            currentRow.add(placeable)
            currentRowWidth += placeable.width + spacing
        }
        if (currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }

        var totalHeight = 0
        val rowHeights = rows.map { row ->
            val height = row.maxOfOrNull { it.height } ?: 0
            totalHeight += height + 8.dp.roundToPx()
            height
        }

        layout(layoutWidth, maxOf(totalHeight - 8.dp.roundToPx(), 0)) {
            var y = 0
            rows.forEachIndexed { index, row ->
                var x = 0
                val rowHeight = rowHeights[index]
                row.forEach { placeable ->
                    placeable.placeRelative(x, y + (rowHeight - placeable.height) / 2)
                    x += placeable.width + 8.dp.roundToPx()
                }
                y += rowHeight + 8.dp.roundToPx()
            }
        }
    }
}

// Standard maps icons to products
@Composable
fun getCategoryIcon(category: String): ImageVector {
    return when (category.trim().lowercase()) {
        "dairy" -> Icons.Rounded.Egg
        "bakery" -> Icons.Rounded.BreakfastDining
        "produce" -> Icons.Rounded.Eco
        "pantry" -> Icons.Rounded.Kitchen
        "beverages" -> Icons.Rounded.Coffee
        "snacks" -> Icons.Rounded.Cookie
        else -> Icons.Rounded.ShoppingBag
    }
}

// Color maps for modern styling
@Composable
fun getCategoryColor(category: String): Color {
    val isDark = isSystemInDarkTheme()
    return when (category.trim().lowercase()) {
        "dairy" -> if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.45f) else Color(0xFFE0F2FE)
        "bakery" -> if (isDark) Color(0xFF78350F).copy(alpha = 0.45f) else Color(0xFFFEF3C7)
        "produce" -> if (isDark) Color(0xFF064E3B).copy(alpha = 0.45f) else Color(0xFFD1FAE5)
        "pantry" -> if (isDark) Color(0xFF581C87).copy(alpha = 0.45f) else Color(0xFFF3E8FF)
        "beverages" -> if (isDark) Color(0xFF164E63).copy(alpha = 0.45f) else Color(0xFFECFEFF)
        "snacks" -> if (isDark) Color(0xFF831843).copy(alpha = 0.45f) else Color(0xFFFCE7F3)
        else -> if (isDark) Color(0xFF334155).copy(alpha = 0.45f) else Color(0xFFF1F5F9)
    }
}

// Icon tints mapped
@Composable
fun getCategoryTint(category: String): Color {
    val isDark = isSystemInDarkTheme()
    return when (category.trim().lowercase()) {
        "dairy" -> if (isDark) Color(0xFF60A5FA) else Color(0xFF0284C7)
        "bakery" -> if (isDark) Color(0xFFF59E0B) else Color(0xFFD97706)
        "produce" -> if (isDark) Color(0xFF34D399) else Color(0xFF059669)
        "pantry" -> if (isDark) Color(0xFFC084FC) else Color(0xFF9333EA)
        "beverages" -> if (isDark) Color(0xFF22D3EE) else Color(0xFF0891B2)
        "snacks" -> if (isDark) Color(0xFFF472B6) else Color(0xFFDB2777)
        else -> if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    }
}

enum class ChartType {
    DISTRIBUTION, TIMELINE
}

@Composable
fun SummaryDashboardChart(
    products: List<Product>,
    selectedCategory: String,
    modifier: Modifier = Modifier
) {
    var chartType by remember { mutableStateOf(ChartType.DISTRIBUTION) }
    
    val chartData = remember(products, chartType) {
        if (products.isEmpty()) emptyList()
        else {
            when (chartType) {
                ChartType.DISTRIBUTION -> {
                    products.sortedBy { it.price }
                }
                ChartType.TIMELINE -> {
                    products.sortedByDescending { it.timestamp }.take(8).reversed()
                }
            }
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        // Divider
        HorizontalDivider(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        // Inner Header: Title & Toggle
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (chartType == ChartType.DISTRIBUTION) "Price Distribution Curve" else "Recent Category Price Trend",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (selectedCategory == "All") "Overall inventory stats" else "$selectedCategory statistics",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            
            // Premium segmented control
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (chartType == ChartType.DISTRIBUTION) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else Color.Transparent
                        )
                        .clickable { chartType = ChartType.DISTRIBUTION }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Distribution",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (chartType == ChartType.DISTRIBUTION) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (chartType == ChartType.TIMELINE) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else Color.Transparent
                        )
                        .clickable { chartType = ChartType.TIMELINE }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Timeline",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (chartType == ChartType.TIMELINE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
        
        // Canvas chart
        if (chartData.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Not enough data to display chart",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            MyElegantCanvasChart(
                chartData = chartData,
                chartType = chartType,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )
        }
    }
}

@Composable
fun MyElegantCanvasChart(
    chartData: List<Product>,
    chartType: ChartType,
    modifier: Modifier = Modifier
) {
    if (chartData.isEmpty()) return

    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryAlpha = primaryColor.copy(alpha = 0.15f)
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        color = onSurfaceVariant.copy(alpha = 0.7f),
        fontSize = 9.sp
    )
    val tickStyle = MaterialTheme.typography.labelSmall.copy(
        color = onSurfaceVariant.copy(alpha = 0.5f),
        fontSize = 8.sp
    )
    val decimalFormat = remember { DecimalFormat("#,##0.00") }

    // Interactivity state
    var hoveredIndex by remember(chartData) { mutableStateOf<Int?>(null) }
    val activeIndex = (hoveredIndex ?: (chartData.size - 1)).coerceIn(0, maxOf(0, chartData.size - 1))

    val paddingLeft = 110f
    val paddingRight = 40f
    val paddingTop = 40f
    val paddingBottom = 60f

    Canvas(
        modifier = modifier
            .pointerInput(chartData) {
                val totalWidth = size.width.toFloat()
                val contWidth = totalWidth - paddingLeft - paddingRight
                detectDragGestures(
                    onDragStart = { offset ->
                        val fraction = ((offset.x - paddingLeft) / contWidth).coerceIn(0f, 1f)
                        val idx = (fraction * (chartData.size - 1)).roundToInt().coerceIn(0, chartData.size - 1)
                        hoveredIndex = idx
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val fraction = ((change.position.x - paddingLeft) / contWidth).coerceIn(0f, 1f)
                        val idx = (fraction * (chartData.size - 1)).roundToInt().coerceIn(0, chartData.size - 1)
                        hoveredIndex = idx
                    }
                )
            }
            .pointerInput(chartData) {
                val totalWidth = size.width.toFloat()
                val contWidth = totalWidth - paddingLeft - paddingRight
                detectTapGestures(
                    onTap = { offset ->
                        val fraction = ((offset.x - paddingLeft) / contWidth).coerceIn(0f, 1f)
                        val idx = (fraction * (chartData.size - 1)).roundToInt().coerceIn(0, chartData.size - 1)
                        hoveredIndex = idx
                    }
                )
            }
    ) {
        val width = size.width
        val height = size.height

        val contentWidth = width - paddingLeft - paddingRight
        val contentHeight = height - paddingTop - paddingBottom

        if (contentWidth <= 0 || contentHeight <= 0) return@Canvas

        val maxPrice = chartData.maxOf { it.price }
        val minPrice = chartData.minOf { it.price }
        val priceDiff = maxPrice - minPrice
        val effectiveMin = if (priceDiff == 0.0) 0.0 else maxOf(0.0, minPrice - (priceDiff * 0.1))
        val effectiveMax = if (priceDiff == 0.0) maxPrice * 1.5 else maxPrice + (priceDiff * 0.1)
        val yRange = if (effectiveMax == effectiveMin) 1.0 else effectiveMax - effectiveMin

        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

        // Draw horizontal grid lines (Y-axis ticks)
        val horizontalLinesCount = 3
        for (i in 0..horizontalLinesCount) {
            val yFactor = i.toFloat() / horizontalLinesCount
            val yPos = paddingTop + contentHeight * (1f - yFactor)
            
            // Grid line
            drawLine(
                color = outlineVariant.copy(alpha = 0.25f),
                start = Offset(paddingLeft, yPos),
                end = Offset(width - paddingRight, yPos),
                strokeWidth = 1.5f,
                pathEffect = dashEffect
            )

            // Grid price value label (Locale-independent manual rounding)
            val gridVal = effectiveMin + yFactor * yRange
            val roundedVal = kotlin.math.round(gridVal * 10.0) / 10.0
            val labelText = "₹$roundedVal"
            val textLayoutResult = textMeasurer.measure(labelText, tickStyle)
            drawText(
                textLayoutResult = textLayoutResult,
                topLeft = Offset(paddingLeft - textLayoutResult.size.width - 12f, yPos - textLayoutResult.size.height / 2f)
            )
        }

        // Compute points coordinates
        val points = mutableListOf<Offset>()
        chartData.forEachIndexed { index, product ->
            val xFactor = if (chartData.size > 1) index.toFloat() / (chartData.size - 1) else 0.5f
            val xPos = paddingLeft + contentWidth * xFactor
            
            val yFactor = (product.price - effectiveMin) / yRange
            val yPos = paddingTop + contentHeight * (1f - yFactor.toFloat())
            points.add(Offset(xPos, yPos))
        }

        // Draw smooth path
        if (points.isNotEmpty()) {
            val path = Path()
            val fillPath = Path()

            path.moveTo(points[0].x, points[0].y)
            fillPath.moveTo(points[0].x, points[0].y)

            if (points.size == 1) {
                // If only one element, draw a horizontal line or point
                if (points[0].y.isFinite()) {
                    drawLine(
                        color = primaryColor,
                        start = Offset(paddingLeft, points[0].y),
                        end = Offset(width - paddingRight, points[0].y),
                        strokeWidth = 3f
                    )
                }
            } else {
                // Draw bezier line
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val current = points[i]
                    val controlX1 = (prev.x + current.x) / 2
                    val controlY1 = prev.y
                    val controlX2 = (prev.x + current.x) / 2
                    val controlY2 = current.y

                    if (controlX1.isFinite() && controlY1.isFinite() && controlX2.isFinite() && controlY2.isFinite() && current.x.isFinite() && current.y.isFinite()) {
                        path.cubicTo(controlX1, controlY1, controlX2, controlY2, current.x, current.y)
                        fillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, current.x, current.y)
                    }
                }

                // Close fill path below the curve
                if (points.last().x.isFinite() && points.first().x.isFinite()) {
                    fillPath.lineTo(points.last().x, paddingTop + contentHeight)
                    fillPath.lineTo(points.first().x, paddingTop + contentHeight)
                    fillPath.close()

                    // Draw dynamic rich gradient area below path
                    val fillBrush = Brush.verticalGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.35f),
                            primaryColor.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        startY = paddingTop,
                        endY = paddingTop + contentHeight
                    )
                    drawPath(
                        path = fillPath,
                        brush = fillBrush
                    )
                }

                // Draw secondary layered glow shadows (behind curve)
                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = 0.15f),
                    style = Stroke(
                        width = 12f,
                        cap = StrokeCap.Round
                    )
                )
                drawPath(
                    path = path,
                    color = primaryColor.copy(alpha = 0.08f),
                    style = Stroke(
                        width = 24f,
                        cap = StrokeCap.Round
                    )
                )

                // Draw main curve stroke with beautiful rounded joints
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(
                        width = 4.5f,
                        cap = StrokeCap.Round
                    )
                )
            }

            // Draw data dots and X-axis labels
            points.forEachIndexed { index, offset ->
                if (offset.x.isFinite() && offset.y.isFinite()) {
                    val product = chartData[index]
                    val isSelected = (index == activeIndex)
                    
                    if (isSelected) {
                        // Vertical indicator line
                        drawLine(
                            color = primaryColor.copy(alpha = 0.35f),
                            start = Offset(offset.x, paddingTop),
                            end = Offset(offset.x, paddingTop + contentHeight),
                            strokeWidth = 2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Outer glowing aureole
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.25f),
                            radius = 16f,
                            center = offset
                        )
                        // Neon highlight rim
                        drawCircle(
                            color = primaryColor,
                            radius = 7.5f,
                            center = offset
                        )
                        // Ice-white center pearl
                        drawCircle(
                            color = Color.White,
                            radius = 3.5f,
                            center = offset
                        )
                    } else {
                        // Subtle standard dots
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.55f),
                            radius = 3.5f,
                            center = offset
                        )
                    }

                    // X-axis label text (product name truncated)
                    val rawName = product.name
                    val labelText = if (rawName.length > 7) rawName.take(5) + ".." else rawName
                    val textLayoutResult = textMeasurer.measure(
                        text = labelText,
                        style = if (isSelected) labelStyle.copy(fontWeight = FontWeight.Bold, color = primaryColor) else labelStyle
                    )
                    
                    // Draw label at the bottom of the column point
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = Offset(offset.x - textLayoutResult.size.width / 2f, paddingTop + contentHeight + 8f)
                    )
                }
            }

            // Draw Floating Info Tooltip on Top (to prevent overlap issues)
            if (activeIndex in chartData.indices) {
                val selectedProduct = chartData[activeIndex]
                val selectedOffset = points[activeIndex]

                if (selectedOffset.x.isFinite() && selectedOffset.y.isFinite()) {
                    val tooltipWidth = 140f
                    val tooltipHeight = 65f
                    
                    // Constrain X bounds inside padding limits
                    val tooltipX = (selectedOffset.x - tooltipWidth / 2f).coerceIn(
                        paddingLeft,
                        width - paddingRight - tooltipWidth
                    )
                    // Push above point, coerce within top-bottom boundaries
                    val tooltipY = (selectedOffset.y - tooltipHeight - 16f).coerceIn(
                        10f,
                        height - tooltipHeight - 6f
                    )

                    // Card backdrop (Deep matte glass obsidian)
                    drawRoundRect(
                        color = Color(0xEE111827),
                        topLeft = Offset(tooltipX, tooltipY),
                        size = Size(tooltipWidth, tooltipHeight),
                        cornerRadius = CornerRadius(10f, 10f)
                    )

                    // Card border
                    drawRoundRect(
                        color = primaryColor.copy(alpha = 0.6f),
                        topLeft = Offset(tooltipX, tooltipY),
                        size = Size(tooltipWidth, tooltipHeight),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 1.5f)
                    )

                    val dispName = selectedProduct.name
                    val labelTextRef = if (dispName.length > 13) dispName.take(11) + ".." else dispName

                    val nameLayout = textMeasurer.measure(
                        text = labelTextRef,
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    val priceLayout = textMeasurer.measure(
                        text = "₹${decimalFormat.format(selectedProduct.price)}",
                        style = TextStyle(
                            color = primaryColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )

                    // Draw text lines centered in box
                    drawText(
                        textLayoutResult = nameLayout,
                        topLeft = Offset(tooltipX + (tooltipWidth - nameLayout.size.width) / 2f, tooltipY + 9f)
                    )
                    drawText(
                        textLayoutResult = priceLayout,
                        topLeft = Offset(tooltipX + (tooltipWidth - priceLayout.size.width) / 2f, tooltipY + 34f)
                    )
                }
            }
        }
    }
}
