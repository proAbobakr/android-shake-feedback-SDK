package com.feedbacksdk

import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * HTTP Client for sending feedback to the Spring API
 */
class FeedbackApiClient(private val baseUrl: String) {

    companion object {
        private const val TAG = "FeedbackApiClient"
        private const val CONNECT_TIMEOUT = 10000 // 10 seconds
        private const val READ_TIMEOUT = 10000 // 10 seconds
    }

    /**
     * Send feedback to the API
     * @param feedback The feedback data to send
     * @param appVersion Optional app version
     * @return True if successful, false otherwise
     */
    suspend fun sendFeedback(feedback: FeedbackData, appVersion: String? = null): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/api/v1/feedback")
                val connection = url.openConnection() as HttpURLConnection

                connection.apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "application/json")
                    connectTimeout = CONNECT_TIMEOUT
                    readTimeout = READ_TIMEOUT
                    doOutput = true
                }

                // Build JSON payload
                val jsonPayload = JSONObject().apply {
                    put("type", feedback.type)
                    put("message", feedback.message)
                    put("email", feedback.email ?: JSONObject.NULL)
                    put("triggerSource", feedback.triggerSource)
                    put("timestamp", feedback.timestamp)
                    put("deviceInfo", getDeviceInfo())
                    put("appVersion", appVersion ?: "unknown")
                }

                Log.d(TAG, "Sending feedback to: $url")
                Log.d(TAG, "Payload: $jsonPayload")

                // Write request body
                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(jsonPayload.toString())
                    writer.flush()
                }

                // Read response
                val responseCode = connection.responseCode
                Log.d(TAG, "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_CREATED ||
                    responseCode == HttpURLConnection.HTTP_OK) {
                    val response = BufferedReader(InputStreamReader(connection.inputStream)).use { reader ->
                        reader.readText()
                    }
                    Log.d(TAG, "Success: $response")
                    true
                } else {
                    val errorResponse = BufferedReader(InputStreamReader(connection.errorStream ?: connection.inputStream)).use { reader ->
                        reader.readText()
                    }
                    Log.e(TAG, "Error response: $errorResponse")
                    false
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error sending feedback", e)
                false
            }
        }
    }

    /**
     * Check API health
     * @return True if API is healthy, false otherwise
     */
    suspend fun checkHealth(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL("$baseUrl/api/v1/feedback/health")
                val connection = url.openConnection() as HttpURLConnection

                connection.apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT
                    readTimeout = READ_TIMEOUT
                }

                val responseCode = connection.responseCode
                responseCode == HttpURLConnection.HTTP_OK
            } catch (e: Exception) {
                Log.e(TAG, "Error checking health", e)
                false
            }
        }
    }

    /**
     * Get device information
     */
    private fun getDeviceInfo(): String {
        return buildString {
            append("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            append(", Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        }
    }
}
