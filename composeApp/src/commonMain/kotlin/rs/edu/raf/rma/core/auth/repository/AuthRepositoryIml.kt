package rs.edu.raf.rma.core.auth.repository

import kotlinx.coroutines.flow.StateFlow
import rs.edu.raf.rma.core.auth.AuthApi
import rs.edu.raf.rma.core.auth.model.LoginRequest
import rs.edu.raf.rma.core.auth.model.SignupRequest
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val authStore: AuthStore
) : AuthRepository {

    override val authState: StateFlow<AuthState>
        get() = authStore.authState

    override suspend fun login(username: String, password: String) {
        val response = authApi.login(
            LoginRequest(
                username = username,
                password = password
            )
        )

        authStore.setAccessToken(response.accessToken)
    }

    override suspend fun signup(
        fullName: String,
        username: String,
        password: String
    ) {
        val response = authApi.signup(
            SignupRequest(
                fullName = fullName,
                username = username,
                password = password
            )
        )

        authStore.setAccessToken(response.accessToken)
    }

    override suspend fun logout() {
        authStore.clearAuthData()
    }
}