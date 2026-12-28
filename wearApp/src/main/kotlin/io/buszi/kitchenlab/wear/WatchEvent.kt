package io.buszi.kitchenlab.wear

sealed interface WatchEvent {
    data class Press(val buttonId: String) : WatchEvent
    data class OpenOnPhone(val link: String) : WatchEvent
    data object MessageDismissed : WatchEvent
}
