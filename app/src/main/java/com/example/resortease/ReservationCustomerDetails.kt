package com.example.resortease

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class ReservationCustomerDetails : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var userUid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reservation_customer_details)

        // Get references to the TextViews
        val nameTextView: TextView = findViewById(R.id.reservationName)
        val resortNameTextView: TextView = findViewById(R.id.resortName)
        val contactNumberTextView: TextView = findViewById(R.id.contactNumber)
        val checkInTextView: TextView = findViewById(R.id.checkInDate)
        val checkOutTextView: TextView = findViewById(R.id.checkOutDate)
        val packageNameTextView: TextView = findViewById(R.id.packageName)
        val totalPriceTextView: TextView = findViewById(R.id.totalPrice)
        val paymentModeTextView: TextView = findViewById(R.id.paymentMode)
        val referenceNumberTextView: TextView = findViewById(R.id.referenceNumber)
        val statusTextView: TextView = findViewById(R.id.status)
        val timeAvailabilityTextView: TextView = findViewById(R.id.timeDisplay)

        // Retrieve `startTime` and `endTime` from Intent
        val startTime = intent.getStringExtra("startTime") ?: "Not Set"
        val endTime = intent.getStringExtra("endTime") ?: "Not Set"

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            userUid = currentUser.uid
        } else {
            Toast.makeText(this, "User is not authenticated!", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Get the reservation details from intent
        val reservation = intent.getParcelableExtra<ReservationCustomer>("reservation")

        // Format the check-in and check-out dates using SimpleDateFormat
        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

        if (reservation != null) {
            Log.d("ReservationDetails", "Received Reservation: $reservation")
            Log.d("ReservationDetails", "Received Name: ${reservation.name}")
            Log.d("ReservationDetails", "Received Contact: ${reservation.contactNumber}")
            Log.d("ReservationDetails", "Received Start Time: ${reservation.startTime}")
            Log.d("ReservationDetails", "Received End Time: ${reservation.endTime}")

            val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

            nameTextView.text = reservation.name
            resortNameTextView.text = reservation.resortName
            contactNumberTextView.text = reservation.contactNumber
            checkInTextView.text = reservation.checkInDate?.let { dateFormat.format(it) }
            checkOutTextView.text = reservation.checkOutDate?.let { dateFormat.format(it) }
            packageNameTextView.text = reservation.packageName
            totalPriceTextView.text = reservation.totalPrice.toString()
            paymentModeTextView.text = reservation.paymentMode
            referenceNumberTextView.text = reservation.referenceNumber
            statusTextView.text = reservation.status
            timeAvailabilityTextView.text = "${reservation.startTime} - ${reservation.endTime}"
        } else {
            Log.e("ReservationDetails", "Error: reservation is null!")
            Toast.makeText(this, "Error loading reservation details!", Toast.LENGTH_SHORT).show()
        }


        // Handle the Cancel Booking button click
        val cancelBookingButton: Button = findViewById(R.id.cancelBookingButton)
        val goBackButton: Button = findViewById(R.id.goBackButton)

        cancelBookingButton.setOnClickListener {
            showCancelBookingDialog(reservation)
        }

        goBackButton.setOnClickListener {
            finish()
        }

        Log.d("ReservationDetails", "Received Name: ${reservation?.name}")
        Log.d("ReservationDetails", "Received Contact: ${reservation?.contactNumber}")
        Log.d("ReservationDetails", "Received Start Time: ${reservation?.startTime}")
        Log.d("ReservationDetails", "Received End Time: ${reservation?.endTime}")

    }

    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty() || time == "Not Set") return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        var hour = parts[0].toIntOrNull() ?: return "Invalid Time"
        val minute = parts[1].toIntOrNull() ?: 0
        val amPm = if (hour >= 12) "PM" else "AM"

        if (hour == 0) {
            hour = 12
        } else if (hour > 12) {
            hour -= 12
        }

        return String.format("%02d:%02d %s", hour, minute, amPm)
    }

    private fun showCancelBookingDialog(reservation: ReservationCustomer?) {
        if (reservation == null) return

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Cancel Booking")
        builder.setMessage("Are you sure you want to cancel your booking?")
        builder.setPositiveButton("Yes") { _, _ -> showCancellationReasonDialog(reservation) }
        builder.setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
        builder.show()
    }

    private fun showCancellationReasonDialog(reservation: ReservationCustomer) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_cancel_booking, null)
        val reasonInput = dialogView.findViewById<EditText>(R.id.cancelReasonInput)

        val builder = AlertDialog.Builder(this)
        builder.setTitle("State Cancellation Reason")
        builder.setView(dialogView)
        builder.setPositiveButton("Submit") { _, _ ->
            val reason = reasonInput.text.toString().trim()
            if (reason.isNotEmpty()) {
                processCancellation(reservation, reason)
            } else {
                Toast.makeText(this, "Please provide a reason for cancellation.", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
        builder.show()
    }

    private fun processCancellation(reservation: ReservationCustomer, reason: String) {
        val cancellationDate = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())

        db.collection("reservations").document(reservation.id).get()
            .addOnSuccessListener { document ->
                val resortOwner = document.getString("ownerUid") ?: "Unknown Owner"
                val resortName = document.getString("resortName") ?: "Unknown Resort"

                val cancellationData = hashMapOf(
                    "userUid" to userUid,
                    "name" to reservation.name,
                    "contactNumber" to reservation.contactNumber,
                    "date" to cancellationDate,
                    "resortOwner" to resortOwner,
                    "resortName" to resortName,
                    "packageName" to reservation.packageName,
                    "refundedAmount" to reservation.totalPrice,
                    "reason" to reason
                )

                val reservationRef = db.collection("reservations").document(reservation.id)
                val cancelledRef = db.collection("cancelled_reservations").document()

                db.runBatch { batch ->
                    batch.update(reservationRef, "status", "Cancelled")
                    batch.set(cancelledRef, cancellationData)
                }.addOnSuccessListener {
                    Toast.makeText(this, "Booking successfully cancelled.", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                }.addOnFailureListener { e ->
                    Toast.makeText(this, "Error cancelling booking: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching resort details: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
