package com.example.lifeflow.bank

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.other.FirebaseRepository
import com.example.lifeflow.other.NotificationHelper
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView

class InventoryActivity : AppCompatActivity() {

    private lateinit var recyclerInventory: RecyclerView
    private lateinit var adapter: InventoryAdapter

    private val inventoryList = mutableListOf<InventoryModel>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory)

        recyclerInventory = findViewById(R.id.recyclerInventory)
        recyclerInventory.layoutManager = LinearLayoutManager(this)

        // ✅ Convert button logic added
        adapter = InventoryAdapter(inventoryList) { item ->

            if (item.component != "WHOLE BLOOD") {
                Toast.makeText(this, "Only whole blood can be converted", Toast.LENGTH_SHORT).show()
                return@InventoryAdapter
            }

            Toast.makeText(this, "Converting ${item.bloodType}", Toast.LENGTH_SHORT).show()

            // 🔥 Future: Firebase conversion logic here
        }

        recyclerInventory.adapter = adapter

        loadInventory()   // 🔥 FIRESTORE
        setupAddInventoryButton()
        setupBottomNavigation()
        TopbarHelper.setup(this)
    }

    // 🔥 LOAD FROM blood_stock
    private fun loadInventory() {

        val uid = FirebaseRepository.getCurrentUserId()

        db.collection("blood_stock")
            .whereEqualTo("bankId", uid)
            .get()
            .addOnSuccessListener { result ->

                inventoryList.clear()

                for (doc in result) {

                    val bloodType = doc.getString("bloodType") ?: continue
                    val component = doc.getString("component") ?: ""
                    val units = doc.getLong("units")?.toInt() ?: 0

                    val item = InventoryModel(
                        bloodType = bloodType,
                        component = component.uppercase(),
                        units = units
                    )

                    if (units <= 2) {
                        NotificationHelper.showNotification(
                            this,
                            "Low Stock Alert",
                            "$bloodType ($component) is low: $units units"
                        )
                    }

                    inventoryList.add(item)
                }

                // ✅ SORT HERE (correct place)
                sortBloodGroups(inventoryList)

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load inventory", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupAddInventoryButton() {

        findViewById<MaterialButton>(R.id.btnNewEntry)
            ?.setOnClickListener {

                val dialogView = layoutInflater.inflate(R.layout.dialog_add_inventory, null)

                val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)
                val etComponent = dialogView.findViewById<AutoCompleteTextView>(R.id.etComponent)

                val components = listOf("WHOLE BLOOD", "RBC", "PLATELET", "PLASMA")

                val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, components)
                etComponent.setAdapter(adapter)

                etComponent.keyListener = null
                etComponent.setOnClickListener {
                    etComponent.showDropDown()
                }

                val etUnits = dialogView.findViewById<EditText>(R.id.etUnits)

                AlertDialog.Builder(this)
                    .setTitle("Add Inventory")
                    .setView(dialogView)
                    .setPositiveButton("Add") { _, _ ->

                        val blood = etBlood.text.toString().trim()
                        val component = etComponent.text.toString().trim()
                        val units = etUnits.text.toString().toIntOrNull() ?: 0

                        if (blood.isEmpty() || component.isEmpty() || units == 0) {
                            Toast.makeText(this, "Please fill all fields properly", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }

                        addInventoryToFirestore(blood, component, units)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
    }

    private fun addInventoryToFirestore(
        blood: String,
        component: String,
        units: Int
    ) {
        val uid = FirebaseRepository.getCurrentUserId() ?: return

        val stock = hashMapOf(
            "bankId" to uid,
            "bloodType" to blood,
            "component" to component,
            "units" to units
        )

        db.collection("blood_stock")
            .add(stock)
            .addOnSuccessListener {

                Toast.makeText(this, "Inventory added", Toast.LENGTH_SHORT).show()

                FirebaseFirestore.getInstance()
                    .collection("stock_activity")
                    .add(
                        hashMapOf(
                            "activity" to "Stock added",
                            "load" to "+$units",
                            "performedByUserId" to FirebaseRepository.getCurrentUserId(),
                            "timestamp" to Timestamp.now()
                        )
                    )

                loadInventory()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun sortBloodGroups(list: MutableList<InventoryModel>) {
        val order = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
        list.sortBy { order.indexOf(it.bloodType) }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_inventory

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_overview  -> {
                    startActivity(Intent(this, OverviewActivity::class.java))
                    finish(); true
                }
                R.id.nav_inventory -> true
                R.id.nav_transfers -> {
                    startActivity(Intent(this, TransfersActivity::class.java))
                    finish(); true
                }
                R.id.nav_donors    -> {
                    startActivity(Intent(this, DonorsActivity::class.java))
                    finish(); true
                }
                R.id.nav_map       -> {
                    startActivity(Intent(this, MapActivity::class.java))
                    finish(); true
                }
                else -> false
            }
        }
    }
}