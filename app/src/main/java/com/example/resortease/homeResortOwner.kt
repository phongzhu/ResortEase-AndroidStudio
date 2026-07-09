package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

class homeResortOwner : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var currentOwnerUid: String? = null  // Prevent potential null issues

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_resort_owner)
        enableEdgeToEdge()

        val listView: ListView = findViewById(R.id.reservationListView)

        // Fetch the current user UID from FirebaseAuth
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            currentOwnerUid = currentUser.uid  // Set currentOwnerUid from FirebaseAuth
        } else {
            // Handle the case where the user is not authenticated
            Log.e("homeResortOwner", "User is not authenticated")
            return  // Exit to prevent further execution
        }

        // Fetch reservations only if user is authenticated
        fetchReservations { reservations ->
            if (reservations.isNotEmpty()) {
                val adapter = ReservationAdapter(this, reservations, "Owner") // Pass "Owner" as role
                listView.adapter = adapter
            } else {
                Log.d("homeResortOwner", "No reservations found.")
            }
        }

        // Setup bottom navigation
        setupBottomNavigation()
    }

    private fun fetchReservations(callback: (List<Reservation>) -> Unit) {
        val ownerUid = currentOwnerUid ?: return // Prevent null access issues

        db.collection("reservations")
            .whereEqualTo("ownerUid", ownerUid)
            .whereEqualTo("status", "Reserved")
            .get()
            .addOnSuccessListener { documents ->
                Log.d("FetchReservations", "Number of reservations: ${documents.size()}")

                val reservationsList = mutableListOf<Reservation>()

                for (document in documents) {
                    Log.d("FetchReservations", "Document ID: ${document.id}")

                    val name = document.getString("Name") ?: "Unknown Name"
                    val packageName = document.getString("packageName") ?: "Unknown Package"

                    val checkInDateMap = document.get("checkInDate") as? Map<*, *>
                    val checkOutDateMap = document.get("checkOutDate") as? Map<*, *>

                    val checkInDateTimestamp = checkInDateMap?.get("time") as? com.google.firebase.Timestamp
                    val checkOutDateTimestamp = checkOutDateMap?.get("time") as? com.google.firebase.Timestamp

                    val checkInDate = checkInDateTimestamp?.toDate()
                    val checkOutDate = checkOutDateTimestamp?.toDate()
// Extract startTime and endTime
                    val startTime = document.getString("startTime") ?: "no time"
                    val endTime = document.getString("endTime") ?: "no time"

                    val reservation = Reservation(
                        id = document.id,
                        name = name,
                        checkInDate = checkInDate,
                        checkOutDate = checkOutDate,
                        packageName = packageName,
                        contactNumber = document.getString("ContactNumber") ?: "N/A",
                        totalPrice = document.getDouble("totalPrice") ?: 0.0,
                        paymentMode = document.getString("paymentMode") ?: "N/A",
                        referenceNumber = document.getString("referenceNumber") ?: "N/A",
                        status = document.getString("status") ?: "N/A",
                        startTime = document.getString("startTime") ?: "Not Set",  // Add startTime
                        endTime = document.getString("endTime") ?: "Not Set"     // Add endTime
                    )

                    reservationsList.add(reservation)
                }

                Log.d("FetchReservations", "Fetched reservations list size: ${reservationsList.size}")
                callback(reservationsList)
            }
            .addOnFailureListener { e ->
                Log.e("FetchReservations", "Error fetching reservations: ${e.message}")
            }
    }

    // ✅ Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavigationView.selectedItemId = R.id.nav_homeowner

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeowner -> return@setOnItemSelectedListener true
                R.id.nav_manage_finances -> {
                    startActivity(Intent(this, financeOwner::class.java))
                    overridePendingTransition(0, 0)
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> {
                    startActivity(Intent(this, manageResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    return@setOnItemSelectedListener true
                }
                R.id.nav_accountowner -> {
                    startActivity(Intent(this, accountSettingOwner::class.java))
                    overridePendingTransition(0, 0)
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }
}
