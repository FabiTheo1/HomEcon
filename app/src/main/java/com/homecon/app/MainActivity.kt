package com.homecon.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.homecon.app.security.BiometricAuthManager
import com.homecon.app.security.PinStorage
import com.homecon.app.security.SessionLockViewModel
import com.homecon.app.ui.OnboardingPinScreen
import com.homecon.app.ui.PinUnlockScreen
import com.homecon.app.ui.navigation.AdaptiveNavigationScaffold
import com.homecon.app.ui.navigation.HomEconNavHost
import com.homecon.app.ui.theme.HomEconTheme

class MainActivity : FragmentActivity() {

    private val biometricAuthManager = BiometricAuthManager()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HomEconTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val context = LocalContext.current
                    val pinStorage = PinStorage(context.applicationContext)
                    val biometricAvailable = biometricAuthManager.canAuthenticate(context)
                    val lockViewModel: SessionLockViewModel = viewModel(
                        factory = SessionLockViewModel.provideFactory(pinStorage, biometricAvailable),
                    )
                    // Observa el estado de alta inicial y bloqueo de sesion.
                    val lockState by lockViewModel.uiState.collectAsStateWithLifecycle()

                    when {
                        lockState.needsOnboarding -> {
                            OnboardingPinScreen(
                                errorMessage = lockState.errorMessage,
                                onCreateAccount = lockViewModel::createUserAndPin,
                                onClearError = lockViewModel::clearError,
                            )
                        }

                        lockState.isLocked -> {
                            PinUnlockScreen(
                                userName = lockState.userName,
                                biometricAvailable = lockState.biometricAvailable,
                                errorMessage = lockState.errorMessage,
                                onSubmitPin = lockViewModel::submitPin,
                                onRequestBiometric = {
                                    biometricAuthManager.authenticate(
                                        activity = this@MainActivity,
                                        title = "Desbloquear HomEcon",
                                        subtitle = "Confirma tu identidad",
                                        negativeButtonText = "Usar PIN",
                                        onSuccess = lockViewModel::onBiometricSucceeded,
                                        onFallbackToPin = lockViewModel::onBiometricFallbackToPin,
                                        onError = lockViewModel::onBiometricError,
                                    )
                                },
                                onClearError = lockViewModel::clearError,
                            )
                        }

                        else -> {
                            val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
                            val navController = rememberNavController()
                            AdaptiveNavigationScaffold(
                                navController = navController,
                                widthSizeClass = windowSizeClass.widthSizeClass,
                            ) { isExpandedPane ->
                                HomEconNavHost(
                                    navController = navController,
                                    isExpandedScreen = isExpandedPane,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
