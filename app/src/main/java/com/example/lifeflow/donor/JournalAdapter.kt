package com.example.lifeflow.donor

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class JournalAdapter(
    private val context: Context,
    private val entries: List<JournalEntry>   // ✅ FIXED (List instead of MutableList)
) : RecyclerView.Adapter<JournalAdapter.JournalViewHolder>() {

    inner class JournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView      = itemView.findViewById(R.id.tvJournalDate)
        val tvActivity: TextView  = itemView.findViewById(R.id.tvJournalActivity)
        val tvSourceHub: TextView = itemView.findViewById(R.id.tvJournalHub)
        val tvLoad: TextView      = itemView.findViewById(R.id.tvJournalLoad)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_journal_row, parent, false)
        return JournalViewHolder(view)
    }

    override fun getItemCount(): Int = entries.size

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        val entry = entries[position]

        holder.tvDate.text = entry.date
        holder.tvActivity.text = entry.activity
        holder.tvSourceHub.text = entry.sourceHub
        holder.tvLoad.text = entry.load

        // 🔥 SAFE COLOR HANDLING
        val color = when {
            entry.load.startsWith("+") -> "#2E7D32" // green
            entry.load.startsWith("-") -> "#C62828" // red
            else -> "#555555"                      // neutral
        }

        holder.tvLoad.setTextColor(Color.parseColor(color))
    }
}