package com.example.resortease

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale


class ReservationDetailsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservation_details)

        // Get references to the TextViews
        val nameTextView: TextView = findViewById(R.id.reservationName)
        val contactNumberTextView: TextView = findViewById(R.id.contactNumber)
        val checkInTextView: TextView = findViewById(R.id.checkInDate)
        val checkOutTextView: TextView = findViewById(R.id.checkOutDate)
        val packageNameTextView: TextView = findViewById(R.id.packageName)
        val totalPriceTextView: TextView = findViewById(R.id.totalPrice)
        val paymentModeTextView: TextView = findViewById(R.id.paymentMode)
        val referenceNumberTextView: TextView = findViewById(R.id.referenceNumber)
        val statusTextView: TextView = findViewById(R.id.status)
        val timeAvailabilityTextView: TextView = findViewById(R.id.timeDisplay) // 🔹 Added for Time Availability
        // Assuming you passed the reservation details through an intent
        val reservation = intent.getParcelableExtra<Reservation>("reservation")

        // Format the check-in and check-out dates using SimpleDateFormat
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        // Convert start and end time to 12-hour format

        // Retrieve `startTime` and `endTime` from Intent
        val startTime = intent.getStringExtra("startTime") ?: "Not Set"
        val endTime = intent.getStringExtra("endTime") ?: "Not Set"

        // Convert `startTime` and `endTime` to 12-hour format
        val formattedStartTime = convertTo12HourFormat(startTime)
        val formattedEndTime = convertTo12HourFormat(endTime)

        // Update the UI with the reservation details
        nameTextView.text = reservation?.name
        contactNumberTextView.text = reservation?.contactNumber
        checkInTextView.text = reservation?.checkInDate?.let { dateFormat.format(it) }
        checkOutTextView.text = reservation?.checkOutDate?.let { dateFormat.format(it) }
        packageNameTextView.text = reservation?.packageName
        totalPriceTextView.text = reservation?.totalPrice.toString()
        paymentModeTextView.text = reservation?.paymentMode
        referenceNumberTextView.text = reservation?.referenceNumber
        statusTextView.text = reservation?.status
        timeAvailabilityTextView.text = "$formattedStartTime - $formattedEndTime" // 🔹 Display formatted time
        // Handle the Mark as Done button click
        val markAsDoneButton: Button = findViewById(R.id.markAsDoneButton)
        val goBackButton: Button = findViewById(R.id.goBackButton)

        markAsDoneButton.setOnClickListener {
            // Update the status of the reservation in Firestore
            if (reservation != null) {
                // Reference to the specific reservation document
                val reservationRef = db.collection("reservations").document(reservation.id)

                // Update the status field to "MarkedDone"
                reservationRef.update("status", "MarkedDone")
                    .addOnSuccessListener {
                        // Optionally show a message that the status was updated
                        Toast.makeText(this, "Reservation status updated to MarkedDone", Toast.LENGTH_SHORT).show()

                        // After updating, go back to the homeResortOwner activity
                        val intent = Intent(this, homeResortOwner::class.java)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        // Handle any errors that occur during the update
                        Toast.makeText(this, "Error updating status: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        goBackButton.setOnClickListener {
            finish()
        }
    }
    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty() || time == "Not Set") return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        var hour = parts[0].toIntOrNull() ?: return "Invalid Time"
        val minute = parts[1].toIntOrNull() ?: 0
        val amPm = if (hour >= 12) "PM" else "AM"

        // Special case for 00 hour (midnight)
        if (hour == 0) {
            hour = 12  // Set hour to 12 for midnight
        } else if (hour > 12) {
            hour -= 12  // Convert 24-hour format to 12-hour format
        }

        return String.format("%02d:%02d %s", hour, minute, amPm)
    }

}

