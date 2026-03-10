package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class UserRequest(
    val name: String,
    val profilePicture: String? = null
)