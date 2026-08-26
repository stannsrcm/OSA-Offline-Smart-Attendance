package com.osa.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.osa.ui.screens.attendance.AttendanceHistoryScreen
import com.osa.ui.screens.attendance.AttendanceScreen
import com.osa.ui.screens.attendance.ManualAttendanceScreen
import com.osa.ui.screens.dashboard.DashboardScreen
import com.osa.ui.screens.employees.AddEmployeeScreen
import com.osa.ui.screens.employees.EmployeeDetailScreen
import com.osa.ui.screens.employees.EmployeeListScreen
import com.osa.ui.screens.login.LoginScreen
import com.osa.ui.screens.login.SetupScreen
import com.osa.ui.screens.notifications.NotificationScreen
import com.osa.ui.screens.reports.ReportsScreen
import com.osa.ui.screens.settings.PrivacyScreen
import com.osa.ui.screens.settings.SettingsScreen

@Composable
fun OSANavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToSetup = { navController.navigate(Screen.Setup.route) },
                onNavigateToDashboard = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Setup.route) {
            SetupScreen(
                onSetupComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToAttendance = { navController.navigate(Screen.Attendance.route) },
                onNavigateToEmployees = { navController.navigate(Screen.Employees.route) },
                onNavigateToReports = { navController.navigate(Screen.Reports.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Attendance.route) {
            AttendanceScreen(
                onNavigateToManual = { navController.navigate(Screen.ManualAttendance.route) },
                onNavigateToHistory = { navController.navigate(Screen.AttendanceHistory.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ManualAttendance.route) {
            ManualAttendanceScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AttendanceHistory.route) {
            AttendanceHistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Employees.route) {
            EmployeeListScreen(
                onNavigateToAdd = { navController.navigate(Screen.AddEmployee.route) },
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.EmployeeDetail.createRoute(id))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.AddEmployee.route) {
            AddEmployeeScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EmployeeDetail.route,
            arguments = listOf(navArgument("employeeId") { type = NavType.LongType })
        ) { backStackEntry ->
            val employeeId = backStackEntry.arguments?.getLong("employeeId") ?: 0L
            EmployeeDetailScreen(
                employeeId = employeeId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            ReportsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            NotificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToPrivacy = { navController.navigate(Screen.Privacy.route) },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Privacy.route) {
            PrivacyScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
