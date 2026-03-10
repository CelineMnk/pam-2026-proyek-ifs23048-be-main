package org.delcom.repositories

import org.delcom.data.UserResponse

interface IUserRepository {
    suspend fun getById(id: Int): UserResponse?
    suspend fun updateProfile(id: Int, name: String, profilePicture: String?): UserResponse
    suspend fun updatePassword(id: Int, oldPassword: String, newPassword: String): Boolean
    suspend fun delete(id: Int): Boolean
}