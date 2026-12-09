package com.lox.admin.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lox.admin.data.api.agents.AgentModels.*
import com.lox.admin.data.api.numbers.NumberModels.*
import com.lox.admin.data.api.sms.SmsModels.*
import com.lox.admin.data.api.smpp.SmppModels.*
import com.lox.admin.data.api.firewall.FirewallModels.*
import com.lox.admin.data.api.reports.ReportModels.*
import com.lox.admin.data.api.payouts.PayoutModels.*
import com.lox.admin.data.api.users.UserModels.*
import com.lox.admin.data.api.settings.SettingsModels.*
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.domain.repository.*
import com.lox.admin.domain.usecase.*
import com.lox.admin.util.Extensions.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// ==================== VIEW MODELS ====================

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val observeAuthStateUseCase: ObserveAuthStateUseCase
) : ViewModel() {

    val isLoggedIn = observeAuthStateUseCase.isLoggedIn
    val currentUser = observeAuthStateUseCase.currentUser
    
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun login(email: String, password: String, remember: Boolean) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = loginUseCase(email, password, remember)
            _uiState.value = when (result) {
                is Result.Success -> AuthUiState.Success(result.data)
                is Result.Failure -> AuthUiState.Error(result.exception.message ?: "فشل تسجيل الدخول")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }

    fun changePassword(current: String, newPassword: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = changePasswordUseCase(current, newPassword)
            _uiState.value = when (result) {
                is Result.Success -> AuthUiState.Success(Unit)
                is Result.Failure -> AuthUiState.Error(result.exception.message ?: "فشل تغيير كلمة المرور")
            }
        }
    }

    sealed interface AuthUiState {
        data class Idle : AuthUiState
        data class Loading : AuthUiState
        data class Success<T>(val data: T) : AuthUiState
        data class Error(val message: String) : AuthUiState
    }
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboardStatsUseCase: GetDashboardStatsUseCase,
    private val observeSettingsUseCase: ObserveSettingsUseCase
) : ViewModel() {

    val dashboardStats = observeSettingsUseCase.dashboardStatsFlow

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadStats() {
        _uiState.value = DashboardUiState.Loading
        viewModelScope.launch {
            val result = getDashboardStatsUseCase()
            _uiState.value = when (result) {
                is Result.Success -> DashboardUiState.Success(result.data)
                is Result.Failure -> DashboardUiState.Error(result.exception.message ?: "فشل تحميل الإحصائيات")
            }
        }
    }

    sealed interface DashboardUiState {
        data class Idle : DashboardUiState
        data class Loading : DashboardUiState
        data class Success(val stats: DashboardStatsDto) : DashboardUiState
        data class Error(val message: String) : DashboardUiState
    }
}

