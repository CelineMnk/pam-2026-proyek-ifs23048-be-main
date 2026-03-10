package org.delcom.services

import org.delcom.data.AppException
import org.delcom.data.ReviewRequest
import org.delcom.data.ReviewResponse
import org.delcom.repositories.IReviewRepository

class ReviewService(private val reviewRepo: IReviewRepository) {

    suspend fun getByPlace(placeId: Int): List<ReviewResponse> =
        reviewRepo.getByPlace(placeId)

    suspend fun getMyReviews(userId: Int): List<ReviewResponse> =
        reviewRepo.getByUser(userId)

    suspend fun getById(id: Int): ReviewResponse =
        reviewRepo.getById(id)
            ?: throw AppException(404, "Review tidak ditemukan")

    suspend fun create(request: ReviewRequest, userId: Int): ReviewResponse =
        reviewRepo.create(request, userId)

    suspend fun update(id: Int, request: ReviewRequest, userId: Int): ReviewResponse =
        reviewRepo.update(id, request, userId)

    suspend fun delete(id: Int, userId: Int): Boolean =
        reviewRepo.delete(id, userId)
}