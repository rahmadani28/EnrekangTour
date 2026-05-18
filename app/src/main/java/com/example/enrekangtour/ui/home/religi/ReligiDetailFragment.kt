package com.example.enrekangtour.ui.home.religi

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
import com.example.enrekangtour.databinding.FragmentReligiDetailBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import com.google.firebase.database.getValue

class ReligiDetailFragment : Fragment() {

    private var _binding: FragmentReligiDetailBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var isFavorite = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentReligiDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = ReligiDetailFragmentArgs.fromBundle(requireArguments()).idReligi

        auth = FirebaseAuth.getInstance()
        val id = auth.currentUser?.uid.toString()
        database = Firebase.database.reference

        val favoriteRef = database.child("favorite").child("religi").child(args).child(id)
        favoriteRef.addListenerForSingleValueEvent(favoriteListener)

        val religiRef = database.child("destination").child("religi").child(args)
        religiRef.addValueEventListener(religiDetailListener)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnFavorite.setOnClickListener {
            addFavorite(favoriteRef)
        }
    }

    private val religiDetailListener = object : ValueEventListener {
        override fun onDataChange(dataSnapshot: DataSnapshot) {
            val detail = dataSnapshot.getValue<DestinationModel>()

            if (detail != null) {
                Glide.with(binding.root)
                    .load(detail.img_url)
                    .into(binding.ivReligi)
                binding.tvItemName.text = detail.name
                binding.tvItemLocation.text = detail.location
                binding.tvItemTime.text = detail.time
                binding.tvItemDesc.text = detail.description
                binding.tvRating.visibility = View.INVISIBLE
                binding.imgStars.visibility = View.GONE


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
                Log.w("Firebase detail", "religiDetail not found at this path.")
            }
        }

        override fun onCancelled(databaseError: DatabaseError) {
            Log.w("Firebase detail", "loadReligiDetail:onCancelled", databaseError.toException())
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun addFavorite(favoriteRef: DatabaseReference) {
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
        _binding = null
        database.removeEventListener(religiDetailListener)
    }
}