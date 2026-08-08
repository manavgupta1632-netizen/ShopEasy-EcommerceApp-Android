package com.example.ecommerceapp.ui.seller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.ecommerceapp.data.model.Product
import com.example.ecommerceapp.databinding.FragmentAddEditProductBinding

class AddEditProductFragment : Fragment() {
    private var _binding: FragmentAddEditProductBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SellerViewModel by activityViewModels()
    private var productId: String? = null
    private var existingProduct: Product? = null

    private val categories = listOf("Electronics", "Fashion", "Home", "Books", "Sports", "Beauty", "Other")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        productId = arguments?.getString("productId")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditProductBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup category spinner
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = categoryAdapter

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        // If editing, pre-fill fields
        if (productId != null) {
            binding.tvTitle.text = "Edit Product"
            viewModel.products.observe(viewLifecycleOwner) { products ->
                existingProduct = products.find { it.id == productId }
                existingProduct?.let { p ->
                    binding.etName.setText(p.name)
                    binding.etDescription.setText(p.description)
                    binding.etPrice.setText(p.price.toString())
                    binding.etStock.setText(p.stock.toString())
                    binding.etImageUrl.setText(p.imageUrl)
                    val catIndex = categories.indexOf(p.category)
                    if (catIndex >= 0) binding.spinnerCategory.setSelection(catIndex)
                }
            }
        } else {
            binding.tvTitle.text = "Add New Product"
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val priceStr = binding.etPrice.text.toString().trim()
            val stockStr = binding.etStock.text.toString().trim()
            val imageUrl = binding.etImageUrl.text.toString().trim()
            val category = binding.spinnerCategory.selectedItem.toString()

            if (name.isEmpty() || description.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull() ?: run {
                Toast.makeText(requireContext(), "Invalid price", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val stock = stockStr.toIntOrNull() ?: run {
                Toast.makeText(requireContext(), "Invalid stock", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uid = viewModel.userId ?: return@setOnClickListener
            val sellerName = viewModel.user.value?.name ?: "Unknown Seller"

            val product = existingProduct?.copy(
                name = name, description = description, price = price,
                stock = stock, imageUrl = imageUrl, category = category
            ) ?: Product(
                sellerId = uid, sellerName = sellerName,
                name = name, description = description, price = price,
                stock = stock, imageUrl = imageUrl, category = category
            )

            if (productId != null) viewModel.updateProduct(product)
            else viewModel.addProduct(product)
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.message.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            if (msg.contains("successfully") || msg.contains("updated")) {
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
