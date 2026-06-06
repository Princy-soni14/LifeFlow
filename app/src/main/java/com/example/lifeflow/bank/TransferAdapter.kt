package com.example.lifeflow.bank

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class TransferAdapter(private val transfers: MutableList<Transfer>) :
    RecyclerView.Adapter<TransferAdapter.TransferViewHolder>() {

    class TransferViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val movement: TextView = itemView.findViewById(R.id.tvMovement)
        val direction: TextView = itemView.findViewById(R.id.tvDirection)
        val units: TextView = itemView.findViewById(R.id.tvUnits)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
        val time: TextView = itemView.findViewById(R.id.tvTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransferViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transfer, parent, false)
        return TransferViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransferViewHolder, position: Int) {
        val transfer = transfers[position]

        holder.movement.text = transfer.movement
        holder.direction.text = transfer.direction
        holder.units.text = transfer.units
        holder.status.text = transfer.status
        holder.time.text = transfer.time

        // 🔥 SAFE COLOR
        val color = when (transfer.status.uppercase()) {
            "APPROVED" -> "#2E7D32"
            "PENDING" -> "#EF6C00"
            "REJECTED" -> "#C62828"
            else -> "#555555"
        }

        holder.status.setTextColor(Color.parseColor(color))
    }

    override fun getItemCount(): Int = transfers.size

    // 🔥 UPDATE METHOD
    fun updateData(newList: List<Transfer>) {
        transfers.clear()
        transfers.addAll(newList)
        notifyDataSetChanged()
    }
}