package com.bulpara.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

object AuthEntryPoint {

    fun createAuthManager(
        context: Context,
        config: AuthConfig,
        api: AuthApiService,
    ): AuthManager {
        return AuthManager(
            context = context.applicationContext,
            config = config,
            api = api,
        )
    }

    fun createViewModelFactory(authManager: AuthManager): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SignInViewModel(authManager = authManager) as T
            }
        }
    }

    fun createInterceptor(authManager: AuthManager): AuthInterceptor {
        return AuthInterceptor(authManager)
    }
}
