package com.corphish.quicktools.repository

import android.content.Context
import androidx.core.content.edit
import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

/**
 * [FindReplaceHistoryRepository] that keeps the history as JSON in SharedPreferences.
 */
class FindReplaceHistoryRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : FindReplaceHistoryRepository {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getHistory(): List<FindReplaceHistoryEntry> {
        val array = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            FindReplaceHistoryEntry(
                rule = FindReplaceRuleJson.fromJson(obj),
                usedAt = obj.optLong("usedAt", 0L),
            )
        }
    }

    override fun record(rule: FindReplaceRule, usedAt: Long) {
        val entries = listOf(FindReplaceHistoryEntry(rule, usedAt)) +
            getHistory().filter { it.rule != rule }

        val array = JSONArray()
        entries.take(FindReplaceHistoryRepository.MAX_ENTRIES).forEach { entry ->
            array.put(
                JSONObject().apply {
                    put("usedAt", entry.usedAt)
                    val json = FindReplaceRuleJson.toJson(entry.rule)
                    json.keys().forEach { put(it, json.get(it)) }
                }
            )
        }
        prefs.edit { putString(KEY, array.toString()) }
    }

    override fun clearHistory() {
        prefs.edit { remove(KEY) }
    }

    private companion object {
        const val PREFS_NAME = "find_replace_history"
        const val KEY = "history"
    }
}