@HiltViewModel
class AgentsViewModel @Inject constructor(
    private val getAgentsUseCase: GetAgentsUseCase,
    private val getAgentUseCase: GetAgentUseCase,
    private val createAgentUseCase: CreateAgentUseCase,
    private val updateAgentUseCase: UpdateAgentUseCase,
    private val deleteAgentUseCase: DeleteAgentUseCase,
    private val topUpAgentUseCase: TopUpAgentUseCase,
    private val deductAgentUseCase: DeductAgentUseCase,
    private val getAgentBalancesUseCase: GetAgentBalancesUseCase,
    private val getAgentBalanceHistoryUseCase: GetAgentBalanceHistoryUseCase,
    private val observeAgentsUseCase: ObserveAgentsUseCase
) : ViewModel() {

    val agentsFlow = observeAgentsUseCase.agentsFlow
    
    private val _agents = mutableStateListOf<AgentDto>()
    val agents = _agents
    
    private val _uiState = MutableStateFlow<AgentsUiState>(AgentsUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    private var currentPage = 1
    private var searchQuery = ""
    private var statusFilter: String? = null

    fun loadAgents(page: Int = 1, search: String = "", status: String? = null, refresh: Boolean = false) {
        if (refresh) {
            currentPage = 1
            _agents.clear()
        }
        currentPage = page
        searchQuery = search
        statusFilter = status
        
        _uiState.value = AgentsUiState.Loading
        viewModelScope.launch {
            val result = getAgentsUseCase(page, 20, search.ifBlank { null }, status)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1) _agents.clear()
                    _agents.addAll(result.data.data)
                    AgentsUiState.Success(result.data)
                }
                is Result.Failure -> AgentsUiState.Error(result.exception.message ?: "فشل تحميل الوكلاء")
            }
        }
    }

    fun loadMore() {
        if (_uiState.value is AgentsUiState.Success) {
            loadAgents(currentPage + 1, searchQuery, statusFilter)
        }
    }

    fun createAgent(request: CreateAgentRequest) {
        viewModelScope.launch {
            val result = createAgentUseCase(request)
            when (result) {
                is Result.Success -> loadAgents(refresh = true)
                is Result.Failure -> _uiState.value = AgentsUiState.Error(result.exception.message ?: "فشل إنشاء الوكيل")
            }
        }
    }

    fun updateAgent(id: Long, request: UpdateAgentRequest) {
        viewModelScope.launch {
            val result = updateAgentUseCase(id, request)
            when (result) {
                is Result.Success -> loadAgents(refresh = true)
                is Result.Failure -> _uiState.value = AgentsUiState.Error(result.exception.message ?: "فشل تحديث الوكيل")
            }
        }
    }

    fun deleteAgent(id: Long) {
        viewModelScope.launch {
            val result = deleteAgentUseCase(id)
            when (result) {
                is Result.Success -> loadAgents(refresh = true)
                is Result.Failure -> _uiState.value = AgentsUiState.Error(result.exception.message ?: "فشل حذف الوكيل")
            }
        }
    }

    fun topUpAgent(id: Long, amount: Double, description: String?) {
        viewModelScope.launch {
            val result = topUpAgentUseCase(id, amount, description)
            when (result) {
                is Result.Success -> loadAgents(refresh = true)
                is Result.Failure -> _uiState.value = AgentsUiState.Error(result.exception.message ?: "فشل شحن الرصيد")
            }
        }
    }

    fun deductAgent(id: Long, amount: Double, description: String?) {
        viewModelScope.launch {
            val result = deductAgentUseCase(id, amount, description)
            when (result) {
                is Result.Success -> loadAgents(refresh = true)
                is Result.Failure -> _uiState.value = AgentsUiState.Error(result.exception.message ?: "فشل خصم الرصيد")
            }
        }
    }

    sealed interface AgentsUiState {
        data class Idle : AgentsUiState
        data class Loading : AgentsUiState
        data class Success(val response: PaginatedResponse<AgentDto>) : AgentsUiState
        data class Error(val message: String) : AgentsUiState
    }
}

