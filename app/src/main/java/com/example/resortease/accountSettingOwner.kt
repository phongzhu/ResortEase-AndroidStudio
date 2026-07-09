package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class accountSettingOwner : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneNumberTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_account_setting_owner)

        // Initialize Firebase Firestore and Authentication
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize TextViews for displaying user info
        nameTextView = findViewById(R.id.Name)
        emailTextView = findViewById(R.id.userEmail)
        phoneNumberTextView = findViewById(R.id.userPhoneNumber)

        // Apply edge-to-edge display to the activity
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch user data to display in the fields
        fetchUserData()

        // Set the listener for the edit account card
        val editAccountCard: CardView = findViewById(R.id.editAccountCard)
        editAccountCard.setOnClickListener {
            // Navigate to the account edit screen
            startActivity(Intent(this, EditAccountActivity::class.java))
        }

        // Set the listener for the logout button
        val logoutButton: Button = findViewById(R.id.LogoutButton)
        logoutButton.setOnClickListener {
            logOut()
        }

        // Set the listener for the Customer View - Enter HomeActivity
        val enterCustomer: Button = findViewById(R.id.ViewAsCustomer)
        enterCustomer.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }

        // Setup Bottom Navigation
        setupBottomNavigation()
    }

    // Function to fetch user data (name, email, phone number) and display in the UI
    private fun fetchUserData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            // Fetch data from "Users" collection
            db.collection("Users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // Fetch user email from Firebase Authentication
                        val email = auth.currentUser?.email
                        emailTextView.text = email
                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                }

            // Fetch data from "person" collection for name and phone number
            db.collection("person").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val name = document.getString("Name")
                        val phoneNumber = document.getString("ContactNumber")
                        nameTextView.text = name
                        phoneNumberTextView.text = phoneNumber
                    } else {
                        Toast.makeText(this, "Person data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching person data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Function to handle log out
    private fun logOut() {
        auth.signOut()
        // Navigate to Login activity after logout
        startActivity(Intent(this, loginpage::class.java))
        finish()
    }

    // ✅ Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_accountowner

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeowner -> {
                    startActivity(Intent(this, homeResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> {
                    startActivity(Intent(this, manageResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_finances -> {
                    startActivity(Intent(this, financeOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_accountowner -> return@setOnItemSelectedListener true
            }
            false
        }
    }
}
