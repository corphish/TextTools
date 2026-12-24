package com.corphish.quicktools.data

/**
 * Where the app's color comes from, as chosen by the user.
 */
sealed interface ThemeColor {
    /** A new random color for every app session and every tool launch. The default. */
    data object Random : ThemeColor

    /**
     * A color the user picked, used on every screen.
     *
     * @property hue Hue of the color in degrees.
     */
    data class Custom(val hue: Float) : ThemeColor

    /**
     * The system's Material You color, used on every screen. It is read from the system whenever
     * it is shown, so it follows the wallpaper. Colors are random where the system has none.
     */
    data object MaterialYou : ThemeColor
}
