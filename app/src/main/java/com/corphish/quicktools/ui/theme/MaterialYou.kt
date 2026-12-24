package com.corphish.quicktools.ui.theme

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import com.corphish.quicktools.R
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.toHue

/** Id of the Material You option among the color choices. */
private const val MATERIAL_YOU_ID = "material_you"

/**
 * The system's current Material You color as a color choice. It follows the wallpaper.
 *
 * @return The choice, or null below Android 12 and while the system color is gray.
 */
@Composable
fun systemMaterialYouChoice(): ColorChoice.Fixed? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    // Middle tone of the palette the system takes its primary color from, in light and dark alike
    return materialYouChoice(
        accent = colorResource(android.R.color.system_accent1_500),
        label = stringResource(R.string.color_material_you),
    )
}

/**
 * The Material You choice for a system color.
 *
 * @param accent The system color; only its hue is used.
 * @param label Name of the choice.
 * @return The choice, or null when [accent] is gray (e.g. a monochrome system theme): it has no hue
 * then, and would come out as red.
 */
internal fun materialYouChoice(accent: Color, label: String): ColorChoice.Fixed? {
    val isGray = accent.red == accent.green && accent.green == accent.blue
    return if (isGray) null else ColorChoice.Fixed(MATERIAL_YOU_ID, accent.toHue(), label)
}
