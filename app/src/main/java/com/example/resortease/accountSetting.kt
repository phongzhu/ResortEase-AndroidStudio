package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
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

class accountSetting : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var nameTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var phoneNumberTextView: TextView
    private lateinit var applyAsResortOwnerButton: Button
    private lateinit var viewAsOwnerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_setting)
        enableEdgeToEdge()

        // Initialize Firebase Firestore and Authentication
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize UI elements
        nameTextView = findViewById(R.id.Name)
        emailTextView = findViewById(R.id.userEmail)
        phoneNumberTextView = findViewById(R.id.userPhoneNumber)
        applyAsResortOwnerButton = findViewById(R.id.SignupResortOwner)
        viewAsOwnerButton = findViewById(R.id.ViewAsOwner)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        fetchUserData()

        findViewById<CardView>(R.id.editAccountCard).setOnClickListener {
            startActivity(Intent(this, EditAccountActivity::class.java))
        }

        findViewById<Button>(R.id.LogoutButton).setOnClickListener {
            logOut()
        }

        applyAsResortOwnerButton.setOnClickListener {
            startActivity(Intent(this, ResortOwnerRegistration::class.java))
        }

        viewAsOwnerButton.setOnClickListener {
            // Navigate to AccountSettingOwner activity when clicked
            startActivity(Intent(this, accountSettingOwner::class.java))
        }

        setupBottomNavigation()
    }

    private fun fetchUserData() {
        val userId = auth.currentUser?.uid
        val email = auth.currentUser?.email

        if (userId != null && email != null) {
            Log.d("FetchUserData", "Fetching user data for UID: $userId and Email: $email")

            // Fetch role from "users" collection (CHECK CASE SENSITIVITY)
            db.collection("Users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        emailTextView.text = email
                        val role = document.getString("role") ?: "Customer"

                        Log.d("FetchUserData", "User role: $role")  // Debug log

                        // Hide or show buttons based on role
                        if (role == "Owner") {
                            applyAsResortOwnerButton.visibility = Button.GONE
                            viewAsOwnerButton.visibility = Button.VISIBLE
                        } else {
                            applyAsResortOwnerButton.visibility = Button.VISIBLE
                            viewAsOwnerButton.visibility = Button.GONE
                        }
                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                }

            // Fetch name and phone number from "person" collection
            db.collection("person").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        nameTextView.text = document.getString("Name")
                        phoneNumberTextView.text = document.getString("ContactNumber")
                    } else {
                        Toast.makeText(this, "Person data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching person data: ${e.message}", Toast.LENGTH_SHORT).show()
                }

            // Fetch application status from "applicants" collection
            db.collection("applicants").whereEqualTo("email", email).get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        // If the applicant data does not exist or is rejected, allow applying
                        applyAsResortOwnerButton.visibility = Button.VISIBLE
                    } else {
                        // If application status is pending or approved, hide the apply button
                        val status = documents.documents.first().getString("status")
                        Log.d("FetchUserData", "Application status: $status")

                        // Only show "Apply as Owner" if status is "rejected" or doesn't exist
                        if (status == "pending" || status == "approved") {
                            applyAsResortOwnerButton.visibility = Button.GONE
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching application status: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }



    private fun logOut() {
        auth.signOut()
        startActivity(Intent(this, loginpage::class.java))
        finish()
    }

    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_account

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
                R.id.nav_saved -> {
                    startActivity(Intent(this, bookmarkActivities::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_account -> return@setOnItemSelectedListener true
            }
            false
        }
    }
}