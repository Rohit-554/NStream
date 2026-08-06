package io.jadu.nstream.data.auth.remote

import io.jadu.nstream.core.auth.AccountResponse
import io.jadu.nstream.core.auth.ApiErrorResponse
import io.jadu.nstream.core.auth.AuthSession
import io.jadu.nstream.core.auth.EmailRequest
import io.jadu.nstream.core.auth.LoginRequest
import io.jadu.nstream.core.auth.MessageResponse
import io.jadu.nstream.core.auth.RefreshRequest
import io.jadu.nstream.core.auth.ResetPasswordRequest
import io.jadu.nstream.core.auth.SignUpRequest
import io.jadu.nstream.core.auth.TokenRequest
import io.jadu.nstream.core.content.ContentDetailsResponse
import io.jadu.nstream.core.content.ContentPageResponse
import io.jadu.nstream.core.content.ContentSummaryResponse
import io.jadu.nstream.core.content.StreamingSourceResponse
import io.jadu.nstream.core.library.ActivityRequest
import io.jadu.nstream.core.library.ApiDataResponse
import io.jadu.nstream.core.library.ApiPageResponse
import io.jadu.nstream.core.library.ViewingHistoryResponse
import io.jadu.nstream.core.library.WatchListItemResponse
import io.jadu.nstream.core.library.WatchListRequest
import io.jadu.nstream.data.auth.local.AuthTokenStorage
import io.jadu.nstream.data.auth.local.StoredAuthTokens
import io.jadu.nstream.presentation.navigation.NStreamRoute
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.cio.Response
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.http.parameters

data class NStreamApiConfiguration(
    //val baseUrl: String = "http://10.0.2.2:8080"
    val baseUrl: String = "http://localhost:8080"
)

