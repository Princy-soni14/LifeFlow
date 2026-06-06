package com.example.lifeflow.donor

import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.other.NotificationHelper
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.Locale

class DonorDashboardActivity : AppCompatActivity() {

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val prefs by lazy { getSharedPreferences("lifeflow", MODE_PRIVATE) }

    private lateinit var tvWelcome: TextView
    private lateinit var tvAddress: TextView
    private lateinit var tvBloodType: TextView
    private lateinit var tvDonationCount: TextView
    private lateinit var tvCredits: TextView
    private lateinit var recyclerCamps: RecyclerView
    private lateinit var recyclerJournal: RecyclerView
    private lateinit var tvNoJournal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donor_dashboard)

        bindViews()
        loadDonorProfile()
        loadJournal()

        // 🔥 Redeem click
        tvCredits.setOnClickListener {
            handleRedeem()
        }

        TopbarHelper.setup(this)
    }

    private fun bindViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        tvAddress = findViewById(R.id.tvAddress)
        tvBloodType = findViewById(R.id.tvBloodType)
        tvDonationCount = findViewById(R.id.tvDonationCount)
        tvCredits = findViewById(R.id.tvCredits)
        recyclerCamps = findViewById(R.id.recyclerCamps)
        recyclerJournal = findViewById(R.id.recyclerJournal)
        tvNoJournal = findViewById(R.id.tvNoJournal)

        recyclerCamps.layoutManager = LinearLayoutManager(this)
        recyclerJournal.layoutManager = LinearLayoutManager(this)
    }

    // ── PROFILE ─────────────────────────

    private fun loadDonorProfile() {
        val uid = prefs.getString("uid", null) ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) return@addOnSuccessListener

                val username = doc.getString("username") ?: "Donor"
                val bloodType = doc.getString("bloodType") ?: "—"
                val credits = doc.getLong("claimableCredits") ?: 0
                val lat = doc.get("lat")?.toString()?.toDoubleOrNull()
                val lng = doc.get("lng")?.toString()?.toDoubleOrNull()

                tvWelcome.text = "WELCOME BACK, ${username.uppercase()}!"
                tvBloodType.text = bloodType
                tvCredits.text = credits.toString()

                // 🔥 AFTER setting bloodType
                checkDonorAlerts()
                loadCamps()

                if (lat != null && lng != null) {
                    resolveAddress(lat, lng)
                } else {
                    tvAddress.text = "Location unavailable"
                }

                loadDonationCount(uid)
            }
    }

    private fun resolveAddress(lat: Double, lng: Double) {
        try {
            val results = Geocoder(this, Locale.getDefault())
                .getFromLocation(lat, lng, 1)

            if (!results.isNullOrEmpty()) {
                val a = results[0]
                val city = a.locality ?: a.subAdminArea ?: ""
                val state = a.adminArea ?: ""
                tvAddress.text = if (city.isNotEmpty()) "$city, $state" else state
            }
        } catch (e: Exception) {
            tvAddress.text = "Location unavailable"
        }
    }

    // ── DONATION COUNT ─────────────────

    private fun loadDonationCount(uid: String) {
        db.collection("stock_activity")
            .whereEqualTo("performedByUserId", uid)
            .whereEqualTo("changeType", "Added")
            .get()
            .addOnSuccessListener {
                tvDonationCount.text = it.size().toString()
            }
            .addOnFailureListener {
                tvDonationCount.text = "0"
            }
    }

    // ── CAMPAIGNS ─────────────────────

    private fun loadCamps() {

        val bloodType = tvBloodType.text.toString()

        db.collection("campaigns")
            .whereEqualTo("bloodType", bloodType)
            .get()
            .addOnSuccessListener { result ->

                val campList = mutableListOf<Camp>()

                for (doc in result.documents) {

                    val title = doc.getString("title") ?: "Camp"
                    val location = doc.getString("location") ?: "Unknown"

                    val date = doc.getTimestamp("date")
                        ?.toDate()
                        ?.let {
                            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(it)
                        } ?: "—"

                    val blood = doc.getString("bloodType") ?: ""
                    val units = doc.getLong("unitsRequired") ?: 0

                    val status = if (units > 100) "URGENT" else "NORMAL"

                    campList.add(
                        Camp(
                            bankName = title,
                            address = "$location • Blood: $blood",
                            time = "Units needed: $units",
                            date = date,
                            status = status
                        )
                    )
                }

                if (campList.isEmpty()) {
                    Toast.makeText(this, "No camps available", Toast.LENGTH_SHORT).show()
                }

                recyclerCamps.adapter = CampAdapter(this, campList)
            }
    }

    // ── JOURNAL ─────────────────────

    private fun loadJournal() {

        val uid = prefs.getString("uid", null) ?: return
        val fmt = SimpleDateFormat("dd/MM", Locale.getDefault())

        db.collection("stock_activity")
            .whereEqualTo("performedByUserId", uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(20)
            .get()
            .addOnSuccessListener { snap ->

                if (snap.isEmpty) {
                    recyclerJournal.visibility = View.GONE
                    tvNoJournal.visibility = View.VISIBLE
                    return@addOnSuccessListener
                }

                val journal = snap.documents.mapNotNull { doc ->

                    val changeType = doc.getString("changeType") ?: return@mapNotNull null
                    val reason = doc.getString("reason") ?: "—"
                    val units = doc.getLong("unitsChanged") ?: 0

                    val date = doc.getTimestamp("timestamp")?.toDate()
                        ?.let { fmt.format(it) } ?: "—"

                    val load = when (changeType) {
                        "Added" -> "+$units"
                        "Removed" -> "-$units"
                        else -> "$units"
                    }

                    val activityLabel = when (changeType) {
                        "Added" -> "Donation"
                        "Removed" -> "Used"
                        else -> changeType
                    }

                    JournalEntry(
                        date = date,
                        activity = activityLabel,
                        sourceHub = reason,
                        load = load
                    )
                }

                recyclerJournal.visibility = View.VISIBLE
                tvNoJournal.visibility = View.GONE
                recyclerJournal.adapter = JournalAdapter(this, journal)
            }
    }

    // ── DONOR ALERTS ─────────────────

    private fun checkDonorAlerts() {

        val bloodType = tvBloodType.text.toString()

        val prefs = getSharedPreferences("notif", MODE_PRIVATE)
        val alreadyShown = prefs.getBoolean("alertShown", false)

        db.collection("donation_requests")
            .whereEqualTo("bloodType", bloodType)
            .whereEqualTo("status", "OPEN")
            .get()
            .addOnSuccessListener { result ->

                if (!alreadyShown && !result.isEmpty) {
                    NotificationHelper.showNotification(
                        this,
                        "Urgent Need!",
                        "Patients need your blood type ($bloodType)"
                    )

                    prefs.edit().putBoolean("alertShown", true).apply()
                }
            }

        db.collection("campaigns")
            .whereEqualTo("bloodType", bloodType)
            .get()
            .addOnSuccessListener { result ->

                if (!alreadyShown && !result.isEmpty) {
                    NotificationHelper.showNotification(
                        this,
                        "Nearby Camp",
                        "Donate blood at nearby camp"
                    )

                    prefs.edit().putBoolean("alertShown", true).apply()
                }
            }
    }

    // ── REDEEM ─────────────────

    private fun handleRedeem() {

        val credits = tvCredits.text.toString().toIntOrNull() ?: 0

        if (credits <= 0) {
            Toast.makeText(this, "No credits to redeem", Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, "Credits redeemed successfully!", Toast.LENGTH_SHORT).show()

        NotificationHelper.showNotification(
            this,
            "Redeem Successful",
            "You used $credits credits"
        )

        tvCredits.text = "0"

        db.collection("audit_logs")
            .add(
                hashMapOf(
                    "action" to "Redeem",
                    "entityType" to "Credits",
                    "timestamp" to Timestamp.now()
                )
            )
    }
}