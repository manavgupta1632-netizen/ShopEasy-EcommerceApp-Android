package com.example.ecommerceapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.CartItem
import com.example.ecommerceapp.databinding.ItemCartBinding

class CartAdapter(
    private val onQuantityChange: (String, Int) -> Unit,
    private val onRemove: (String) -> Unit
) : ListAdapter<CartItem, CartAdapter.CartViewHolder>(CartDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CartViewHolder(private val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CartItem) {
            binding.tvName.text = item.productName
            binding.tvPrice.text = "₹${item.price}"
            binding.tvSubtotal.text = "Subtotal: ₹${"%.2f".format(item.price * item.quantity)}"
            binding.tvQuantity.text = item.quantity.toString()

            Glide.with(binding.root.context)
                .load(item.productImage)
                .placeholder(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(binding.ivProduct)

            binding.btnIncrease.setOnClickListener {
                onQuantityChange(item.productId, item.quantity + 1)
            }
            binding.btnDecrease.setOnClickListener {
                if (item.quantity > 1) onQuantityChange(item.productId, item.quantity - 1)
                else onRemove(item.productId)
            }
            binding.btnRemove.setOnClickListener { onRemove(item.productId) }
        }
    }

    class CartDiffCallback : DiffUtil.ItemCallback<CartItem>() {
        override fun areItemsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem.productId == newItem.productId
        override fun areContentsTheSame(oldItem: CartItem, newItem: CartItem) = oldItem == newItem
    }
}
