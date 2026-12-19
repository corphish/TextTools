package com.corphish.quicktools.repository

import android.content.Context
import androidx.core.content.edit
import com.corphish.quicktools.data.FindReplaceFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

/**
 * [FindReplaceFilterRepository] that keeps the filters as JSON in SharedPreferences.
 */
class FindReplaceFilterRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : FindReplaceFilterRepository {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getFilters(): List<FindReplaceFilter> {
        val array = JSONArray(prefs.getString(KEY, "[]") ?: "[]")
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            FindReplaceFilter(
                id = obj.getString("id"),
                name = obj.getString("name"),
                rule = FindReplaceRuleJson.fromJson(obj),
            )
        }
    }

    override fun saveFilter(filter: FindReplaceFilter) {
        saveList(getFilters() + filter)
    }

    override fun updateFilter(filter: FindReplaceFilter) {
        saveList(getFilters().map { if (it.id == filter.id) filter else it })
    }

    override fun deleteFilter(id: String) {
        saveList(getFilters().filter { it.id != id })
    }

    override fun clearAllFilters() {
        prefs.edit { remove(KEY) }
    }

    private fun saveList(filters: List<FindReplaceFilter>) {
        val array = JSONArray()
        filters.forEach { filter ->
            array.put(
                JSONObject().apply {
                    put("id", filter.id)
                    put("name", filter.name)
                    // The rule's fields sit next to the id and the name
                    val rule = FindReplaceRuleJson.toJson(filter.rule)
                    rule.keys().forEach { put(it, rule.get(it)) }
                }
            )
        }
        prefs.edit { putString(KEY, array.toString()) }
    }

    private companion object {
        const val PREFS_NAME = "find_replace_filters"
        const val KEY = "filters"
    }
}
