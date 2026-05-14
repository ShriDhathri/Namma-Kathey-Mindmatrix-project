package com.example.nammakathey.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.nammakathey.databinding.ItemStoryPageBinding

class StoryPagerAdapter(
    private val storyPages: List<String>,
    private val imageUrl: String?
) : RecyclerView.Adapter<StoryPagerAdapter.StoryViewHolder>() {

    inner class StoryViewHolder(private val binding: ItemStoryPageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        fun bind(text: String) {
            binding.tvStoryText.text = text
            binding.ivIllustration.load(imageUrl) {
                crossfade(true)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val binding = ItemStoryPageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        holder.bind(storyPages[position])
    }

    override fun getItemCount(): Int = storyPages.size
}