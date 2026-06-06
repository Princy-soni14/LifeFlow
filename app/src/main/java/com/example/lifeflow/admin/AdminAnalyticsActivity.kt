package com.example.lifeflow.admin

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupAdminBottomNav
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore

class AdminAnalyticsActivity : AppCompatActivity() {

    private lateinit var tvMemberCount: TextView
    private lateinit var tvInventoryCount: TextView
    private lateinit var tvNodeCount: TextView

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_analytics)

        bindViews()

        loadStats()   // 🔥 FETCH REAL DATA FROM FIRESTORE
        setupStrategyButtons()
        setupAdminBottomNav(R.id.nav_analytics)
        TopbarHelper.setup(this)
    }

    private fun bindViews() {
        tvMemberCount    = findViewById(R.id.tvMemberCount)
        tvInventoryCount = findViewById(R.id.tvInventoryCount)
        tvNodeCount      = findViewById(R.id.tvNodeCount)
    }

    // 🔥 REPLACES setupStats() → NOW REAL DATA
    private fun loadStats() {

        // TOTAL USERS
        db.collection("users")
            .get()
            .addOnSuccessListener { result ->
                tvMemberCount.text = result.size().toString()
            }
            .addOnFailureListener {
                tvMemberCount.text = "0"
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
            }

        // TOTAL BLOOD UNITS
        db.collection("blood_stock")
            .get()
            .addOnSuccessListener { result ->
                var totalUnits = 0

                for (doc in result) {
                    val units = doc.getLong("units") ?: 0
                    totalUnits += units.toInt()
                }

                tvInventoryCount.text = totalUnits.toString()
            }
            .addOnFailureListener {
                tvInventoryCount.text = "0"
                Toast.makeText(this, "Failed to load inventory", Toast.LENGTH_SHORT).show()
            }

        // TOTAL BANKS (NODES)
        db.collection("users")
            .whereEqualTo("role", "Bank")
            .get()
            .addOnSuccessListener { result ->
                tvNodeCount.text = result.size().toString()
            }
            .addOnFailureListener {
                tvNodeCount.text = "0"
                Toast.makeText(this, "Failed to load banks", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupStrategyButtons() {

        findViewById<MaterialButton>(R.id.btnInitiateDrive).setOnClickListener {
            Toast.makeText(this, "Blood drive initiated", Toast.LENGTH_SHORT).show()
        }

        findViewById<MaterialButton>(R.id.btnReviewPipeline).setOnClickListener {
            startActivity(Intent(this, AdminTransfersActivity::class.java))
        }

        findViewById<MaterialButton>(R.id.btnViewQueues).setOnClickListener {
            startActivity(Intent(this, AdminRequestsActivity::class.java))
        }
    }
}