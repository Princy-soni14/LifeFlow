package com.example.lifeflow.bank

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.content.Intent
import android.widget.Toast
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.other.setupBankBottomNav
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.collections.iterator

class OverviewActivity : AppCompatActivity() {

    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_overview)

        setupCards()
        loadOverviewData()
        TopbarHelper.setup(this)
        setupBankBottomNav(R.id.nav_overview)
    }

    private fun setupCards() {

        // 1️⃣ Inventory
        findViewById<View>(R.id.cardInventory).setOnClickListener {
            startActivity(Intent(this, InventoryActivity::class.java))
        }

        // 2️⃣ Transfer
        findViewById<View>(R.id.cardTransfer).setOnClickListener {
            startActivity(Intent(this, TransfersActivity::class.java))
        }

        // 3️⃣ Campaign → Dialog
        findViewById<View>(R.id.cardCampaign).setOnClickListener {
            showCampDialog()
        }

        // 4️⃣ Onboard
        findViewById<View>(R.id.cardOnboard).setOnClickListener {
            startActivity(Intent(this, DonorsActivity::class.java))
        }
    }

    private fun loadOverviewData() {

        db.collection("blood_stock")
            .get()
            .addOnSuccessListener { result ->

                val matrix = mutableMapOf<String, MutableMap<String, Int>>()

                for (doc in result.documents) {

                    val bloodType = doc.getString("bloodType") ?: continue
                    val component = doc.getString("component")
                        ?.trim()
                        ?.uppercase() ?: ""
                    val units = doc.getLong("units")?.toInt() ?: 0

                    val compMap = matrix.getOrPut(bloodType) { mutableMapOf() }
                    compMap[component] = (compMap[component] ?: 0) + units
                }

                val hubList = mutableListOf<HubMatrixItem>()

                for ((blood, compMap) in matrix) {

                    hubList.add(
                        HubMatrixItem(
                            bloodType = blood,
                            whole = compMap["WHOLE BLOOD"] ?: compMap["WHOLE"] ?: 0,
                            rbc = compMap["RBC"] ?: 0,
                            platelet = compMap["PLATELET"] ?: compMap["PLATELETS"] ?: 0,
                            plasma = compMap["PLASMA"] ?: 0
                        )
                    )
                }

                val recycler = findViewById<RecyclerView>(R.id.recyclerHubMatrix)
                recycler.layoutManager = LinearLayoutManager(this)
                recycler.adapter = HubMatrixAdapter(hubList)
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show()
            }
    }

    // 🔥 CAMPAIGN DIALOG
    private fun showCampDialog() {

        val dialogView = layoutInflater.inflate(R.layout.dialog_campaign, null)

        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etLocation = dialogView.findViewById<EditText>(R.id.etLocation)
        val etDate = dialogView.findViewById<EditText>(R.id.etDate)
        etDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->

                    val formattedMonth = (selectedMonth + 1).toString().padStart(2, '0')
                    val formattedDay = selectedDay.toString().padStart(2, '0')

                    val selectedDate = "$selectedYear-$formattedMonth-$formattedDay"

                    etDate.setText(selectedDate)
                },
                year,
                month,
                day
            )
            datePicker.datePicker.minDate = System.currentTimeMillis()
            datePicker.show()
        }
        val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)
        val etUnits = dialogView.findViewById<EditText>(R.id.etUnits)

        AlertDialog.Builder(this)
            .setTitle("Register Campaign")
            .setView(dialogView)
            .setPositiveButton("Submit") { _, _ ->

                val title = etTitle.text.toString()
                val location = etLocation.text.toString()
                val date = etDate.text.toString()
                val blood = etBlood.text.toString()
                val units = etUnits.text.toString().toIntOrNull() ?: 0

                addCampaign(title, location, date, blood, units)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // 🔥 FIREBASE SAVE
    private fun addCampaign(
        title: String,
        location: String,
        date: String,
        blood: String,
        units: Int
    ) {

        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val parsedDate = formatter.parse(date)

        val timestamp = if (parsedDate != null) {
            Timestamp(parsedDate)
        } else {
            Timestamp.now()
        }

        val data = hashMapOf(
            "title" to title,
            "location" to location,
            "date" to timestamp,   // ✅ FIXED
            "bloodType" to blood.uppercase(),
            "unitsRequired" to units
        )

        FirebaseFirestore.getInstance()
            .collection("campaigns")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Campaign Added", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed", Toast.LENGTH_SHORT).show()
            }
    }
}