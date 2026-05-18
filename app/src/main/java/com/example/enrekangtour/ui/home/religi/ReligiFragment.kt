package com.example.enrekangtour.ui.home.religi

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
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.FragmentReligiBinding
import com.example.enrekangtour.ui.home.ReligiAdapter
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database


class ReligiFragment : Fragment() {

    private var _binding: FragmentReligiBinding?= null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private val religiAdapter = ReligiAdapter()
    private val searchAdapter = SearchReligiAdapter()
    private var destinationList: List<DestinationModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentReligiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        showLoading(true)

        auth = FirebaseAuth.getInstance()
        database = Firebase.database.reference.child("destination").child("religi")
        database.addValueEventListener(religiListener)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private val religiListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            destinationList = snapshot.children.mapNotNull {
                it.getValue(DestinationModel::class.java)
            }

            religiAdapter.submitList(destinationList)
            showLoading(false)
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e("Firebase: ReligiFragment", "loadNature:onCancelled", error.toException())
            showLoading(false)
            Toast.makeText(requireContext(), "Gagal memuat data.", Toast.LENGTH_SHORT).show()
        }

    }

    private fun setupRecyclerView() {
        binding.rvReligi.apply {
            layoutManager = GridLayoutManager(requireContext(), 2, GridLayoutManager.HORIZONTAL, false)
            adapter = religiAdapter
        }

        binding.rvSearch.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = searchAdapter
        }
    }

    private fun filterList(query: String) {
        val filteredList = if (query.isEmpty()) {
            emptyList()
        } else {
            destinationList.filter { item ->
                item.name?.contains(query, ignoreCase = true) ?: true
            }
        }
        searchAdapter.submitList(filteredList)
    }

    private fun setupSearch() {
        with(binding) {
            searchView.setupWithSearchBar(searchBar)
            searchView.editText.setOnEditorActionListener { _, _, _ ->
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
        binding.rvReligi.visibility = if (state) View.GONE else View.VISIBLE
    }

    override fun onDestroy() {
        super.onDestroy()
        database.removeEventListener(religiListener)
    }
}