package com.example.lifeflow.bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class HistoryAdapter(private val logs: MutableList<HistoryLog>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBadgeUser: TextView = view.findViewById(R.id.tv_badge_user)
        val tvBadgeAuth: TextView = view.findViewById(R.id.tv_badge_auth)
        val tvDescMain: TextView  = view.findViewById(R.id.tv_desc_main)
        val tvDescSub: TextView   = view.findViewById(R.id.tv_desc_sub)
        val tvTimestamp: TextView = view.findViewById(R.id.tv_timestamp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_log, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val log = logs[position]

        holder.tvBadgeUser.text = log.badgeUser
        holder.tvBadgeAuth.text = log.badgeAuth
        holder.tvDescMain.text  = log.descMain
        holder.tvDescSub.text   = log.descSub
        holder.tvTimestamp.text = log.timestamp
    }

    override fun getItemCount(): Int = logs.size

    // 🔥 for Firestore updates
    fun updateData(newLogs: List<HistoryLog>) {
        logs.clear()
        logs.addAll(newLogs)
        notifyDataSetChanged()
    }
}