package com.university.universitynewsapp.repository

import com.university.universitynewsapp.network.RetrofitClient

class PostRepository {

    suspend fun getPosts() = RetrofitClient.instance.getAllPosts()
    suspend fun getPostById(id: Int) = RetrofitClient.instance.getPostById(id)

    suspend fun getComments(postId: Int) = RetrofitClient.instance.getCommentsByPost(postId)
    suspend fun getUsers() = RetrofitClient.instance.getAllUsers()
    suspend fun getUser(id: Int) = RetrofitClient.instance.getUserById(id)
    suspend fun getUserPosts(userId: Int) = RetrofitClient.instance.getPostsByUser(userId)
}