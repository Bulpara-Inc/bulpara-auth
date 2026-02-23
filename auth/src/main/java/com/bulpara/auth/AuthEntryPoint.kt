package com.bulpara.auth

import android.content.Context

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

    fun createInterceptor(authManager: AuthManager): AuthInterceptor {
        return AuthInterceptor(authManager)
    }
}
