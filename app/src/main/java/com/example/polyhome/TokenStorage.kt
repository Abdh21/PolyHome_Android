package com.example.polyhome

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.tokenStore by preferencesDataStore(name = "auth")

class TokenStorage(private val context: Context) {

    private val tokenKey = stringPreferencesKey("token")

    suspend fun saveToken(token: String) {
        context.tokenStore.edit { preferences ->
            preferences[tokenKey] = token
        }
    }

    suspend fun getToken(): String {
        val preferences = context.tokenStore.data.first()
        return preferences[tokenKey] ?: ""
    }
}