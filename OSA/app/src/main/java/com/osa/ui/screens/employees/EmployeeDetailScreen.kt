package com.osa.ui.screens.employees

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.ui.viewmodel.EmployeeViewModel
import com.osa.utils.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeDetailScreen(
    employeeId: Long,
    onNavigateBack: () -> Unit,
    viewModel: EmployeeViewModel = hiltViewModel()
) {
    val employees by viewModel.employees.collectAsState()
    val employee = employees.find { it.id == employeeId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employee Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                }
            )
        }
    ) { padding ->
        if (employee != null) {
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(employee.fullName, style = MaterialTheme.typography.headlineMedium)
                Text("ID: ${employee.employeeId}", style = MaterialTheme.typography.bodyLarge)
                Text("Department: ${employee.department}", style = MaterialTheme.typography.bodyLarge)
                Text("Designation: ${employee.designation}", style = MaterialTheme.typography.bodyLarge)
                Text("Phone: ${employee.phoneNumber}", style = MaterialTheme.typography.bodyLarge)
                Text("Joined: ${DateUtils.formatDisplayDate(employee.joiningDate)}", style = MaterialTheme.typography.bodyLarge)
                Text("Status: ${if (employee.isActive) "Active" else "Inactive"}", style = MaterialTheme.typography.bodyLarge)

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { viewModel.toggleActive(employee.id, !employee.isActive) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (employee.isActive) "Deactivate" else "Activate")
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Employee not found")
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete ${employee?.fullName ?: "Employee"}?") },
            text = { Text("This will remove the employee from active attendance operations. Historical records will be preserved.") },
            confirmButton = {
                TextButton(onClick = {
                    employee?.let { viewModel.deleteEmployee(it) }
                    showDeleteDialog = false
                    onNavigateBack()
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
