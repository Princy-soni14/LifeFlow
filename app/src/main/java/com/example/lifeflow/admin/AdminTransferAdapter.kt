package com.example.lifeflow.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.other.NotificationHelper
import com.example.lifeflow.R
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Context
import androidx.appcompat.app.AlertDialog

class AdminTransferAdapter(
    private val items: MutableList<AdminTransferItem>,
    private val docIds: MutableList<String>
) : RecyclerView.Adapter<AdminTransferAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRoute: TextView = view.findViewById(R.id.tvRoute)
        val tvInitiator: TextView = view.findViewById(R.id.tvInitiator)
        val tvPayload: TextView = view.findViewById(R.id.tvPayload)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val layoutActions: LinearLayout = view.findViewById(R.id.layoutActions)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transfer_admin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvRoute.text = "${item.from} → ${item.to}"
        holder.tvInitiator.text = item.initiator
        holder.tvPayload.text = item.payload
        holder.tvStatus.text = item.status

        when (item.status.uppercase()) {

            "APPROVED" -> {
                holder.tvStatus.setTextColor(0xFF2E8B57.toInt())
                holder.tvStatus.setBackgroundColor(0xFFE8F5E9.toInt())
                holder.layoutActions.visibility = View.GONE
            }

            "PENDING" -> {
                holder.tvStatus.setTextColor(0xFFF9A825.toInt())
                holder.tvStatus.setBackgroundColor(0xFFFFFDE7.toInt())
                //holder.layoutActions.visibility = View.VISIBLE
                holder.layoutActions.visibility = View.GONE
            }

            "REJECTED" -> {
                holder.tvStatus.setTextColor(0xFFE53935.toInt())
                holder.tvStatus.setBackgroundColor(0xFFFFEBEE.toInt())
                holder.layoutActions.visibility = View.GONE
            }
        }


        holder.itemView.setOnClickListener {

            val pos = holder.adapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener

            val currentItem = items[pos]

            // 👉 Only open dialog if PENDING
            if (currentItem.status.uppercase() != "PENDING") return@setOnClickListener

            showTransferDialog(holder.itemView.context, currentItem, docIds[pos])
        }
    }
    private fun showTransferDialog(
        context: Context,
        item: AdminTransferItem,
        docId: String
    ) {

        val view = LayoutInflater.from(context)
            .inflate(R.layout.dialog_transfer_details, null)

        val tvDetails = view.findViewById<TextView>(R.id.tvDetails)
        val btnApprove = view.findViewById<MaterialButton>(R.id.btnApprove)
        val btnReject = view.findViewById<MaterialButton>(R.id.btnReject)

        // ✅ Fill details
        tvDetails.text = """
From: ${item.from}
To: ${item.to}
Payload: ${item.payload}
Status: ${item.status}
""".trimIndent()

        val dialog = AlertDialog.Builder(context)
            .setView(view)
            .create()

        dialog.show()

        val db = FirebaseFirestore.getInstance()

        // 🔥 APPROVE
        btnApprove.setOnClickListener {

            btnApprove.isEnabled = false
            btnReject.isEnabled = false

            db.collection("blood_transfers")
                .document(docId)
                .update("status", "APPROVED")
                .addOnSuccessListener {

                    val pos = docIds.indexOf(docId)
                    if (pos != -1) {
                        items[pos] = items[pos].copy(status = "APPROVED")
                        notifyItemChanged(pos)
                    }

                    Toast.makeText(context, "Approved ✔", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener {
                    Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                    btnApprove.isEnabled = true
                    btnReject.isEnabled = true
                }
        }

        // 🔥 REJECT
        btnReject.setOnClickListener {

            btnApprove.isEnabled = false
            btnReject.isEnabled = false

            db.collection("blood_transfers")
                .document(docId)
                .update("status", "REJECTED")
                .addOnSuccessListener {

                    val pos = docIds.indexOf(docId)
                    if (pos != -1) {
                        items[pos] = items[pos].copy(status = "REJECTED")
                        notifyItemChanged(pos)
                    }

                    Toast.makeText(context, "Rejected ✖", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener {
                    Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
                    btnApprove.isEnabled = true
                    btnReject.isEnabled = true
                }
        }
    }

    override fun getItemCount(): Int = items.size
}