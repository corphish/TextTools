package com.corphish.quicktools.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.corphish.quicktools.BuildConfig
import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.repository.AppMode
import com.corphish.quicktools.repository.ContextMenuOptionsRepository
import com.corphish.quicktools.repository.SettingsRepository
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
    private val themeUseCase: ThemeUseCase,
    private val walkthroughUseCase: WalkthroughUseCase,
): ViewModel() {
    private val _prependCountryCodeEnabled = MutableStateFlow(settingsRepository.getPrependCountryCodeEnabled())
    private val _prependCountryCode = MutableStateFlow(settingsRepository.getPrependCountryCode())
    private val _prependCountryCodeIsValid = MutableStateFlow(Constants.COUNTRY_CODE_REGEX.matches(_prependCountryCode.value ?: ""))
    private val _decimalPoints = MutableStateFlow(settingsRepository.getDecimalPoints())
    private val _evalResultMode = MutableStateFlow(settingsRepository.getEvaluateResultMode())
    private val _alwaysOfferApply = MutableStateFlow(settingsRepository.getAlwaysOfferApply())
    private val _appVersionName = MutableStateFlow(BuildConfig.VERSION_NAME)
    private val _appVersionCode = MutableStateFlow(BuildConfig.VERSION_CODE)
    private val _appMode = MutableStateFlow(contextMenuOptionsRepository.getCurrentAppMode())

    val prependCountryCodeEnabled: StateFlow<Boolean> = _prependCountryCodeEnabled
    val prependCountryCode: StateFlow<String?> = _prependCountryCode
    val prependCountryCodeIsValid: StateFlow<Boolean> = _prependCountryCodeIsValid
    val decimalPoints: StateFlow<Int> = _decimalPoints
    val evalResultMode: StateFlow<Int> = _evalResultMode
    val alwaysOfferApply: StateFlow<Boolean> = _alwaysOfferApply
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
     * Sets whether Apply is offered even for text the source app reports as read-only.
     */
    fun updateAlwaysOfferApply(enabled: Boolean) {
        settingsRepository.setAlwaysOfferApply(enabled)
        _alwaysOfferApply.value = enabled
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

    fun clearAllTemplates() {
        manageTemplatesUseCase.clearAllTemplates()
    }

    /** Makes every walkthrough show again on its screen. */
    fun resetWalkthroughs() {
        walkthroughUseCase.resetAll()
    }
}