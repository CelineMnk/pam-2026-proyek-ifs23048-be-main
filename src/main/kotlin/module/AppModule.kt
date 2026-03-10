package org.delcom.module

import org.delcom.dao.*
import org.delcom.repositories.*
import org.delcom.services.*
import org.koin.dsl.module

val appModule = module {

    // ─── DAO ──────────────────────────────────────────────────────────────────
    single<UserDAO>         { UserDAOImpl() }
    single<RefreshTokenDAO> { RefreshTokenDAOImpl() }
    single<PlaceDAO>        { PlaceDAOImpl() }
    single<ReviewDAO>       { ReviewDAOImpl() }

    // ─── Repositories ─────────────────────────────────────────────────────────
    single<IUserRepository>         { UserRepository(get()) }
    single<IRefreshTokenRepository> { RefreshTokenRepository(get()) }
    single<IPlaceRepository>        { PlaceRepository(get(), get()) }
    single<IReviewRepository>       { ReviewRepository(get(), get(), get()) }

    // ─── Services ─────────────────────────────────────────────────────────────
    single { AuthService(get(), get()) }
    single { UserService(get()) }
    single { PlaceService(get()) }
    single { ReviewService(get()) }
}