package org.delcom.entities

data class Review(
    val id: Int,
    val placeId: Int,
    val userId: Int,
    val rating: Int,
    val comment: String,
    val createdAt: Long,
    val updatedAt: Long
)
