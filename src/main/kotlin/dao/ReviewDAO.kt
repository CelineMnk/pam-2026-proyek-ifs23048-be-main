package org.delcom.dao

import org.delcom.entities.Review
import org.delcom.helpers.MappingHelper.toReview
import org.delcom.tables.ReviewTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction

interface ReviewDAO {
    suspend fun getByPlace(placeId: Int): List<Review>
    suspend fun getByUser(userId: Int): List<Review>
    suspend fun getById(id: Int): Review?
    suspend fun findByPlaceAndUser(placeId: Int, userId: Int): Review?
    suspend fun create(placeId: Int, userId: Int, rating: Int, comment: String): Review
    suspend fun update(id: Int, rating: Int, comment: String): Boolean
    suspend fun delete(id: Int): Boolean
    suspend fun getAverageRating(placeId: Int): Double
    suspend fun getTotalReviews(placeId: Int): Int
}

class ReviewDAOImpl : ReviewDAO {

    override suspend fun getByPlace(placeId: Int): List<Review> =
        newSuspendedTransaction {
            ReviewTable.selectAll()
                .where { ReviewTable.placeId eq placeId }
                .orderBy(ReviewTable.createdAt, SortOrder.DESC)
                .map { it.toReview() }
        }

    override suspend fun getByUser(userId: Int): List<Review> =
        newSuspendedTransaction {
            ReviewTable.selectAll()
                .where { ReviewTable.userId eq userId }
                .orderBy(ReviewTable.createdAt, SortOrder.DESC)
                .map { it.toReview() }
        }

    override suspend fun getById(id: Int): Review? =
        newSuspendedTransaction {
            ReviewTable.selectAll()
                .where { ReviewTable.id eq id }
                .singleOrNull()?.toReview()
        }

    override suspend fun findByPlaceAndUser(placeId: Int, userId: Int): Review? =
        newSuspendedTransaction {
            ReviewTable.selectAll()
                .where {
                    (ReviewTable.placeId eq placeId) and
                            (ReviewTable.userId eq userId)
                }
                .singleOrNull()?.toReview()
        }

    override suspend fun create(placeId: Int, userId: Int, rating: Int, comment: String): Review =
        newSuspendedTransaction {
            val now = System.currentTimeMillis()
            val id = ReviewTable.insertAndGetId {
                it[ReviewTable.placeId]   = placeId
                it[ReviewTable.userId]    = userId
                it[ReviewTable.rating]    = rating
                it[ReviewTable.comment]   = comment
                it[ReviewTable.createdAt] = now
                it[ReviewTable.updatedAt] = now
            }
            ReviewTable.selectAll()
                .where { ReviewTable.id eq id }
                .single().toReview()
        }

    override suspend fun update(id: Int, rating: Int, comment: String): Boolean =
        newSuspendedTransaction {
            ReviewTable.update({ ReviewTable.id eq id }) {
                it[ReviewTable.rating]    = rating
                it[ReviewTable.comment]   = comment
                it[ReviewTable.updatedAt] = System.currentTimeMillis()
            } > 0
        }

    override suspend fun delete(id: Int): Boolean =
        newSuspendedTransaction {
            ReviewTable.deleteWhere { ReviewTable.id eq id } > 0
        }

    override suspend fun getAverageRating(placeId: Int): Double =
        newSuspendedTransaction {
            ReviewTable
                .select(ReviewTable.rating.avg())
                .where { ReviewTable.placeId eq placeId }
                .singleOrNull()
                ?.get(ReviewTable.rating.avg())
                ?.toDouble() ?: 0.0
        }

    override suspend fun getTotalReviews(placeId: Int): Int =
        newSuspendedTransaction {
            ReviewTable.selectAll()
                .where { ReviewTable.placeId eq placeId }
                .count().toInt()
        }
}