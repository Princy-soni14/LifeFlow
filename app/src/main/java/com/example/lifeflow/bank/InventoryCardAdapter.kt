package com.example.lifeflow.bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class InventoryCardAdapter(private val items: List<InventoryCardItem>) :
    RecyclerView.Adapter<InventoryCardAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBloodGroup:   TextView  = view.findViewById(R.id.tvBloodGroup)
        val tvWholeBlood:   TextView  = view.findViewById(R.id.tvWholeBlood)
        val tvRbc:          TextView  = view.findViewById(R.id.tvRbc)
        val tvPlatelet:     TextView  = view.findViewById(R.id.tvPlatelet)
        val tvPlasma:       TextView  = view.findViewById(R.id.tvPlasma)
        val tvTotalPayload: TextView  = view.findViewById(R.id.tvTotalPayload)
        val btnConvert:     ImageView = view.findViewById(R.id.btnConvertCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvBloodGroup.text   = item.bloodGroup
        holder.tvWholeBlood.text   = item.wholeBlood.toString()
        holder.tvRbc.text          = item.rbc.toString()
        holder.tvPlatelet.text     = item.platelet.toString()
        holder.tvPlasma.text       = item.plasma.toString()
        holder.tvTotalPayload.text = "${item.total}u"

        holder.btnConvert.setOnClickListener {
            Toast.makeText(it.context, "Convert ${item.bloodGroup} — coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = items.size
}