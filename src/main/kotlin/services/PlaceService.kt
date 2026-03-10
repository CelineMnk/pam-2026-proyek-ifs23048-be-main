package org.delcom.services

import org.delcom.data.AppException
import org.delcom.data.PlaceRequest
import org.delcom.data.PlaceResponse
import org.delcom.repositories.IPlaceRepository

class PlaceService(private val placeRepo: IPlaceRepository) {

    suspend fun getAll(): List<PlaceResponse> =
        placeRepo.getAll()

    suspend fun getById(id: Int): PlaceResponse =
        placeRepo.getById(id)
            ?: throw AppException(404, "Tempat wisata tidak ditemukan")

    suspend fun getByCategory(category: String): List<PlaceResponse> =
        placeRepo.getByCategory(category)

    suspend fun search(query: String): List<PlaceResponse> {
        if (query.isBlank())
            throw AppException(400, "Query pencarian tidak boleh kosong")
        return placeRepo.search(query)
    }

    suspend fun getMyPlaces(userId: Int): List<PlaceResponse> =
        placeRepo.getByUser(userId)

    suspend fun create(request: PlaceRequest, userId: Int): PlaceResponse =
        placeRepo.create(request, userId)

    suspend fun update(id: Int, request: PlaceRequest, userId: Int): PlaceResponse =
        placeRepo.update(id, request, userId)

    suspend fun delete(id: Int, userId: Int): Boolean =
        placeRepo.delete(id, userId)
}