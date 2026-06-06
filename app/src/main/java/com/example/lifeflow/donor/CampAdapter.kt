package com.example.lifeflow.donor

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.google.android.material.button.MaterialButton

class CampAdapter(
    private val context: Context,
    private val camps: List<Camp>
) : RecyclerView.Adapter<CampAdapter.CampViewHolder>() {

    inner class CampViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)
        val txtBankName: TextView = itemView.findViewById(R.id.txtBankName)
        val txtAddress: TextView = itemView.findViewById(R.id.txtAddress)
        val txtTime: TextView = itemView.findViewById(R.id.txtTime)
        val txtDate: TextView = itemView.findViewById(R.id.txtDate)
        val btnDonate: MaterialButton = itemView.findViewById(R.id.btnDonate)
        val btnNavigate: MaterialButton = itemView.findViewById(R.id.btnNavigate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CampViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_camp, parent, false)
        return CampViewHolder(view)
    }

    override fun getItemCount(): Int = camps.size

    override fun onBindViewHolder(holder: CampViewHolder, position: Int) {
        val camp = camps[position]

        holder.txtBankName.text = camp.bankName
        holder.txtAddress.text = camp.address
        holder.txtTime.text = camp.time
        holder.txtDate.text = camp.date
        holder.txtStatus.text = camp.status.uppercase()

        // 🔥 STATUS COLOR (SAFE)
        if (camp.status.equals("URGENT", ignoreCase = true)) {
            holder.txtStatus.setBackgroundColor(0xFFE53935.toInt())
        } else {
            holder.txtStatus.setBackgroundColor(0xFF1565C0.toInt())
        }

        // 🔥 SHOW/HIDE DONATE BUTTON
        holder.btnDonate.visibility =
            if (camp.status.equals("NORMAL", ignoreCase = true)) View.VISIBLE else View.GONE

        holder.btnDonate.setOnClickListener {
            Toast.makeText(
                context,
                "Donation request sent to ${camp.bankName}",
                Toast.LENGTH_SHORT
            ).show()
        }

        // 🔥 NAVIGATION (MAPS)
        holder.btnNavigate.setOnClickListener {
            val query = Uri.encode(camp.address)
            val mapUri = Uri.parse("geo:0,0?q=$query")

            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
            mapIntent.setPackage("com.google.android.apps.maps")

            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                val browserUri = Uri.parse("https://maps.google.com/?q=$query")
                context.startActivity(Intent(Intent.ACTION_VIEW, browserUri))
            }
        }
    }
}