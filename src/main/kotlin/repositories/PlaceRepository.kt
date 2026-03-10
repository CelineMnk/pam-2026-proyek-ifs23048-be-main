package org.delcom.repositories

import org.delcom.dao.PlaceDAO
import org.delcom.dao.ReviewDAO
import org.delcom.data.AppException
import org.delcom.data.PlaceRequest
import org.delcom.data.PlaceResponse
import org.delcom.entities.Place
import org.delcom.helpers.MappingHelper.toPlaceResponse
import org.delcom.helpers.ValidatorHelper

class PlaceRepository(
    private val placeDao: PlaceDAO,
    private val reviewDao: ReviewDAO
) : IPlaceRepository {

    // Helper private untuk konversi Place → PlaceResponse
    // sekaligus mengambil averageRating & totalReviews dari ReviewDAO
    private suspend fun Place.toResponse(): PlaceResponse {
        val avg   = reviewDao.getAverageRating(id)
        val total = reviewDao.getTotalReviews(id)
        return toPlaceResponse(avg, total)
    }

    override suspend fun getAll(): List<PlaceResponse> =
        placeDao.getAll().map { it.toResponse() }

    override suspend fun getById(id: Int): PlaceResponse? =
        placeDao.getById(id)?.toResponse()

    override suspend fun getByCategory(category: String): List<PlaceResponse> =
        placeDao.getByCategory(category).map { it.toResponse() }

    override suspend fun search(query: String): List<PlaceResponse> =
        placeDao.search(query).map { it.toResponse() }

    override suspend fun getByUser(userId: Int): List<PlaceResponse> =
        placeDao.getByUser(userId).map { it.toResponse() }

    override suspend fun create(request: PlaceRequest, userId: Int): PlaceResponse {
        ValidatorHelper.validatePlaceRequest(
            request.name, request.description,
            request.location, request.category
        )
        return placeDao.create(
            name        = request.name,
            description = request.description,
            location    = request.location,
            category    = request.category,
            imageUrl    = request.imageUrl,
            userId      = userId
        ).toResponse()
    }

    override suspend fun update(id: Int, request: PlaceRequest, userId: Int): PlaceResponse {
        val place = placeDao.getById(id)
            ?: throw AppException(404, "Tempat wisata tidak ditemukan")
        if (place.createdBy != userId)
            throw AppException(403, "Anda tidak berhak mengubah data ini")
        ValidatorHelper.validatePlaceRequest(
            request.name, request.description,
            request.location, request.category
        )
        placeDao.update(
            id          = id,
            name        = request.name,
            description = request.description,
            location    = request.location,
            category    = request.category,
            imageUrl    = request.imageUrl
        )
        return placeDao.getById(id)!!.toResponse()
    }

    override suspend fun delete(id: Int, userId: Int): Boolean {
        val place = placeDao.getById(id)
            ?: throw AppException(404, "Tempat wisata tidak ditemukan")
        if (place.createdBy != userId)
            throw AppException(403, "Anda tidak berhak menghapus data ini")
        return placeDao.delete(id)
    }
}