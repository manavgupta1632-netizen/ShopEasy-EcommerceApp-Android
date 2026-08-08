package com.example.ecommerceapp.ui.buyer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.ecommerceapp.R
import com.example.ecommerceapp.databinding.FragmentCartBinding
import com.example.ecommerceapp.ui.adapter.CartAdapter

class CartFragment : Fragment() {
    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BuyerViewModel by activityViewModels()
    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        cartAdapter = CartAdapter(
            onQuantityChange = { productId, qty -> viewModel.updateCartQuantity(productId, qty) },
            onRemove = { productId -> viewModel.removeFromCart(productId) }
        )
        binding.rvCart.adapter = cartAdapter

        viewModel.loadCart()

        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            cartAdapter.submitList(items)
            val total = items.sumOf { it.price * it.quantity }
            binding.tvTotal.text = "Total: ₹${"%.2f".format(total)}"
            binding.tvItemCount.text = "${items.size} items"
            binding.emptyLayout.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
            binding.checkoutLayout.visibility = if (items.isEmpty()) View.GONE else View.VISIBLE
        }

        binding.btnCheckout.setOnClickListener {
            findNavController().navigate(R.id.action_cartFragment_to_checkoutFragment)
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
