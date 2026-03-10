package org.delcom.dao

import org.delcom.entities.RefreshToken
import org.delcom.helpers.MappingHelper.toRefreshToken
import org.delcom.tables.RefreshTokenTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

interface RefreshTokenDAO {
    suspend fun findByToken(token: String): RefreshToken?
    suspend fun create(userId: Int, token: String, expiresAt: Long): RefreshToken
    suspend fun deleteByToken(token: String): Boolean
    suspend fun deleteByUserId(userId: Int): Boolean
}

class RefreshTokenDAOImpl : RefreshTokenDAO {

    override suspend fun findByToken(token: String): RefreshToken? =
        newSuspendedTransaction {
            RefreshTokenTable.selectAll()
                .where { RefreshTokenTable.token eq token }
                .singleOrNull()?.toRefreshToken()
        }

    override suspend fun create(userId: Int, token: String, expiresAt: Long): RefreshToken =
        newSuspendedTransaction {
            val id = RefreshTokenTable.insertAndGetId {
                it[RefreshTokenTable.userId]    = userId
                it[RefreshTokenTable.token]     = token
                it[RefreshTokenTable.expiresAt] = expiresAt
            }
            RefreshTokenTable.selectAll()
                .where { RefreshTokenTable.id eq id }
                .single().toRefreshToken()
        }

    override suspend fun deleteByToken(token: String): Boolean =
        newSuspendedTransaction {
            RefreshTokenTable.deleteWhere { RefreshTokenTable.token eq token } > 0
        }

    override suspend fun deleteByUserId(userId: Int): Boolean =
        newSuspendedTransaction {
            RefreshTokenTable.deleteWhere { RefreshTokenTable.userId eq userId } > 0
        }
}
