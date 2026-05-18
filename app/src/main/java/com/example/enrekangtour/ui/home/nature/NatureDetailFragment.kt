package com.example.enrekangtour.ui.home.nature

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.enrekangtour.R
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.FragmentNatureDetailBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue

class NatureDetailFragment : Fragment() {

    private var _binding: FragmentNatureDetailBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var isFavorite = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentNatureDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = NatureDetailFragmentArgs.fromBundle(requireArguments()).idNature

        auth = FirebaseAuth.getInstance()
        val id = auth.currentUser?.uid.toString()
        database = Firebase.database.reference

        val favoriteRef = database.child("favorite").child("nature").child(args).child(id)
        favoriteRef.addValueEventListener(favoriteListener)

        val natureRef = database.child("destination").child("nature").child(args)
        natureRef.addValueEventListener(natureDetailListener)
        Log.d("Firebase detail args", args)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnFavorite.setOnClickListener {
            addFavorite(favoriteRef)
        }
    }

    private val natureDetailListener = object : ValueEventListener {
        override fun onDataChange(dataSnapshot: DataSnapshot) {
            val detail = dataSnapshot.getValue<DestinationModel>()

            if (detail != null) {
                Glide.with(binding.root)
                    .load(detail.img_url)
                    .into(binding.ivNature)
                binding.tvItemName.text = detail.name
                binding.tvItemLocation.text = detail.location
                binding.tvItemTime.text = detail.time
                binding.tvItemDesc.text = detail.description
                if (detail.rating != null) {
                    binding.ratingBar.rating = detail.rating.toFloat()
                    binding.tvRating.text = detail.rating.toString()
                } else {
                    binding.ratingBar.rating = 1f
                }

//                if (detail.maps.isNullOrEmpty()) {
//                    binding.btnMaps.visibility = View.GONE
//                } else {
//                    binding.btnMaps.setOnClickListener {
//                        val gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode("${detail.maps}"))
//                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
//                        mapIntent.setPackage("com.google.android.apps.maps")
//                        startActivity(mapIntent)
//                    }
//                }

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

        isFavorite = !isFavorite

        favoriteRef.setValue(isFavorite).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                updateFavoriteButton()
                val message = if (isFavorite) "Added to favorites!" else "Removed from favorites!"
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                } else {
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
        database.removeEventListener(natureDetailListener)
        database.removeEventListener(favoriteListener)
        _binding = null
    }
}