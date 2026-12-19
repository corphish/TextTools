package com.corphish.quicktools.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.corphish.quicktools.R
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.data.WalkthroughTargets
import com.corphish.quicktools.data.Walkthroughs
import com.corphish.quicktools.ui.common.AppBottomSheet
import com.corphish.quicktools.ui.common.AppScreenHeader
import com.corphish.quicktools.ui.common.AppScreenScaffold
import com.corphish.quicktools.ui.common.ButtonIcon
import com.corphish.quicktools.ui.common.CheckButtonGroup
import com.corphish.quicktools.ui.common.CheckOption
import com.corphish.quicktools.ui.common.FocusedFirstWord
import com.corphish.quicktools.ui.common.PressAndHold
import com.corphish.quicktools.ui.common.PillIconButton
import com.corphish.quicktools.ui.common.AppTextField
import com.corphish.quicktools.ui.common.walkthrough.WalkthroughHost
import com.corphish.quicktools.ui.common.walkthrough.walkthroughTarget
import com.corphish.quicktools.ui.theme.AppTheme
import com.corphish.quicktools.viewmodels.TextReplacementViewModel
import com.corphish.quicktools.viewmodels.ThemeViewModel
import com.tabotabo.ui.button.IconAction
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.theme.TabotaboTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FindAndReplaceActivity : ComponentActivity() {
    private val viewModel by viewModels<TextReplacementViewModel>()

    // Same instance as the theme's; used to pass this screen's hue to the screens it opens
    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (intent.hasExtra(Intent.EXTRA_PROCESS_TEXT)) {
            // Treat a missing flag as read-only, so we never offer Apply when it cannot work
            val readonly = intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
            val forceCopy = intent.getBooleanExtra(Constants.INTENT_FORCE_COPY, false)

            val text = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT).toString()
            viewModel.initializeWith(text)

            setContent {
                AppTheme {
                    WalkthroughHost(walkthroughs = listOf(Walkthroughs.FIND_REPLACE, Walkthroughs.FIND_REPLACE_REGEX)) {
                        FindAndReplace(
                            viewModel = viewModel,
                            onBack = { finish() },
                            onComplete = { finalText ->
                                startActivity(
                                    TextActionActivity.handOffIntent(this, finalText, readonly, forceCopy, themeViewModel.hue.value)
                                )
                                finish()
                            }
                        )
                    }
                }
            }
        } else {
            finish()
        }
    }
}

/**
 * Find and replace screen: the text being edited (with matches highlighted) as content; find,
 * replace, editing tools and the Next button as actions. In landscape the header and actions
 * sit at the bottom of the right pane (see [AppScreenScaffold]). The text, the find and replace
 * rows, the tools and the Next button are targets of [Walkthroughs.FIND_REPLACE].
 *
 * @param viewModel Holds the text, the search state and the edit history.
 * @param onBack Called when the user leaves the screen.
 * @param onComplete Called with the final text to continue to the text actions.
 */
