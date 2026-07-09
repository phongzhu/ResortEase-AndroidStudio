package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.bottomnavigation.BottomNavigationView

class bookmarkActivities : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var currentUserUid: String
    private lateinit var listView: ListView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bookmark_activities)
        enableEdgeToEdge()
        // Initialize Firebase Authentication
        auth = FirebaseAuth.getInstance()
        listView = findViewById(R.id.reservationListView)

        val currentUser = auth.currentUser
        if (currentUser != null) {
            currentUserUid = currentUser.uid
        } else {
            Log.e("bookmarkActivities", "User is not authenticated")
            return
        }

        // Fetch customer's transaction history
        fetchTransactionHistory { transactions ->
            val adapter = TransactionHistoryAdapter(this, transactions)
            listView.adapter = adapter
        }

        // Setup bottom navigation
        setupBottomNavigation()
    }

    /**
     * ✅ Fetch the customer's **transaction history** from Firestore
     */
    private fun fetchTransactionHistory(callback: (List<Transaction>) -> Unit) {
        db.collection("reservations")
            .whereEqualTo("userUid", currentUserUid)
            .get()
            .addOnSuccessListener { documents ->
                val transactionList = mutableListOf<Transaction>()

                for (document in documents) {
                    val resortName = document.getString("resortName") ?: "Unknown Resort"
                    val packageName = document.getString("packageName") ?: "Unknown Package"

                    // ✅ Correctly fetching and converting date fields
                    val checkInDateMap = document.get("checkInDate") as? Map<*, *>
                    val checkOutDateMap = document.get("checkOutDate") as? Map<*, *>

                    val checkInDateTimestamp = checkInDateMap?.get("time") as? com.google.firebase.Timestamp
                    val checkOutDateTimestamp = checkOutDateMap?.get("time") as? com.google.firebase.Timestamp

                    val checkInDate = checkInDateTimestamp?.toDate()
                    val checkOutDate = checkOutDateTimestamp?.toDate()

                    val totalPrice = document.getDouble("totalPrice") ?: 0.0
                    val status = document.getString("status") ?: "Unknown"

                    val transaction = Transaction(
                        id = document.id,
                        resortName = resortName,
                        packageName = packageName,
                        checkInDate = checkInDate,
                        checkOutDate = checkOutDate,
                        totalPrice = totalPrice,
                        status = status
                    )

                    transactionList.add(transaction)
                }

                callback(transactionList)
            }
            .addOnFailureListener { e ->
                Log.e("FetchTransactionHistory", "Error fetching transactions: ${e.message}")
            }
    }


    /**
     * ✅ Setup Bottom Navigation
     */
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavigationView.selectedItemId = R.id.nav_saved

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_search -> {
                    startActivity(Intent(this, searchActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_saved -> return@setOnItemSelectedListener true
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
