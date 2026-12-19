package com.corphish.quicktools.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.corphish.quicktools.R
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


/** Corner radius of [CheckButton]. */
private val CheckButtonCornerRadius = 16.dp

/** Border width of [CheckButton]. */
private val CheckButtonBorderWidth = 2.dp

/** Minimum height of [CheckButton], which keeps it comfortably tappable. */
private val CheckButtonMinHeight = 48.dp

/**
 * Checkbox drawn as a full-width rounded button. Unchecked it has a normal outline and text;
 * checked it has a primary outline and text and a tick at its end. The text is bold and
 * left-aligned in both states, and the tick's space is always reserved, so toggling does not
 * shift it.
 *
 * @param text Label of the option.
 * @param checked Whether the option is on.
 * @param onCheckedChange Called with the new state when tapped.
 * @param modifier Modifier for the button.
 */
@Composable
fun CheckButton(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TabotaboTheme.colors
    val shape = RoundedCornerShape(CheckButtonCornerRadius)
    val contentColor by animateColorAsState(if (checked) colors.primary else colors.accent, label = "checkButtonContent")
    val borderColor by animateColorAsState(if (checked) colors.primary else colors.outlineStrong, label = "checkButtonBorder")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CheckButtonMinHeight)
            .clip(shape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
            .border(CheckButtonBorderWidth, borderColor, shape)
            .padding(horizontal = TabotaboTheme.dimensions.spacing.l),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = TabotaboTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            textAlign = TextAlign.Start,
            modifier = Modifier
                .weight(1f)
                .padding(end = TabotaboTheme.dimensions.spacing.m),
        )
        // Always laid out, only hidden, so the text never moves
        Icon(
            painterResource(R.drawable.ic_done),
            contentDescription = null,
            modifier = Modifier
                .size(ButtonIconSize)
                .alpha(if (checked) 1f else 0f),
            tint = contentColor,
        )
    }
}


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
    val contentColor by animateColorAsState(if (active) colors.primary else colors.accent, label = "pillIconContent")
    val borderColor by animateColorAsState(if (active) colors.primary else colors.outline, label = "pillIconBorder")

    Box(
        modifier = modifier
            .heightIn(min = PillIconButtonMinHeight)
            .alpha(if (enabled) 1f else PILL_ICON_BUTTON_DISABLED_ALPHA)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .border(CheckButtonBorderWidth, borderColor, CircleShape)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        ButtonIcon(icon, tint = contentColor)
    }
}

/**
 * Full-width, fully rounded outlined button with a bold primary label, for dismissing or
 * confirming a small surface such as a bottom sheet.
 *
 * @param text Label of the button.
 * @param onClick Called when tapped.
 * @param modifier Modifier for the button.
 */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = TabotaboTheme.colors.primary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CheckButtonMinHeight)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .border(CheckButtonBorderWidth, primary, CircleShape)
            .padding(horizontal = TabotaboTheme.dimensions.spacing.l),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = TabotaboTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = primary,
            textAlign = TextAlign.Center,
        )
    }
}
