package com.bulpara.auth

sealed class AuthState {
    data object SignedOut : AuthState()
    data object Loading : AuthState()
    data class SignedIn(val user: UserProfile) : AuthState()
    data class Error(val message: String) : AuthState()
}
