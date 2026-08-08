package com.example.ecommerceapp.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ecommerceapp.data.model.Order
import com.example.ecommerceapp.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter(
    private val isSeller: Boolean,
    private val onStatusUpdate: ((String, String) -> Unit)?
) : ListAdapter<Order, OrderAdapter.OrderViewHolder>(OrderDiffCallback()) {

    private val statuses = listOf("Placed", "Confirmed", "Shipped", "Delivered", "Cancelled")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(order: Order) {
            binding.tvOrderId.text = "Order #${order.id.takeLast(8).uppercase()}"
            binding.tvOrderDate.text = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                .format(Date(order.createdAt))
            binding.tvTotal.text = "Total: ₹${"%.2f".format(order.totalAmount)}"
            binding.tvItemCount.text = "${order.items.size} item(s)"
            binding.tvStatus.text = order.status
            binding.tvBuyerName.text = if (isSeller) "Buyer: ${order.buyerName}" else "Deliver to: ${order.buyerAddress}"

            // Status color
            val statusColor = when (order.status) {
                "Placed" -> android.R.color.holo_orange_light
                "Confirmed" -> android.R.color.holo_blue_light
                "Shipped" -> android.R.color.holo_purple
                "Delivered" -> android.R.color.holo_green_dark
                "Cancelled" -> android.R.color.holo_red_dark
                else -> android.R.color.darker_gray
            }
            binding.tvStatus.setTextColor(binding.root.context.getColor(statusColor))

            // Seller can update status
            if (isSeller && onStatusUpdate != null) {
                binding.spinnerStatus.visibility = View.VISIBLE
                binding.btnUpdateStatus.visibility = View.VISIBLE
                val adapter = ArrayAdapter(binding.root.context, android.R.layout.simple_spinner_item, statuses)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerStatus.adapter = adapter
                binding.spinnerStatus.setSelection(statuses.indexOf(order.status).coerceAtLeast(0))
                binding.btnUpdateStatus.setOnClickListener {
                    val newStatus = binding.spinnerStatus.selectedItem.toString()
                    onStatusUpdate.invoke(order.id, newStatus)
                }
            } else {
                binding.spinnerStatus.visibility = View.GONE
                binding.btnUpdateStatus.visibility = View.GONE
            }
        }
    }

    class OrderDiffCallback : DiffUtil.ItemCallback<Order>() {
        override fun areItemsTheSame(oldItem: Order, newItem: Order) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Order, newItem: Order) = oldItem == newItem
    }
}
