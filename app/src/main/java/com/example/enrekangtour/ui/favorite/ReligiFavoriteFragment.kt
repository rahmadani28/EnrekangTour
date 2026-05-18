package com.example.enrekangtour.ui.favorite

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.enrekangtour.R
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.FragmentReligiFavoriteBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class ReligiFavoriteFragment : Fragment() {

    private var _binding: FragmentReligiFavoriteBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentReligiFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference
        val favoriteRef = database.child("favorite").child("religi")
        favoriteRef.addValueEventListener(favoriteListener)
    }

    private fun getFavorite(destination: List<DestinationModel>) {
        val religiAdapter = ReligiFavoriteAdapter()
        binding.rvReligi.layoutManager = LinearLayoutManager(requireContext())
        religiAdapter.submitList(destination)
        binding.rvReligi.adapter = religiAdapter
        Log.w("Recyler Favorite", "$destination")
    }

    private val favoriteListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val favoriteList = mutableListOf<DestinationModel>()
            favoriteList.clear()
            val userId = auth.currentUser?.uid.toString()
            val destinationsRef = database.child("destination").child("religi")

            binding.rvReligi.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE

            for (destinationSnapshot in snapshot.children) {
                val destinationId = destinationSnapshot.key
                val isFavorite = destinationSnapshot.child(userId).getValue(Boolean::class.java) ?: false
                Log.w("Firebase Favorite", "$isFavorite")
                Log.w("destination id", "$destinationId")

                if (isFavorite) {
                    destinationId?.let {
                        destinationsRef.child(it).addListenerForSingleValueEvent(object :
                            ValueEventListener {
                            override fun onDataChange(destinationDataSnapshot: DataSnapshot) {
                                val destination = destinationDataSnapshot.getValue(DestinationModel::class.java)

                                Log.w("Firebase Favorite", "$destination")
                                if (destination != null) {
                                    favoriteList.add(destination)
                                    Log.w("Favorite List", "$favoriteList")
                                    getFavorite(favoriteList)
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                Log.e("Firebase", "Error: ${error.message}")
                            }
                        })
                    }
                }
            }
            binding.rvReligi.visibility = View.VISIBLE
            binding.progressBar.visibility = View.GONE
        }

        override fun onCancelled(error: DatabaseError) {
            Log.w("Firebase detail", "checkFavorite:onCancelled", error.toException())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        database.removeEventListener(favoriteListener)
    }
}