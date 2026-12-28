package io.buszi.kitchenlab.wear

import io.buszi.kitchenlab.core.watch.WatchSummary
import io.buszi.kitchenlab.wear.phone.PhoneConnection
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class WatchViewModelTest {
    private class FakePhone : PhoneConnection {
        override val summary = MutableStateFlow<WatchSummary?>(null)
        val pressed = mutableListOf<String>()
        var answer = CompletableDeferred<Boolean>()
        override suspend fun press(buttonId: String): Boolean {
            pressed += buttonId
            return answer.await()
        }
        override suspend fun open(link: String) = answer.await()
    }

    private val phone = FakePhone()
    private val viewModel by lazy { WatchViewModel(phone) }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun test(block: suspend TestScope.() -> Unit) = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        block()
    }

    @Test
    fun aButtonIsSentOnceUntilThePhoneAnswers() = test {
        repeat(2) { viewModel.onEvent(WatchEvent.Press("stop")) }
        assertEquals(listOf("stop"), phone.pressed)
        assertEquals(setOf("stop"), viewModel.uiState.value.pressedButtons)
        phone.answer.complete(true)
        assertEquals(emptySet(), viewModel.uiState.value.pressedButtons)
        assertFalse(viewModel.uiState.value.isPhoneMissing)
    }

    @Test
    fun saysThatThePhoneIsMissing() = test {
        phone.answer.complete(false)
        listOf(WatchEvent.Press("stop"), WatchEvent.OpenOnPhone("link")).forEach { event ->
            viewModel.onEvent(event)
            assertTrue(viewModel.uiState.value.isPhoneMissing)
            viewModel.onEvent(WatchEvent.MessageDismissed)
            assertFalse(viewModel.uiState.value.isPhoneMissing)
        }
    }

    @Test
    fun saysThatItIsOpenOnThePhone() = test {
        phone.answer.complete(true)
        viewModel.onEvent(WatchEvent.OpenOnPhone("link"))
        assertTrue(viewModel.uiState.value.isOpenedOnPhone)
    }
}
