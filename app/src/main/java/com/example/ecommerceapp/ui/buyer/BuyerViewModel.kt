package com.example.ecommerceapp.ui.buyer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.model.*
import com.example.ecommerceapp.data.repository.FirebaseRepository
import kotlinx.coroutines.launch

class BuyerViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _cartItems = MutableLiveData<List<CartItem>>()
    val cartItems: LiveData<List<CartItem>> = _cartItems

    private val _wishlistItems = MutableLiveData<List<WishlistItem>>()
    val wishlistItems: LiveData<List<WishlistItem>> = _wishlistItems

    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    val userId get() = repository.currentUserId

    fun loadUser() = viewModelScope.launch {
        _user.value = repository.getCurrentUser()
    }

    fun loadProducts(category: String? = null) = viewModelScope.launch {
        _loading.value = true
        val result = repository.getProducts(category)
        result.onSuccess { _products.value = it }
        result.onFailure { _message.value = it.message }
        _loading.value = false
    }

    fun searchProducts(query: String) = viewModelScope.launch {
        _loading.value = true
        val result = repository.searchProducts(query)
        result.onSuccess { _products.value = it }
        _loading.value = false
    }

    fun loadCart() = viewModelScope.launch {
        val uid = userId ?: return@launch
        val result = repository.getCartItems(uid)
        result.onSuccess { _cartItems.value = it }
    }

    fun addToCart(product: Product) = viewModelScope.launch {
        val uid = userId ?: return@launch
        val cartItem = CartItem(
            productId = product.id,
            productName = product.name,
            productImage = product.imageUrl,
            price = product.price,
            sellerId = product.sellerId
        )
        val result = repository.addToCart(uid, cartItem)
        result.onSuccess {
            _message.value = "Added to cart"
            loadCart()
        }
        result.onFailure { _message.value = it.message }
    }

    fun updateCartQuantity(productId: String, quantity: Int) = viewModelScope.launch {
        val uid = userId ?: return@launch
        repository.updateCartQuantity(uid, productId, quantity)
        loadCart()
    }

    fun removeFromCart(productId: String) = viewModelScope.launch {
        val uid = userId ?: return@launch
        repository.removeFromCart(uid, productId)
        loadCart()
    }

    fun loadWishlist() = viewModelScope.launch {
        val uid = userId ?: return@launch
        val result = repository.getWishlistItems(uid)
        result.onSuccess { _wishlistItems.value = it }
    }

    fun addToWishlist(product: Product) = viewModelScope.launch {
        val uid = userId ?: return@launch
        val item = WishlistItem(
            productId = product.id,
            productName = product.name,
            productImage = product.imageUrl,
            price = product.price
        )
        val result = repository.addToWishlist(uid, item)
        result.onSuccess {
            _message.value = "Added to wishlist"
            loadWishlist()
        }
    }

    fun removeFromWishlist(productId: String) = viewModelScope.launch {
        val uid = userId ?: return@launch
        repository.removeFromWishlist(uid, productId)
        loadWishlist()
    }

    fun placeOrder(address: String, phone: String) = viewModelScope.launch {
        val uid = userId ?: return@launch
        val user = _user.value ?: return@launch
        val items = _cartItems.value ?: return@launch
        if (items.isEmpty()) { _message.value = "Cart is empty"; return@launch }

        _loading.value = true
        val orderItems = items.map {
            OrderItem(it.productId, it.productName, it.productImage, it.price, it.quantity, it.sellerId)
        }
        val total = items.sumOf { it.price * it.quantity }
        val order = Order(
            buyerId = uid,
            buyerName = user.name,
            buyerAddress = address,
            buyerPhone = phone,
            items = orderItems,
            totalAmount = total
        )
        val result = repository.placeOrder(order)
        result.onSuccess {
            repository.clearCart(uid)
            _cartItems.value = emptyList()
            _message.value = "Order placed successfully!"
            loadOrders()
        }
        result.onFailure { _message.value = it.message }
        _loading.value = false
    }

    fun loadOrders() = viewModelScope.launch {
        val uid = userId ?: return@launch
        val result = repository.getBuyerOrders(uid)
        result.onSuccess { _orders.value = it }
    }

    fun updateProfile(name: String, phone: String, address: String) = viewModelScope.launch {
        val uid = userId ?: return@launch
        val currentUser = _user.value ?: return@launch
        val updated = currentUser.copy(name = name, phone = phone, address = address)
        val result = repository.updateUserProfile(updated)
        result.onSuccess {
            _user.value = updated
            _message.value = "Profile updated"
        }
        result.onFailure { _message.value = it.message }
    }

    fun logout() = repository.logout()
}
