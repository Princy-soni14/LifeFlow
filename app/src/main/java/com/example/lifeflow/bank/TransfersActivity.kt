package com.example.lifeflow.bank

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.other.FirebaseRepository
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupBankBottomNav
import com.google.android.material.button.MaterialButton
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class TransfersActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: TransferAdapter

    private val transferList = mutableListOf<Transfer>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transfers)

        recycler = findViewById(R.id.recyclerTransfers)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = TransferAdapter(transferList)
        recycler.adapter = adapter

        loadTransfers()
        TopbarHelper.setup(this)
        setupRequestTransferButton()
        setupBankBottomNav(R.id.nav_transfers)
    }

    // 🔥 LOAD FROM FIRESTORE
    private fun loadTransfers() {

        val uid = FirebaseRepository.getCurrentUserId()

        db.collection("blood_transfers")
            .whereEqualTo("sourceBankId", uid)
            .get()
            .addOnSuccessListener { result ->

                transferList.clear()

                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())

                for (doc in result.documents) {

                    val source = doc.getString("sourceBankId") ?: ""
                    val dest = doc.getString("destBankId") ?: ""
                    val units = doc.getLong("units") ?: 0
                    val status = doc.getString("status") ?: "PENDING"
                    val timestamp = doc.getTimestamp("initiatedAt")?.toDate()

                    val direction = if (source == uid) "OUTBOUND" else "INBOUND"

                    val movement = if (source == uid)
                        "To: $dest"
                    else
                        "From: $source"

                    val time = timestamp?.let { sdf.format(it) } ?: "—"

                    val item = Transfer(
                        movement = movement,
                        direction = direction,
                        units = "${units}u BLOOD",
                        status = status.uppercase(),
                        time = time
                    )

                    transferList.add(item)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load transfers", Toast.LENGTH_SHORT).show()
            }
    }
    private fun setupRequestTransferButton() {

        findViewById<MaterialButton>(R.id.btnRequestTransfer)
            .setOnClickListener {

                val dialogView = layoutInflater.inflate(R.layout.dialog_transfer, null)

                val etDest = dialogView.findViewById<EditText>(R.id.etDest)
                val etUnits = dialogView.findViewById<EditText>(R.id.etUnits)
                val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)

                AlertDialog.Builder(this)
                    .setTitle("Request Transfer")
                    .setView(dialogView)
                    .setPositiveButton("Send") { _, _ ->

                        val source = FirebaseRepository.getCurrentUserId() ?: "BANK"
                        val dest = etDest.text.toString()
                        val units = etUnits.text.toString().toLongOrNull() ?: 0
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
        units: Long,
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
                Toast.makeText(this, "Transfer requested", Toast.LENGTH_SHORT).show()
                loadTransfers() // refresh list
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}