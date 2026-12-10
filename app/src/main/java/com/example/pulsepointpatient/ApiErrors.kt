package com.example.pulsepointpatient

import org.json.JSONObject
import retrofit2.Response

/** Turns an error answer from the API into a sentence a person can read. */
object ApiErrors {

    fun message(response: Response<*>, fallback: String): String {
        val raw: String? = try {
            response.errorBody()?.string()
        } catch (e: Exception) {
            null
        }

        if (raw.isNullOrBlank()) return fallback

        return try {
            val json = JSONObject(raw)
            when {
                // Our own answers look like { "message": "..." }
                json.has("message") -> json.getString("message")

                // ASP.NET validation answers look like { "errors": { "Field": ["..."] } }
                json.has("errors") -> {
                    val errors = json.getJSONObject("errors")
                    val firstKey = errors.keys().asSequence().firstOrNull()
                    if (firstKey != null) errors.getJSONArray(firstKey).getString(0) else fallback
                }

                else -> fallback
            }
        } catch (e: Exception) {
            fallback
        }
    }
}
