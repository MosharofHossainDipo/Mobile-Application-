package com.university.universitynewsapp.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import androidx.lifecycle.lifecycleScope
import com.university.universitynewsapp.R
import com.university.universitynewsapp.adapter.UserAdapter
import com.university.universitynewsapp.repository.PostRepository
import kotlinx.coroutines.launch
import android.content.Intent
import com.google.android.material.bottomnavigation.BottomNavigationView


class UsersActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var bottomNavigation: BottomNavigationView
    private val repository = PostRepository()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_users)

        // Views
        toolbar = findViewById(R.id.toolbarUsers)
        recyclerView = findViewById(R.id.recyclerViewUsers)
        progressBar = findViewById(R.id.progressBarUsers)
        bottomNavigation = findViewById(R.id.bottomNavigationUsers)

        // Toolbar
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        bottomNavigation.selectedItemId = R.id.nav_users
        bottomNavigation.setOnItemSelectedListener {

            when(it.itemId){
                R.id.nav_posts -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true }
                R.id.nav_users -> {
                    true
                }
                else -> false
            }
        }

        // Load users
        loadUsers()
    }

    private fun loadUsers() {

        lifecycleScope.launch {
            try {

                val users = repository.getUsers()
                progressBar.visibility = View.GONE
                recyclerView.adapter = UserAdapter(users)

            } catch (e: Exception) {
                progressBar.visibility = View.GONE
            }
        }
    }



    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}