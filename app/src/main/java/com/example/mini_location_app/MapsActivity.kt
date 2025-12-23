package com.example.mini_location_app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.mini_location_app.databinding.ActivityMapsBinding
import com.example.mini_location_app.viewmodels.MapsViewModel
import com.example.mini_location_app.viewmodels.MapsViewModelFactory
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.firebase.firestore.FirebaseFirestore

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapsBinding
    private lateinit var map: GoogleMap

    // Firebase + ViewModel
    private val db = FirebaseFirestore.getInstance()
    private val viewModel: MapsViewModel by viewModels { MapsViewModelFactory(db) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Map fragment setup
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        // Show all users on map
        viewModel.loadAllUsers() // load from Firestore

        // Observe allUsers LiveData
        viewModel.allUsers.observe(this) { users ->

            map.clear() // Clear previous markers

            if (users.isEmpty()) {
                Toast.makeText(this, "No user location found", Toast.LENGTH_SHORT).show()
                return@observe
            }

            // Add marker for each user
            users.forEach { user ->
                if (user.latitude != null && user.longitude != null) {
                    val position = LatLng(user.latitude, user.longitude)
                    map.addMarker(
                        MarkerOptions()
                            .position(position)
                            .title(user.username.ifEmpty { user.email })
                    )
                }
            }

            // Center map on first user (or middle point)
            val firstUser = users.first()
            if (firstUser.latitude != null && firstUser.longitude != null) {
                val center = LatLng(firstUser.latitude, firstUser.longitude)
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 10f))
            }
        }

        // Optional: Zoom controls
        map.uiSettings.isZoomControlsEnabled = true
    }
}
