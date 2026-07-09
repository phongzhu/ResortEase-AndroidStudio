package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class ViewResortCustomer : AppCompatActivity() {

    private lateinit var resortPackageList: ListView
    private lateinit var resortPackageAdapter: ResortPackageAdapter
    private lateinit var resortPackages: MutableList<ResortPackage>
    private val db = FirebaseFirestore.getInstance()
    private lateinit var backButton: ImageView
    private lateinit var attachButton: ImageView

    // TextViews for displaying resort details
    private lateinit var resortNameTextView: TextView
    private lateinit var barangayTextView: TextView
    private lateinit var addressDetailsTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_resort_customer)
        enableEdgeToEdge()
        // Initialize the ListView
        resortPackageList = findViewById(R.id.resortPackageList)

        // Initialize TextViews for resort details
        resortNameTextView = findViewById(R.id.resortName)
        barangayTextView = findViewById(R.id.barangay)
        addressDetailsTextView = findViewById(R.id.addressDetails)

        // Back Button
        backButton = findViewById(R.id.backbutton)
        attachButton  = findViewById(R.id.attach)

        // Fetch and display resort details and resort packages
        fetchResortPackages()

        // Set up back button functionality
        backButton.setOnClickListener {
            val intent = Intent(this, searchActivity::class.java)
            startActivity(intent)
        }

        // Set up attach button functionality
        attachButton.setOnClickListener {
            val intent = Intent(this, ViewPhoto::class.java)
            startActivity(intent)
        }
    }

    private fun fetchResortPackages() {
        val ownerUid = intent.getStringExtra("resortUid") ?: ""

        val resortName = intent.getStringExtra("resortName") ?: "Unknown Resort"
        val barangay = intent.getStringExtra("barangay") ?: "Unknown Barangay"
        val addressDetails = intent.getStringExtra("addressDetails") ?: "No Address Details"

        resortNameTextView.text = "Resort Name: $resortName"
        barangayTextView.text = "Barangay: $barangay"
        addressDetailsTextView.text = "Address: $addressDetails"

        db.collection("resortPackages")
            .whereEqualTo("ownerUid", ownerUid)
            .whereEqualTo("status", "active")
            .get()
            .addOnSuccessListener { documents ->
                resortPackages = mutableListOf()

                for (document in documents) {
                    val packageName = document.getString("packageName") ?: "Unknown Package"
                    val description = document.getString("description") ?: "No Description"
                    val houseType = document.getString("houseType") ?: "Unknown"
                    val maxOccupancy = document.getLong("maxOccupancy")?.toInt() ?: 0
                    val pricePerNight = document.getDouble("pricePerNight") ?: 0.0
                    val amenitiesIncluded = document.get("amenitiesIncluded") as? List<String> ?: listOf()
                    val recreationalFacilities = document.get("recreationalFacilities") as? List<String> ?: listOf()
                    val bedTypes = document.get("bedTypes") as? List<String> ?: listOf()

                    // Fetch time availability
                    val startTime = document.getString("startTime") ?: "Not Set"
                    val endTime = document.getString("endTime") ?: "Not Set"

                    val resortPackage = ResortPackage(
                        resortName,
                        ownerUid,
                        packageName,
                        description,
                        houseType,
                        maxOccupancy,
                        pricePerNight,
                        amenitiesIncluded,
                        recreationalFacilities,
                        bedTypes,
                        startTime,
                        endTime
                    )
                    resortPackages.add(resortPackage)
                }

                resortPackageAdapter = ResortPackageAdapter(this, resortPackages, resortName)
                resortPackageList.adapter = resortPackageAdapter

                resortPackageList.setOnItemClickListener { _, _, position, _ ->
                    val selectedPackage = resortPackages[position]

                    val intent = Intent(this, bookPage::class.java)
                    intent.putExtra("resortName", resortName)
                    intent.putExtra("ownerUid", ownerUid)
                    intent.putExtra("packageName", selectedPackage.packageName)
                    intent.putExtra("description", selectedPackage.description)
                    intent.putExtra("houseType", selectedPackage.houseType)
                    intent.putExtra("maxOccupancy", selectedPackage.maxOccupancy)
                    intent.putExtra("pricePerNight", selectedPackage.pricePerNight)
                    intent.putExtra("amenities", selectedPackage.amenitiesIncluded.joinToString(", "))
                    intent.putExtra("recreationalFacilities", selectedPackage.recreationalFacilities.joinToString(", "))
                    intent.putExtra("bedTypes", selectedPackage.bedTypes.joinToString(", "))
                    intent.putExtra("startTime", selectedPackage.startTime)  // Pass start time
                    intent.putExtra("endTime", selectedPackage.endTime)      // Pass end time
                    startActivity(intent)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to fetch resort packages: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

}
