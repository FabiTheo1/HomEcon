package com.homecon.app.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SessionLockUiState(
    val userName: String = "",
    val needsOnboarding: Boolean = true,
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

    private val initialHasAccount = pinStorage.hasUserAndPin()

    private val _uiState = MutableStateFlow(
        SessionLockUiState(
            userName = pinStorage.getUserName(),
            needsOnboarding = !initialHasAccount,
            // Bloquea al iniciar solo si ya existe cuenta configurada.
            isLocked = initialHasAccount,
            isPinConfigured = initialHasAccount,
            biometricAvailable = biometricAvailable,
            showPinFallback = initialHasAccount && !biometricAvailable,
        ),
    )
    val uiState: StateFlow<SessionLockUiState> = _uiState.asStateFlow()

    // Crea usuario y PIN inicial antes de habilitar el acceso a la app.
    fun createUserAndPin(userName: String, pin: String, confirmPin: String) {
        val cleanName = userName.trim()
        if (cleanName.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Introduce un nombre de usuario") }
            return
        }
        if (pin.length < 4 || pin.any { !it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "El PIN debe tener al menos 4 dígitos") }
            return
        }
        if (pin != confirmPin) {
            _uiState.update { it.copy(errorMessage = "Los PIN no coinciden") }
            return
        }

        pinStorage.saveUserAndPin(cleanName, pin)
        _uiState.update {
            it.copy(
                userName = cleanName,
                needsOnboarding = false,
                isLocked = false,
                isPinConfigured = true,
                showPinFallback = false,
                errorMessage = null,
            )
        }
    }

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
            _uiState.update { it.copy(needsOnboarding = true, errorMessage = "PIN no configurado") }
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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            pinStorage: PinStorage,
            biometricAvailable: Boolean,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SessionLockViewModel(pinStorage, biometricAvailable) as T
        }
    }
}