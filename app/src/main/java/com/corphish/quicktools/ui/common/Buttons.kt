package com.corphish.quicktools.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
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
import com.tabotabo.ui.button.PrimaryButton as TabotaboPrimaryButton
import com.tabotabo.ui.button.SecondaryButton as TabotaboSecondaryButton
import com.tabotabo.ui.button.TabotaboButtonColors
import com.tabotabo.ui.button.TabotaboButtonDefaults
import com.tabotabo.ui.theme.TabotaboTheme

/** Size of icons shown inside buttons and icon actions. */
private val ButtonIconSize = 20.dp

/** Corner shape shared by the app's buttons, taken from the theme's card corner. */
@Composable
private fun appButtonShape() = RoundedCornerShape(TabotaboTheme.dimensions.cardCorner)

/**
 * Tabotabo's [TabotaboPrimaryButton] text overload, with the app's corner radius.
 *
 * @param text Button label.
 * @param onClick Called when the button is clicked.
 * @param modifier Modifier for the button.
 * @param enabled Whether the button can be clicked.
 * @param leadingIcon Optional icon before the label.
 * @param trailingIcon Optional icon after the label.
 * @param colors Button colors.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    colors: TabotaboButtonColors = TabotaboButtonDefaults.primaryColors(),
) {
    TabotaboPrimaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        shape = appButtonShape(),
    ) {
        ButtonLabel(text, leadingIcon, trailingIcon)
    }
}

/**
 * Tabotabo's [TabotaboSecondaryButton] text overload, with the app's corner radius.
 *
 * @param text Button label.
 * @param onClick Called when the button is clicked.
 * @param modifier Modifier for the button.
 * @param enabled Whether the button can be clicked.
 * @param leadingIcon Optional icon before the label.
 * @param trailingIcon Optional icon after the label.
 * @param colors Button colors.
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    colors: TabotaboButtonColors = TabotaboButtonDefaults.secondaryColors(),
) {
    TabotaboSecondaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        shape = appButtonShape(),
    ) {
        ButtonLabel(text, leadingIcon, trailingIcon)
    }
}

/**
 * Tabotabo's [TabotaboSecondaryButton] content overload, with the app's corner radius.
 *
 * @param onClick Called when the button is clicked.
 * @param modifier Modifier for the button.
 * @param enabled Whether the button can be clicked.
 * @param colors Button colors.
 * @param contentPadding Padding between the button's border and its content.
 * @param content Button content.
 */
@Composable
fun SecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: TabotaboButtonColors = TabotaboButtonDefaults.secondaryColors(),
    contentPadding: PaddingValues = TabotaboButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    TabotaboSecondaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        shape = appButtonShape(),
        contentPadding = contentPadding,
        content = content,
    )
}

/** A button's icons and single-line marquee label (mirrors Tabotabo's private one). */
@Composable
private fun RowScope.ButtonLabel(
    text: String,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
) {
    if (leadingIcon != null) {
        Box(Modifier.size(TabotaboButtonDefaults.IconSize), contentAlignment = Alignment.Center) { leadingIcon() }
        Spacer(Modifier.width(TabotaboButtonDefaults.IconSpacing))
    }
    Text(
        text = text,
        maxLines = 1,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1f, fill = false).basicMarquee(iterations = Int.MAX_VALUE),
    )
    if (trailingIcon != null) {
        Spacer(Modifier.width(TabotaboButtonDefaults.IconSpacing))
        Box(Modifier.size(TabotaboButtonDefaults.IconSize), contentAlignment = Alignment.Center) { trailingIcon() }
    }
}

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
    OptionButton(
        text = text,
        active = checked,
        modifier = modifier,
        behavior = Modifier.toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
    )
}

/**
 * One option of a single choice, drawn like a [CheckButton]: the selected option has a primary
 * outline and text and a tick at its end.
 *
 * @param text Label of the option.
 * @param selected Whether the option is the chosen one.
 * @param onClick Called when tapped.
 * @param modifier Modifier for the button.
 */
@Composable
fun ChoiceButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OptionButton(
        text = text,
        active = selected,
        modifier = modifier,
        behavior = Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    )
}

/**
 * Shared look of [CheckButton] and [ChoiceButton]: a full-width outlined rounded row with a bold
 * left-aligned label and a tick at its end, shown only while [active].
 *
 * @param text Label of the option.
 * @param active Whether the option is on / chosen.
 * @param modifier Modifier for the button.
 * @param behavior Click and semantics behaviour (toggleable or selectable), applied inside the
 * button's clip and outline.
 */
@Composable
private fun OptionButton(
    text: String,
    active: Boolean,
    modifier: Modifier,
    behavior: Modifier,
) {
    val colors = TabotaboTheme.colors
    val shape = RoundedCornerShape(TabotaboTheme.dimensions.cardCorner)
    val contentColor by animateColorAsState(if (active) colors.primary else colors.accent, label = "optionButtonContent")
    val borderColor by animateColorAsState(if (active) colors.primary else colors.outlineStrong, label = "optionButtonBorder")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CheckButtonMinHeight)
            .clip(shape)
            .then(behavior)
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
                .alpha(if (active) 1f else 0f),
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
    val shape = CircleShape
    val contentColor by animateColorAsState(if (active) colors.primary else colors.accent, label = "pillIconContent")
    val borderColor by animateColorAsState(if (active) colors.primary else colors.outline, label = "pillIconBorder")

    Box(
        modifier = modifier
            .heightIn(min = PillIconButtonMinHeight)
            .alpha(if (enabled) 1f else PILL_ICON_BUTTON_DISABLED_ALPHA)
            .clip(shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .border(CheckButtonBorderWidth, borderColor, shape)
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
    val shape = CircleShape

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CheckButtonMinHeight)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .border(CheckButtonBorderWidth, primary, shape)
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
