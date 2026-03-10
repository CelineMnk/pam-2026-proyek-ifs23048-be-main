package org.delcom.helpers

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.github.cdimascio.dotenv.dotenv
import org.delcom.tables.*
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseHelper {

    private val env = dotenv { ignoreIfMissing = true }

    fun init() {
        val host = env["DB_HOST"]
        val port = env["DB_PORT"]
        val name = env["DB_NAME"]

        val config = HikariConfig()
        config.driverClassName      = "org.postgresql.Driver"
        config.jdbcUrl              = "jdbc:postgresql://$host:$port/$name"
        config.username             = env["DB_USER"]
        config.password             = env["DB_PASSWORD"]
        config.maximumPoolSize      = 10
        config.isAutoCommit         = false
        config.transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        config.validate()

        Database.connect(HikariDataSource(config))

        transaction {
            SchemaUtils.create(
                UserTable,
                RefreshTokenTable,
                PlaceTable,
                ReviewTable
            )
        }
    }
}