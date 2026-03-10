package org.delcom.tables

import org.jetbrains.exposed.dao.id.IntIdTable

object RefreshTokenTable : IntIdTable("refresh_tokens") {
    val userId    = reference("user_id", UserTable)
    val token     = varchar("token", 500).uniqueIndex()
    val expiresAt = long("expires_at")
}