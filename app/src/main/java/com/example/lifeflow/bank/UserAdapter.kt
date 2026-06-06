package com.example.lifeflow.bank

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R

class UserAdapter(private val users: MutableList<UserItem>) :
    RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    // 🔥 callbacks to Activity
    var onDeleteClick: ((UserItem) -> Unit)? = null
    var onEditClick: ((UserItem) -> Unit)? = null
    var onLockClick: ((UserItem) -> Unit)? = null

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView   = view.findViewById(R.id.tvName)
        val tvHandle: TextView = view.findViewById(R.id.tvHandle)
        val tvRole: TextView   = view.findViewById(R.id.tvRole)
        val btnLock: ImageView   = view.findViewById(R.id.btnLock)
        val btnEdit: ImageView   = view.findViewById(R.id.btnEdit)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]

        holder.tvName.text   = user.name
        holder.tvHandle.text = user.handle
        holder.tvRole.text   = user.role

        // 🎨 Role UI
        when (user.role.uppercase()) {

            "ADMIN" -> {
                holder.tvRole.setTextColor(0xFF7B1FA2.toInt())
                holder.tvRole.setBackgroundColor(0xFFF3E5F5.toInt())
            }

            "BANK" -> {
                holder.tvRole.setTextColor(0xFF1565C0.toInt())
                holder.tvRole.setBackgroundColor(0xFFE3F2FD.toInt())
            }

            "DONOR" -> {
                holder.tvRole.setTextColor(0xFF2E7D32.toInt())
                holder.tvRole.setBackgroundColor(0xFFE8F5E9.toInt())
            }

            else -> {
                holder.tvRole.setTextColor(0xFF444444.toInt())
                holder.tvRole.setBackgroundColor(0xFFE0E0E0.toInt())
            }
        }

        // 🔥 DELETE
        holder.btnDelete.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onDeleteClick?.invoke(users[pos])   // 👉 send to activity
            }
        }

        // 🔥 EDIT
        holder.btnEdit.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onEditClick?.invoke(users[pos])
            }
        }

        // 🔥 LOCK (optional)
        holder.btnLock.setOnClickListener {
            val pos = holder.adapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onLockClick?.invoke(users[pos])
            }
        }
    }

    override fun getItemCount(): Int = users.size

    fun updateData(newList: List<UserItem>) {
        users.clear()
        users.addAll(newList)
        notifyDataSetChanged()
    }
}