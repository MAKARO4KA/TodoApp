package com.example.todoapp.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TagRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("tags_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val defaultTags: List<Tag> = Tag.getDefaultTags()

    fun getAllTags(): List<Tag> = defaultTags + getCustomTags()

    fun getCustomTags(): List<Tag> {
        val json = prefs.getString(KEY_CUSTOM_TAGS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Tag>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addCustomTag(tag: Tag) {
        val current = getCustomTags().toMutableList()
        current.add(tag.copy(isBuiltIn = false))
        saveCustomTags(current)
    }

    fun deleteCustomTag(tagId: String) {
        saveCustomTags(getCustomTags().filter { it.id != tagId })
    }

    fun getTagsByIds(ids: List<String>): List<Tag> =
        ids.mapNotNull { id -> getAllTags().find { it.id == id } }

    private fun saveCustomTags(tags: List<Tag>) {
        prefs.edit().putString(KEY_CUSTOM_TAGS, gson.toJson(tags)).apply()
    }

    companion object {
        private const val KEY_CUSTOM_TAGS = "custom_tags"
    }
}
