package org.delcom

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.github.cdimascio.dotenv.dotenv
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import org.delcom.data.AppException
import org.delcom.data.ErrorResponse
import org.delcom.helpers.DatabaseHelper
import org.delcom.module.appModule
import org.koin.ktor.plugin.Koin

fun main(args: Array<String>): Unit =
    io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {

    val env      = dotenv { ignoreIfMissing = true }
    val secret   = env["JWT_SECRET"]
    val issuer   = env["JWT_ISSUER"]
    val audience = env["JWT_AUDIENCE"]

    // ─── Koin DI ──────────────────────────────────────────────────────────────
    install(Koin) {
        modules(appModule)
    }

    // ─── Database ─────────────────────────────────────────────────────────────
    DatabaseHelper.init()

    // ─── JSON Serialization ───────────────────────────────────────────────────
    install(ContentNegotiation) {
        json(Json {
            prettyPrint        = true
            isLenient          = true
            ignoreUnknownKeys  = true
        })
    }

    // ─── JWT Auth ─────────────────────────────────────────────────────────────
    install(Authentication) {
        jwt {
            realm = "wisata-app"
            verifier(
                JWT.require(Algorithm.HMAC256(secret))
                    .withIssuer(issuer)
                    .withAudience(audience)
                    .build()
            )
            validate { credential ->
                if (credential.payload.getClaim("userId").asInt() != null)
                    JWTPrincipal(credential.payload)
                else null
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse(message = "Token tidak valid atau sudah kadaluarsa")
                )
            }
        }
    }

    // ─── Error Handling ───────────────────────────────────────────────────────
    install(StatusPages) {
        exception<AppException> { call, cause ->
            call.respond(
                HttpStatusCode.fromValue(cause.statusCode),
                ErrorResponse(message = cause.message ?: "Terjadi kesalahan")
            )
        }
        exception<Throwable> { call, cause ->
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse(message = cause.message ?: "Terjadi kesalahan pada server")
            )
        }
    }

    // ─── Routing ──────────────────────────────────────────────────────────────
    configureRouting()
}