package com.example.polyhome

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GuestsAdapter(
    private val guests: List<GuestUser>,
    private val onRemoveClick: (GuestUser) -> Unit
) : RecyclerView.Adapter<GuestsAdapter.GuestViewHolder>() {

    class GuestViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvGuestLogin: TextView = view.findViewById(R.id.tvGuestLogin)
        val tvGuestRole: TextView = view.findViewById(R.id.tvGuestRole)
        val btnRemoveGuest: Button = view.findViewById(R.id.btnRemoveGuest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_guest, parent, false)
        return GuestViewHolder(view)
    }

    override fun onBindViewHolder(holder: GuestViewHolder, position: Int) {
        val guest = guests[position]
        holder.tvGuestLogin.text = guest.userLogin
        holder.tvGuestRole.text = if (guest.owner == 1) "Propriétaire" else "Invité"

        if (guest.owner == 1) {
            holder.btnRemoveGuest.visibility = View.GONE
        } else {
            holder.btnRemoveGuest.visibility = View.VISIBLE
            holder.btnRemoveGuest.setOnClickListener { onRemoveClick(guest) }
        }
    }

    override fun getItemCount() = guests.size
}