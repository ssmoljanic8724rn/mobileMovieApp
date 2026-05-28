package rs.edu.raf.rma.core.auth.repository

import kotlinx.coroutines.flow.StateFlow
import rs.edu.raf.rma.core.auth.model.AuthState

interface AuthRepository {
    val authState: StateFlow<AuthState>

    suspend fun login(username: String, password: String)

    suspend fun signup(
        fullName: String,
        username: String,
        password: String
    )

    suspend fun logout()
}