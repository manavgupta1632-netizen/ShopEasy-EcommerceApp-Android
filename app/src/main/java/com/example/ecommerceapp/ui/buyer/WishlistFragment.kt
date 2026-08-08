package com.example.ecommerceapp.ui.buyer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.ecommerceapp.databinding.FragmentWishlistBinding
import com.example.ecommerceapp.ui.adapter.WishlistAdapter

class WishlistFragment : Fragment() {
    private var _binding: FragmentWishlistBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BuyerViewModel by activityViewModels()
    private lateinit var wishlistAdapter: WishlistAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWishlistBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        wishlistAdapter = WishlistAdapter(
            onRemove = { productId -> viewModel.removeFromWishlist(productId) },
            onAddToCart = { item ->
                viewModel.loadCart()
                Toast.makeText(requireContext(), "Feature: tap product to add to cart", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvWishlist.adapter = wishlistAdapter

        viewModel.loadWishlist()

        viewModel.wishlistItems.observe(viewLifecycleOwner) { items ->
            wishlistAdapter.submitList(items)
            binding.emptyLayout.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.message.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
