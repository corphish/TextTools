package com.corphish.quicktools.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corphish.quicktools.R
import com.corphish.quicktools.data.Appearance
import com.corphish.quicktools.data.Constants
import com.corphish.quicktools.repository.AppMode
import com.corphish.quicktools.ui.common.AppBottomSheet
import com.corphish.quicktools.ui.common.AppScreenHeader
import com.corphish.quicktools.ui.common.AppTextField
import com.corphish.quicktools.ui.common.ButtonIcon
import com.corphish.quicktools.ui.common.ChoiceButtonGroup
import com.corphish.quicktools.ui.common.FocusedFirstWord
import com.corphish.quicktools.ui.theme.AppTheme
import com.corphish.quicktools.ui.theme.LocalHueState
import com.corphish.quicktools.viewmodels.SettingsViewModel
import com.corphish.quicktools.ui.common.PrimaryButton
import com.corphish.quicktools.ui.common.SecondaryButton
import com.tabotabo.ui.layout.ScreenScaffold
import com.tabotabo.ui.motion.PopInContent
import com.tabotabo.ui.settings.SettingsSection
import com.tabotabo.ui.text.Fact
import com.tabotabo.ui.text.Subtitle
import com.tabotabo.ui.theme.TabotaboTheme
import com.tabotabo.ui.typography.label
import dagger.hilt.android.AndroidEntryPoint

/** Minimum content width at which settings groups are laid out in two columns. */
private val TwoColumnMinWidth = 600.dp

/** Text size of the current value of a [ChoiceSetting]. */
private val ChoiceValueTextSize = 16.sp

/** Padding of the icon-only buttons of a [ChoiceSetting], which makes them roughly square. */
private val ChoiceIconButtonPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)

/** Size of the icon next to a settings group label. */
private val GroupIconSize = 16.dp

@AndroidEntryPoint
class SettingsActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme { Settings(settingsViewModel) }
        }
    }

    override fun onStop() {
        super.onStop()

        settingsViewModel.invalidateCountryCodePrependSetting()
    }
}

/**
 * Settings screen: labelled groups of settings in one column, or two when the content is wide.
 * Portrait keeps the header fixed and scrolls the groups; landscape puts the header on top and
 * scrolls the whole page.
 *
 * @param settingsViewModel Source and sink of all settings.
 */
@Composable
fun Settings(settingsViewModel: SettingsViewModel) {
    val uriHandler = LocalUriHandler.current
    val activity = LocalActivity.current
    val versionName by settingsViewModel.appVersionName.collectAsState()
    val versionCode by settingsViewModel.appVersionCode.collectAsState()
    val spacing = TabotaboTheme.dimensions.spacing

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // In landscape, put the header on top and scroll the whole page instead of the
        // scaffold's side-by-side panes, which would leave the header pane mostly empty
        val isLandscape = maxWidth > maxHeight

        ScreenScaffold(
            header = {
                AppScreenHeader(id = R.string.title_activity_settings, onBack = { activity?.finish() })
            },
            webLayout = isLandscape,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // Groups have no cards, so space them further apart than the settings inside them
                val groupSpacing = Arrangement.spacedBy(spacing.xl + spacing.l)
                // The page scrolls as a whole in landscape, so only scroll here in portrait
                val scrollModifier = if (isLandscape) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                }

                if (maxWidth >= TwoColumnMinWidth) {
                    Row(modifier = scrollModifier, horizontalArrangement = Arrangement.spacedBy(spacing.xl + spacing.l)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = groupSpacing) {
                            AppSettings(settingsViewModel)
                            EvaluateSettings(settingsViewModel)
                            FindReplaceSettings(settingsViewModel)
                            TemplateSettings(settingsViewModel)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = groupSpacing) {
                            TextSettings(settingsViewModel)
                            AppInfoSettings(versionName, versionCode, uriHandler)
                            DonateSettings(uriHandler)
                        }
                    }
                } else {
                    Column(modifier = scrollModifier, verticalArrangement = groupSpacing) {
                        AppSettings(settingsViewModel)
                        TextSettings(settingsViewModel)
                        EvaluateSettings(settingsViewModel)
                        FindReplaceSettings(settingsViewModel)
                        TemplateSettings(settingsViewModel)
                        AppInfoSettings(versionName, versionCode, uriHandler)
                        DonateSettings(uriHandler)
                    }
                }
            }
        }
    }
}

/**
 * A group of settings: a small primary label with an icon above the group's settings.
 *
 * @param title String resource of the group label.
 * @param icon Drawable resource of the group icon.
 * @param content Settings of the group, spaced apart.
 */
