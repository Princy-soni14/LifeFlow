package com.example.lifeflow.bank

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.google.android.material.button.MaterialButton

class InventoryAdapter(
    private val list: List<InventoryModel>,
    private val onConvertClick: (InventoryModel) -> Unit
) : RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder>(){

    class InventoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val tvClass: TextView = view.findViewById(R.id.tvClass)
        val tvComponent: TextView = view.findViewById(R.id.tvComponent)
        val tvUnits: TextView = view.findViewById(R.id.tvUnits)
        val tvStockStatus: TextView = view.findViewById(R.id.tvStockStatus)
        val btnConvert: MaterialButton = view.findViewById(R.id.btnConvert)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InventoryViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_inventory, parent, false)

        return InventoryViewHolder(view)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: InventoryViewHolder, position: Int) {

        val item = list[position]

        holder.tvClass.text = item.bloodType
        holder.tvComponent.text = item.component
        holder.tvUnits.text = item.units.toString()

        if (item.units <= 2) {

            holder.tvStockStatus.text = "LOW STOCK"
            holder.tvStockStatus.setTextColor(Color.RED)
            holder.btnConvert.visibility = View.GONE

        } else {

            holder.tvStockStatus.text = ""
            holder.btnConvert.visibility = View.VISIBLE

            holder.btnConvert.setOnClickListener {
                onConvertClick(item)
            }
        }
    }
}