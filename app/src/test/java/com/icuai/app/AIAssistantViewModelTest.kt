package com.icuai.app

import com.icuai.app.data.ai.AIConversation
import com.icuai.app.data.ai.AIMessage
import com.icuai.app.data.ai.AIMessageStatus
import com.icuai.app.data.ai.AIRepository
import com.icuai.app.data.ai.AISender
import com.icuai.app.data.models.UserProfile
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthResult
import com.icuai.app.data.repository.AuthSessionState
import com.icuai.app.ui.viewmodel.AIAssistantViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeAIRepository : AIRepository {
    private val _currentConversation = MutableStateFlow(AIConversation())
    override val currentConversation: StateFlow<AIConversation> = _currentConversation.asStateFlow()
    override val isConfigured: Boolean = true
    var shouldEmitError: Boolean = false
    var sendCalls: Int = 0
    var retryCalls: Int = 0

    override suspend fun sendMessageStream(prompt: String, contextType: String?): Flow<AIMessage> = flow {
        sendCalls++
        val userMsg = AIMessage(
            sender = AISender.USER,
            content = prompt,
            status = AIMessageStatus.SENT
        )
        val assistantMsg = if (shouldEmitError) {
            AIMessage(
                sender = AISender.ASSISTANT,
                content = "Network error while contacting Gemini.",
                status = AIMessageStatus.ERROR
            )
        } else {
            AIMessage(
                sender = AISender.ASSISTANT,
                content = "Explanation for: $prompt",
                status = AIMessageStatus.SENT
            )
        }
        _currentConversation.value = _currentConversation.value.copy(
            messages = _currentConversation.value.messages + userMsg + assistantMsg
        )
        emit(assistantMsg)
    }

    override suspend fun sendMessage(prompt: String, contextType: String?): AIMessage =
        AIMessage(sender = AISender.ASSISTANT, content = "Explanation for: $prompt", status = AIMessageStatus.SENT)

    override suspend fun retryLastMessage(): Flow<AIMessage> = flow {
        retryCalls++
        val recovered = AIMessage(
            sender = AISender.ASSISTANT,
            content = "Recovered explanation",
            status = AIMessageStatus.SENT
        )
        emit(recovered)
    }

    override suspend fun startNewConversation(): AIConversation {
        val conv = AIConversation()
        _currentConversation.value = conv
        return conv
    }

    override suspend fun clearCurrentConversation() {
        _currentConversation.value = AIConversation()
    }

    override suspend fun loadUserConversations(): List<AIConversation> = emptyList()
}

private class FakeAIAuthRepository : AuthRepository {
    private val _sessionState = MutableStateFlow<AuthSessionState>(
        AuthSessionState.Authenticated("uid-ai", "doc@icuai.edu", null)
    )
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()
    override val isFirebaseConfigured: Boolean = true
    override suspend fun login(email: String, password: String): AuthResult<UserProfile?> = AuthResult.Error("stub")
    override suspend fun register(fullName: String, email: String, password: String): AuthResult<UserProfile> = AuthResult.Error("stub")
    override suspend fun sendPasswordReset(email: String): AuthResult<Unit> = AuthResult.Success(Unit)
    override suspend fun refreshUserProfile(): AuthResult<UserProfile?> = AuthResult.Success(null)
    override suspend fun logout() {}
}

@OptIn(ExperimentalCoroutinesApi::class)
class AIAssistantViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun submitPrompt_updatesConversationAndClearsInput() = runTest {
        val vm = AIAssistantViewModel(FakeAIRepository(), FakeAIAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onPromptTextChanged("Explain Norepinephrine")
        vm.submitPrompt()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertEquals("", state.promptText)
        assertFalse(state.isLoading)
        assertEquals(2, state.conversation.messages.size)
        assertEquals("Explain Norepinephrine", state.conversation.messages[0].content)
        assertTrue(state.conversation.messages[1].content.contains("Explanation for: Explain Norepinephrine"))
    }

    @Test
    fun confirmClearHistory_clearsMessages() = runTest {
        val vm = AIAssistantViewModel(FakeAIRepository(), FakeAIAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.selectSuggestedPrompt("Explain a clinical protocol")
        vm.submitPrompt()
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.conversation.messages.size)

        vm.showClearConfirmationDialog()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showClearDialog)
        vm.confirmClearHistory()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.showClearDialog)
        assertTrue(vm.uiState.value.conversation.messages.isEmpty())
    }

    @Test
    fun submitPrompt_ignoresBlankInput() = runTest {
        val repo = FakeAIRepository()
        val vm = AIAssistantViewModel(repo, FakeAIAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onPromptTextChanged("   ")
        vm.submitPrompt()
        advanceUntilIdle()

        assertEquals(0, repo.sendCalls)
        assertTrue(vm.uiState.value.conversation.messages.isEmpty())
    }

    @Test
    fun submitPrompt_surfacesErrorState_andRetryClearsIt() = runTest {
        val repo = FakeAIRepository().apply { shouldEmitError = true }
        val vm = AIAssistantViewModel(repo, FakeAIAuthRepository())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onPromptTextChanged("Explain Vasopressin")
        vm.submitPrompt()
        advanceUntilIdle()

        assertEquals("Network error while contacting Gemini.", vm.uiState.value.errorMessage)
        assertFalse(vm.uiState.value.isLoading)

        repo.shouldEmitError = false
        vm.retryLastMessage()
        advanceUntilIdle()

        assertEquals(1, repo.retryCalls)
        assertEquals(null, vm.uiState.value.errorMessage)
    }
}
