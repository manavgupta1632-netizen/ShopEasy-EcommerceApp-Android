package com.example.ecommerceapp.ui.seller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.ecommerceapp.databinding.FragmentSellerOrdersBinding
import com.example.ecommerceapp.ui.adapter.OrderAdapter

class SellerOrdersFragment : Fragment() {
    private var _binding: FragmentSellerOrdersBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SellerViewModel by activityViewModels()
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSellerOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        orderAdapter = OrderAdapter(
            isSeller = true,
            onStatusUpdate = { orderId, status -> viewModel.updateOrderStatus(orderId, status) }
        )
        binding.rvOrders.adapter = orderAdapter

        viewModel.loadOrders()

        viewModel.orders.observe(viewLifecycleOwner) { orders ->
            orderAdapter.submitList(orders)
            binding.emptyLayout.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
