package com.example.lifeflow.admin

import android.os.Bundle
import android.widget.Toast
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.example.lifeflow.bank.UserAdapter
import com.example.lifeflow.bank.UserItem
import com.example.lifeflow.other.setupAdminBottomNav
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminUsersActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: UserAdapter

    private val userList = mutableListOf<UserItem>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_users)

        recycler = findViewById(R.id.recyclerUsers)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = UserAdapter(userList)
        adapter.onDeleteClick = { user ->
            deleteUser(user)
        }

        adapter.onEditClick = { user ->
            showEditDialog(user)
        }
        recycler.adapter = adapter


        loadUsers()
        TopbarHelper.setup(this)
        setupAddButton()
        setupAdminBottomNav(R.id.nav_users)
    }

    private fun loadUsers() {

        db.collection("users")
            .get()
            .addOnSuccessListener { result ->

                userList.clear()

                for (doc in result.documents) {

                    val username = doc.getString("username") ?: "Unknown"
                    val role = doc.getString("role") ?: "USER"

                    val handle = "@${username.uppercase().replace(" ", "_")}"

                    val item = UserItem(
                        id = doc.id,   // 🔥 ADD THIS
                        name = username,
                        handle = handle,
                        role = role.uppercase()
                    )

                    userList.add(item)
                }

                adapter.notifyDataSetChanged()
            }

            .addOnFailureListener {
                Toast.makeText(this, "Failed to load users", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupAddButton() {

        findViewById<MaterialButton>(R.id.btnAddUser).setOnClickListener {

            val dialogView = layoutInflater.inflate(R.layout.dialog_add_user, null)

            val etName = dialogView.findViewById<EditText>(R.id.etName)
            val etEmail = dialogView.findViewById<EditText>(R.id.etEmail)
            val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)
            val etBlood = dialogView.findViewById<EditText>(R.id.etBlood)
            val spinnerRole = dialogView.findViewById<Spinner>(R.id.spinnerRole)

            spinnerRole.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Admin", "Bank", "Donor")
            )

            AlertDialog.Builder(this)
                .setTitle("Add User")
                .setView(dialogView)
                .setPositiveButton("Create") { _, _ ->

                    val name = etName.text.toString()
                    val email = etEmail.text.toString()
                    val password = etPassword.text.toString()
                    val role = spinnerRole.selectedItem.toString()
                    val blood = etBlood.text.toString()

                    createUser(name, email, password, role, blood)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun createUser(
        name: String,
        email: String,
        password: String,
        role: String,
        blood: String
    ) {

        val auth = FirebaseAuth.getInstance()
        val currentUser = auth.currentUser

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid ?: return@addOnSuccessListener

                val userMap = hashMapOf(
                    "username" to name,
                    "role" to role,
                    "bloodType" to blood,
                    "claimableCredits" to 0,
                    "lat" to 0.0,
                    "lng" to 0.0,
                    "bankId" to if (role == "Bank") uid else ""
                )

                db.collection("users").document(uid)
                    .set(userMap)
                    .addOnSuccessListener {

                        Toast.makeText(this, "User created", Toast.LENGTH_SHORT).show()

                        // 🔥 login back admin
                        currentUser?.email?.let {
                            auth.signInWithEmailAndPassword(it, "admin123")
                        }

                        loadUsers()   // ✅ FIXED
                    }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }
    private fun deleteUser(user: UserItem) {

        db.collection("users")
            .document(user.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show()
                loadUsers()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show()
            }
    }
    private fun showEditDialog(user: UserItem) {

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_user, null)

        val etName = dialogView.findViewById<EditText>(R.id.etName)
        val spinnerRole = dialogView.findViewById<Spinner>(R.id.spinnerRole)

        etName.setText(user.name)

        AlertDialog.Builder(this)
            .setTitle("Edit User")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->

                val newName = etName.text.toString()
                val newRole = spinnerRole.selectedItem.toString()

                db.collection("users")
                    .document(user.id)
                    .update(
                        mapOf(
                            "username" to newName,
                            "role" to newRole
                        )
                    )
                    .addOnSuccessListener {
                        Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
                        loadUsers()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}