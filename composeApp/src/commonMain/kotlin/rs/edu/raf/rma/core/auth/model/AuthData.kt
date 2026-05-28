package rs.edu.raf.rma.core.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthData(
    val accessToken: String? = null
) {
    companion object {
        fun empty(): AuthData = AuthData(
            accessToken = null
        )
    }
}