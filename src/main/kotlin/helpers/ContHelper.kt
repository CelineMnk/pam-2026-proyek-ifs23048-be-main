package org.delcom.helpers

import org.delcom.data.AppException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.auth.*

object ContHelper {

    fun ApplicationCall.getUserId(): Int {
        val principal = principal<JWTPrincipal>()
            ?: throw AppException(HttpStatusCode.Unauthorized.value, "Token tidak valid")
        return principal.payload.getClaim("userId").asInt()
            ?: throw AppException(HttpStatusCode.Unauthorized.value, "User tidak ditemukan di token")
    }
}