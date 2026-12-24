package com.corphish.quicktools.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.corphish.quicktools.R
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.data.processTextOrigin
import com.corphish.quicktools.data.FindOptions
import com.corphish.quicktools.data.FindReplaceFilter
import com.corphish.quicktools.data.FindReplaceHistoryEntry
import com.corphish.quicktools.data.FindReplaceRule
import com.corphish.quicktools.data.WalkthroughTargets
import com.corphish.quicktools.data.Walkthroughs
import com.corphish.quicktools.ui.common.AppScreenHeader
import com.corphish.quicktools.ui.common.AppScreenScaffold
import com.corphish.quicktools.ui.common.AppTextField
import com.corphish.quicktools.ui.common.ButtonIcon
import com.corphish.quicktools.ui.common.FocusedFirstWord
import com.corphish.quicktools.ui.common.FormDialog
import com.corphish.quicktools.ui.common.PillIconButton
import com.corphish.quicktools.ui.common.PressAndHold
import com.corphish.quicktools.ui.common.SectionLabel
import com.corphish.quicktools.ui.common.walkthrough.WalkthroughHost
import com.corphish.quicktools.ui.common.walkthrough.walkthroughTarget
import com.corphish.quicktools.ui.theme.AppTheme
import com.corphish.quicktools.usecases.FilterResult
import com.corphish.quicktools.viewmodels.FindReplaceSavedViewModel
import com.corphish.quicktools.viewmodels.TextReplacementViewModel
import com.corphish.quicktools.viewmodels.ThemeViewModel
import com.tabotabo.ui.button.IconAction
import com.tabotabo.ui.button.PrimaryButton
import com.tabotabo.ui.button.SecondaryButton
import com.tabotabo.ui.surface.TabotaboBottomSheet
import com.tabotabo.ui.surface.TabotaboBottomSheetMultipleOptionSelector
import com.tabotabo.ui.surface.TabotaboCard
import com.tabotabo.ui.text.EmphasisText
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.EmphasisWeights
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
            val origin = intent.processTextOrigin()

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
                                    TextActionActivity.handOffIntent(this, finalText, origin, themeViewModel.hue.value)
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
    savedViewModel: FindReplaceSavedViewModel = hiltViewModel(),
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
    val savedFilters by savedViewModel.filters.collectAsState()
    val savedHistory by savedViewModel.history.collectAsState()
    var showMatchingOptions by rememberSaveable { mutableStateOf(false) }
    var showSaved by rememberSaveable { mutableStateOf(false) }
    // The rule being saved as a filter, and the filter being renamed; null when no dialog is open
    var ruleToSave by remember { mutableStateOf<FindReplaceRule?>(null) }
    var filterToRename by remember { mutableStateOf<FindReplaceFilter?>(null) }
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
                    onSavedClick = {
                        savedViewModel.refresh()
                        showSaved = true
                    },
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

    if (showSaved) {
        SavedRulesSheet(
            filters = savedFilters,
            history = savedHistory,
            canSaveCurrent = findText.isNotEmpty() && patternValidation.findError == null,
            onSaveCurrent = { ruleToSave = viewModel.currentRule() },
            onApply = viewModel::applyRule,
            onSaveFromHistory = { ruleToSave = it },
            onRename = { filterToRename = it },
            onDelete = { savedViewModel.deleteFilter(it.id) },
            onDismiss = { showSaved = false },
        )
    }

    ruleToSave?.let { rule ->
        FilterNameDialog(
            title = stringResource(R.string.save_filter),
            confirmText = stringResource(R.string.save),
            initialName = "",
            onConfirm = { savedViewModel.saveFilter(it, rule) },
            onDismiss = { ruleToSave = null },
        )
    }

    filterToRename?.let { filter ->
        FilterNameDialog(
            title = stringResource(R.string.rename_filter),
            confirmText = stringResource(R.string.save),
            initialName = filter.name,
            onConfirm = { savedViewModel.renameFilter(filter.id, it) },
            onDismiss = { filterToRename = null },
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
 * An option of the [MatchingOptionsSheet].
 *
 * @property label String resource of the option's label.
 */
private enum class MatchingOption(@StringRes val label: Int) {
    IGNORE_CASE(R.string.ignore_case),
    WHOLE_WORD(R.string.whole_word),
    REGEX(R.string.use_regex),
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
    val labels = MatchingOption.entries.associateWith { stringResource(it.label) }

    TabotaboBottomSheetMultipleOptionSelector(
        onDismissRequest = onDismiss,
        options = MatchingOption.entries,
        selected = buildSet {
            if (ignoreCase) add(MatchingOption.IGNORE_CASE)
            if (wholeWord) add(MatchingOption.WHOLE_WORD)
            if (useRegex) add(MatchingOption.REGEX)
        },
        onSelectionChange = {
            onIgnoreCaseChange(MatchingOption.IGNORE_CASE in it)
            onWholeWordChange(MatchingOption.WHOLE_WORD in it)
            onUseRegexChange(MatchingOption.REGEX in it)
        },
        label = { labels.getValue(it) },
        modifier = Modifier.testTag("matching_options_sheet"),
        closeText = stringResource(R.string.done),
    ) { FocusedFirstWord(title) }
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
 * Editing tools: matching options, saved filters, undo, redo and reset, in a 3:2:2:2:2 split of
 * the row's width.
 *
 * @param viewModel Applies the actions.
 * @param matchingOptionsActive Whether any matching option is on, which tints the options button.
 * @param onMatchingOptionsClick Called when the options button is tapped.
 * @param onSavedClick Called when the saved filters button is tapped.
 * @param undoState Whether undo is available.
 * @param redoState Whether redo is available.
 * @param modifier Modifier for the row.
 */
@Composable
fun ActionButtons(
    viewModel: TextReplacementViewModel,
    matchingOptionsActive: Boolean,
    onMatchingOptionsClick: () -> Unit,
    onSavedClick: () -> Unit,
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
            icon = R.drawable.ic_bookmark,
            contentDescription = stringResource(R.string.saved_filters),
            onClick = onSavedClick,
            modifier = Modifier
                .weight(SIDE_BUTTON_WEIGHT)
                .walkthroughTarget(WalkthroughTargets.FIND_REPLACE_SAVED)
                .testTag("saved_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_undo,
            contentDescription = stringResource(R.string.undo),
            onClick = { viewModel.undo() },
            enabled = undoState,
            modifier = Modifier
                .weight(SIDE_BUTTON_WEIGHT)
                .testTag("undo_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_redo,
            contentDescription = stringResource(R.string.redo),
            onClick = { viewModel.redo() },
            enabled = redoState,
            modifier = Modifier
                .weight(SIDE_BUTTON_WEIGHT)
                .testTag("redo_button"),
        )
        PillIconButton(
            icon = R.drawable.ic_reset,
            contentDescription = stringResource(R.string.reset),
            onClick = { viewModel.reset() },
            modifier = Modifier
                .weight(SIDE_BUTTON_WEIGHT)
                .testTag("reset_button"),
        )
    }
}

/** Share of the tools row taken by the matching options button. */
private const val MATCHING_OPTIONS_WEIGHT = 3f

/** Share of the tools row taken by each button other than the matching options one. */
private const val SIDE_BUTTON_WEIGHT = 2f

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

/** Most lines the find and replace summary of a card takes before it is cut short. */
private const val SUMMARY_MAX_LINES = 2

/**
 * Bottom sheet with the saved filters and the recent history of Find and Replace. Tapping a
 * filter or a recent entry applies it and closes the sheet. The close button stays in view while
 * the rest scrolls.
 *
 * @param filters Saved filters, in the order to show them.
 * @param history Recent entries, most recent first.
 * @param canSaveCurrent Whether what is on the screen can be saved as a filter.
 * @param onSaveCurrent Called to save what is on the screen as a filter.
 * @param onApply Called with the rule to fill the screen with.
 * @param onSaveFromHistory Called to save a recent rule as a filter.
 * @param onRename Called to rename a filter.
 * @param onDelete Called to delete a filter.
 * @param onDismiss Called when the sheet is dismissed.
 */
@Composable
fun SavedRulesSheet(
    filters: List<FindReplaceFilter>,
    history: List<FindReplaceHistoryEntry>,
    canSaveCurrent: Boolean,
    onSaveCurrent: () -> Unit,
    onApply: (FindReplaceRule) -> Unit,
    onSaveFromHistory: (FindReplaceRule) -> Unit,
    onRename: (FindReplaceFilter) -> Unit,
    onDelete: (FindReplaceFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    val title = stringResource(R.string.saved_filters)
    val spacing = TabotaboTheme.dimensions.spacing

    TabotaboBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("saved_rules_sheet"),
        scrollable = false,
    ) { dismiss ->
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            EmphasisText(
                style = TabotaboTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = spacing.xs),
                weights = EmphasisWeights.Title,
            ) { FocusedFirstWord(title) }

            SecondaryButton(
                text = stringResource(R.string.save_current_as_filter),
                onClick = onSaveCurrent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_current_filter_button"),
                enabled = canSaveCurrent,
                leadingIcon = { ButtonIcon(R.drawable.ic_bookmark) },
            )

            SectionLabel(stringResource(R.string.filters))
            if (filters.isEmpty()) {
                Subtitle(text = stringResource(R.string.no_saved_filters), maxLines = Int.MAX_VALUE)
            }
            filters.forEach { filter ->
                RuleCard(
                    title = filter.name,
                    rule = filter.rule,
                    onClick = {
                        onApply(filter.rule)
                        dismiss()
                    },
                    modifier = Modifier.testTag("filter_card"),
                ) {
                    IconAction(onClick = { onRename(filter) }, contentDescription = stringResource(R.string.edit)) {
                        ButtonIcon(R.drawable.ic_edit)
                    }
                    IconAction(onClick = { onDelete(filter) }, contentDescription = stringResource(R.string.delete)) {
                        ButtonIcon(R.drawable.ic_delete)
                    }
                }
            }

            SectionLabel(stringResource(R.string.recent))
            if (history.isEmpty()) {
                Subtitle(text = stringResource(R.string.no_recent_searches), maxLines = Int.MAX_VALUE)
            }
            history.forEach { entry ->
                RuleCard(
                    title = null,
                    rule = entry.rule,
                    onClick = {
                        onApply(entry.rule)
                        dismiss()
                    },
                    modifier = Modifier.testTag("history_card"),
                ) {
                    IconAction(
                        onClick = { onSaveFromHistory(entry.rule) },
                        contentDescription = stringResource(R.string.save_as_filter),
                    ) {
                        ButtonIcon(R.drawable.ic_bookmark)
                    }
                }
            }
        }

        SecondaryButton(
            text = stringResource(R.string.done),
            onClick = dismiss,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = spacing.l),
        )
    }
}

