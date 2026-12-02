package com.example.lockguard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SecurityLog {
    private const val PREFS = "lockguard_events"
    private const val KEY = "events"

    @Synchronized
    fun add(context: Context, message: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = try { JSONArray(prefs.getString(KEY, "[]")) } catch (_: Exception) { JSONArray() }
        val item = JSONObject()
            .put("message", message)
            .put("timestamp", System.currentTimeMillis())
            .put("time", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))
        val updated = JSONArray()
        updated.put(item)
        // Keep the most recent 100 events.
        for (i in 0 until minOf(old.length(), 99)) updated.put(old.getJSONObject(i))
        prefs.edit().putString(KEY, updated.toString()).apply()
    }

    fun read(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val array = try { JSONArray(prefs.getString(KEY, "[]")) } catch (_: Exception) { JSONArray() }
        if (array.length() == 0) return "No security events recorded yet."
        return buildString {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                append(item.optString("time")).append(" — ")
                    .append(item.optString("message")).append("\n")
            }
        }
    }
}
