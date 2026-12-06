package com.example.bikesupport.data.repository

import com.example.bikesupport.data.local.TokenManager

import com.example.bikesupport.data.remote.api.AuthApiService


class AuthRepository(
    private val authApiService: AuthApiService,
    private val tokenManager: TokenManager
)