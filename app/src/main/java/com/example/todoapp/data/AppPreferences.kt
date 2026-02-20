package com.example.todoapp.data

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, LANG_SYSTEM) ?: LANG_SYSTEM
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var sortOrder: String
        get() = prefs.getString(KEY_SORT_ORDER, SORT_DATE_DESC) ?: SORT_DATE_DESC
        set(value) = prefs.edit().putString(KEY_SORT_ORDER, value).apply()

    companion object {
        private const val KEY_LANGUAGE   = "language"
        private const val KEY_SORT_ORDER = "sort_order"

        const val LANG_SYSTEM  = "system"
        const val LANG_RUSSIAN = "ru"
        const val LANG_ENGLISH = "en"

        const val SORT_DATE_DESC  = "date_desc"
        const val SORT_DATE_ASC   = "date_asc"
        const val SORT_ALPHA_ASC  = "alpha_asc"
        const val SORT_ALPHA_DESC = "alpha_desc"
        const val SORT_IMPORTANCE = "importance"
        const val SORT_URGENCY    = "urgency"
    }
}
