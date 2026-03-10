package org.delcom.entities

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val profilePicture: String?,
    val createdAt: Long
)