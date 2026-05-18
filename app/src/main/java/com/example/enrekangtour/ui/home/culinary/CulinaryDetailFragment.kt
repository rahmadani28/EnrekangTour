package com.example.enrekangtour.ui.home.culinary

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.enrekangtour.R
import com.example.enrekangtour.data.CulinaryModel
import com.example.enrekangtour.databinding.FragmentCulinaryDetailBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue

class CulinaryDetailFragment : Fragment() {

    private var _binding: FragmentCulinaryDetailBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private lateinit var favoriteRef: DatabaseReference
    private var isFavorite = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentCulinaryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = CulinaryDetailFragmentArgs.fromBundle(requireArguments()).idCulinary

        auth = FirebaseAuth.getInstance()
        val id = auth.currentUser?.uid.toString()
        database = Firebase.database.reference

        val culinaryRef = database.child("destination").child("culinary").child(args)
        culinaryRef.addValueEventListener(culinaryDetailListener)

        favoriteRef = database.child("favorite").child("culinary").child(args).child(id)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnFavorite.setOnClickListener {
            addFavorite(favoriteRef)
        }
    }

    override fun onStart() {
        super.onStart()
        favoriteRef.addValueEventListener(favoriteListener)
    }

    override fun onStop() {
        super.onStop()
        database.removeEventListener(favoriteListener)
    }

    private val culinaryDetailListener = object : ValueEventListener {
        override fun onDataChange(dataSnapshot: DataSnapshot) {
            val detail = dataSnapshot.getValue<CulinaryModel>()

            if (detail != null) {
                Glide.with(binding.root)
                    .load(detail.img_url)
                    .into(binding.ivCulinary)

                binding.tvItemName.text = detail.name
                binding.tvItemLocation.text = detail.resto
                binding.tvItemDesc.text = detail.description

                if (detail.placeName.isNullOrEmpty()) {
                    binding.btnMaps.visibility = View.GONE
                } else {
                    binding.btnMaps.setOnClickListener {
                        val placeName = detail.placeName
                        val placeId = detail.placeId
                        val url = "https://www.google.com/maps/search/?api=1&query=${Uri.encode(placeName)}&query_place_id=$placeId"

                        val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        mapIntent.setPackage("com.google.android.apps.maps")
                        startActivity(mapIntent)
                    }
                }

                Log.w("Firebase detail", detail.toString())
            } else {
                Log.w("Firebase detail", "NatureDetail not found at this path.")
            }
        }

        override fun onCancelled(databaseError: DatabaseError) {
            Log.w("Firebase detail", "loadNatureDetail:onCancelled", databaseError.toException())
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun addFavorite(favoriteRef: DatabaseReference) {
        if (_binding == null) return
        binding.btnFavorite.isEnabled = false
        isFavorite = !isFavorite

        favoriteRef.setValue(isFavorite).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                binding.btnFavorite.isEnabled = true
                updateFavoriteButton()
                val message = if (isFavorite) "Added to favorites!" else "Removed from favorites!"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            } else {
                binding.btnFavorite.isEnabled = true
                Toast.makeText(requireContext(), "Failed to update favorite status.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val favoriteListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            if (snapshot.exists()) {
                isFavorite = snapshot.getValue(Boolean::class.java) ?: false
                updateFavoriteButton()
            } else {
                isFavorite = false
                updateFavoriteButton()
            }
        }

        override fun onCancelled(error: DatabaseError) {
            Log.w("Firebase detail", "checkFavorite:onCancelled", error.toException())
        }
    }

    private fun updateFavoriteButton() {
        if (_binding == null) return

        if (isFavorite) {
            binding.btnFavorite.setImageResource(R.drawable.favorite_fill_24dp)
        } else {
            binding.btnFavorite.setImageResource(R.drawable.favorite_outline_24dp)
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        database.removeEventListener(culinaryDetailListener)
        _binding = null
    }
}