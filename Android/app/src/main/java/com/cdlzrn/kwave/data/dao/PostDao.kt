package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.model.PostData
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(posts: List<PostEntity>)

    @Query("""
        SELECT 
            p.description, 
            p.image, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            
            (
                SELECT COUNT(c.id) 
                FROM comment AS c 
                WHERE c.comment_target_id = p.id AND c.comment_target_type = "POST"
            ) AS countComment,
                        
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar AS authorImage
            
        FROM post AS p 
        INNER JOIN user_follow_staging AS f ON p.author_id = f.followedId
        INNER JOIN user AS u ON p.author_id = u.id 
        
        WHERE f.followerId = :userId
    """)
    fun getAllPostsForFollowedUserWithAuthor(userId: Long): Flow<List<PostData>>

}