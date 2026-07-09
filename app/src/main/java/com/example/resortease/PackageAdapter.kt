package com.example.resortease

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Switch
import android.widget.TextView
import com.google.firebase.firestore.FirebaseFirestore

// Custom PackageAdapter class
class PackageAdapter(context: Context, private val packages: MutableList<Package>) :
    ArrayAdapter<Package>(context, R.layout.list_item_package, packages) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_package, parent, false)

        val packageNameTextView: TextView = view.findViewById(R.id.packageName)
        val priceTextView: TextView = view.findViewById(R.id.price)
        val descriptionTextView: TextView = view.findViewById(R.id.description)
        val paxTextView: TextView = view.findViewById(R.id.pax)
        val timeAvailabilityTextView: TextView = view.findViewById(R.id.timeDisplay) // Added for Time Availability
        val statusSwitch: Switch = view.findViewById(R.id.switch1)

        val resortPackage = getItem(position) ?: return view

        packageNameTextView.text = resortPackage.packageName
        priceTextView.text = "Price per Night: ${resortPackage.pricePerNight?.let { "$it PHP" } ?: "N/A"}"
        descriptionTextView.text = resortPackage.description
        paxTextView.text = "Max Occupancy: ${resortPackage.maxOccupancy ?: "N/A"}"

        // Convert start and end time to 12-hour format
        val formattedStartTime = convertTo12HourFormat(resortPackage.startTime)
        val formattedEndTime = convertTo12HourFormat(resortPackage.endTime)

        // Display Time Availability
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        // ✅ REMOVE old switch listener before setting checked state
        statusSwitch.setOnCheckedChangeListener(null)
        statusSwitch.isChecked = resortPackage.status == "active"

        // ✅ Add switch listener AFTER setting checked state
        statusSwitch.setOnCheckedChangeListener { _, isChecked ->
            val newStatus = if (isChecked) "active" else "inactive"
            updatePackageStatus(resortPackage.documentId, newStatus, resortPackage)
        }

        // ✅ ADD THIS CLICK LISTENER FOR NAVIGATION
        view.setOnClickListener {
            Log.d("PackageAdapter", "Clicked on ${resortPackage.packageName}, ID: ${resortPackage.documentId}")

            val intent = Intent(context, PackageDetailsActivity::class.java)
            intent.putExtra("PACKAGE_ID", resortPackage.documentId)
            context.startActivity(intent)
        }

        return view
    }

    // ✅ Efficient Firestore Update (Using documentId instead of packageName)
    private fun updatePackageStatus(documentId: String, newStatus: String, resortPackage: Package) {
        val db = FirebaseFirestore.getInstance()

        db.collection("resortPackages").document(documentId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Log.d("PackageAdapter", "Updated $documentId to $newStatus")
                resortPackage.status = newStatus // ✅ Update local list
                notifyDataSetChanged() // Refresh list
            }
            .addOnFailureListener { e ->
                Log.e("PackageAdapter", "Error updating status: ${e.message}")
            }
    }

    // ✅ Convert time to 12-hour format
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
}
