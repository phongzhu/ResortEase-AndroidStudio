package com.example.resortease

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.BaseAdapter
import android.widget.Button

class ResortPackageAdapter(
    private val context: Context,
    private val resortPackages: List<ResortPackage>,
    private val resortName: String
) : BaseAdapter() {

    override fun getCount(): Int {
        return resortPackages.size
    }

    override fun getItem(position: Int): Any {
        return resortPackages[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_resort_package, parent, false)

        val resortPackage = getItem(position) as ResortPackage

        val packageNameTextView: TextView = view.findViewById(R.id.packageName)
        val descriptionTextView: TextView = view.findViewById(R.id.description)
        val houseTypeTextView: TextView = view.findViewById(R.id.houseType)
        val maxOccupancyTextView: TextView = view.findViewById(R.id.maxOccupancy)
        val pricePerNightTextView: TextView = view.findViewById(R.id.pricePerNight)
        val amenitiesTextView: TextView = view.findViewById(R.id.amenities)
        val recreationalFacilitiesTextView: TextView = view.findViewById(R.id.recreationalFacilities)
        val bedTypesTextView: TextView = view.findViewById(R.id.bedTypes)
        val timeAvailabilityTextView: TextView = view.findViewById(R.id.timeDisplay)
        val bookButton: Button = view.findViewById(R.id.bookButton)

        packageNameTextView.text = "Package Name: ${resortPackage.packageName}"
        descriptionTextView.text = "Description: ${resortPackage.description}"
        houseTypeTextView.text = "House Type: ${resortPackage.houseType}"
        maxOccupancyTextView.text = "Max Occupancy: ${resortPackage.maxOccupancy}"
        pricePerNightTextView.text = "Price Per Night: ${resortPackage.pricePerNight}"

        amenitiesTextView.text = "Amenities:\n✓- ${resortPackage.amenitiesIncluded.joinToString(separator = "\n✓- ")}"
        recreationalFacilitiesTextView.text = "Recreational Facilities:\n✓- ${resortPackage.recreationalFacilities.joinToString(separator = "\n✓- ")}"
        bedTypesTextView.text = "Bed Types:\n✓- ${resortPackage.bedTypes.joinToString(separator = "\n✓- ")}"

        // Convert time to 12-hour format with AM/PM labels
        val formattedStartTime = convertTo12HourFormat(resortPackage.startTime)
        val formattedEndTime = convertTo12HourFormat(resortPackage.endTime)

        // Display Time Availability
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        bookButton.setOnClickListener {
            val intent = Intent(context, bookPage::class.java)
            intent.putExtra("resortName", resortName)
            intent.putExtra("ownerUid", resortPackage.ownerUid)
            intent.putExtra("packageName", resortPackage.packageName)
            intent.putExtra("description", resortPackage.description)
            intent.putExtra("houseType", resortPackage.houseType)
            intent.putExtra("maxOccupancy", resortPackage.maxOccupancy)
            intent.putExtra("pricePerNight", resortPackage.pricePerNight)
            intent.putExtra("amenities", resortPackage.amenitiesIncluded.joinToString())
            intent.putExtra("recreationalFacilities", resortPackage.recreationalFacilities.joinToString())
            intent.putExtra("bedTypes", resortPackage.bedTypes.joinToString())
            intent.putExtra("startTime", resortPackage.startTime)
            intent.putExtra("endTime", resortPackage.endTime)
            context.startActivity(intent)
        }

        return view
    }

    /**
     * Converts a time string from 24-hour format (HH:mm) to 12-hour format with AM/PM labels.
     */
    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty()) return "Not Set"

        val parts = time.split(":")
        if (parts.size < 2) return "Invalid Time"

        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val amPm = if (hour >= 12) "PM" else "AM"

        val formattedHour = when {
            hour == 0 -> 12  // Midnight case
            hour > 12 -> hour - 12
            else -> hour
        }

        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }
}
