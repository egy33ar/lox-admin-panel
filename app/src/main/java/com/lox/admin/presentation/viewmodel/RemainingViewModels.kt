package com.lox.admin.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.lox.admin.data.api.smpp.SmppModels.*
import com.lox.admin.data.api.firewall.FirewallModels.*
import com.lox.admin.data.api.reports.ReportModels.*
import com.lox.admin.data.api.payouts.PayoutModels.*
import com.lox.admin.data.api.users.UserModels.*
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.domain.repository.*
import com.lox.admin.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class SmppViewModel @Inject constructor(
    private val getSmppAccountsUseCase: GetSmppAccountsUseCase,
    private val getSmppAccountUseCase: GetSmppAccountUseCase,
    private val createSmppAccountUseCase: CreateSmppAccountUseCase,
    private val updateSmppAccountUseCase: UpdateSmppAccountUseCase,
    private val deleteSmppAccountUseCase: DeleteSmppAccountUseCase,
    private val getSmppSessionsUseCase: GetSmppSessionsUseCase,
    private val getSmppThroughputUseCase: GetSmppThroughputUseCase,
    private val getSmppDlrUseCase: GetSmppDlrUseCase,
    private val getSmppConnectionLogsUseCase: GetSmppConnectionLogsUseCase,
    private val getSmppServerInfoUseCase: GetSmppServerInfoUseCase,
    private val observeSmppUseCase: ObserveSmppUseCase
) : ViewModel() {

    val accountsFlow = observeSmppUseCase.accountsFlow
    val sessionsFlow = observeSmppUseCase.sessionsFlow
    
    private val _accounts = mutableStateListOf<SmppAccountDto>()
    val accounts = _accounts
    
    private val _sessions = mutableStateListOf<SmppSessionDto>()
    val sessions = _sessions
    
    private val _uiState = MutableStateFlow<SmppUiState>(SmppUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadAccounts(page: Int = 1, status: String? = null, refresh: Boolean = false) {
        if (refresh) _accounts.clear()
        _uiState.value = SmppUiState.Loading
        viewModelScope.launch {
            val result = getSmppAccountsUseCase(page, 20, status)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _accounts.clear()
                    _accounts.addAll(result.data.data)
                    SmppUiState.Success(result.data)
                }
                is Result.Failure -> SmppUiState.Error(result.exception.message ?: "فشل تحميل حسابات SMPP")
            }
        }
    }

    fun createAccount(request: CreateSmppAccountRequest) {
        viewModelScope.launch {
            val result = createSmppAccountUseCase(request)
            when (result) {
                is Result.Success -> loadAccounts(refresh = true)
                is Result.Failure -> _uiState.value = SmppUiState.Error(result.exception.message ?: "فشل إنشاء الحساب")
            }
        }
    }

    sealed interface SmppUiState {
        data class Idle : SmppUiState
        data class Loading : SmppUiState
        data class Success(val response: PaginatedResponse<SmppAccountDto>) : SmppUiState
        data class Error(val message: String) : SmppUiState
    }
}

