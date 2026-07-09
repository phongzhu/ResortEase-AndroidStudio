package com.example.resortease


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore


class manageResortOwner : AppCompatActivity() {


    private lateinit var packagesListView: ListView
    private lateinit var packageAdapter: PackageAdapter
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manage_resort_owner)


        // Apply edge-to-edge layout
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Initialize ListView
        packagesListView = findViewById(R.id.packagesListView)


        // Set the listener for the addResortPackage button
        val addPackageButton: Button = findViewById(R.id.addPackageButton)
        addPackageButton.setOnClickListener {
            // Start the activity for adding a new package
            startActivity(Intent(this, AddResortPackage::class.java))
        }


        // Setup Bottom Navigation
        setupBottomNavigation()


        // Fetch and display resort packages
        fetchPackages()
    }


    // ✅ Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_manage_resort


        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeowner -> {
                    startActivity(Intent(this, homeResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> return@setOnItemSelectedListener true
                R.id.nav_manage_finances -> {
                    startActivity(Intent(this, financeOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_accountowner -> {
                    startActivity(Intent(this, accountSettingOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }


    private fun fetchPackages() {
        val ownerUid = auth.currentUser?.uid ?: return


        // Fetch all resort packages
        db.collection("resortPackages")
            .get()
            .addOnSuccessListener { documents ->
                val resortPackages = mutableListOf<Package>()


                for (document in documents) {
                    val packageOwnerUid = document.getString("ownerUid") ?: continue


                    if (packageOwnerUid == ownerUid) {
                        val packageName = document.getString("packageName") ?: "Unknown Package"
                        val description = document.getString("description") ?: "No description"
                        val maxOccupancy = document.getLong("maxOccupancy")?.toInt()
                        val pricePerNight = document.getDouble("pricePerNight")?.toDouble()
                        val documentId = document.id
                        val status = document.getString("status") ?: "inactive"
                        val startTime = document.getString("startTime") ?: "no time"
                        val endTime = document.getString("endTime") ?: "no time"


                        // Add the package to the list
                        resortPackages.add(Package(packageName, pricePerNight, description, maxOccupancy, documentId, status, startTime, endTime))
                    }
                }


                // Check if there are no packages
                if (resortPackages.isEmpty()) {
                    resortPackages.add(Package("No packages available", null, "", null, "", "inactive", "no time", "no time"))
                }


                // ✅ Set up the ListView with the custom adapter
                packageAdapter = PackageAdapter(this, resortPackages)
                packagesListView.adapter = packageAdapter


                // ✅ Add click listener for Edit button inside ListView
                packagesListView.setOnItemClickListener { _, _, position, _ ->
                    val selectedPackage = resortPackages[position]


                    // Check if selectedPackage has a valid documentId
                    Log.d("manageResortOwner", "Clicked Package: ${selectedPackage.packageName}, ID: ${selectedPackage.documentId}")


                    val intent = Intent(this, PackageDetailsActivity::class.java).apply {
                        putExtra("PACKAGE_ID", selectedPackage.documentId) // ✅ Ensure correct key
                    }
                    startActivity(intent)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to fetch packages: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
