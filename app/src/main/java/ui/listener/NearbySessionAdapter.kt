package com.syncwave.app.ui.listener

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.syncwave.app.databinding.ItemNearbySessionBinding
import com.syncwave.app.model.NearbyDiscoveredSession

class NearbySessionAdapter(
    private val items: MutableList<NearbyDiscoveredSession>,
    private val onClick: (NearbyDiscoveredSession) -> Unit
) : RecyclerView.Adapter<NearbySessionAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemNearbySessionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NearbyDiscoveredSession) {
            binding.tvSessionName.text = item.endpointName
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemNearbySessionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}