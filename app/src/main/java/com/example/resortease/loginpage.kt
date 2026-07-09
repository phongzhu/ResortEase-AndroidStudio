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

class loginpage : AppCompatActivity() {

    // ✅ Declare Firebase Auth
    private lateinit var auth: FirebaseAuth

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var noEyeImageView: ImageView
    private lateinit var eyeImageView: ImageView
    private lateinit var forgotPasswordButton: TextView
    private lateinit var signUpButton: TextView
    private lateinit var loginButton: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_loginpage)

        // ✅ Initialize Firebase Auth
        auth = Firebase.auth

        // ✅ Initialize UI components
        emailEditText = findViewById(R.id.email)
        passwordEditText = findViewById(R.id.password)
        noEyeImageView = findViewById(R.id.noeye)
        eyeImageView = findViewById(R.id.eye)
        forgotPasswordButton = findViewById(R.id.forgotpasswordButton)
        signUpButton = findViewById(R.id.SignUpButton)
        loginButton = findViewById(R.id.loginBtn)
        progressBar = findViewById(R.id.progressBar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        noEyeImageView.setOnClickListener { togglePasswordVisibility(true) }
        eyeImageView.setOnClickListener { togglePasswordVisibility(false) }

        // Forgot Passw Btn Click
        forgotPasswordButton.setOnClickListener { sendPasswordResetEmail() }

        // Nav. to Sign-Up Page
        signUpButton.setOnClickListener {
            startActivity(Intent(this, accountregistration::class.java))
        }
        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (validateInputs(email, password)) {
                loginUser(email, password)
            }
        }
    }

    // Toggle Pass Visibility
    private fun togglePasswordVisibility(showPassword: Boolean) {
        if (showPassword) {
            passwordEditText.inputType = InputType.TYPE_CLASS_TEXT
            noEyeImageView.visibility = View.GONE
            eyeImageView.visibility = View.VISIBLE
        } else {
            passwordEditText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            noEyeImageView.visibility = View.VISIBLE
            eyeImageView.visibility = View.GONE
        }
        passwordEditText.setSelection(passwordEditText.text.length)
    }

    // Function to Send Password Reset Email
    private fun sendPasswordResetEmail() {
        val email = emailEditText.text.toString().trim()

        if (email.isEmpty()) {
            emailEditText.error = "Please enter your email"
            emailEditText.requestFocus()
            return
        }

        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Failed to send password reset email", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private val db = Firebase.firestore

    // Function to Handle User Login
    private fun loginUser(email: String, password: String) {
        progressBar.visibility = View.VISIBLE

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    val user = auth.currentUser

                    // **Check if email is verified before allowing login**
                    if (user?.isEmailVerified == true) {
                        // Fetch user data from Firestore to get the role and status
                        val userId = user.uid
                        db.collection("Users").document(userId).get()
                            .addOnSuccessListener { document ->
                                if (document.exists()) {
                                    val role = document.getString("role")
                                    val status = document.getString("isActive")

                                    if (status == "active") {
                                        when (role) {
                                            "Customer" -> {
                                                startActivity(Intent(this, HomeActivity::class.java))
                                                finish()
                                            }
                                            "Owner" -> {
                                                startActivity(Intent(this, homeResortOwner::class.java))
                                                finish()
                                            }
                                            "Administrator" -> {
                                                startActivity(Intent(this, AdminHomeActivity::class.java))
                                                finish()
                                            }
                                            else -> {
                                                Toast.makeText(this, "Unknown role", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    } else {
                                        Toast.makeText(this, "Your account is inactive. Please contact support.", Toast.LENGTH_SHORT).show()
                                        auth.signOut()
                                    }
                                } else {
                                    Toast.makeText(this, "User data not found.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(this, "Please verify your email before logging in.", Toast.LENGTH_SHORT).show()
                        auth.signOut()
                    }
                } else {
                    Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // Validate User Input
    private fun validateInputs(email: String, password: String): Boolean {
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.error = "Please enter a valid email"
            emailEditText.requestFocus()
            return false
        }
        if (password.isEmpty()) {
            passwordEditText.error = "Password is required"
            passwordEditText.requestFocus()
            return false
        }
        return true
    }
}
