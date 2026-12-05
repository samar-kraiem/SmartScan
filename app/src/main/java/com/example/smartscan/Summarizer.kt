package com.example.smartscan

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Summarizer {
    private const val MODEL = "gemini-3.5-flash-lite"

    fun summarize(text: String): String {
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
        val prompt = "Résume ce document en français, en quelques points clairs :\n\n$text"

        // Construit la requête au format attendu par Gemini
        val part = JSONObject().put("text", prompt)
        val content = JSONObject().put("parts", JSONArray().put(part))
        val body = JSONObject().put("contents", JSONArray().put(content))

        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
            connection.outputStream.use { it.write(body.toString().toByteArray()) }

            val code = connection.responseCode
            if (code != 200) {
                val error = connection.errorStream?.bufferedReader()?.readText()
                throw Exception("Code $code : $error")
            }

            // Lit le texte du résumé dans la réponse
            val response = connection.inputStream.bufferedReader().readText()
            val parts = JSONObject(response).getJSONArray("candidates")
                .getJSONObject(0).getJSONObject("content").getJSONArray("parts")
            return (0 until parts.length()).joinToString("") { parts.getJSONObject(it).optString("text") }
        } finally {
            connection.disconnect()
        }
    }
}
