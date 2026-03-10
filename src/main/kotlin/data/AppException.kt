package org.delcom.data

class AppException(
    val statusCode: Int,
    override val message: String
) : Exception(message)