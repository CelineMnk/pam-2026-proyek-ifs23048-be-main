package org.delcom.helpers

import org.delcom.data.AppException

object ValidatorHelper {

    fun validateEmail(email: String): Boolean =
        Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$").matches(email)

    fun validatePassword(password: String): Boolean = password.length >= 6

    fun validateRating(rating: Int): Boolean = rating in 1..5

    fun validatePlaceRequest(
        name: String, description: String,
        location: String, category: String
    ) {
        if (name.isBlank())        throw AppException(400, "Nama tempat tidak boleh kosong")
        if (description.isBlank()) throw AppException(400, "Deskripsi tidak boleh kosong")
        if (location.isBlank())    throw AppException(400, "Lokasi tidak boleh kosong")
        if (category.isBlank())    throw AppException(400, "Kategori tidak boleh kosong")

        val validCategories = listOf("Alam", "Budaya", "Kuliner", "Hiburan", "Religi")
        if (category !in validCategories)
            throw AppException(400, "Kategori harus salah satu dari: ${validCategories.joinToString()}")
    }

    fun validateReviewRequest(rating: Int, comment: String) {
        if (!validateRating(rating)) throw AppException(400, "Rating harus antara 1 sampai 5")
        if (comment.isBlank())       throw AppException(400, "Komentar tidak boleh kosong")
    }

    fun validateAuthRequest(email: String, password: String) {
        if (!validateEmail(email))       throw AppException(400, "Format email tidak valid")
        if (!validatePassword(password)) throw AppException(400, "Password minimal 6 karakter")
    }
}