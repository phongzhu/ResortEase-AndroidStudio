package com.example.resortease

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class ReservationAdapter(
    private val context: Context,
    private val reservations: List<Reservation>,
    private val userRole: String // Pass the user's role
) : BaseAdapter() {

    override fun getCount(): Int {
        return reservations.size
    }

    override fun getItem(position: Int): Any {
        return reservations[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_reservation, parent, false)

        val reservation = getItem(position) as Reservation

        val nameTextView: TextView = view.findViewById(R.id.reservationName)
        val checkInTextView: TextView = view.findViewById(R.id.checkInDate)
        val checkOutTextView: TextView = view.findViewById(R.id.checkOutDate)
        val packageNameTextView: TextView = view.findViewById(R.id.packageName)
        val timeAvailabilityTextView: TextView = view.findViewById(R.id.timeDisplay) // ✅ Ensure Time Availability Display
        val viewButton: Button = view.findViewById(R.id.viewReservationButton)

        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

        val formattedCheckInDate = reservation.checkInDate?.time?.let { dateFormat.format(it) } ?: "N/A"
        val formattedCheckOutDate = reservation.checkOutDate?.time?.let { dateFormat.format(it) } ?: "N/A"


        // Convert time to 12-hour format with AM/PM labels
        val formattedStartTime = convertTo12HourFormat(reservation.startTime)
        val formattedEndTime = convertTo12HourFormat(reservation.endTime)

        // Display Time Availability
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        nameTextView.text = "Name: ${reservation.name}"
        checkInTextView.text = "Check-in: $formattedCheckInDate"
        checkOutTextView.text = "Check-out: $formattedCheckOutDate"
        packageNameTextView.text = "Package Availed: ${reservation.packageName}"
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime" // ✅ Display Time Availability

        viewButton.setOnClickListener {
            val intent = if (userRole == "Owner") {
                Intent(context, ReservationDetailsActivity::class.java)
            } else {
                Intent(context, ReservationCustomerDetails::class.java)
            }
            // ✅ Pass startTime and endTime along with the reservation
            intent.putExtra("reservation", reservation)
            intent.putExtra("startTime", reservation.startTime)
            intent.putExtra("endTime", reservation.endTime)
            context.startActivity(intent)
        }

        return view
    }

    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty() || time == "Not Set") return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        val hour = parts[0].toIntOrNull() ?: return "Invalid Time"
        val minute = parts[1].toIntOrNull() ?: 0
        val amPm = if (hour >= 12) "PM" else "AM"

        val formattedHour = when {
            hour == 0 -> 12 // Midnight case
            hour > 12 -> hour - 12
            else -> hour
        }

        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }
}
