package org.delcom.repositories

import org.delcom.dao.RefreshTokenDAO
import org.delcom.entities.RefreshToken

class RefreshTokenRepository(private val dao: RefreshTokenDAO) : IRefreshTokenRepository {

    override suspend fun findByToken(token: String): RefreshToken? =
        dao.findByToken(token)

    override suspend fun create(userId: Int, token: String, expiresAt: Long): RefreshToken =
        dao.create(userId, token, expiresAt)

    override suspend fun deleteByToken(token: String): Boolean =
        dao.deleteByToken(token)

    override suspend fun deleteByUserId(userId: Int): Boolean =
        dao.deleteByUserId(userId)
}