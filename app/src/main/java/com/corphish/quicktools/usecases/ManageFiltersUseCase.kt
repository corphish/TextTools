package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.functions.TextFunctions
import com.corphish.quicktools.repository.FindReplaceFilterRepository
import java.util.UUID
import javax.inject.Inject

/**
 * Outcome of saving or renaming a filter.
 */
enum class FilterResult {
    /** The change was made. */
    SAVED,

    /** The name is empty or only whitespace. */
    BLANK_NAME,

    /** Another filter already has the name, ignoring case. */
    DUPLICATE_NAME,

    /** There is nothing to search for. */
    EMPTY_FIND,

    /** The search text is a regular expression that is malformed. */
    INVALID_PATTERN,

    /** There is no filter with the given id. */
    NOT_FOUND,
}

/**
 * Use case to manage the saved find and replace filters.
 */
class ManageFiltersUseCase @Inject constructor(
    private val filterRepository: FindReplaceFilterRepository,
    private val textFunctions: TextFunctions,
) {
    /** Returns the saved filters, oldest first. */
    fun getFilters() = filterRepository.getFilters()

    /**
     * Saves [rule] as a new filter called [name]. Surrounding whitespace in the name is dropped.
     *
     * @return [FilterResult.SAVED], or why the filter was not saved.
     */
    fun save(name: String, rule: FindReplaceRule): FilterResult {
        val trimmed = name.trim()
        val problem = validateName(trimmed, ignoredId = null) ?: validateRule(rule)
        if (problem != null) return problem

        filterRepository.saveFilter(FindReplaceFilter(UUID.randomUUID().toString(), trimmed, rule))
        return FilterResult.SAVED
    }

    /**
     * Renames the filter with [id]. Keeping its own name, whatever the case, is allowed.
     *
     * @return [FilterResult.SAVED], or why the filter was not renamed.
     */
    fun rename(id: String, name: String): FilterResult {
        val filter = filterRepository.getFilters().firstOrNull { it.id == id } ?: return FilterResult.NOT_FOUND
        val trimmed = name.trim()
        validateName(trimmed, ignoredId = id)?.let { return it }

        filterRepository.updateFilter(filter.copy(name = trimmed))
        return FilterResult.SAVED
    }

    /** Deletes the filter with [id]. */
    fun delete(id: String) = filterRepository.deleteFilter(id)

    /** Deletes every saved filter. */
    fun clearAll() = filterRepository.clearAllFilters()

    private fun validateName(name: String, ignoredId: String?): FilterResult? = when {
        name.isEmpty() -> FilterResult.BLANK_NAME
        filterRepository.getFilters().any { it.id != ignoredId && it.name.equals(name, ignoreCase = true) } ->
            FilterResult.DUPLICATE_NAME
        else -> null
    }

    private fun validateRule(rule: FindReplaceRule): FilterResult? = when {
        rule.find.isEmpty() -> FilterResult.EMPTY_FIND
        textFunctions.validatePattern("", rule.find, rule.replace, rule.options).findError != null ->
            FilterResult.INVALID_PATTERN
        else -> null
    }
}
