package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Product
import com.example.data.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ProductSortOption {
    NAME_ASC, NAME_DESC, PRICE_ASC, PRICE_DESC, NEWEST
}

class ProductViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(ProductSortOption.NEWEST)
    val sortOption: StateFlow<ProductSortOption> = _sortOption.asStateFlow()

    // Primary state: All items from Room Flow, combined with search/category/sorting state
    val productsState: StateFlow<List<Product>> = repository.allProducts
        .combine(_searchQuery) { list, query ->
            if (query.isBlank()) list else list.filter { it.name.contains(query, ignoreCase = true) }
        }
        .combine(_selectedCategory) { list, category ->
            if (category == "All") list else list.filter { it.category.equals(category, ignoreCase = true) }
        }
        .combine(_sortOption) { list, option ->
            when (option) {
                ProductSortOption.NAME_ASC -> list.sortedBy { it.name.lowercase() }
                ProductSortOption.NAME_DESC -> list.sortedByDescending { it.name.lowercase() }
                ProductSortOption.PRICE_ASC -> list.sortedBy { it.price }
                ProductSortOption.PRICE_DESC -> list.sortedByDescending { it.price }
                ProductSortOption.NEWEST -> list.sortedByDescending { it.timestamp }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<String>> = repository.allProducts
        .map { products ->
            val distinctFromDb = products.map { it.category }.distinct().filter { it.isNotBlank() }
            val presets = listOf("Dairy", "Bakery", "Produce", "Pantry", "Beverages", "Snacks")
            (presets + distinctFromDb).distinct()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("Dairy", "Bakery", "Produce", "Pantry", "Beverages", "Snacks")
        )

    init {
        viewModelScope.launch {
            repository.seedDefaultProductsIfEmpty()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSortOption(option: ProductSortOption) {
        _sortOption.value = option
    }

    fun addProduct(name: String, price: Double, category: String) {
        viewModelScope.launch {
            val sanitizedCategory = category.trim().ifEmpty { "Others" }
            repository.insert(
                Product(
                    name = name.trim(),
                    price = price,
                    category = sanitizedCategory
                )
            )
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.update(product)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.delete(product)
        }
    }
}

class ProductViewModelFactory(private val repository: ProductRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProductViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
