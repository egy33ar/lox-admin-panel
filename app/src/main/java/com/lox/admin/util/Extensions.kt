package com.lox.admin.util

import android.content.Context
import android.content.res.Configuration
import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHostController
import androidx.navigation.compose.rememberNavController
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.mapNotNull

// ==================== EXTENSIONS ====================

// Context Extensions
fun Context.isRTL(): Boolean = resources.configuration.layoutDirection == Configuration.LAYOUT_DIRECTION_RTL

fun Context.dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density).roundToInt()

// Date/Time Formatting
private val arabicDateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar", "SA"))
private val arabicDateOnlyFormat = SimpleDateFormat("yyyy/MM/dd", Locale("ar", "SA"))
private val arabicTimeFormat = SimpleDateFormat("HH:mm", Locale("ar", "SA"))
private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)

fun String.toArabicDate(): String {
    return try {
        val date = isoFormat.parse(this)
        arabicDateFormat.format(date)
    } catch (e: Exception) {
        this
    }
}

fun String.toArabicDateOnly(): String {
    return try {
        val date = isoFormat.parse(this)
        arabicDateOnlyFormat.format(date)
    } catch (e: Exception) {
        this
    }
}

fun String.toArabicTime(): String {
    return try {
        val date = isoFormat.parse(this)
        arabicTimeFormat.format(date)
    } catch (e: Exception) {
        this
    }
}

fun Date.toArabicDate(): String = arabicDateFormat.format(this)
fun Date.toArabicDateOnly(): String = arabicDateOnlyFormat.format(this)
fun Date.toArabicTime(): String = arabicTimeFormat.format(this)

// Number Formatting
fun Double.formatCurrency(currency: String = "USD", locale: Locale = Locale("ar", "SA")): String {
    val format = DecimalFormat("#,##0.00", java.text.DecimalFormatSymbols(locale))
    return "${format.format(this)} $currency"
}

fun Double.formatNumber(locale: Locale = Locale("ar", "SA")): String {
    val format = DecimalFormat("#,##0.##", java.text.DecimalFormatSymbols(locale))
    return format.format(this)
}

fun Long.formatNumber(locale: Locale = Locale("ar", "SA")): String {
    val format = DecimalFormat("#,##0", java.text.DecimalFormatSymbols(locale))
    return format.format(this)
}

fun Int.formatNumber(locale: Locale = Locale("ar", "SA")): String = this.toLong().formatNumber(locale)

// Status Color Mapping
@Composable
fun EntityStatus.statusColor(): Color = when (this) {
    EntityStatus.ACTIVE, EntityStatus.AVAILABLE, EntityStatus.CONNECTED, EntityStatus.DELIVERED, EntityStatus.APPROVED, EntityStatus.PAID -> Color(0xFF16A34A) // Green
    EntityStatus.INACTIVE, EntityStatus.DISCONNECTED, EntityStatus.EXPIRED -> Color(0xFF9CA3AF) // Gray
    EntityStatus.PENDING, EntityStatus.RESERVED -> Color(0xFFF59E0B) // Amber
    EntityStatus.SUSPENDED, EntityStatus.BLACKLISTED, EntityStatus.REJECTED, EntityStatus.FAILED -> Color(0xFFEF4444) // Red
    EntityStatus.ASSIGNED -> Color(0xFF3B82F6) // Blue
}

@Composable
fun UserRole.roleColor(): Color = when (this) {
    UserRole.ADMIN, UserRole.SUPER_ADMIN -> Color(0xFFEF4444) // Red
    UserRole.AGENT -> Color(0xFF3B82F6) // Blue
    UserRole.CLIENT -> Color(0xFF16A34A) // Green
    UserRole.VIEWER -> Color(0xFF9CA3AF) // Gray
}

@Composable
fun EntityStatus.statusLabel(): String = when (this) {
    EntityStatus.ACTIVE -> "نشط"
    EntityStatus.INACTIVE -> "غير نشط"
    EntityStatus.PENDING -> "معلق"
    EntityStatus.SUSPENDED -> "معلق"
    EntityStatus.EXPIRED -> "منتهي الصلاحية"
    EntityStatus.AVAILABLE -> "متاح"
    EntityStatus.ASSIGNED -> "مُعين"
    EntityStatus.RESERVED -> "محجوز"
    EntityStatus.BLACKLISTED -> "في القائمة السوداء"
    EntityStatus.APPROVED -> "موافق عليه"
    EntityStatus.REJECTED -> "مرفوض"
    EntityStatus.PAID -> "مدفوع"
    EntityStatus.CONNECTED -> "متصل"
    EntityStatus.DISCONNECTED -> "غير متصل"
    EntityStatus.DELIVERED -> "تم التسليم"
    EntityStatus.FAILED -> "فشل"
}

// String Helpers
fun String.isNullOrBlank(): Boolean = this.trim().isEmpty()

fun String.maskPhone(): String = if (length >= 7) {
    "${substring(0, 3)}****${substring(length - 4)}"
} else this

fun String.maskEmail(): String = split("@").run {
    if (size == 2) "${first[0]}****@$last" else this@maskEmail
}

// Pagination Helpers
fun <T> PaginatedResponse<T>.isEmpty(): Boolean = data.isEmpty()
fun <T> PaginatedResponse<T>.hasNextPage(): Boolean = meta.currentPage < meta.lastPage
fun <T> PaginatedResponse<T>.hasPreviousPage(): Boolean = meta.currentPage > 1
fun <T> PaginatedResponse<T>.nextPage(): Int = meta.currentPage + 1
fun <T> PaginatedResponse<T>.previousPage(): Int = meta.currentPage - 1

// Navigation Helpers
@Composable
fun rememberCustomNavController(): NavHostController = rememberNavController()

fun NavController.navigateTo(route: String) {
    if (!currentBackStackEntryAsState().value?.destination?.route?.contains(route) == true) {
        navigate(route)
    }
}

// ViewModel Helpers
@Composable
fun <T : ViewModel> hiltViewModel(factory: ViewModelProvider.Factory? = null): T = viewModel(factory)

// Coroutine Scope for ViewModels
class ViewModelScope(private val viewModel: ViewModel) : CoroutineScope {
    override val coroutineContext: kotlinx.coroutines.CoroutineContext = Dispatchers.Main + SupervisorJob()
    
    fun launch(block: suspend CoroutineScope.() -> Unit) = launch { block() }
}

val ViewModel.viewModelScope: ViewModelScope get() = ViewModelScope(this)

// Modifier Extensions
fun Modifier.rtlPadding(start: androidx.compose.ui.unit.Dp = 0.dp, end: androidx.compose.ui.unit.Dp = 0.dp): Modifier = this
    .padding(start = start, end = end)

fun Modifier.fillMaxWidthRTL(): Modifier = this.fillMaxWidth()

// Snackbar Helper
fun SnackbarHostState.showMessage(message: String, actionLabel: String? = null, duration: Int = 3000) {
    scope.launch {
        showSnackbar(message, actionLabel, duration)
    }
}

// Map Helpers
fun <K, V> Map<K, V?>.filterNotNullValues(): Map<K, V> = filterValues { it != null } as Map<K, V>

// List Helpers
fun <T> List<T>.chunked(size: Int): List<List<T>> = chunked(size)

// Resource Helpers
@Composable
fun stringRes(@StringRes id: Int): String = LocalContext.current.getString(id)

@Composable
fun stringRes(@StringRes id: Int, vararg args: Any): String = LocalContext.current.getString(id, *args)

// Arabic Text Style
val ArabicTextStyle = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    // Arabic font will be applied via theme
)