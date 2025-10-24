package com.cdlzrn.kwave.data.mapper

import com.cdlzrn.kwave.data.entity.PostEntity
import com.cdlzrn.kwave.data.entity.UserEntity
import com.cdlzrn.kwave.data.model.PostData

fun toPostData(
    post: PostEntity,
    author: UserEntity
): PostData{
    return PostData(
        authorName = author.name,
        authorImage = author.avatar,
        time = post.dateOfPublication,
        description = post.description,
        image = post.image,
        countLike = post.likesCount,
        countComment = 10, //TODO: fix
        countRepost = post.repostsCount
    )
}