package com.example.ecommerceapp.ui.buyer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.ecommerceapp.databinding.FragmentCheckoutBinding

class CheckoutFragment : Fragment() {
    private var _binding: FragmentCheckoutBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BuyerViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCheckoutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.etAddress.setText(it.address)
                binding.etPhone.setText(it.phone)
                binding.etName.setText(it.name)
            }
        }

        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            val total = items.sumOf { it.price * it.quantity }
            binding.tvOrderTotal.text = "Order Total: ₹${"%.2f".format(total)}"
            binding.tvItemCount.text = "${items.size} items"
        }

        binding.btnPlaceOrder.setOnClickListener {
            val address = binding.etAddress.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            if (address.isEmpty() || phone.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill delivery details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.placeOrder(address, phone)
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            binding.progressBar.visibility = if (it) View.VISIBLE else View.GONE
            binding.btnPlaceOrder.isEnabled = !it
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            if (msg.contains("successfully")) findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
