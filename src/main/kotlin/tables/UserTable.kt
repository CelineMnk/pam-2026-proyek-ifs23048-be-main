package org.delcom.tables

import org.jetbrains.exposed.dao.id.IntIdTable

object UserTable : IntIdTable("users") {
    val name           = varchar("name", 255)
    val email          = varchar("email", 255).uniqueIndex()
    val password       = varchar("password", 255)
    val profilePicture = varchar("profile_picture", 500).nullable()
    val createdAt      = long("created_at")
}