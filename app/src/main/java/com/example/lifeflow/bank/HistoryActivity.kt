package com.example.lifeflow.bank

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class HistoryActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private val logsList = mutableListOf<HistoryLog>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        recycler = findViewById(R.id.rv_history_logs)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = HistoryAdapter(logsList)
        recycler.adapter = adapter

        loadHistory()   // 🔥 FIRESTORE
        TopbarHelper.setup(this)
//        setupBankBottomNav(R.id.nav_history)
    }

    private fun loadHistory() {

        logsList.clear()

        // 🔥 1. audit_logs
        db.collection("audit_logs")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {

                    val action = doc.getString("action") ?: "ACTION"
                    val entity = doc.getString("entityType") ?: "SYSTEM"
                    val userId = doc.getString("userId") ?: "USER"
                    val timestamp = doc.getLong("timestamp") ?: 0

                    val log = HistoryLog(
                        badgeUser = entity.uppercase(),
                        badgeAuth = "AUTH",
                        descMain = "$action on $entity",
                        descSub = "User: $userId",
                        timestamp = formatTime(timestamp)
                    )

                    logsList.add(log)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load audit logs", Toast.LENGTH_SHORT).show()
            }

        // 🔥 2. stock_activity
        db.collection("stock_activity")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {

                    val change = doc.getString("changeType") ?: "UPDATE"
                    val units = doc.getLong("unitsChanged") ?: 0
                    val reason = doc.getString("reason") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: 0

                    val log = HistoryLog(
                        badgeUser = "STOCK",
                        badgeAuth = change.uppercase(),
                        descMain = "$units units $change",
                        descSub = reason,
                        timestamp = formatTime(timestamp)
                    )

                    logsList.add(log)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load stock logs", Toast.LENGTH_SHORT).show()
            }
    }

    private fun formatTime(timestamp: Long): String {
        return if (timestamp == 0L) {
            "N/A"
        } else {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }
}