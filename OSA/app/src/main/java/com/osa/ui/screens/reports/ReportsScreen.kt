package com.osa.ui.screens.reports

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
import com.osa.ui.viewmodel.ReportViewModel
import com.osa.utils.DateUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onNavigateBack: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val reports by viewModel.reports.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val calendar = Calendar.getInstance()
    var selectedYear by remember { mutableStateOf(calendar.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableStateOf(calendar.get(Calendar.MONTH) + 1) }

    LaunchedEffect(selectedYear, selectedMonth) {
        viewModel.generateMonthlyReport(selectedYear, selectedMonth)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Reports") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedTextField(
                    value = selectedYear.toString(),
                    onValueChange = { selectedYear = it.toIntOrNull() ?: selectedYear },
                    label = { Text("Year") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = selectedMonth.toString(),
                    onValueChange = { selectedMonth = it.toIntOrNull() ?: selectedMonth },
                    label = { Text("Month") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn {
                    items(reports) { report ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(report.employee.fullName, style = MaterialTheme.typography.titleMedium)
                                Text("Present: ${report.presentDays} | Absent: ${report.absentDays} | Late: ${report.lateDays}", style = MaterialTheme.typography.bodyMedium)
                                Text("Total Hours: ${DateUtils.formatDuration(report.totalHours)}", style = MaterialTheme.typography.bodyMedium)
                                Text("Average: ${report.averageHours}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    if (reports.isEmpty()) {
                        item {
                            Text("No data for selected period.", modifier = Modifier.padding(32.dp))
                        }
                    }
                }
            }
        }
    }
}
