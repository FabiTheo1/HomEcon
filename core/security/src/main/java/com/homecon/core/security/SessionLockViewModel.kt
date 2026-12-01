package com.homecon.core.security

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SessionLockUiState(
    val isLocked: Boolean = true,
    val isPinConfigured: Boolean = false,
    val biometricAvailable: Boolean = false,
    val showPinFallback: Boolean = false,
    val errorMessage: String? = null,
)

class SessionLockViewModel(
    private val pinStorage: PinStorage,
    biometricAvailable: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SessionLockUiState(
            isLocked = pinStorage.hasPin() || biometricAvailable,
            isPinConfigured = pinStorage.hasPin(),
            biometricAvailable = biometricAvailable,
            showPinFallback = !biometricAvailable && pinStorage.hasPin(),
        ),
    )
    val uiState: StateFlow<SessionLockUiState> = _uiState.asStateFlow()

    fun onBiometricSucceeded() {
        _uiState.update { it.copy(isLocked = false, showPinFallback = false, errorMessage = null) }
    }

    fun onBiometricFallbackToPin() {
        _uiState.update { it.copy(showPinFallback = true, errorMessage = null) }
    }

    fun onBiometricError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun submitPin(pin: String) {
        if (!pinStorage.hasPin()) {
            _uiState.update { it.copy(errorMessage = "PIN no configurado") }
            return
        }
        if (pinStorage.verifyPin(pin)) {
            _uiState.update { it.copy(isLocked = false, errorMessage = null) }
        } else {
            _uiState.update { it.copy(errorMessage = "PIN incorrecto") }
        }
    }

    fun configurePin(pin: String) {
        if (pin.length < 4) {
            _uiState.update { it.copy(errorMessage = "El PIN debe tener al menos 4 dígitos") }
            return
        }
        pinStorage.savePin(pin)
        _uiState.update { it.copy(isPinConfigured = true, errorMessage = null) }
    }

    fun lockSession() {
        _uiState.update {
            it.copy(
                isLocked = it.isPinConfigured || it.biometricAvailable,
                showPinFallback = !it.biometricAvailable && it.isPinConfigured,
                errorMessage = null,
            )
        }
    }
}
