package com.jaydeyron.jsontoenv

import org.json.JSONException
import org.json.JSONObject

object Converter {

    fun jsonToEnv(input: String): String {
        if (input.isBlank()) {
            return "# Enter valid JSON to convert to .env format"
        }

        return try {
            val json = JSONObject(input)
            val result = StringBuilder()

            json.keys().asSequence()
                .toList()
                .sorted()
                .forEach { key ->
                    val value = json[key]
                    appendEnvLine(key, value, result)
                }

            if (result.isEmpty()) {
                "# No valid top-level key-value pairs found"
            } else {
                result.toString().trim()
            }

        } catch (e: JSONException) {
            "# Error: ${e.message ?: "Invalid JSON"}"
        } catch (e: Exception) {
            "# Error: ${e.message ?: "Unexpected error occurred"}"
        }
    }

    private fun appendEnvLine(key: String, value: Any?, result: StringBuilder) {
        if (value == null) return

        val envValue = when (value) {
            is String -> value
            else -> value.toString()
        }

        result.append("$key=$envValue;")
    }

}