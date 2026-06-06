package com.example.lifeflow.bank

import android.content.Intent
import android.location.Geocoder
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeflow.R
import com.example.lifeflow.other.TopbarHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

class MapActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map)

        val map = findViewById<MapView>(R.id.map)

        map.setMultiTouchControls(true)

        val controller = map.controller
        controller.setZoom(12.0)

        val startPoint = GeoPoint(22.3072, 73.1812)
        controller.setCenter(startPoint)

        // ✅ CALL FUNCTION HERE
        addMarker(map, 22.3072, 73.1812, "Vadodara Blood Bank", "BANK")
        addMarker(map, 22.3150, 73.1700, "Red Cross Vadodara", "BANK")

        addMarker(map, 22.3000, 73.1900, "Donor: Amit", "DONOR")
        addMarker(map, 22.3200, 73.1850, "Donor: Neha", "DONOR")

        addMarker(map, 22.3100, 73.2000, "Blood Camp - College", "CAMP")
        addMarker(map, 22.2950, 73.1750, "Blood Camp - NGO", "CAMP")

        map.invalidate()
        val etSearch = findViewById<EditText>(R.id.etSearchLocation)
        val btnSearch = findViewById<TextView>(R.id.btnSearch)

        val geocoder = Geocoder(this, Locale.getDefault())

        btnSearch.setOnClickListener {

            val locationName = etSearch.text.toString()

            if (locationName.isNotEmpty()) {
                try {
                    val addressList = geocoder.getFromLocationName(locationName, 1)

                    if (!addressList.isNullOrEmpty()) {

                        val address = addressList[0]
                        val lat = address.latitude
                        val lng = address.longitude

                        val newPoint = GeoPoint(lat, lng)

                        map.controller.setZoom(14.0)
                        map.controller.setCenter(newPoint)

                        Toast.makeText(this, "Moved to $locationName", Toast.LENGTH_SHORT).show()

                    } else {
                        Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Enter location", Toast.LENGTH_SHORT).show()
            }
        }
        TopbarHelper.setup(this)
        setupBottomNavigation()
    }

    // ✅ FUNCTION MUST BE INSIDE CLASS (NOT OUTSIDE)
    fun addMarker(map: MapView, lat: Double, lng: Double, title: String, type: String) {

        val marker = Marker(map)
        marker.position = GeoPoint(lat, lng)
        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marker.title = title

        when (type) {
            "BANK" -> marker.icon = getDrawable(R.drawable.ic_visibility_blue)
            "DONOR" -> marker.icon = getDrawable(R.drawable.ic_visibility_green)
            "CAMP" -> marker.icon = getDrawable(R.drawable.ic_visibility_red)
        }

        marker.setOnMarkerClickListener { m, _ ->
            Toast.makeText(this, "${m.title} ($type)", Toast.LENGTH_SHORT).show()
            true
        }

        map.overlays.add(marker)
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
            ?: return

        bottomNav.selectedItemId = R.id.nav_map

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.nav_overview -> {
                    startActivity(Intent(this, OverviewActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_inventory -> {
                    startActivity(Intent(this, InventoryActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_transfers -> {
                    startActivity(Intent(this, TransfersActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_donors -> {
                    startActivity(Intent(this, DonorsActivity::class.java))
                    finish()
                    true
                }

                R.id.nav_map -> true
                else -> false
            }
        }
    }
}