package com.example.resortease


import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import java.util.Calendar


class PackageDetailsActivity : AppCompatActivity() {


    private lateinit var packageNameEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var pricePerNightEditText: EditText
    private lateinit var maxOccupancyEditText: EditText
    private lateinit var houseTypeSpinner: Spinner
    private lateinit var bedTypeSpinner: Spinner
    private lateinit var addMoreBedButton: Button
    private lateinit var bedContainer: LinearLayout
    private lateinit var updateButton: Button
    private lateinit var backButton: ImageView
    private lateinit var bedCountText: TextView


    private lateinit var amenitiesCheckboxes: List<CheckBox>
    private lateinit var recreationCheckboxes: List<CheckBox>
    private lateinit var setTimeButton: Button
    private lateinit var timeDisplay: TextView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val bedsList = mutableListOf<String>()  // List to store bed types
    private var packageId: String? = null
    private var startTime: String? = null
    private var endTime: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_package_details)


        // Initialize views
        packageNameEditText = findViewById(R.id.PackageName)
        descriptionEditText = findViewById(R.id.Description)
        pricePerNightEditText = findViewById(R.id.PricePerNight)
        maxOccupancyEditText = findViewById(R.id.maxOccupancy)
        houseTypeSpinner = findViewById(R.id.houseTypeSpinner)
        bedTypeSpinner = findViewById(R.id.bedTypeSpinner)
        addMoreBedButton = findViewById(R.id.addMoreBedButton)
        bedContainer = findViewById(R.id.bedContainer)
        bedCountText = findViewById(R.id.bedCountText)
        updateButton = findViewById(R.id.updateButton)
        backButton = findViewById(R.id.backbutton)
        setTimeButton = findViewById(R.id.setTime)
        timeDisplay = findViewById(R.id.timeDisplay)

        // Initialize amenities checkboxes
        amenitiesCheckboxes = listOf(
            findViewById(R.id.airConditionedRooms),
            findViewById(R.id.privateBalcony),
            findViewById(R.id.miniFridge),
            findViewById(R.id.grilling),
            findViewById(R.id.smartTV),
            findViewById(R.id.wifi),
            findViewById(R.id.coffeeMaker),
            findViewById(R.id.roomService),
            findViewById(R.id.parking),
            findViewById(R.id.petFriendly)
        )


        // Initialize recreation checkboxes
        recreationCheckboxes = listOf(
            findViewById(R.id.jacuzziHotTub),
            findViewById(R.id.gameRoom),
            findViewById(R.id.fitnessCenter),
            findViewById(R.id.karaokeRoom),
            findViewById(R.id.indoorPool),
            findViewById(R.id.outdoorActivities)
        )


        // Fetch package ID from Intent
        packageId = intent.getStringExtra("PACKAGE_ID")


        // Fetch package details from Firestore
        packageId?.let { fetchPackageDetails(it) }


        // Add bed button functionality
        addMoreBedButton.setOnClickListener { addBed() }


        // Set update button listener
        updateButton.setOnClickListener {
            packageId?.let { updatePackageDetails(it) }
        }


        // Set back button listener
        backButton.setOnClickListener {
            startActivity(Intent(this, manageResortOwner::class.java))
            finish()
        }
        // Set listener for setting time availability
        setTimeButton.setOnClickListener { showTimePickerDialog() }
    }


    private fun fetchPackageDetails(packageId: String) {
        db.collection("resortPackages")
            .document(packageId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    packageNameEditText.setText(document.getString("packageName"))
                    descriptionEditText.setText(document.getString("description"))
                    pricePerNightEditText.setText(document.getDouble("pricePerNight")?.toString())
                    maxOccupancyEditText.setText(document.getLong("maxOccupancy")?.toString())
                    setSpinnerSelection(houseTypeSpinner, document.getString("houseType") ?: "")

                    // Retrieve time
                    startTime = document.getString("startTime")
                    endTime = document.getString("endTime")
                    updateTimeDisplay()

                    // Retrieve lists
                    val bedTypes = document.get("bedTypes") as? List<String> ?: emptyList()
                    val amenitiesIncluded = document.get("amenitiesIncluded") as? List<String> ?: emptyList()
                    val recreationalFacilities = document.get("recreationalFacilities") as? List<String> ?: emptyList()


                    // Set UI elements
                    setBedInfo(bedTypes)
                    setAmenitiesCheckboxes(amenitiesIncluded)
                    setRecreationalFacilities(recreationalFacilities)
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error fetching package", Toast.LENGTH_SHORT).show()
            }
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
    private fun addBed() {
        val bedType = bedTypeSpinner.selectedItem.toString()
        bedsList.add(bedType) // Add new bed
        updateBedDisplay() // Refresh UI
    }


    private fun updateBedDisplay() {
        bedContainer.removeAllViews()


        val bedCountMap = bedsList.groupingBy { it }.eachCount().toMutableMap()


        bedCountMap.forEach { (bed, count) ->
            val bedLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }


            val bedTextView = TextView(this).apply {
                text = "$bed x$count"
                textSize = 14f
            }


            val removeButton = Button(this).apply {
                text = "Remove"
                textSize = 12f
                setOnClickListener {
                    removeSingleBed(bed) // Remove only one occurrence
                }
            }


            bedLayout.addView(bedTextView)
            bedLayout.addView(removeButton)
            bedContainer.addView(bedLayout)
        }


        bedCountText.text = "Total Beds: ${bedsList.size}"
    }


    private fun removeSingleBed(bedType: String) {
        bedsList.remove(bedType) // Remove only one occurrence
        updateBedDisplay() // Refresh UI
    }


    private fun setBedInfo(bedTypes: List<String>) {
        bedsList.clear()
        bedsList.addAll(bedTypes)
        updateBedDisplay()
    }


    private fun setAmenitiesCheckboxes(amenitiesIncluded: List<String>) {
        amenitiesCheckboxes.forEach { it.isChecked = it.text.toString() in amenitiesIncluded }
    }


    private fun setRecreationalFacilities(recreationalFacilities: List<String>) {
        recreationCheckboxes.forEach { it.isChecked = it.text.toString() in recreationalFacilities }
    }


    private fun setSpinnerSelection(spinner: Spinner, value: String) {
        (0 until spinner.adapter.count)
            .firstOrNull { spinner.adapter.getItem(it) == value }
            ?.let { spinner.setSelection(it) }
    }


    private fun updatePackageDetails(packageId: String) {
        if (packageNameEditText.text.isNullOrEmpty()) {
            Toast.makeText(this, "Package name cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        if (descriptionEditText.text.isNullOrEmpty()) {
            Toast.makeText(this, "Description cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        if (pricePerNightEditText.text.isNullOrEmpty()) {
            Toast.makeText(this, "Price per night cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }


        val price = pricePerNightEditText.text.toString().toDoubleOrNull()
        if (price == null) {
            Toast.makeText(this, "Please enter a valid price!", Toast.LENGTH_SHORT).show()
            return
        }

        if (maxOccupancyEditText.text.isNullOrEmpty()) {
            Toast.makeText(this, "Maximum occupancy cannot be empty!", Toast.LENGTH_SHORT).show()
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


        val updatedPackage = mapOf(
            "packageName" to packageNameEditText.text.toString(),
            "description" to descriptionEditText.text.toString(),
            "pricePerNight" to (pricePerNightEditText.text.toString().toDoubleOrNull() ?: 0.0),
            "maxOccupancy" to (maxOccupancyEditText.text.toString().toIntOrNull() ?: 0),
            "houseType" to houseTypeSpinner.selectedItem.toString(),
            "bedTypes" to bedsList.toList(), // Ensure it's a List<String>
            "amenitiesIncluded" to amenitiesCheckboxes.filter { it.isChecked }.map { it.text.toString() },
            "recreationalFacilities" to recreationCheckboxes.filter { it.isChecked }.map { it.text.toString() },
            "packageName" to packageNameEditText.text.toString(),
            "startTime" to startTime,
            "endTime" to endTime
        )


        db.collection("resortPackages")
            .document(packageId)
            .update(updatedPackage)
            .addOnSuccessListener {
                Toast.makeText(this, "Package updated successfully", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, manageResortOwner::class.java))
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
            }
    }
}
