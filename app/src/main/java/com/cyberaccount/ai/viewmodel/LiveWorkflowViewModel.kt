package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.model.ActivityLogEntry
import com.cyberaccount.ai.model.LiveWorkflowState
import com.cyberaccount.ai.model.WorkflowType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LiveWorkflowUiState(
    val liveState: LiveWorkflowState = LiveWorkflowState(),
    val logs: List<ActivityLogEntry> = emptyList()
)

class LiveWorkflowViewModel(
    private val repository: CyberRepository
) : ViewModel() {

    val uiState: StateFlow<LiveWorkflowUiState> = combine(
        repository.liveWorkflowState,
        repository.activityLogs
    ) { state, allLogs ->
        LiveWorkflowUiState(
            liveState = state,
            logs = allLogs.takeLast(30)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LiveWorkflowUiState()
    )

    fun launchWorkflow(type: WorkflowType) {
        repository.startWorkflow(type)
    }

    fun abortWorkflow() {
        repository.cancelActiveWorkflow()
    }
}
