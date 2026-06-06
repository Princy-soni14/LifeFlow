package com.example.lifeflow.other

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeflow.R
import com.example.lifeflow.admin.AdminAnalyticsActivity
import com.example.lifeflow.bank.OverviewActivity
import com.example.lifeflow.donor.DonorDashboardActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var ivTogglePassword: ImageView
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvForgot: TextView
    private lateinit var btnDonor: LinearLayout
    private lateinit var btnBank: LinearLayout
    private lateinit var btnAdmin: LinearLayout

    private var isPasswordVisible = false
    private var selectedRole = ""

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        auth.signOut()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                Log.d("FCM_TOKEN", token)
            }
        FirebaseMessaging.getInstance().subscribeToTopic("all")
            .addOnCompleteListener {
                Log.d("FCM_TOPIC", "Subscribed: ${it.isSuccessful}")
            }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        bindViews()

       //  🔥 Auto-login if already signed in
        auth.currentUser?.let {
            fetchRoleAndNavigate(it.uid)
            return
        }

        setupRoleSelector()
        setupPasswordToggle()
        setupLoginButton()
        setupForgotPassword()
    }

    private fun bindViews() {
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgot = findViewById(R.id.tvForgot)
        btnDonor = findViewById(R.id.btnDonor)
        btnBank = findViewById(R.id.btnBank)
        btnAdmin = findViewById(R.id.btnAdmin)
    }

    // ── ROLE SELECTION ─────────────────

    private fun setupRoleSelector() {
        btnDonor.setOnClickListener { selectRole("Donor", btnDonor) }
        btnBank.setOnClickListener  { selectRole("Bank", btnBank) }
        btnAdmin.setOnClickListener { selectRole("Admin", btnAdmin) }
    }

    private fun selectRole(role: String, selectedView: LinearLayout) {
        selectedRole = role

        listOf(btnDonor, btnBank, btnAdmin).forEach {
            it.setBackgroundColor(0xFFC62828.toInt())
        }
        selectedView.setBackgroundColor(0xFFFF1744.toInt())
    }

    // ── PASSWORD TOGGLE ───────────────

    private fun setupPasswordToggle() {
        ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible

            etPassword.inputType = if (isPasswordVisible)
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            else
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD

            etPassword.setSelection(etPassword.text?.length ?: 0)

            ivTogglePassword.setImageResource(
                if (isPasswordVisible) R.drawable.ic_visibility_green
                else R.drawable.ic_visibility_blue
            )
        }
    }

    // ── LOGIN ─────────────────────────

    private fun setupLoginButton() {
        btnLogin.setOnClickListener {

            val email = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            when {
                email.isEmpty() -> {
                    etUsername.error = "Enter email"
                    etUsername.requestFocus()
                    return@setOnClickListener
                }
                password.isEmpty() -> {
                    etPassword.error = "Enter password"
                    etPassword.requestFocus()
                    return@setOnClickListener
                }
                selectedRole.isEmpty() -> {
                    Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            btnLogin.isEnabled = false
            btnLogin.text = "Signing in..."

            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: run {
                        resetButton()
                        Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }
                    fetchRoleAndNavigate(uid)
                }
                .addOnFailureListener { e ->
                    resetButton()
                    Toast.makeText(this, e.message ?: "Login error", Toast.LENGTH_LONG).show()
                }
        }
    }

    // ── ROLE CHECK + NAVIGATION ───────

    private fun fetchRoleAndNavigate(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->

                resetButton()

                if (!doc.exists()) {
                    Toast.makeText(this, "User not found in database", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    return@addOnSuccessListener
                }

                val role = doc.getString("role") ?: ""

                if (selectedRole.isNotEmpty() && !role.equals(selectedRole, true)) {
                    Toast.makeText(this, "Wrong role selected. Your role: $role", Toast.LENGTH_LONG).show()
                    auth.signOut()
                    return@addOnSuccessListener
                }

                // 🔥 SAVE SESSION
                getSharedPreferences("lifeflow", MODE_PRIVATE).edit()
                    .putString("uid", uid)
                    .putString("role", role)
                    .putString("bankId", doc.getString("bankId") ?: uid)
                    .apply()

                val intent = when (role) {
                    "Admin" -> Intent(this, AdminAnalyticsActivity::class.java)
                    "Bank"  -> Intent(this, OverviewActivity::class.java)
                    "Donor" -> Intent(this, DonorDashboardActivity::class.java)
                    else -> {
                        Toast.makeText(this, "Unknown role: $role", Toast.LENGTH_LONG).show()
                        auth.signOut()
                        return@addOnSuccessListener
                    }
                }

                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                resetButton()
                Toast.makeText(this, "Database error", Toast.LENGTH_LONG).show()
                auth.signOut()
            }
    }

    private fun resetButton() {
        btnLogin.isEnabled = true
        btnLogin.text = "Engage →"
    }

    // ── FORGOT PASSWORD ───────────────

    private fun setupForgotPassword() {
        tvForgot.setOnClickListener {
            val email = etUsername.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Enter your email first", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(this, "Reset email sent", Toast.LENGTH_LONG).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, e.message ?: "Error", Toast.LENGTH_LONG).show()
                }
        }
    }
}