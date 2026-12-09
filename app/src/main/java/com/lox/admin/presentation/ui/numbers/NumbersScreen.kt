package com.lox.admin.presentation.ui.numbers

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
import com.lox.admin.data.api.numbers.NumberModels.*
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.NumbersViewModel
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

@Composable
fun NumbersScreen(
    viewModel: NumbersViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    val numbers = viewModel.numbers
    val blacklist = viewModel.blacklist
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<String?>(null) }
    var countryFilter by remember { mutableStateOf<String?>(null) }
    var showingForm by remember { mutableStateOf(false) }
    var editingNumber by remember { mutableStateOf<NumberDto?>(null) }
    var currentTab by remember { mutableStateOf(NumbersTab.MAIN) }
    
    LaunchedEffect(Unit) {
        viewModel.loadNumbers(refresh = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إدارة الأرقام", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { /* Open drawer */ }) {
                        Icon(androidx.compose.material.icons.Icons.Filled.Menu, contentDescription = "القائمة")
                    }
                },
                actions = {
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it; viewModel.loadNumbers(search = it, status = statusFilter, country = countryFilter, refresh = true) },
                        onClear = { searchQuery = ""; viewModel.loadNumbers(status = statusFilter, country = countryFilter, refresh = true) }
                    )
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
                    NumbersTab.values().forEachIndexed { index, tab ->
                        Tab(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            text = { Text(tab.label) },
                            icon = { Icon(tab.icon, contentDescription = null) }
                        )
                    }
                }
                
                // Content based on tab
                when (currentTab) {
                    NumbersTab.MAIN -> NumbersMainTab(
                        viewModel = viewModel,
                        numbers = numbers,
                        uiState = uiState,
                        searchQuery = searchQuery,
                        statusFilter = statusFilter,
                        countryFilter = countryFilter,
                        showingForm = { showingForm = true },
                        editingNumber = { editingNumber = it },
                        onSearchChange = { searchQuery = it },
                        onStatusChange = { statusFilter = it },
                        onCountryChange = { countryFilter = it }
                    )
                    NumbersTab.BLACKLIST -> BlacklistTab(
                        viewModel = viewModel,
                        blacklist = blacklist,
                        uiState = uiState,
                        showingForm = { showingForm = true },
                        onSearchChange = { searchQuery = it; viewModel.loadBlacklist(search = it, refresh = true) }
                    )
                    NumbersTab.RATES -> RatesTab()
                    NumbersTab.HISTORY -> AllocationHistoryTab()
                }
            }
            
            // Add/Edit Form Dialog
            if (showingForm) {
                NumberFormDialog(
                    number = editingNumber,
                    onSave = { request ->
                        if (editingNumber != null) {
                            viewModel.updateNumber(editingNumber!!.id, request)
                        } else {
                            viewModel.createNumber(request)
                        }
                        showingForm = false
                        editingNumber = null
                    },
                    onDismiss = { showingForm = false; editingNumber = null }
                )
            }
        }
    }
}

enum class NumbersTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    MAIN("الأرقام", androidx.compose.material.icons.Icons.Filled.Phone),
    BLACKLIST("القائمة السوداء", androidx.compose.material.icons.Icons.Filled.Block),
    RATES("بطاقة الأسعار", androidx.compose.material.icons.Icons.Filled.AttachMoney),
    HISTORY("التاريخ", androidx.compose.material.icons.Icons.Filled.History)
}

