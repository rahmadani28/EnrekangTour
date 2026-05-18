package com.example.enrekangtour.ui.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.enrekangtour.R
import com.example.enrekangtour.data.User
import com.example.enrekangtour.databinding.FragmentProfileBinding
import com.example.enrekangtour.ui.welcome.WelcomeActivity1
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue

class ProfileFragment : Fragment() {

    private var _binding:FragmentProfileBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        val id = auth.currentUser?.uid.toString()
        database = Firebase.database.reference.child("user").child(id)
        database.addListenerForSingleValueEvent(profileListener)

        binding.cardSignOut.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireActivity(), WelcomeActivity1::class.java)
            startActivity(intent)
            activity?.finish()
        }

        binding.btnEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }

        binding.cardSavedContent.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_favoriteFragment)
        }

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        database.removeEventListener(profileListener)
    }

    private val profileListener = object : ValueEventListener {
        override fun onDataChange(dataSnapshot: DataSnapshot) {
            val profile = dataSnapshot.getValue<User>()

            if (profile != null) {
                Glide.with(requireContext())
                    .load(profile.profileImg)
                    .placeholder(R.drawable.account)
                    .into(binding.ivProfile)
                binding.tvName.text = profile.name.toString()
                binding.tvEmail.text = profile.email.toString()
            } else {
                Log.w("Firebase", "User data not found at this path.")
            }
        }

        override fun onCancelled(databaseError: DatabaseError) {
            Log.w("Firebase", "loadProfile:onCancelled", databaseError.toException())
        }
    }
}