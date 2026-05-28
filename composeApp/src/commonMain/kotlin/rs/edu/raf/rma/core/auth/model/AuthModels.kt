package rs.edu.raf.rma.core.auth.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignupRequest(
    @SerialName("full_name")
    val fullName: String,
    val username: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class AuthResponse(
    @SerialName("access_token")
    val accessToken: String,

    @SerialName("expires_in")
    val expiresIn: Long,

    val user: AuthUserApiModel
)

@Serializable
data class AuthUserApiModel(
    val id: Int,
    val username: String,

    @SerialName("full_name")
    val fullName: String
)