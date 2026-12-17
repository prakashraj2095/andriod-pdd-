package com.icuai.app.ui.viewmodel

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.icuai.app.data.ai.AIConversation
import com.icuai.app.data.ai.AIMessage
import com.icuai.app.data.ai.AIMessageStatus
import com.icuai.app.data.ai.AIRepository
import com.icuai.app.data.ai.AISender
import com.icuai.app.data.repository.AuthRepository
import com.icuai.app.data.repository.AuthSessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AIAssistantUiState(
    val conversation: AIConversation = AIConversation(),
    val isLoading: Boolean = false,
    val isTyping: Boolean = false,
    val errorMessage: String? = null,
    val promptText: String = "",
    val copiedMessageId: String? = null,
    val showClearDialog: Boolean = false,
    val isAuthenticated: Boolean = true,
    val contextNotice: String? = null
)

class AIAssistantViewModel(
    private val aiRepository: AIRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _promptText = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _isTyping = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _copiedMessageId = MutableStateFlow<String?>(null)
    private val _showClearDialog = MutableStateFlow(false)
    private val _contextNotice = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AIAssistantUiState> = combine(
        aiRepository.currentConversation,
        authRepository.sessionState,
        _promptText,
        _isLoading,
        _isTyping,
        _errorMessage,
        _copiedMessageId,
        _showClearDialog,
        _contextNotice
    ) { args ->
        val conversation = args[0] as AIConversation
        val session = args[1] as AuthSessionState
        val promptText = args[2] as String
        val isLoading = args[3] as Boolean
        val isTyping = args[4] as Boolean
        val errorMessage = args[5] as? String
        val copiedMessageId = args[6] as? String
        val showClearDialog = args[7] as Boolean
        val contextNotice = args[8] as? String

        val isAuthenticated = session is AuthSessionState.Authenticated
        AIAssistantUiState(
            conversation = conversation,
            isLoading = isLoading,
            isTyping = isTyping,
            errorMessage = errorMessage,
            promptText = promptText,
            copiedMessageId = copiedMessageId,
            showClearDialog = showClearDialog,
            isAuthenticated = isAuthenticated,
            contextNotice = contextNotice
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AIAssistantUiState()
    )

    fun onPromptTextChanged(newText: String) {
        _promptText.value = newText
        if (_errorMessage.value != null) {
            _errorMessage.value = null
        }
    }

    fun selectSuggestedPrompt(prompt: String) {
        _promptText.value = prompt
    }

    fun setContextPrompt(prompt: String, contextNotice: String? = null) {
        _promptText.value = prompt
        _contextNotice.value = contextNotice
    }

    fun submitPrompt(contextType: String? = null) {
        val prompt = _promptText.value.trim()
        if (prompt.isEmpty() || _isLoading.value) return

        _promptText.value = ""
        _errorMessage.value = null
        _isLoading.value = true
        _isTyping.value = true

        viewModelScope.launch {
            runCatching {
                aiRepository.sendMessageStream(prompt, contextType).collect { message ->
                    _isTyping.value = message.status == AIMessageStatus.SENDING
                    if (message.status == AIMessageStatus.ERROR) {
                        _errorMessage.value = message.content
                    }
                }
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Failed to generate AI response. Please try again."
            }
            _isLoading.value = false
            _isTyping.value = false
        }
    }

    fun retryLastMessage() {
        if (_isLoading.value) return
        _errorMessage.value = null
        _isLoading.value = true
        _isTyping.value = true

        viewModelScope.launch {
            runCatching {
                aiRepository.retryLastMessage().collect { message ->
                    _isTyping.value = message.status == AIMessageStatus.SENDING
                    if (message.status == AIMessageStatus.ERROR) {
                        _errorMessage.value = message.content
                    }
                }
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "Failed to retry message."
            }
            _isLoading.value = false
            _isTyping.value = false
        }
    }

    fun startNewConversation() {
        viewModelScope.launch {
            aiRepository.startNewConversation()
            _promptText.value = ""
            _errorMessage.value = null
            _contextNotice.value = null
        }
    }

    fun showClearConfirmationDialog() {
        _showClearDialog.value = true
    }

    fun dismissClearConfirmationDialog() {
        _showClearDialog.value = false
    }

    fun confirmClearHistory() {
        _showClearDialog.value = false
        viewModelScope.launch {
            aiRepository.clearCurrentConversation()
            _errorMessage.value = null
            _contextNotice.value = null
        }
    }

    fun copyMessageToClipboard(context: Context, message: AIMessage) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText("ICUAI AI Explanation", message.content)
        clipboard?.setPrimaryClip(clip)
        _copiedMessageId.value = message.id
        Toast.makeText(context, "Copied explanation to clipboard", Toast.LENGTH_SHORT).show()
    }

    companion object {
        fun factory(
            aiRepository: AIRepository,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AIAssistantViewModel(aiRepository, authRepository) as T
            }
        }
    }
}
