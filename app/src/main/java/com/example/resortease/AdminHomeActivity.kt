package com.example.resortease


import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore


class AdminHomeActivity : AppCompatActivity() {


    private lateinit var totalRegisteredAccountsTextView: TextView
    private lateinit var totalResortOwnerAccountsTextView: TextView
    private val db = FirebaseFirestore.getInstance()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)
        enableEdgeToEdge()


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Initialize UI elements
        totalRegisteredAccountsTextView = findViewById(R.id.totalRegisteredAccounts)
        totalResortOwnerAccountsTextView = findViewById(R.id.totalResortOwnerAccounts)


        // Fetch user data
        fetchUserCounts()


        setupBottomNavigation()
    }


    private fun fetchUserCounts() {
        db.collection("Users").get()
            .addOnSuccessListener { documents ->
                var totalRegistered = 0
                var totalOwners = 0


                for (document in documents) {
                    val role = document.getString("role") ?: ""
                    if (role == "Customer" || role == "Owner" || role == "Administrator") {
                        totalRegistered++
                    }
                    if (role == "Owner") {
                        totalOwners++
                    }
                }


                // Update the UI with counts
                totalRegisteredAccountsTextView.text = totalRegistered.toString()
                totalResortOwnerAccountsTextView.text = totalOwners.toString()
            }
            .addOnFailureListener { exception ->
                // Handle failure (e.g., log or show an error message)
            }
    }


    // ✅ Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_homeadmin


        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeadmin -> return@setOnItemSelectedListener true
                R.id.nav_manage_user -> {
                    startActivity(Intent(this, ManageUser::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> {
                    startActivity(Intent(this, AdminResort::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_accountadmin -> {
                    startActivity(Intent(this, AdminAccount::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }
}