@Composable
fun SettingsGroup(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = TabotaboTheme.colors
    val spacing = TabotaboTheme.dimensions.spacing

    Column {
        Row(
            modifier = Modifier.padding(bottom = spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(GroupIconSize),
                tint = colors.primary
            )
            Text(
                text = stringResource(id = title),
                style = TabotaboTheme.typography.label,
                color = colors.primary,
                modifier = Modifier.padding(start = spacing.s)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing.xl),
            content = content
        )
    }
}

/**
 * App-wide settings: appearance with color shuffle, how context menu options appear and showing
 * the walkthrough tips again.
 *
 * @param settingsViewModel Source and sink of the settings.
 */
@Composable
fun AppSettings(settingsViewModel: SettingsViewModel) {
    val context = LocalContext.current
    val appMode by settingsViewModel.appMode.collectAsState()
    val appearance by settingsViewModel.appearance.collectAsState()
    val appearanceLabels = mapOf(
        Appearance.SYSTEM to stringResource(R.string.appearance_system),
        Appearance.LIGHT to stringResource(R.string.appearance_light),
        Appearance.DARK to stringResource(R.string.appearance_dark),
    )
    val modeLabels = mapOf(
        AppMode.SINGLE to stringResource(R.string.mode_single_title),
        AppMode.MULTI to stringResource(R.string.mode_multi_title)
    )

    SettingsGroup(title = R.string.app, icon = R.drawable.ic_settings) {
        ChoiceSetting(
            title = stringResource(R.string.appearance),
            description = stringResource(R.string.appearance_desc),
            options = Appearance.entries,
            selected = appearance,
            onSelect = settingsViewModel::updateAppearance,
            label = { appearanceLabels.getValue(it) },
            testTagPrefix = "appearance",
            onShuffle = LocalHueState.current::shuffle,
        )

        ChoiceSetting(
            title = stringResource(R.string.mode_select_title),
            description = stringResource(R.string.mode_select_desc),
            options = modeLabels.keys.toList(),
            selected = appMode,
            onSelect = settingsViewModel::updateAppMode,
            label = { modeLabels.getValue(it) },
            testTagPrefix = "mode",
        )

        SettingsSection(
            title = stringResource(R.string.walkthrough_reset_title),
            description = stringResource(R.string.walkthrough_reset_desc),
        ) {
            SecondaryButton(
                text = stringResource(R.string.walkthrough_reset),
                onClick = {
                    settingsViewModel.resetWalkthroughs()
                    Toast.makeText(context, R.string.walkthrough_reset_done, Toast.LENGTH_SHORT).show()
                },
            )
        }
    }
}

/**
 * Messaging settings: automatic country code and its value.
 *
 * @param settingsViewModel Source and sink of the settings.
 */
@Composable
fun TextSettings(settingsViewModel: SettingsViewModel) {
    val prependCountryCodeEnabled by settingsViewModel.prependCountryCodeEnabled.collectAsState()
    val prependCountryCode by settingsViewModel.prependCountryCode.collectAsState()
    val prependCountryCodeIsValid by settingsViewModel.prependCountryCodeIsValid.collectAsState()

    SettingsGroup(title = R.string.messaging, icon = R.drawable.ic_whatsapp) {
        SwitchSetting(
            title = stringResource(id = R.string.prepend_country_code_title),
            description = stringResource(id = R.string.prepend_country_code_desc),
            checked = prependCountryCodeEnabled,
            onCheckedChange = settingsViewModel::updatePrependCountryCodeEnabled,
        )

        val showCountryCodeError = prependCountryCodeEnabled && !prependCountryCodeIsValid
        AppTextField(
            value = prependCountryCode ?: "",
            onValueChange = settingsViewModel::updatePrependCountryCode,
            label = stringResource(id = R.string.preset_country_code),
            enabled = prependCountryCodeEnabled,
            isError = showCountryCodeError,
            singleLine = true,
            supportingText = if (showCountryCodeError) stringResource(id = R.string.invalid_country_code) else null,
        )
    }
}

/**
 * A setting with one value out of a few: the current value as medium-weight primary text in a
 * read-only field (it scrolls as a marquee when long, and tapping it opens the options like the
 * edit button does), an outlined edit icon button that opens the options in a bottom sheet, and
 * optionally an outlined shuffle icon button. Picking an option applies it at once and keeps the
 * sheet open, so the setting behind it previews the choice.
 *
 * @param title Title of the setting; also the title of the options sheet.
 * @param description Muted explanation under the title.
 * @param options Values to choose from.
 * @param selected Current value.
 * @param onSelect Called with the value the user picks.
 * @param label Label of a value.
 * @param testTagPrefix Prefix of the test tags: `<prefix>_value`, `<prefix>_edit_button`,
 * `<prefix>_shuffle_button`, `<prefix>_sheet` and `<prefix>_option_<index>`.
 * @param onShuffle Called when the shuffle button is tapped; the button is hidden when null.
 */
