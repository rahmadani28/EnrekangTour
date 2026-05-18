package com.example.enrekangtour.ui.profile

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.enrekangtour.databinding.BottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth

class BottomSheetProfile(private val onSuccess: () -> Unit): BottomSheetDialogFragment() {

    private var _binding:BottomSheetBinding ?= null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = BottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val user = FirebaseAuth.getInstance().currentUser

        binding.btnConfirm.setOnClickListener {
            val password = binding.edPassword.text.toString().trim()
            if (password.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan Password", Toast.LENGTH_SHORT).show()
            } else {
                binding.progressBar.visibility = View.VISIBLE
                binding.btnConfirm.isEnabled = false

                val credential = EmailAuthProvider.getCredential(user?.email!!, password)

                user.reauthenticate(credential).addOnCompleteListener {
                    binding.progressBar.visibility = View.GONE
                    binding.btnConfirm.isEnabled = true
                    if (it.isSuccessful) {
                        onSuccess.invoke()
                        dismiss()
                    } else {
                        Log.e("BottomSheetError", it.exception.toString())
                        binding.edPassword.error = "Password salah"
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}