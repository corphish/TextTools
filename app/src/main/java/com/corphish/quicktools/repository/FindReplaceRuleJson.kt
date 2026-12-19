package com.corphish.quicktools.repository

import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceRule
import org.json.JSONObject

/**
 * JSON form of a [FindReplaceRule], shared by the stores that persist rules.
 *
 * Options are read with defaults, so entries saved before an option existed still load.
 */
internal object FindReplaceRuleJson {
    /** Writes [rule] into a new JSON object. */
    fun toJson(rule: FindReplaceRule): JSONObject = JSONObject().apply {
        put("find", rule.find)
        put("replace", rule.replace)
        put("ignoreCase", rule.options.ignoreCase)
        put("wholeWord", rule.options.wholeWord)
        put("useRegex", rule.options.useRegex)
    }

    /** Reads a rule written by [toJson]. */
    fun fromJson(json: JSONObject) = FindReplaceRule(
        find = json.getString("find"),
        replace = json.optString("replace", ""),
        options = FindOptions(
            ignoreCase = json.optBoolean("ignoreCase", false),
            wholeWord = json.optBoolean("wholeWord", false),
            useRegex = json.optBoolean("useRegex", false),
        ),
    )
}
