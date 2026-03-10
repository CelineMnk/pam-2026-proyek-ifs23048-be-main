package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class PlaceResponse(
    val id: Int,
    val name: String,
    val description: String,
    val location: String,
    val category: String,
    val imageUrl: String?,
    val averageRating: Double,
    val totalReviews: Int,
    val createdBy: Int,
    val createdAt: Long,
    val updatedAt: Long
)