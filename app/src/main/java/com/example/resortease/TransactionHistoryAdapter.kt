package com.example.resortease

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class TransactionHistoryAdapter(
    private val context: Context,
    private val transactions: List<Transaction>
) : BaseAdapter() {

    override fun getCount(): Int {
        return transactions.size
    }

    override fun getItem(position: Int): Any {
        return transactions[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.list_item_transaction, parent, false)

        val transaction = getItem(position) as Transaction

        val resortNameTextView: TextView = view.findViewById(R.id.resortName)
        val packageNameTextView: TextView = view.findViewById(R.id.packageName)
        val checkInTextView: TextView = view.findViewById(R.id.checkInDate)
        val checkOutTextView: TextView = view.findViewById(R.id.checkOutDate)
        val priceTextView: TextView = view.findViewById(R.id.price)
        val statusTextView: TextView = view.findViewById(R.id.status)

        val dateFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

        val formattedCheckInDate = transaction.checkInDate?.let { dateFormat.format(it) } ?: "N/A"
        val formattedCheckOutDate = transaction.checkOutDate?.let { dateFormat.format(it) } ?: "N/A"

        resortNameTextView.text = "${transaction.resortName}"
        packageNameTextView.text = "Package: ${transaction.packageName}"
        checkInTextView.text = "Check-in: $formattedCheckInDate"
        checkOutTextView.text = "Check-out: $formattedCheckOutDate"
        priceTextView.text = "Total Price: ${transaction.totalPrice} PHP"
        statusTextView.text = "Status: ${transaction.status}"

        return view
    }
}
