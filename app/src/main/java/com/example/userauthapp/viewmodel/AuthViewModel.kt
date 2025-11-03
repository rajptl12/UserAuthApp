package com.example.userauthapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

private val Application.dataStore by preferencesDataStore(name = "auth_prefs")

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = application.dataStore

    // Keys for DataStore
    companion object {
        private val USERNAME_KEY = stringPreferencesKey("username")
        private val PASSWORD_KEY = stringPreferencesKey("password")
        private val REMEMBER_ME_KEY = booleanPreferencesKey("remember_me")
    }

    // UI state flows
    private val _currentUser = MutableStateFlow<String?>(null)
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    private val _isUserRegistered = MutableStateFlow(false)
    val isUserRegistered: StateFlow<Boolean> = _isUserRegistered.asStateFlow()

    private val _rememberMe = MutableStateFlow(false)
    val rememberMe: StateFlow<Boolean> = _rememberMe.asStateFlow()

    init {
        loadUserData()
    }

    // Load user data and remember-me status
    private fun loadUserData() {
        viewModelScope.launch {
            dataStore.data.collect { prefs ->
                val savedUsername = prefs[USERNAME_KEY]
                val remember = prefs[REMEMBER_ME_KEY] ?: false
                _isUserRegistered.value = savedUsername != null
                _rememberMe.value = remember
                if (remember && savedUsername != null) {
                    _currentUser.value = savedUsername
                }
            }
        }
    }

    // Register new user
    fun registerUser(username: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[USERNAME_KEY] = username
                prefs[PASSWORD_KEY] = password
                prefs[REMEMBER_ME_KEY] = false // reset remember status
            }
            _isUserRegistered.value = true
        }
    }

    // Validate login credentials
    fun validateLogin(username: String, password: String): Boolean {
        return runBlocking {
            val prefs = dataStore.data.first()
            val savedUser = prefs[USERNAME_KEY]
            val savedPass = prefs[PASSWORD_KEY]
            if (username == savedUser && password == savedPass) {
                _currentUser.value = username
                true
            } else {
                false
            }
        }
    }

    // Check if user is registered
    fun isUserRegistered(): Boolean = runBlocking {
        val prefs = dataStore.data.first()
        prefs[USERNAME_KEY] != null
    }

    // Save “Remember Me” choice
    fun setRememberMe(remember: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[REMEMBER_ME_KEY] = remember
            }
            _rememberMe.value = remember
        }
    }

    // Logout and clear user session
    fun logout() {
        viewModelScope.launch(Dispatchers.IO) {
            dataStore.edit { prefs ->
                prefs[REMEMBER_ME_KEY] = false
            }
            _currentUser.value = null
        }
    }
}
