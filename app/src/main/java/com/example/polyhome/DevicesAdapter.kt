package com.example.polyhome

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView

class DevicesAdapter(
    private val devices: List<Device>,
    private val onCommandClick: (Device, String) -> Unit
) : RecyclerView.Adapter<DevicesAdapter.DeviceViewHolder>() {

    private val sortedDevices = devices.sortedWith(compareBy { it.type })

    class DeviceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDevice: TextView = view.findViewById(R.id.tvDevice)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val llCommands: LinearLayout = view.findViewById(R.id.llCommands)
        val imgDevice: ImageView = view.findViewById(R.id.imgDevice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_device, parent, false)
        return DeviceViewHolder(view)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        val device = sortedDevices[position]
        val previousDevice = if (position > 0) sortedDevices[position - 1] else null

        if (previousDevice == null || previousDevice.type != device.type) {
            holder.tvCategory.visibility = View.VISIBLE
            holder.tvCategory.text = when (device.type) {
                "light" -> "Lumières"
                "rolling shutter" -> "Volets"
                "garage door" -> "Garage"
                else -> device.type
            }
        } else {
            holder.tvCategory.visibility = View.GONE
        }

        holder.tvDevice.text = device.id

        holder.imgDevice.setImageResource(when (device.type) {
            "light" -> R.drawable.ic_lightbulb
            "rolling shutter" -> R.drawable.ic_blinds
            "garage door" -> R.drawable.ic_garage
            else -> R.drawable.ic_lightbulb
        })

        holder.imgDevice.setColorFilter(when (device.type) {
            "light" -> "#FFA500".toColorInt()
            "rolling shutter" -> "#2196F3".toColorInt()
            "garage door" -> "#4CAF50".toColorInt()
            else -> "#333333".toColorInt()
        })

        holder.llCommands.removeAllViews()
        for (command in device.availableCommands) {
            val btn = Button(holder.itemView.context)
            btn.text = command
            btn.setOnClickListener { onCommandClick(device, command) }
            holder.llCommands.addView(btn)
        }
    }

    override fun getItemCount() = sortedDevices.size
}