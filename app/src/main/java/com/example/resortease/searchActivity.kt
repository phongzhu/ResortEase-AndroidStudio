package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ListView
import androidx.appcompat.widget.SearchView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore

class searchActivity : AppCompatActivity() {

    private lateinit var applicantListView: ListView
    private lateinit var applicantAdapter: ApplicantAdapter
    private lateinit var applicantList: MutableList<Applicant>
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)
        enableEdgeToEdge()

        // Initialize the ListView
        applicantListView = findViewById(R.id.applicantListView)

        // Set up the SearchView to filter the list
        val searchView = findViewById<SearchView>(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                filterApplicants(query)
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterApplicants(newText)
                return false
            }
        })

        // Set up bottom navigation
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_search
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    overridePendingTransition(3000, 3000)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_search -> return@setOnItemSelectedListener true
                R.id.nav_saved -> {
                    startActivity(Intent(this, bookmarkActivities::class.java))
                    overridePendingTransition(3000, 3000)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_account -> {
                    startActivity(Intent(this, accountSetting::class.java))
                    overridePendingTransition(3000, 3000)
                    finish()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }

        // Fetch the approved applicants
        fetchApprovedApplicants()

        // Add Item Click Listener to ListView
        applicantListView.setOnItemClickListener { parent, view, position, id ->
            // Get the clicked applicant
            val selectedApplicant = applicantList[position]
            val ownerUid = selectedApplicant.ownerUid  // This is the resortUid

            Log.d("searchActivity", "Selected Applicant's ownerUid: ${selectedApplicant.ownerUid}")

            // Log the other details as well
            Log.d("searchActivity", "resortName: ${selectedApplicant.resortName}")
            Log.d("searchActivity", "barangay: ${selectedApplicant.barangay}")
            Log.d("searchActivity", "addressDetails: ${selectedApplicant.addressDetails}")

            // Intent to navigate to ViewResortCustomer
            val intent = Intent(this, ViewResortCustomer::class.java)
            intent.putExtra("resortUid", ownerUid)
            intent.putExtra("resortName", selectedApplicant.resortName)
            intent.putExtra("barangay", selectedApplicant.barangay)
            intent.putExtra("addressDetails", selectedApplicant.addressDetails)

            // Start the new activity
            startActivity(intent)
        }



    }

    private fun fetchApprovedApplicants() {
        db.collection("applicants")
            .whereEqualTo("status", "approved")
            .get()
            .addOnSuccessListener { documents ->
                applicantList = mutableListOf()

                // Inside fetchApprovedApplicants()
                for (document in documents) {
                    val resortName = document.getString("resortName") ?: "Unknown Resort"
                    val barangay = document.getString("barangay") ?: "Unknown Barangay"
                    val addressDetails = document.getString("addressDetails") ?: "No Address"
                    val ownerUid = document.getString("ownerUid") ?: ""

                    // Log the ownerUid to verify
                    Log.d("searchActivity", "Fetched ownerUid: $ownerUid")

                    // Create Applicant object with ownerUid
                    val applicant = Applicant(
                        resortName,
                        barangay,
                        addressDetails,
                        ownerUid,
                        document.id
                    )
                    applicantList.add(applicant)
                }


                // Set up the ListView with the custom adapter
                applicantAdapter = ApplicantAdapter(this, applicantList)
                applicantListView.adapter = applicantAdapter
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to fetch applicants: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Filter the applicant list based on the search query
    private fun filterApplicants(query: String?) {
        val filteredList = if (query.isNullOrEmpty()) {
            applicantList // If the query is empty, show the entire list
        } else {
            applicantList.filter {
                it.resortName.contains(query, ignoreCase = true) || it.barangay.contains(query, ignoreCase = true)
            }
        }

        // Update the adapter with the filtered list
        applicantAdapter = ApplicantAdapter(this, filteredList)
        applicantListView.adapter = applicantAdapter
    }
}
