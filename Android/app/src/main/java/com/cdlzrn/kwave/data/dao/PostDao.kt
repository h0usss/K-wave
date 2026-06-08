package com.cdlzrn.kwave.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.cdlzrn.kwave.data.entity.PostBookmarkEntity
import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.entity.PostLikeEntity
import com.cdlzrn.kwave.data.entity.PostRepostEntity
import com.cdlzrn.kwave.data.model.PostData
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(posts: List<PostEntity>)

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            
            COUNT(DISTINCT c.id) AS countComment,
                        
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            EXISTS(SELECT 1 FROM post_like WHERE post_id = p.id AND user_id = :currentUserId) AS isLiked,
            EXISTS(SELECT 1 FROM post_bookmark WHERE post_id = p.id AND user_id = :currentUserId) AS isBookmarked
            
        FROM post AS p 
        INNER JOIN user AS u ON p.author_id = u.id 
        LEFT JOIN comment AS c ON c.comment_target_id = p.id AND c.comment_target_type = "POST"
            
        WHERE p.author_id = :userId
        GROUP BY p.id, u.id
        ORDER BY p.date_of_publication DESC
    """)
    fun getPostsByUser(userId: Long, currentUserId: Long): Flow<List<PostData>>

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            
            COUNT(DISTINCT c.id) AS countComment,
                        
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            EXISTS(SELECT 1 FROM post_like WHERE post_id = p.id AND user_id = :userId) AS isLiked,
            EXISTS(SELECT 1 FROM post_bookmark WHERE post_id = p.id AND user_id = :userId) AS isBookmarked
            
        FROM post AS p 
        INNER JOIN user AS u ON p.author_id = u.id 
        LEFT JOIN user_follow AS f ON p.author_id = f.followed_id 
        LEFT JOIN comment AS c ON c.comment_target_id = p.id AND c.comment_target_type = "POST"
            
        WHERE f.follower_id = :userId OR u.id = :userId
        GROUP BY p.id, u.id 
        ORDER BY p.date_of_publication DESC 
    """)
    fun getFollowedAndUserPostWithAuthor(userId: Long): Flow<List<PostData>>

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            COUNT(DISTINCT c.id) AS countComment,
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            1 AS isLiked,
            EXISTS(SELECT 1 FROM post_bookmark WHERE post_id = p.id AND user_id = :userId) AS isBookmarked
        FROM post AS p
        INNER JOIN user AS u ON p.author_id = u.id
        INNER JOIN post_like AS l ON p.id = l.post_id
        LEFT JOIN comment AS c ON c.comment_target_id = p.id AND c.comment_target_type = "POST"
        WHERE l.user_id = :userId
        GROUP BY p.id, u.id
    """)
    fun getLikedPostsByUser(userId: Long): Flow<List<PostData>>

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            COUNT(DISTINCT c.id) AS countComment,
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            EXISTS(SELECT 1 FROM post_like WHERE post_id = p.id AND user_id = :userId) AS isLiked,
            1 AS isBookmarked
        FROM post AS p
        INNER JOIN user AS u ON p.author_id = u.id
        INNER JOIN post_bookmark AS b ON p.id = b.post_id
        LEFT JOIN comment AS c ON c.comment_target_id = p.id AND c.comment_target_type = "POST"
        WHERE b.user_id = :userId
        GROUP BY p.id, u.id
        ORDER BY b.created_at DESC
    """)
    fun getBookmarkedPostsByUser(userId: Long): Flow<List<PostData>>

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            COALESCE((SELECT COUNT(*) FROM comment WHERE comment_target_id = p.id AND comment_target_type = 'POST'), 0) AS countComment,
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            EXISTS(SELECT 1 FROM post_like WHERE post_id = p.id AND user_id = :currentUserId) AS isLiked,
            EXISTS(SELECT 1 FROM post_bookmark WHERE post_id = p.id AND user_id = :currentUserId) AS isBookmarked
        FROM post AS p 
        INNER JOIN user AS u ON p.author_id = u.id 
        WHERE p.id = :postId
    """)
    suspend fun getPostById(postId: Long, currentUserId: Long): PostData?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: PostLikeEntity)

    @Delete
    suspend fun deleteLike(like: PostLikeEntity)

    @Query("UPDATE post SET like_count = like_count + 1 WHERE id = :postId")
    suspend fun incrementLikeCount(postId: Long)

    @Query("UPDATE post SET like_count = like_count - 1 WHERE id = :postId")
    suspend fun decrementLikeCount(postId: Long)

    @Transaction
    suspend fun toggleLike(userId: Long, postId: Long) {
        val like = PostLikeEntity(userId, postId)
        if (isPostLikedByUser(userId, postId)) {
            deleteLike(like)
            decrementLikeCount(postId)
        } else {
            insertLike(like)
            incrementLikeCount(postId)
        }
    }

    @Query("SELECT EXISTS(SELECT 1 FROM post_like WHERE user_id = :userId AND post_id = :postId)")
    suspend fun isPostLikedByUser(userId: Long, postId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: PostBookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: PostBookmarkEntity)

    @Transaction
    suspend fun toggleBookmark(userId: Long, postId: Long) {
        val bookmark = PostBookmarkEntity(userId, postId)
        if (isPostBookmarkedByUser(userId, postId)) {
            deleteBookmark(bookmark)
        } else {
            insertBookmark(bookmark)
        }
    }

    @Query("SELECT EXISTS(SELECT 1 FROM post_bookmark WHERE user_id = :userId AND post_id = :postId)")
    suspend fun isPostBookmarkedByUser(userId: Long, postId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepost(repost: PostRepostEntity)

    @Delete
    suspend fun deleteRepost(repost: PostRepostEntity)

    @Query("UPDATE post SET reposts_count = reposts_count + 1 WHERE id = :postId")
    suspend fun incrementRepostCount(postId: Long)

    @Query("UPDATE post SET reposts_count = reposts_count - 1 WHERE id = :postId")
    suspend fun decrementRepostCount(postId: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM post_repost WHERE user_id = :userId AND post_id = :postId)")
    suspend fun isPostRepostedByUser(userId: Long, postId: Long): Boolean

    @Transaction
    suspend fun toggleRepost(userId: Long, postId: Long) {
        val repost = PostRepostEntity(userId, postId)
        if (isPostRepostedByUser(userId, postId)) {
            deleteRepost(repost)
            decrementRepostCount(postId)
        } else {
            insertRepost(repost)
            incrementRepostCount(postId)
        }
    }

    @Query("""
        SELECT 
            p.id,
            p.description, 
            p.image AS images, 
            p.date_of_publication AS time, 
            p.like_count AS countLike, 
            COUNT(DISTINCT c.id) AS countComment,
            p.reposts_count AS countRepost, 
            u.name AS authorName, 
            u.avatar_uri AS authorAvatarUri,
            u.id AS authorId,
            EXISTS(SELECT 1 FROM post_like WHERE post_id = p.id AND user_id = :userId) AS isLiked,
            EXISTS(SELECT 1 FROM post_bookmark WHERE post_id = p.id AND user_id = :userId) AS isBookmarked
        FROM post AS p
        INNER JOIN user AS u ON p.author_id = u.id
        INNER JOIN post_repost AS r ON p.id = r.post_id
        LEFT JOIN comment AS c ON c.comment_target_id = p.id AND c.comment_target_type = "POST"
        WHERE r.user_id = :userId
        GROUP BY p.id, u.id
        ORDER BY r.created_at DESC
    """)
    fun getRepostedPostsByUser(userId: Long): Flow<List<PostData>>
}
