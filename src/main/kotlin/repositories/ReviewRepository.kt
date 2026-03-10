package org.delcom.repositories

import org.delcom.dao.PlaceDAO
import org.delcom.dao.ReviewDAO
import org.delcom.dao.UserDAO
import org.delcom.data.AppException
import org.delcom.data.ReviewRequest
import org.delcom.data.ReviewResponse
import org.delcom.entities.Review
import org.delcom.helpers.MappingHelper.toReviewResponse

class ReviewRepository(
    private val reviewDao: ReviewDAO,
    private val userDao: UserDAO,
    private val placeDao: PlaceDAO
) : IReviewRepository {

    // Helper private untuk konversi Review → ReviewResponse
    // sekaligus mengambil userName dari UserDAO
    private suspend fun Review.toResponse(): ReviewResponse {
        val userName = userDao.findById(userId)?.name ?: "Unknown"
        return toReviewResponse(userName)
    }

    override suspend fun getByPlace(placeId: Int): List<ReviewResponse> =
        reviewDao.getByPlace(placeId).map { it.toResponse() }

    override suspend fun getByUser(userId: Int): List<ReviewResponse> =
        reviewDao.getByUser(userId).map { it.toResponse() }

    override suspend fun getById(id: Int): ReviewResponse? =
        reviewDao.getById(id)?.toResponse()

    override suspend fun create(request: ReviewRequest, userId: Int): ReviewResponse {
        // Cek apakah tempat wisata ada
        placeDao.getById(request.placeId)
            ?: throw AppException(404, "Tempat wisata tidak ditemukan")

        // Cek apakah user sudah pernah review tempat ini
        reviewDao.findByPlaceAndUser(request.placeId, userId)?.let {
            throw AppException(409, "Anda sudah pernah memberikan review untuk tempat ini")
        }

        return reviewDao.create(
            placeId = request.placeId,
            userId  = userId,
            rating  = request.rating,
            comment = request.comment
        ).toResponse()
    }

    override suspend fun update(id: Int, request: ReviewRequest, userId: Int): ReviewResponse {
        val review = reviewDao.getById(id)
            ?: throw AppException(404, "Review tidak ditemukan")
        if (review.userId != userId)
            throw AppException(403, "Anda tidak berhak mengubah review ini")
        reviewDao.update(id, request.rating, request.comment)
        return reviewDao.getById(id)!!.toResponse()
    }

    override suspend fun delete(id: Int, userId: Int): Boolean {
        val review = reviewDao.getById(id)
            ?: throw AppException(404, "Review tidak ditemukan")
        if (review.userId != userId)
            throw AppException(403, "Anda tidak berhak menghapus review ini")
        return reviewDao.delete(id)
    }
}