package com.example.splitsmart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FriendAdapter(
    private val friends: List<FriendModel>,
    private val avatars: List<Int>,
    private val onAddClick: (FriendModel) -> Unit   // ⭐ Callback added
) : RecyclerView.Adapter<FriendAdapter.FriendViewHolder>() {

    class FriendViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatar: ImageView = itemView.findViewById(R.id.img_avatar)
        val friendName: TextView = itemView.findViewById(R.id.tvFriendName)
        val friendEmail: TextView = itemView.findViewById(R.id.tvFriendEmail)
        val addButton: Button = itemView.findViewById(R.id.btnAddFriendToExpense)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FriendViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.friend_item, parent, false)
        return FriendViewHolder(view)
    }

    override fun onBindViewHolder(holder: FriendViewHolder, position: Int) {
        val friend = friends[position]

        // Set avatar
        holder.avatar.setImageResource(avatars[position % avatars.size])

        // Set name & email
        holder.friendName.text = friend.name
        holder.friendEmail.text = friend.email

        // ⭐ Click returns friend object
        holder.addButton.setOnClickListener {
            onAddClick(friend)
        }
    }

    override fun getItemCount(): Int = friends.size
}
