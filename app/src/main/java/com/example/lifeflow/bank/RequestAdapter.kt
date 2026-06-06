package com.example.lifeflow.bank
import com.google.firebase.firestore.FirebaseFirestore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.google.firebase.Timestamp

class RequestAdapter(private val items: MutableList<RequestItem>) :
    RecyclerView.Adapter<RequestAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrigin: TextView = view.findViewById(R.id.tvOrigin)
        val tvBloodBadge: TextView = view.findViewById(R.id.tvBloodBadge)
        val tvUrgency: TextView = view.findViewById(R.id.tvUrgency)
        val tvNotifyCount: TextView = view.findViewById(R.id.tvNotifyCount)
        val btnNotifyAll: LinearLayout = view.findViewById(R.id.btnNotifyAll)
        val btnMatch: TextView = view.findViewById(R.id.btnMatch)
        val btnAbort: TextView = view.findViewById(R.id.btnAbort)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvOrigin.text = item.origin
        holder.tvBloodBadge.text = item.bloodGroup
        holder.tvNotifyCount.text = "NOTIFY ALL (${item.notifyCount})"
        holder.tvUrgency.text = item.urgency

        // 🔥 Blood badge styling
        when {
            item.bloodGroup.startsWith("AB") ->
                holder.tvBloodBadge.setBackgroundResource(R.drawable.badge_blue)

            item.bloodGroup.startsWith("B") ->
                holder.tvBloodBadge.setBackgroundResource(R.drawable.badge_blue)

            else ->
                holder.tvBloodBadge.setBackgroundResource(R.drawable.badge_red)
        }

        // 🔥 Urgency color
        if (item.urgency.equals("URGENT", ignoreCase = true)) {
            holder.tvUrgency.setTextColor(0xFFE53935.toInt())
        } else {
            holder.tvUrgency.setTextColor(0xFF1565C0.toInt())
        }

        // 🔥 Notify highlight
        holder.tvNotifyCount.setTextColor(
            if (item.notifyCount > 0) 0xFFF9A825.toInt()
            else 0xFF777777.toInt()
        )

        // 🔥 BUTTON ACTIONS

        holder.btnNotifyAll.setOnClickListener {

            val db = FirebaseFirestore.getInstance()

            val notification = hashMapOf(
                "bloodType" to item.bloodGroup,
                "message" to "Urgent need for ${item.bloodGroup}",
                "timestamp" to Timestamp.now()
            )

            db.collection("notifications")
                .add(notification)

            Toast.makeText(it.context, "Donors notified", Toast.LENGTH_SHORT).show()
        }

        holder.btnMatch.setOnClickListener {
            Toast.makeText(
                it.context,
                "Matching donors for ${item.bloodGroup}",
                Toast.LENGTH_SHORT
            ).show()
        }

        holder.btnAbort.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                items.removeAt(pos)
                notifyItemRemoved(pos)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    // 🔥 IMPORTANT: for Firestore updates
    fun updateData(newList: List<RequestItem>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}