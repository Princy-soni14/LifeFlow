package com.example.lifeflow.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.admin.HistoryLogAdmin
import com.example.lifeflow.R

class AdminHistoryAdapter(private val logs: MutableList<HistoryLogAdmin>) :
    RecyclerView.Adapter<AdminHistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvEntryClass: TextView = view.findViewById(R.id.tvEntryClass)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvAuth: TextView = view.findViewById(R.id.tvAuth)
        val tvTimestamp: TextView = view.findViewById(R.id.tvTimestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = logs[position]

        holder.tvEntryClass.text  = item.entryClass
        holder.tvDescription.text = item.description
        holder.tvAuth.text        = item.auth
        holder.tvTimestamp.text   = item.timestamp

        // 🔥 SAFE COLOR HANDLING
        when (item.entryClass.uppercase()) {

            "STOCK" -> {
                holder.tvEntryClass.setTextColor(0xFF7A4FD9.toInt())
                holder.tvEntryClass.setBackgroundResource(R.drawable.badge_stock)
            }

            "TRANSFER" -> {
                holder.tvEntryClass.setTextColor(0xFFC97A00.toInt())
                holder.tvEntryClass.setBackgroundResource(R.drawable.badge_transfer)
            }

            else -> {
                holder.tvEntryClass.setTextColor(0xFF444444.toInt())
                holder.tvEntryClass.setBackgroundResource(R.drawable.badge_default)
            }
        }
    }

    override fun getItemCount(): Int = logs.size

    // 🔥 IMPORTANT: for dynamic updates
    fun updateData(newLogs: List<HistoryLogAdmin>) {
        logs.clear()
        logs.addAll(newLogs)
        notifyDataSetChanged()
    }
}