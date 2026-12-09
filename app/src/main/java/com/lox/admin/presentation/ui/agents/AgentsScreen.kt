package com.lox.admin.presentation.ui.agents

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
import com.lox.admin.data.api.agents.AgentModels.*
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.AgentsViewModel
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

@Composable
fun AgentsScreen(
    viewModel: AgentsViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val agents = viewModel.agents
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var showingForm by remember { mutableStateOf(false) }
    var editingAgent by remember { mutableStateOf<AgentDto?>(null) }
    
    LaunchedEffect(Unit) {
        viewModel.loadAgents(refresh = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الوكلاء", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Menu, contentDescription = "القائمة")
                    }
                },
                actions = {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it; viewModel.loadAgents(search = it, status = statusFilter, refresh = true) },
                        onClear = { searchQuery = ""; viewModel.loadAgents(status = statusFilter, refresh = true) }
                    )
                    IconButton(onClick = { editingAgent = null; showingForm = true }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Add, contentDescription = "إضافة وكيل")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Filter Chips
                FilterChips(
                    filters = listOf(
                        FilterItem("الكل", "all"),
                        FilterItem("نشط", "active"),
                        FilterItem("غير نشط", "inactive"),
                        FilterItem("معلق", "pending")
                    ),
                    selectedFilter = statusFilter?.let { if (it == "all") null else it },
                    onFilterChange = { filter ->
                        statusFilter = if (filter == "all") null else filter
                        viewModel.loadAgents(search = searchQuery, status = statusFilter, refresh = true)
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                
                // Content
                when {
                    uiState is AgentsViewModel.AgentsUiState.Loading && agents.isEmpty() -> {
                        LoadingIndicator(message = "جاري تحميل الوكلاء...")
                    }
                    uiState is AgentsViewModel.AgentsUiState.Error -> {
                        ErrorState(message = uiState.message, onRetry = { viewModel.loadAgents(refresh = true) })
                    }
                    agents.isEmpty() -> {
                        EmptyState(
                            icon = androidx.compose.material.icons.Icons.Filled.People,
                            title = "لا يوجد وكلاء",
                            message = "ابدأ بإضافة أول وكيل",
                            actionText = "إضافة وكيل",
                            onAction = { showingForm = true }
                        )
                    }
                    else -> {
                        RefreshableContent(
                            onRefresh = { viewModel.loadAgents(search = searchQuery, status = statusFilter, refresh = true) },
                            content = {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(agents) { agent ->
                                        AgentCard(
                                            agent = agent,
                                            onClick = { editingAgent = agent; showingForm = true },
                                            onTopUp = { viewModel.topUpAgent(agent.id, 100.0, "شحن يدوي") },
                                            onDeduct = { viewModel.deductAgent(agent.id, 50.0, "خصم يدوي") },
                                            onDelete = { 
                                                ConfirmationDialog(
                                                    title = "حذف الوكيل",
                                                    message = "هل أنت متأكد من حذف الوكيل ${agent.name}؟",
                                                    confirmText = "حذف",
                                                    isDestructive = true,
                                                    onConfirm = { viewModel.deleteAgent(agent.id) },
                                                    onDismiss = {}
                                                )
                                            }
                                        )
                                    }
                                    item {
                                        if (uiState is AgentsViewModel.AgentsUiState.Success && (uiState as AgentsViewModel.AgentsUiState.Success).response.hasNextPage()) {
                                            CenterAlignedButton(
                                                text = "تحميل المزيد",
                                                onClick = { viewModel.loadMore() },
                                                loading = false
                                            )
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
            
            // Add/Edit Form Dialog
            if (showingForm) {
                AgentFormDialog(
                    agent = editingAgent,
                    onSave = { request ->
                        if (editingAgent != null) {
                            viewModel.updateAgent(editingAgent!!.id, request)
                        } else {
                            viewModel.createAgent(request)
                        }
                        showingForm = false
                        editingAgent = null
                    },
                    onDismiss = { showingForm = false; editingAgent = null }
                )
            }
        }
    }
}

@Composable
fun AgentCard(
    agent: AgentDto,
    onClick: () -> Unit,
    onTopUp: () -> Unit,
    onDeduct: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(bottom = 8.dp),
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
                        text = agent.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Text(
                        text = agent.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = agent.status)
            }
            
            Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoItem("الرصيد", agent.balance.formatCurrency(agent.currency), androidx.compose.material.icons.Icons.Filled.AccountBalanceWallet)
                InfoItem("حد الائتمان", agent.creditLimit.formatCurrency(agent.currency), androidx.compose.material.icons.Icons.Filled.CreditCard)
                InfoItem("المتاح", agent.balance.formatCurrency(agent.currency), androidx.compose.material.icons.Icons.Filled.AttachMoney)
            }
            
            Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTopUp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("شحن")
                }
                OutlinedButton(
                    onClick = onDeduct,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("خصم")
                }
                IconButton(onClick = onDelete) {
                    Icon(androidx.compose.material.icons.Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.padding(start = 4.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
        }
    }
}

@Composable
fun CenterAlignedButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        enabled = !loading,
        shape = RoundedCornerShape(16.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
        } else {
            Text(text)
        }
    }
}

@Composable
fun AgentFormDialog(
    agent: AgentDto?,
    onSave: (CreateAgentRequest) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(agent?.name ?? "") }
    var email by remember { mutableStateOf(agent?.email ?? "") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(agent?.phone ?? "") }
    var company by remember { mutableStateOf(agent?.company ?? "") }
    var creditLimit by remember { mutableStateOf(agent?.creditLimit?.toString() ?? "0") }
    var commissionRate by remember { mutableStateOf(agent?.commissionRate?.toString() ?? "") }
    var currency by remember { mutableStateOf(agent?.currency ?? "USD") }
    var timezone by remember { mutableStateOf(agent?.timezone ?? "UTC") }
    var language by remember { mutableStateOf(agent?.language ?? "ar") }
    var notes by remember { mutableStateOf(agent?.notes ?? "") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .width(500.dp)
                .padding(24.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = if (agent != null) "تعديل الوكيل" else "إضافة وكيل جديد",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.padding(top = 24.dp))
                
                // Form Fields
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("الاسم *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = email, onValueChange = { email = it },
                        label = { Text("البريد الإلكتروني *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Email)
                    )
                    OutlinedTextField(
                        value = password, onValueChange = { password = it },
                        label = { Text(if (agent != null) "كلمة المرور (اتركها فارغة لعدم التغيير)" else "كلمة المرور *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = androidx.compose.material3.PasswordVisualTransformation()
                    )
                    OutlinedTextField(
                        value = phone, onValueChange = { phone = it },
                        label = { Text("الهاتف") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = company, onValueChange = { company = it },
                        label = { Text("الشركة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = creditLimit, onValueChange = { creditLimit = it },
                        label = { Text("حد الائتمان") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = commissionRate, onValueChange = { commissionRate = it },
                        label = { Text("معدل العمولة %") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = currency, onValueChange = { currency = it },
                            label = { Text("العملة") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = timezone, onValueChange = { timezone = it },
                            label = { Text("المنطقة الزمنية") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = language, onValueChange = { language = it },
                        label = { Text("اللغة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("ملاحظات") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        maxLines = 3
                    )
                }
                
                Spacer(modifier = Modifier.padding(top = 24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) { Text("إلغاء") }
                    Button(
                        onClick = {
                            onSave(CreateAgentRequest(
                                name = name,
                                email = email,
                                password = if (agent != null && password.isBlank()) "unchanged" else password,
                                phone = phone.ifBlank { null },
                                company = company.ifBlank { null },
                                creditLimit = creditLimit.toDoubleOrNull() ?: 0.0,
                                commissionRate = commissionRate.toDoubleOrNull(),
                                currency = currency,
                                timezone = timezone,
                                language = language,
                                notes = notes.ifBlank { null }
                            ))
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (agent != null) "حفظ التغييرات" else "إضافة الوكيل") }
                }
            }
        }
    }
}