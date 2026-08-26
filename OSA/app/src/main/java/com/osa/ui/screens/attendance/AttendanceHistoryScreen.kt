package com.osa.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.ui.viewmodel.AttendanceViewModel
import com.osa.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryScreen(
    onNavigateBack: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel()
) {
    val history by viewModel.history.collectAsState()

    LaunchedEffect(Unit) {
        val today = DateUtils.getTodayStart()
        val weekStart = DateUtils.getStartOfWeek(today)
        val weekEnd = DateUtils.getEndOfWeek(today)
        viewModel.loadHistory(weekStart, weekEnd)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance History") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            items(history) { (employee, attendance) ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(employee.fullName, style = MaterialTheme.typography.titleMedium)
                        Text("Date: ${DateUtils.formatDisplayDate(attendance.date)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Status: ${attendance.status}", style = MaterialTheme.typography.bodyMedium)
                        Text("Check In: ${attendance.checkIn?.let { DateUtils.formatDisplayTime(it) } ?: "--"}", style = MaterialTheme.typography.bodySmall)
                        Text("Check Out: ${attendance.checkOut?.let { DateUtils.formatDisplayTime(it) } ?: "--"}", style = MaterialTheme.typography.bodySmall)
                        Text("Hours: ${DateUtils.formatDuration(attendance.workingHours)}", style = MaterialTheme.typography.bodySmall)
                        if (attendance.isManual) {
                            AssistChip(onClick = {}, label = { Text("Manual") })
                        }
                    }
                }
            }

            if (history.isEmpty()) {
                item {
                    Text("No attendance records found.", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(32.dp))
                }
            }
        }
    }
}
