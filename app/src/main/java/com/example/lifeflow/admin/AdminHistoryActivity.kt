package com.example.lifeflow.admin

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class AdminHistoryActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: AdminHistoryAdapter
    private val logsList = mutableListOf<HistoryLogAdmin>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_history)

        recycler = findViewById(R.id.recyclerAdminHistory)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = AdminHistoryAdapter(logsList)
        recycler.adapter = adapter

        loadHistory()   // 🔥 FIRESTORE DATA

        setupDropdown()
        TopbarHelper.setup(this)
//        setupAdminBottomNav(R.id.nav_admin_history)
    }

    // 🔥 FETCH DATA FROM FIRESTORE
    private fun loadHistory() {

        logsList.clear()

        // 1️⃣ LOAD audit_logs
        db.collection("audit_logs")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {

                    val action = doc.getString("action") ?: "UNKNOWN"
                    val entityType = doc.getString("entityType") ?: "SYSTEM"
                    val userId = doc.getString("userId") ?: "UNKNOWN"
                    val timestamp = doc.getLong("timestamp") ?: 0

                    val formattedTime = formatTime(timestamp)

                    val log = HistoryLogAdmin(
                        entityType.uppercase(),
                        action.uppercase(),
                        "$action performed on $entityType",
                        "USER: $userId",
                        formattedTime
                    )

                    logsList.add(log)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load audit logs", Toast.LENGTH_SHORT).show()
            }


        // 2️⃣ LOAD stock_activity (optional but powerful)
        db.collection("stock_activity")
            .get()
            .addOnSuccessListener { result ->

                for (doc in result) {

                    val changeType = doc.getString("changeType") ?: "UPDATE"
                    val units = doc.getLong("unitsChanged") ?: 0
                    val reason = doc.getString("reason") ?: ""
                    val userId = doc.getString("performedByUserId") ?: ""
                    val timestamp = doc.getLong("timestamp") ?: 0

                    val formattedTime = formatTime(timestamp)

                    val log = HistoryLogAdmin(
                        "STOCK",
                        changeType.uppercase(),
                        "$units units $changeType ($reason)",
                        "USER: $userId",
                        formattedTime
                    )

                    logsList.add(log)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load stock activity", Toast.LENGTH_SHORT).show()
            }
    }

    // 🕒 FORMAT TIME
    private fun formatTime(timestamp: Long): String {
        return if (timestamp == 0L) {
            "N/A"
        } else {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        }
    }

    private fun setupDropdown() {
        findViewById<LinearLayout>(R.id.btnPipelineDropdown).setOnClickListener {
            Toast.makeText(this, "Filter coming soon", Toast.LENGTH_SHORT).show()
        }
    }
}