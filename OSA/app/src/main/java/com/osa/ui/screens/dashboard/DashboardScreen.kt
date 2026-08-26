package com.osa.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.ui.viewmodel.DashboardViewModel
import com.osa.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToAttendance: () -> Unit,
    onNavigateToEmployees: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToLogin: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val stats by viewModel.stats.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("OSA Dashboard") },
                actions = {
                    IconButton(onClick = onNavigateToNotifications) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(icon = { Icon(Icons.Default.Dashboard, null) }, label = { Text("Dashboard") }, selected = true, onClick = {})
                NavigationBarItem(icon = { Icon(Icons.Default.CheckCircle, null) }, label = { Text("Attendance") }, selected = false, onClick = onNavigateToAttendance)
                NavigationBarItem(icon = { Icon(Icons.Default.People, null) }, label = { Text("Employees") }, selected = false, onClick = onNavigateToEmployees)
                NavigationBarItem(icon = { Icon(Icons.Default.Assessment, null) }, label = { Text("Reports") }, selected = false, onClick = onNavigateToReports)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text("Today's Attendance", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 12.dp))

            LazyColumn {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatCard("Total", stats.totalEmployees.toString(), Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatCard("Present", stats.present.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.primaryContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        StatCard("Absent", stats.absent.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.errorContainer)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatCard("Late", stats.late.toString(), Modifier.weight(1f), MaterialTheme.colorScheme.tertiaryContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        StatCard("Missing Out", stats.missingCheckout.toString(), Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatCard("Hours", stats.totalWorkingHours, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    Text("Attendance List", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
                }

                items(stats.todayAttendance) { (employee, attendance) ->
                    ListItem(
                        headlineContent = { Text(employee.fullName) },
                        supportingContent = {
                            Text("${attendance.status} | In: ${attendance.checkIn?.let { DateUtils.formatDisplayTime(it) } ?: "--"} | Out: ${attendance.checkOut?.let { DateUtils.formatDisplayTime(it) } ?: "--"}")
                        },
                        trailingContent = {
                            if (attendance.isManual) {
                                AssistChip(onClick = {}, label = { Text("Manual") })
                            }
                        }
                    )
                    Divider()
                }

                if (stats.todayAttendance.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No attendance records for today", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onNavigateToAttendance,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Mark Attendance", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier, containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceVariant) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = containerColor)) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}
