package com.university.universitynewsapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.university.universitynewsapp.R
import com.university.universitynewsapp.model.User
import com.university.universitynewsapp.ui.UserProfileActivity
import android.widget.ImageView
import com.bumptech.glide.Glide

class UserAdapter(private val userList: List<User>) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_user,
                parent,
                false
            )

        return UserViewHolder(view)
    }

    override fun getItemCount(): Int {
        return userList.size
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {

        val user = userList[position]

        holder.itemView.findViewById<TextView>(R.id.tvName).text = user.name
        holder.itemView.findViewById<TextView>(R.id.tvUsername).text = "@${user.username}"
        holder.itemView.findViewById<TextView>(R.id.tvEmail).text = user.email

        // Avatar initials
        val imageView = holder.itemView.findViewById<ImageView>(R.id.imgAvatar)
        val avatarUrl = "https://ui-avatars.com/api/?name=${user.name}"

        Glide.with(holder.itemView.context).load(avatarUrl).into(imageView)

        // Click
        holder.itemView.setOnClickListener {

            val intent = Intent(holder.itemView.context, UserProfileActivity::class.java)
            intent.putExtra("userId", user.id)
            holder.itemView.context.startActivity(intent)
        }
    }
}