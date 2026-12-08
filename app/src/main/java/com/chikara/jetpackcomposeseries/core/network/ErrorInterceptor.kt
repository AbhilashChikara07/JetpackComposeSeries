package com.chikara.jetpackcomposeseries.core.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorInterceptor(
    private val gson: Gson = Gson()
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = try {
            chain.proceed(chain.request())
        } catch (e: ApiException) {
            throw e
        } catch (_: SocketTimeoutException) {
            throw ApiException(message = "Request timed out. Please try again.")
        } catch (_: UnknownHostException) {
            throw ApiException(message = "No internet connection or host unreachable.")
        } catch (e: IOException) {
            throw ApiException(message = e.localizedMessage ?: "Network error occurred.")
        }

        if (!response.isSuccessful) {
            val statusCode = response.code
            val rawBody = runCatching { response.body?.string() }.getOrNull()
            response.close()
            throw ApiException(
                code = statusCode,
                message = buildErrorMessage(statusCode, response.message, rawBody)
            )
        }

        return response
    }

    private fun buildErrorMessage(
        code: Int,
        httpMessage: String,
        rawBody: String?
    ): String {
        val parsedServerMessage = rawBody
            ?.takeIf { it.isNotBlank() }
            ?.let { body ->
                runCatching {
                    val json = gson.fromJson(body, JsonObject::class.java)
                    json?.get("status_message")?.asString
                        ?: json?.get("message")?.asString
                }.getOrNull()
            }

        if (!parsedServerMessage.isNullOrBlank()) {
            return "Error $code: $parsedServerMessage"
        }

        return when (code) {
            401 -> "Unauthorized (401): Invalid or missing API key."
            403 -> "Forbidden (403): Access denied."
            404 -> "Not found (404): Requested resource was not found."
            in 500..599 -> "Server error ($code): Please try again later."
            else -> "Error $code: ${httpMessage.ifBlank { "Request failed" }}"
        }
    }
}
