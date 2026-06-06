package com.example.lifeflow.bank

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.donor.Member
import com.example.lifeflow.donor.MemberAdapter
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
class DonorsActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: MemberAdapter
    private val donorList = mutableListOf<Member>()

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_donors)

        recycler = findViewById(R.id.recyclerMembers)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = MemberAdapter(donorList)
        recycler.adapter = adapter

        loadDonors()

        setupAddMemberButton()
        TopbarHelper.setup(this)
        setupBottomNavigation()
    }

    // 🔥 LOAD DONORS FROM FIRESTORE
    private fun loadDonors() {

        db.collection("users")
            .whereEqualTo("role", "Donor")
            .get()
            .addOnSuccessListener { result ->

                donorList.clear()

                for (doc in result) {

                    val name = doc.getString("username") ?: "Donor"
                    val bloodType = doc.getString("bloodType") ?: "—"

                    val handle = "@${name.uppercase().replace(" ", "_")}"

                    val member = Member(
                        name = name,
                        handle = handle,
                        bloodGroup = bloodType
                    )

                    donorList.add(member)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load donors", Toast.LENGTH_SHORT).show()
            }
    }

    // ✅ ADD MEMBER BUTTON FUNCTION (ONLY ADDITION)
    private fun setupAddMemberButton() {

        findViewById<MaterialButton>(R.id.btnAddMember)?.setOnClickListener {

            val dialogView = layoutInflater.inflate(R.layout.dialog_add_member, null)

            val etName = dialogView.findViewById<EditText>(R.id.etName)
            val etEmail = dialogView.findViewById<EditText>(R.id.etEmail)
            val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)
            val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)

            AlertDialog.Builder(this)
                .setTitle("Add Member")
                .setView(dialogView)
                .setPositiveButton("Add") { _, _ ->

                    val name = etName.text.toString().trim()
                    val email = etEmail.text.toString().trim()
                    val password = etPassword.text.toString().trim()
                    val blood = etBlood.text.toString().trim()

                    if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val auth = FirebaseAuth.getInstance()
                    val currentUser = auth.currentUser

                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener { result ->

                            val uid = result.user?.uid ?: return@addOnSuccessListener

                            val user = hashMapOf(
                                "username" to name,
                                "role" to "Donor",
                                "bloodType" to blood,
                                "claimableCredits" to 0,
                                "lat" to 23.0225,
                                "lng" to 72.5714,
                                "bankId" to ""
                            )

                            FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener {

                                    Toast.makeText(this, "Member added", Toast.LENGTH_SHORT).show()

                                    // 🔥 IMPORTANT: login back admin
                                    currentUser?.email?.let {
                                        auth.signInWithEmailAndPassword(it, "admin123")
                                    }

                                    loadDonors()
                                }
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.selectedItemId = R.id.nav_donors

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_overview  -> {
                    startActivity(Intent(this, OverviewActivity::class.java))
                    finish(); true
                }
                R.id.nav_inventory -> {
                    startActivity(Intent(this, InventoryActivity::class.java))
                    finish(); true
                }
                R.id.nav_transfers -> {
                    startActivity(Intent(this, TransfersActivity::class.java))
                    finish(); true
                }
                R.id.nav_donors    -> true
                R.id.nav_map       -> {
                    startActivity(Intent(this, MapActivity::class.java))
                    finish(); true
                }
//                R.id.nav_history   -> {
//                    startActivity(Intent(this, HistoryActivity::class.java))
//                    finish(); true
//                }
                else -> false
            }
        }
    }
}