package org.delcom.repositories

import org.delcom.dao.UserDAO
import org.delcom.data.AppException
import org.delcom.data.UserResponse
import org.delcom.helpers.MappingHelper.toUserResponse
import org.delcom.helpers.ToolsHelper
import org.delcom.helpers.ValidatorHelper

class UserRepository(private val dao: UserDAO) : IUserRepository {

    override suspend fun getById(id: Int): UserResponse? =
        dao.findById(id)?.toUserResponse()

    override suspend fun updateProfile(id: Int, name: String, profilePicture: String?): UserResponse {
        if (name.isBlank()) throw AppException(400, "Nama tidak boleh kosong")
        dao.updateProfile(id, name, profilePicture)
        return dao.findById(id)?.toUserResponse()
            ?: throw AppException(404, "User tidak ditemukan")
    }

    override suspend fun updatePassword(id: Int, oldPassword: String, newPassword: String): Boolean {
        if (!ValidatorHelper.validatePassword(newPassword))
            throw AppException(400, "Password baru minimal 6 karakter")
        val user = dao.findById(id)
            ?: throw AppException(404, "User tidak ditemukan")
        if (!ToolsHelper.verifyPassword(oldPassword, user.password))
            throw AppException(400, "Password lama tidak sesuai")
        return dao.updatePassword(id, ToolsHelper.hashPassword(newPassword))
    }

    override suspend fun delete(id: Int): Boolean =
        dao.delete(id)
}