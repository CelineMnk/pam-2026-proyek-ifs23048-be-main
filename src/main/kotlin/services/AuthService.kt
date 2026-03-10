package org.delcom.services

import org.delcom.dao.UserDAO
import org.delcom.data.*
import org.delcom.helpers.ServiceHelper
import org.delcom.helpers.ToolsHelper
import org.delcom.helpers.ValidatorHelper
import org.delcom.repositories.IRefreshTokenRepository

class AuthService(
    private val userDao: UserDAO,
    private val refreshTokenRepo: IRefreshTokenRepository
) {

    suspend fun register(request: AuthRequest): AuthResponse {
        ValidatorHelper.validateAuthRequest(request.email, request.password)
        if (request.name.isBlank())
            throw AppException(400, "Nama tidak boleh kosong")

        userDao.findByEmail(request.email)?.let {
            throw AppException(409, "Email sudah terdaftar")
        }

        val user = userDao.create(
            name           = request.name,
            email          = request.email,
            hashedPassword = ToolsHelper.hashPassword(request.password)
        )

        val accessToken  = ServiceHelper.generateAccessToken(user.id)
        val refreshToken = ServiceHelper.generateRefreshToken()
        refreshTokenRepo.create(user.id, refreshToken, ServiceHelper.refreshTokenExpiresAt())

        return AuthResponse(
            accessToken  = accessToken,
            refreshToken = refreshToken,
            user         = UserResponse(user.id, user.name, user.email, user.profilePicture, user.createdAt)
        )
    }

    suspend fun login(request: AuthRequest): AuthResponse {
        ValidatorHelper.validateAuthRequest(request.email, request.password)

        val user = userDao.findByEmail(request.email)
            ?: throw AppException(401, "Email atau password salah")

        if (!ToolsHelper.verifyPassword(request.password, user.password))
            throw AppException(401, "Email atau password salah")

        // Hapus refresh token lama lalu buat yang baru
        refreshTokenRepo.deleteByUserId(user.id)
        val accessToken  = ServiceHelper.generateAccessToken(user.id)
        val refreshToken = ServiceHelper.generateRefreshToken()
        refreshTokenRepo.create(user.id, refreshToken, ServiceHelper.refreshTokenExpiresAt())

        return AuthResponse(
            accessToken  = accessToken,
            refreshToken = refreshToken,
            user         = UserResponse(user.id, user.name, user.email, user.profilePicture, user.createdAt)
        )
    }

    suspend fun refresh(request: RefreshTokenRequest): AuthResponse {
        val stored = refreshTokenRepo.findByToken(request.refreshToken)
            ?: throw AppException(401, "Refresh token tidak valid")

        if (stored.expiresAt < System.currentTimeMillis())
            throw AppException(401, "Refresh token sudah kadaluarsa")

        val user = userDao.findById(stored.userId)
            ?: throw AppException(404, "User tidak ditemukan")

        refreshTokenRepo.deleteByToken(request.refreshToken)
        val newAccessToken  = ServiceHelper.generateAccessToken(user.id)
        val newRefreshToken = ServiceHelper.generateRefreshToken()
        refreshTokenRepo.create(user.id, newRefreshToken, ServiceHelper.refreshTokenExpiresAt())

        return AuthResponse(
            accessToken  = newAccessToken,
            refreshToken = newRefreshToken,
            user         = UserResponse(user.id, user.name, user.email, user.profilePicture, user.createdAt)
        )
    }

    suspend fun logout(userId: Int): Boolean =
        refreshTokenRepo.deleteByUserId(userId)
}