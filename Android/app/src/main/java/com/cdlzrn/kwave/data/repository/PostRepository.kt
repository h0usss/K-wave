package com.cdlzrn.kwave.data.repository

import com.cdlzrn.kwave.data.dao.PostDao
import com.cdlzrn.kwave.data.model.PostData
import kotlinx.coroutines.flow.Flow

class PostRepository (
    private val postDao: PostDao
){

    fun getAllPostsForFollowedUser(userId: Long): Flow<List<PostData>>{
        return postDao.getAllPostsForFollowedUserWithAuthor(userId)
    }

}