@HiltViewModel
class NumbersViewModel @Inject constructor(
    private val getNumbersUseCase: GetNumbersUseCase,
    private val getNumberUseCase: GetNumberUseCase,
    private val createNumberUseCase: CreateNumberUseCase,
    private val updateNumberUseCase: UpdateNumberUseCase,
    private val deleteNumberUseCase: DeleteNumberUseCase,
    private val bulkAllocateNumbersUseCase: BulkAllocateNumbersUseCase,
    private val bulkAssignNumbersUseCase: BulkAssignNumbersUseCase,
    private val bulkDeleteNumbersUseCase: BulkDeleteNumbersUseCase,
    private val bulkUnassignNumbersUseCase: BulkUnassignNumbersUseCase,
    private val bulkRangeImportNumbersUseCase: BulkRangeImportNumbersUseCase,
    private val downloadNumbersUseCase: DownloadNumbersUseCase,
    private val uploadNumbersUseCase: UploadNumbersUseCase,
    private val getRateCardUseCase: GetRateCardUseCase,
    private val revokeNumbersUseCase: RevokeNumbersUseCase,
    private val getAllocationHistoryUseCase: GetAllocationHistoryUseCase,
    private val getSmsRangesUseCase: GetSmsRangesUseCase,
    private val testNumberUseCase: TestNumberUseCase,
    private val getBlacklistUseCase: GetBlacklistUseCase,
    private val addToBlacklistUseCase: AddToBlacklistUseCase,
    private val removeFromBlacklistUseCase: RemoveFromBlacklistUseCase,
    private val observeNumbersUseCase: ObserveNumbersUseCase
) : ViewModel() {

    val numbersFlow = observeNumbersUseCase.numbersFlow
    val blacklistFlow = observeNumbersUseCase.blacklistFlow
    
    private val _numbers = mutableStateListOf<NumberDto>()
    val numbers = _numbers
    
    private val _blacklist = mutableStateListOf<BlacklistDto>()
    val blacklist = _blacklist
    
    private val _uiState = MutableStateFlow<NumbersUiState>(NumbersUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    private var currentPage = 1
    private var searchQuery = ""
    private var statusFilter: String? = null
    private var countryFilter: String? = null
    private var operatorFilter: String? = null
    private var agentIdFilter: Long? = null

    fun loadNumbers(page: Int = 1, search: String = "", status: String? = null, country: String? = null, operator: String? = null, agentId: Long? = null, refresh: Boolean = false) {
        if (refresh) {
            currentPage = 1
            _numbers.clear()
        }
        currentPage = page
        searchQuery = search
        statusFilter = status
        countryFilter = country
        operatorFilter = operator
        agentIdFilter = agentId
        
        _uiState.value = NumbersUiState.Loading
        viewModelScope.launch {
            val result = getNumbersUseCase(page, 20, search.ifBlank { null }, status, country, operator, agentId)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1) _numbers.clear()
                    _numbers.addAll(result.data.data)
                    NumbersUiState.Success(result.data)
                }
                is Result.Failure -> NumbersUiState.Error(result.exception.message ?: "فشل تحميل الأرقام")
            }
        }
    }

    fun loadMore() {
        if (_uiState.value is NumbersUiState.Success) {
            loadNumbers(currentPage + 1, searchQuery, statusFilter, countryFilter, operatorFilter, agentIdFilter)
        }
    }

    fun createNumber(request: CreateNumberRequest) {
        viewModelScope.launch {
            val result = createNumberUseCase(request)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل إنشاء الرقم")
            }
        }
    }

    fun updateNumber(id: Long, request: CreateNumberRequest) {
        viewModelScope.launch {
            val result = updateNumberUseCase(id, request)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل تحديث الرقم")
            }
        }
    }

    fun deleteNumber(id: Long) {
        viewModelScope.launch {
            val result = deleteNumberUseCase(id)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل حذف الرقم")
            }
        }
    }

    fun bulkAllocate(request: BulkAllocateRequest) {
        viewModelScope.launch {
            val result = bulkAllocateNumbersUseCase(request)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل التخصيص الجماعي")
            }
        }
    }

    fun bulkAssign(request: BulkAssignRequest) {
        viewModelScope.launch {
            val result = bulkAssignNumbersUseCase(request)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل التعيين الجماعي")
            }
        }
    }

    fun bulkDelete(request: BulkDeleteRequest) {
        viewModelScope.launch {
            val result = bulkDeleteNumbersUseCase(request)
            when (result) {
                is Result.Success -> loadNumbers(refresh = true)
                is Result.Failure -> _uiState.value = NumbersUiState.Error(result.exception.message ?: "فشل الحذف الجماعي")
            }
        }
    }

    fun loadBlacklist(page: Int = 1, search: String = "", refresh: Boolean = false) {
        _uiState.value = NumbersUiState.Loading
        viewModelScope.launch {
            val result = getBlacklistUseCase(page, 20, search.ifBlank { null })
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _blacklist.clear()
                    _blacklist.addAll(result.data.data)
                    NumbersUiState.Success(result.data)
                }
                is Result.Failure -> NumbersUiState.Error(result.exception.message ?: "فشل تحميل القائمة السوداء")
            }
        }
    }

    sealed interface NumbersUiState {
        data class Idle : NumbersUiState
        data class Loading : NumbersUiState
        data class Success(val response: PaginatedResponse<*>) : NumbersUiState
        data class Error(val message: String) : NumbersUiState
    }
}

// Similar ViewModels for other screens would follow the same pattern
// Due to length constraints, I'm providing the key ones

