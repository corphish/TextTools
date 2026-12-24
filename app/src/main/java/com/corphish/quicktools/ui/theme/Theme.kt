package com.corphish.quicktools.ui.theme

import android.app.Activity
import android.os.Build
import android.view.View
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.corphish.quicktools.data.ThemeColor
import com.corphish.quicktools.viewmodels.ThemeViewModel
import com.tabotabo.ui.color.ColorChoice
import com.tabotabo.ui.color.Hue
import com.tabotabo.ui.color.HueState
import com.tabotabo.ui.color.rememberHueState
import com.tabotabo.ui.layout.TabotaboDimensions
import com.tabotabo.ui.theme.SystemBarsAppearance
import com.tabotabo.ui.theme.TabotaboTheme
import kotlin.random.Random

/**
 * App dimensions: Tabotabo's defaults with narrower side margins between the content and the
 * screen edges (16dp in portrait and 32dp in landscape on a typical phone, instead of 32dp and
 * 60dp), and one 16dp corner radius for rounded elements (cards, dialogs, buttons, text fields,
 * bottom sheet; pills keep Tabotabo's fully round shape).
 */
private val AppDimensions = TabotaboDimensions(
    portraitMarginFraction = 0.04f,
    landscapeMarginFraction = 0.08f,
    buttonCorner = 16.dp,
    cardCorner = 16.dp,
)

/**
 * Hue state of the enclosing [QuickToolsTheme], e.g. for color settings. Changing it recolors the
 * screen it is on; to keep the change and recolor the app's other screens, it has to be reported
 * to the settings.
 */
val LocalHueState = staticCompositionLocalOf<HueState> {
    error("LocalHueState is only available inside QuickToolsTheme")
}

/**
 * App theme for activities. Reads the appearance and color for the hosting activity from
 * [ThemeViewModel] and applies them through [QuickToolsTheme], using a single [HueState] that
 * follows the [viewModel] and, for Material You, the system.
 *
 * Requires a Hilt entry point (`@AndroidEntryPoint`) activity; previews should use
 * [QuickToolsTheme] directly.
 *
 * @param viewModel Source of the theme inputs, scoped to the hosting activity.
 * @param content Screen content.
 */
@Composable
fun AppTheme(
    viewModel: ThemeViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val appearance by viewModel.appearance.collectAsState()
    val hue by viewModel.hue.collectAsState()
    val themeColor by viewModel.themeColor.collectAsState()
    val choice = colorChoiceFor(themeColor, hue, systemMaterialYouChoice())
    // One HueState for the whole lifetime, so light/dark switches keep the same colors
    val hueState = remember { HueState(Hue(hue)).apply { show(choice, hue) } }

    LaunchedEffect(choice, hue) { hueState.show(choice, hue) }

    QuickToolsTheme(
        darkTheme = appearance.isDark ?: isSystemInDarkTheme(),
        hueState = hueState,
        content = content
    )
}

/** Always picks 0, so [HueState.shuffle] with no minimum distance keeps the current hue. */
private object NoRandomness : Random() {
    override fun nextBits(bitCount: Int) = 0
}

/**
 * What a screen shows for the user's color choice.
 *
 * @param themeColor The user's choice.
 * @param hue Hue of the screen in degrees, used unless the choice is Material You.
 * @param materialYou The system's Material You color, or null when it has none.
 * @return [materialYou] if chosen and available, a custom choice if [hue] is the one the user
 * picked, or else random.
 */
internal fun colorChoiceFor(themeColor: ThemeColor, hue: Float, materialYou: ColorChoice.Fixed?): ColorChoice = when {
    themeColor == ThemeColor.MaterialYou && materialYou != null -> materialYou
    themeColor == ThemeColor.Custom(hue) -> ColorChoice.Custom(Hue(hue))
    else -> ColorChoice.Random
}

/** The setting to save for this choice. Material You is the only fixed color the app offers. */
internal fun ColorChoice.toThemeColor(): ThemeColor = when (this) {
    ColorChoice.Random -> ThemeColor.Random
    is ColorChoice.Custom -> ThemeColor.Custom(hue.degrees)
    is ColorChoice.Fixed -> ThemeColor.MaterialYou
}

/**
 * Shows [choice], which is also what color settings name.
 *
 * @param randomHue Hue in degrees to show for a random [choice]; the others have their own.
 */
internal fun HueState.show(choice: ColorChoice, randomHue: Float) {
    if (choice != ColorChoice.Random) {
        select(choice)
    } else {
        hue = Hue(randomHue)
        // Setting a hue makes it a custom one. Only a shuffle makes it random, so shuffle by nothing
        shuffle(NoRandomness, minDistance = 0f)
    }
}

/**
 * Tabotabo-based theme without app state, usable from previews. Provides [hueState] as
 * [LocalHueState] and uses the app's narrower screen margins.
 *
 * @param darkTheme Whether to use the dark scheme.
 * @param hueState Hue the color scheme is built from.
 * @param content Screen content.
 */
@Composable
fun QuickToolsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    hueState: HueState = rememberHueState(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val activity = LocalActivity.current
    val systemBars = remember(view, activity) {
        if (view.isInEditMode || activity == null) null else systemBarsAppearance(activity, view)
    }

    TabotaboTheme(
        darkTheme = darkTheme,
        hueState = hueState,
        dimensions = AppDimensions,
        systemBars = systemBars,
    ) {
        CompositionLocalProvider(LocalHueState provides hueState, content = content)
    }
}

/**
 * Matches the system bar icons to the scheme. Below API 35 (no enforced edge-to-edge) the status
 * bar is also filled with the background color.
 *
 * @param activity Activity whose window is styled.
 * @param view Any view in that window.
 */
private fun systemBarsAppearance(activity: Activity, view: View) = SystemBarsAppearance { colors ->
    val window = activity.window
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        @Suppress("DEPRECATION")
        window.statusBarColor = colors.background.toArgb()
    }
    WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars = !colors.isDark
        isAppearanceLightNavigationBars = !colors.isDark
    }
}
