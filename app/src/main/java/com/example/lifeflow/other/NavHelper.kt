package com.example.lifeflow.other

import android.app.Activity
import android.content.Intent
import com.example.lifeflow.R
import com.example.lifeflow.admin.AdminAnalyticsActivity
import com.example.lifeflow.admin.AdminInventoryActivity
import com.example.lifeflow.admin.AdminRequestsActivity
import com.example.lifeflow.admin.AdminTransfersActivity
import com.example.lifeflow.admin.AdminUsersActivity
import com.example.lifeflow.bank.DonorsActivity
import com.example.lifeflow.bank.InventoryActivity
import com.example.lifeflow.bank.MapActivity
import com.example.lifeflow.bank.OverviewActivity
import com.example.lifeflow.bank.TransfersActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

// ─────────────────────────────────────────
// 🔵 BANK NAVIGATION
// ─────────────────────────────────────────
fun Activity.setupBankBottomNav(currentItemId: Int) {

    val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation) ?: return

    bottomNav.selectedItemId = currentItemId   // 🔥 set first (better UX)

    bottomNav.setOnItemSelectedListener { item ->

        if (item.itemId == currentItemId) return@setOnItemSelectedListener true

        val intent = when (item.itemId) {
            R.id.nav_overview  -> Intent(this, OverviewActivity::class.java)
            R.id.nav_inventory -> Intent(this, InventoryActivity::class.java)
            R.id.nav_transfers -> Intent(this, TransfersActivity::class.java)
            R.id.nav_donors    -> Intent(this, DonorsActivity::class.java)
            R.id.nav_map       -> Intent(this, MapActivity::class.java)
//            R.id.nav_history   -> Intent(this, HistoryActivity::class.java)
            else -> null
        } ?: return@setOnItemSelectedListener false

        navigate(intent)
        true
    }
}

// ─────────────────────────────────────────
// 🔴 ADMIN NAVIGATION
// ─────────────────────────────────────────
fun Activity.setupAdminBottomNav(currentItemId: Int) {

    val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation) ?: return

    bottomNav.selectedItemId = currentItemId

    bottomNav.setOnItemSelectedListener { item ->

        if (item.itemId == currentItemId) return@setOnItemSelectedListener true

        val intent = when (item.itemId) {
            R.id.nav_analytics        -> Intent(this, AdminAnalyticsActivity::class.java)
            R.id.nav_users            -> Intent(this, AdminUsersActivity::class.java)
            R.id.nav_admin_inventory  -> Intent(this, AdminInventoryActivity::class.java)
            R.id.nav_admin_transfers  -> Intent(this, AdminTransfersActivity::class.java)
            R.id.nav_requests         -> Intent(this, AdminRequestsActivity::class.java)
//            R.id.nav_admin_history    -> Intent(this, AdminHistoryActivity::class.java)
            else -> null
        } ?: return@setOnItemSelectedListener false

        navigate(intent)
        true
    }
}

// ─────────────────────────────────────────
// 🔥 COMMON NAVIGATION HANDLER
// ─────────────────────────────────────────
private fun Activity.navigate(intent: Intent) {
    intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
    startActivity(intent)
    overridePendingTransition(0, 0)  // smooth transition
}