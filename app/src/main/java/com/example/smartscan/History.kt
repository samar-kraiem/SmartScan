package com.example.smartscan

import android.content.Context
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Garde les 20 derniers résumés dans la mémoire du téléphone
object History {

    fun load(context: Context): List<Pair<String, String>> {
        val prefs = context.getSharedPreferences("history", Context.MODE_PRIVATE)
        val array = JSONArray(prefs.getString("items", "[]"))
        return (0 until array.length()).map {
            val item = array.getJSONArray(it)
            item.getString(0) to item.getString(1)
        }
    }

    fun add(context: Context, summary: String) {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date())
        val items = (listOf(date to summary) + load(context)).take(20)

        val array = JSONArray()
        items.forEach { array.put(JSONArray().put(it.first).put(it.second)) }

        context.getSharedPreferences("history", Context.MODE_PRIVATE)
            .edit().putString("items", array.toString()).apply()
    }
}