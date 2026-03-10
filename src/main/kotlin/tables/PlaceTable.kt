package org.delcom.tables

import org.jetbrains.exposed.dao.id.IntIdTable

object PlaceTable : IntIdTable("places") {
    val name        = varchar("name", 255)
    val description = text("description")
    val location    = varchar("location", 255)
    val category    = varchar("category", 100) // "Alam", "Budaya", "Kuliner", "Hiburan", "Religi"
    val imageUrl    = varchar("image_url", 500).nullable()
    val createdBy   = reference("created_by", UserTable)
    val createdAt   = long("created_at")
    val updatedAt   = long("updated_at")
}