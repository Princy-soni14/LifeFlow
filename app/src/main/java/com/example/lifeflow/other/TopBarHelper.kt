package com.example.lifeflow.other
import android.view.View
import android.content.Intent
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeflow.other.MainActivity
import com.example.lifeflow.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object TopbarHelper {

    fun setup(activity: AppCompatActivity) {

        val topbar = activity.findViewById<View>(R.id.topbar) ?: return

        val tvUserName = topbar.findViewById<TextView>(R.id.tvUserName) ?: return
        val btnLogout = topbar.findViewById<ImageView>(R.id.btnLogout) ?: return

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val userId = auth.currentUser?.uid

        if (userId != null) {
            db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener { doc ->
                    val name = doc.getString("username")
                        ?: doc.getString("name")
                        ?: "User"
                    tvUserName.text = name
                }
        }

        btnLogout.setOnClickListener {
            auth.signOut()

            val intent = Intent(activity, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            activity.startActivity(intent)
        }
    }
}