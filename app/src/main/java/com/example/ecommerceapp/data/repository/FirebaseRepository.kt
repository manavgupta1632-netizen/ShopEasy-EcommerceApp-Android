package com.example.ecommerceapp.data.repository

import com.example.ecommerceapp.data.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    val currentUserId get() = auth.currentUser?.uid

    // AUTH
    suspend fun registerUser(email: String, password: String, name: String, role: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user!!.uid
            val user = User(uid = uid, name = name, email = email, role = role)
            db.collection("users").document(uid).set(user).await()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user!!.uid
            val userDoc = db.collection("users").document(uid).get().await()
            val user = userDoc.toObject(User::class.java)!!
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(): User? {
        val uid = currentUserId ?: return null
        return try {
            val doc = db.collection("users").document(uid).get().await()
            doc.toObject(User::class.java)
        } catch (e: Exception) { null }
    }

    suspend fun updateUserProfile(user: User): Result<Unit> {
        return try {
            db.collection("users").document(user.uid).set(user).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    fun logout() = auth.signOut()

    // PRODUCTS
    suspend fun getProducts(category: String? = null): Result<List<Product>> {
        return try {
            val query = if (category != null && category != "All")
                db.collection("products").whereEqualTo("category", category)
            else
                db.collection("products")
            val snapshot = query.get().await()
            val products = snapshot.documents.mapNotNull { it.toObject(Product::class.java) }
            Result.success(products)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun searchProducts(query: String): Result<List<Product>> {
        return try {
            val snapshot = db.collection("products").get().await()
            val products = snapshot.documents.mapNotNull { it.toObject(Product::class.java) }
                .filter { it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true) }
            Result.success(products)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getSellerProducts(sellerId: String): Result<List<Product>> {
        return try {
            val snapshot = db.collection("products").whereEqualTo("sellerId", sellerId).get().await()
            val products = snapshot.documents.mapNotNull { it.toObject(Product::class.java) }
            Result.success(products)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            val docRef = db.collection("products").document()
            val newProduct = product.copy(id = docRef.id)
            docRef.set(newProduct).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            db.collection("products").document(product.id).set(product).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // CART
    suspend fun getCartItems(userId: String): Result<List<CartItem>> {
        return try {
            val snapshot = db.collection("users").document(userId).collection("cart").get().await()
            val items = snapshot.documents.mapNotNull { it.toObject(CartItem::class.java) }
            Result.success(items)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addToCart(userId: String, cartItem: CartItem): Result<Unit> {
        return try {
            val docRef = db.collection("users").document(userId).collection("cart").document(cartItem.productId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val existingItem = existing.toObject(CartItem::class.java)!!
                docRef.update("quantity", existingItem.quantity + 1).await()
            } else {
                val newItem = cartItem.copy(id = cartItem.productId)
                docRef.set(newItem).await()
            }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateCartQuantity(userId: String, productId: String, quantity: Int): Result<Unit> {
        return try {
            if (quantity <= 0) {
                db.collection("users").document(userId).collection("cart").document(productId).delete().await()
            } else {
                db.collection("users").document(userId).collection("cart").document(productId)
                    .update("quantity", quantity).await()
            }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun removeFromCart(userId: String, productId: String): Result<Unit> {
        return try {
            db.collection("users").document(userId).collection("cart").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun clearCart(userId: String): Result<Unit> {
        return try {
            val snapshot = db.collection("users").document(userId).collection("cart").get().await()
            val batch = db.batch()
            snapshot.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // WISHLIST
    suspend fun getWishlistItems(userId: String): Result<List<WishlistItem>> {
        return try {
            val snapshot = db.collection("users").document(userId).collection("wishlist").get().await()
            val items = snapshot.documents.mapNotNull { it.toObject(WishlistItem::class.java) }
            Result.success(items)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun addToWishlist(userId: String, item: WishlistItem): Result<Unit> {
        return try {
            val docRef = db.collection("users").document(userId).collection("wishlist").document(item.productId)
            docRef.set(item.copy(id = item.productId)).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun removeFromWishlist(userId: String, productId: String): Result<Unit> {
        return try {
            db.collection("users").document(userId).collection("wishlist").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // ORDERS
    suspend fun placeOrder(order: Order): Result<String> {
        return try {
            val docRef = db.collection("orders").document()
            val newOrder = order.copy(id = docRef.id)
            docRef.set(newOrder).await()
            Result.success(docRef.id)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getBuyerOrders(buyerId: String): Result<List<Order>> {
        return try {
            val snapshot = db.collection("orders").whereEqualTo("buyerId", buyerId).get().await()
            val orders = snapshot.documents.mapNotNull { it.toObject(Order::class.java) }
                .sortedByDescending { it.createdAt }
            Result.success(orders)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getSellerOrders(sellerId: String): Result<List<Order>> {
        return try {
            val snapshot = db.collection("orders").get().await()
            val orders = snapshot.documents.mapNotNull { it.toObject(Order::class.java) }
                .filter { order -> order.items.any { it.sellerId == sellerId } }
                .sortedByDescending { it.createdAt }
            Result.success(orders)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateOrderStatus(orderId: String, status: String): Result<Unit> {
        return try {
            db.collection("orders").document(orderId)
                .update(mapOf("status" to status, "updatedAt" to System.currentTimeMillis())).await()
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    // IMAGE UPLOAD
    suspend fun uploadImage(imageBytes: ByteArray, path: String): Result<String> {
        return try {
            val ref = storage.reference.child(path)
            ref.putBytes(imageBytes).await()
            val url = ref.downloadUrl.await().toString()
            Result.success(url)
        } catch (e: Exception) { Result.failure(e) }
    }
}
