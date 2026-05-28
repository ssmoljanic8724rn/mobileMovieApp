package rs.edu.raf.rma.core.auth.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import rs.edu.raf.rma.core.auth.AuthApi
import rs.edu.raf.rma.core.auth.createAuthApi
import rs.edu.raf.rma.core.auth.repository.AuthRepository
import rs.edu.raf.rma.core.auth.repository.AuthRepositoryImpl
import rs.edu.raf.rma.movies.authscreen.AuthViewModel
import rs.edu.raf.rma.movies.profile.ProfileApi
import rs.edu.raf.rma.movies.profile.createProfileApi
import rs.edu.raf.rma.movies.root.RootViewModel
import rs.edu.raf.rma.networking.di.Qualifiers

val authFeatureModule = module {

    single<AuthApi> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(Qualifiers.Unauthenticated))
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .createAuthApi()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(
            authApi = get(),
            authStore = get()
        )
    }

    single<ProfileApi> {
        Ktorfit.Builder()
            .httpClient(get<HttpClient>(Qualifiers.Authenticated))
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .createProfileApi()
    }

    viewModelOf(::AuthViewModel)
    viewModelOf(::RootViewModel)
}