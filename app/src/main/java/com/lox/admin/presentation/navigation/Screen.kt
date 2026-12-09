package com.lox.admin.presentation.navigation

import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Login : Screen("login", "تسجيل الدخول", androidx.compose.material.icons.Icons.Filled.Login)
    object Dashboard : Screen("dashboard", "لوحة التحكم", androidx.compose.material.icons.Icons.Filled.Dashboard)
    object Agents : Screen("agents", "الوكلاء", androidx.compose.material.icons.Icons.Filled.People)
    object Numbers : Screen("numbers", "الأرقام", androidx.compose.material.icons.Icons.Filled.Phone)
    object Sms : Screen("sms", "الرسائل", androidx.compose.material.icons.Icons.Filled.Message)
    object Smpp : Screen("smpp", "SMPP", androidx.compose.material.icons.Icons.Filled.Router)
    object Firewall : Screen("firewall", "جدار الحماية", androidx.compose.material.icons.Icons.Filled.Shield)
    object Reports : Screen("reports", "التقارير", androidx.compose.material.icons.Icons.Filled.Analytics)
    object Payouts : Screen("payouts", "المدفوعات", androidx.compose.material.icons.Icons.Filled.Payments)
    object Users : Screen("users", "المستخدمون", androidx.compose.material.icons.Icons.Filled.Group)
    object Settings : Screen("settings", "الإعدادات", androidx.compose.material.icons.Icons.Filled.Settings)
}