@HiltViewModel
class FirewallViewModel @Inject constructor(
    private val blockIpUseCase: BlockIpUseCase,
    private val getBlockedIpsUseCase: GetBlockedIpsUseCase,
    private val unblockIpUseCase: UnblockIpUseCase,
    private val bulkUnblockIpsUseCase: BulkUnblockIpsUseCase,
    private val getFirewallEventsUseCase: GetFirewallEventsUseCase,
    private val getFirewallStatsUseCase: GetFirewallStatsUseCase,
    private val observeFirewallUseCase: ObserveFirewallUseCase
) : ViewModel() {

    val blockedIpsFlow = observeFirewallUseCase.blockedIpsFlow
    val eventsFlow = observeFirewallUseCase.eventsFlow
    
    private val _blockedIps = mutableStateListOf<BlockedIpDto>()
    val blockedIps = _blockedIps
    
    private val _events = mutableStateListOf<FirewallEventDto>()
    val events = _events
    
    private val _uiState = MutableStateFlow<FirewallUiState>(FirewallUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadBlockedIps(page: Int = 1, search: String = "", isActive: Boolean? = null, refresh: Boolean = false) {
        if (refresh) _blockedIps.clear()
        _uiState.value = FirewallUiState.Loading
        viewModelScope.launch {
            val result = getBlockedIpsUseCase(page, 20, search.ifBlank { null }, isActive)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _blockedIps.clear()
                    _blockedIps.addAll(result.data.data)
                    FirewallUiState.Success(result.data)
                }
                is Result.Failure -> FirewallUiState.Error(result.exception.message ?: "فشل تحميل العناوين المحظورة")
            }
        }
    }

    fun blockIp(request: BlockIpRequest) {
        viewModelScope.launch {
            val result = blockIpUseCase(request)
            when (result) {
                is Result.Success -> loadBlockedIps(refresh = true)
                is Result.Failure -> _uiState.value = FirewallUiState.Error(result.exception.message ?: "فشل حظر IP")
            }
        }
    }

    fun unblockIp(id: Long) {
        viewModelScope.launch {
            val result = unblockIpUseCase(id)
            when (result) {
                is Result.Success -> loadBlockedIps(refresh = true)
                is Result.Failure -> _uiState.value = FirewallUiState.Error(result.exception.message ?: "فشل إلغاء الحظر")
            }
        }
    }

    sealed interface FirewallUiState {
        data class Idle : FirewallUiState
        data class Loading : FirewallUiState
        data class Success(val response: PaginatedResponse<BlockedIpDto>) : FirewallUiState
        data class Error(val message: String) : FirewallUiState
    }
}

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val getBusinessReportUseCase: GetBusinessReportUseCase,
    private val searchUseCase: SearchUseCase
) : ViewModel() {
    
    private val _report = MutableStateFlow<BusinessReportDto?>(null)
    val report = _report.asStateFlow().distinctUntilChanged()
    
    private val _uiState = MutableStateFlow<ReportsUiState>(ReportsUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadBusinessReport(dateFrom: String, dateTo: String, granularity: String = "daily") {
        _uiState.value = ReportsUiState.Loading
        viewModelScope.launch {
            val result = getBusinessReportUseCase(ReportRequest(dateFrom, dateTo, granularity))
            _uiState.value = when (result) {
                is Result.Success -> {
                    _report.value = result.data
                    ReportsUiState.Success(result.data)
                }
                is Result.Failure -> ReportsUiState.Error(result.exception.message ?: "فشل تحميل التقرير")
            }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            searchUseCase(query)
        }
    }

    sealed interface ReportsUiState {
        data class Idle : ReportsUiState
        data class Loading : ReportsUiState
        data class Success(val report: BusinessReportDto) : ReportsUiState
        data class Error(val message: String) : ReportsUiState
    }
}

@HiltViewModel
class PayoutsViewModel @Inject constructor(
    private val getPayoutRatesUseCase: GetPayoutRatesUseCase,
    private val createPayoutRateUseCase: CreatePayoutRateUseCase,
    private val updatePayoutRateUseCase: UpdatePayoutRateUseCase,
    private val deletePayoutRateUseCase: DeletePayoutRateUseCase,
    private val getPayoutRequestsUseCase: GetPayoutRequestsUseCase,
    private val getPayoutRequestUseCase: GetPayoutRequestUseCase,
    private val createPayoutRequestUseCase: CreatePayoutRequestUseCase,
    private val approvePayoutRequestUseCase: ApprovePayoutRequestUseCase,
    private val rejectPayoutRequestUseCase: RejectPayoutRequestUseCase,
    private val observePayoutsUseCase: ObservePayoutsUseCase
) : ViewModel() {

    val ratesFlow = observePayoutsUseCase.ratesFlow
    val requestsFlow = observePayoutsUseCase.requestsFlow
    
    private val _rates = mutableStateListOf<PayoutRateDto>()
    val rates = _rates
    
    private val _requests = mutableStateListOf<PayoutRequestDto>()
    val requests = _requests
    
    private val _uiState = MutableStateFlow<PayoutsUiState>(PayoutsUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadRates(page: Int = 1, country: String? = null, status: String? = null, refresh: Boolean = false) {
        if (refresh) _rates.clear()
        _uiState.value = PayoutsUiState.Loading
        viewModelScope.launch {
            val result = getPayoutRatesUseCase(page, 20, country, status)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _rates.clear()
                    _rates.addAll(result.data.data)
                    PayoutsUiState.Success(result.data)
                }
                is Result.Failure -> PayoutsUiState.Error(result.exception.message ?: "فشل تحميل أسعار الدفع")
            }
        }
    }

    fun loadRequests(page: Int = 1, status: String? = null, agentId: Long? = null, refresh: Boolean = false) {
        if (refresh) _requests.clear()
        _uiState.value = PayoutsUiState.Loading
        viewModelScope.launch {
            val result = getPayoutRequestsUseCase(page, 20, status, agentId)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _requests.clear()
                    _requests.addAll(result.data.data)
                    PayoutsUiState.Success(result.data)
                }
                is Result.Failure -> PayoutsUiState.Error(result.exception.message ?: "فشل تحميل طلبات الدفع")
            }
        }
    }

    fun approveRequest(id: Long, notes: String?) {
        viewModelScope.launch {
            val result = approvePayoutRequestUseCase(id, notes)
            when (result) {
                is Result.Success -> loadRequests(refresh = true)
                is Result.Failure -> _uiState.value = PayoutsUiState.Error(result.exception.message ?: "فشل الموافقة")
            }
        }
    }

    sealed interface PayoutsUiState {
        data class Idle : PayoutsUiState
        data class Loading : PayoutsUiState
        data class Success(val response: PaginatedResponse<*>) : PayoutsUiState
        data class Error(val message: String) : PayoutsUiState
    }
}

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
    private val getUserUseCase: GetUserUseCase,
    private val createUserUseCase: CreateUserUseCase,
    private val updateUserUseCase: UpdateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val getClientsUseCase: GetClientsUseCase,
    private val createClientUseCase: CreateClientUseCase,
    private val updateClientUseCase: UpdateClientUseCase,
    private val deleteClientUseCase: DeleteClientUseCase,
    private val getRegistrationRequestsUseCase: GetRegistrationRequestsUseCase,
    private val reviewRegistrationRequestUseCase: ReviewRegistrationRequestUseCase,
    private val getLoginActivityUseCase: GetLoginActivityUseCase,
    private val getAuditLogsUseCase: GetAuditLogsUseCase,
    private val getHierarchyUseCase: GetHierarchyUseCase,
    private val observeUsersUseCase: ObserveUsersUseCase
) : ViewModel() {

    val usersFlow = observeUsersUseCase.usersFlow
    val clientsFlow = observeUsersUseCase.clientsFlow
    val registrationRequestsFlow = observeUsersUseCase.registrationRequestsFlow
    
    private val _users = mutableStateListOf<UserDto>()
    val users = _users
    
    private val _clients = mutableStateListOf<ClientDto>()
    val clients = _clients
    
    private val _registrationRequests = mutableStateListOf<RegistrationRequestDto>()
    val registrationRequests = _registrationRequests
    
    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Idle)
    val uiState = _uiState.asStateFlow().distinctUntilChanged()

    fun loadUsers(page: Int = 1, search: String = "", role: String? = null, status: String? = null, refresh: Boolean = false) {
        if (refresh) _users.clear()
        _uiState.value = UsersUiState.Loading
        viewModelScope.launch {
            val result = getUsersUseCase(page, 20, search.ifBlank { null }, role, status)
            _uiState.value = when (result) {
                is Result.Success -> {
                    if (page == 1 || refresh) _users.clear()
                    _users.addAll(result.data.data)
                    UsersUiState.Success(result.data)
                }
                is Result.Failure -> UsersUiState.Error(result.exception.message ?: "فشل تحميل المستخدمين")
            }
        }
    }

    sealed interface UsersUiState {
        data class Idle : UsersUiState
        data class Loading : UsersUiState
        data class Success(val response: PaginatedResponse<UserDto>) : UsersUiState
        data class Error(val message: String) : UsersUiState
    }
}