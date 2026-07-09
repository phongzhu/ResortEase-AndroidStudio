package com.example.resortease


import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Switch
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class UserAdapter(
    private val context: Context,
    private val userList: List<User>,
    private val onStatusChange: (User, String) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {


    inner class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emailTextView: TextView = itemView.findViewById(R.id.emailTextView)
        val roleTextView: TextView = itemView.findViewById(R.id.roleTextView)
        val statusSwitch: Switch = itemView.findViewById(R.id.statusSwitch)
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val itemView = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(itemView)
    }


    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]


        holder.emailTextView.text = user.email
        holder.roleTextView.text = user.role
        holder.statusSwitch.isChecked = user.isActive == "active"  // Set switch based on status


        // Remove previous listener to prevent unwanted behavior
        holder.statusSwitch.setOnCheckedChangeListener(null)


        // Set up the listener for status change
        holder.statusSwitch.setOnCheckedChangeListener { _, isChecked ->
            val newStatus = if (isChecked) "active" else "inactive"
            onStatusChange(user, newStatus)
        }
    }


    override fun getItemCount(): Int = userList.size
}
