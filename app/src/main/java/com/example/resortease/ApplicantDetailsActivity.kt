package com.example.resortease

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

class ApplicantDetailsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var applicantNameTextView: TextView
    private lateinit var resortNameTextView: TextView
    private lateinit var fullNameOnIdTextView: TextView
    private lateinit var idNumberTextView: TextView
    private lateinit var tinNumberTextView: TextView
    private lateinit var emailTextView: TextView
    private lateinit var photoImageView: ImageView
    private lateinit var backButton: ImageView
    private lateinit var approveButton: Button
    private lateinit var rejectButton: Button

    private lateinit var applicantEmail: String
    private lateinit var applicantId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_applicant_details)

        db = FirebaseFirestore.getInstance()

        // Initialize UI elements
        applicantNameTextView = findViewById(R.id.applicantNameTextView)
        resortNameTextView = findViewById(R.id.resortNameTextView)
        fullNameOnIdTextView = findViewById(R.id.fullNameOnIdTextView)
        idNumberTextView = findViewById(R.id.idNumberTextView)
        tinNumberTextView = findViewById(R.id.tinNumberTextView)
        emailTextView = findViewById(R.id.emailTextView)
        photoImageView = findViewById(R.id.photoImageView)
        backButton = findViewById(R.id.backbutton)
        approveButton = findViewById(R.id.ApproveButton)
        rejectButton = findViewById(R.id.RejectButton)

        // Get the applicant details from the Intent extras
        val applicantName = intent.getStringExtra("applicantName") ?: "Unknown Applicant"
        applicantEmail = intent.getStringExtra("email") ?: "Unknown Email"
        applicantId = intent.getStringExtra("idNumber") ?: "Unknown ID Number"
        val tinNumber = intent.getStringExtra("tinNumber") ?: "Unknown TIN Number"

        // Display the applicant's name, email, ID number, and TIN number
        applicantNameTextView.text = "Applicant Name: $applicantName"
        emailTextView.text = "Email: $applicantEmail"
        idNumberTextView.text = "ID Number: $applicantId"
        tinNumberTextView.text = "TIN Number: $tinNumber"

        // Handle the back button click
        backButton.setOnClickListener {
            val intent = Intent(this, AdminResort::class.java)
            startActivity(intent)
        }

        // Handle Approve Button click
        approveButton.setOnClickListener {
            updateApplicationStatus("approved")
        }

        // Handle Reject Button click
        rejectButton.setOnClickListener {
            updateApplicationStatus("rejected")
        }

        // Fetch additional details like resortName if necessary
        fetchApplicantDetails(applicantEmail)
    }

    private fun fetchApplicantDetails(email: String) {
        db.collection("applicants")
            .whereEqualTo("email", email)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val document =
                        documents.documents[0]  // Access the first document (since we're limiting to 1)
                    val resortName = document.getString("resortName")
                    val fullNameOnId = document.getString("fullNameOnId")
                    val idNumber = document.getString("idNumber")
                    val tinNumber = document.getString("tinNumber")

                    resortNameTextView.text = "Resort Name: $resortName"
                    fullNameOnIdTextView.text = "Full Name on ID: $fullNameOnId"
                    idNumberTextView.text = "ID Number: $idNumber"
                    tinNumberTextView.text = "TIN Number: $tinNumber"
                    applicantNameTextView.text = "Applicant Name: $fullNameOnId"
                    emailTextView.text = "Email: $email"
                } else {
                    Toast.makeText(this, "No matching applicant found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "Error fetching applicant details: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun updateApplicationStatus(status: String) {
        // Get the document ID of the applicant from the applicant's email
        val applicantEmail = applicantEmail
        val applicantDocRef = db.collection("applicants").whereEqualTo("email", applicantEmail).limit(1)

        applicantDocRef.get().addOnSuccessListener { documents ->
            if (!documents.isEmpty) {
                val applicantDoc = documents.first()
                val userId = applicantDoc.id  // Using the document ID as userId

                val applicantStatusDocRef = db.collection("applicants").document(applicantDoc.id)
                applicantStatusDocRef.update("status", status)
                    .addOnSuccessListener {
                        // If the status is approved, update the user's role in the Users collection
                        if (status == "approved") {
                            updateUserRole(userId, "Owner") // Update role to "Owner"
                        } else {
                            Toast.makeText(this, "Application rejected", Toast.LENGTH_SHORT).show()
                        }

                        // After updating the status, redirect to AdminResort
                        val intent = Intent(this, AdminResort::class.java)
                        startActivity(intent)
                        finish()  // Finish the current activity to avoid going back
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(
                            this,
                            "Failed to update application status: ${e.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            } else {
                Toast.makeText(
                    this,
                    "No matching applicant found for the email",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "Failed to fetch applicant details: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun updateUserRole(userId: String, role: String) {
        val userDocRef = db.collection("Users").document(userId)

        userDocRef.update("role", role)
            .addOnSuccessListener {
                // Notify the user that the role has been updated
                Toast.makeText(
                    this,
                    "Application approved and user role updated to $role",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                // Show an error message if there was an issue updating the user role
                Toast.makeText(this, "Failed to update user role: ${e.message}", Toast.LENGTH_SHORT)
                    .show()
            }
    }
}