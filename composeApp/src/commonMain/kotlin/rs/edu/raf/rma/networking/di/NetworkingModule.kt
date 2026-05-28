package rs.edu.raf.rma.networking.di

import de.jensklingenberg.ktorfit.Ktorfit
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.SetupRequest
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.component.inject
import org.koin.dsl.module
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.networking.MoviesApi
import rs.edu.raf.rma.networking.createMoviesApi

val networkingModule = module {

    single {
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            isLenient = true
        }
    }

    single<HttpClient>(Qualifiers.Unauthenticated) {
        HttpClient {
            install(ContentNegotiation) {
                json(
                    json = get<Json>()
                )
            }

            defaultRequest {
                contentType(ContentType.Application.Json)
            }

            install(Logging) {
                level = LogLevel.ALL

                logger = object : Logger {
                    override fun log(message: String) {
                        Napier.d(message, tag = "HTTP")
                    }
                }
            }
        }
    }

    single<HttpClient>(Qualifiers.Authenticated) {

        val authStoreLazy: Lazy<AuthStore> = inject()

        HttpClient {

            install(ContentNegotiation) {
                json(
                    json = get<Json>()
                )
            }

            defaultRequest {
                contentType(ContentType.Application.Json)
            }

            install(Logging) {
                level = LogLevel.ALL

                logger = object : Logger {
                    override fun log(message: String) {
                        Napier.d(message, tag = "HTTP")
                    }
                }
            }

            installAuthPlugin(authStoreLazy)
        }
    }

    single<MoviesApi> {
        Ktorfit.Builder()
            .httpClient(
                get<HttpClient>(Qualifiers.Authenticated)
            )
            .baseUrl("https://rma.finlab.rs/")
            .build()
            .createMoviesApi()
    }
}

private fun HttpClientConfig<*>.installAuthPlugin(
    authStoreLazy: Lazy<AuthStore>,
) = install(createClientPlugin("AuthPlugin") {

    on(SetupRequest) { request ->

        val authStore = authStoreLazy.value

        when (val authState = authStore.authState.value) {

            is AuthState.Authenticated -> {
                request.header(
                    key = HttpHeaders.Authorization,
                    value = "Bearer ${authState.data.accessToken}"
                )
            }

            AuthState.Unauthenticated -> Unit
        }
    }

    on(Send) { request ->
        val originalCall = proceed(request)

        if (originalCall.response.status == HttpStatusCode.Unauthorized) {
            val authStore = authStoreLazy.value
            authStore.clearAuthData()
        }

        originalCall
    }
})