@Composable
fun NumbersMainTab(
    viewModel: NumbersViewModel,
    numbers: SnapshotStateList<NumberDto>,
    uiState: NumbersViewModel.NumbersUiState,
    searchQuery: String,
    statusFilter: String?,
    countryFilter: String?,
    showingForm: () -> Unit,
    editingNumber: (NumberDto) -> Unit,
    onSearchChange: (String) -> Unit,
    onStatusChange: (String?) -> Unit,
    onCountryChange: (String?) -> Unit
) {
    when {
        uiState is NumbersViewModel.NumbersUiState.Loading && numbers.isEmpty() -> {
            LoadingIndicator(message = "جاري تحميل الأرقام...")
        }
        uiState is NumbersViewModel.NumbersUiState.Error -> {
            ErrorState(message = uiState.message, onRetry = { viewModel.loadNumbers(search = searchQuery, status = statusFilter, country = countryFilter, refresh = true) })
        }
        numbers.isEmpty() -> {
            EmptyState(
                icon = androidx.compose.material.icons.Icons.Filled.Phone,
                title = "لا توجد أرقام",
                message = "ابدأ بإضافة أرقام جديدة",
                actionText = "إضافة رقم",
                onAction = showingForm
            )
        }
        else -> {
            RefreshableContent(
                onRefresh = { viewModel.loadNumbers(search = searchQuery, status = statusFilter, country = countryFilter, refresh = true) },
                content = {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Filter Bar
                        item {
                            FilterBar(
                                statusFilter = statusFilter,
                                onStatusChange = onStatusChange,
                                countryFilter = countryFilter,
                                onCountryChange = onCountryChange
                            )
                        }
                        
                        // Bulk Actions
                        item {
                            BulkActionsBar(
                                onBulkAllocate = { showingForm() }, // Navigate to bulk allocate screen
                                onBulkAssign = { /* Navigate to bulk assign */ },
                                onBulkDelete = { /* Navigate to bulk delete */ },
                                onImport = { /* Navigate to import */ },
                                onExport = { viewModel.downloadNumbers() }
                            )
                        }
                        
                        // Numbers List
                        items(numbers) { number ->
                            NumberCard(
                                number = number,
                                onClick = { editingNumber(number) },
                                onDelete = {
                                    ConfirmationDialog(
                                        title = "حذف الرقم",
                                        message = "هل أنت متأكد من حذف الرقم ${number.phoneNumber}؟",
                                        confirmText = "حذف",
                                        isDestructive = true,
                                        onConfirm = { viewModel.deleteNumber(number.id) },
                                        onDismiss = {}
                                    )
                                }
                            )
                        }
                        
                        // Load More
                        item {
                            if (uiState is NumbersViewModel.NumbersUiState.Success && (uiState as NumbersViewModel.NumbersUiState.Success).response.hasNextPage()) {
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

@Composable
fun FilterBar(
    statusFilter: String?,
    onStatusChange: (String?) -> Unit,
    countryFilter: String?,
    onCountryChange: (String?) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            label = "الحالة",
            selected = statusFilter != null,
            onClick = { /* Show status dropdown */ },
            trailingIcon = androidx.compose.material.icons.Icons.Filled.FilterList
        )
        FilterChip(
            label = "الدولة",
            selected = countryFilter != null,
            onClick = { /* Show country dropdown */ },
            trailingIcon = androidx.compose.material.icons.Icons.Filled.Public
        )
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { onStatusChange(null); onCountryChange(null) }) {
            Text("مسح الفلاتر")
        }
    }
}

@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.padding(vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row {
            Text(label)
            Spacer(modifier = Modifier.padding(start = 4.dp))
            Icon(trailingIcon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BulkActionsBar(
    onBulkAllocate: () -> Unit,
    onBulkAssign: () -> Unit,
    onBulkDelete: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onBulkAllocate) {
                Row { Icon(androidx.compose.material.icons.Icons.Filled.Add, contentDescription = null); Spacer(modifier = Modifier.padding(start = 4.dp)); Text("تخصيص جماعي") }
            }
            OutlinedButton(onClick = onBulkAssign) {
                Row { Icon(androidx.compose.material.icons.Icons.Filled.Assignment, contentDescription = null); Spacer(modifier = Modifier.padding(start = 4.dp)); Text("تعيين جماعي") }
            }
            OutlinedButton(onClick = onBulkDelete) {
                Row { Icon(androidx.compose.material.icons.Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error); Spacer(modifier = Modifier.padding(start = 4.dp)); Text("حذف جماعي") }
            }
            OutlinedButton(onClick = onImport) {
                Row { Icon(androidx.compose.material.icons.Icons.Filled.FileUpload, contentDescription = null); Spacer(modifier = Modifier.padding(start = 4.dp)); Text("استيراد") }
            }
            OutlinedButton(onClick = onExport) {
                Row { Icon(androidx.compose.material.icons.Icons.Filled.FileDownload, contentDescription = null); Spacer(modifier = Modifier.padding(start = 4.dp)); Text("تصدير") }
            }
        }
    }
}

@Composable
fun NumberCard(
    number: NumberDto,
    onClick: () -> Unit,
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
                        text = number.phoneNumber,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "${number.country} - ${number.operator ?: "غير معروف"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = number.numberType, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                StatusChip(status = number.status)
            }
            
            Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoItem("السعر الشهري", number.monthlyRate.formatCurrency(number.currency ?? "USD"), androidx.compose.material.icons.Icons.Filled.AttachMoney)
                InfoItem("رسوم الإعداد", number.setupFee.formatCurrency(number.currency ?? "USD"), androidx.compose.material.icons.Icons.Filled.Settings)
                InfoItem(number.assignedTo?.name ?: "غير معين", number.assignedTo?.type ?: "", androidx.compose.material.icons.Icons.Filled.Person)
            }
            
            Spacer(modifier = Modifier.padding(top = 12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (number.status == EntityStatus.AVAILABLE) {
                    OutlinedButton(onClick = { /* Assign */ }, modifier = Modifier.weight(1f)) { Text("تعيين") }
                } else if (number.status == EntityStatus.ASSIGNED) {
                    OutlinedButton(onClick = { /* Unassign */ }, modifier = Modifier.weight(1f)) { Text("إلغاء التعيين") }
                }
                IconButton(onClick = onDelete) {
                    Icon(androidx.compose.material.icons.Icons.Filled.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    )
}

@Composable
fun BlacklistTab(
    viewModel: NumbersViewModel,
    blacklist: SnapshotStateList<BlacklistDto>,
    uiState: NumbersViewModel.NumbersUiState,
    showingForm: () -> Unit,
    onSearchChange: (String) -> Unit
) {
    // Similar to NumbersMainTab but for blacklist
    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        // List of blacklisted numbers
        // Add to blacklist button
    }
}

@Composable
fun RatesTab() {
    Text("بطاقة الأسعار - قادم قريباً", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxSize().padding(16.dp))
}

@Composable
fun AllocationHistoryTab() {
    Text("تاريخ التخصيص - قادم قريباً", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxSize().padding(16.dp))
}

@Composable
fun NumberFormDialog(
    number: NumberDto?,
    onSave: (CreateNumberRequest) -> Unit,
    onDismiss: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf(number?.phoneNumber ?? "") }
    var country by remember { mutableStateOf(number?.country ?? "") }
    var operator by remember { mutableStateOf(number?.operator ?? "") }
    var numberType by remember { mutableStateOf(number?.numberType ?? "mobile") }
    var monthlyRate by remember { mutableStateOf(number?.monthlyRate?.toString() ?? "") }
    var setupFee by remember { mutableStateOf(number?.setupFee?.toString() ?? "0") }
    var expiryDate by remember { mutableStateOf(number?.expiryDate ?? "") }
    var autoRenew by remember { mutableStateOf(number?.autoRenew ?? true) }
    var notes by remember { mutableStateOf(number?.notes ?? "") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.width(500.dp).padding(24.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = if (number != null) "تعديل الرقم" else "إضافة رقم جديد", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.padding(top = 24.dp))
                
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("رقم الهاتف *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("الدولة *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = operator, onValueChange = { operator = it }, label = { Text("المشغل") }, modifier = Modifier.fillMaxWidth())
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = numberType, onValueChange = { numberType = it }, label = { Text("نوع الرقم") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = monthlyRate, onValueChange = { monthlyRate = it }, label = { Text("السعر الشهري *") }, modifier = Modifier.weight(1f), keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = setupFee, onValueChange = { setupFee = it }, label = { Text("رسوم الإعداد") }, modifier = Modifier.weight(1f), keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                        OutlinedTextField(value = expiryDate, onValueChange = { expiryDate = it }, label = { Text("تاريخ الانتهاء") }, modifier = Modifier.weight(1f))
                    )
                    
                    Row {
                        Checkbox(checked = autoRenew, onCheckedChange = { autoRenew = it })
                        Spacer(modifier = Modifier.padding(start = 8.dp))
                        Text("تجديد تلقائي")
                    }
                    
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("ملاحظات") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                }
                
                Spacer(modifier = Modifier.padding(top = 24.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { onSave(CreateNumberRequest(
                        phoneNumber = phoneNumber,
                        country = country,
                        operator = operator.ifBlank { null },
                        numberType = numberType,
                        monthlyRate = monthlyRate.toDoubleOrNull() ?: 0.0,
                        setupFee = setupFee.toDoubleOrNull() ?: 0.0,
                        expiryDate = expiryDate.ifBlank { null },
                        autoRenew = autoRenew,
                        notes = notes.ifBlank { null }
                    )) modifier = Modifier.weight(1f)) { Text(if (number != null) "حفظ التغييرات" else "إضافة الرقم") }
                }
            }
        }
    }
}