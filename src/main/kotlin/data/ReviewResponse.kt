package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class ReviewResponse(
    val id: Int,
    val placeId: Int,
    val userId: Int,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long,
    val updatedAt: Long
)