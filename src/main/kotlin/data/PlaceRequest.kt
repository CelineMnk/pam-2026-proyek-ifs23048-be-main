package org.delcom.data

import kotlinx.serialization.Serializable

@Serializable
data class PlaceRequest(
    val name: String,
    val description: String,
    val location: String,
    val category: String,       // "Alam", "Budaya", "Kuliner", "Hiburan", "Religi"
    val imageUrl: String? = null
)