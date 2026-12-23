package com.example.data

import kotlinx.coroutines.flow.Flow

class ShopRepository(private val shopDao: ShopDao) {

    val allProducts: Flow<List<ProductEntity>> = shopDao.observeAllProducts()
    val cartItems: Flow<List<CartItemWithProduct>> = shopDao.observeCartItems()

    fun observeProduct(id: Long): Flow<ProductEntity?> = shopDao.observeProductById(id)

    suspend fun getProductById(id: Long): ProductEntity? = shopDao.getProductById(id)

    suspend fun ensureSeeded() {
        if (shopDao.getProductCount() == 0) {
            shopDao.insertProducts(InitialCatalog.phones)
        }
    }

    suspend fun saveProduct(product: ProductEntity): Long {
        return if (product.id == 0L) {
            shopDao.insertProduct(product)
        } else {
            shopDao.updateProduct(product)
            product.id
        }
    }

    suspend fun updatePrice(productId: Long, newPrice: Long) {
        shopDao.updateProductPrice(productId, newPrice)
    }

    suspend fun updateStock(productId: Long, inStock: Boolean) {
        shopDao.updateProductStock(productId, inStock)
    }

    suspend fun deleteProduct(productId: Long) {
        shopDao.removeCartItem(productId)
        shopDao.deleteProductById(productId)
    }

    suspend fun addToCart(product: ProductEntity, selectedColor: String) {
        val existing = shopDao.getCartItem(product.id)
        if (existing != null) {
            shopDao.upsertCartItem(
                existing.copy(
                    quantity = (existing.quantity + 1).coerceAtMost(20),
                    selectedColor = selectedColor
                )
            )
        } else {
            shopDao.upsertCartItem(
                CartItemEntity(
                    productId = product.id,
                    quantity = 1,
                    selectedColor = selectedColor
                )
            )
        }
    }

    suspend fun updateCartQuantity(productId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            shopDao.removeCartItem(productId)
        } else {
            shopDao.updateCartQuantity(productId, newQuantity.coerceAtMost(20))
        }
    }

    suspend fun removeFromCart(productId: Long) {
        shopDao.removeCartItem(productId)
    }

    suspend fun clearCart() {
        shopDao.clearCart()
    }
}
