package com.lox.admin.presentation.ui.payouts

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lox.admin.R
import com.lox.admin.presentation.ui.common.*
import com.lox.admin.presentation.viewmodel.PayoutsViewModel

@Composable
fun PayoutsScreen(
    viewModel: PayoutsViewModel = hiltViewModel(),
    onNavigate: (Screen) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("المدفوعات", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.padding(top = 16.dp))
        Text("قادم قريباً - أسعار الدفع، طلبات السحب، الموافقة والرفض", 
             style = MaterialTheme.typography.bodyMedium, 
             color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}