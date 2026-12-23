package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminPreferences
import com.example.data.CartItemWithProduct
import com.example.data.ProductEntity
import com.example.data.ShopRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    STORE("store"),
    CART("cart"),
    CONTACT("contact"),
    ADMIN("admin")
}

data class CartSummary(
    val items: List<CartItemWithProduct> = emptyList(),
    val totalCount: Int = 0,
    val totalMrp: Long = 0L,
    val totalPrice: Long = 0L,
    val totalSavings: Long = 0L,
    val freeEarbudsCount: Int = 0
)

class ShopViewModel(
    private val repository: ShopRepository,
    private val adminPreferences: AdminPreferences
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(AppTab.STORE)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedProductId = MutableStateFlow<Long?>(null)
    val selectedProductId: StateFlow<Long?> = _selectedProductId.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedBrand = MutableStateFlow("All")
    val selectedBrand: StateFlow<String> = _selectedBrand.asStateFlow()

    private val _onlyEarbudsOffers = MutableStateFlow(false)
    val onlyEarbudsOffers: StateFlow<Boolean> = _onlyEarbudsOffers.asStateFlow()

    private val _adminSearchQuery = MutableStateFlow("")
    val adminSearchQuery: StateFlow<String> = _adminSearchQuery.asStateFlow()

    private val _isAdminUnlocked = MutableStateFlow(false)
    val isAdminUnlocked: StateFlow<Boolean> = _isAdminUnlocked.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val allProducts: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _searchQuery,
        _selectedBrand,
        _onlyEarbudsOffers
    ) { products, query, brand, earbudsOnly ->
        val trimmed = query.trim().lowercase()
        products.filter { phone ->
            val brandMatch = brand == "All" || phone.brand.equals(brand, ignoreCase = true)
            val earbudsMatch = !earbudsOnly || phone.freeEarbudsOffer
            val queryMatch = trimmed.isEmpty() ||
                phone.name.lowercase().contains(trimmed) ||
                phone.brand.lowercase().contains(trimmed) ||
                phone.processor.lowercase().contains(trimmed) ||
                phone.storage.lowercase().contains(trimmed) ||
                phone.ram.lowercase().contains(trimmed)
            brandMatch && earbudsMatch && queryMatch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val earbudsOfferProducts: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _selectedBrand
    ) { products, _ ->
        products.filter { it.freeEarbudsOffer && it.inStock }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val adminFilteredProducts: StateFlow<List<ProductEntity>> = combine(
        repository.allProducts,
        _adminSearchQuery
    ) { products, query ->
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) {
            products
        } else {
            products.filter {
                it.name.lowercase().contains(trimmed) ||
                    it.brand.lowercase().contains(trimmed)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val selectedProduct: StateFlow<ProductEntity?> = combine(
        repository.allProducts,
        _selectedProductId
    ) { products, id ->
        id?.let { targetId -> products.firstOrNull { it.id == targetId } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val cartSummary: StateFlow<CartSummary> = repository.cartItems
        .combine(_selectedTab) { items, _ ->
            var count = 0
            var mrp = 0L
            var total = 0L
            var gifts = 0
            items.forEach { item ->
                val qty = item.cartItem.quantity
                count += qty
                mrp += item.product.originalPrice * qty
                total += item.product.price * qty
                if (item.product.freeEarbudsOffer) gifts += qty
            }
            CartSummary(
                items = items,
                totalCount = count,
                totalMrp = mrp,
                totalPrice = total,
                totalSavings = (mrp - total).coerceAtLeast(0L),
                freeEarbudsCount = gifts
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CartSummary()
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _selectedProductId.value = null
        _selectedTab.value = tab
    }

    fun openProductDetail(productId: Long) {
        _selectedProductId.value = productId
    }

    fun closeProductDetail() {
        _selectedProductId.value = null
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onBrandSelected(brand: String) {
        _selectedBrand.value = brand
    }

    fun toggleEarbudsFilter() {
        _onlyEarbudsOffers.value = !_onlyEarbudsOffers.value
    }

    fun setEarbudsFilter(enabled: Boolean) {
        _onlyEarbudsOffers.value = enabled
    }

    fun onAdminSearchQueryChange(query: String) {
        _adminSearchQuery.value = query
    }

    fun addToCart(product: ProductEntity, selectedColor: String = product.colorList().first()) {
        if (!product.inStock) {
            emitMessage("${product.name} is currently out of stock")
            return
        }
        viewModelScope.launch {
            repository.addToCart(product, selectedColor)
            emitMessage("${product.brand} ${product.name} added to cart")
        }
    }

    fun updateCartQuantity(productId: Long, newQuantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, newQuantity)
        }
    }

    fun removeFromCart(productId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            emitMessage("Removed from cart")
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            emitMessage("Cart cleared")
        }
    }

    fun unlockAdmin(pinInput: String) {
        if (adminPreferences.verifyPin(pinInput.trim())) {
            _isAdminUnlocked.value = true
            _pinError.value = null
            emitMessage("Admin Panel unlocked")
        } else {
            _pinError.value = "Incorrect PIN. Default PIN is 1234."
        }
    }

    fun lockAdmin() {
        _isAdminUnlocked.value = false
        _pinError.value = null
    }

    fun clearPinError() {
        _pinError.value = null
    }

    fun changeAdminPin(newPin: String): Boolean {
        val clean = newPin.trim()
        if (clean.length != 4 || !clean.all { it.isDigit() }) {
            emitMessage("PIN must be exactly 4 digits")
            return false
        }
        adminPreferences.updatePin(clean)
        emitMessage("Admin PIN updated successfully")
        return true
    }

    fun saveProduct(product: ProductEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val isEdit = product.id != 0L
            repository.saveProduct(product)
            emitMessage(if (isEdit) "Updated ${product.brand} ${product.name}" else "Added ${product.brand} ${product.name}")
            onDone()
        }
    }

    fun quickUpdatePrice(product: ProductEntity, newPrice: Long) {
        viewModelScope.launch {
            repository.updatePrice(product.id, newPrice)
            emitMessage("Price updated for ${product.name}")
        }
    }

    fun toggleProductStock(product: ProductEntity) {
        viewModelScope.launch {
            repository.updateStock(product.id, !product.inStock)
            emitMessage(
                if (!product.inStock) "${product.name} marked In Stock"
                else "${product.name} marked Out of Stock"
            )
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            if (_selectedProductId.value == product.id) {
                _selectedProductId.value = null
            }
            emitMessage("Deleted ${product.brand} ${product.name}")
        }
    }

    fun emitMessage(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    class Factory(
        private val repository: ShopRepository,
        private val adminPreferences: AdminPreferences
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ShopViewModel::class.java)) {
                return ShopViewModel(repository, adminPreferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
