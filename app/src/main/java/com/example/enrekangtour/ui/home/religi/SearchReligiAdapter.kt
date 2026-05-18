package com.example.enrekangtour.ui.home.religi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.enrekangtour.data.DestinationModel
import com.example.enrekangtour.databinding.ItemSearchBinding

class SearchReligiAdapter: ListAdapter<DestinationModel, SearchReligiAdapter.MyViewHolder>(
    DIFF_CALLBACK) {
    inner class MyViewHolder(private val binding: ItemSearchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(religi: DestinationModel) {
            Glide.with(binding.root)
                .load(religi.img_url)
                .into(binding.ivItemPhoto)

            binding.tvItemName.text = religi.name
            binding.root.setOnClickListener {
                val action = ReligiFragmentDirections.actionReligiFragmentToReligiDetailFragment()
                action.idReligi = religi.id!!
                itemView.findNavController().navigate(action)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = ItemSearchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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