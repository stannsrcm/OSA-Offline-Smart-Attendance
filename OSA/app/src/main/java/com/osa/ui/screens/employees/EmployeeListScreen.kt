package com.osa.ui.screens.employees

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.ui.viewmodel.EmployeeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeListScreen(
    onNavigateToAdd: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: EmployeeViewModel = hiltViewModel()
) {
    val employees by viewModel.employees.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employees") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add Employee")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.search(it) },
                label = { Text("Search by name or ID") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn {
                items(employees) { employee ->
                    Card(
                        onClick = { onNavigateToDetail(employee.id) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text(employee.fullName) },
                            supportingContent = {
                                Text("${employee.employeeId} | ${employee.department} | ${employee.designation}")
                            },
                            trailingContent = {
                                if (!employee.isActive) {
                                    Badge(containerColor = MaterialTheme.colorScheme.errorContainer) {
                                        Text("Inactive", color = MaterialTheme.colorScheme.onErrorContainer)
                                    }
                                }
                            }
                        )
                    }
                }

                if (employees.isEmpty()) {
                    item {
                        Text("No employees registered yet.", modifier = Modifier.padding(32.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
