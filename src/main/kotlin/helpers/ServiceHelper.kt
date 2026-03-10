package org.delcom.helpers

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.github.cdimascio.dotenv.dotenv
import java.security.SecureRandom
import java.util.*

object ServiceHelper {

    private val env       = dotenv { ignoreIfMissing = true }
    private val secret    = env["JWT_SECRET"]
    private val issuer    = env["JWT_ISSUER"]
    private val audience  = env["JWT_AUDIENCE"]
    private val algorithm = Algorithm.HMAC256(secret)

    fun generateAccessToken(userId: Int): String =
        JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withExpiresAt(Date(System.currentTimeMillis() + 15 * 60 * 1000)) // 15 menit
            .sign(algorithm)

    fun generateRefreshToken(): String {
        val bytes = ByteArray(64)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    fun refreshTokenExpiresAt(): Long =
        System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000 // 7 hari
}