class NStreamApiClient (
    private val httpClient: HttpClient,
    private val configuration: NStreamApiConfiguration,
    private val tokenStorage: AuthTokenStorage
){
    suspend fun signUp(request: SignUpRequest): AccountResponse = post("/api/v1/auth/signup", request)

    suspend fun login(request: LoginRequest): AuthSession {
        val session: AuthSession = post("/api/v1/auth/login", request)
        saveSession(session)
        return session
    }

    suspend fun requestVerification(request: EmailRequest): MessageResponse =
        post("/api/v1/auth/request-verification", request)

    suspend fun confirmVerification(request: TokenRequest): MessageResponse =
        post("/api/v1/auth/confirm-verification", request)


    suspend fun requestPasswordReset(request: EmailRequest): MessageResponse =
        post("/api/v1/auth/forgot-password", request)

    suspend fun resetPassword(request: ResetPasswordRequest): MessageResponse =
        post("/api/v1/auth/reset-password", request)


    suspend fun currentAccount(): AccountResponse? {
        if (tokenStorage.read() == null) return null
        var response = authenticatedGetResponse("/api/v1/me")
        if (response.status == HttpStatusCode.Unauthorized && !refreshSession()) return null
        if (response.status == HttpStatusCode.Unauthorized) response = authenticatedGetResponse("/api/v1/me")
        return if (response.status.isSuccess()) response.body() else null
    }

    suspend fun logout() {
        val refreshToken = tokenStorage.read()?.refreshToken ?: return
        post<Unit>("/api/v1/auth/logout", RefreshRequest(refreshToken), allowNoContent = true)
        tokenStorage.clear()
    }

    suspend fun listContentTitles(
        types: String = "movies,tv_series",
        region: String? = null,
        page: Int = 1
    ): ContentPageResponse =
        authenticatedGet(
            "/api/v1/content/titles",
            mapOf(
                "types" to types,
                "region" to region,
                "page" to page.toString()
            ),
        )

    suspend fun searchContent(
        query: String,
        types: String? = null
    ): List<ContentSummaryResponse>  =
        authenticatedGet(
            "/api/v1/content/search",
            mapOf(
                "query" to query,
                "types" to types
            )
        )

    suspend fun contentDetails(titleId: Long): ContentDetailsResponse =
        authenticatedGet("/api/v1/content/$titleId")

    suspend fun contentSources(
        titleId: Long,
        region: String? = null
    ): List<StreamingSourceResponse>  =
        authenticatedGet(
            "/api/v1/content/$titleId/sources",
            mapOf("region" to region)
        )

    suspend fun watchList(limit: Int = 20): List<WatchListItemResponse> =
        authenticatedGet<ApiPageResponse<WatchListItemResponse>>(
            path = "/api/v1/library/watchlist",
            queryParameters = mapOf(
                "limit" to limit.toString(),
                "offset" to "0"
            )
        ).data

    suspend fun addWatchListItem(request: WatchListRequest) : WatchListItemResponse =
        authenticatedPost<ApiDataResponse<WatchListItemResponse>>(
            "/api/v1/library/watchlist",
            request
        ).data

    suspend fun removeWatchListItem(
        titleId: Long,
        mediaType: String
    ) {
        var response = authenticatedDeleteResponse(
            path = "/api/v1/library/watchlist/$titleId",
            mapOf("mediaType" to mediaType)
        )
        if(response.status == HttpStatusCode.Unauthorized && refreshSession()){
            response =  authenticatedDeleteResponse(
                "/api/v1/library/watchlist/$titleId",
                mapOf("mediaType" to mediaType)
            )
        }

        if(!response.status.isSuccess()){
            throw response.toApiException()
        }
    }

    suspend fun viewingHistory(limit: Int = 20): List<ViewingHistoryResponse> =
        authenticatedGet<ApiPageResponse<ViewingHistoryResponse>>(
            "/api/v1/library/history",
            mapOf(
                "limit" to limit.toString(),
                "offset" to "0",
            ),
        ).data


    suspend fun recordViewingActivity(request: ActivityRequest): ViewingHistoryResponse =
        authenticatedPost<ApiDataResponse<ViewingHistoryResponse>>(
            "/api/v1/library/history",
            request
        ).data



    private suspend inline fun <reified Response> authenticatedGet(
        path: String,
        queryParameters: Map<String, String?> = emptyMap()
    ): Response {
        var response = authenticatedGetResponse(path, queryParameters)
        if(response.status == HttpStatusCode.Unauthorized && refreshSession()) {
            response = authenticatedGetResponse(path,queryParameters)
        }
        if(!response.status.isSuccess()){
            throw response.toApiException()
        }
        return response.body()
    }
    private suspend fun authenticatedGetResponse(
        path: String,
        queryParameters: Map<String, String?> = emptyMap()
    ) =
        httpClient.get(url(path)) {
            accept(ContentType.Application.Json)
            queryParameters.forEach { (key,value) ->
                if(value != null) parameter(key,value)
            }
            tokenStorage.read()?.let { header(HttpHeaders.Authorization, "Bearer ${it.accessToken}") }
        }

    private suspend fun authenticatedDeleteResponse(
        path: String,
        queryParameters: Map<String, String?> = emptyMap()
    ) = httpClient.delete(url(path)) {
        accept(ContentType.Application.Json)
        queryParameters.forEach { (key,value) ->
            if(value!=null) parameter(key,value)
        }
        tokenStorage.read()?.let { header(HttpHeaders.Authorization, "Bearer ${it.accessToken}") }
    }

    private suspend fun refreshSession() : Boolean {
        val refreshToken = tokenStorage.read()?.refreshToken ?: return false
        val response =
            httpClient.post(url("/api/v1/auth/refresh")) {
                accept(ContentType.Application.Json)
                contentType(ContentType.Application.Json)
                setBody(RefreshRequest(refreshToken))
            }
        if(!response.status.isSuccess()) {
            tokenStorage.clear()
            return false
        }
        saveSession(response.body())
        return true
    }

    private suspend inline fun <reified Response> authenticatedPost(
        path: String,
        request: Any,
    ): Response {
        var response = authenticatedPostResponse(path, request)
        if (response.status == HttpStatusCode.Unauthorized && refreshSession()) {
            response = authenticatedPostResponse(path, request)
        }
        if (!response.status.isSuccess()) {
            throw response.toApiException()
        }
        return response.body()
    }

    private suspend fun authenticatedPostResponse(
        path: String,
        request: Any,
    ) = httpClient.post(url(path)) {
        accept(ContentType.Application.Json)
        contentType(ContentType.Application.Json)
        setBody(request)
        tokenStorage.read()?.let { header(HttpHeaders.Authorization, "Bearer ${it.accessToken}") }
    }


    // fun <T> read(): T
    private suspend inline fun <reified Response> post(
        path: String,
        request: Any,
        allowNoContent: Boolean = false
    ) : Response {
        val response =
            httpClient.post(url(path)){
                accept(ContentType.Application.Json)
                contentType(ContentType.Application.Json)
                setBody(request)
            }

        if(allowNoContent && response.status == HttpStatusCode.NoContent) {
            @Suppress("UNCHECKED_CAST")
            return Unit as Response
        }

        if (!response.status.isSuccess()) {
            throw response.toApiException()
        }
        return response.body()
    }

    private suspend fun HttpResponse.toApiException(): NStreamApiException {
        val error = body<ApiErrorResponse>()
        return NStreamApiException(
            status.value,
            error.fields
                .takeIf { it.isNotEmpty() }
                ?.joinToString(separator = "\n"){it.message}
                ?: error.message
        )
    }

    private fun url(path: String): String = configuration.baseUrl.trimEnd('/') + path

    private fun saveSession(session: AuthSession) {
        tokenStorage.save(StoredAuthTokens(session.accessToken, session.refreshToken))
    }
}

class NStreamApiException(
    val statusCode: Int,
    override val message: String,
) : Exception(message)
