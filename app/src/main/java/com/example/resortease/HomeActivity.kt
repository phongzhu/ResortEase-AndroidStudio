package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.*

class HomeActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var currentUserUid: String
    private lateinit var usernameTextView: TextView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        enableEdgeToEdge()
        // Initialize Firebase Authentication
        auth = FirebaseAuth.getInstance()

        // Initialize views
        val listView: ListView = findViewById(R.id.reservationListView)
        usernameTextView = findViewById(R.id.username)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            currentUserUid = currentUser.uid
        } else {
            Log.e("HomeActivity", "User is not authenticated")
            return
        }

        // Fetch customer reservations
        fetchCustomerReservations { reservations ->
            val adapter = ReservationCustomerAdapter(this, reservations)
            listView.adapter = adapter
        }

        setupBottomNavigation()
        fetchUsername()
    }

    private fun fetchUsername() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            db.collection("Users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val username = document.getString("username") ?: "User"
                        usernameTextView.text = "Hello, $username!"
                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
        }
    }

    private fun fetchCustomerReservations(callback: (List<ReservationCustomer>) -> Unit) {
        db.collection("reservations")
            .whereEqualTo("userUid", currentUserUid)
            .whereEqualTo("status", "Reserved")
            .get()
            .addOnSuccessListener { documents ->
                val reservationsList = mutableListOf<ReservationCustomer>()

                for (document in documents) {
                    val name = document.getString("Name") ?: "Unknown Name"
                    val resortName = document.getString("resortName") ?: "Unknown Resort"
                    val packageName = document.getString("packageName") ?: "Unknown Package"

                    val checkInDateMap = document.get("checkInDate") as? Map<*, *>
                    val checkOutDateMap = document.get("checkOutDate") as? Map<*, *>
                    val startTime = document.getString("startTime") ?: "No Time"
                    val endTime = document.getString("endTime") ?: "No Time"
                    val checkInDateTimestamp = checkInDateMap?.get("time") as? com.google.firebase.Timestamp
                    val checkOutDateTimestamp = checkOutDateMap?.get("time") as? com.google.firebase.Timestamp
                    // Log the data to confirm it's being fetched
                    Log.d("HomeActivity", "Fetched Reservation: Name = $name, Contact = ${document.getString("contactNumber")}, Start Time = $startTime, End Time = $endTime")

                    val checkInDate = checkInDateTimestamp?.toDate()
                    val checkOutDate = checkOutDateTimestamp?.toDate()

                    val reservation = ReservationCustomer(
                        id = document.id,
                        name = name,
                        resortName = resortName,
                        checkInDate = checkInDate,
                        checkOutDate = checkOutDate,
                        packageName = packageName,
                        contactNumber = document.getString("ContactNumber") ?: "N/A",
                        totalPrice = document.getDouble("totalPrice") ?: 0.0,
                        paymentMode = document.getString("paymentMode") ?: "N/A",
                        referenceNumber = document.getString("referenceNumber") ?: "N/A",
                        status = document.getString("status") ?: "N/A",
                        startTime = document.getString("startTime") ?: "Not Set",  // Add startTime
                        endTime = document.getString("endTime") ?: "Not Set"
                    )

                    reservationsList.add(reservation)
                }
                callback(reservationsList)
            }
            .addOnFailureListener { e ->
                Log.e("FetchReservations", "Error fetching reservations: ${e.message}")
            }
    }

    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_home

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> return@setOnItemSelectedListener true
                R.id.nav_search -> {
                    startActivity(Intent(this, searchActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_saved -> {
                    startActivity(Intent(this, bookmarkActivities::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_account -> {
                    startActivity(Intent(this, accountSetting::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }
}
