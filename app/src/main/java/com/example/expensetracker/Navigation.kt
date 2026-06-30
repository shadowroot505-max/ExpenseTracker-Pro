package com.example.expensetracker

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.expensetracker.ui.main.MainScreen
import com.example.expensetracker.ui.main.AddExpenseScreen

@Composable
fun MainNavigation(viewModel: ExpenseViewModel) {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider = entryProvider {
        entry<Main> {
          MainScreen(
              viewModel = viewModel,
              onAddClick = { backStack.add(AddExpense) }, 
              modifier = Modifier.safeDrawingPadding().padding(16.dp)
          )
        }
        entry<AddExpense> {
          AddExpenseScreen(
              viewModel = viewModel,
              onBack = { backStack.removeLastOrNull() },
              modifier = Modifier.safeDrawingPadding().padding(16.dp)
          )
        }
      },
  )
}
