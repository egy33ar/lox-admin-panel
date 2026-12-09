package com.lox.admin.presentation.ui.common

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lox.admin.R
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.UserRole
import com.lox.admin.util.Extensions.*
import kotlinx.coroutines.launch

// ==================== COMMON UI COMPONENTS ====================

// Loading Indicator
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    message: String? = null
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        message?.let {
            Spacer(modifier = Modifier.padding(top = 16.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Empty State
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
        (actionText && onAction)?.let {
            Spacer(modifier = Modifier.padding(top = 24.dp))
            Button(onClick = onAction!!) {
                Text(actionText!!)
            }
        }
    }
}

// Error State
@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text(
            text = "حدث خطأ",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.padding(top = 8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.TextAlign.Center
        )
        Spacer(modifier = Modifier.padding(top = 24.dp))
        Button(onClick = onRetry) {
            Text("إعادة المحاولة")
        }
    }
}

// Status Chip
@Composable
fun StatusChip(
    status: EntityStatus,
    modifier: Modifier = Modifier
) {
    val color = status.statusColor()
    val label = status.statusLabel()
    
    Text(
        text = label,
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Medium
        ),
        color = color
    )
}

// Role Chip
@Composable
fun RoleChip(
    role: UserRole,
    modifier: Modifier = Modifier
) {
    val color = role.roleColor()
    val label = when (role) {
        UserRole.ADMIN -> "مدير"
        UserRole.SUPER_ADMIN -> "مدير عام"
        UserRole.AGENT -> "وكيل"
        UserRole.CLIENT -> "عميل"
        UserRole.VIEWER -> "مشاهد"
    }
    
    Text(
        text = label,
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(
                color = color.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Medium
        ),
        color = color
    )
}

// Info Card
@Composable
fun InfoCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    trend: String? = null,
    trendPositive: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clickable { onClick?.invoke() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.padding(top = 4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                trend?.let {
                    Spacer(modifier = Modifier.padding(top = 4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (trendPositive) 
                                androidx.compose.material.icons.Icons.Filled.TrendingUp 
                            else 
                                androidx.compose.material.icons.Icons.Filled.TrendingDown,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (trendPositive) Color(0xFF16A34A) else Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.padding(start = 4.dp))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (trendPositive) Color(0xFF16A34A) else Color(0xFFEF4444)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = iconColor.copy(alpha = 0.3f)
            )
        }
    }
}

// Data Table Row
@Composable
fun <T> DataTableRow(
    cells: List<String>,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    isHeader: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .background(
                if (isHeader) MaterialTheme.colorScheme.surfaceContainerHighest
                else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(0.dp)
            )
            .clickable { onClick?.invoke() }
    ) {
        cells.forEachIndexed { index, cell ->
            Text(
                text = cell,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                style = if (isHeader) MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium)
                else MaterialTheme.typography.bodyMedium,
                color = if (isHeader) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.TextOverflow.Ellipsis
            )
        }
    }
}

// Pagination Controls
@Composable
fun PaginationControls(
    paginatedResponse: PaginatedResponse<*>,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (paginatedResponse.meta.lastPage <= 1) return
    
    Row(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { if (paginatedResponse.hasPreviousPage()) onPageChange(paginatedResponse.previousPage()) },
            enabled = paginatedResponse.hasPreviousPage()
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight, // RTL
                contentDescription = "السابق"
            )
        }
        
        Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        
        Text(
            text = "صفحة ${paginatedResponse.meta.currentPage} من ${paginatedResponse.meta.lastPage}",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.padding(horizontal = 16.dp))
        
        IconButton(
            onClick = { if (paginatedResponse.hasNextPage()) onPageChange(paginatedResponse.nextPage()) },
            enabled = paginatedResponse.hasNextPage()
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronLeft, // RTL
                contentDescription = "التالي"
            )
        }
    }
}

// Pull to Refresh Wrapper
@Composable
fun PullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.PullToRefresh(
        state = rememberPullToRefreshState(
            refreshing = isRefreshing,
            onRefresh = onRefresh
        ),
        content = content
    )
}

// Search Bar
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    placeholder: String = "بحث...",
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(
            imageVector = androidx.compose.material.icons.Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )},
        trailingIcon = {
            if (query.isNotBlank()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Clear,
                        contentDescription = "مسح",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    )
}

// Filter Chips
@Composable
fun FilterChips(
    filters: List<FilterItem>,
    selectedFilter: String?,
    onFilterChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleLineScrollableTabRow(
        selectedTabIndex = filters.indexOfFirst { it.value == selectedFilter }.coerceAtLeast(0),
        modifier = modifier.padding(horizontal = 16.dp),
        edgePadding = false,
        divider = { /* No divider */ },
        indicator = { /* Custom indicator handled by Tab */ }
    ) {
        filters.forEachIndexed { index, filter ->
            FilterTab(
                text = filter.label,
                selected = filter.value == selectedFilter,
                onClick = { onFilterChange(filter.value) }
            )
        }
    }
}

@Composable
fun FilterTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp, horizontal = 16.dp)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { onClick() },
        style = MaterialTheme.typography.labelLarge.copy(
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        ),
        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.TextAlign.Center
    )
}

data class FilterItem(val label: String, val value: String)

// Confirmation Dialog
@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmText: String = "تأكيد",
    dismissText: String = "إلغاء",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = { onConfirm(); onDismiss() },
                colors = if (isDestructive) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ) else ButtonDefaults.buttonColors()
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissText)
            }
        }
    )
}

// Snackbar Host
@Composable
fun AppSnackbarHost() {
    val snackbarHostState = remember { SnackbarHostState() }
    SnackbarHost(snackbarHostState) { data ->
        Snackbar(
            snackbarData = data,
            action = { Text("إلغاء") },
            dismissAction = { Text("تجاهل") }
        )
    }
}