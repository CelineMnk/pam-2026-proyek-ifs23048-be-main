package org.delcom.repositories

import org.delcom.entities.RefreshToken

interface IRefreshTokenRepository {
    suspend fun findByToken(token: String): RefreshToken?
    suspend fun create(userId: Int, token: String, expiresAt: Long): RefreshToken
    suspend fun deleteByToken(token: String): Boolean
    suspend fun deleteByUserId(userId: Int): Boolean
}