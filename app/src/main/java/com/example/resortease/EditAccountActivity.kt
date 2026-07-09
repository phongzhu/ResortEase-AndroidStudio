package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

class EditAccountActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var nameEditText: EditText
    private lateinit var phoneNumberEditText: EditText
    private lateinit var usernameEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_account)

        // Initialize Firebase Firestore and Authentication
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Initialize EditTexts
        nameEditText = findViewById(R.id.Name)
        phoneNumberEditText = findViewById(R.id.PhoneNumber)
        usernameEditText = findViewById(R.id.Username)

        // Apply edge-to-edge display to the activity
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Fetch user data to display in the fields
        fetchUserData()

        // Add a listener to the update button
        findViewById<Button>(R.id.UpdateButton).setOnClickListener {
            updateUserData()
        }

        // Add a listener for the "Request Change Password" TextView
        findViewById<TextView>(R.id.requestChangePassword).setOnClickListener {
            sendPasswordResetEmail()
        }
        // Add listener for back button to navigate based on role
        findViewById<ImageView>(R.id.backbutton).setOnClickListener {
            navigateBackToAccount()
        }

    }

    // Function to fetch the user data from Firestore and prefill the fields
    private fun fetchUserData() {
        val userId = auth.currentUser?.uid
        if (userId != null) {

            db.collection("Users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {

                        usernameEditText.setText(document.getString("username"))

                        fetchPersonData(userId)
                    } else {
                        Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Function to fetch user's contact number and name from "person" collection
    private fun fetchPersonData(userId: String) {
        db.collection("person").document(userId).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Set the contact number and name in the EditTexts
                    phoneNumberEditText.setText(document.getString("ContactNumber"))
                    nameEditText.setText(document.getString("Name"))
                } else {
                    Toast.makeText(this, "Person data not found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching person data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Function to update the user data in Firestore
    private fun updateUserData() {
        val userId = auth.currentUser?.uid
        val name = nameEditText.text.toString()
        val phoneNumber = phoneNumberEditText.text.toString()
        val username = usernameEditText.text.toString()

        if (userId != null && name.isNotEmpty() && phoneNumber.isNotEmpty() && username.isNotEmpty()) {
            // Update the user's username in the "Users" collection
            if (!validatePhoneNumber(phoneNumber)) {
                Toast.makeText(this, "Please enter a valid Philippine phone number.", Toast.LENGTH_SHORT).show()
                return
            }

            isPhoneNumberExist(phoneNumber) { exists ->
                if (exists) {
                    Toast.makeText(this, "This phone number is already taken.", Toast.LENGTH_SHORT).show()
                } else {
                    // Update the user's username in the "Users" collection
                    val userUpdates: Map<String, Any> = hashMapOf(
                        "username" to username
                    )
                    db.collection("Users").document(userId).update(userUpdates)
                        .addOnSuccessListener {
                            // Now update the person collection with Name and Contact Number
                            val personUpdates: Map<String, Any> = hashMapOf(
                                "Name" to name,
                                "ContactNumber" to phoneNumber
                            )
                            updatePersonData(userId, personUpdates)
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "Failed to update user data: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                }
            }

        } else {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
        }
    }

    // Function to check if the phone number already exists in the "Users" collection
    private fun isPhoneNumberExist(phoneNumber: String, callback: (Boolean) -> Unit) {
        db.collection("person")
            .whereEqualTo("ContactNumber", phoneNumber)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    callback(false) // No matching phone number found
                } else {
                    callback(true) // Phone number exists
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error checking phone number: ${e.message}", Toast.LENGTH_SHORT).show()
                callback(false)
            }
    }

    // Function to update the user's Name and ContactNumber in the "person" collection
    private fun updatePersonData(userId: String, updates: Map<String, Any>) {
        db.collection("person").document(userId).update(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "User data updated successfully!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to update person data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Function to send a password reset email to the user
    private fun sendPasswordResetEmail() {
        val email = auth.currentUser?.email

        if (email != null) {
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Failed to send password reset email", Toast.LENGTH_SHORT).show()
                    }
                }
        } else {
            Toast.makeText(this, "No email associated with this account", Toast.LENGTH_SHORT).show()
        }
    }

    // Helper function to validate phone number format (Philippine mobile number)
    private fun validatePhoneNumber(phoneNumber: String): Boolean {
        // Regex to match valid phone numbers starting with +63 or 09 and followed by 9 digits
        val regex = Regex("^(\\+63|0)9\\d{9}$")
        return phoneNumber.matches(regex)
    }

    // Function to navigate back based on user role
    private fun navigateBackToAccount() {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            // Access the Users collection to fetch the role
            db.collection("Users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // Fetch the role from the document
                        val role = document.getString("role")
                        if (role != null) {
                            // Redirect based on role
                            val intent = if (role == "Administrator") {
                                Intent(this, AdminHomeActivity::class.java)
                            } else {
                                Intent(this, HomeActivity::class.java)
                            }
                            startActivity(intent)
                            finish()  // Close the current activity
                        } else {
                            Toast.makeText(this, "Role not found", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching user role: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show()
        }
    }

}
