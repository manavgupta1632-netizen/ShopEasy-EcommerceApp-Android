package com.example.ecommerceapp.ui.buyer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.ecommerceapp.R
import com.example.ecommerceapp.databinding.FragmentProductDetailBinding

class ProductDetailFragment : Fragment() {
    private var _binding: FragmentProductDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BuyerViewModel by activityViewModels()
    private var productId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        productId = arguments?.getString("productId")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProductDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        viewModel.products.observe(viewLifecycleOwner) { products ->
            val product = products.find { it.id == productId } ?: return@observe
            binding.tvProductName.text = product.name
            binding.tvPrice.text = "₹${product.price}"
            binding.tvDescription.text = product.description
            binding.tvCategory.text = product.category
            binding.tvSeller.text = "Sold by: ${product.sellerName}"
            binding.tvStock.text = if (product.stock > 0) "In Stock (${product.stock})" else "Out of Stock"
            binding.ratingBar.rating = product.rating
            binding.tvRatingCount.text = "(${product.reviewCount} reviews)"

            Glide.with(this)
                .load(product.imageUrl)
                .placeholder(R.drawable.ic_product_placeholder)
                .into(binding.ivProduct)

            binding.btnAddToCart.isEnabled = product.stock > 0
            binding.btnAddToCart.setOnClickListener { viewModel.addToCart(product) }
            binding.btnAddToWishlist.setOnClickListener { viewModel.addToWishlist(product) }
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