@Composable
fun <T> ChoiceSetting(
    title: String,
    description: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    testTagPrefix: String,
    onShuffle: (() -> Unit)? = null,
) {
    var showSheet by rememberSaveable { mutableStateOf(false) }

    SettingsSection(title = title, description = description) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Read-only field as the backdrop; the value is drawn over it and a tap anywhere opens the sheet
            Box(modifier = Modifier.weight(1f).padding(end = TabotaboTheme.dimensions.spacing.s)) {
                AppTextField(
                    value = "",
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    textFieldModifier = Modifier.focusProperties { canFocus = false },
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(role = Role.Button) { showSheet = true }
                        .padding(horizontal = TabotaboTheme.dimensions.spacing.l),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = label(selected),
                        style = TabotaboTheme.typography.titleLarge,
                        fontSize = ChoiceValueTextSize,
                        fontWeight = FontWeight.Medium,
                        color = TabotaboTheme.colors.primary,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        modifier = Modifier
                            .basicMarquee(iterations = Int.MAX_VALUE)
                            .testTag("${testTagPrefix}_value"),
                    )
                }
            }
            val editDescription = stringResource(R.string.edit)
            SecondaryButton(
                onClick = { showSheet = true },
                modifier = Modifier
                    .semantics { contentDescription = editDescription }
                    .testTag("${testTagPrefix}_edit_button"),
                contentPadding = ChoiceIconButtonPadding,
            ) {
                ButtonIcon(R.drawable.ic_edit)
            }
            if (onShuffle != null) {
                val shuffleDescription = stringResource(R.string.shuffle_colors)
                SecondaryButton(
                    onClick = onShuffle,
                    modifier = Modifier
                        .padding(start = TabotaboTheme.dimensions.spacing.s)
                        .semantics { contentDescription = shuffleDescription }
                        .testTag("${testTagPrefix}_shuffle_button"),
                    contentPadding = ChoiceIconButtonPadding,
                ) {
                    ButtonIcon(R.drawable.ic_shuffle)
                }
            }
        }
    }

    if (showSheet) {
        AppBottomSheet(
            title = { FocusedFirstWord(title) },
            onDismiss = { showSheet = false },
            modifier = Modifier.testTag("${testTagPrefix}_sheet"),
        ) {
            // Applied right away, so the setting behind the sheet previews it; the sheet stays open
            ChoiceButtonGroup(
                options = options,
                selected = selected,
                onSelect = onSelect,
                label = label,
                testTag = { "${testTagPrefix}_option_${options.indexOf(it)}" },
            )
        }
    }
}

/**
 * A setting toggled by a switch; the whole row is tappable.
 *
 * @param title Title of the setting.
 * @param description Muted explanation under the title.
 * @param checked Whether the setting is on.
 * @param onCheckedChange Called with the new state.
 */
@Composable
fun SwitchSetting(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = TabotaboTheme.typography.labelLarge, color = TabotaboTheme.colors.accent)
            Subtitle(text = description, maxLines = Int.MAX_VALUE)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.padding(start = TabotaboTheme.dimensions.spacing.l)
        )
    }
}

/**
 * Evaluate settings: decimal points and what to do with the result.
 *
 * @param settingsViewModel Source and sink of the settings.
 */
@Composable
fun EvaluateSettings(settingsViewModel: SettingsViewModel) {
    val decimalPoints by settingsViewModel.decimalPoints.collectAsState()
    val selectedMode by settingsViewModel.evalResultMode.collectAsState()
    val options = listOf(
        stringResource(id = R.string.eval_mode_ask_next_time),
        stringResource(id = R.string.eval_mode_result),
        stringResource(id = R.string.eval_mode_append),
    )

    SettingsGroup(title = R.string.eval_title_small, icon = R.drawable.ic_numbers) {
        SettingsSection(
            title = stringResource(id = R.string.decimal_points_title),
            description = stringResource(id = R.string.decimal_points_desc),
        ) {
            PopInContent(targetState = decimalPoints, contentAlignment = Alignment.CenterStart) { points ->
                Text(
                    text = "$points",
                    style = TabotaboTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TabotaboTheme.colors.primary,
                )
            }
            val sliderState = rememberSliderState(value = decimalPoints.toFloat(), steps = 3, trackRange = 1f..5f)
            Slider(
                state = sliderState,
                onValueChange = {
                    // A custom onValueChange replaces the state's own update, so apply it here.
                    sliderState.value = it
                    settingsViewModel.updateDecimalPoints(it.toInt())
                }
            )
        }

        ChoiceSetting(
            title = stringResource(id = R.string.eval_result_handling),
            description = stringResource(id = R.string.eval_result_desc),
            options = options.indices.toList(),
            selected = selectedMode,
            onSelect = settingsViewModel::updateEvaluateResultMode,
            label = { options[it] },
            testTagPrefix = "result_handling",
        )
    }
}

