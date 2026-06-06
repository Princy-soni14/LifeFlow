package com.example.lifeflow.bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class HubMatrixAdapter(private val list: List<HubMatrixItem>) :
    RecyclerView.Adapter<HubMatrixAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBlood: TextView = view.findViewById(R.id.tvBlood)
        val tvWhole: TextView = view.findViewById(R.id.tvWhole)
        val tvRbc: TextView = view.findViewById(R.id.tvRbc)
        val tvPlatelet: TextView = view.findViewById(R.id.tvPlatelet)
        val tvPlasma: TextView = view.findViewById(R.id.tvPlasma)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hub_matrix, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.tvBlood.text = item.bloodType
        holder.tvWhole.text = item.whole.toString()
        holder.tvRbc.text = item.rbc.toString()
        holder.tvPlatelet.text = item.platelet.toString()
        holder.tvPlasma.text = item.plasma.toString()
    }
}