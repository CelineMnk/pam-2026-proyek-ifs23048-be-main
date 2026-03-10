package org.delcom.entities

data class Place(
    val id: Int,
    val name: String,
    val description: String,
    val location: String,
    val category: String,
    val imageUrl: String?,
    val createdBy: Int,
    val createdAt: Long,
    val updatedAt: Long
)