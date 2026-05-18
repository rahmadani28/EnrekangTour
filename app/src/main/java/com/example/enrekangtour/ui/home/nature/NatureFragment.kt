package com.example.enrekangtour.ui.home.nature

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.FragmentNatureBinding
import com.example.enrekangtour.ui.home.NatureAdapter
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class NatureFragment : Fragment() {

    private var _binding: FragmentNatureBinding ?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private val natureAdapter = NatureAdapter()
    private val searchAdapter = SearchNatureAdapter()
    private var destinationList: List<DestinationModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentNatureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        showLoading(true)

        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference.child("destination").child("nature")
        database.addValueEventListener(natureListener)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        binding.rvNature.apply {
            layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.HORIZONTAL, false)
            adapter = natureAdapter
        }

        binding.rvSearch.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private val natureListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {

            destinationList = snapshot.children.mapNotNull {
                it.getValue(DestinationModel::class.java)
            }
            Log.d("Firebase: NatureFragment", "Loaded ${destinationList.size} items")

            natureAdapter.submitList(destinationList)
            showLoading(false)
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e("Firebase: NatureFragment", "loadNature:onCancelled", error.toException())
            showLoading(false)
            Toast.makeText(requireContext(), "Gagal memuat data.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun filterList(query: String) {
        Log.d("Firebase: NatureFragment", "DestinationList $destinationList")
        val filteredList = if (query.isEmpty()) {
            emptyList()
        } else {
            destinationList.filter { item ->
                item.name?.contains(query, ignoreCase = true) ?: true
            }
        }
        Log.d("Firebase: NatureFragment", "Query Function = $query")
        Log.d("Firebase: NatureFragment", "FilteredList $filteredList")
        searchAdapter.submitList(filteredList)
    }

    private fun setupSearch() {
        with(binding) {
            searchView.setupWithSearchBar(searchBar)
            searchView
                .editText
                .setOnEditorActionListener { _, _, _ ->
                    val query = searchView.text.toString()
                    Log.d("Firebase: NatureFragment", "Query = $query")
                    filterList(query)
                    false
                }

            searchView.editText.addTextChangedListener {
                val query = searchView.text.toString()
                Log.d("Firebase: NatureFragment", "Query = $query")
                filterList(query)
            }
        }
    }

    private fun showLoading(state: Boolean) {
        binding.progressBar.visibility = if (state) View.VISIBLE else View.GONE
        binding.rvNature.visibility = if (state) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        database.removeEventListener(natureListener)
    }
}