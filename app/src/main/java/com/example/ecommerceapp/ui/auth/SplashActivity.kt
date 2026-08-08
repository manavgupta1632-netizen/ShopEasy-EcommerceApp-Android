package com.example.ecommerceapp.ui.auth

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.ecommerceapp.databinding.ActivitySplashBinding
import com.example.ecommerceapp.ui.buyer.BuyerMainActivity
import com.example.ecommerceapp.ui.seller.SellerMainActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.checkCurrentUser()
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthState.Success -> {
                    val intent = if (state.user.role == "seller")
                        Intent(this, SellerMainActivity::class.java)
                    else
                        Intent(this, BuyerMainActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                is AuthState.NotLoggedIn -> {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                }
                else -> {
                    startActivity(Intent(this, AuthActivity::class.java))
                    finish()
                }
            }
        }
    }
}
