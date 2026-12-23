package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.model.ApprovedIntegration
import com.cyberaccount.ai.model.WorkflowType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class WebsiteUiState(
    val urlInput: String = "https://portal.cyberaccount.ai",
    val validationStatus: String = "READY FOR URL VALIDATION",
    val isApproved: Boolean = false,
    val approvedIntegrations: List<ApprovedIntegration> = emptyList(),
    val consoleOutput: List<String> = listOf("[CONSOLE] Awaiting authorized portal URL...")
)

class WebsiteViewModel(
    private val repository: CyberRepository
) : ViewModel() {

    private val localState = MutableStateFlow(WebsiteUiState())

    val uiState: StateFlow<WebsiteUiState> = combine(
        localState,
        repository.approvedIntegrations
    ) { state, allowlist ->
        state.copy(approvedIntegrations = allowlist)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WebsiteUiState()
    )

    fun onUrlChanged(newUrl: String) {
        localState.update {
            it.copy(
                urlInput = newUrl,
                isApproved = false,
                validationStatus = "URL MODIFIED // VALIDATION REQUIRED"
            )
        }
    }

    fun selectIntegration(host: String) {
        val fullUrl = "https://$host"
        onUrlChanged(fullUrl)
        validateUrl()
    }

    fun validateUrl() {
        val currentUrl = localState.value.urlInput
        val (approved, message) = repository.validateWebsiteUrl(currentUrl)
        localState.update {
            it.copy(
                isApproved = approved,
                validationStatus = message,
                consoleOutput = (it.consoleOutput + "[CHECK] $message").takeLast(12)
            )
        }
    }

    fun startRegistrationWorkflow() {
        val current = localState.value
        if (!current.isApproved) {
            validateUrl()
            if (!localState.value.isApproved) return
        }
        repository.startWorkflow(WorkflowType.WEBSITE_REGISTRATION, current.urlInput.trim())
        localState.update {
            it.copy(
                consoleOutput = (it.consoleOutput + "[EXEC] Registration workflow dispatched").takeLast(12)
            )
        }
    }
}
