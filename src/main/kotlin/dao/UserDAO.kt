package org.delcom.dao

import org.delcom.entities.User
import org.delcom.helpers.MappingHelper.toUser
import org.delcom.tables.UserTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

interface UserDAO {
    suspend fun findById(id: Int): User?
    suspend fun findByEmail(email: String): User?
    suspend fun create(name: String, email: String, hashedPassword: String): User
    suspend fun updateProfile(id: Int, name: String, profilePicture: String?): Boolean
    suspend fun updatePassword(id: Int, hashedPassword: String): Boolean
    suspend fun delete(id: Int): Boolean
}

class UserDAOImpl : UserDAO {

    override suspend fun findById(id: Int): User? =
        newSuspendedTransaction {
            UserTable.selectAll()
                .where { UserTable.id eq id }
                .singleOrNull()?.toUser()
        }

    override suspend fun findByEmail(email: String): User? =
        newSuspendedTransaction {
            UserTable.selectAll()
                .where { UserTable.email eq email }
                .singleOrNull()?.toUser()
        }

    override suspend fun create(name: String, email: String, hashedPassword: String): User =
        newSuspendedTransaction {
            val now = System.currentTimeMillis()
            val id = UserTable.insertAndGetId {
                it[UserTable.name]      = name
                it[UserTable.email]     = email
                it[UserTable.password]  = hashedPassword
                it[UserTable.createdAt] = now
            }
            UserTable.selectAll()
                .where { UserTable.id eq id }
                .single().toUser()
        }

    override suspend fun updateProfile(id: Int, name: String, profilePicture: String?): Boolean =
        newSuspendedTransaction {
            UserTable.update({ UserTable.id eq id }) {
                it[UserTable.name]           = name
                it[UserTable.profilePicture] = profilePicture
            } > 0
        }

    override suspend fun updatePassword(id: Int, hashedPassword: String): Boolean =
        newSuspendedTransaction {
            UserTable.update({ UserTable.id eq id }) {
                it[UserTable.password] = hashedPassword
            } > 0
        }

    override suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction {
            UserTable.deleteWhere { UserTable.id eq id } > 0
        }
}