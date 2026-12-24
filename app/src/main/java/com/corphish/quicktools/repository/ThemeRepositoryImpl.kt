package com.corphish.quicktools.repository

import android.content.Context
import androidx.core.content.edit
import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.ThemeColor
import com.corphish.quicktools.functions.ThemeFunctions
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * [ThemeRepository] backed by the app's SharedPreferences (appearance, color) and memory (session hue).
 * Bound as a singleton so every activity in the process sees the same state.
 */
class ThemeRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
    private val themeFunctions: ThemeFunctions,
) : ThemeRepository {
    private val _appearanceKey = "appearance"
    private val _customHueKey = "custom_hue"
    private val _materialYouKey = "material_you"

    private val _sharedPreferenceManager = context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)

    private val _appearance = MutableStateFlow(
        Appearance.fromName(_sharedPreferenceManager.getString(_appearanceKey, null))
    )
    private val _themeColor = MutableStateFlow(readThemeColor())
    private val _sessionHue = MutableStateFlow(
        (_themeColor.value as? ThemeColor.Custom)?.hue ?: themeFunctions.randomHue()
    )

    override val appearance: StateFlow<Appearance> = _appearance
    override val themeColor: StateFlow<ThemeColor> = _themeColor
    override val sessionHue: StateFlow<Float> = _sessionHue

    override fun setAppearance(appearance: Appearance) {
        _sharedPreferenceManager.edit {
            putString(_appearanceKey, appearance.name)
        }
        _appearance.value = appearance
    }

    override fun setThemeColor(color: ThemeColor) {
        _sharedPreferenceManager.edit {
            putBoolean(_materialYouKey, color == ThemeColor.MaterialYou)
            if (color is ThemeColor.Custom) putFloat(_customHueKey, color.hue) else remove(_customHueKey)
        }
        _themeColor.value = color
    }

    override fun setSessionHue(degrees: Float) {
        _sessionHue.value = degrees
    }

    override fun randomHue() = themeFunctions.randomHue()

    /** Reads the stored color choice; [ThemeColor.Random] when nothing has been chosen yet. */
    private fun readThemeColor(): ThemeColor = when {
        _sharedPreferenceManager.getBoolean(_materialYouKey, false) -> ThemeColor.MaterialYou
        _sharedPreferenceManager.contains(_customHueKey) ->
            ThemeColor.Custom(_sharedPreferenceManager.getFloat(_customHueKey, 0f))
        else -> ThemeColor.Random
    }
}