@Composable
fun FindAndReplace(
    viewModel: TextReplacementViewModel,
    onBack: () -> Unit,
    onComplete: (String) -> Unit,
) {
    val colors = TabotaboTheme.colors
    val selectedColor = colors.primary
    val selectedColorText = colors.onPrimary
    val highlightColor = colors.primary.copy(alpha = MATCH_HIGHLIGHT_ALPHA)
    val highlightColorText = colors.accent

    val mainTextState by viewModel.mainText.collectAsState()
    val findText by viewModel.findText.collectAsState()
    val replaceText by viewModel.replaceText.collectAsState()
    val counterIndex by viewModel.counterIndex.collectAsState()
    val counterTotal by viewModel.counterTotal.collectAsState()
    val findRanges by viewModel.findRanges.collectAsState()
    val ignoreCase by viewModel.ignoreCase.collectAsState()
    val wholeWord by viewModel.wholeWord.collectAsState()
    val useRegex by viewModel.useRegex.collectAsState()
    val patternValidation by viewModel.patternValidation.collectAsState()
    val undoState by viewModel.undoState.collectAsState()
    val redoState by viewModel.redoState.collectAsState()
    val previewText by viewModel.previewText.collectAsState()
    var showMatchingOptions by rememberSaveable { mutableStateOf(false) }
    // The regex tour waits for the options sheet to close, as it is a separate window
    val regexTourReady = useRegex && !showMatchingOptions

    val visualTransformation = remember(findRanges, counterIndex, colors) {
        HighlightVisualTransformation(
            findRanges,
            counterIndex,
            selectedColor,
            selectedColorText,
            highlightColor,
            highlightColorText
        )
    }

    AppScreenScaffold(
        header = { AppScreenHeader(id = R.string.title_activity_find_and_replace, onBack = onBack) },
        actions = {
            Column(verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .walkthroughTarget(WalkthroughTargets.FIND_REPLACE_FIND)
                        .then(if (regexTourReady) Modifier.walkthroughTarget(WalkthroughTargets.FIND_REPLACE_REGEX_FIND) else Modifier),
                ) {
                    AppTextField(
                        value = findText,
                        onValueChange = { viewModel.setFindText(it) },
                        modifier = Modifier.weight(1f),
                        textFieldModifier = Modifier.testTag("find_input"),
                        label = stringResource(id = R.string.find),
                        singleLine = true,
                        highlighted = counterTotal > 0,
                        isError = patternValidation.findError != null,
                        supportingText = patternValidation.findError,
                        suffix = {
                            // An invalid pattern is explained below the field instead
                            if (findText.isNotEmpty() && patternValidation.findError == null) {
                                Text(text = "(${minOf(counterTotal, counterIndex + 1)}/$counterTotal)")
                            }
                        }
                    )
                    FindButtons(viewModel, findText)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .walkthroughTarget(WalkthroughTargets.FIND_REPLACE_REPLACE)
                        .then(if (regexTourReady) Modifier.walkthroughTarget(WalkthroughTargets.FIND_REPLACE_REGEX_REPLACE) else Modifier),
                ) {
                    AppTextField(
                        value = replaceText,
                        onValueChange = { viewModel.setReplaceText(it) },
                        modifier = Modifier.weight(1f),
                        textFieldModifier = Modifier.testTag("replace_input"),
                        label = stringResource(id = R.string.replace),
                        singleLine = true,
                        isError = patternValidation.replaceError != null,
                        supportingText = patternValidation.replaceError,
                    )
                    ReplaceButtons(
                        viewModel = viewModel,
                        counterTotal = counterTotal,
                        patternIsValid = patternValidation.isValid,
                        modifier = Modifier.walkthroughTarget(WalkthroughTargets.FIND_REPLACE_REPLACE_BUTTONS),
                    )
                }

                ActionButtons(
                    viewModel = viewModel,
                    matchingOptionsActive = ignoreCase || wholeWord || useRegex,
                    onMatchingOptionsClick = { showMatchingOptions = true },
                    undoState = undoState,
                    redoState = redoState,
                    modifier = Modifier.walkthroughTarget(WalkthroughTargets.FIND_REPLACE_TOOLS),
                )
            }

            PrimaryButton(
                text = stringResource(R.string.next),
                onClick = { onComplete(mainTextState) },
                modifier = Modifier
                    .testTag("complete_button")
                    .walkthroughTarget(WalkthroughTargets.FIND_REPLACE_NEXT),
                trailingIcon = { ButtonIcon(R.drawable.ic_arrow_right) },
            )
        },
        landscapePaneArrangement = Arrangement.Bottom,
    ) {
        val isPreviewing = previewText != null

        AppTextField(
            // A preview only shows what a replacement would do, so it cannot be edited
            value = previewText ?: mainTextState,
            onValueChange = { if (!isPreviewing) viewModel.updateMainText(it) },
            modifier = Modifier
                .fillMaxSize()
                .walkthroughTarget(WalkthroughTargets.FIND_REPLACE_TEXT),
            textFieldModifier = Modifier
                .fillMaxSize()
                .testTag("main_input"),
            label = stringResource(id = if (isPreviewing) R.string.preview else R.string.input),
            highlighted = isPreviewing,
            // The matches belong to the real text, not to the preview
            visualTransformation = if (isPreviewing) VisualTransformation.None else visualTransformation
        )
    }

    if (showMatchingOptions) {
        MatchingOptionsSheet(
            ignoreCase = ignoreCase,
            wholeWord = wholeWord,
            useRegex = useRegex,
            onIgnoreCaseChange = viewModel::setIgnoreCase,
            onWholeWordChange = viewModel::setWholeWord,
            onUseRegexChange = viewModel::setUseRegex,
            onDismiss = { showMatchingOptions = false },
        )
    }
}

