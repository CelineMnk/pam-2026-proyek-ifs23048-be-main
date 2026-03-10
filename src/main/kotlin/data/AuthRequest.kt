package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class AuthRequest(
    val name: String = "",
    val email: String,
    val password: String
)

@Serializable
data class RefreshTokenRequest(
    val refreshToken: String
)