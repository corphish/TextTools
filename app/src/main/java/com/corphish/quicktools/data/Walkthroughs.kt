package com.corphish.quicktools.data

import com.corphish.quicktools.R

/** Ids of the composables walkthroughs point at, used with `Modifier.walkthroughTarget`. */
object WalkthroughTargets {
    /** First feature tile on the main screen. */
    const val MAIN_FEATURE_TILE = "main_feature_tile"

    /** Edit action on the main screen. */
    const val MAIN_EDIT = "main_edit"

    /** Settings action on the main screen. */
    const val MAIN_SETTINGS = "main_settings"

    /** Simulate button on the main screen. */
    const val MAIN_SIMULATE = "main_simulate"

    /** Text input on the simulation screen. */
    const val SIMULATION_INPUT = "simulation_input"

    /** Simulate button on the simulation screen. */
    const val SIMULATION_RUN = "simulation_run"

    /** Info action on the simulation screen. */
    const val SIMULATION_INFO = "simulation_info"

    /** Text card on the transform screen. */
    const val TRANSFORM_TEXT = "transform_text"

    /** Transform options button on the transform screen. */
    const val TRANSFORM_OPTIONS = "transform_options"

    /** Preview toggle on the transform screen. */
    const val TRANSFORM_PREVIEW = "transform_preview"

    /** Next button on the transform screen. */
    const val TRANSFORM_NEXT = "transform_next"

    /** Text input on the text analysis screen. */
    const val TEXT_ANALYSIS_INPUT = "text_analysis_input"

    /** Statistics on the text analysis screen. */
    const val TEXT_ANALYSIS_STATS = "text_analysis_stats"

    /** Number input on the number analysis screen. */
    const val NUMBER_ANALYSIS_INPUT = "number_analysis_input"

    /** Base pills on the number analysis screen. */
    const val NUMBER_ANALYSIS_BASES = "number_analysis_bases"

    /** First result section (conversions) on the number analysis screen. */
    const val NUMBER_ANALYSIS_RESULTS = "number_analysis_results"

    /** Text card on the find and replace screen. */
    const val FIND_REPLACE_TEXT = "find_replace_text"

    /** Find row on the find and replace screen. */
    const val FIND_REPLACE_FIND = "find_replace_find"

    /**
     * Find row on the find and replace screen, only while regex is on and its options sheet is
     * closed, as targets cannot be in the sheet's window. Starts the regex tour.
     */
    const val FIND_REPLACE_REGEX_FIND = "find_replace_regex_find"

    /** Replace row on the find and replace screen, only while [FIND_REPLACE_REGEX_FIND] is. */
    const val FIND_REPLACE_REGEX_REPLACE = "find_replace_regex_replace"

    /** Saved filters button on the find and replace screen. */
    const val FIND_REPLACE_SAVED = "find_replace_saved"

    /** Replace and replace all buttons on the find and replace screen. */
    const val FIND_REPLACE_REPLACE_BUTTONS = "find_replace_replace_buttons"

    /** Replace row on the find and replace screen. */
    const val FIND_REPLACE_REPLACE = "find_replace_replace"

    /** Editing tools row on the find and replace screen. */
    const val FIND_REPLACE_TOOLS = "find_replace_tools"

    /** Next button on the find and replace screen. */
    const val FIND_REPLACE_NEXT = "find_replace_next"

    /** Create template button on the text template screen. */
    const val TEMPLATE_CREATE = "template_create"

    /** First template card on the text template screen. */
    const val TEMPLATE_FIRST = "template_first"

    /** Text preview on the text actions screen. */
    const val TEXT_ACTIONS_PREVIEW = "text_actions_preview"

    /** Action cards on the text actions screen. */
    const val TEXT_ACTIONS_LIST = "text_actions_list"
}

