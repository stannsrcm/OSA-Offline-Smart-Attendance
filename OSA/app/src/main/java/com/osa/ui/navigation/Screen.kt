package com.osa.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Setup : Screen("setup")
    object Dashboard : Screen("dashboard")
    object Attendance : Screen("attendance")
    object ManualAttendance : Screen("manual_attendance")
    object AttendanceHistory : Screen("attendance_history")
    object Employees : Screen("employees")
    object AddEmployee : Screen("add_employee")
    object EmployeeDetail : Screen("employee_detail/{employeeId}") {
        fun createRoute(employeeId: Long) = "employee_detail/$employeeId"
    }
    object Reports : Screen("reports")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Privacy : Screen("privacy")
}
