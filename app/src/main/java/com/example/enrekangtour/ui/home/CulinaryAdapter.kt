package com.example.enrekangtour.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.enrekangtour.data.CulinaryModel
import com.example.enrekangtour.databinding.ItemCulinaryBinding
import com.example.enrekangtour.ui.home.culinary.CulinaryFragmentDirections

class CulinaryAdapter: ListAdapter<CulinaryModel, CulinaryAdapter.MyViewHolder>(DIFF_CALLBACK) {

    inner class MyViewHolder(private val binding: ItemCulinaryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(culinary: CulinaryModel) {
            Glide.with(binding.root)
                .load(culinary.img_url)
                .into(binding.ivItem)

            binding.tvItemName.text = culinary.name

            binding.root.setOnClickListener {
                val action = CulinaryFragmentDirections.actionCulinaryFragmentToCulinaryDetailFragment()
                action.idCulinary = culinary.id!!
                itemView.findNavController().navigate(action)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemCulinaryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return  MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val culinary = getItem(position)
        holder.bind(culinary)
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CulinaryModel>() {
            override fun areItemsTheSame(oldItem: CulinaryModel, newItem: CulinaryModel): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: CulinaryModel, newItem: CulinaryModel): Boolean {
                return oldItem == newItem
            }
        }
    }
}