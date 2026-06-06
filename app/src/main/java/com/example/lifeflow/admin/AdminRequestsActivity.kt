package com.example.lifeflow.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.example.lifeflow.bank.RequestAdapter
import com.example.lifeflow.bank.RequestItem
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupAdminBottomNav
import com.google.firebase.firestore.FirebaseFirestore

class AdminRequestsActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: RequestAdapter
    private val requestList = mutableListOf<RequestItem>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_requests)

        recycler = findViewById(R.id.recyclerRequests)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = RequestAdapter(requestList)
        recycler.adapter = adapter

        loadRequests()   // 🔥 FIRESTORE
        TopbarHelper.setup(this)
        setupAdminBottomNav(R.id.nav_requests)
    }

    // 🔥 LOAD FROM donation_requests
    private fun loadRequests() {

        db.collection("donation_requests")
            .get()
            .addOnSuccessListener { result ->

                requestList.clear()

                for (doc in result) {

                    val bloodType = doc.getString("bloodType") ?: "Unknown"
                    val createdBy = doc.getString("createdByUserId") ?: "Unknown"
                    val units = doc.getLong("unitsRequired")?.toInt() ?: 0

                    // 🔥 simple urgency logic
                    val urgency = if (units >= 5) "URGENT" else "NORMAL"

                    val item = RequestItem(
                        createdBy,
                        bloodType,
                        urgency,
                        units
                    )

                    requestList.add(item)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load requests", Toast.LENGTH_SHORT).show()
            }
    }
}