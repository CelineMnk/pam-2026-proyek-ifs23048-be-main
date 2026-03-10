package org.delcom

import org.delcom.data.*
import org.delcom.helpers.ContHelper.getUserId
import org.delcom.services.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.koin.ktor.ext.inject

fun Application.configureRouting() {

    val authService   by inject<AuthService>()
    val userService   by inject<UserService>()
    val placeService  by inject<PlaceService>()
    val reviewService by inject<ReviewService>()

    routing {

        // ─── ROOT ─────────────────────────────────────────────────────────────
        get("/") { call.respond(DataResponse<Unit>(success = true, message = "Wisata API is running!"))
        }

        // ─── AUTH ─────────────────────────────────────────────────────────────
        route("/auth") {

            post("/register") {
                val request = call.receive<AuthRequest>()
                val result  = authService.register(request)
                call.respond(HttpStatusCode.Created, DataResponse(true, "Registrasi berhasil", result))
            }

            post("/login") {
                val request = call.receive<AuthRequest>()
                val result  = authService.login(request)
                call.respond(DataResponse(true, "Login berhasil", result))
            }

            post("/refresh") {
                val request = call.receive<RefreshTokenRequest>()
                val result  = authService.refresh(request)
                call.respond(DataResponse(true, "Token diperbarui", result))
            }

            authenticate {
                post("/logout") {
                    val userId = call.getUserId()
                    authService.logout(userId)
                    call.respond(DataResponse<Unit>(true, "Logout berhasil"))
                }
            }
        }

        // ─── USER ─────────────────────────────────────────────────────────────
        authenticate {
            route("/users") {

                get("/me") {
                    val userId = call.getUserId()
                    val result = userService.getProfile(userId)
                    call.respond(DataResponse(true, "Profil berhasil diambil", result))
                }

                put("/me") {
                    val userId  = call.getUserId()
                    val request = call.receive<UserRequest>()
                    val result  = userService.updateProfile(userId, request.name, request.profilePicture)
                    call.respond(DataResponse(true, "Profil berhasil diperbarui", result))
                }
            }
        }

        // ─── PLACES ───────────────────────────────────────────────────────────
        route("/places") {

            // Publik - tidak butuh token
            get {
                val category = call.request.queryParameters["category"]
                val search   = call.request.queryParameters["search"]
                val result   = when {
                    !search.isNullOrBlank()   -> placeService.search(search)
                    !category.isNullOrBlank() -> placeService.getByCategory(category)
                    else                      -> placeService.getAll()
                }
                call.respond(DataResponse(true, "Data berhasil diambil", result))
            }

            get("/{id}") {
                val id     = call.parameters["id"]?.toIntOrNull()
                    ?: throw AppException(400, "ID tidak valid")
                val result = placeService.getById(id)
                call.respond(DataResponse(true, "Detail berhasil diambil", result))
            }

            get("/{id}/reviews") {
                val id     = call.parameters["id"]?.toIntOrNull()
                    ?: throw AppException(400, "ID tidak valid")
                val result = reviewService.getByPlace(id)
                call.respond(DataResponse(true, "Review berhasil diambil", result))
            }

            // Butuh token
            authenticate {

                get("/my") {
                    val userId = call.getUserId()
                    val result = placeService.getMyPlaces(userId)
                    call.respond(DataResponse(true, "Data berhasil diambil", result))
                }

                post {
                    val userId  = call.getUserId()
                    val request = call.receive<PlaceRequest>()
                    val result  = placeService.create(request, userId)
                    call.respond(HttpStatusCode.Created, DataResponse(true, "Tempat wisata berhasil ditambahkan", result))
                }

                put("/{id}") {
                    val userId  = call.getUserId()
                    val id      = call.parameters["id"]?.toIntOrNull()
                        ?: throw AppException(400, "ID tidak valid")
                    val request = call.receive<PlaceRequest>()
                    val result  = placeService.update(id, request, userId)
                    call.respond(DataResponse(true, "Tempat wisata berhasil diperbarui", result))
                }

                delete("/{id}") {
                    val userId = call.getUserId()
                    val id     = call.parameters["id"]?.toIntOrNull()
                        ?: throw AppException(400, "ID tidak valid")
                    placeService.delete(id, userId)
                    call.respond(DataResponse<Unit>(true, "Tempat wisata berhasil dihapus"))
                }
            }
        }

        // ─── REVIEWS ──────────────────────────────────────────────────────────
        authenticate {
            route("/reviews") {

                get("/my") {
                    val userId = call.getUserId()
                    val result = reviewService.getMyReviews(userId)
                    call.respond(DataResponse(true, "Review berhasil diambil", result))
                }

                post {
                    val userId  = call.getUserId()
                    val request = call.receive<ReviewRequest>()
                    val result  = reviewService.create(request, userId)
                    call.respond(DataResponse<Unit>(true, "Review berhasil dihapus"))
                }

                put("/{id}") {
                    val userId  = call.getUserId()
                    val id      = call.parameters["id"]?.toIntOrNull()
                        ?: throw AppException(400, "ID tidak valid")
                    val request = call.receive<ReviewRequest>()
                    val result  = reviewService.update(id, request, userId)
                    call.respond(DataResponse<Unit>(true, "Logout berhasil"))
                }

                delete("/{id}") {
                    val userId = call.getUserId()
                    val id     = call.parameters["id"]?.toIntOrNull()
                        ?: throw AppException(400, "ID tidak valid")
                    reviewService.delete(id, userId)
                    call.respond(DataResponse<Unit>(true, "Review berhasil dihapus"))
                }
            }
        }
    }
}