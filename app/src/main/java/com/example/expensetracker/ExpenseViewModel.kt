package com.example.expensetracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.Expense
import com.example.expensetracker.data.ExpenseDao
import com.example.expensetracker.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.ExperimentalCoroutinesApi

import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(
    private val dao: ExpenseDao,
    private val userPrefs: UserPreferences
) : ViewModel() {

    init {
        checkAndInjectSubscriptions()
    }

    private fun checkAndInjectSubscriptions() {
        viewModelScope.launch(Dispatchers.IO) {
            val calendar = Calendar.getInstance()
            val currentMonth = calendar.get(Calendar.MONTH)
            val lastMonth = userPrefs.getLastSubscriptionMonth()
            
            if (currentMonth != lastMonth) {
                // It's a new month! Inject a recurring subscription.
                val netflix = Expense(
                    amount = 15.99,
                    description = "Netflix Subscription",
                    category = "Entertainment",
                    dateMillis = System.currentTimeMillis()
                )
                dao.insertExpense(netflix)
                userPrefs.setLastSubscriptionMonth(currentMonth)
            }
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _categoryFilter = MutableStateFlow("All")
    val categoryFilter: StateFlow<String> = _categoryFilter

    val expenses: StateFlow<List<Expense>> = kotlinx.coroutines.flow.combine(
        _searchQuery,
        _categoryFilter
    ) { query, category ->
        Pair(query, category)
    }.flatMapLatest { (query, category) ->
        dao.getFilteredExpenses(query, category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalExpenses: StateFlow<Double?> = dao.getTotalExpenses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val selectedCurrency: StateFlow<String> = userPrefs.selectedCurrency
    val availableCurrencies: List<String> = userPrefs.availableCurrencies
    
    val isBiometricEnabled: StateFlow<Boolean> = userPrefs.isBiometricEnabled
    val isDarkModeEnabled: StateFlow<Boolean> = userPrefs.isDarkModeEnabled
    val monthlyBudget: StateFlow<Double> = userPrefs.monthlyBudget

    fun setCurrency(currency: String) {
        userPrefs.setCurrency(currency)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        userPrefs.setBiometricEnabled(enabled)
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        userPrefs.setDarkModeEnabled(enabled)
    }

    fun setMonthlyBudget(budget: Double) {
        userPrefs.setMonthlyBudget(budget)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _categoryFilter.value = category
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                dao.insertExpense(expense)
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                dao.deleteExpense(expense)
            }
        }
    }
}

class ExpenseViewModelFactory(
    private val dao: ExpenseDao,
    private val userPrefs: UserPreferences
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(dao, userPrefs) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
