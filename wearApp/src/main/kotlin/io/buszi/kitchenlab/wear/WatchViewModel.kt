package io.buszi.kitchenlab.wear

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.buszi.kitchenlab.wear.phone.PhoneConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WatchViewModel(private val phone: PhoneConnection) : ViewModel() {
    private val mutableUiState = MutableStateFlow(WatchUiState())
    val uiState: StateFlow<WatchUiState> = combine(mutableUiState, phone.summary) { state, summary -> state.copy(isLoading = false, summary = summary) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WatchUiState())

    fun onEvent(event: WatchEvent) {
        when (event) {
            is WatchEvent.Press -> press(event.buttonId)
            is WatchEvent.OpenOnPhone -> viewModelScope.launch {
                val isOpened = phone.open(event.link)
                mutableUiState.update { it.copy(isOpenedOnPhone = isOpened, isPhoneMissing = !isOpened) }
            }
            WatchEvent.MessageDismissed -> mutableUiState.update { it.copy(isPhoneMissing = false, isOpenedOnPhone = false) }
        }
    }

    private fun press(buttonId: String) {
        if (buttonId in mutableUiState.value.pressedButtons) return
        mutableUiState.update { it.copy(pressedButtons = it.pressedButtons + buttonId) }
        viewModelScope.launch {
            // What changed comes back as a new summary.
            val isReached = phone.press(buttonId)
            mutableUiState.update { it.copy(pressedButtons = it.pressedButtons - buttonId, isPhoneMissing = !isReached) }
        }
    }
}
