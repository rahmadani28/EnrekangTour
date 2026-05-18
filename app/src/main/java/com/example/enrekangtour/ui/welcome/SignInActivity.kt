package com.example.enrekangtour.ui.welcome

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.enrekangtour.databinding.ActivitySignInBinding
import com.example.enrekangtour.ui.MainActivity
import com.google.firebase.auth.FirebaseAuth


class SignInActivity : AppCompatActivity() {

    private lateinit var binding:ActivitySignInBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.btnSignin.setOnClickListener {
            val email = binding.edSigninEmail.text.toString().trim()
            val password = binding.edSigninPassword.text.toString().trim()
            signIn(email, password)
        }

        binding.tvForgotPass.setOnClickListener {
            val bottomSheet = ForgotPasswordBottomSheet()
            bottomSheet.show(supportFragmentManager, "ResetPassword")
        }

        binding.tvRegister2.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun signIn(email: String, password: String) {
        showLoading(true)
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) {
                showLoading(false)
                Toast.makeText(
                    this,
                    "SignIn Success.",
                    Toast.LENGTH_SHORT,
                ).show()

                val intent = Intent(this@SignInActivity, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            } else {
                showLoading(false)
                Log.e("SignIn", "signInWithEmail:failure", it.exception)
                Toast.makeText(
                    baseContext,
                    "SignIn failed.",
                    Toast.LENGTH_SHORT,
                ).show()

                binding.edSigninPassword.text?.clear()
            }
        }
    }

    private fun showLoading(state: Boolean) {
        binding.progressBar.visibility = if (state) View.VISIBLE else View.GONE
        binding.btnSignin.isEnabled = !state
    }
}