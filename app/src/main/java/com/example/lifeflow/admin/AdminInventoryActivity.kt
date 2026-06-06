package com.example.lifeflow.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.bank.InventoryCardAdapter
import com.example.lifeflow.bank.InventoryCardItem
import com.example.lifeflow.other.NotificationHelper
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupAdminBottomNav
import com.google.firebase.firestore.FirebaseFirestore

class AdminInventoryActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: InventoryCardAdapter
    private val inventoryList = mutableListOf<InventoryCardItem>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_inventory)

        recycler = findViewById(R.id.recyclerAdminInventory)
        recycler.layoutManager = GridLayoutManager(this, 2)

        adapter = InventoryCardAdapter(inventoryList)
        recycler.adapter = adapter

        loadInventory()   // 🔥 FIRESTORE DATA
        TopbarHelper.setup(this)
        setupAdminBottomNav(R.id.nav_admin_inventory)
    }

    // 🔥 LOAD & GROUP DATA FROM FIRESTORE
    private fun loadInventory() {

        db.collection("blood_stock")
            .get()
            .addOnSuccessListener { result ->

                // Map to group data
                val map = mutableMapOf<String, InventoryCardItem>()

                // Initialize all blood groups (important for empty cases)
                val bloodTypes = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")

                for (type in bloodTypes) {
                    map[type] = InventoryCardItem(type, 0, 0, 0, 0)
                }

                // Process Firestore data
                for (doc in result) {

                    val type = doc.getString("bloodType") ?: continue
                    val component = doc.getString("component") ?: ""
                    val units = doc.getLong("units")?.toInt() ?: 0

                    val item = map[type] ?: continue

                    when (component) {
                        "Whole Blood" -> item.wholeBlood += units
                        "RBC" -> item.rbc += units
                        "Platelets" -> item.platelet += units
                        "Plasma" -> item.plasma += units
                    }

                    // 🔥 ADD THIS (LOW STOCK ALERT)
                    if (units <= 2) {
                        NotificationHelper.showNotification(
                            this,
                            "Low Stock Alert",
                            "$type ($component) is low: $units units"
                        )
                    }
                }

                // Update list
                inventoryList.clear()
                inventoryList.addAll(map.values)

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load inventory", Toast.LENGTH_SHORT).show()
            }
    }
}