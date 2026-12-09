package com.lox.admin.presentation.ui.settings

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
import com.lox.admin.data.api.settings.SettingsModels.*
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.SettingsViewModel
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val settings = viewModel.settings
    val announcements = viewModel.announcementsFlow.collectAsStateWithLifecycle(initialValue = null)
    val dashboardStats = viewModel.dashboardStatsFlow.collectAsStateWithLifecycle(initialValue = null)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(SettingsTab.GENERAL) }
    
    LaunchedEffect(Unit) {
        viewModel.loadSettings()
        viewModel.loadDashboardStats()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Menu, contentDescription = "القائمة")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Tabs
                TabRow(
                    selectedTabIndex = currentTab.ordinal,
                    modifier = Modifier.fillMaxWidth(),
                    indicator = { tabPositions ->
                        TabIndicator(
                            modifier = Modifier
                                .offset(x = tabPositions[currentTab.ordinal].left)
                                .width(tabPositions[currentTab.ordinal].right - tabPositions[currentTab.ordinal].left)
                                .height(3.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                        )
                    },
                    divider = { /* No divider */ },
                    edgePadding = 16.dp
                ) {
                    SettingsTab.values().forEachIndexed { index, tab ->
                        Tab(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            text = { Text(tab.label) },
                            icon = { Icon(tab.icon, contentDescription = null) }
                        )
                    }
                }
                
                // Content
                when (currentTab) {
                    SettingsTab.GENERAL -> GeneralSettingsTab(viewModel = viewModel, settings = settings, uiState = uiState)
                    SettingsTab.APPEARANCE -> AppearanceSettingsTab()
                    SettingsTab.NOTIFICATIONS -> NotificationsSettingsTab()
                    SettingsTab.SYNC -> SyncSettingsTab(viewModel = viewModel)
                    SettingsTab.ABOUT -> AboutSettingsTab()
                }
            }
        }
    }
}

enum class SettingsTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    GENERAL("عام", androidx.compose.material.icons.Icons.Filled.Settings),
    APPEARANCE("المظهر", androidx.compose.material.icons.Icons.Filled.Palette),
    NOTIFICATIONS("الإشعارات", androidx.compose.material.icons.Icons.Filled.Notifications),
    SYNC("المزامنة", androidx.compose.material.icons.Icons.Filled.Sync),
    ABOUT("حول", androidx.compose.material.icons.Icons.Filled.Info)
}

