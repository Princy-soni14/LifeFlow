package com.example.lifeflow.admin

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupAdminBottomNav
import com.google.android.material.button.MaterialButton
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class AdminTransfersActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: AdminTransferAdapter

    private val transferList = mutableListOf<AdminTransferItem>()
    private val docIds = mutableListOf<String>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_transfers)

        recycler = findViewById(R.id.recyclerAdminTransfers)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = AdminTransferAdapter(transferList, docIds)
        recycler.adapter = adapter

        loadTransfers()

        setupDirectTransferButton()
        TopbarHelper.setup(this)
        setupAdminBottomNav(R.id.nav_admin_transfers)
    }

    private fun loadTransfers() {

        db.collection("blood_transfers")
            .get()
            .addOnSuccessListener { result ->

                transferList.clear()
                docIds.clear()

                for (doc in result.documents) {

                    val from = doc.getString("sourceBankId") ?: "Unknown"
                    val to = doc.getString("destBankId") ?: "Unknown"
                    val units = doc.getLong("units") ?: 0
                    val status = doc.getString("status") ?: "Pending"

                    val payload = "${units}u BLOOD"

                    val item = AdminTransferItem(
                        from = from,
                        to = to,
                        payload = payload,
                        initiator = "SYSTEM",
                        status = status.uppercase()
                    )

                    transferList.add(item)
                    docIds.add(doc.id)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load transfers", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupDirectTransferButton() {

        findViewById<MaterialButton>(R.id.btnDirectTransfer).setOnClickListener {

            val dialogView = layoutInflater.inflate(R.layout.dialog_transfer, null)

            val etSource = dialogView.findViewById<EditText>(R.id.etSource)
            val etDest = dialogView.findViewById<EditText>(R.id.etDest)
            val etUnits = dialogView.findViewById<EditText>(R.id.etUnits)
            val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)

            AlertDialog.Builder(this)
                .setTitle("Direct Transfer")
                .setView(dialogView)
                .setPositiveButton("Send") { _, _ ->

                    val source = etSource.text.toString()
                    val dest = etDest.text.toString()
                    val units = etUnits.text.toString().toIntOrNull() ?: 0
                    val blood = etBlood.text.toString()

                    createTransfer(source, dest, units, blood)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun createTransfer(
        source: String,
        dest: String,
        units: Int,
        blood: String
    ) {

        val transfer = hashMapOf(
            "sourceBankId" to source,
            "destBankId" to dest,
            "units" to units,
            "bloodType" to blood,
            "status" to "PENDING",
            "initiatedAt" to Timestamp.now()
        )

        db.collection("blood_transfers")
            .add(transfer)
            .addOnSuccessListener {
                Toast.makeText(this, "Transfer created", Toast.LENGTH_SHORT).show()
                sendLocalNotification("Transfer Created", "Request from $source to $dest for $units units")
                Toast.makeText(this, "Send notification from Firebase Console", Toast.LENGTH_LONG).show()
                loadTransfers()   // ✅ FIXED (was setupRecycler)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
    fun sendLocalNotification(title: String, message: String) {

        val channelId = "lifeflow_channel"

        val manager = getSystemService(NotificationManager::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LifeFlow Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}