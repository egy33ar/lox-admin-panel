package com.lox.admin.presentation.ui.smpp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lox.admin.R
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.SmppViewModel

@Composable
fun SmppScreen(
    viewModel: SmppViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("SMPP Management", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text("قادم قريباً - إدارة حسابات SMPP، الجلسات، الإنتاجية، DLR، وسجلات الاتصال", 
             style = MaterialTheme.typography.bodyMedium, 
             color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}