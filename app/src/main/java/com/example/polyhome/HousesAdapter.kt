package com.example.polyhome

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView

class HousesAdapter(
    private val houses: List<House>,
    private val onHouseClick: (House) -> Unit
) : RecyclerView.Adapter<HousesAdapter.HouseViewHolder>() {

    class HouseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvHouse: TextView = view.findViewById(R.id.tvHouse)
        val tvOwner: TextView = view.findViewById(R.id.tvOwner)
        val imgHouse: ImageView = view.findViewById(R.id.imgHouse)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HouseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_house, parent, false)
        return HouseViewHolder(view)
    }

    override fun onBindViewHolder(holder: HouseViewHolder, position: Int) {
        val house = houses[position]
        holder.tvHouse.text = holder.itemView.context
            .getString(R.string.title_house, house.houseId)
        holder.tvOwner.text = if (house.owner) {
            holder.itemView.context.getString(R.string.role_owner)
        } else {
            holder.itemView.context.getString(R.string.role_guest)
        }
        holder.imgHouse.setImageResource(R.drawable.ic_home)
        holder.imgHouse.setColorFilter(
            if (house.owner) "#4CAF50".toColorInt()
            else "#2196F3".toColorInt()
        )
        holder.itemView.setOnClickListener { onHouseClick(house) }
    }

    override fun getItemCount() = houses.size
}