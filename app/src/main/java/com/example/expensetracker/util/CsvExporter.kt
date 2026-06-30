package com.example.expensetracker.util

import android.content.Context
import android.os.Environment
import com.example.expensetracker.data.Expense
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExporter {
    fun exportExpensesToCsv(context: Context, expenses: List<Expense>, currency: String): String {
        return try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val file = File(downloadsDir, "ExpenseTracker_Report_$timestamp.csv")
            val writer = FileWriter(file)
            
            // Write CSV Header
            writer.append("Date,Description,Category,Amount,Currency\n")
            
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            
            // Write Data
            for (expense in expenses) {
                val dateStr = dateFormat.format(Date(expense.dateMillis))
                writer.append("$dateStr,")
                writer.append("\"${expense.description.replace("\"", "\"\"")}\",")
                writer.append("${expense.category},")
                writer.append("${expense.amount},")
                writer.append("$currency\n")
            }
            
            writer.flush()
            writer.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}