/**
 * Bottom sheet with the options that control how the find text is matched.
 *
 * @param ignoreCase Whether matching ignores case.
 * @param wholeWord Whether matches must be whole words.
 * @param useRegex Whether the find text is a regular expression.
 * @param onIgnoreCaseChange Called with the new ignore case state.
 * @param onWholeWordChange Called with the new whole word state.
 * @param onUseRegexChange Called with the new regex state.
 * @param onDismiss Called when the sheet is dismissed.
 */
@Composable
fun MatchingOptionsSheet(
    ignoreCase: Boolean,
    wholeWord: Boolean,
    useRegex: Boolean,
    onIgnoreCaseChange: (Boolean) -> Unit,
    onWholeWordChange: (Boolean) -> Unit,
    onUseRegexChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val title = stringResource(R.string.matching_options)

    AppBottomSheet(
        title = { FocusedFirstWord(title) },
        onDismiss = onDismiss,
        modifier = Modifier.testTag("matching_options_sheet"),
    ) {
        CheckButtonGroup(
            options = listOf(
                CheckOption(stringResource(R.string.ignore_case), ignoreCase, onIgnoreCaseChange, "ignore_case_button"),
                CheckOption(stringResource(R.string.whole_word), wholeWord, onWholeWordChange, "whole_word_button"),
                CheckOption(stringResource(R.string.use_regex), useRegex, onUseRegexChange, "regex_button"),
            )
        )
    }
}

/**
 * Previous / next match buttons.
 *
 * @param viewModel Moves between matches.
 * @param findText Current search text; buttons are disabled while it is empty.
 * @param modifier Modifier for the row.
 */
@Composable
fun FindButtons(viewModel: TextReplacementViewModel, findText: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        IconAction(
            onClick = { viewModel.decrementCounter() },
            contentDescription = stringResource(R.string.previous),
            enabled = findText.isNotEmpty(),
            modifier = Modifier.testTag("find_prev_button")
        ) {
            ButtonIcon(R.drawable.ic_arrow_left)
        }
        IconAction(
            onClick = { viewModel.incrementCounter() },
            contentDescription = stringResource(R.string.next),
            enabled = findText.isNotEmpty(),
            modifier = Modifier.testTag("find_next_button")
        ) {
            ButtonIcon(R.drawable.ic_arrow_right)
        }
    }
}

/**
 * Replace current / replace all buttons. An empty replacement is allowed, and removes the matches.
 * Pressing and holding either one previews what it would do in the text; releasing brings the
 * real text back, and a plain tap replaces.
 *
 * @param viewModel Performs and previews the replacements.
 * @param counterTotal Number of matches; buttons are disabled when there are none.
 * @param patternIsValid Whether the pattern and replacement are usable; buttons are disabled when not.
 * @param modifier Modifier for the row.
 */
