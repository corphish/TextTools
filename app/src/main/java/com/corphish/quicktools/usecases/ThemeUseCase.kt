package com.corphish.quicktools.usecases

import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.ThemeColor
import com.corphish.quicktools.repository.ThemeRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/**
 * Resolves the theme inputs for a screen.
 *
 * Hue rules:
 * - A color the user picked, or Material You, is used everywhere. The theme reads the Material You
 *   hue from the system itself. Otherwise, colors are random:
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

    /** The user's color choice. */
    val themeColor: StateFlow<ThemeColor>
        get() = themeRepository.themeColor

    /**
     * Persists the user's color choice and applies it to the app's own screens.
     *
     * @param color The choice.
     * @param hue Hue in degrees the choice stands for right now; for [ThemeColor.Random], the
     * random one to use for this session.
     */
    fun setColor(color: ThemeColor, hue: Float) {
        themeRepository.setThemeColor(color)
        themeRepository.setSessionHue(hue)
    }

    /** Returns the hue for a newly launched tool: the user's own, or else a fresh random one. */
    fun newToolHue(): Float =
        (themeRepository.themeColor.value as? ThemeColor.Custom)?.hue ?: themeRepository.randomHue()
}
