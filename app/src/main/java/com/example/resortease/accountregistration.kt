package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class accountregistration : AppCompatActivity() {

    // ✅ Declare Firebase Auth and Firestore
    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    private lateinit var usernameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var passwordEye: ImageView
    private lateinit var passwordNoEye: ImageView
    private lateinit var confirmPasswordEye: ImageView
    private lateinit var confirmPasswordNoEye: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_accountregistration)
        enableEdgeToEdge()

        // ✅ Initialize Firebase Authentication
        auth = Firebase.auth

        // Initialize UI elements
        usernameEditText = findViewById(R.id.Username)
        emailEditText = findViewById(R.id.Email)
        passwordEditText = findViewById(R.id.Password)
        confirmPasswordEditText = findViewById(R.id.ConfirmPassword)
        registerButton = findViewById(R.id.register_button)
        progressBar = findViewById(R.id.progressBar)

        // Eye/No Eye icons
        passwordEye = findViewById(R.id.eye)
        passwordNoEye = findViewById(R.id.noeye)
        confirmPasswordEye = findViewById(R.id.eye1)
        confirmPasswordNoEye = findViewById(R.id.noeye1)
        val loginButton: View = findViewById(R.id.loginButton)

        // Apply window insets for edge-to-edge functionality
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Navigate to Sign Up screen
        loginButton.setOnClickListener {
            val intent = Intent(this, loginpage::class.java)
            startActivity(intent)
        }

        // Password Eye Toggle
        passwordNoEye.setOnClickListener { togglePasswordVisibility(passwordEditText, passwordNoEye, passwordEye) }
        passwordEye.setOnClickListener { togglePasswordVisibility(passwordEditText, passwordNoEye, passwordEye) }
        confirmPasswordNoEye.setOnClickListener { togglePasswordVisibility(confirmPasswordEditText, confirmPasswordNoEye, confirmPasswordEye) }
        confirmPasswordEye.setOnClickListener { togglePasswordVisibility(confirmPasswordEditText, confirmPasswordNoEye, confirmPasswordEye) }

        // Register button click listener
        registerButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if (validateInputs(username, email, password, confirmPassword)) {
                registerUser(username, email, password)
            }
        }
    }

    // ✅ Toggle Password Visibility
    private fun togglePasswordVisibility(editText: EditText, noEye: ImageView, eye: ImageView) {

        if (editText.inputType == InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD) {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            noEye.visibility = View.GONE
            eye.visibility = View.VISIBLE
        } else {
            editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            noEye.visibility = View.VISIBLE
            eye.visibility = View.GONE
        }
        editText.setSelection(editText.text.length)
    }

    private fun registerUser(username: String, email: String, password: String) {
        progressBar.visibility = View.VISIBLE

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.INVISIBLE
                if (task.isSuccessful) {
                    val user = auth.currentUser

                    // **Send Email Verification**
                    user?.sendEmailVerification()?.addOnCompleteListener { verificationTask ->
                        if (verificationTask.isSuccessful) {
                            val userId = user.uid

                            // Save user data with the role field set to "Customer"
                            val userData = hashMapOf(
                                "username" to username,
                                "email" to email,  // Added email here
                                "role" to "Customer",  // Default role
                                "userId" to userId,
                                "isActive" to "active"
                            )

                            // Save the data to Firestore under the 'Users' collection
                            db.collection("Users").document(userId)  // Use userId as document ID
                                .set(userData)
                                .addOnSuccessListener {
                                    // Create user document in 'person' collection with default data
                                    val personData = hashMapOf(
                                        "Name" to "Waiting for Set Up",
                                        "ContactNumber" to "Waiting for Set Up",
                                        "UserUid" to userId
                                    )

                                    // Save the data to the 'person' collection under the user's ID
                                    db.collection("person").document(userId)
                                        .set(personData)
                                        .addOnSuccessListener {
                                            showToast("Registration successful! A verification email has been sent.")
                                            startActivity(Intent(this, loginpage::class.java))
                                            finish()
                                        }
                                        .addOnFailureListener { e ->
                                            showToast("Failed to create person document: ${e.message}")
                                        }
                                }
                                .addOnFailureListener { e ->
                                    showToast("Failed to save user data: ${e.message}")
                                }
                        } else {
                            showToast("Failed to send verification email: ${verificationTask.exception?.message}")
                        }
                    }
                } else {
                    showToast("Registration failed: ${task.exception?.message}")
                }
            }
    }


    // ✅ Function to Save User Data to Firestore
    private fun saveUserData(userId: String?, username: String, email: String) {
        if (userId != null) {
            val userData = hashMapOf(
                "username" to username,
                "email" to email
            )

            db.collection("ResortEase").document(userId)
                .set(userData)
                .addOnSuccessListener {
                    showToast("Registration successful!")
                }
                .addOnFailureListener { e ->
                    showToast("Failed to save user data: ${e.message}")
                }
        }
    }


    // ✅ Helper function to show Toast messages
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private val passwordPattern = "^(?=.*[A-Z])(?=.*[\\W_]).{6,}$".toRegex() // Regex pattern for at least 6 characters, 1 uppercase, 1 special character

    // ✅ Validate user input
    private fun validateInputs(username: String, email: String, password: String, confirmPassword: String): Boolean {
        if (username.isEmpty()) {
            showToast("Username is required")
            return false
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email")
            return false
        }
        if (password.isEmpty()) {
            showToast("Password is required")
            return false
        }
        if (confirmPassword.isEmpty() || confirmPassword != password) {
            showToast("Passwords do not match")
            return false
        }

        // Password validation: at least 6 characters, 1 uppercase, 1 special character
        if (!password.matches(passwordPattern)) {
            showToast("Password must be at least 6 characters long, contain 1 uppercase letter and 1 special character")
            return false
        }

        return true
    }


}
