package com.example.nammakathey.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.nammakathey.databinding.ItemDistrictBinding
import com.example.nammakathey.model.District

class DistrictAdapter(
    private val districts: List<District>,
    private val onDistrictClick: (District) -> Unit
) : RecyclerView.Adapter<DistrictAdapter.DistrictViewHolder>() {

    class DistrictViewHolder(val binding: ItemDistrictBinding) : 
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DistrictViewHolder {
        val binding = ItemDistrictBinding.inflate(
            LayoutInflater.from(parent.context), 
            parent, 
            false
        )
        return DistrictViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DistrictViewHolder, position: Int) {
        val district = districts[position]
        holder.binding.tvDistrictName.text = district.name
        
        holder.binding.root.setOnClickListener {
            onDistrictClick(district)
        }
    }

    override fun getItemCount() = districts.size
}