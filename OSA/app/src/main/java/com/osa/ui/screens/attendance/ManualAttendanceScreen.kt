package com.osa.ui.screens.attendance

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.data.entity.Employee
import com.osa.ui.viewmodel.AttendanceViewModel
import com.osa.ui.viewmodel.EmployeeViewModel
import com.osa.utils.DateUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAttendanceScreen(
    onNavigateBack: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel(),
    employeeViewModel: EmployeeViewModel = hiltViewModel()
) {
    val employees by employeeViewModel.employees.collectAsState()
    var selectedEmployee by remember { mutableStateOf<Employee?>(null) }
    var isCheckIn by remember { mutableStateOf(true) }
    var reason by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    var selectedDate by remember { mutableStateOf(DateUtils.getTodayStart()) }
    var selectedTime by remember { mutableStateOf(calendar.timeInMillis) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manual Attendance") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Select Employee", style = MaterialTheme.typography.titleMedium)

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selectedEmployee?.fullName ?: "Select an employee",
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    employees.filter { it.isActive }.forEach { emp ->
                        DropdownMenuItem(
                            text = { Text("${emp.fullName} (${emp.employeeId})") },
                            onClick = {
                                selectedEmployee = emp
                                expanded = false
                            }
                        )
                    }
                }
            }

            Text("Attendance Type", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = isCheckIn,
                    onClick = { isCheckIn = true },
                    label = { Text("Check In") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = !isCheckIn,
                    onClick = { isCheckIn = false },
                    label = { Text("Check Out") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason (optional)") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g., Camera malfunction, Face recognition failed") }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    selectedEmployee?.let { emp ->
                        viewModel.addManualAttendance(emp.id, selectedDate, selectedTime, isCheckIn, reason)
                        showSuccess = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedEmployee != null
            ) {
                Text("Save Attendance")
            }

            if (showSuccess) {
                AlertDialog(
                    onDismissRequest = { showSuccess = false; onNavigateBack() },
                    confirmButton = {
                        TextButton(onClick = { showSuccess = false; onNavigateBack() }) {
                            Text("OK")
                        }
                    },
                    title = { Text("Success") },
                    text = { Text("Manual attendance recorded successfully.") }
                )
            }
        }
    }
}
