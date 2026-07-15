package com.example.apiconsumptionapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.apiconsumptionapp.model.Post

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

fun Post.toEntity() = PostEntity(
    id = id,
    userId = userId,
    title = title,
    body = body
)

fun PostEntity.toDomain() = Post(
    id = id,
    userId = userId,
    title = title,
    body = body
)
