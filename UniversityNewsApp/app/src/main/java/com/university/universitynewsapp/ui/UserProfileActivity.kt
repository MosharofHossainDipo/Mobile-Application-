package com.university.universitynewsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.university.universitynewsapp.R
import com.university.universitynewsapp.repository.PostRepository
import kotlinx.coroutines.launch



class UserProfileActivity : AppCompatActivity() {

    private lateinit var tvAvatar: TextView
    private lateinit var tvName: TextView
    private lateinit var tvUsername: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvWebsite: TextView
    private lateinit var tvCompany: TextView
    private lateinit var tvCatchPhrase: TextView
    private lateinit var postsContainer: LinearLayout
    private lateinit var progressBar: ProgressBar
    private val repository = PostRepository()
    private var userId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)

        supportActionBar?.title = "User Profile"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        userId = intent.getIntExtra("userId", 0)

        initViews()
        loadUser()
        loadPosts()
    }

    private fun initViews() {

        tvAvatar = findViewById(R.id.tvAvatarLarge)
        tvName = findViewById(R.id.tvName)
        tvUsername = findViewById(R.id.tvUsername)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        tvWebsite = findViewById(R.id.tvWebsite)
        tvCompany = findViewById(R.id.tvCompany)
        tvCatchPhrase = findViewById(R.id.tvCatchPhrase)
        postsContainer = findViewById(R.id.postsContainer)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun loadUser() {

        lifecycleScope.launch {

            try {

                val user = repository.getUser(userId)
                tvName.text = user.name
                tvUsername.text = "@${user.username}"
                tvEmail.text = user.email
                tvPhone.text = user.phone
                tvWebsite.text = user.website
                tvCompany.text = user.company.name
                tvCatchPhrase.text = user.company.catchPhrase

                val initials = user.name.split(" ")
                        .map { it.first() }
                        .take(2)
                        .joinToString("")

                tvAvatar.text = initials

            } catch (e: Exception) {
                tvName.text = "Failed to load profile"
            }
        }
    }

    private fun loadPosts() {

        lifecycleScope.launch {

            try {

                val posts = repository.getUserPosts(userId)
                progressBar.visibility = View.GONE

                for(post in posts){

                    val view = LayoutInflater.from(this@UserProfileActivity)
                            .inflate(
                                R.layout.item_user_post,
                                postsContainer,
                                false
                            )

                    view.findViewById<TextView>(R.id.tvPostTitle).text = post.title
                    view.findViewById<TextView>(R.id.tvPostBody).text = post.body
                    view.setOnClickListener {

                        val intent = Intent(this@UserProfileActivity, PostDetailActivity::class.java)

                        intent.putExtra("postId", post.id)
                        intent.putExtra("userId", post.userId)
                        startActivity(intent)
                    }

                    postsContainer.addView(view)
                }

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