@Composable
fun ReplaceButtons(
    viewModel: TextReplacementViewModel,
    counterTotal: Int,
    patternIsValid: Boolean,
    modifier: Modifier = Modifier
) {
    val enabled = counterTotal > 0 && patternIsValid

    Row(modifier = modifier) {
        PressAndHold(
            onHoldStart = viewModel::previewReplaceFirst,
            onHoldEnd = viewModel::endPreview,
            enabled = enabled,
        ) {
            IconAction(
                onClick = { viewModel.replaceFirst() },
                contentDescription = stringResource(R.string.replace),
                enabled = enabled,
                modifier = Modifier.testTag("replace_button")
            ) {
                ButtonIcon(R.drawable.ic_done)
            }
        }
        PressAndHold(
            onHoldStart = viewModel::previewReplaceAll,
            onHoldEnd = viewModel::endPreview,
            enabled = enabled,
        ) {
            IconAction(
                onClick = { viewModel.replaceAll() },
                contentDescription = stringResource(R.string.replace_all),
                enabled = enabled,
                modifier = Modifier.testTag("replace_all_button")
            ) {
                ButtonIcon(R.drawable.ic_done_all)
            }
        }
    }
}

/**
 * Editing tools: matching options, undo, redo and reset, in a 3:2:2:2 split of the row's width.
 *
 * @param viewModel Applies the actions.
 * @param matchingOptionsActive Whether any matching option is on, which tints the options button.
 * @param onMatchingOptionsClick Called when the options button is tapped.
 * @param undoState Whether undo is available.
 * @param redoState Whether redo is available.
 * @param modifier Modifier for the row.
 */
@Composable
fun ActionButtons(
    viewModel: TextReplacementViewModel,
    matchingOptionsActive: Boolean,
    onMatchingOptionsClick: () -> Unit,
    undoState: Boolean,
    redoState: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.xs),
        modifier = modifier.fillMaxWidth()
    ) {
        PillIconButton(
            icon = R.drawable.ic_tune,
            contentDescription = stringResource(R.string.matching_options),
            onClick = onMatchingOptionsClick,
            active = matchingOptionsActive,
            modifier = Modifier
                .weight(MATCHING_OPTIONS_WEIGHT)
                .testTag("matching_options_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_undo,
            contentDescription = stringResource(R.string.undo),
            onClick = { viewModel.undo() },
            enabled = undoState,
            modifier = Modifier
                .weight(HISTORY_BUTTON_WEIGHT)
                .testTag("undo_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_redo,
            contentDescription = stringResource(R.string.redo),
            onClick = { viewModel.redo() },
            enabled = redoState,
            modifier = Modifier
                .weight(HISTORY_BUTTON_WEIGHT)
                .testTag("redo_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_reset,
            contentDescription = stringResource(R.string.reset),
            onClick = { viewModel.reset() },
            modifier = Modifier
                .weight(HISTORY_BUTTON_WEIGHT)
                .testTag("reset_button"),
        )
    }
}

/** Share of the tools row taken by the matching options button. */
private const val MATCHING_OPTIONS_WEIGHT = 3f

/** Share of the tools row taken by each of the undo, redo and reset buttons. */
private const val HISTORY_BUTTON_WEIGHT = 2f

/** Background alpha of matches other than the selected one. */
private const val MATCH_HIGHLIGHT_ALPHA = 0.25f

class HighlightVisualTransformation(
    private val findRanges: List<TextRange>,
    private val selectedIndex: Int,
    private val selectedColor: Color,
    private val selectedColorText: Color,
    private val highlightColor: Color,
    private val highlightColorText: Color,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.spanStyles.isNotEmpty()) return TransformedText(text, OffsetMapping.Identity)
        val builder = buildAnnotatedString {
            append(text)
            findRanges.forEachIndexed { index, range ->
                if (index == selectedIndex) {
                    addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            background = selectedColor,
                            color = selectedColorText
                        ),
                        range.min,
                        range.max
                    )
                } else {
                    addStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            background = highlightColor,
                            color = highlightColorText
                        ), range.min, range.max
                    )
                }
            }
        }
        return TransformedText(builder, OffsetMapping.Identity)
    }
}