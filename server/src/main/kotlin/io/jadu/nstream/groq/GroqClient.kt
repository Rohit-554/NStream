package io.jadu.nstream.groq

import io.jadu.nstream.config.ServerConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class GroqModel { FAST, ADVANCED }

sealed interface GroqResult {
    data class Success(val text: String) : GroqResult
    data object RateLimited : GroqResult
    data object Unavailable : GroqResult
}

class GroqClient(
    private val config: ServerConfig,
    private val http: HttpClient = createHttpClient()
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun complete(
        model: GroqModel,
        systemPrompt: String,
        userPrompt: String
    ): GroqResult =
        try {
            val response =
                http.post("${config.groqBaseUrl.trimEnd('/')}/chat/completions") {
                    header(HttpHeaders.Authorization, "Bearer ${config.groqApiKey}")
                    contentType(ContentType.Application.Json)
                    setBody(
                        json.encodeToString(
                            serializer = GroqChatRequest.serializer(),
                            value = GroqChatRequest(
                                model = modelName(model),
                                messages = listOf(GroqMessage("system", systemPrompt), GroqMessage("user", content = userPrompt))
                            )
                        )
                    )
                }
            when(response.status) {
                HttpStatusCode.OK ->
                    json
                        .decodeFromString<GroqChatResponse>(response.bodyAsText())
                        .choices
                        .firstOrNull()
                        ?.message ?.content
                        ?.takeIf { it.isNotBlank() }
                        ?.let(GroqResult::Success) ?: GroqResult.Unavailable

                HttpStatusCode.TooManyRequests -> GroqResult.RateLimited
                else -> GroqResult.Unavailable
            }
        } catch (e: Exception) {
            GroqResult.Unavailable
        }


    private fun modelName(model: GroqModel): String =
        when(model) {
            GroqModel.FAST -> config.groqFastModel
            GroqModel.ADVANCED -> config.groqAdvanceModel
        }

    companion object {
        private fun createHttpClient() =
            HttpClient(CIO){
                install(HttpTimeout){
                    requestTimeoutMillis = 12_000
                    connectTimeoutMillis = 3_000
                    socketTimeoutMillis = 12_000
                }
            }
    }

}

@Serializable
private data class  GroqChatRequest(
    val model: String,
    val messages: List<GroqMessage>
)

@Serializable
private data class GroqMessage(
    val role: String,
    val content: String
)

@Serializable
private data class GroqChatResponse(
    val choices: List<GroqChoice> = emptyList()
)

@Serializable
private data class GroqChoice(
    val message: GroqMessage
)