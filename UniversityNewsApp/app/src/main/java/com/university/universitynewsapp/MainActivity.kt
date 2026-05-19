package com.university.universitynewsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.appbar.MaterialToolbar
import com.university.universitynewsapp.R
import com.university.universitynewsapp.adapter.PostAdapter
import com.university.universitynewsapp.repository.PostRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import android.view.Menu
import com.google.android.material.bottomnavigation.BottomNavigationView



class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: MaterialToolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var btnRetry: Button
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var searchView: SearchView
    private lateinit var btnUsers: Button
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var emptyLayout: LinearLayout

    private lateinit var adapter: PostAdapter
    private val repository = PostRepository()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Views
        toolbar = findViewById(R.id.toolbar)
        recyclerView = findViewById(R.id.recyclerViewPosts)
        progressBar = findViewById(R.id.progressBar)
        errorLayout = findViewById(R.id.errorLayout)
        tvError = findViewById(R.id.tvError)
        btnRetry = findViewById(R.id.btnRetry)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        btnUsers = findViewById(R.id.btnUsers)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        emptyLayout = findViewById(R.id.emptyLayout)

        // Toolbar
        setSupportActionBar(toolbar)

        // RecyclerView
        adapter = PostAdapter { post ->
            val intent = Intent(this, PostDetailActivity::class.java)

            intent.putExtra("postId", post.id)
            intent.putExtra("userId", post.userId)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Retry
        btnRetry.setOnClickListener {
            loadPosts()
        }

        // Swipe Refresh
        swipeRefresh.setOnRefreshListener {
            loadPosts()
        }

        btnUsers.setOnClickListener {
            startActivity(Intent(this, UsersActivity::class.java))
        }

        bottomNavigation.selectedItemId = R.id.nav_posts

        bottomNavigation.setOnItemSelectedListener {

            when(it.itemId){
                R.id.nav_posts -> { true }
                R.id.nav_users -> {
                    startActivity(Intent(this, UsersActivity::class.java))
                    true
                }
                else -> false
            }
        }

        // Load data
        loadPosts()
    }

    private fun loadPosts() {

        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        errorLayout.visibility = View.GONE
        lifecycleScope.launch {

            try {

                val posts = repository.getPosts()

                progressBar.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                adapter.updateList(posts)

                // Empty state check
                if(posts.isEmpty()){
                    emptyLayout.visibility = View.VISIBLE

                }else{
                    emptyLayout.visibility = View.GONE
                }

            } catch (e: Exception) {
                showError("Failed to load posts")

            } catch (e: HttpException) {
                showError("Server error: ${e.code()}")

            } catch (e: IOException) {
                showError("Network error")

            } catch (e: Exception) {
                showError(e.message.toString())
            }
        }
    }

    private fun showError(message: String) {

        progressBar.visibility = View.GONE
        recyclerView.visibility = View.GONE
        swipeRefresh.isRefreshing = false
        errorLayout.visibility = View.VISIBLE
        tvError.text = message
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        menuInflater.inflate(R.menu.search_menu, menu)
        val searchItem = menu?.findItem(R.id.action_search)

        searchView = searchItem?.actionView as SearchView
        searchView.queryHint = "Search posts..."
        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    return false
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    adapter.filter.filter(newText)
                    return true
                }
            })

        return true
    }
}