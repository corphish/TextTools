package com.corphish.quicktools.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.corphish.quicktools.R
import com.tabotabo.ui.text.EmphasisText
import com.tabotabo.ui.text.EmphasisTextScope
import com.tabotabo.ui.theme.TabotaboTheme
import kotlinx.coroutines.launch

/** Test tag of the close button of an [AppBottomSheet]. */
const val BOTTOM_SHEET_CLOSE_TAG = "bottom_sheet_close_button"

/**
 * Modal bottom sheet scaffold: a title built by the caller, the [content] and a rounded button
 * at the bottom that closes the sheet. It always opens fully and scrolls when
 * the content does not fit, which keeps it usable in landscape and split-screen.
 *
 * @param title Builds the title from emphasis segments, so the caller decides how it looks, e.g.
 * `{ UnfocusedText("Plain") }`, `{ FocusedText("Focused") }` or `{ FocusedFirstWord(text) }`.
 * Text from string resources has to be read before, as this is not a composable scope.
 * @param onDismiss Called once the sheet is gone, whether the close button, the scrim, the back
 * gesture or a swipe closed it.
 * @param modifier Modifier for the sheet's content column, e.g. a test tag.
 * @param closeText Label of the close button.
 * @param content Content between the title and the close button, spaced apart. It is given a
 * function that slides the sheet away and then calls [onDismiss], for content that closes it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBottomSheet(
    title: EmphasisTextScope.() -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    closeText: String = stringResource(R.string.done),
    content: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    val spacing = TabotaboTheme.dimensions.spacing
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    // Slide the sheet away first, then report it dismissed
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion {
            if (!sheetState.isVisible) onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TabotaboTheme.colors.background,
        shape = RoundedCornerShape(
            topStart = TabotaboTheme.dimensions.cardCorner,
            topEnd = TabotaboTheme.dimensions.cardCorner,
        ),
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = spacing.xl, end = spacing.xl, bottom = spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            EmphasisText(
                style = TabotaboTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = spacing.m),
                content = title,
            )

            content(close)

            PillButton(
                text = closeText,
                onClick = close,
                modifier = Modifier
                    .padding(top = spacing.m)
                    .testTag(BOTTOM_SHEET_CLOSE_TAG),
            )
        }
    }
}

/**
 * One checkbox of a [CheckButtonGroup].
 *
 * @property text Label of the option.
 * @property checked Whether the option is on.
 * @property onCheckedChange Called with the option's new state.
 * @property testTag Optional test tag of the option's button.
 */
data class CheckOption(
    val text: String,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
    val testTag: String? = null,
)

/**
 * A column of independent [CheckButton]s, one per option.
 *
 * @param options The options to show, in order.
 * @param modifier Modifier for the column.
 */
@Composable
fun CheckButtonGroup(
    options: List<CheckOption>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.m),
    ) {
        options.forEach { option ->
            CheckButton(
                text = option.text,
                checked = option.checked,
                onCheckedChange = option.onCheckedChange,
                modifier = if (option.testTag != null) Modifier.testTag(option.testTag) else Modifier,
            )
        }
    }
}

/**
 * A column of [ChoiceButton]s of which exactly one is selected, with radio-group semantics.
 *
 * @param options Values to choose from, in order.
 * @param selected Currently selected value.
 * @param onSelect Called with the value the user taps.
 * @param label Label of a value.
 * @param modifier Modifier for the column.
 * @param testTag Optional test tag of a value's button.
 */
@Composable
fun <T> ChoiceButtonGroup(
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    testTag: (T) -> String? = { null },
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.m),
    ) {
        options.forEach { option ->
            val tag = testTag(option)
            ChoiceButton(
                text = label(option),
                selected = option == selected,
                onClick = { onSelect(option) },
                modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
            )
        }
    }
}
