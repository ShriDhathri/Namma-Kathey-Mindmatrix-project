package com.example.nammakathey.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.nammakathey.databinding.ItemBadgeBinding
import com.example.nammakathey.model.Badge

class BadgeAdapter(private val badges: List<Badge>) :
    RecyclerView.Adapter<BadgeAdapter.BadgeViewHolder>() {

    class BadgeViewHolder(val binding: ItemBadgeBinding) : 
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BadgeViewHolder {
        val binding = ItemBadgeBinding.inflate(
            LayoutInflater.from(parent.context), 
            parent, 
            false
        )
        return BadgeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BadgeViewHolder, position: Int) {
        val badge = badges[position]
        holder.binding.tvBadgeName.text = badge.name
        holder.binding.tvBadgeDescription.text = badge.description
        
        if (badge.isUnlocked) {
            holder.binding.ivBadgeIcon.alpha = 1.0f
            holder.binding.ivLock.visibility = View.GONE
        } else {
            holder.binding.ivBadgeIcon.alpha = 0.3f
            holder.binding.ivLock.visibility = View.VISIBLE
        }
    }

    override fun getItemCount() = badges.size
}