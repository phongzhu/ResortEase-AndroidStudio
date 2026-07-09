package com.example.resortease

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class bookPage : AppCompatActivity() {
    private val db = FirebaseFirestore.getInstance()
    private lateinit var timeAvailabilityTextView: TextView
    private var startTime: String? = null
    private var endTime: String? = null

    // Declare views to display the package details
    private lateinit var ResortName: TextView
    private lateinit var packageNameTextView: TextView
    private lateinit var descriptionTextView: TextView
    private lateinit var houseTypeTextView: TextView
    private lateinit var maxOccupancyTextView: TextView
    private lateinit var pricePerNightTextView: TextView
    private lateinit var amenitiesTextView: TextView
    private lateinit var recreationalFacilitiesTextView: TextView
    private lateinit var bedTypesTextView: TextView
    private lateinit var backButton: ImageView

    // Declare buttons and TextView for DatePickers and Total Price
    private lateinit var checkInButton: Button
    private lateinit var checkOutButton: Button
    private lateinit var totalPriceTextView: TextView
    private lateinit var bookButton: Button

    // Variables for price and date calculation
    private var pricePerNight: Double = 0.0
    private var checkInDate: Calendar? = null
    private var checkOutDate: Calendar? = null
    private var totalPrice: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_book_page)
        enableEdgeToEdge()
        // Initialize views
        ResortName = findViewById(R.id.ResortName)
        packageNameTextView = findViewById(R.id.packageName)
        descriptionTextView = findViewById(R.id.description)
        houseTypeTextView = findViewById(R.id.houseType)
        maxOccupancyTextView = findViewById(R.id.maxOccupancy)
        pricePerNightTextView = findViewById(R.id.pricePerNight)
        amenitiesTextView = findViewById(R.id.amenities)
        recreationalFacilitiesTextView = findViewById(R.id.recreationalFacilities)
        bedTypesTextView = findViewById(R.id.bedTypes)
        backButton = findViewById(R.id.backbutton)

        // Initialize date and price buttons
        checkInButton = findViewById(R.id.checkInButton)
        checkOutButton = findViewById(R.id.checkOutButton)
        totalPriceTextView = findViewById(R.id.totalPrice)
        bookButton = findViewById(R.id.bookButton)

        timeAvailabilityTextView = findViewById(R.id.timeDisplay)

        // Get the passed data from the Intent
        val resortName = intent.getStringExtra("resortName") ?: "Unknown Resort"
        val packageName = intent.getStringExtra("packageName") ?: "Unknown Package"
        val description = intent.getStringExtra("description") ?: "No Description"
        val houseType = intent.getStringExtra("houseType") ?: "Unknown"
        val maxOccupancy = intent.getIntExtra("maxOccupancy", 0)
        pricePerNight = intent.getDoubleExtra("pricePerNight", 0.0)
        val amenities = intent.getStringExtra("amenities") ?: "No Amenities"
        val recreationalFacilities = intent.getStringExtra("recreationalFacilities") ?: "No Facilities"
        val bedTypes = intent.getStringExtra("bedTypes") ?: "No Bed Types"
        val resortUid = intent.getStringExtra("ownerUid") ?: ""
        startTime = intent.getStringExtra("startTime") ?: "Not Set"
        endTime = intent.getStringExtra("endTime") ?: "Not Set"

        // Convert start and end time to 12-hour format
        val formattedStartTime = convertTo12HourFormat(startTime)
        val formattedEndTime = convertTo12HourFormat(endTime)

        // Log the resortUid to check if it's fetched correctly
        Log.d("bookPage", "Fetched resortUid: $resortUid")

        // Display resort name and other package details
        ResortName.text = "Resort Name: $resortName"
        packageNameTextView.text = "Package Name: $packageName"
        descriptionTextView.text = "Description: $description"
        houseTypeTextView.text = "House Type: $houseType"
        maxOccupancyTextView.text = "Max Occupancy: $maxOccupancy"
        pricePerNightTextView.text = "Price of Package: $pricePerNight"
        timeAvailabilityTextView.text = "Time Availability: $formattedStartTime - $formattedEndTime"

        // Formatting amenities, recreational facilities, and bed types
        amenitiesTextView.text = "Amenities:\n✓- ${amenities.split(",").joinToString(separator = "\n✓- ")}"
        recreationalFacilitiesTextView.text = "Recreational Facilities:\n✓- ${recreationalFacilities.split(",").joinToString(separator = "\n✓- ")}"
        bedTypesTextView.text = "Bed Types:\n✓- ${bedTypes.split(",").joinToString(separator = "\n✓- ")}"


        backButton.setOnClickListener {
            val intent = Intent(this, searchActivity::class.java)
            startActivity(intent)
        }

        // Check-in Date Button functionality
        checkInButton.setOnClickListener {
            showDatePickerDialog { year, month, dayOfMonth ->
                checkInDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }

                // Validate check-in date: cannot be in the past
                if (checkInDate!!.before(Calendar.getInstance())) {
                    Toast.makeText(this, "Check-in date cannot be in the past.", Toast.LENGTH_SHORT).show()
                    return@showDatePickerDialog
                }

                checkInButton.text = "Check-in Date: ${checkInDate?.get(Calendar.DAY_OF_MONTH)} / ${checkInDate?.get(Calendar.MONTH)!! + 1} / ${checkInDate?.get(Calendar.YEAR)}"
                updateTotalPrice()
            }
        }

        // Check-out Date Button functionality
        checkOutButton.setOnClickListener {
            showDatePickerDialog { year, month, dayOfMonth ->
                checkOutDate = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }

                // Validate check-out date: cannot be before check-in date
                if (checkOutDate!!.before(checkInDate)) {
                    Toast.makeText(this, "Check-out date must be after the check-in date.", Toast.LENGTH_SHORT).show()
                    return@showDatePickerDialog
                }

                checkOutButton.text = "Check-out Date: ${checkOutDate?.get(Calendar.DAY_OF_MONTH)} / ${checkOutDate?.get(Calendar.MONTH)!! + 1} / ${checkOutDate?.get(Calendar.YEAR)}"
                updateTotalPrice()
            }
        }

        // Book Now Button functionality
        bookButton.setOnClickListener {
            // Validate if check-out date is after check-in date
            if (checkInDate != null && checkOutDate != null) {

                // Validate if check-out date is after check-in date
                if (checkOutDate!!.after(checkInDate)) {

                    // Check if dates are available
                    val resortUid = intent.getStringExtra("ownerUid") ?: ""
                    checkDateAvailability(resortUid, checkInDate!!) { isAvailable, _ ->

                        // If dates are not available
                        if (!isAvailable) {
                            Toast.makeText(this, "The selected dates are unavailable. Please choose different dates.", Toast.LENGTH_SHORT).show()
                            return@checkDateAvailability
                        }

                        // Validate if it's an overnight stay (check if checkout date is equal to checking date)
                        if (!validateOvernightStay(startTime, endTime, checkInDate?.time, checkOutDate?.time)) {
                            Toast.makeText(this, "Check-out date cannot be before check-in date for overnight stay.", Toast.LENGTH_SHORT).show()
                            return@checkDateAvailability
                        }

                        // Proceed to booking if all validations passed
                        val total = updateTotalPrice()
                        val intent = Intent(this, PaymentPage::class.java)
                        intent.putExtra("userID", "USER_ID")
                        intent.putExtra("packageName", packageName)
                        intent.putExtra("resortName", resortName)
                        intent.putExtra("pricePerNight", pricePerNight)
                        intent.putExtra("checkInDate", checkInDate?.timeInMillis)
                        intent.putExtra("checkOutDate", checkOutDate?.timeInMillis)
                        intent.putExtra("ownerUid", resortUid)
                        intent.putExtra("startTime", startTime)
                        intent.putExtra("endTime", endTime)
                        startActivity(intent)

                    }

                } else {
                    // If the dates are invalid, show an error
                    Toast.makeText(this, "Check-out date must be after check-in date.", Toast.LENGTH_SHORT).show()
                }
            } else {
                // If the dates are not selected
                Toast.makeText(this, "Please select both check-in and check-out dates.", Toast.LENGTH_SHORT).show()
            }
        }

    }

    // Start and End time to 12-hour format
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

    // Method to show DatePickerDialog with a restriction for past dates
    private fun showDatePickerDialog(onDateSet: (Int, Int, Int) -> Unit) {
        val calendar = Calendar.getInstance()
        val today = calendar.timeInMillis
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                onDateSet(year, month, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Disable past dates
        datePickerDialog.datePicker.minDate = today

        val resortUid = intent.getStringExtra("ownerUid") ?: ""

        // Check if dates are available
        checkDateAvailability(resortUid, calendar) { isAvailable, reservedDates ->
            // Format the selected date to compare it with reserved dates
            val selectedDate = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}-${calendar.get(Calendar.DAY_OF_MONTH)}"

            if (!isAvailable || reservedDates.contains(selectedDate)) {
                // Show a confirmation dialog if the date is unavailable
                val builder = AlertDialog.Builder(this)
                builder.setMessage("The selected dates are unavailable. Would you like to choose different dates?")
                    .setCancelable(false)
                    .setPositiveButton("OK") { _, _ ->
                        Toast.makeText(this, "Please select a different date.", Toast.LENGTH_SHORT).show()
                    }
                val alert = builder.create()
                alert.show()
            } else {
                // If the date is available, show the DatePicker dialog
                datePickerDialog.show()
            }
        }
    }

    // Updated checkDateAvailability method
    private fun checkDateAvailability(resortUid: String, calendar: Calendar, callback: (Boolean, List<String>) -> Unit) {
        val reservedDates = mutableListOf<String>()

        // Fetch reservations from Firestore for the resort
        db.collection("reservations")
            .whereEqualTo("ownerUid", resortUid)
            .whereEqualTo("status", "Reserved")
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val checkInDate = document.get("checkInDate") as? String
                    val checkOutDate = document.get("checkOutDate") as? String

                    // Ensure check-in and check-out dates are not null
                    if (checkInDate != null && checkOutDate != null) {
                        reservedDates.add(checkInDate)
                    }
                }
                Log.d("ReservedDatessssss", "Fetched reserved dates: $reservedDates")

                // Convert Calendar to Date and format it to compare with reserved dates
                val selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
                val isAvailable = !reservedDates.contains(selectedDate)

                // Return the availability status and reservedDates to the callback
                callback(isAvailable, reservedDates)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching data: ${e.message}", Toast.LENGTH_SHORT).show()
                callback(true, emptyList())  // Assume available if an error occurs
            }
    }


    // Update total price
    private fun updateTotalPrice(): Double {
        if (checkInDate != null && checkOutDate != null) {
            val sameDayBooking = checkInDate!!.get(Calendar.DAY_OF_YEAR) == checkOutDate!!.get(Calendar.DAY_OF_YEAR)

            val total = if (sameDayBooking) {
                pricePerNight
            } else {
                val diffInMillis = checkOutDate!!.timeInMillis - checkInDate!!.timeInMillis
                val daysBooked = (diffInMillis / (1000 * 60 * 60 * 24)).toInt() + 1
                daysBooked * pricePerNight
            }

            totalPriceTextView.text = "Total Price: %.2f PHP".format(total)
            return total
        }
        return 0.0
    }
    private fun validateOvernightStay(startTime: String?, endTime: String?, checkInDate: Date?, checkOutDate: Date?): Boolean {
        // Ensure startTime, endTime, checkInDate, and checkOutDate are not null or empty
        if (!startTime.isNullOrEmpty() && !endTime.isNullOrEmpty() && checkInDate != null && checkOutDate != null) {

            // Convert the startTime and endTime to Calendar objects for comparison
            val startParts = startTime.split(":")
            val endParts = endTime.split(":")

            val startHour = startParts[0].toInt()
            val startMinute = startParts[1].toInt()
            val endHour = endParts[0].toInt()
            val endMinute = endParts[1].toInt()

            val checkInCalendar = Calendar.getInstance()
            val checkOutCalendar = Calendar.getInstance()

            // Set check-in and check-out times from the provided Date objects
            checkInCalendar.time = checkInDate
            checkOutCalendar.time = checkOutDate

            // Set the time for check-in and check-out calendars using the parsed startTime and endTime
            checkInCalendar.set(Calendar.HOUR_OF_DAY, startHour)
            checkInCalendar.set(Calendar.MINUTE, startMinute)
            checkOutCalendar.set(Calendar.HOUR_OF_DAY, endHour)
            checkOutCalendar.set(Calendar.MINUTE, endMinute)

            if (checkInCalendar.get(Calendar.DAY_OF_YEAR) != checkOutCalendar.get(Calendar.DAY_OF_YEAR)) {
                return true
            } else if (checkOutCalendar.before(checkInCalendar)) {
                return false
            } else {
                return true
            }
        }
        return false
    }
}
