package com.example.ecommerceapp.ui.seller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.ecommerceapp.R
import com.example.ecommerceapp.databinding.FragmentSellerDashboardBinding
import com.example.ecommerceapp.ui.adapter.SellerProductAdapter

class SellerDashboardFragment : Fragment() {
    private var _binding: FragmentSellerDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SellerViewModel by activityViewModels()
    private lateinit var productAdapter: SellerProductAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSellerDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        productAdapter = SellerProductAdapter(
            onEdit = { product ->
                val bundle = Bundle().apply { putString("productId", product.id) }
                findNavController().navigate(R.id.action_sellerDashboardFragment_to_addEditProductFragment, bundle)
            },
            onDelete = { product ->
                viewModel.deleteProduct(product.id)
            }
        )
        binding.rvMyProducts.adapter = productAdapter

        viewModel.loadUser()
        viewModel.loadMyProducts()

        viewModel.user.observe(viewLifecycleOwner) { user ->
            binding.tvWelcome.text = "Welcome, ${user?.name ?: "Seller"}!"
        }

        viewModel.products.observe(viewLifecycleOwner) { products ->
            productAdapter.submitList(products)
            binding.tvProductCount.text = "${products.size} Products Listed"
            binding.emptyLayout.visibility = if (products.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        binding.fabAddProduct.setOnClickListener {
            findNavController().navigate(R.id.action_sellerDashboardFragment_to_addEditProductFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
