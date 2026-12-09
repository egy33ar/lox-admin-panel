package com.lox.admin.presentation.ui.sms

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
import com.lox.admin.data.api.sms.SmsModels.*
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.SmsViewModel
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

@Composable
fun SmsScreen(
    viewModel: SmsViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val inboundSms = viewModel.inboundSms
    val smsLogs = viewModel.smsLogs
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(SmsTab.INBOUND) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var dateFrom by remember { mutableStateOf<String?>(null) }
    var dateTo by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(currentTab) {
        when (currentTab) {
            SmsTab.INBOUND -> viewModel.loadInboundSms(refresh = true)
            SmsTab.LOGS -> viewModel.loadSmsLogs(refresh = true)
            SmsTab.STATS -> viewModel.loadSmsStats()
            SmsTab.TEST_NUMBERS -> viewModel.loadTestNumbers(refresh = true)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الرسائل SMS", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Menu, contentDescription = "القائمة")
                    }
                },
                actions = {
                    if (currentTab != SmsTab.STATS) {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it; refreshCurrentTab(viewModel) },
                            onClear = { searchQuery = ""; refreshCurrentTab(viewModel) }
                        )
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
                    SmsTab.values().forEachIndexed { index, tab ->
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
                    SmsTab.INBOUND -> InboundSmsTab(
                        viewModel = viewModel,
                        inboundSms = inboundSms,
                        uiState = uiState,
                        searchQuery = searchQuery,
                        statusFilter = statusFilter,
                        onSearchChange = { searchQuery = it; viewModel.loadInboundSms(search = it, status = statusFilter, refresh = true) },
                        onStatusChange = { statusFilter = it; viewModel.loadInboundSms(status = it, refresh = true) }
                    )
                    SmsTab.LOGS -> SmsLogsTab(
                        viewModel = viewModel,
                        smsLogs = smsLogs,
                        uiState = uiState,
                        searchQuery = searchQuery,
                        statusFilter = statusFilter,
                        onSearchChange = { searchQuery = it; viewModel.loadSmsLogs(search = it, status = statusFilter, refresh = true) },
                        onStatusChange = { statusFilter = it; viewModel.loadSmsLogs(status = it, refresh = true) }
                    )
                    SmsTab.STATS -> SmsStatsTab(viewModel = viewModel)
                    SmsTab.TEST_NUMBERS -> TestNumbersTab(
                        viewModel = viewModel,
                        uiState = uiState,
                        showingForm = { /* Show test number form */ }
                    )
                }
            }
        }
    }
}

private fun refreshCurrentTab(viewModel: SmsViewModel) {
    // Trigger refresh based on current tab
}

enum class SmsTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    INBOUND("الواردة", androidx.compose.material.icons.Icons.Filled.Inbox),
    LOGS("السجل", androidx.compose.material.icons.Icons.Filled.History),
    STATS("الإحصائيات", androidx.compose.material.icons.Icons.Filled.Analytics),
    TEST_NUMBERS("أرقام الاختبار", androidx.compose.material.icons.Icons.Filled.Science)
}

@Composable
fun InboundSmsTab(
    viewModel: SmsViewModel,
    inboundSms: SnapshotStateList<InboundSmsDto>,
    uiState: SmsViewModel.SmsUiState,
    searchQuery: String,
    statusFilter: String?,
    onSearchChange: (String) -> Unit,
    onStatusChange: (String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Filter Bar
        FilterBar(
            statusFilter = statusFilter,
            onStatusChange = onStatusChange,
            countryFilter = null,
            onCountryChange = {}
        )
        
        when {
            uiState is SmsViewModel.SmsUiState.Loading && inboundSms.isEmpty() -> {
                LoadingIndicator(message = "جاري تحميل الرسائل...")
            }
            uiState is SmsViewModel.SmsUiState.Error -> {
                ErrorState(message = uiState.message, onRetry = { viewModel.loadInboundSms(refresh = true) })
            }
            inboundSms.isEmpty() -> {
                EmptyState(
                    icon = androidx.compose.material.icons.Icons.Filled.Inbox,
                    title = "لا توجد رسائل واردة",
                    message = "ستظهر الرسائل هنا عند استلامها"
                )
            }
            else -> {
                RefreshableContent(
                    onRefresh = { viewModel.loadInboundSms(search = searchQuery, status = statusFilter, refresh = true) },
                    content = {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(inboundSms) { sms ->
                                InboundSmsCard(sms = sms)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun InboundSmsCard(sms: InboundSmsDto) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "من: ${sms.sender}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = "إلى: ${sms.recipient}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = sms.status)
            }
            
            Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Text(
                text = sms.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "استلمت: ${sms.receivedAt.toArabicDate()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sms.agentName != null) {
                    Text(
                        text = "الوكيل: ${sms.agentName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun SmsLogsTab(
    viewModel: SmsViewModel,
    smsLogs: SnapshotStateList<SmsLogDto>,
    uiState: SmsViewModel.SmsUiState,
    searchQuery: String,
    statusFilter: String?,
    onSearchChange: (String) -> Unit,
    onStatusChange: (String?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        FilterBar(
            statusFilter = statusFilter,
            onStatusChange = onStatusChange,
            countryFilter = null,
            onCountryChange = {}
        )
        
        when {
            uiState is SmsViewModel.SmsUiState.Loading && smsLogs.isEmpty() -> {
                LoadingIndicator(message = "جاري تحميل السجل...")
            }
            uiState is SmsViewModel.SmsUiState.Error -> {
                ErrorState(message = uiState.message, onRetry = { viewModel.loadSmsLogs(refresh = true) })
            }
            smsLogs.isEmpty() -> {
                EmptyState(
                    icon = androidx.compose.material.icons.Icons.Filled.History,
                    title = "لا يوجد سجل رسائل",
                    message = "سجل الرسائل سيظهر هنا"
                )
            }
            else -> {
                RefreshableContent(
                    onRefresh = { viewModel.loadSmsLogs(search = searchQuery, status = statusFilter, refresh = true) },
                    content = {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(smsLogs) { log ->
                                SmsLogCard(log = log)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SmsLogCard(log: SmsLogDto) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${log.direction == "inbound" ? "⬇️" : "⬆️"} ${log.sender}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = "إلى: ${log.recipient}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = log.status)
            }
            
            Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Text(
                text = log.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.padding(top = 8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.sentAt?.toArabicDate() ?: log.createdAt.toArabicDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (log.deliveryStatus != null) {
                    Text(
                        text = "التسليم: ${log.deliveryStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (log.deliveryStatus) {
                            "delivered" -> Color(0xFF16A34A)
                            "failed" -> Color(0xFFEF4444)
                            else -> Color(0xFFF59E0B)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SmsStatsTab(viewModel: SmsViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("إحصائيات الرسائل", style = MaterialTheme.typography.headlineSmall)
        
        // Stats cards would go here
        Text("قادم قريباً - إحصائيات تفصيلية للرسائل", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun TestNumbersTab(
    viewModel: SmsViewModel,
    uiState: SmsViewModel.SmsUiState,
    showingForm: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Test numbers list and management
        Text("أرقام الاختبار - قادم قريباً", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxSize().padding(16.dp))
    }
}