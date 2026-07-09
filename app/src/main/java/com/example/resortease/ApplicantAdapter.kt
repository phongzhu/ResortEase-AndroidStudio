package com.example.resortease

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class ApplicantAdapter(context: Context, private val applicants: List<Applicant>) :
    ArrayAdapter<Applicant>(context, R.layout.list_item_applicant, applicants) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.list_item_applicant, parent, false)

        val resortNameTextView: TextView = view.findViewById(R.id.resortName)
        val barangayTextView: TextView = view.findViewById(R.id.barangay)
        val addressTextView: TextView = view.findViewById(R.id.addressDetails)

        val applicant = getItem(position)

        resortNameTextView.text = applicant?.resortName
        barangayTextView.text = applicant?.barangay
        addressTextView.text = applicant?.addressDetails

        return view
    }
}

