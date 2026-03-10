package org.delcom.entities

data class RefreshToken(
    val id: Int,
    val userId: Int,
    val token: String,
    val expiresAt: Long
)
