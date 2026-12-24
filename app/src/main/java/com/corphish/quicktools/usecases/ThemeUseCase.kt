package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.repository.ThemeRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * Resolves the theme inputs for a screen.
 *
 * Hue rules:
 * - A hue the user picked is used everywhere, in every launch. Without one, colors are random:
 * - The app's own screens (main, settings, on-boarding, simulation) share one session hue.
 * - Every tool launched with text to process gets its own random hue.
 */
class ThemeUseCase @Inject constructor(
    private val themeRepository: ThemeRepository
) {
    /** The user's appearance choice. */
    val appearance: StateFlow<Appearance>
        get() = themeRepository.appearance

    /** Persists the user's appearance choice. */
    fun setAppearance(appearance: Appearance) {
        themeRepository.setAppearance(appearance)
    }

    /** Hue shared by the app's own screens for this session. */
    val sessionHue: StateFlow<Float>
        get() = themeRepository.sessionHue

    /** Hue the user picked for the whole app, or null when colors are random. */
    val customHue: StateFlow<Float?>
        get() = themeRepository.customHue

    /**
     * Applies a color the user chose in the settings to the app's own screens.
     *
     * @param degrees Hue to use from now on.
     * @param isCustom Whether to keep the hue for future launches and tools too. When false it is
     * a random one, which only lasts for this session.
     */
    fun setHue(degrees: Float, isCustom: Boolean) {
        themeRepository.setCustomHue(degrees.takeIf { isCustom })
        themeRepository.setSessionHue(degrees)
    }

    /** Returns the hue for a newly launched tool: the user's own, or else a fresh random one. */
    fun newToolHue(): Float = themeRepository.customHue.value ?: themeRepository.randomHue()
}
