package com.osa.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.osa.data.entity.AppSettings
import com.osa.data.entity.WorkSchedule
import com.osa.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToPrivacy: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val schedule by viewModel.schedule.collectAsState()
    val recoveryKey by viewModel.recoveryKey.collectAsState()
    val passwordResult by viewModel.passwordResult.collectAsState()

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showRecoveryKey by remember { mutableStateOf(false) }

    LaunchedEffect(passwordResult) {
        if (passwordResult != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearPasswordResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Company Info
            Text("Company Information", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = settings?.companyName ?: "",
                onValueChange = { viewModel.saveSettings((settings ?: AppSettings()).copy(companyName = it)) },
                label = { Text("Company Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Work Schedule
            Text("Work Schedule", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = (schedule?.startTimeHour ?: 9).toString(),
                    onValueChange = {
                        val hour = it.toIntOrNull() ?: 9
                        viewModel.saveSchedule((schedule ?: WorkSchedule()).copy(startTimeHour = hour))
                    },
                    label = { Text("Start Hour") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = (schedule?.endTimeHour ?: 18).toString(),
                    onValueChange = {
                        val hour = it.toIntOrNull() ?: 18
                        viewModel.saveSchedule((schedule ?: WorkSchedule()).copy(endTimeHour = hour))
                    },
                    label = { Text("End Hour") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            OutlinedTextField(
                value = (schedule?.gracePeriodMinutes ?: 15).toString(),
                onValueChange = {
                    val min = it.toIntOrNull() ?: 15
                    viewModel.saveSchedule((schedule ?: WorkSchedule()).copy(gracePeriodMinutes = min))
                },
                label = { Text("Grace Period (minutes)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Security
            Text("Security", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = currentPassword,
                onValueChange = { currentPassword = it },
                label = { Text("Current Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("New Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.changePassword(currentPassword, newPassword) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Change Password")
            }
            passwordResult?.let {
                Text(it, color = if (it.contains("success")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            }

            // Recovery Key
            Text("Recovery Key", style = MaterialTheme.typography.titleMedium)
            if (showRecoveryKey && recoveryKey != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Your Recovery Key:", style = MaterialTheme.typography.titleSmall)
                        Text(recoveryKey!!, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Button(onClick = { showRecoveryKey = !showRecoveryKey }) {
                Text(if (showRecoveryKey) "Hide Recovery Key" else "Show Recovery Key")
            }

            // Privacy
            Text("About", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onNavigateToPrivacy, modifier = Modifier.fillMaxWidth()) {
                Text("Privacy Statement")
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onNavigateToLogin,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Logout")
            }
        }
    }
}
