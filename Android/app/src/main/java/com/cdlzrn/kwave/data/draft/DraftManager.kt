package com.cdlzrn.kwave.data.draft

import android.content.Context
import org.json.JSONArray

class DraftManager(context: Context) {

    private val prefs = context.getSharedPreferences("draft_post", Context.MODE_PRIVATE)

    fun saveDraft(photos: List<String>, description: String, group: String) {
        prefs.edit()
            .putString("photos", JSONArray(photos).toString())
            .putString("description", description)
            .putString("group", group)
            .apply()
    }

    fun loadDraft(): DraftData {
        val photosJson = prefs.getString("photos", null)
        val photos = if (photosJson != null) {
            val arr = JSONArray(photosJson)
            (0 until arr.length()).map { arr.getString(it) }
        } else emptyList()
        val description = prefs.getString("description", "") ?: ""
        val group = prefs.getString("group", "") ?: ""
        return DraftData(photos, description, group)
    }

    fun hasDraft(): Boolean {
        return prefs.contains("photos") || (prefs.getString("description", "")?.isNotBlank() == true)
    }

    fun clearDraft() {
        prefs.edit().clear().apply()
    }

    data class DraftData(
        val photos: List<String>,
        val description: String,
        val group: String
    )
}
