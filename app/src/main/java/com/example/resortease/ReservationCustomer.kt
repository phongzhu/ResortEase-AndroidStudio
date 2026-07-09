package com.example.resortease

import android.os.Parcel
import android.os.Parcelable
import java.util.Date


data class ReservationCustomer(
    val id: String,
    val name: String,
    val resortName: String,
    val contactNumber: String,
    val checkInDate: Date?,
    val checkOutDate: Date?,
    val packageName: String,
    val totalPrice: Double,
    val paymentMode: String,
    val referenceNumber: String,
    val status: String,
    val startTime: String?,
    val endTime: String?
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readSerializable() as? Date,
        parcel.readSerializable() as? Date,
        parcel.readString() ?: "",
        parcel.readDouble(),
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: ""
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(name)
        parcel.writeString(resortName)
        parcel.writeString(contactNumber)
        parcel.writeSerializable(checkInDate)
        parcel.writeSerializable(checkOutDate)
        parcel.writeString(packageName)
        parcel.writeDouble(totalPrice)
        parcel.writeString(paymentMode)
        parcel.writeString(referenceNumber)
        parcel.writeString(status)
        parcel.writeString(startTime)
        parcel.writeString(endTime)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<ReservationCustomer> {
        override fun createFromParcel(parcel: Parcel): ReservationCustomer {
            return ReservationCustomer(parcel)
        }

        override fun newArray(size: Int): Array<ReservationCustomer?> {
            return arrayOfNulls(size)
        }
    }
}
