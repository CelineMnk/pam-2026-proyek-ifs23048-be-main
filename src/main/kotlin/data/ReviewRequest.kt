package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class ReviewRequest(
    val placeId: Int,
    val rating: Int,
    val comment: String
)