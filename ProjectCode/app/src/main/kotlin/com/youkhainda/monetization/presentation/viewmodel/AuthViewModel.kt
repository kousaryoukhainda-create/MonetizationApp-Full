package com.youkhainda.monetization.presentation.viewmodel

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youkhainda.monetization.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

// ==================== Login ViewModel ====================

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val showPassword: Boolean = false
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(LoginUiState())
    val uiState: State<LoginUiState> = _uiState

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(showPassword = !_uiState.value.showPassword)
    }

    fun login() {
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password

        // Validation
        if (email.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email is required")
            return
        }
        if (password.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Password is required")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val deviceId = getDeviceId()
            val result = authRepository.login(email, password, deviceId)

            result.onSuccess {
                Timber.d("Login successful")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
            }.onFailure { exception ->
                Timber.e(exception, "Login failed")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Login failed. Please try again."
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun getDeviceId(): String {
        return try {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: "unknown"
        } catch (e: Exception) {
            Timber.e(e, "Error getting device ID")
            "unknown"
        }
    }
}

// ==================== Signup ViewModel ====================

data class SignupUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val referralCode: String = "",
    val acceptedTerms: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val showPassword: Boolean = false,
    val showConfirmPassword: Boolean = false
)

@HiltViewModel
class SignupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(SignupUiState())
    val uiState: State<SignupUiState> = _uiState

    fun onFullNameChanged(fullName: String) {
        _uiState.value = _uiState.value.copy(fullName = fullName, errorMessage = null)
    }

    fun onEmailChanged(email: String) {
        _uiState.value = _uiState.value.copy(email = email, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        _uiState.value = _uiState.value.copy(password = password, errorMessage = null)
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, errorMessage = null)
    }

    fun onReferralCodeChanged(code: String) {
        _uiState.value = _uiState.value.copy(referralCode = code)
    }

    fun onTermsAccepted(accepted: Boolean) {
        _uiState.value = _uiState.value.copy(acceptedTerms = accepted, errorMessage = null)
    }

    fun togglePasswordVisibility() {
        _uiState.value = _uiState.value.copy(showPassword = !_uiState.value.showPassword)
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.value = _uiState.value.copy(showConfirmPassword = !_uiState.value.showConfirmPassword)
    }

    fun signup() {
        val fullName = _uiState.value.fullName.trim()
        val email = _uiState.value.email.trim()
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword
        val referralCode = _uiState.value.referralCode.trim().ifEmpty { null }
        val acceptedTerms = _uiState.value.acceptedTerms

        // Validation
        when {
            fullName.isEmpty() -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Full name is required")
            }
            email.isEmpty() -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Email is required")
            }
            !isValidEmail(email) -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Please enter a valid email")
            }
            password.isEmpty() -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Password is required")
            }
            password.length < 8 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Password must be at least 8 characters")
            }
            password != confirmPassword -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Passwords do not match")
            }
            !acceptedTerms -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Please accept the Terms and Conditions")
            }
            else -> {
                performSignup(fullName, email, password, referralCode)
            }
        }
    }

    private fun performSignup(fullName: String, email: String, password: String, referralCode: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val deviceId = getDeviceId()
            val result = authRepository.signup(email, password, fullName, deviceId, referralCode)

            result.onSuccess {
                Timber.d("Signup successful")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true
                )
            }.onFailure { exception ->
                Timber.e(exception, "Signup failed")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Signup failed. Please try again."
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun getDeviceId(): String {
        return try {
            Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ANDROID_ID
            ) ?: "unknown"
        } catch (e: Exception) {
            Timber.e(e, "Error getting device ID")
            "unknown"
        }
    }
}

// ==================== Auth Status ViewModel ====================

data class AuthStatusUiState(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val email: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class AuthStatusViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = mutableStateOf(AuthStatusUiState())
    val uiState: State<AuthStatusUiState> = _uiState

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            authRepository.isLoggedIn().collect { isLoggedIn ->
                _uiState.value = _uiState.value.copy(isLoggedIn = isLoggedIn)
            }
        }

        viewModelScope.launch {
            authRepository.getCurrentUserId().collect { userId ->
                _uiState.value = _uiState.value.copy(userId = userId)
            }
        }

        viewModelScope.launch {
            authRepository.getCurrentEmail().collect { email ->
                _uiState.value = _uiState.value.copy(
                    email = email,
                    isLoading = false
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthStatusUiState(isLoggedIn = false, isLoading = false)
        }
    }
}
