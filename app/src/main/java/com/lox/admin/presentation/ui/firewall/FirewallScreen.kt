package com.lox.admin.presentation.ui.firewall

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lox.admin.R
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.FirewallViewModel

@Composable
fun FirewallScreen(
    viewModel: FirewallViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("جدار الحماية", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text("قادم قريباً - إدارة العناوين المحظورة، أحداث الجدار الناري، والإحصائيات", 
             style = MaterialTheme.typography.bodyMedium, 
             color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}