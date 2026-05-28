package rs.edu.raf.rma.movies.profile


import de.jensklingenberg.ktorfit.http.GET
import rs.edu.raf.rma.core.auth.model.AuthUserApiModel

interface ProfileApi {

    @GET("me")
    suspend fun getMe(): AuthUserApiModel
}