package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.PostDao
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.model.PostData
import kotlinx.coroutines.flow.Flow

class PostRepository (
    private val postDao: PostDao
){

    suspend fun createPost(entity: PostEntity) {
        postDao.insertPost(entity)
    }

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

    suspend fun toggleRepost(userId: Long, postId: Long) {
        postDao.toggleRepost(userId, postId)
    }

    suspend fun getPostById(postId: Long, currentUserId: Long): PostData? {
        return postDao.getPostById(postId, currentUserId)
    }

    suspend fun isPostRepostedByUser(userId: Long, postId: Long): Boolean {
        return postDao.isPostRepostedByUser(userId, postId)
    }

    fun getRepostedPostsByUser(userId: Long): Flow<List<PostData>> {
        return postDao.getRepostedPostsByUser(userId)
    }
}