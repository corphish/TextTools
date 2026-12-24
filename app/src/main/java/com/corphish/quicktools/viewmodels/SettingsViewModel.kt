package com.corphish.quicktools.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.corphish.quicktools.BuildConfig
import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.data.ThemeColor
import com.corphish.quicktools.repository.AppMode
import com.corphish.quicktools.repository.ContextMenuOptionsRepository
import com.corphish.quicktools.repository.SettingsRepository
import com.corphish.quicktools.usecases.ManageFiltersUseCase
import com.corphish.quicktools.usecases.ManageHistoryUseCase
import com.corphish.quicktools.usecases.ManageTemplatesUseCase
import com.corphish.quicktools.usecases.ThemeUseCase
import com.corphish.quicktools.usecases.WalkthroughUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val contextMenuOptionsRepository: ContextMenuOptionsRepository,
    private val manageTemplatesUseCase: ManageTemplatesUseCase,
    private val manageFiltersUseCase: ManageFiltersUseCase,
    private val manageHistoryUseCase: ManageHistoryUseCase,
    private val themeUseCase: ThemeUseCase,
    private val walkthroughUseCase: WalkthroughUseCase,
): ViewModel() {
    private val _prependCountryCodeEnabled = MutableStateFlow(settingsRepository.getPrependCountryCodeEnabled())
    private val _prependCountryCode = MutableStateFlow(settingsRepository.getPrependCountryCode())
    private val _prependCountryCodeIsValid = MutableStateFlow(Constants.COUNTRY_CODE_REGEX.matches(_prependCountryCode.value ?: ""))
    private val _decimalPoints = MutableStateFlow(settingsRepository.getDecimalPoints())
    private val _evalResultMode = MutableStateFlow(settingsRepository.getEvaluateResultMode())
    private val _keepFindReplaceHistory = MutableStateFlow(settingsRepository.getKeepFindReplaceHistory())
    private val _appVersionName = MutableStateFlow(BuildConfig.VERSION_NAME)
    private val _appVersionCode = MutableStateFlow(BuildConfig.VERSION_CODE)
    private val _appMode = MutableStateFlow(contextMenuOptionsRepository.getCurrentAppMode())

    val prependCountryCodeEnabled: StateFlow<Boolean> = _prependCountryCodeEnabled
    val prependCountryCode: StateFlow<String?> = _prependCountryCode
    val prependCountryCodeIsValid: StateFlow<Boolean> = _prependCountryCodeIsValid
    val decimalPoints: StateFlow<Int> = _decimalPoints
    val evalResultMode: StateFlow<Int> = _evalResultMode
    val keepFindReplaceHistory: StateFlow<Boolean> = _keepFindReplaceHistory
    val appVersionName: StateFlow<String> = _appVersionName
    val appVersionCode: StateFlow<Int> = _appVersionCode
    val appMode: StateFlow<AppMode> = _appMode

    /** The user's appearance choice (light, dark or system). */
    val appearance: StateFlow<Appearance> = themeUseCase.appearance

    fun updatePrependCountryCodeEnabled(enabled: Boolean) {
        settingsRepository.setPrependCountryCodeEnabled(enabled)
        _prependCountryCodeEnabled.value = enabled
    }

    fun updatePrependCountryCode(code: String) {
        val match = Constants.COUNTRY_CODE_REGEX.matches(code)
        _prependCountryCode.value = code

        if (match) {
            settingsRepository.setPrependCountryCode(code)
            _prependCountryCodeIsValid.value = true
        } else {
            _prependCountryCodeIsValid.value = false
        }
    }

    /**
     * Should be called when activity is exiting to finalise the country code prepend
     * enabled setting.
     * Ideally, we turn off country code prepend enabled if the country code is invalid.
     */
    fun invalidateCountryCodePrependSetting() {
        if (!_prependCountryCodeIsValid.value) {
            updatePrependCountryCodeEnabled(false)
            settingsRepository.setPrependCountryCode("")
        }
    }

    fun updateDecimalPoints(count: Int) {
        settingsRepository.setDecimalPoints(count)
        _decimalPoints.value = count
    }

    fun updateEvaluateResultMode(mode: Int) {
        settingsRepository.setEvaluateResultMode(mode)
        _evalResultMode.value = mode
    }

    /**
     * Sets whether the find and replace rules that were used are remembered as recent history.
     * Turning it off keeps what was already remembered; deleting it is a separate action.
     */
    fun updateKeepFindReplaceHistory(enabled: Boolean) {
        settingsRepository.setKeepFindReplaceHistory(enabled)
        _keepFindReplaceHistory.value = enabled
    }

    /** Deletes every saved find and replace filter and the recent history. */
    fun clearSavedFindReplace() {
        manageFiltersUseCase.clearAll()
        manageHistoryUseCase.clear()
    }

    fun updateAppMode(mode: AppMode) {
        viewModelScope.launch {
            contextMenuOptionsRepository.setCurrentAppMode(mode)
            _appMode.value = mode
        }
    }

    /**
     * Persists the [appearance] choice; every open screen picks it up through its theme.
     */
    fun updateAppearance(appearance: Appearance) {
        themeUseCase.setAppearance(appearance)
    }

    /**
     * Persists the [color] choice, whose current hue is [hue] degrees; every open screen picks it
     * up through its theme.
     */
    fun updateColor(color: ThemeColor, hue: Float) {
        themeUseCase.setColor(color, hue)
    }

    fun clearAllTemplates() {
        manageTemplatesUseCase.clearAllTemplates()
    }

    /** Makes every walkthrough show again on its screen. */
    fun resetWalkthroughs() {
        walkthroughUseCase.resetAll()
    }
}