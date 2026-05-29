package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ProductRepository(private val productDao: ProductDao) {
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()

    suspend fun insert(product: Product) {
        productDao.insertProduct(product)
    }

    suspend fun update(product: Product) {
        productDao.updateProduct(product)
    }

    suspend fun delete(product: Product) {
        productDao.deleteProduct(product)
    }

    suspend fun seedDefaultProductsIfEmpty() {
        // Use first() to read current list from flow in suspended manner
        val current = allProducts.first()
        if (current.isEmpty()) {
            val defaults = listOf(
                Product(name = "Milk", price = 30.0, category = "Dairy"),
                Product(name = "Bread", price = 25.0, category = "Bakery")
            )
            productDao.insertAll(defaults)
        }
    }
}
