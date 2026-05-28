package rs.edu.raf.rma.core.auth

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import rs.edu.raf.rma.core.auth.model.AuthResponse
import rs.edu.raf.rma.core.auth.model.AuthUserApiModel
import rs.edu.raf.rma.core.auth.model.LoginRequest
import rs.edu.raf.rma.core.auth.model.SignupRequest

interface AuthApi {

    @POST("auth/signup")
    suspend fun signup(
        @Body request: SignupRequest
    ): AuthResponse

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): AuthResponse

}