package com.example.expensetracker.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("expense_tracker_prefs", Context.MODE_PRIVATE)
    
    private val _selectedCurrency = MutableStateFlow(prefs.getString("currency", "$") ?: "$")
    val selectedCurrency: StateFlow<String> = _selectedCurrency.asStateFlow()

    private val _isBiometricEnabled = MutableStateFlow(prefs.getBoolean("biometric_enabled", false))
    val isBiometricEnabled: StateFlow<Boolean> = _isBiometricEnabled.asStateFlow()

    private val _isDarkModeEnabled = MutableStateFlow(prefs.getBoolean("dark_mode_enabled", false))
    val isDarkModeEnabled: StateFlow<Boolean> = _isDarkModeEnabled.asStateFlow()

    private val _monthlyBudget = MutableStateFlow(prefs.getFloat("monthly_budget", 0f).toDouble())
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()

    fun getLastSubscriptionMonth(): Int {
        return prefs.getInt("last_sub_month", -1)
    }

    fun setLastSubscriptionMonth(month: Int) {
        prefs.edit().putInt("last_sub_month", month).apply()
    }

    fun setCurrency(currency: String) {
        prefs.edit().putString("currency", currency).apply()
        _selectedCurrency.value = currency
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
        _isBiometricEnabled.value = enabled
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode_enabled", enabled).apply()
        _isDarkModeEnabled.value = enabled
    }

    fun setMonthlyBudget(budget: Double) {
        prefs.edit().putFloat("monthly_budget", budget.toFloat()).apply()
        _monthlyBudget.value = budget
    }

    val availableCurrencies = listOf("$", "€", "£", "₹", "¥", "A$", "C$", "Fr", "GH₵", "₦", "R", "KSh", "E£", "MAD")
}
