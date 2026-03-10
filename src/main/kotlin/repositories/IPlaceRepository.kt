package org.delcom.repositories

import org.delcom.data.PlaceRequest
import org.delcom.data.PlaceResponse

interface IPlaceRepository {
    suspend fun getAll(): List<PlaceResponse>
    suspend fun getById(id: Int): PlaceResponse?
    suspend fun getByCategory(category: String): List<PlaceResponse>
    suspend fun search(query: String): List<PlaceResponse>
    suspend fun getByUser(userId: Int): List<PlaceResponse>
    suspend fun create(request: PlaceRequest, userId: Int): PlaceResponse
    suspend fun update(id: Int, request: PlaceRequest, userId: Int): PlaceResponse
    suspend fun delete(id: Int, userId: Int): Boolean
}