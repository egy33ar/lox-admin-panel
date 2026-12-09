package com.lox.admin.presentation.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lox.admin.R
import com.lox.admin.data.api.settings.SettingsModels.DashboardStatsDto
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.DashboardViewModel
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val stats = viewModel.dashboardStats.collectAsStateWithLifecycle(initialValue = null)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.loadStats()
    }
    
    Scaffold(
        topBar = { DashboardTopBar(onNavigate = onNavigate) }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when {
                uiState is DashboardViewModel.DashboardUiState.Loading && stats.value == null -> {
                    LoadingIndicator(message = "جاري تحميل الإحصائيات...")
                }
                uiState is DashboardViewModel.DashboardUiState.Error -> {
                    ErrorState(message = uiState.message, onRetry = { viewModel.loadStats() })
                }
                else -> {
                    RefreshableContent(
                        onRefresh = { viewModel.loadStats() },
                        content = { DashboardContent(stats.value) }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardTopBar(onNavigate: (Screen) -> Unit) {
    TopAppBar(
        title = { Text("لوحة التحكم", style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            IconButton(onClick = { /* Open drawer */ }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Menu,
                    contentDescription = "القائمة",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            IconButton(onClick = { /* Notifications */ }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Notifications,
                    contentDescription = "الإشعارات",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { /* Profile */ }) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Person,
                    contentDescription = "الملف الشخصي",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
fun RefreshableContent(
    onRefresh: () -> Unit,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.PullToRefresh(
        state = rememberPullToRefreshState(refreshing = false, onRefresh = onRefresh),
        content = content
    )
}

@Composable
fun DashboardContent(stats: DashboardStatsDto?) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stats Grid
        item {
            StatsGrid(stats)
        }
        
        // Quick Actions
        item {
            QuickActionsSection(onNavigate)
        }
        
        // Recent Activity
        item {
            RecentActivitySection()
        }
    }
}

@Composable
fun StatsGrid(stats: DashboardStatsDto?) {
    val statItems = listOf(
        StatItem("إجمالي الوكلاء", stats?.totalAgents?.formatNumber() ?: "0", androidx.compose.material.icons.Icons.Filled.People, MaterialTheme.colorScheme.primary, stats?.activeAgents?.let { "+${it.formatNumber()} نشط" }, true),
        StatItem("إجمالي الأرقام", stats?.totalNumbers?.formatNumber() ?: "0", androidx.compose.material.icons.Icons.Filled.Phone, Color(0xFF3B82F6), stats?.activeNumbers?.let { "${it.formatNumber()} نشط" }, true),
        StatItem("رسائل اليوم", stats?.smsToday?.formatNumber() ?: "0", androidx.compose.material.icons.Icons.Filled.Message, Color(0xFF16A34A), stats?.smsThisMonth?.let { "الشهر: ${it.formatNumber()}" }, true),
        StatItem("الرصيد الكلي", stats?.totalBalance?.formatCurrency() ?: "$0", androidx.compose.material.icons.Icons.Filled.AccountBalanceWallet, Color(0xFF9333EA), stats?.revenueToday?.let { "اليوم: ${it.formatCurrency()}" }, true),
    )
    
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statItems.take(2).forEach { item ->
                    InfoCard(
                        title = item.title,
                        value = item.value,
                        icon = item.icon,
                        iconColor = item.iconColor,
                        trend = item.trend,
                        trendPositive = item.trendPositive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                statItems.drop(2).forEach { item ->
                    InfoCard(
                        title = item.title,
                        value = item.value,
                        icon = item.icon,
                        iconColor = item.iconColor,
                        trend = item.trend,
                        trendPositive = item.trendPositive,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

data class StatItem(
    val title: String,
    val value: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val iconColor: Color,
    val trend: String?,
    val trendPositive: Boolean
)

@Composable
fun QuickActionsSection(onNavigate: (Screen) -> Unit) {
    val actions = listOf(
        QuickAction("إضافة وكيل", androidx.compose.material.icons.Icons.Filled.PersonAdd, Screen.Agents),
        QuickAction("إضافة رقم", androidx.compose.material.icons.Icons.Filled.AddCall, Screen.Numbers),
        QuickAction("إرسال SMS", androidx.compose.material.icons.Icons.Filled.Send, Screen.Sms),
        QuickAction("حظر IP", androidx.compose.material.icons.Icons.Filled.Block, Screen.Firewall),
        QuickAction("تقرير", androidx.compose.material.icons.Icons.Filled.Assessment, Screen.Reports),
        QuickAction("إعدادات", androidx.compose.material.icons.Icons.Filled.Settings, Screen.Settings),
    )
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        crossAxisAlignment = Alignment.Start
    ) {
        Text(
            text = "إجراءات سريعة",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.padding(top = 12.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(actions.chunked(3)) { row ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { action ->
                            QuickActionCard(action) { onNavigate(action.screen) }
                        }
                    }
                }
            }
        }
    }
}

data class QuickAction(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val screen: Screen)

@Composable
fun QuickActionCard(action: QuickAction, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .weight(1f)
            .height(100.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = action.icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.TextAlign.Center
            )
        }
    }
}

@Composable
fun RecentActivitySection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        crossAxisAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "النشاط الأخير",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            TextButton(onClick = { /* Navigate to full activity */ }) {
                Text("عرض الكل")
            }
        }
        Spacer(modifier = Modifier.padding(top = 12.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                RecentActivityItem(
                    icon = androidx.compose.material.icons.Icons.Filled.PersonAdd,
                    title = "وكيل جديد تمت إضافته",
                    subtitle = "أحمد محمد - منذ 5 دقائق",
                    iconColor = MaterialTheme.colorScheme.primary
                )
                Divider(indent = 56.dp, endIndent = 16.dp)
                RecentActivityItem(
                    icon = androidx.compose.material.icons.Icons.Filled.AddCall,
                    title = "تم تخصيص 50 رقم جديد",
                    subtitle = "مصر - فودافون - منذ 15 دقيقة",
                    iconColor = Color(0xFF3B82F6)
                )
                Divider(indent = 56.dp, endIndent = 16.dp)
                RecentActivityItem(
                    icon = androidx.compose.material.icons.Icons.Filled.Message,
                    title = "رسالة SMS واردة",
                    subtitle = "من +201001234567 - منذ ساعة",
                    iconColor = Color(0xFF16A34A)
                )
                Divider(indent = 56.dp, endIndent = 16.dp)
                RecentActivityItem(
                    icon = androidx.compose.material.icons.Icons.Filled.Warning,
                    title = "محاولة دخول مشبوهة",
                    subtitle = "IP: 192.168.1.100 - تم الحظر",
                    iconColor = Color(0xFFEF4444)
                )
            }
        }
    }
}

@Composable
fun RecentActivityItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color
) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp)
                .background(iconColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = iconColor
            )
        }
        Spacer(modifier = Modifier.padding(start = 12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}