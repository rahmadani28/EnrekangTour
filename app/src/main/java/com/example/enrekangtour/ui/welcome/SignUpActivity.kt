package com.example.enrekangtour.ui.welcome

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.enrekangtour.data.User
import com.example.enrekangtour.databinding.ActivitySignUpBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference.child("user")

        binding.btnSignup.setOnClickListener {
            val name = binding.edSignupName.text.toString().trim()
            val email = binding.edSignupEmail.text.toString().trim()
            val password = binding.edSignupPassword.text.toString().trim()
            val confirm = binding.edConfirmPassword.text.toString().trim()

            if (password == confirm) {
                signUp(name, email, password)
            }
        }

        binding.tvLogin2.setOnClickListener {
            finish()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun signUp(name:String, email: String, password: String) {
        showLoading(true)
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    showLoading(false)
                    val userId = auth.currentUser?.uid.toString()
                    val newUser = User(name, email)
                    database.child(userId).setValue(newUser)

                    Toast.makeText(
                        this,
                        "SignUp Success.",
                        Toast.LENGTH_SHORT,
                    ).show()

                    val intent = Intent(this@SignUpActivity, SignInActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    showLoading(false)
                    Log.e("Firebase SignUp", "createUserWithEmail:failure", task.exception)
                    Toast.makeText(
                        this,
                        "SignUp Failed.",
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
    }

    private fun showLoading(state: Boolean) {
        binding.progressBar.visibility = if (state) View.VISIBLE else View.GONE
        binding.btnSignup.isEnabled = !state
    }
}