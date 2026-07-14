package com.example.expensetracker.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Warning
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.ExpenseViewModel
import com.example.expensetracker.data.Expense
import com.example.expensetracker.util.CsvExporter
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ExpenseViewModel,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val total by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val currency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    val isDarkModeEnabled by viewModel.isDarkModeEnabled.collectAsStateWithLifecycle()
    val monthlyBudget by viewModel.monthlyBudget.collectAsStateWithLifecycle()
    
    var showSettingsMenu by remember { mutableStateOf(false) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    
    val categories = listOf("All", "Food", "Transport", "Shopping", "Entertainment", "Bills", "Other")

    if (showBudgetDialog) {
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Set Monthly Budget") },
            text = {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { budgetInput = it },
                    label = { Text("Amount ($currency)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val amount = budgetInput.toDoubleOrNull() ?: 0.0
                    viewModel.setMonthlyBudget(amount)
                    showBudgetDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Expense Tracker", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { showSettingsMenu = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    DropdownMenu(
                        expanded = showSettingsMenu,
                        onDismissRequest = { showSettingsMenu = false }
                    ) {
                        viewModel.availableCurrencies.forEach { curr ->
                            DropdownMenuItem(
                                text = { Text("Currency: $curr") },
                                onClick = {
                                    viewModel.setCurrency(curr)
                                    showSettingsMenu = false
                                }
                            )
                        }
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Export to CSV") },
                            leadingIcon = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                            onClick = {
                                showSettingsMenu = false
                                val path = CsvExporter.exportExpensesToCsv(context, expenses, currency)
                                if (path.isNotEmpty()) {
                                    Toast.makeText(context, "Exported to $path", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text(if (isDarkModeEnabled) "Light Mode" else "Dark Mode") },
                            onClick = {
                                viewModel.setDarkModeEnabled(!isDarkModeEnabled)
                                showSettingsMenu = false
                            }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text(if (isBiometricEnabled) "Disable Biometrics" else "Enable Biometrics") },
                            onClick = {
                                viewModel.setBiometricEnabled(!isBiometricEnabled)
                                showSettingsMenu = false
                            }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Set Monthly Budget") },
                            onClick = {
                                showSettingsMenu = false
                                showBudgetDialog = true
                            }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search transactions...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Expenses", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(
                            "$currency${String.format(Locale.US, "%.2f", total ?: 0.0)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        
                        if (monthlyBudget > 0) {
                            Spacer(modifier = Modifier.height(16.dp))
                            val progress = ((total ?: 0.0) / monthlyBudget).toFloat().coerceIn(0f, 1f)
                            val progressColor = when {
                                progress > 0.9f -> Color.Red
                                progress > 0.7f -> Color(0xFFFFA000)
                                else -> Color(0xFF4CAF50)
                            }
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Monthly Budget", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text("$currency${String.format(Locale.US, "%.0f", monthlyBudget)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = progressColor,
                                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Simple Chart
                Text("Expenses by Category", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                CategoryChart(expenses = expenses)

                Spacer(modifier = Modifier.height(16.dp))

                // List of Expenses
                Text("Transactions", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                LazyRow(modifier = Modifier.fillMaxWidth()) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { viewModel.setCategoryFilter(cat) },
                            label = { Text(cat) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (expenses.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No expenses yet. Add one!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(expenses, key = { it.id }) { expense ->
                    AnimatedVisibility(
                        visible = true, // Simplified animation logic
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut()
                    ) {
                        ExpenseItem(
                            expense = expense,
                            currency = currency,
                            onDelete = { viewModel.deleteExpense(expense) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChart(expenses: List<Expense>) {
    if (expenses.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("No data for chart")
        }
        return
    }

    val categoryTotals = expenses.groupBy { it.category }
        .mapValues { it.value.sumOf { exp -> exp.amount } }
    
    val maxTotal = categoryTotals.values.maxOrNull() ?: 1.0

    val colors = listOf(Color(0xFFE57373), Color(0xFF81C784), Color(0xFF64B5F6), Color(0xFFFFD54F), Color(0xFFBA68C8))

    Column {
        Canvas(modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)) {
            val maxBars = 5f
            val calculatedBarWidth = size.width / (categoryTotals.size * 2)
            val barWidth = minOf(calculatedBarWidth, size.width / (maxBars * 2))
            val totalWidth = categoryTotals.size * barWidth * 2
            var startX = (size.width - totalWidth) / 2 + barWidth / 2

            categoryTotals.entries.forEachIndexed { index, entry ->
                val barHeight = (entry.value / maxTotal).toFloat() * size.height
                val color = colors[index % colors.size]

                drawRoundRect(
                    color = color,
                    topLeft = Offset(startX, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                startX += barWidth * 2
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Legend
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            categoryTotals.entries.forEachIndexed { index, entry ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier
                        .size(12.dp)
                        .background(colors[index % colors.size], RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(entry.key, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ExpenseItem(expense: Expense, currency: String, onDelete: () -> Unit) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(expense.description, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(expense.category, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(" • ${dateFormat.format(Date(expense.dateMillis))}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "-$currency${String.format(Locale.US, "%.2f", expense.amount)}",
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Expense",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
