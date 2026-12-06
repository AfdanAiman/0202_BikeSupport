package com.example.bikesupport.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

import androidx.datastore.preferences.preferencesDataStore


private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bikesupport_session_prefs"
)