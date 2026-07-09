package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import android.app.AlertDialog

class AdminResort : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var applicantsListView: ListView
    private lateinit var applicationsAdapter: ArrayAdapter<String>
    private lateinit var applicantList: MutableList<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_resort_admin)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize UI elements
        applicantsListView = findViewById(R.id.applicantsListView)

        // Initialize the list and adapter
        applicantList = mutableListOf()
        applicationsAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, applicantList)
        applicantsListView.adapter = applicationsAdapter

        // Fetch applicants data
        fetchApplicants()

        // Set the listener for the Bottom Navigation
        setupBottomNavigation()
    }

    private fun fetchApplicants() {
        db.collection("applicants")
            .whereEqualTo("status", "pending")  // Only show pending applications
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    applicantList.clear()
                    for (document in documents) {
                        val applicantEmail = document.getString("email") ?: "Unknown Email"
                        applicantList.add(applicantEmail)  // Add email to the list
                    }
                    applicationsAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this, "No pending applications.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching applicants: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        // Set an item click listener for the applicants list view
        applicantsListView.setOnItemClickListener { _, _, position, _ ->
            val applicantEmail = applicantList[position]

            // Now, fetch the document using email instead of resort name
            val applicantDocRef = db.collection("applicants").whereEqualTo("email", applicantEmail).limit(1)

            applicantDocRef.get().addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val document = documents.first()
                    val resortName = document.getString("resortName") ?: "Unknown Resort"
                    val idNumber = document.getString("idNumber") ?: "Unknown ID Number"
                    val tinNumber = document.getString("tinNumber") ?: "Unknown TIN Number"
                    // Redirect to ApplicantDetailsActivity with applicant details
                    val intent = Intent(this, ApplicantDetailsActivity::class.java)
                    intent.putExtra("applicantName", resortName)
                    intent.putExtra("email", applicantEmail)
                    intent.putExtra("idNumber", idNumber)
                    intent.putExtra("tinNumber", tinNumber) // Corrected this field
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Applicant details not found.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    // ✅ Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_manage_resort

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeadmin -> {
                    startActivity(Intent(this, AdminHomeActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_user -> {
                    startActivity(Intent(this, ManageUser::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> return@setOnItemSelectedListener true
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
