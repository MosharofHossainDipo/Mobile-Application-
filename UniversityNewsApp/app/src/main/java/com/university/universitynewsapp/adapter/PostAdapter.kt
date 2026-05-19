package com.university.universitynewsapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.university.universitynewsapp.R
import com.university.universitynewsapp.model.Post
import java.util.Locale

class PostAdapter(private val onClick: (Post) -> Unit) : RecyclerView.Adapter<PostAdapter.PostViewHolder>(), Filterable {

    private var postList = listOf<Post>()
    private var filteredList = listOf<Post>()

    inner class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {

        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {

        val post = filteredList[position]
        val tvTitle = holder.itemView.findViewById<TextView>(R.id.tvTitle)
        val tvBody = holder.itemView.findViewById<TextView>(R.id.tvBody)
        val tvUserId = holder.itemView.findViewById<TextView>(R.id.tvUserId)
        val tvPostId = holder.itemView.findViewById<TextView>(R.id.tvPostId)

        tvTitle.text = post.title
        tvBody.text = post.body
        tvUserId.text = "User ${post.userId}"
        tvPostId.text = "Post #${post.id}"

        holder.itemView.setOnClickListener {
            onClick(post)
        }
    }

    // THIS IS THE IMPORTANT FUNCTION
    fun updateList(posts: List<Post>) {

        postList = posts
        filteredList = posts

        notifyDataSetChanged()
    }

    // SEARCH FILTER
    override fun getFilter(): Filter {

        return object : Filter() {

            override fun performFiltering(constraint: CharSequence?): FilterResults {

                val query = constraint.toString().lowercase(Locale.getDefault())

                filteredList = if(query.isEmpty()){
                        postList

                    }else{
                        postList.filter {
                            it.title.lowercase(Locale.getDefault()).contains(query)
                        }
                    }

                val results = FilterResults()
                results.values = filteredList
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {

                filteredList = results?.values as List<Post>
                notifyDataSetChanged()
            }
        }
    }
}