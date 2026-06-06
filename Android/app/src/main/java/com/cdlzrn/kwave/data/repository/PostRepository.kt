package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.PostDao
import com.cdlzrn.kwave.data.model.PostData
import kotlinx.coroutines.flow.Flow

class PostRepository (
    private val postDao: PostDao
){

    fun getFollowedAndUserPosts(userId: Long): Flow<List<PostData>>{
        return postDao.getFollowedAndUserPostWithAuthor(userId)
    }

    fun getPostsByUser(userId: Long, currentUserId: Long): Flow<List<PostData>>{
        return postDao.getPostsByUser(userId, currentUserId)
    }

    fun getLikedPostsByUser(userId: Long): Flow<List<PostData>> {
        return postDao.getLikedPostsByUser(userId)
    }

    fun getBookmarkedPostsByUser(userId: Long): Flow<List<PostData>> {
        return postDao.getBookmarkedPostsByUser(userId)
    }

    suspend fun toggleLike(userId: Long, postId: Long) {
        postDao.toggleLike(userId, postId)
    }

    suspend fun toggleBookmark(userId: Long, postId: Long) {
        postDao.toggleBookmark(userId, postId)
    }
}