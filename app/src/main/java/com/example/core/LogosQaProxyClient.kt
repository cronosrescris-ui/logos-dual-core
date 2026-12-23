package com.example.core

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Optional HTTPS-only external proxy client for "Ask AI about Logos Dual".
 *
 * Security guarantees:
 * - Zero hardcoded API keys anywhere in client code.
 * - Reads LOGOS_QA_ENDPOINT safely from BuildConfig only if configured via .env.
 * - Refuses non-HTTPS URLs, blank strings, and malformed URIs cleanly.
 * - Designed to fall back transparently to the offline deterministic local KB.
 */
object LogosQaProxyClient {

    sealed class ProxyResult {
        data class Success(val answer: String, val citations: List<String>) : ProxyResult()
        data class Failure(val reason: String) : ProxyResult()
    }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    /** Reads BuildConfig.LOGOS_QA_ENDPOINT via reflection so builds succeed even when commented out in .env.example. */
    fun configuredBuildEndpoint(): String {
        return runCatching {
            val field = BuildConfig::class.java.getField("LOGOS_QA_ENDPOINT")
            (field.get(null) as? String)?.trim().orEmpty()
        }.getOrDefault("")
    }

    fun validateEndpointUrl(rawUrl: String): Pair<Boolean, String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false to "No proxy URL configured (running offline local KB)."
        if (!trimmed.startsWith("https://")) return false to "Only HTTPS proxy endpoints are accepted (http:// refused)."
        return try {
            val uri = URI(trimmed)
            if (uri.scheme != "https" || uri.host.isNullOrBlank()) {
                false to "Malformed HTTPS proxy URL."
            } else {
                true to "Valid HTTPS proxy endpoint."
            }
        } catch (_: Exception) {
            false to "Invalid URL syntax."
        }
    }

    suspend fun queryProxy(endpointUrl: String, question: String): ProxyResult =
        withContext(Dispatchers.IO) {
            val (valid, msg) = validateEndpointUrl(endpointUrl)
            if (!valid) return@withContext ProxyResult.Failure(msg)

            val payload = JSONObject()
                .put("question", question.trim())
                .put("mode", "logos-dual-grounded")
                .toString()

            val request = Request.Builder()
                .url(endpointUrl.trim())
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .header("Accept", "application/json")
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    val bodyText = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext ProxyResult.Failure("Proxy returned HTTP ${response.code}.")
                    }
                    val json = JSONObject(bodyText)
                    val answer = json.optString("answer", "").trim()
                    if (answer.isEmpty()) {
                        return@withContext ProxyResult.Failure("Proxy response missing non-empty \"answer\" field.")
                    }
                    val citationsArr = json.optJSONArray("citations")
                    val citations = buildList {
                        if (citationsArr != null) {
                            for (i in 0 until citationsArr.length()) {
                                val c = citationsArr.optString(i, "").trim()
                                if (c.isNotEmpty()) add(c)
                            }
                        }
                    }
                    ProxyResult.Success(answer, citations)
                }
            } catch (e: Exception) {
                ProxyResult.Failure("Proxy unreachable (${e.javaClass.simpleName}). Switched back to local deterministic KB.")
            }
        }
}
