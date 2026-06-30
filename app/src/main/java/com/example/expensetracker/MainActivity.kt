package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.expensetracker.data.AppDatabase
import com.example.expensetracker.data.UserPreferences
import com.example.expensetracker.theme.ExpenseTrackerTheme

import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : FragmentActivity() {
    private var isAuthenticated by mutableStateOf(false)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    val db = AppDatabase.getDatabase(this)
    val dao = db.expenseDao()
    val userPrefs = UserPreferences(this)

    enableEdgeToEdge()
    setContent {
      val viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModelFactory(dao, userPrefs))

      LaunchedEffect(Unit) {
          if (userPrefs.isBiometricEnabled.value) {
              val executor = ContextCompat.getMainExecutor(this@MainActivity)
              val biometricPrompt = BiometricPrompt(this@MainActivity, executor,
                  object : BiometricPrompt.AuthenticationCallback() {
                      override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                          isAuthenticated = true
                      }
                      override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                          // Handle error, maybe close app
                      }
                  })
              val promptInfo = BiometricPrompt.PromptInfo.Builder()
                  .setTitle("Biometric login")
                  .setSubtitle("Log in using your biometric credential")
                  .setNegativeButtonText("Cancel")
                  .build()
              biometricPrompt.authenticate(promptInfo)
          } else {
              isAuthenticated = true
          }
      }

      val isDarkMode by viewModel.isDarkModeEnabled.collectAsStateWithLifecycle()

      ExpenseTrackerTheme(darkTheme = isDarkMode) { 
          Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { 
              if (isAuthenticated) {
                  MainNavigation(viewModel) 
              } else {
                  // Show an empty or locked screen
              }
          } 
      }
    }
  }
}
