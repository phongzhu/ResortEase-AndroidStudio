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

class ReservationCustomerAdapter(
    private val context: Context,
    private val reservations: List<ReservationCustomer>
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
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_reservation_customer, parent, false)

        val reservation = getItem(position) as ReservationCustomer

        val resortNameTextView: TextView = view.findViewById(R.id.reservationResortName)
        val packageNameTextView: TextView = view.findViewById(R.id.packageName)
        val checkInTextView: TextView = view.findViewById(R.id.checkInDate)
        val checkOutTextView: TextView = view.findViewById(R.id.checkOutDate)
        val timeAvailabilityTextView: TextView = view.findViewById(R.id.timeDisplay)
        val viewButton: Button = view.findViewById(R.id.viewReservationButton)

        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

        val formattedCheckInDate = reservation.checkInDate?.let { dateFormat.format(it) } ?: "N/A"
        val formattedCheckOutDate = reservation.checkOutDate?.let { dateFormat.format(it) } ?: "N/A"

        val formattedStartTime = convertTo12HourFormat(reservation.startTime)
        val formattedEndTime = convertTo12HourFormat(reservation.endTime)

        resortNameTextView.text = reservation.resortName
        packageNameTextView.text = "Package: ${reservation.packageName}"
        checkInTextView.text = "Check-in: $formattedCheckInDate"
        checkOutTextView.text = "Check-out: $formattedCheckOutDate"
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        // Handle "View" button click
        viewButton.setOnClickListener {
            val intent = Intent(context, ReservationCustomerDetails::class.java)
            intent.putExtra("reservation", reservation) // ✅ Pass the whole Parcelable object
            context.startActivity(intent)
        }
        return view
    }

    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty() || time == "no time") return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        val hour = parts[0].toIntOrNull() ?: return "Invalid Time"
        val minute = parts[1].toIntOrNull() ?: 0
        val amPm = if (hour >= 12) "PM" else "AM"

        val formattedHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }

        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }
}