@Composable
fun GeneralSettingsTab(
    viewModel: SettingsViewModel,
    settings: SnapshotStateList<SettingDto>,
    uiState: SettingsViewModel.SettingsUiState
) {
    Column(modifier = Modifier.fillMaxSize()) {
        when {
            uiState is SettingsViewModel.SettingsUiState.Loading && settings.isEmpty() -> {
                LoadingIndicator(message = "جاري تحميل الإعدادات...")
            }
            uiState is SettingsViewModel.SettingsUiState.Error -> {
                ErrorState(message = uiState.message, onRetry = { viewModel.loadSettings() })
            }
            else -> {
                RefreshableContent(
                    onRefresh = { viewModel.loadSettings() },
                    content = {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // API Settings
                            item {
                                SettingsSection(title = "إعدادات API") {
                                    SettingItem(
                                        title = "رابط API",
                                        subtitle = "رابط الخادم الرئيسي",
                                        value = getSettingValue(settings, "api.base_url") ?: "https://api.lox-sms.com",
                                        onClick = { /* Edit */ }
                                    )
                                    SettingItem(
                                        title = "مهلة الاتصال",
                                        subtitle = "بالثواني",
                                        value = getSettingValue(settings, "api.timeout") ?: "30",
                                        onClick = { /* Edit */ }
                                    )
                                    SettingItem(
                                        title = "إعادة المحاولة",
                                        subtitle = "عدد محاولات إعادة الاتصال",
                                        value = getSettingValue(settings, "api.retry_count") ?: "3",
                                        onClick = { /* Edit */ }
                                    )
                                }
                            }
                            
                            // App Settings
                            item {
                                SettingsSection(title = "إعدادات التطبيق") {
                                    SettingItem(
                                        title = "اللغة",
                                        subtitle = "لغة الواجهة",
                                        value = getSettingValue(settings, "app.language") ?: "العربية",
                                        onClick = { /* Select language */ }
                                    )
                                    SettingItem(
                                        title = "المنطقة الزمنية",
                                        subtitle = "لتوقيت العمليات",
                                        value = getSettingValue(settings, "app.timezone") ?: "UTC",
                                        onClick = { /* Select timezone */ }
                                    )
                                    SettingItem(
                                        title = "العملة الافتراضية",
                                        subtitle = "للأسعار والفواتير",
                                        value = getSettingValue(settings, "app.currency") ?: "USD",
                                        onClick = { /* Select currency */ }
                                    )
                                }
                            }
                            
                            // Security
                            item {
                                SettingsSection(title = "الأمان") {
                                    SettingItem(
                                        title = "المصادقة الثنائية",
                                        subtitle = "حماية إضافية للحساب",
                                        trailing = {
                                            Switch(
                                                checked = getSettingValue(settings, "security.2fa")?.toBoolean() ?: false,
                                                onCheckedChange = { viewModel.updateSetting("security.2fa", it.toString()) }
                                            )
                                        }
                                    )
                                    SettingItem(
                                        title = "قفل التطبيق",
                                        subtitle = "بصمة/كود للوصول",
                                        trailing = {
                                            Switch(
                                                checked = getSettingValue(settings, "security.app_lock")?.toBoolean() ?: false,
                                                onCheckedChange = { viewModel.updateSetting("security.app_lock", it.toString()) }
                                            )
                                        }
                                    )
                                    SettingItem(
                                        title = "انتهاء الجلسة",
                                        subtitle = "دقائق قبل تسجيل الخروج التلقائي",
                                        value = getSettingValue(settings, "security.session_timeout") ?: "30",
                                        onClick = { /* Edit */ }
                                    )
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}

private fun getSettingValue(settings: SnapshotStateList<SettingDto>, key: String): String? {
    return settings.find { it.key == key }?.value
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Divider(indent = 16.dp, endIndent = 16.dp)
            content()
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    value: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick?.invoke() }
            .background(MaterialTheme.colorScheme.surface),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
            Spacer(modifier = Modifier.padding(top = 2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.weight(1f))
        trailing?.invoke()
        value?.let {
            Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (onClick != null) {
            Spacer(modifier = Modifier.padding(start = 8.dp))
            Icon(androidx.compose.material.icons.Icons.Filled.ChevronLeft, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun AppearanceSettingsTab() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(title = "السمة") {
            SettingItem(
                title = "الوضع الداكن",
                subtitle = "تفعيل/تعطيل الوضع الداكن",
                trailing = {
                    Switch(checked = false, onCheckedChange = { /* Toggle theme */ })
                }
            )
            SettingItem(
                title = "اتباع النظام",
                subtitle = "استخدام سمة النظام تلقائياً",
                trailing = {
                    Switch(checked = true, onCheckedChange = { /* Toggle follow system */ })
                }
            )
        }
        
        SettingsSection(title = "الخطوط") {
            SettingItem(
                title = "حجم الخط",
                subtitle = "عادي",
                onClick = { /* Show font size picker */ }
            )
        }
    }
}

@Composable
fun NotificationsSettingsTab() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(title = "إشعارات التطبيق") {
            SettingItem(
                title = "تفعيل الإشعارات",
                subtitle = "استقبال التنبيهات",
                trailing = { Switch(checked = true, onCheckedChange = {}) }
            )
            SettingItem(
                title = "إشعارات الرسائل",
                subtitle = "عند استلام رسائل جديدة",
                trailing = { Switch(checked = true, onCheckedChange = {}) }
            )
            SettingItem(
                title = "إشعارات النظام",
                subtitle = "تحديثات وحالة المزامنة",
                trailing = { Switch(checked = true, onCheckedChange = {}) }
            )
        }
        
        SettingsSection(title = "أصوات") {
            SettingItem(
                title = "صوت الإشعارات",
                subtitle = "النغمة الافتراضية",
                onClick = { /* Select sound */ }
            )
            SettingItem(
                title = "الاهتزاز",
                subtitle = "اهتزاز عند الإشعارات",
                trailing = { Switch(checked = true, onCheckedChange = {}) }
            )
        }
    }
}

@Composable
fun SyncSettingsTab(viewModel: SettingsViewModel) {
    var autoSync by remember { mutableStateOf(true) }
    var syncInterval by remember { mutableStateOf("15") }
    
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(title = "المزامنة التلقائية") {
            SettingItem(
                title = "تفعيل المزامنة التلقائية",
                subtitle = "مزامنة البيانات في الخلفية",
                trailing = { Switch(checked = autoSync, onCheckedChange = { autoSync = it }) }
            )
            
            if (autoSync) {
                SettingItem(
                    title = "فترة المزامنة",
                    subtitle = "بالدقائق",
                    trailing = {
                        Row {
                            OutlinedTextField(
                                value = syncInterval,
                                onValueChange = { syncInterval = it },
                                modifier = Modifier.width(80.dp),
                                singleLine = true,
                                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                label = { Text("دقيقة") }
                            )
                        }
                    }
                )
            }
        }
        
        SettingsSection(title = "مزامنة يدوية") {
            SettingItem(
                title = "مزامنة الآن",
                subtitle = "فرض مزامنة فورية للبيانات",
                trailing = { Icon(androidx.compose.material.icons.Icons.Filled.ChevronLeft, contentDescription = null) },
                onClick = { viewModel.loadDashboardStats() }
            )
        }
        
        SettingsSection(title = "البيانات") {
            SettingItem(
                title = "مسح الكاش",
                subtitle = "حذف البيانات المؤقتة",
                trailing = { Icon(androidx.compose.material.icons.Icons.Filled.ChevronLeft, contentDescription = null) },
                onClick = { /* Clear cache */ }
            )
        }
    }
}

@Composable
fun AboutSettingsTab() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SettingsSection(title = "معلومات التطبيق") {
            SettingItem(title = "اسم التطبيق", value = "LOX Admin Panel")
            SettingItem(title = "الإصدار", value = "1.0.0")
            SettingItem(title = "رقم البناء", value = "1")
        }
        
        SettingsSection(title = "روابط") {
            SettingItem(title = "سياسة الخصوصية", onClick = { /* Open privacy policy */ })
            SettingItem(title = "شروط الاستخدام", onClick = { /* Open terms */ })
            SettingItem(title = "الدعم الفني", onClick = { /* Open support */ })
        }
        
        SettingsSection(title = "مطورو التطبيق") {
            SettingItem(title = "فريق LOX", value = "© 2024")
        }
    }
}