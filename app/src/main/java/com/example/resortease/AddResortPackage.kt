package com.example.resortease

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class AddResortPackage : AppCompatActivity() {
    private lateinit var packageName: EditText
    private lateinit var description: EditText
    private lateinit var pricePerNight: EditText
    private lateinit var maxOccupancy: EditText
    private lateinit var houseTypeSpinner: Spinner
    private lateinit var bedTypeSpinner: Spinner
    private lateinit var addMoreBedButton: Button
    private lateinit var bedContainer: LinearLayout
    private lateinit var addPackageButton: Button
    private lateinit var setTimeButton: Button
    private lateinit var timeDisplay: TextView
    private lateinit var bedCountText: TextView
    private lateinit var backButton: ImageView

    private lateinit var amenitiesCheckboxes: List<CheckBox>
    private lateinit var recreationCheckboxes: List<CheckBox>

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var bedCount = 0
    private val bedsList = mutableListOf<String>()

    private var startTime: String? = null
    private var endTime: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_resort_package)
        enableEdgeToEdge()

        packageName = findViewById(R.id.PackageName)
        description = findViewById(R.id.Description)
        pricePerNight = findViewById(R.id.PricePerNight)
        maxOccupancy = findViewById(R.id.maxOccupancy)
        houseTypeSpinner = findViewById(R.id.houseTypeSpinner)
        bedTypeSpinner = findViewById(R.id.bedTypeSpinner)
        addMoreBedButton = findViewById(R.id.addMoreBedButton)
        bedContainer = findViewById(R.id.bedContainer)
        addPackageButton = findViewById(R.id.addPackageButton)
        setTimeButton = findViewById(R.id.setTime)
        timeDisplay = findViewById(R.id.timeDisplay) // Displays the selected time
        bedCountText = findViewById(R.id.bedCountText)
        backButton = findViewById(R.id.backbutton)

        // Initialize checkboxes for amenities
        amenitiesCheckboxes = listOf(
            findViewById(R.id.airConditionedRooms),
            findViewById(R.id.privateBalcony),
            findViewById(R.id.miniFridge),
            findViewById(R.id.smartTV),
            findViewById(R.id.grilling),
            findViewById(R.id.wifi),
            findViewById(R.id.coffeeMaker),
            findViewById(R.id.roomService),
            findViewById(R.id.parking),
            findViewById(R.id.petFriendly)
        )

        // Initialize checkboxes for recreational facilities
        recreationCheckboxes = listOf(
            findViewById(R.id.jacuzziHotTub),
            findViewById(R.id.gameRoom),
            findViewById(R.id.fitnessCenter),
            findViewById(R.id.karaokeRoom),
            findViewById(R.id.indoorPool),
            findViewById(R.id.outdoorActivities)
        )

        // Set the listener for the back button
        backButton.setOnClickListener {
            val intent = Intent(this, manageResortOwner::class.java)
            startActivity(intent)
        }

        // Add more bed functionality
        addMoreBedButton.setOnClickListener { addBed() }

        // Set listener for setting time availability
        setTimeButton.setOnClickListener { showTimePickerDialog() }

        // Set listener for add package button
        addPackageButton.setOnClickListener { savePackageToFirestore() }
    }

    private fun addBed() {
        val bedLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val bedType = TextView(this).apply {
            text = bedTypeSpinner.selectedItem.toString()
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val removeButton = Button(this).apply {
            text = "Remove"
            setOnClickListener {
                bedContainer.removeView(bedLayout)
                bedCount--
                bedsList.remove(bedType.text.toString())
                updateBedCount()
            }
        }

        bedLayout.addView(bedType)
        bedLayout.addView(removeButton)
        bedContainer.addView(bedLayout)

        // Add bed type to the list
        bedsList.add(bedType.text.toString())

        bedCount++
        updateBedCount()
    }

    private fun updateBedCount() {
        bedCountText.text = "Total Beds: $bedCount"
    }

    private fun showTimePickerDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Set Time Availability")
        builder.setMessage("Please select the start time and end time for the package.")

        builder.setPositiveButton("Set Time") { _, _ ->
            pickTime(true)
        }

        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun pickTime(isStartTime: Boolean) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            val formattedTime = String.format("%02d:%02d", selectedHour, selectedMinute)

            if (isStartTime) {
                startTime = formattedTime
                pickTime(false)
            } else {
                endTime = formattedTime
                updateTimeDisplay()
            }
        }, hour, minute, true)

        timePickerDialog.show()
    }

    private fun updateTimeDisplay() {
        val formattedStartTime = convertTo12HourFormat(startTime)
        val formattedEndTime = convertTo12HourFormat(endTime)

        timeDisplay.text = "Time Availability: $formattedStartTime - $formattedEndTime"
    }

    private fun convertTo12HourFormat(time: String?): String {
        if (time.isNullOrEmpty()) return ""

        val parts = time.split(":")
        if (parts.size < 2) return ""

        val hour = parts[0].toInt()
        val minute = parts[1].toInt()
        val amPm = if (hour >= 12) "PM" else "AM"

        val formattedHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }

        return String.format("%02d:%02d %s", formattedHour, minute, amPm)
    }


    private fun savePackageToFirestore() {
        val userId = auth.currentUser?.uid ?: return

        // Ensure the time availability is set before saving
        if (startTime == null || endTime == null) {
            Toast.makeText(this, "Please set time availability!", Toast.LENGTH_SHORT).show()
            return
        }

        if (packageName.text.isNullOrEmpty()) {
            Toast.makeText(this, "Package name cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.text.isNullOrEmpty()) {
            Toast.makeText(this, "Description cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        if (pricePerNight.text.isNullOrEmpty()) {
            Toast.makeText(this, "Price per night cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        val price = pricePerNight.text.toString().toDoubleOrNull()
        if (price == null) {
            Toast.makeText(this, "Please enter a valid price!", Toast.LENGTH_SHORT).show()
            return
        }


        if (maxOccupancy.text.isNullOrEmpty()) {
            Toast.makeText(this, "Maximum occupancy cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        // Ensure the time availability is set before saving
        if (startTime == null || endTime == null) {
            Toast.makeText(this, "Please set time availability!", Toast.LENGTH_SHORT).show()
            return
        }

        // Ensure at least one bed type is added
        if (bedsList.isEmpty()) {
            Toast.makeText(this, "Please add at least one bed type!", Toast.LENGTH_SHORT).show()
            return
        }
        // Ensure at least 3 amenities or recreational facilities are selected
        val selectedAmenities = amenitiesCheckboxes.filter { it.isChecked }.size
        val selectedRecreations = recreationCheckboxes.filter { it.isChecked }.size

        if (selectedAmenities + selectedRecreations < 3) {
            Toast.makeText(this, "Please select at least 3 amenities or recreational facilities!", Toast.LENGTH_SHORT).show()
            return
        }

        // Collect data for Firestore
        val packageData = hashMapOf(
            "ownerUid" to userId,
            "packageName" to packageName.text.toString(),
            "description" to description.text.toString(),
            "pricePerNight" to pricePerNight.text.toString().toDoubleOrNull(),
            "maxOccupancy" to maxOccupancy.text.toString().toIntOrNull(),
            "houseType" to houseTypeSpinner.selectedItem.toString(),
            "bedTypes" to bedsList,
            "amenitiesIncluded" to amenitiesCheckboxes.filter { it.isChecked }
                .map { it.text.toString() },
            "recreationalFacilities" to recreationCheckboxes.filter { it.isChecked }
                .map { it.text.toString() },
            "startTime" to startTime,
            "endTime" to endTime,
            "status" to "active"
        )

        // Add package data to Firestore
        db.collection("resortPackages").add(packageData)
            .addOnSuccessListener {
                Toast.makeText(this, "Package Added Successfully", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, manageResortOwner::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
