package com.example.bikesupport.data.remote
import com.example.bikesupport.data.local.TokenManager
import com.example.bikesupport.data.remote.api.AuthApiService


class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApiService: AuthApiService
)