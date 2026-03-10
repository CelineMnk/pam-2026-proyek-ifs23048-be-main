package org.delcom.repositories

import org.delcom.data.ReviewRequest
import org.delcom.data.ReviewResponse

interface IReviewRepository {
    suspend fun getByPlace(placeId: Int): List<ReviewResponse>
    suspend fun getByUser(userId: Int): List<ReviewResponse>
    suspend fun getById(id: Int): ReviewResponse?
    suspend fun create(request: ReviewRequest, userId: Int): ReviewResponse
    suspend fun update(id: Int, request: ReviewRequest, userId: Int): ReviewResponse
    suspend fun delete(id: Int, userId: Int): Boolean
}