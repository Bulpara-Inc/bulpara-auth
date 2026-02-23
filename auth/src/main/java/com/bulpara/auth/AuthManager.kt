package com.bulpara.auth

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "bulpara_auth")

class AuthManager(
    context: Context,
    internal val config: AuthConfig,
    private val api: AuthApiService,
) {
    private val dataStore = context.applicationContext.authDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isSignedIn = MutableStateFlow(false)
    val isSignedIn: StateFlow<Boolean> = _isSignedIn.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _authToken = MutableStateFlow<String?>(null)
    val authToken: StateFlow<String?> = _authToken.asStateFlow()

    init {
        scope.launch {
            val token = dataStore.data.map { it[KEY_AUTH_TOKEN] }.first()
            if (token != null) {
                _authToken.value = token
                _isSignedIn.value = true
                try {
                    val profile = api.getMe()
                    updateProfile(profile)
                    _authState.value = AuthState.SignedIn(profile)
                } catch (e: Exception) {
                    val cached = loadCachedProfile()
                    if (cached != null) {
                        _userProfile.value = cached
                        _authState.value = AuthState.SignedIn(cached)
                    } else {
                        signOut()
                    }
                }
            } else {
                _authState.value = AuthState.SignedOut
            }
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<AuthResponse> {
        _authState.value = AuthState.Loading
        return try {
            val response = api.googleAuth(GoogleAuthRequest(idToken))
            dataStore.edit { it[KEY_AUTH_TOKEN] = response.token }
            _authToken.value = response.token
            _isSignedIn.value = true
            updateProfile(response.user)
            _authState.value = AuthState.SignedIn(response.user)
            Result.success(response)
        } catch (e: Exception) {
            _authState.value = AuthState.Error(e.message ?: "Sign-in failed")
            Result.failure(e)
        }
    }

    suspend fun refreshProfile(): Result<UserProfile> {
        return try {
            val profile = api.getMe()
            updateProfile(profile)
            _authState.value = AuthState.SignedIn(profile)
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_AUTH_TOKEN)
            prefs.remove(KEY_USER_EMAIL)
            prefs.remove(KEY_USER_TIER)
            prefs.remove(KEY_CREDITS_REMAINING)
            prefs.remove(KEY_CREDITS_RESET_DATE)
        }
        _authToken.value = null
        _isSignedIn.value = false
        _userProfile.value = null
        _authState.value = AuthState.SignedOut
    }

    private suspend fun updateProfile(profile: UserProfile) {
        _userProfile.value = profile
        dataStore.edit {
            it[KEY_USER_EMAIL] = profile.email
            it[KEY_USER_TIER] = profile.tier
            it[KEY_CREDITS_REMAINING] = profile.creditsRemaining
            it[KEY_CREDITS_RESET_DATE] = profile.creditsResetDate
        }
    }

    private suspend fun loadCachedProfile(): UserProfile? {
        val prefs = dataStore.data.first()
        val email = prefs[KEY_USER_EMAIL] ?: return null
        return UserProfile(
            id = "",
            email = email,
            tier = prefs[KEY_USER_TIER] ?: "free",
            creditsRemaining = prefs[KEY_CREDITS_REMAINING] ?: 0,
            creditsResetDate = prefs[KEY_CREDITS_RESET_DATE] ?: "",
        )
    }

    companion object {
        private val KEY_AUTH_TOKEN = stringPreferencesKey("bulpara_auth_token")
        private val KEY_USER_EMAIL = stringPreferencesKey("bulpara_auth_email")
        private val KEY_USER_TIER = stringPreferencesKey("bulpara_auth_tier")
        private val KEY_CREDITS_REMAINING = intPreferencesKey("bulpara_auth_credits")
        private val KEY_CREDITS_RESET_DATE = stringPreferencesKey("bulpara_auth_reset_date")
    }
}
