package com.corphish.quicktools.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.corphish.quicktools.functions.ParsedTextAction
import com.corphish.quicktools.repository.SettingsRepository
import com.corphish.quicktools.usecases.TextActionDeterminationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TextActionViewModel @Inject constructor(
    private val textActionDeterminationUseCase: TextActionDeterminationUseCase,
    private val settingsRepository: SettingsRepository,
): ViewModel() {

    // Actions
    private val _textActionsFlow = MutableStateFlow<TexActionState>(TexActionState.Loading)
    val textActionsFlow = _textActionsFlow.asStateFlow()

    /**
     * Whether the result may be applied back to the selected text.
     *
     * @param readonly Whether the source app reported the selected text as read-only. Ignored if
     * the user chose to always offer Apply, as some apps report editable text as read-only.
     * @param forceCopy Whether the result must only be copied, which always wins.
     */
    fun canApply(readonly: Boolean, forceCopy: Boolean) =
        !forceCopy && (!readonly || settingsRepository.getAlwaysOfferApply())

    fun determineActions(text: String, canBeApplied: Boolean) {
        viewModelScope.launch {
            _textActionsFlow.value = TexActionState.Loading
            _textActionsFlow.value = TexActionState.Result(textActionDeterminationUseCase.buildTextActions(text, canBeApplied))
        }
    }

    fun performAction(action: ParsedTextAction) =
        textActionDeterminationUseCase.performAction(action)
}

sealed class TexActionState {
    data class Result(val actions: List<ParsedTextAction>): TexActionState()
    object Loading: TexActionState()
}