package org.delcom.dao

import org.delcom.entities.Place
import org.delcom.helpers.MappingHelper.toPlace
import org.delcom.tables.PlaceTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.lowerCase
import org.jetbrains.exposed.sql.SqlExpressionBuilder.like
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq

interface PlaceDAO {
    suspend fun getAll(): List<Place>
    suspend fun getById(id: Int): Place?
    suspend fun getByCategory(category: String): List<Place>
    suspend fun search(query: String): List<Place>
    suspend fun getByUser(userId: Int): List<Place>
    suspend fun create(
        name: String, description: String, location: String,
        category: String, imageUrl: String?, userId: Int
    ): Place
    suspend fun update(
        id: Int, name: String, description: String,
        location: String, category: String, imageUrl: String?
    ): Boolean
    suspend fun delete(id: Int): Boolean
}

class PlaceDAOImpl : PlaceDAO {

    override suspend fun getAll(): List<Place> =
        newSuspendedTransaction {
            PlaceTable.selectAll()
                .orderBy(PlaceTable.createdAt, SortOrder.DESC)
                .map { it.toPlace() }
        }

    override suspend fun getById(id: Int): Place? =
        newSuspendedTransaction {
            PlaceTable.selectAll()
                .where { PlaceTable.id eq id }
                .singleOrNull()?.toPlace()
        }

    override suspend fun getByCategory(category: String): List<Place> =
        newSuspendedTransaction {
            PlaceTable.selectAll()
                .where { PlaceTable.category eq category }
                .orderBy(PlaceTable.createdAt, SortOrder.DESC)
                .map { it.toPlace() }
        }

    override suspend fun search(query: String): List<Place> =
        newSuspendedTransaction {
            val pattern = "%${query.lowercase()}%"
            PlaceTable.selectAll()
                .where {
                    (PlaceTable.name.lowerCase() like pattern) or
                            (PlaceTable.location.lowerCase() like pattern) or
                            (PlaceTable.description.lowerCase() like pattern)
                }
                .orderBy(PlaceTable.createdAt, SortOrder.DESC)
                .map { it.toPlace() }
        }

    override suspend fun getByUser(userId: Int): List<Place> =
        newSuspendedTransaction {
            PlaceTable.selectAll()
                .where { PlaceTable.createdBy eq userId }
                .orderBy(PlaceTable.createdAt, SortOrder.DESC)
                .map { it.toPlace() }
        }

    override suspend fun create(
        name: String, description: String, location: String,
        category: String, imageUrl: String?, userId: Int
    ): Place =
        newSuspendedTransaction {
            val now = System.currentTimeMillis()
            val id = PlaceTable.insertAndGetId {
                it[PlaceTable.name]        = name
                it[PlaceTable.description] = description
                it[PlaceTable.location]    = location
                it[PlaceTable.category]    = category
                it[PlaceTable.imageUrl]    = imageUrl
                it[PlaceTable.createdBy]   = userId
                it[PlaceTable.createdAt]   = now
                it[PlaceTable.updatedAt]   = now
            }
            PlaceTable.selectAll()
                .where { PlaceTable.id eq id }
                .single().toPlace()
        }

    override suspend fun update(
        id: Int, name: String, description: String,
        location: String, category: String, imageUrl: String?
    ): Boolean =
        newSuspendedTransaction {
            PlaceTable.update({ PlaceTable.id eq id }) {
                it[PlaceTable.name]        = name
                it[PlaceTable.description] = description
                it[PlaceTable.location]    = location
                it[PlaceTable.category]    = category
                it[PlaceTable.imageUrl]    = imageUrl
                it[PlaceTable.updatedAt]   = System.currentTimeMillis()
            } > 0
        }

    override suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction {
            PlaceTable.deleteWhere { PlaceTable.id eq id } > 0
        }
}