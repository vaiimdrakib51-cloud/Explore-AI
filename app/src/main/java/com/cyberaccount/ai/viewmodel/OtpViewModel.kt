package com.cyberaccount.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberaccount.ai.data.CyberRepository
import com.cyberaccount.ai.model.OtpChallenge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class OtpUiState(
    val challenge: OtpChallenge = OtpChallenge(),
    val otpInput: String = "",
    val feedback: String = "MANUAL USER AUTHORIZATION REQUIRED",
    val isError: Boolean = false,
    val isCompleted: Boolean = false
)

class OtpViewModel(
    private val repository: CyberRepository
) : ViewModel() {

    private val localState = MutableStateFlow(OtpUiState())

    val uiState: StateFlow<OtpUiState> = combine(
        localState,
        repository.otpChallenge
    ) { local, challenge ->
        local.copy(challenge = challenge)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OtpUiState()
    )

    fun onOtpChanged(input: String) {
        val digitsOnly = input.filter { it.isDigit() }.take(8)
        localState.update {
            it.copy(otpInput = digitsOnly, isError = false)
        }
    }

    fun submitOtp() {
        val code = localState.value.otpInput
        val accepted = repository.submitManualOtp(code)
        // Immediately wipe OTP from UI memory after handoff
        localState.update {
            it.copy(
                otpInput = "",
                isError = !accepted,
                isCompleted = accepted,
                feedback = if (accepted) {
                    "VERIFICATION COMPLETED // TOKEN CLEARED"
                } else {
                    "INVALID OTP: ENTER 4 TO 8 DIGITS MANUALLY"
                }
            )
        }
    }

    fun cancelOtp() {
        localState.update {
            it.copy(
                otpInput = "",
                isError = false,
                isCompleted = false,
                feedback = "VERIFICATION CANCELLED BY OPERATOR"
            )
        }
        repository.cancelManualOtp()
    }
}
