package com.example.resortease

import android.os.Parcel
import android.os.Parcelable
import java.util.Date

data class Transaction(
    val id: String,
    val resortName: String,
    val packageName: String,
    val checkInDate: Date?,
    val checkOutDate: Date?,
    val totalPrice: Double,
    val status: String
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readSerializable() as? Date,
        parcel.readSerializable() as? Date,
        parcel.readDouble(),
        parcel.readString() ?: ""
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(resortName)
        parcel.writeString(packageName)
        parcel.writeSerializable(checkInDate)
        parcel.writeSerializable(checkOutDate)
        parcel.writeDouble(totalPrice)
        parcel.writeString(status)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<Transaction> {
        override fun createFromParcel(parcel: Parcel): Transaction {
            return Transaction(parcel)
        }

        override fun newArray(size: Int): Array<Transaction?> {
            return arrayOfNulls(size)
        }
    }
}
