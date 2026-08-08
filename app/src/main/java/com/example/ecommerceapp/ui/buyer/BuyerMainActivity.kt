package com.example.ecommerceapp.ui.buyer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.ecommerceapp.R
import com.example.ecommerceapp.databinding.ActivityBuyerMainBinding

class BuyerMainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBuyerMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBuyerMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager.findFragmentById(R.id.buyer_nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNavBuyer.setupWithNavController(navController)
    }
}
