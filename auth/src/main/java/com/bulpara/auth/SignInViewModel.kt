package com.bulpara.auth

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SignInUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
)

class SignInViewModel(
    internal val authManager: AuthManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = SignInUiState(isLoading = true)
            try {
                val credentialManager = CredentialManager.create(activity)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(authManager.config.googleWebClientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(activity, request)
                val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data)

                authManager.signInWithGoogle(googleIdToken.idToken)
                _uiState.value = SignInUiState()
            } catch (_: GetCredentialCancellationException) {
                _uiState.value = SignInUiState()
            } catch (e: Exception) {
                _uiState.value = SignInUiState(
                    error = "Something went wrong. Please try again.",
                )
            }
        }
    }
}
