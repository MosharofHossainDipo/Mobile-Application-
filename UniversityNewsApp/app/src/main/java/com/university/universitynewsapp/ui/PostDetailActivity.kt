package com.university.universitynewsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.university.universitynewsapp.R
import com.university.universitynewsapp.repository.PostRepository
import kotlinx.coroutines.launch

class PostDetailActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var tvBody: TextView

    private lateinit var tvAuthorName: TextView
    private lateinit var tvAuthorEmail: TextView
    private lateinit var tvCompany: TextView

    private lateinit var authorCard: CardView

    private lateinit var commentsContainer: LinearLayout

    private lateinit var progressBar: ProgressBar

    private val repository = PostRepository()

    private var postId = 0
    private var userId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_detail)

        supportActionBar?.title = "Post Details"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Intent data
        postId = intent.getIntExtra("postId", 0)
        userId = intent.getIntExtra("userId", 0)

        // Views
        tvTitle = findViewById(R.id.tvTitle)
        tvBody = findViewById(R.id.tvBody)
        tvAuthorName = findViewById(R.id.tvAuthorName)
        tvAuthorEmail = findViewById(R.id.tvAuthorEmail)
        tvCompany = findViewById(R.id.tvCompany)
        authorCard = findViewById(R.id.authorCard)
        commentsContainer = findViewById(R.id.commentsContainer)
        progressBar = findViewById(R.id.progressBar)

        // Load Data
        loadPost()
        loadAuthor()
        loadComments()
    }

    private fun loadPost() {
        lifecycleScope.launch {
            try {
                val post = repository.getPostById(postId)
                tvTitle.text = post.title
                tvBody.text = post.body

            } catch (e: Exception) {
                tvTitle.text = "Failed to load post"
            }
        }
    }

    private fun loadAuthor() {

        lifecycleScope.launch {

            try {

                val user = repository.getUser(userId)

                tvAuthorName.text = user.name
                tvAuthorEmail.text = user.email
                tvCompany.text = user.company.name
                authorCard.setOnClickListener {

                    val intent = Intent(this@PostDetailActivity, UserProfileActivity::class.java)
                    intent.putExtra("userId", user.id)
                    startActivity(intent)
                }

            } catch (e: Exception) {
                tvAuthorName.text = "Failed to load author"
            }
        }
    }

    private fun loadComments() {

        lifecycleScope.launch {

            try {

                val comments = repository.getComments(postId)
                progressBar.visibility = View.GONE

                for(comment in comments){

                    val view = LayoutInflater.from(this@PostDetailActivity).inflate(
                            R.layout.item_comment,
                            commentsContainer,
                            false
                        )

                    view.findViewById<TextView>(R.id.tvCommentName).text = comment.name
                    view.findViewById<TextView>(R.id.tvCommentEmail).text = comment.email
                    view.findViewById<TextView>(R.id.tvCommentBody).text = comment.body
                    commentsContainer.addView(view)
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