@HiltViewModel
class SmsViewModel @Inject constructor(
    private val getInboundSmsUseCase: GetInboundSmsUseCase,
    private val getSmsLogsUseCase: GetSmsLogsUseCase,
    private val getSmsStatsUseCase: GetSmsStatsUseCase,
    private val getDailyStatsUseCase: GetDailyStatsUseCase,
    private val getTestNumbersUseCase: GetTestNumbersUseCase,
    private val createTestNumberUseCase: CreateTestNumberUseCase,
    private val updateTestNumberUseCase: UpdateTestNumberUseCase,
    private val deleteTestNumberUseCase: DeleteTestNumberUseCase,
    private val createBulkTestNumbersUseCase: CreateBulkTestNumbersUseCase,
    private val getTestSmsLogsUseCase: GetTestSmsLogsUseCase,
    private val getTestStatsUseCase: GetTestStatsUseCase,
    private val sendTestSmsUseCase: SendTestSmsUseCase,
    private val observeSmsUseCase: ObserveSmsUseCase
) : ViewModel() {

    val inboundSmsFlow = observeSmsUseCase.inboundSmsFlow
    val smsLogsFlow = observeSmsUseCase.smsLogsFlow
    
    private val _inboundSms = mutableStateListOf<InboundSmsDto>()
    val inboundSms = _inboundSms
    
    private val _smsLogs = mutableStateListOf<SmsLogDto>()
    val smsLogs = _smsLogs
    
    private val _uiState = MutableStateFlow<SmsUiState>(SmsUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadInboundSms(page: Int = 1, search: String = "", status: String? = null, dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null, refresh: Boolean = false) {
        if (refresh) _inboundSms.clear()
        _uiState.value = SmsUiState.Loading
        viewModelScope.launch {
            val result = getInboundSmsUseCase(page, 20, search.ifBlank { null }, status, dateFrom, dateTo, agentId)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _inboundSms.clear()
                    _inboundSms.addAll(result.data.data)
                    SmsUiState.Success(result.data)
                }
                is Result.Failure -> SmsUiState.Error(result.exception.message ?: "فشل تحميل الرسائل الواردة")
            }
        }
    }

    fun loadSmsLogs(page: Int = 1, direction: String? = null, status: String? = null, dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null, refresh: Boolean = false) {
        if (refresh) _smsLogs.clear()
        _uiState.value = SmsUiState.Loading
        viewModelScope.launch {
            val result = getSmsLogsUseCase(page, 20, direction, status, dateFrom, dateTo, agentId)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _smsLogs.clear()
                    _smsLogs.addAll(result.data.data)
                    SmsUiState.Success(result.data)
                }
                is Result.Failure -> SmsUiState.Error(result.exception.message ?: "فشل تحميل سجل الرسائل")
            }
        }
    }

    fun loadSmsStats(dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null) {
        viewModelScope.launch {
            getSmsStatsUseCase(dateFrom, dateTo, agentId)
        }
    }

    sealed interface SmsUiState {
        data class Idle : SmsUiState
        data class Loading : SmsUiState
        data class Success(val response: PaginatedResponse<*>) : SmsUiState
        data class Error(val message: String) : SmsUiState
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getSettingsUseCase: GetSettingsUseCase,
    private val updateSettingUseCase: UpdateSettingUseCase,
    private val getDashboardStatsUseCase: GetDashboardStatsUseCase,
    private val getAnnouncementsUseCase: GetAnnouncementsUseCase,
    private val createAnnouncementUseCase: CreateAnnouncementUseCase,
    private val updateAnnouncementUseCase: UpdateAnnouncementUseCase,
    private val deleteAnnouncementUseCase: DeleteAnnouncementUseCase,
    private val observeSettingsUseCase: ObserveSettingsUseCase
) : ViewModel() {

    val settingsFlow = observeSettingsUseCase.settingsFlow
    val announcementsFlow = observeSettingsUseCase.announcementsFlow
    val dashboardStatsFlow = observeSettingsUseCase.dashboardStatsFlow
    
    private val _settings = mutableStateListOf<SettingDto>()
    val settings = _settings
    
    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadSettings(group: String? = null, isPublic: Boolean? = null) {
        _uiState.value = SettingsUiState.Loading
        viewModelScope.launch {
            val result = getSettingsUseCase(group, isPublic)
            _uiState.value = when (result) {
                is Result.Success -> {
                    _settings.clear()
                    _settings.addAll(result.data.data)
                    SettingsUiState.Success(result.data)
                }
                is Result.Failure -> SettingsUiState.Error(result.exception.message ?: "فشل تحميل الإعدادات")
            }
        }
    }

    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            val result = updateSettingUseCase(key, value)
            when (result) {
                is Result.Success -> loadSettings()
                is Result.Failure -> _uiState.value = SettingsUiState.Error(result.exception.message ?: "فشل تحديث الإعداد")
            }
        }
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            getDashboardStatsUseCase()
        }
    }

    fun loadAnnouncements(page: Int = 1, isActive: Boolean? = null, audience: String? = null) {
        viewModelScope.launch {
            getAnnouncementsUseCase(page, 20, isActive, audience)
        }
    }

    sealed interface SettingsUiState {
        data class Idle : SettingsUiState
        data class Loading : SettingsUiState
        data class Success(val response: PaginatedResponse<*>) : SettingsUiState
        data class Error(val message: String) : SettingsUiState
    }
}