package com.example.resortease


import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.firestore.FirebaseFirestore
import android.widget.SearchView


class ManageUser : AppCompatActivity() {


    private lateinit var firestore: FirebaseFirestore
    private lateinit var userRecyclerView: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var userList: MutableList<User>
    private lateinit var filteredUserList: MutableList<User> // List to hold filtered results


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_user)
        enableEdgeToEdge()


        // Initialize Firestore
        firestore = FirebaseFirestore.getInstance()


        // Initialize RecyclerView and set its layout manager
        userRecyclerView = findViewById(R.id.usersRecyclerView)
        userRecyclerView.layoutManager = LinearLayoutManager(this)


        // Initialize user list and adapter
        userList = mutableListOf()
        filteredUserList = mutableListOf()
        userAdapter = UserAdapter(this, filteredUserList) { user, newStatus ->
            updateUserStatus(user, newStatus)
        }
        userRecyclerView.adapter = userAdapter


        // Fetch users from Firestore
        fetchUsers()


        // Set up SearchView to filter users by email
        val searchView: SearchView = findViewById(R.id.searchView)
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }


            override fun onQueryTextChange(newText: String?): Boolean {
                filterUsersByEmail(newText)
                return true
            }
        })


        // Setup edge-to-edge padding for UI
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        setupBottomNavigation()
    }


    // Fetch users from Firestore excluding administrators
    private fun fetchUsers() {
        firestore.collection("Users")
            .whereIn("role", listOf("Customer", "Owner")) // Exclude "Administrator"
            .get()
            .addOnSuccessListener { documents ->
                userList.clear()
                filteredUserList.clear()


                for (document in documents) {
                    val user = document.toObject(User::class.java)?.copy(
                        email = document.getString("email") ?: "No Email",
                        isActive = document.getString("isActive") ?: "inactive" // Ensure status is set
                    )
                    if (user != null) {
                        userList.add(user)
                    }
                }
                filteredUserList.addAll(userList)
                userAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error getting users: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }




    // Filter users by email
    private fun filterUsersByEmail(query: String?) {
        filteredUserList.clear()


        if (query.isNullOrEmpty()) {
            filteredUserList.addAll(userList)  // If query is empty, show all users
        } else {
            for (user in userList) {
                if (user.email.contains(query, ignoreCase = true)) {
                    filteredUserList.add(user)  // Add users that match the query
                }
            }
        }
        userAdapter.notifyDataSetChanged()
    }


    // Update user status in Firestore
    private fun updateUserStatus(user: User, newStatus: String) {
        user.isActive = newStatus  // Update local data
        firestore.collection("Users")
            .document(user.userId)  // Ensure correct document update
            .update("isActive", newStatus)
            .addOnSuccessListener {
                Toast.makeText(this, "User status updated", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error updating status: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }


    // Setup Bottom Navigation
    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_manage_user


        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeadmin -> {
                    startActivity(Intent(this, AdminHomeActivity::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_user -> return@setOnItemSelectedListener true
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
