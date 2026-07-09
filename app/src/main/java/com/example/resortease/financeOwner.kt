package com.example.resortease

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class financeOwner : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var startDateEditText: EditText
    private lateinit var endDateEditText: EditText
    private lateinit var fetchRevenueButton: Button
    private lateinit var totalRevenueTextView: TextView
    private lateinit var spinner: Spinner
    private lateinit var reservationTable: TableLayout
    private lateinit var currentUserUid: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_finance_owner)
        enableEdgeToEdge()

        // Initialize views
        startDateEditText = findViewById(R.id.startDate)
        endDateEditText = findViewById(R.id.endDate)
        fetchRevenueButton = findViewById(R.id.fetchRevenueButton)
        totalRevenueTextView = findViewById(R.id.totalRevenue)
        spinner = findViewById(R.id.report)
        reservationTable = findViewById(R.id.reservationTable)

        // Get the current authenticated user UID
        currentUserUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        setupStartDatePicker()
        setupSpinner()

        fetchRevenueButton.setOnClickListener {
            val startDate = startDateEditText.text.toString()
            val endDate = endDateEditText.text.toString()

            if (startDate.isNotEmpty() && endDate.isNotEmpty()) {
                fetchRevenueData(startDate, endDate)
            } else {
                Toast.makeText(this, "Please select both start and end dates.", Toast.LENGTH_SHORT).show()
            }
        }

        setupBottomNavigation()
    }

    private fun setupStartDatePicker() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        // Start Date Picker
        startDateEditText.setOnClickListener {
            val startDatePicker = DatePickerDialog(this,
                { _, year, monthOfYear, dayOfMonth ->
                    calendar.set(year, monthOfYear, dayOfMonth)
                    startDateEditText.setText(dateFormat.format(calendar.time))
                    endDateEditText.isEnabled = true
                    endDateEditText.text.clear()
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            startDatePicker.show()
        }
    }

    private fun setupSpinner() {
        // Set up the spinner to allow the user to select a report type
        val reportOptions = resources.getStringArray(R.array.report)
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, reportOptions)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = spinnerAdapter

        // Handle selection of report type
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parentView: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedReport = parentView?.getItemAtPosition(position).toString()
                Log.d("SelectedReport", "Selected Report: $selectedReport")

                // If Custom is selected, user will manually enter End Date
                if (selectedReport == "Custom") {
                    endDateEditText.isEnabled = true
                    endDateEditText.text.clear()
                    // Open the DatePickerDialog for Custom report selection
                    endDateEditText.setOnClickListener {
                        openDatePickerDialogForCustom()
                    }
                } else {
                    // Calculate End Date based on the selected report
                    calculateEndDate(selectedReport)
                }
            }

            override fun onNothingSelected(parentView: AdapterView<*>?) {
                // if none is selected
            }
        }
    }

    private fun openDatePickerDialogForCustom() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())

        // Open the DatePickerDialog
        val datePickerDialog = DatePickerDialog(this, { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            endDateEditText.setText(dateFormat.format(calendar.time))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

        datePickerDialog.show()
    }


    private fun calculateEndDate(reportType: String) {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val startDate = startDateEditText.text.toString()

        if (startDate.isEmpty()) {
            // Notify user to select start date first
            Toast.makeText(this, "Please select a Start Date", Toast.LENGTH_SHORT).show()
            return
        }

        val startDateObj = dateFormat.parse(startDate)
        if (startDateObj != null) {
            calendar.time = startDateObj
            when (reportType) {
                "    " -> {
                    return
                }

                "Daily" -> {
                    calendar.add(Calendar.DAY_OF_YEAR, 0)
                }

                "Weekly" -> {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
                "Monthly" -> {
                    calendar.add(Calendar.MONTH, 1)
                }
                "Yearly" -> {
                    calendar.add(Calendar.YEAR, 1)
                }
                "Custom" -> {
                    endDateEditText.isEnabled = true
                    return
                }
            }
            // Update End Date with the modified calendar time
            endDateEditText.setText(dateFormat.format(calendar.time))
            endDateEditText.isEnabled = false
        } else {
            Toast.makeText(this, "Invalid Start Date format", Toast.LENGTH_SHORT).show()
        }
    }





    private fun fetchRevenueData(startDate: String, endDate: String) {
        // Convert the selected start and end date to Date objects
        val dateFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val start = dateFormat.parse(startDate) ?: return
        val end = dateFormat.parse(endDate) ?: return

        db.collection("reservations")
            .whereEqualTo("ownerUid", currentUserUid)
            .get()
            .addOnSuccessListener { documents ->
                var totalRevenue = 0.0
                reservationTable.removeViews(1, reservationTable.childCount - 1)  // Remove only dynamic rows, keep the header row

                // Add rows dynamically
                for (document in documents) {
                    // Extract customer details and package
                    val customerName = document.getString("Name") ?: "Unknown Name"
                    val packageName = document.getString("packageName") ?: "Unknown Package"
                    val totalPrice = document.getDouble("totalPrice") ?: 0.0

                    // Add row to the table
                    val tableRow = TableRow(this)

                    // TextViews for customerName, packageName, and totalPrice
                    val customerNameTextView = TextView(this)
                    customerNameTextView.text = customerName
                    customerNameTextView.textSize = 10f // Same size as header
                    customerNameTextView.setPadding(14, 16, 16, 16)

                    val packageNameTextView = TextView(this)
                    packageNameTextView.text = packageName
                    packageNameTextView.textSize = 10f
                    packageNameTextView.setPadding(16, 16, 16, 16)

                    val totalPriceTextView = TextView(this)
                    totalPriceTextView.text = "$totalPrice Php"
                    totalPriceTextView.textSize = 10f
                    totalPriceTextView.setPadding(1, 16, 16, 16)

                    // Add TextViews to the row
                    tableRow.addView(customerNameTextView)
                    tableRow.addView(packageNameTextView)
                    tableRow.addView(totalPriceTextView)

                    reservationTable.addView(tableRow)
                    totalRevenue += totalPrice
                }
                // Update the total revenue in the UI
                totalRevenueTextView.text = "$totalRevenue Php"
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }


    private fun setupBottomNavigation() {
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.selectedItemId = R.id.nav_manage_finances

        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_homeowner -> {
                    startActivity(Intent(this, homeResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_resort -> {
                    startActivity(Intent(this, manageResortOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
                R.id.nav_manage_finances -> return@setOnItemSelectedListener true
                R.id.nav_accountowner -> {
                    startActivity(Intent(this, accountSettingOwner::class.java))
                    overridePendingTransition(0, 0)
                    finish()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }

}
