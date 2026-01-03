package com.example.usermanagementapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class UserAdapter(
    private val users: List<UserResponse>,
    private val onBlockClick: (UserResponse) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.txtName)
        val tvEmail: TextView = view.findViewById(R.id.txtEmail)
        val tvStatus: TextView = view.findViewById(R.id.txtStatus)
        val btnBlock: Button = view.findViewById(R.id.btnBlock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = users[position]

        holder.tvName.text = user.fullName
        holder.tvEmail.text = user.email

        if (!user.isActive) {
            holder.tvStatus.text = "Статус: Заблокирован"
            holder.tvStatus.setTextColor(android.graphics.Color.RED)
            holder.btnBlock.text = "Заблокирован"
            holder.btnBlock.isEnabled = false
            holder.btnBlock.alpha = 0.5f
        } else {
            holder.tvStatus.text = "Статус: Активен"
            holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
            holder.btnBlock.text = "Блок"
            holder.btnBlock.isEnabled = true
            holder.btnBlock.alpha = 1.0f

            holder.btnBlock.setOnClickListener {
                onBlockClick(user)
            }
        }
    }

    override fun getItemCount(): Int = users.size
}