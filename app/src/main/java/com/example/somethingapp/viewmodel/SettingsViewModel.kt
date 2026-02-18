package com.example.somethingapp.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = application.dataStore

    companion object {
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val DARK_MODE = stringPreferencesKey("dark_mode") // system, dark, light
    }

    val pinEnabled: StateFlow<Boolean> = dataStore.data
        .map { it[PIN_ENABLED] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val pinCode: StateFlow<String> = dataStore.data
        .map { it[PIN_CODE] ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val currencySymbol: StateFlow<String> = dataStore.data
        .map { it[CURRENCY_SYMBOL] ?: "₹" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "₹")

    val ownerName: StateFlow<String> = dataStore.data
        .map { it[OWNER_NAME] ?: "" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val remindersEnabled: StateFlow<Boolean> = dataStore.data
        .map { it[REMINDERS_ENABLED] ?: true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val onboardingComplete: StateFlow<Boolean> = dataStore.data
        .map { it[ONBOARDING_COMPLETE] ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val darkMode: StateFlow<String> = dataStore.data
        .map { it[DARK_MODE] ?: "system" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    fun setPinEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[PIN_ENABLED] = enabled }
        }
    }

    fun setPinCode(code: String) {
        viewModelScope.launch {
            dataStore.edit { it[PIN_CODE] = code }
        }
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            dataStore.edit { it[CURRENCY_SYMBOL] = symbol }
        }
    }

    fun setOwnerName(name: String) {
        viewModelScope.launch {
            dataStore.edit { it[OWNER_NAME] = name }
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[REMINDERS_ENABLED] = enabled }
        }
    }

    fun setOnboardingComplete(complete: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[ONBOARDING_COMPLETE] = complete }
        }
    }

    fun setDarkMode(mode: String) {
        viewModelScope.launch {
            dataStore.edit { it[DARK_MODE] = mode }
        }
    }
}
