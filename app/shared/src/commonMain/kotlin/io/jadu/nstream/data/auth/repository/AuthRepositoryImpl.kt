package io.jadu.nstream.data.auth.repository

import io.jadu.nstream.data.auth.remote.NStreamApiClient
import io.jadu.nstream.core.auth.AccountResponse
import io.jadu.nstream.core.auth.AuthSession
import io.jadu.nstream.core.auth.EmailRequest
import io.jadu.nstream.core.auth.LoginRequest
import io.jadu.nstream.core.auth.MessageResponse
import io.jadu.nstream.core.auth.ResetPasswordRequest
import io.jadu.nstream.core.auth.SignUpRequest
import io.jadu.nstream.core.auth.TokenRequest
import io.jadu.nstream.domain.auth.AuthRepository

class AuthRepositoryImpl(
    val apiClient: NStreamApiClient
) : AuthRepository {
    override suspend fun signUp(
        email: String,
        password: String
    ): AccountResponse = apiClient.signUp(SignUpRequest(email, password))

    override suspend fun login(
        email: String,
        password: String
    ): AuthSession = apiClient.login(LoginRequest(email, password))

    override suspend fun requestVerification(email: String): MessageResponse =
        apiClient.requestVerification(
            EmailRequest(email)
        )

    override suspend fun confirmVerification(token: String): MessageResponse =
        apiClient.confirmVerification(TokenRequest(token))


    override suspend fun requestPasswordReset(email: String): MessageResponse =
        apiClient.requestPasswordReset(EmailRequest(email))



    override suspend fun resetPassword(
        token: String,
        password: String
    ): MessageResponse = apiClient.resetPassword(ResetPasswordRequest(token, password))

    override suspend fun currentAccount(): AccountResponse? = apiClient.currentAccount()

    override suspend fun logout() = apiClient.logout()

}
