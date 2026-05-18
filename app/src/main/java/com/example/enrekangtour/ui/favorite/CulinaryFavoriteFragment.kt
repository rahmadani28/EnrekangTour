package com.example.enrekangtour.ui.favorite

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.example.enrekangtour.data.CulinaryModel
import com.example.enrekangtour.databinding.FragmentCulinaryFavoriteBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database


class CulinaryFavoriteFragment : Fragment() {

    private var _binding: FragmentCulinaryFavoriteBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentCulinaryFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference
        val favoriteRef = database.child("favorite").child("culinary")
        favoriteRef.addValueEventListener(favoriteListener)
    }

    private fun getFavorite(culinary: List<CulinaryModel>) {
        val culinaryAdapter = CulinaryFavoriteAdapter()
        binding.rvCulinary.layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.VERTICAL, false)
        culinaryAdapter.submitList(culinary)
        binding.rvCulinary.adapter = culinaryAdapter
        Log.w("Recyler Favorite", "$culinary")
    }

    private val favoriteListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            val favoriteList = mutableListOf<CulinaryModel>()
            favoriteList.clear()
            val userId = auth.currentUser?.uid.toString()
            val culinarysRef = database.child("destination").child("culinary")

            binding.rvCulinary.visibility = View.GONE
            binding.progressBar.visibility = View.VISIBLE

            for (culinarySnapshot in snapshot.children) {
                val culinaryId = culinarySnapshot.key
                val isFavorite = culinarySnapshot.child(userId).getValue(Boolean::class.java) ?: false
                Log.w("Firebase Favorite", "$isFavorite")
                Log.w("culinary id", "$culinaryId")

                if (isFavorite) {
                    culinaryId?.let {
                        culinarysRef.child(it).addListenerForSingleValueEvent(object :
                            ValueEventListener {
                            override fun onDataChange(culinaryDataSnapshot: DataSnapshot) {
                                val culinary = culinaryDataSnapshot.getValue(CulinaryModel::class.java)

                                Log.w("Firebase Favorite", "$culinary")
                                if (culinary != null) {
                                    favoriteList.add(culinary)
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
            binding.rvCulinary.visibility = View.VISIBLE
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