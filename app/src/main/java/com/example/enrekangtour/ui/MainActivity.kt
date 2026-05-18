package com.example.enrekangtour.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.enrekangtour.R
import com.example.enrekangtour.databinding.ActivityMainBinding
import com.example.enrekangtour.ui.welcome.WelcomeActivity1
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        installSplashScreen()

        auth = FirebaseAuth.getInstance()

        val navController = findNavController(R.id.main_container)
        val navView: BottomNavigationView = binding.botNav
        navView.setupWithNavController(navController)

        Log.d("NavController", "NavController: $navController")

        navController.addOnDestinationChangedListener { _, destination, _ ->
            with (binding) {
                when (destination.id) {
                    R.id.homeFragment -> {
                        botNav.visibility = View.VISIBLE
                    }
                    R.id.favoriteFragment -> {
                        botNav.visibility = View.VISIBLE
                    }
                    R.id.profileFragment -> {
                        botNav.visibility = View.VISIBLE
                    }
                    else -> {
                        botNav.visibility = View.GONE
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        checkLogin()
    }

    private fun checkLogin() {
        val user = auth.currentUser
        if (user == null) {
            val intent = Intent(this@MainActivity, WelcomeActivity1::class.java)
            startActivity(intent)
            finish()
        }
    }
}