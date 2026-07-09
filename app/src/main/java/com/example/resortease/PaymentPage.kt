package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

class PaymentPage : AppCompatActivity() {
    private lateinit var timeAvailabilityTextView: TextView
    private lateinit var attachPhotoButton: Button
    private lateinit var profileImageView: ImageView
    private lateinit var referenceNumberEditText: EditText
    private lateinit var cancelOrderButton: Button
    private lateinit var completeOrderButton: Button
    private lateinit var resortNameTextView: TextView
    private lateinit var packageNameTextView: TextView
    private lateinit var checkInTextView: TextView
    private lateinit var checkOutTextView: TextView
    private lateinit var totalPriceSubtotal: TextView
    private lateinit var totalPriceTextView: TextView
    private lateinit var paymentModeTextView: TextView

    private val db = FirebaseFirestore.getInstance()

    // Variables for price and date calculation
    private var pricePerPackage: Double = 0.0
    private var checkInDate: Calendar? = null
    private var checkOutDate: Calendar? = null
    private var totalPrice: Double = 0.0
    private var startTime: String? = null
    private var endTime: String? = null

    // Constant for image pick request
    private val PICK_IMAGE_REQUEST = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment_page)
        enableEdgeToEdge()
        // Initialize views
        attachPhotoButton = findViewById(R.id.attachPhotoButton)
        profileImageView = findViewById(R.id.attach)
        referenceNumberEditText = findViewById(R.id.ReferenceNumberInput)
        cancelOrderButton = findViewById(R.id.CancelOrder)
        completeOrderButton = findViewById(R.id.CompleteOrder)
        resortNameTextView = findViewById(R.id.resortName)
        packageNameTextView = findViewById(R.id.packageName)
        checkInTextView = findViewById(R.id.checkInText)
        checkOutTextView = findViewById(R.id.checkOutText)
        totalPriceSubtotal = findViewById(R.id.totalPriceSubtotal)
        totalPriceTextView = findViewById(R.id.totalPriceFinal)
        paymentModeTextView = findViewById(R.id.PaymentMode)
        timeAvailabilityTextView = findViewById(R.id.timeDisplay)
        // Get the passed data from the Intent
        val resortUid = intent.getStringExtra("ownerUid") ?: ""  // Retrieve resortUid
        Log.d("PaymentPage", "Fetched resortUid: $resortUid")

        val resortName = intent.getStringExtra("resortName") ?: "Unknown Resort"
        val packageName = intent.getStringExtra("packageName") ?: "Unknown Package"
        val userUid = intent.getStringExtra("userUid") ?: ""
        pricePerPackage = intent.getDoubleExtra("pricePerNight", 0.0) // Use package-based price
        val checkInDateMillis = intent.getLongExtra("checkInDate", 0L)
        val checkOutDateMillis = intent.getLongExtra("checkOutDate", 0L)

        checkInDate = Calendar.getInstance().apply { timeInMillis = checkInDateMillis }
        checkOutDate = Calendar.getInstance().apply { timeInMillis = checkOutDateMillis }
        startTime = intent.getStringExtra("startTime") ?: "Not Set"
        endTime = intent.getStringExtra("endTime") ?: "Not Set"

        // Convert start and end time to 12-hour format
        val formattedStartTime = convertTo12HourFormat(startTime)
        val formattedEndTime = convertTo12HourFormat(endTime)

        // Display Time Availability
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        checkInDate = Calendar.getInstance().apply { timeInMillis = checkInDateMillis }
        checkOutDate = Calendar.getInstance().apply { timeInMillis = checkOutDateMillis }

        Log.d("PaymentPage", "Resort Name: $resortName, Package Name: $packageName, Check-in Date: $checkInDate, Check-out Date: $checkOutDate, Package Price: $pricePerPackage")

        // Display Resort and Package Info
        resortNameTextView.text = "Resort Name: $resortName"
        packageNameTextView.text = "Package Name: $packageName"

        // Format and display dates
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        checkInTextView.text = "Check-in Date: ${dateFormat.format(checkInDate?.time)}"
        checkOutTextView.text = "Check-out Date: ${dateFormat.format(checkOutDate?.time)}"

        // Display price details
        totalPrice = calculateTotalPrice(pricePerPackage)
        totalPriceSubtotal.text = "Price of Package: $pricePerPackage"
        totalPriceTextView.text = "Total Price: $totalPrice"
        paymentModeTextView.text = "Payment Mode: PayMongo"

        // Handle Attach Photo (No actual photo upload)
        attachPhotoButton.setOnClickListener {
            pickImageFromGallery()
        }

        // Handle Cancel Order Button
        cancelOrderButton.setOnClickListener {
            showCancelOrderConfirmationDialog()
        }

        completeOrderButton.setOnClickListener {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val userUid = currentUser?.uid

            val referenceNumber = referenceNumberEditText.text.toString()

            if (referenceNumber.isEmpty()) {
                Toast.makeText(this, "Please enter a reference number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (profileImageView == null) {
                Toast.makeText(this, "Please attach a photo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (userUid != null) {
                db.collection("person")
                    .document(userUid)
                    .get()
                    .addOnSuccessListener { document ->
                        if (document.exists()) {
                            val userName = document.getString("Name") ?: "Unknown User"
                            val userContact = document.getString("ContactNumber") ?: "Unknown Contact"

                            val referenceNumber = referenceNumberEditText.text.toString()
                            if (referenceNumber.isNotEmpty()) {
                                val reservationData = hashMapOf(
                                    "resortName" to resortName,
                                    "ownerUid" to resortUid,
                                    "packageName" to packageName,
                                    "userUid" to userUid,
                                    "Name" to userName,
                                    "startTime" to formattedStartTime,
                                    "endTime" to formattedEndTime,
                                    "ContactNumber" to userContact,
                                    "checkInDate" to checkInDate,
                                    "checkOutDate" to checkOutDate,
                                    "totalPrice" to totalPrice,
                                    "paymentMode" to "PayMongo",
                                    "referenceNumber" to referenceNumber,
                                    "status" to "Reserved"
                                )

                                db.collection("reservations")
                                    .add(reservationData)
                                    .addOnSuccessListener {
                                        Log.d("PaymentPage", "Reservation added successfully!")
                                        Toast.makeText(this, "Booking Confirmed!", Toast.LENGTH_SHORT).show()
                                        val intent = Intent(this, HomeActivity::class.java)
                                        startActivity(intent)
                                    }
                                    .addOnFailureListener { e ->
                                        Log.e("PaymentPage", "Error adding reservation: ${e.message}")
                                        Toast.makeText(this, "Error making the reservation: ${e.message}", Toast.LENGTH_SHORT).show()
                                    }
                            } else {
                                Toast.makeText(this, "Please enter a reference number", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Log.e("PaymentPage", "User document not found!")
                            Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e("PaymentPage", "Error fetching user details: ${e.message}")
                    }
            } else {
                Log.e("PaymentPage", "No user is logged in!")
                Toast.makeText(this, "No user is logged in!", Toast.LENGTH_SHORT).show()
            }
        }

    }
    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty()) return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val amPm = if (hour >= 12) "PM" else "AM"
        val formattedHour = if (hour == 0) 12 else if (hour > 12) hour - 12 else hour

        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }

    private fun pickImageFromGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.data != null) {
            val selectedImageUri = data.data
            profileImageView.setImageURI(selectedImageUri)
        }
    }

    // **🔹 Updated Price Calculation: Charges Full Package Price Per Selected Date**
    private fun calculateTotalPrice(pricePerPackage: Double): Double {
        if (checkInDate != null && checkOutDate != null) {
            val diffInMillis = checkOutDate!!.timeInMillis - checkInDate!!.timeInMillis
            val daysBooked = (diffInMillis / (1000 * 60 * 60 * 24)).toInt() + 1
            return daysBooked * pricePerPackage
        }
        return 0.0
    }

    private fun showCancelOrderConfirmationDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Cancel Order")
        builder.setMessage("Are you sure you want to cancel your order?")
        builder.setPositiveButton("Yes") { _, _ ->
            val intent = Intent(this, searchActivity::class.java)
            startActivity(intent)
        }
        builder.setNegativeButton("No", null)
        builder.show()
    }
}
