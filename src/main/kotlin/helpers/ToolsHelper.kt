package org.delcom.helpers

object ToolsHelper {

    fun now(): Long = System.currentTimeMillis()

    fun hashPassword(password: String): String {
        val md     = java.security.MessageDigest.getInstance("SHA-256")
        val digest = md.digest(password.toByteArray())
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    fun verifyPassword(plainPassword: String, hashedPassword: String): Boolean =
        hashPassword(plainPassword) == hashedPassword
}