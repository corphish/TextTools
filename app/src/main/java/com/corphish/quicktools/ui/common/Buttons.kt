package com.corphish.quicktools.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tabotabo.ui.theme.TabotaboTheme

/** Size of icons shown inside buttons and icon actions. */
private val ButtonIconSize = 20.dp

/**
 * Icon sized for a button's leading/trailing slot or an `IconAction`.
 *
 * @param icon Drawable resource of the icon.
 * @param contentDescription Accessibility label; null when the button already has a label.
 * @param tint Icon color; defaults to the surrounding content color.
 */
@Composable
fun ButtonIcon(
    @DrawableRes icon: Int,
    contentDescription: String? = null,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painterResource(icon),
        contentDescription = contentDescription,
        modifier = Modifier.size(ButtonIconSize),
        tint = tint
    )
}


/** Border width of [PillIconButton]. */
private val PillIconButtonBorderWidth = 2.dp

/** Minimum height of [PillIconButton], which keeps it tappable while staying small. */
private val PillIconButtonMinHeight = 48.dp

/** Alpha of a disabled [PillIconButton]. */
private const val PILL_ICON_BUTTON_DISABLED_ALPHA = 0.4f

/**
 * Small, fully rounded outlined button holding just an icon, for secondary actions that should
 * not compete with the screen's main ones. It is as wide as its [modifier] makes it, with the
 * icon centered.
 *
 * @param icon Drawable resource of the icon.
 * @param contentDescription Accessibility label of the button.
 * @param onClick Called when tapped.
 * @param modifier Modifier for the button.
 * @param enabled Whether the button reacts to taps; a disabled one is dimmed.
 * @param active Whether to tint it in the primary color, e.g. while the options it opens are on.
 */
@Composable
fun PillIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
) {
    val colors = TabotaboTheme.colors
    val shape = CircleShape
    val contentColor by animateColorAsState(if (active) colors.primary else colors.accent, label = "pillIconContent")
    val borderColor by animateColorAsState(if (active) colors.primary else colors.outline, label = "pillIconBorder")

    Box(
        modifier = modifier
            .heightIn(min = PillIconButtonMinHeight)
            .alpha(if (enabled) 1f else PILL_ICON_BUTTON_DISABLED_ALPHA)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .border(PillIconButtonBorderWidth, borderColor, shape)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        ButtonIcon(icon, tint = contentColor)
    }
}