/**
 * Card showing a find and replace rule: an optional [title], what is found and replaced with
 * what, and which matching options are on.
 *
 * @param title Name to show on top, or null for none.
 * @param rule The rule to show.
 * @param onClick Called when the card is tapped.
 * @param modifier Modifier for the card.
 * @param actions Icon actions at the end of the card.
 */
@Composable
private fun RuleCard(
    title: String?,
    rule: FindReplaceRule,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit,
) {
    val options = optionsSummary(rule.options)

    TabotaboCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                if (title != null) {
                    Text(
                        text = title,
                        style = TabotaboTheme.typography.titleMedium,
                        color = TabotaboTheme.colors.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Subtitle(text = ruleSummary(rule), maxLines = SUMMARY_MAX_LINES)
                if (options.isNotEmpty()) {
                    Subtitle(text = options, maxLines = 1)
                }
            }
            actions()
        }
    }
}

/** "find → replacement", with a word for an empty replacement, as a card shows it. */
@Composable
private fun ruleSummary(rule: FindReplaceRule): String {
    val replacement = rule.replace.ifEmpty { stringResource(R.string.empty_replacement) }
    return stringResource(R.string.rule_summary, rule.find, replacement)
}

/** The matching options that are on, e.g. "Ignore case · Regex"; empty when none is. */
@Composable
private fun optionsSummary(options: FindOptions): String = listOfNotNull(
    stringResource(R.string.ignore_case).takeIf { options.ignoreCase },
    stringResource(R.string.whole_word).takeIf { options.wholeWord },
    stringResource(R.string.use_regex).takeIf { options.useRegex },
).joinToString(" · ")

