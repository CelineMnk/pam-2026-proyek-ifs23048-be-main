package org.delcom.services

import org.delcom.data.AppException
import org.delcom.data.UserResponse
import org.delcom.repositories.IUserRepository

class UserService(private val userRepo: IUserRepository) {

    suspend fun getProfile(userId: Int): UserResponse =
        userRepo.getById(userId)
            ?: throw AppException(404, "User tidak ditemukan")

    suspend fun updateProfile(userId: Int, name: String, profilePicture: String?): UserResponse =
        userRepo.updateProfile(userId, name, profilePicture)

    suspend fun updatePassword(userId: Int, oldPassword: String, newPassword: String): Boolean =
        userRepo.updatePassword(userId, oldPassword, newPassword)
}