package org.delcom.tables

import org.jetbrains.exposed.dao.id.IntIdTable

object ReviewTable : IntIdTable("reviews") {
    val placeId   = reference("place_id", PlaceTable)
    val userId    = reference("user_id", UserTable)
    val rating    = integer("rating")   // 1–5
    val comment   = text("comment")
    val createdAt = long("created_at")
    val updatedAt = long("updated_at")
}
