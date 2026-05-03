package com.example.splitsmart

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FriendsListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: UserDatabaseHelper
    private lateinit var friendList: MutableList<FriendModel>
    private lateinit var adapter: FriendAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_friends_list)

        recyclerView = findViewById(R.id.recycler_friends)
        dbHelper = UserDatabaseHelper(this)

        // 👉 Add new contact button
        val addNewContact = findViewById<LinearLayout>(R.id.add_new_contact)
        addNewContact.setOnClickListener {
            startActivity(Intent(this, AddFriendActivity::class.java))
        }

        // 👉 Back arrow
        findViewById<ImageView>(R.id.back_arrow).setOnClickListener {
            finish()
        }

        // Load friends first time
        friendList = dbHelper.getAllFriends().toMutableList()

        val avatars = listOf(
            R.drawable.f1,
            R.drawable.f2,
            R.drawable.f3,
            R.drawable.f4
        )

        // ⭐ Setup adapter
        adapter = FriendAdapter(friendList, avatars) { selectedFriend ->

            val returnIntent = Intent()
            returnIntent.putExtra("friend_id", selectedFriend.id)
            returnIntent.putExtra("friend_name", selectedFriend.name)
            returnIntent.putExtra("friend_email", selectedFriend.email)
            returnIntent.putExtra("friend_phone", selectedFriend.phone)

            setResult(Activity.RESULT_OK, returnIntent)
            finish()
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    // ⭐ Refresh list when returning to this screen
    override fun onResume() {
        super.onResume()
        refreshFriends()
    }

    private fun refreshFriends() {
        val updatedList = dbHelper.getAllFriends()

        friendList.clear()
        friendList.addAll(updatedList)

        adapter.notifyDataSetChanged()
    }
}
