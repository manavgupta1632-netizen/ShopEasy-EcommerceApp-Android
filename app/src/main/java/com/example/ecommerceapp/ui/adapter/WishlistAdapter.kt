package com.example.ecommerceapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.ecommerceapp.R
import com.example.ecommerceapp.data.model.WishlistItem
import com.example.ecommerceapp.databinding.ItemWishlistBinding

class WishlistAdapter(
    private val onRemove: (String) -> Unit,
    private val onAddToCart: (WishlistItem) -> Unit
) : ListAdapter<WishlistItem, WishlistAdapter.WishlistViewHolder>(WishlistDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WishlistViewHolder {
        val binding = ItemWishlistBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WishlistViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WishlistViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class WishlistViewHolder(private val binding: ItemWishlistBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: WishlistItem) {
            binding.tvName.text = item.productName
            binding.tvPrice.text = "₹${item.price}"

            Glide.with(binding.root.context)
                .load(item.productImage)
                .placeholder(R.drawable.ic_product_placeholder)
                .centerCrop()
                .into(binding.ivProduct)

            binding.btnRemove.setOnClickListener { onRemove(item.productId) }
            binding.btnAddToCart.setOnClickListener { onAddToCart(item) }
        }
    }

    class WishlistDiffCallback : DiffUtil.ItemCallback<WishlistItem>() {
        override fun areItemsTheSame(oldItem: WishlistItem, newItem: WishlistItem) = oldItem.productId == newItem.productId
        override fun areContentsTheSame(oldItem: WishlistItem, newItem: WishlistItem) = oldItem == newItem
    }
}
