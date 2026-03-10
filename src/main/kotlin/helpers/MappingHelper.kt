package org.delcom.helpers

import org.delcom.data.*
import org.delcom.entities.*
import org.delcom.tables.*
import org.jetbrains.exposed.sql.ResultRow

object MappingHelper {

    fun ResultRow.toUser() = User(
        id             = this[UserTable.id].value,
        name           = this[UserTable.name],
        email          = this[UserTable.email],
        password       = this[UserTable.password],
        profilePicture = this[UserTable.profilePicture],
        createdAt      = this[UserTable.createdAt]
    )

    fun User.toUserResponse() = UserResponse(
        id             = id,
        name           = name,
        email          = email,
        profilePicture = profilePicture,
        createdAt      = createdAt
    )

    fun ResultRow.toRefreshToken() = RefreshToken(
        id        = this[RefreshTokenTable.id].value,
        userId    = this[RefreshTokenTable.userId].value,
        token     = this[RefreshTokenTable.token],
        expiresAt = this[RefreshTokenTable.expiresAt]
    )

    fun ResultRow.toPlace() = Place(
        id          = this[PlaceTable.id].value,
        name        = this[PlaceTable.name],
        description = this[PlaceTable.description],
        location    = this[PlaceTable.location],
        category    = this[PlaceTable.category],
        imageUrl    = this[PlaceTable.imageUrl],
        createdBy   = this[PlaceTable.createdBy].value,
        createdAt   = this[PlaceTable.createdAt],
        updatedAt   = this[PlaceTable.updatedAt]
    )

    fun Place.toPlaceResponse(averageRating: Double, totalReviews: Int) = PlaceResponse(
        id            = id,
        name          = name,
        description   = description,
        location      = location,
        category      = category,
        imageUrl      = imageUrl,
        averageRating = averageRating,
        totalReviews  = totalReviews,
        createdBy     = createdBy,
        createdAt     = createdAt,
        updatedAt     = updatedAt
    )

    fun ResultRow.toReview() = Review(
        id        = this[ReviewTable.id].value,
        placeId   = this[ReviewTable.placeId].value,
        userId    = this[ReviewTable.userId].value,
        rating    = this[ReviewTable.rating],
        comment   = this[ReviewTable.comment],
        createdAt = this[ReviewTable.createdAt],
        updatedAt = this[ReviewTable.updatedAt]
    )

    fun Review.toReviewResponse(userName: String) = ReviewResponse(
        id        = id,
        placeId   = placeId,
        userId    = userId,
        userName  = userName,
        rating    = rating,
        comment   = comment,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}