/** All walkthroughs of the app. */
object Walkthroughs {
    /** Tour of the main screen: feature tiles, edit mode, simulation and settings. */
    val MAIN = Walkthrough(
        key = "main",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.MAIN_FEATURE_TILE, R.string.walkthrough_main_tile_title, R.string.walkthrough_main_tile_body),
            WalkthroughStep(WalkthroughTargets.MAIN_EDIT, R.string.walkthrough_main_edit_title, R.string.walkthrough_main_edit_body),
            WalkthroughStep(WalkthroughTargets.MAIN_SIMULATE, R.string.walkthrough_main_simulate_title, R.string.walkthrough_main_simulate_body),
            WalkthroughStep(WalkthroughTargets.MAIN_SETTINGS, R.string.walkthrough_main_settings_title, R.string.walkthrough_main_settings_body),
        ),
    )

    /** Tour of the simulation screen: input, Simulate button and info. */
    val SIMULATION = Walkthrough(
        key = "simulation",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.SIMULATION_INPUT, R.string.walkthrough_simulation_input_title, R.string.walkthrough_simulation_input_body),
            WalkthroughStep(WalkthroughTargets.SIMULATION_RUN, R.string.walkthrough_simulation_run_title, R.string.walkthrough_simulation_run_body),
            WalkthroughStep(WalkthroughTargets.SIMULATION_INFO, R.string.walkthrough_simulation_info_title, R.string.walkthrough_simulation_info_body),
        ),
    )

    /** Tour of the transform screen: text, transform options, preview and Next. */
    val TRANSFORM = Walkthrough(
        key = "transform",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TRANSFORM_TEXT, R.string.walkthrough_transform_text_title, R.string.walkthrough_transform_text_body),
            WalkthroughStep(WalkthroughTargets.TRANSFORM_OPTIONS, R.string.walkthrough_transform_options_title, R.string.walkthrough_transform_options_body),
            WalkthroughStep(WalkthroughTargets.TRANSFORM_PREVIEW, R.string.walkthrough_transform_preview_title, R.string.walkthrough_transform_preview_body),
            WalkthroughStep(WalkthroughTargets.TRANSFORM_NEXT, R.string.walkthrough_transform_next_title, R.string.walkthrough_transform_next_body),
        ),
    )

    /**
     * Tour of the text analysis screen. Only the input and the statistics are on screen when it
     * opens, so the last step points to the sections further down.
     */
    val TEXT_ANALYSIS = Walkthrough(
        key = "text_analysis",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEXT_ANALYSIS_INPUT, R.string.walkthrough_text_analysis_input_title, R.string.walkthrough_text_analysis_input_body),
            WalkthroughStep(WalkthroughTargets.TEXT_ANALYSIS_STATS, R.string.walkthrough_text_analysis_stats_title, R.string.walkthrough_text_analysis_stats_body),
        ),
    )

    /**
     * Tour of the number analysis screen: input, base and results. It starts once the input is
     * a valid number, as the bases and results only show then.
     */
    val NUMBER_ANALYSIS = Walkthrough(
        key = "number_analysis",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.NUMBER_ANALYSIS_INPUT, R.string.walkthrough_number_analysis_input_title, R.string.walkthrough_number_analysis_input_body),
            WalkthroughStep(WalkthroughTargets.NUMBER_ANALYSIS_BASES, R.string.walkthrough_number_analysis_bases_title, R.string.walkthrough_number_analysis_bases_body),
            WalkthroughStep(WalkthroughTargets.NUMBER_ANALYSIS_RESULTS, R.string.walkthrough_number_analysis_results_title, R.string.walkthrough_number_analysis_results_body),
        ),
    )

    /** Tour of the find and replace screen: text, find, replace, previews, saved filters, tools and Next. */
    val FIND_REPLACE = Walkthrough(
        key = "find_replace",
        // 2: added the preview step and moved the matching options into a sheet
        // 3: added the saved filters step
        version = 3,
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_TEXT, R.string.walkthrough_find_replace_text_title, R.string.walkthrough_find_replace_text_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_FIND, R.string.walkthrough_find_replace_find_title, R.string.walkthrough_find_replace_find_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_REPLACE, R.string.walkthrough_find_replace_replace_title, R.string.walkthrough_find_replace_replace_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_REPLACE_BUTTONS, R.string.walkthrough_find_replace_preview_title, R.string.walkthrough_find_replace_preview_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_SAVED, R.string.walkthrough_find_replace_saved_title, R.string.walkthrough_find_replace_saved_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_TOOLS, R.string.walkthrough_find_replace_tools_title, R.string.walkthrough_find_replace_tools_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_NEXT, R.string.walkthrough_find_replace_next_title, R.string.walkthrough_find_replace_next_body),
        ),
    )

    /**
     * Tour of regex on the find and replace screen: writing a pattern and reusing its capture
     * groups in the replacement. It starts the first time regex is turned on.
     */
    val FIND_REPLACE_REGEX = Walkthrough(
        key = "find_replace_regex",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_REGEX_FIND, R.string.walkthrough_find_replace_regex_find_title, R.string.walkthrough_find_replace_regex_find_body),
            WalkthroughStep(WalkthroughTargets.FIND_REPLACE_REGEX_REPLACE, R.string.walkthrough_find_replace_regex_replace_title, R.string.walkthrough_find_replace_regex_replace_body),
        ),
    )

    /** Text template screen, managing templates without any yet: how to create one. */
    val TEMPLATE_CREATE = Walkthrough(
        key = "template_create",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEMPLATE_CREATE, R.string.walkthrough_template_create_title, R.string.walkthrough_template_create_body),
        ),
    )

    /** Text template screen, managing templates: editing and deleting, once a template exists. */
    val TEMPLATE_EDIT = Walkthrough(
        key = "template_edit",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEMPLATE_FIRST, R.string.walkthrough_template_edit_title, R.string.walkthrough_template_edit_body),
        ),
    )

    /**
     * Text template screen, managing existing templates: [TEMPLATE_CREATE] and [TEMPLATE_EDIT]
     * in one walkthrough. Which of these is shown is decided by
     * `TextTemplateViewModel.manageWalkthroughs`.
     */
    val TEMPLATE_MANAGE = Walkthrough(
        key = "template_manage",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEMPLATE_CREATE, R.string.walkthrough_template_create_title, R.string.walkthrough_template_create_body),
            WalkthroughStep(WalkthroughTargets.TEMPLATE_FIRST, R.string.walkthrough_template_edit_title, R.string.walkthrough_template_edit_body),
        ),
    )

    /** Text template screen, opened with selected text: applying a template. */
    val TEMPLATE_APPLY = Walkthrough(
        key = "template_apply",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEMPLATE_FIRST, R.string.walkthrough_template_apply_title, R.string.walkthrough_template_apply_body),
        ),
    )

    /** Tour of the text actions screen: the preview, then the actions. */
    val TEXT_ACTIONS = Walkthrough(
        key = "text_actions",
        steps = listOf(
            WalkthroughStep(WalkthroughTargets.TEXT_ACTIONS_PREVIEW, R.string.walkthrough_text_actions_preview_title, R.string.walkthrough_text_actions_preview_body),
            WalkthroughStep(WalkthroughTargets.TEXT_ACTIONS_LIST, R.string.walkthrough_text_actions_list_title, R.string.walkthrough_text_actions_list_body),
        ),
    )

    /** Every walkthrough of the app; keys must be unique. */
    val ALL = listOf(
        MAIN, SIMULATION, TRANSFORM, TEXT_ANALYSIS, NUMBER_ANALYSIS, FIND_REPLACE,
        FIND_REPLACE_REGEX,
        TEMPLATE_CREATE, TEMPLATE_EDIT, TEMPLATE_MANAGE, TEMPLATE_APPLY, TEXT_ACTIONS,
    )
}