/**
 * Dialog asking for a filter name, for saving a rule as a filter or renaming one. It stays open
 * and explains why when [onConfirm] reports the name or rule cannot be saved.
 *
 * @param title Title of the dialog.
 * @param confirmText Label of the confirm button.
 * @param initialName Name to start with.
 * @param onConfirm Called with the entered name; returns how it went.
 * @param onDismiss Called when the dialog closes, whether cancelled or done.
 */
@Composable
fun FilterNameDialog(
    title: String,
    confirmText: String,
    initialName: String,
    onConfirm: (String) -> FilterResult,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var result by rememberSaveable { mutableStateOf<FilterResult?>(null) }
    val error = result?.takeIf { it != FilterResult.SAVED }?.let { stringResource(it.messageRes()) }

    FormDialog(
        title = title,
        confirmText = confirmText,
        onConfirm = {
            result = onConfirm(name)
            if (result == FilterResult.SAVED) onDismiss()
        },
        onDismissRequest = onDismiss,
        confirmEnabled = name.isNotBlank(),
        dismissText = stringResource(android.R.string.cancel),
    ) {
        AppTextField(
            value = name,
            onValueChange = {
                name = it
                result = null
            },
            modifier = Modifier.testTag("filter_name_input"),
            label = stringResource(R.string.filter_name),
            singleLine = true,
            highlighted = true,
            isError = error != null,
            supportingText = error,
        )
    }
}

/** Explains why a filter could not be saved or renamed. */
@StringRes
private fun FilterResult.messageRes(): Int = when (this) {
    FilterResult.DUPLICATE_NAME -> R.string.filter_error_duplicate
    FilterResult.EMPTY_FIND -> R.string.filter_error_empty_find
    FilterResult.INVALID_PATTERN -> R.string.filter_error_invalid_pattern
    FilterResult.SAVED, FilterResult.BLANK_NAME, FilterResult.NOT_FOUND -> R.string.generic_error
}
