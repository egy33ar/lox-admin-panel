package com.lox.admin.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lox.admin.presentation.ui.auth.LoginScreen
import com.lox.admin.presentation.ui.dashboard.DashboardScreen
import com.lox.admin.presentation.ui.agents.AgentsScreen
import com.lox.admin.presentation.ui.numbers.NumbersScreen
import com.lox.admin.presentation.ui.sms.SmsScreen
import com.lox.admin.presentation.ui.smpp.SmppScreen
import com.lox.admin.presentation.ui.firewall.FirewallScreen
import com.lox.admin.presentation.ui.reports.ReportsScreen
import com.lox.admin.presentation.ui.payouts.PayoutsScreen
import com.lox.admin.presentation.ui.users.UsersScreen
import com.lox.admin.presentation.ui.settings.SettingsScreen
import com.lox.admin.presentation.viewmodel.*

// ==================== NAVIGATION ====================

sealed class Screen(val route: String, val title: String, val icon: String) {
    object Login : Screen("login", "تسجيل الدخول", "")
    object Dashboard : Screen("dashboard", "لوحة التحكم", "dashboard")
    object Agents : Screen("agents", "الوكلاء", "people")
    object Numbers : Screen("numbers", "الأرقام", "phone")
    object Sms : Screen("sms", "الرسائل", "message")
    object Smpp : Screen("smpp", "SMPP", "router")
    object Firewall : Screen("firewall", "جدار الحماية", "shield")
    object Reports : Screen("reports", "التقارير", "analytics")
    object Payouts : Screen("payouts", "المدفوعات", "payments")
    object Users : Screen("users", "المستخدمون", "group")
    object Settings : Screen("settings", "الإعدادات", "settings")
}

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val isLoggedIn by remember { mutableStateOf(false) }
    
    androidx.navigation.compose.NavHost(navController, if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route) {
        composable(Screen.Login.route) {
            LoginScreen(onLoginSuccess = { isLoggedIn = true })
        }
        
        if (isLoggedIn) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = hiltViewModel<DashboardViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Agents.route) {
                AgentsScreen(
                    viewModel = hiltViewModel<AgentsViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Numbers.route) {
                NumbersScreen(
                    viewModel = hiltViewModel<NumbersViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Sms.route) {
                SmsScreen(
                    viewModel = hiltViewModel<SmsViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Smpp.route) {
                SmppScreen(
                    viewModel = hiltViewModel<SmppViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Firewall.route) {
                FirewallScreen(
                    viewModel = hiltViewModel<FirewallViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Reports.route) {
                ReportsScreen(
                    viewModel = hiltViewModel<ReportsViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Payouts.route) {
                PayoutsScreen(
                    viewModel = hiltViewModel<PayoutsViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Users.route) {
                UsersScreen(
                    viewModel = hiltViewModel<UsersViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(
                    viewModel = hiltViewModel<SettingsViewModel>(),
                    onNavigate = { screen -> navController.navigate(screen.route) }
                )
            }
        }
    }
}

// Placeholder ViewModels for screens not yet created
@HiltViewModel
class SmppViewModel @Inject constructor() : ViewModel()

@HiltViewModel
class FirewallViewModel @Inject constructor() : ViewModel()

@HiltViewModel
class ReportsViewModel @Inject constructor() : ViewModel()

@HiltViewModel
class PayoutsViewModel @Inject constructor() : ViewModel()

@HiltViewModel
class UsersViewModel @Inject constructor() : ViewModel()