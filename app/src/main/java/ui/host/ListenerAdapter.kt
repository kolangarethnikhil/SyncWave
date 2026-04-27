package com.syncwave.app.ui.host

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.syncwave.app.databinding.ItemListenerBinding
import com.syncwave.app.model.ConnectedListener

class ListenerAdapter(
    private val listeners: List<ConnectedListener>,
    private val onVolumeChange: (deviceId: String, volume: Int) -> Unit
) : RecyclerView.Adapter<ListenerAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemListenerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(listener: ConnectedListener) {
            binding.tvDeviceName.text = listener.deviceName
            binding.tvLatency.text =
                if (listener.latencyMs > 0) "${listener.latencyMs} ms latency"
                else "Calibrating…"

            binding.tvAvatar.text =
                listener.deviceName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

            binding.volumeSlider.clearOnChangeListeners()
            binding.volumeSlider.value = listener.volume.toFloat()
            binding.volumeSlider.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    onVolumeChange(listener.deviceId, value.toInt())
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemListenerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(listeners[position])
    }

    override fun getItemCount(): Int = listeners.size
}