package com.example.enrekangtour.ui.home.culinary

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.enrekangtour.data.CulinaryModel
import com.example.enrekangtour.databinding.FragmentCulinaryBinding
import com.example.enrekangtour.ui.home.CulinaryAdapter
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database

class CulinaryFragment : Fragment() {
    
    private var _binding: FragmentCulinaryBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference
    
    private val culinaryAdapter = CulinaryAdapter()
    private val searchAdapter = SearchCulinaryAdapter()
    private var culinaryList: List<CulinaryModel> = emptyList()
    
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentCulinaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        showLoading(true)

        database = Firebase.database.reference.child("destination").child("culinary")
        database.addValueEventListener(culinaryListener)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        binding.rvCulinary.apply {
            layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.VERTICAL, false)
            adapter = culinaryAdapter
        }

        binding.rvSearch.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private val culinaryListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            culinaryList = snapshot.children.mapNotNull { 
                it.getValue(CulinaryModel::class.java)
            }
            
            culinaryAdapter.submitList(culinaryList)
            showLoading(false)
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e("Firebase: CulinaryFragment", "loadCulinary:onCancelled", error.toException())
            showLoading(false)
            Toast.makeText(requireContext(), "Gagal memuat data.", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun filterList(query: String) {
        val filteredList = if (query.isEmpty()) {
            emptyList()
        } else {
            culinaryList.filter { item ->
                item.name?.contains(query, ignoreCase = true) ?: true
            }
        }
        searchAdapter.submitList(filteredList)
    }

    private fun setupSearch() {
        with(binding) {
            searchView.setupWithSearchBar(searchBar)
            searchView
                .editText
                .setOnEditorActionListener { _, _, _ ->
                    val query = searchView.text.toString()
                    filterList(query)
                    false
                }

            searchView.editText.addTextChangedListener {
                val query = searchView.text.toString()
                filterList(query)
            }
        }
    }

    private fun showLoading(state: Boolean) {
        binding.progressBar.visibility = if (state) View.VISIBLE else View.GONE
        binding.rvCulinary.visibility = if (state) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
        database.removeEventListener(culinaryListener)
    }
}