package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val brand: String,
    val price: Long,
    val originalPrice: Long,
    val storage: String,
    val ram: String,
    val processor: String,
    val camera: String,
    val battery: String,
    val display: String,
    val colors: String,
    val description: String,
    val freeEarbudsOffer: Boolean = false,
    val freeEarbudsName: String = "TWS Wireless Earbuds",
    val freeDelivery: Boolean = true,
    val inStock: Boolean = true,
    val isFeatured: Boolean = false,
    val imageKey: String = "flagship",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun colorList(): List<String> =
        colors.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Midnight Black") }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val quantity: Int = 1,
    val selectedColor: String = "Midnight Black",
    val addedAt: Long = System.currentTimeMillis()
)

data class CartItemWithProduct(
    @Embedded val cartItem: CartItemEntity,
    @Relation(
        parentColumn = "productId",
        entityColumn = "id"
    )
    val product: ProductEntity
)