/**
 * Find and replace settings: whether recent searches are remembered, and deleting the saved
 * filters and the history.
 *
 * @param settingsViewModel Source and sink of the settings.
 */
@Composable
fun FindReplaceSettings(settingsViewModel: SettingsViewModel) {
    val context = LocalContext.current
    val keepHistory by settingsViewModel.keepFindReplaceHistory.collectAsState()

    SettingsGroup(title = R.string.title_activity_find_and_replace, icon = R.drawable.ic_find_and_replace) {
        SwitchSetting(
            title = stringResource(id = R.string.keep_find_replace_history_title),
            description = stringResource(id = R.string.keep_find_replace_history_desc),
            checked = keepHistory,
            onCheckedChange = settingsViewModel::updateKeepFindReplaceHistory,
        )

        SettingsSection(
            title = stringResource(id = R.string.delete_saved_find_replace),
            description = stringResource(id = R.string.delete_saved_find_replace_desc),
        ) {
            SecondaryButton(
                text = stringResource(R.string.delete),
                onClick = {
                    settingsViewModel.clearSavedFindReplace()
                    Toast.makeText(context, R.string.saved_find_replace_deleted, Toast.LENGTH_SHORT).show()
                },
                leadingIcon = { ButtonIcon(R.drawable.ic_delete) },
            )
        }
    }
}

/**
 * Text template settings: delete all templates.
 *
 * @param settingsViewModel Performs the deletion.
 */
@Composable
fun TemplateSettings(settingsViewModel: SettingsViewModel) {
    val context = LocalContext.current

    SettingsGroup(title = R.string.text_template, icon = R.drawable.ic_edit_note) {
        SettingsSection(
            title = stringResource(id = R.string.delete_all_templates),
            description = stringResource(id = R.string.delete_all_templates_desc),
        ) {
            SecondaryButton(
                text = stringResource(R.string.delete),
                onClick = {
                    settingsViewModel.clearAllTemplates()
                    Toast.makeText(context, R.string.text_template_all_deleted, Toast.LENGTH_SHORT).show()
                },
                leadingIcon = { ButtonIcon(R.drawable.ic_delete) },
            )
        }
    }
}

/**
 * App info: version, a link to the releases page and open source links.
 *
 * @param versionName App version name.
 * @param versionCode App version code.
 * @param uriHandler Opens the linked pages.
 */
@Composable
fun AppInfoSettings(
    versionName: String,
    versionCode: Int,
    uriHandler: UriHandler
) {
    SettingsGroup(title = R.string.app_info, icon = R.drawable.ic_info) {
        Fact(title = stringResource(id = R.string.version), value = "$versionName ($versionCode)")

        Column(verticalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.m)) {
            Subtitle(text = stringResource(id = R.string.releases_desc), maxLines = Int.MAX_VALUE)
            SecondaryButton(
                text = stringResource(id = R.string.releases),
                onClick = { uriHandler.openUri(Constants.RELEASES_PAGE_LINK) },
                trailingIcon = { ButtonIcon(R.drawable.ic_open_in_new) },
            )
        }

        SettingsSection(
            title = stringResource(id = R.string.oss_info),
            description = stringResource(id = R.string.oss_desc),
        ) {
            // Side by side; labels that don't fit scroll as a marquee
            Row(horizontalArrangement = Arrangement.spacedBy(TabotaboTheme.dimensions.spacing.s)) {
                SecondaryButton(
                    text = stringResource(id = R.string.oss_check),
                    onClick = { uriHandler.openUri(Constants.SOURCE_LINK) },
                    modifier = Modifier.weight(1f),
                    trailingIcon = { ButtonIcon(R.drawable.ic_open_in_new) },
                )
                SecondaryButton(
                    text = stringResource(id = R.string.contributors),
                    onClick = { uriHandler.openUri(Constants.CONTRIBUTORS_LINK) },
                    modifier = Modifier.weight(1f),
                    trailingIcon = { ButtonIcon(R.drawable.ic_open_in_new) },
                )
            }
        }
    }
}

/**
 * Donation prompt with a button to the donation page.
 *
 * @param uriHandler Opens the donation page.
 */
@Composable
fun DonateSettings(uriHandler: UriHandler) {
    SettingsGroup(title = R.string.donate, icon = R.drawable.ic_volunteer) {
        Subtitle(text = stringResource(id = R.string.donate_msg), maxLines = Int.MAX_VALUE)
        PrimaryButton(
            text = stringResource(id = R.string.donate),
            onClick = { uriHandler.openUri(Constants.DONATE_LINK) },
            leadingIcon = { ButtonIcon(R.drawable.ic_volunteer) },
        )
    }
}
