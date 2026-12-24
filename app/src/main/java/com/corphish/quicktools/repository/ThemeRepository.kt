package com.corphish.quicktools.repository

import com.corphish.quicktools.data.Appearance
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository for the app's theme state: the persisted [Appearance] and custom hue, and the in-memory
 * hue shared by every screen of the current app session.
 */
interface ThemeRepository {
    /** The user's appearance choice, persisted across launches. */
    val appearance: StateFlow<Appearance>

    /** Persists [appearance] and publishes it to [ThemeRepository.appearance]. */
    fun setAppearance(appearance: Appearance)

    /**
     * Hue (in degrees) the user picked for the whole app, persisted across launches, or null when
     * colors are random.
     */
    val customHue: StateFlow<Float?>

    /** Persists [degrees] as the [customHue], or goes back to random colors when null. */
    fun setCustomHue(degrees: Float?)

    /**
     * Hue (in degrees) shared by the app's own screens for this process. A fresh app launch
     * starts it from the [customHue], or from a new random hue when there is none.
     */
    val sessionHue: StateFlow<Float>

    /** Replaces the [sessionHue] with [degrees]. */
    fun setSessionHue(degrees: Float)

    /** Returns a new random hue in degrees, unrelated to the [sessionHue]. */
    fun randomHue(): Float
}
