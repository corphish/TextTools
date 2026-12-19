package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.repository.FindReplaceHistoryRepository
import com.corphish.quicktools.repository.SettingsRepository
import javax.inject.Inject

/**
 * Use case to manage the history of recently used find and replace rules.
 */
class ManageHistoryUseCase @Inject constructor(
    private val historyRepository: FindReplaceHistoryRepository,
    private val settingsRepository: SettingsRepository,
) {
    /** Returns the recent entries, most recently used first. */
    fun getHistory() = historyRepository.getHistory()

    /**
     * Remembers that [rule] was just used. Does nothing if the user turned history off or there
     * is nothing to search for.
     */
    fun record(rule: FindReplaceRule) {
        if (!settingsRepository.getKeepFindReplaceHistory() || rule.find.isEmpty()) return

        historyRepository.record(rule, System.currentTimeMillis())
    }

    /** Deletes the whole history. */
    fun clear() = historyRepository.clearHistory()
}
