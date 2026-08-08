package com.example.ecommerceapp.ui.seller

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerceapp.data.model.Order
import com.example.ecommerceapp.data.model.Product
import com.example.ecommerceapp.data.model.User
import com.example.ecommerceapp.data.repository.FirebaseRepository
import com.example.ecommerceapp.util.SingleLiveEvent
import kotlinx.coroutines.launch

class SellerViewModel : ViewModel() {
    private val repository = FirebaseRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    // ✅ FIX: Use SingleLiveEvent so old messages don't re-fire on new observers
    private val _message = SingleLiveEvent<String>()
    val message: LiveData<String> = _message

    val userId get() = repository.currentUserId

    fun loadUser() = viewModelScope.launch {
        _user.value = repository.getCurrentUser()
    }

    fun loadMyProducts() = viewModelScope.launch {
        val uid = userId ?: return@launch
        _loading.value = true
        val result = repository.getSellerProducts(uid)
        result.onSuccess { _products.value = it }
        result.onFailure { _message.value = it.message }
        _loading.value = false
    }

    fun addProduct(product: Product) = viewModelScope.launch {
        _loading.value = true
        val result = repository.addProduct(product)
        result.onSuccess {
            _message.value = "Product added successfully"
            loadMyProducts()
        }
        result.onFailure { _message.value = it.message }
        _loading.value = false
    }

    fun updateProduct(product: Product) = viewModelScope.launch {
        _loading.value = true
        val result = repository.updateProduct(product)
        result.onSuccess {
            _message.value = "Product updated"
            loadMyProducts()
        }
        result.onFailure { _message.value = it.message }
        _loading.value = false
    }

    fun deleteProduct(productId: String) = viewModelScope.launch {
        val result = repository.deleteProduct(productId)
        result.onSuccess {
            _message.value = "Product deleted"
            loadMyProducts()
        }
        result.onFailure { _message.value = it.message }
    }

    fun loadOrders() = viewModelScope.launch {
        val uid = userId ?: return@launch
        val result = repository.getSellerOrders(uid)
        result.onSuccess { _orders.value = it }
        result.onFailure { _message.value = it.message }
    }

    fun updateOrderStatus(orderId: String, status: String) = viewModelScope.launch {
        val result = repository.updateOrderStatus(orderId, status)
        result.onSuccess {
            _message.value = "Order status updated to $status"
            loadOrders()
        }
        result.onFailure { _message.value = it.message }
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