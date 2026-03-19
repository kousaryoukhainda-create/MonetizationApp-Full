package com.youkhainda.monetization.domain.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.youkhainda.monetization.data.local.UserDao
import com.youkhainda.monetization.data.model.LoginRequest
import com.youkhainda.monetization.data.model.SignupRequest
import com.youkhainda.monetization.data.model.UserEntity
import com.youkhainda.monetization.data.remote.ApiService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val dataStore: DataStore<Preferences>
) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val encryptedSharedPreferences = EncryptedSharedPreferences.create(
        context,
        "auth_secure",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private object PreferencesKeys {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val USER_ID = stringPreferencesKey("user_id")
        val EMAIL = stringPreferencesKey("email")
        val IS_LOGGED_IN = stringPreferencesKey("is_logged_in")
    }

    /**
     * Login user with email and password
     */
    suspend fun login(email: String, password: String, deviceId: String): Result<Unit> {
        return try {
            val request = LoginRequest(
                email = email.trim(),
                password = password,
                deviceId = deviceId
            )

            val response = apiService.login(request)

            if (response.success && response.data != null) {
                val authData = response.data
                val user = authData.user

                // Save to secure storage
                saveAuthToken(authData.token)
                saveUserId(user.userId)
                saveEmail(user.email)
                markAsLoggedIn(true)

                // Save user to local database
                val userEntity = UserEntity(
                    userId = user.userId,
                    email = user.email,
                    fullName = user.fullName,
                    deviceId = deviceId,
                    profileImageUrl = user.profileImageUrl,
                    totalEarnings = user.totalEarnings,
                    currentBalance = user.currentBalance,
                    level = user.level,
                    attentionXp = user.attentionXp,
                    loginStreak = user.loginStreak,
                    createdAt = user.createdAt
                )
                userDao.insertUser(userEntity)

                Timber.d("Login successful for user: ${user.email}")
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Login failed"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Login error")
            Result.failure(e)
        }
    }

    /**
     * Register new user
     */
    suspend fun signup(
        email: String,
        password: String,
        fullName: String,
        deviceId: String,
        referralCode: String? = null
    ): Result<Unit> {
        return try {
            // Validate inputs
            if (!isValidEmail(email)) {
                return Result.failure(Exception("Invalid email format"))
            }
            if (password.length < 8) {
                return Result.failure(Exception("Password must be at least 8 characters"))
            }

            val request = SignupRequest(
                email = email.trim(),
                password = password,
                fullName = fullName.trim(),
                deviceId = deviceId,
                referralCode = referralCode
            )

            val response = apiService.signup(request)

            if (response.success && response.data != null) {
                val authData = response.data
                val user = authData.user

                // Save to secure storage
                saveAuthToken(authData.token)
                saveUserId(user.userId)
                saveEmail(user.email)
                markAsLoggedIn(true)

                // Save user to local database
                val userEntity = UserEntity(
                    userId = user.userId,
                    email = user.email,
                    fullName = user.fullName,
                    deviceId = deviceId,
                    profileImageUrl = user.profileImageUrl,
                    totalEarnings = user.totalEarnings,
                    currentBalance = user.currentBalance,
                    level = user.level,
                    attentionXp = user.attentionXp,
                    loginStreak = user.loginStreak,
                    createdAt = user.createdAt
                )
                userDao.insertUser(userEntity)

                Timber.d("Signup successful for user: ${user.email}")
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message ?: "Signup failed"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Signup error")
            Result.failure(e)
        }
    }

    /**
     * Logout user
     */
    suspend fun logout(): Result<Unit> {
        return try {
            val token = getAuthToken()
            if (token.isNotEmpty()) {
                apiService.logout("Bearer $token")
            }

            // Clear local data
            clearAuthData()
            Timber.d("Logout successful")
            Result.success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Logout error")
            // Clear local data even if API call fails
            clearAuthData()
            Result.success(Unit)
        }
    }

    /**
     * Refresh authentication token
     */
    suspend fun refreshToken(): Result<String> {
        return try {
            val currentToken = getAuthToken()
            if (currentToken.isEmpty()) {
                return Result.failure(Exception("No token to refresh"))
            }

            val response = apiService.refreshToken("Bearer $currentToken")

            if (response.success && response.data != null) {
                val newToken = response.data.token
                saveAuthToken(newToken)
                Timber.d("Token refreshed successfully")
                Result.success(newToken)
            } else {
                Result.failure(Exception("Token refresh failed"))
            }
        } catch (e: Exception) {
            Timber.e(e, "Token refresh error")
            Result.failure(e)
        }
    }

    /**
     * Get current authentication token
     */
    fun getAuthToken(): String {
        return try {
            encryptedSharedPreferences.getString("auth_token", "") ?: ""
        } catch (e: Exception) {
            Timber.e(e, "Error retrieving auth token")
            ""
        }
    }

    /**
     * Check if user is logged in
     */
    fun isLoggedIn(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] == "true"
        }
    }

    /**
     * Get current user ID
     */
    fun getCurrentUserId(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[PreferencesKeys.USER_ID] ?: ""
        }
    }

    /**
     * Get current user email
     */
    fun getCurrentEmail(): Flow<String> {
        return dataStore.data.map { preferences ->
            preferences[PreferencesKeys.EMAIL] ?: ""
        }
    }

    // ==================== Private Helpers ====================

    private suspend fun saveAuthToken(token: String) {
        try {
            encryptedSharedPreferences.edit()
                .putString("auth_token", token)
                .apply()
        } catch (e: Exception) {
            Timber.e(e, "Error saving auth token")
        }
    }

    private suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_ID] = userId
        }
    }

    private suspend fun saveEmail(email: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.EMAIL] = email
        }
    }

    private suspend fun markAsLoggedIn(isLoggedIn: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = isLoggedIn.toString()
        }
    }

    private suspend fun clearAuthData() {
        try {
            encryptedSharedPreferences.edit()
                .clear()
                .apply()
        } catch (e: Exception) {
            Timber.e(e, "Error clearing encrypted preferences")
        }

        dataStore.edit { preferences ->
            preferences.clear()
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
