package com.example.enrekangtour.ui.favorite

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.ItemDestinationBinding

class NatureFavoriteAdapter: ListAdapter<DestinationModel, NatureFavoriteAdapter.MyViewHolder>(DIFF_CALLBACK) {

    inner class MyViewHolder(private val binding: ItemDestinationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(nature: DestinationModel) {
            Glide.with(binding.root)
                .load(nature.img_url)
                .into(binding.ivItemPhoto)

            binding.tvItemName.text = nature.name
            binding.tvItemLocation.text = nature.location
            binding.tvRating.text = nature.rating
            binding.btnFavorite.visibility = View.GONE

            if (nature.rating != null) {
                binding.ratingBar.rating = nature.rating.toFloat()
                binding.tvRating.text = nature.rating.toString()
            } else {
                binding.ratingBar.rating = 1f
            }

            binding.root.setOnClickListener {
                val action = FavoriteFragmentDirections.actionFavoriteFragmentToNatureDetailFragment()
                action.idNature = nature.id!!
                itemView.findNavController().navigate(action)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemDestinationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return  MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val destination = getItem(position)
        holder.bind(destination)
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<DestinationModel>() {
            override fun areItemsTheSame(oldItem: DestinationModel, newItem: DestinationModel): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: DestinationModel, newItem: DestinationModel): Boolean {
                return oldItem == newItem
            }
        }
    }
}