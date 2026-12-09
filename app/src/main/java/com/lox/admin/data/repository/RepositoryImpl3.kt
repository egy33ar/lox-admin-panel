package com.lox.admin.data.repository

import com.lox.admin.data.api.ApiService
import com.lox.admin.data.api.reports.ReportModels.*
import com.lox.admin.data.api.payouts.PayoutModels.*
import com.lox.admin.data.api.users.UserModels.*
import com.lox.admin.data.api.settings.SettingsModels.*
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.local.*
import com.lox.admin.domain.repository.*
import dagger.hilt.android.scopes.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : ReportRepository {

    override suspend fun getBusinessReport(request: ReportRequest): Result<BusinessReportDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBusinessReport(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun search(query: String, types: List<String>?, limit: Int): Result<SearchResponseDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.search(query, types, limit)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class PayoutRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val payoutRateDao: PayoutRateDao,
    private val payoutRequestDao: PayoutRequestDao
) : PayoutRepository {

    private val _ratesFlow = MutableStateFlow<PaginatedResponse<PayoutRateDto>?>(null)
    override val ratesFlow = _ratesFlow.asStateFlow().distinctUntilChanged()

    private val _requestsFlow = MutableStateFlow<PaginatedResponse<PayoutRequestDto>?>(null)
    override val requestsFlow = _requestsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getRates(page: Int, perPage: Int, country: String?, status: String?): Result<PaginatedResponse<PayoutRateDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPayoutRates(page, perPage, country, status)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        payoutRateDao.insertAll(data.data.map { PayoutRateEntity.fromDto(it) })
                        _ratesFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = payoutRateDao.getAll()
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createRate(request: CreatePayoutRateRequest): Result<PayoutRateDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createPayoutRate(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { rate ->
                    payoutRateDao.insert(PayoutRateEntity.fromDto(rate))
                    Result.success(rate)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateRate(id: Long, request: CreatePayoutRateRequest): Result<PayoutRateDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updatePayoutRate(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { rate ->
                    payoutRateDao.insert(PayoutRateEntity.fromDto(rate))
                    Result.success(rate)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteRate(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deletePayoutRate(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRequests(page: Int, perPage: Int, status: String?, agentId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<PayoutRequestDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPayoutRequests(page, perPage, status, agentId, dateFrom, dateTo)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        payoutRequestDao.insertAll(data.data.map { PayoutRequestEntity.fromDto(it) })
                        _requestsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = agentId?.let { payoutRequestDao.getByAgentId(it, perPage, (page - 1) * perPage) }
                    ?: payoutRequestDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRequest(id: Long): Result<PayoutRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPayoutRequest(id)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createRequest(request: CreatePayoutRequestRequest): Result<PayoutRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createPayoutRequest(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun approveRequest(id: Long, notes: String?): Result<PayoutRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.approvePayoutRequest(id, ApprovePayoutRequest(notes))
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun rejectRequest(id: Long, reason: String): Result<PayoutRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.rejectPayoutRequest(id, RejectPayoutRequest(reason))
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val clientDao: ClientDao,
    private val registrationRequestDao: RegistrationRequestDao
) : UserRepository {

    private val _usersFlow = MutableStateFlow<PaginatedResponse<UserDto>?>(null)
    override val usersFlow = _usersFlow.asStateFlow().distinctUntilChanged()

    private val _clientsFlow = MutableStateFlow<PaginatedResponse<ClientDto>?>(null)
    override val clientsFlow = _clientsFlow.asStateFlow().distinctUntilChanged()

    private val _registrationRequestsFlow = MutableStateFlow<PaginatedResponse<RegistrationRequestDto>?>(null)
    override val registrationRequestsFlow = _registrationRequestsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getUsers(page: Int, perPage: Int, search: String?, role: String?, status: String?): Result<PaginatedResponse<UserDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getUsers(page, perPage, search, role, status)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        userDao.insertAll(data.data.map { UserEntity.fromDto(it) })
                        _usersFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = userDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getUser(id: Long): Result<UserDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getUser(id)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else userDao.getById(id)?.toDto()?.let { Result.success(it) } ?: Result.failure(Exception("Not found"))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createUser(request: CreateUserRequest): Result<UserDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createUser(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { user ->
                    userDao.insert(UserEntity.fromDto(user))
                    Result.success(user)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateUser(id: Long, request: UpdateUserRequest): Result<UserDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateUser(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { user ->
                    userDao.insert(UserEntity.fromDto(user))
                    Result.success(user)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteUser(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteUser(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getClients(page: Int, perPage: Int, search: String?, status: String?, agentId: Long?): Result<PaginatedResponse<ClientDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getClients(page, perPage, search, status, agentId)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        clientDao.insertAll(data.data.map { ClientEntity.fromDto(it) })
                        _clientsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = agentId?.let { clientDao.getByAgentId(it) } ?: clientDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createClient(request: CreateClientRequest): Result<ClientDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createClient(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { client ->
                    clientDao.insert(ClientEntity.fromDto(client))
                    Result.success(client)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateClient(id: Long, request: UpdateClientRequest): Result<ClientDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateClient(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { client ->
                    clientDao.insert(ClientEntity.fromDto(client))
                    Result.success(client)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteClient(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteClient(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRegistrationRequests(page: Int, perPage: Int, status: String?, role: String?): Result<PaginatedResponse<RegistrationRequestDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRegistrationRequests(page, perPage, status, role)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        registrationRequestDao.insertAll(data.data.map { RegistrationRequestEntity.fromDto(it) })
                        _registrationRequestsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = registrationRequestDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun reviewRegistrationRequest(id: Long, action: String, rejectionReason: String?): Result<RegistrationRequestDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.reviewRegistrationRequest(id, ReviewRegistrationRequest(action, rejectionReason))
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getLoginActivity(page: Int, perPage: Int, userId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<LoginActivityDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getLoginActivity(page, perPage, userId, dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAuditLogs(page: Int, perPage: Int, userId: Long?, action: String?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<AuditLogDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAuditLogs(page, perPage, userId, action, dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getHierarchy(type: String?): Result<List<HierarchyDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getHierarchy(type)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val settingDao: SettingDao,
    private val announcementDao: AnnouncementDao
) : SettingsRepository {

    private val _settingsFlow = MutableStateFlow<PaginatedResponse<SettingDto>?>(null)
    override val settingsFlow = _settingsFlow.asStateFlow().distinctUntilChanged()

    private val _announcementsFlow = MutableStateFlow<PaginatedResponse<AnnouncementDto>?>(null)
    override val announcementsFlow = _announcementsFlow.asStateFlow().distinctUntilChanged()

    private val _dashboardStatsFlow = MutableStateFlow<DashboardStatsDto?>(null)
    override val dashboardStatsFlow = _dashboardStatsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getSettings(group: String?, isPublic: Boolean?): Result<PaginatedResponse<SettingDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSettings(group, isPublic)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (group == null) {
                        settingDao.insertAll(data.data.map { SettingEntity.fromDto(it) })
                        _settingsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = group?.let { settingDao.getByGroup(it) } ?: settingDao.getAll()
                val meta = PaginationMeta(1, 1, cached.size, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateSetting(key: String, value: String): Result<SettingDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateSetting(key, UpdateSettingRequest(value))
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getDashboardStats(): Result<DashboardStatsDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDashboardStats()
            if (response.isSuccessful) {
                response.body()?.data?.let { stats ->
                    _dashboardStatsFlow.value = stats
                    Result.success(stats)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAnnouncements(page: Int, perPage: Int, isActive: Boolean?, audience: String?): Result<PaginatedResponse<AnnouncementDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAnnouncements(page, perPage, isActive, audience)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        announcementDao.insertAll(data.data.map { AnnouncementEntity.fromDto(it) })
                        _announcementsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = announcementDao.getForAudience(isActive ?: true, audience ?: "all", perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createAnnouncement(request: CreateAnnouncementRequest): Result<AnnouncementDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createAnnouncement(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateAnnouncement(id: Long, request: CreateAnnouncementRequest): Result<AnnouncementDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateAnnouncement(id, request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteAnnouncement(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteAnnouncement(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAutoReclaim(page: Int, perPage: Int): Result<PaginatedResponse<AutoReclaimDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAutoReclaim(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createAutoReclaim(request: CreateAutoReclaimRequest): Result<AutoReclaimDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createAutoReclaim(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateAutoReclaim(id: Long, request: CreateAutoReclaimRequest): Result<AutoReclaimDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateAutoReclaim(id, request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun runAutoReclaim(): Result<AutoReclaimResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.runAutoReclaim()
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getBackups(page: Int, perPage: Int): Result<PaginatedResponse<BackupDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBackups(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createBackup(request: CreateBackupRequest): Result<BackupDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createBackup(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun restoreBackup(backupId: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.restoreBackup(RestoreBackupRequest(backupId))
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getCliRoutes(page: Int, perPage: Int): Result<PaginatedResponse<CliRouteDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCliRoutes(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getCrApiConnections(page: Int, perPage: Int): Result<PaginatedResponse<CrApiConnectionDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getCrApiConnections(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getNumberTransfers(page: Int, perPage: Int, status: String?): Result<PaginatedResponse<NumberTransferDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNumberTransfers(page, perPage, status)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSupportTickets(page: Int, perPage: Int, status: String?, priority: String?, userId: Long?): Result<PaginatedResponse<SupportTicketDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSupportTickets(page, perPage, status, priority, userId)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getTestPanelAccounts(page: Int, perPage: Int): Result<PaginatedResponse<TestPanelAccountDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTestPanelAccounts(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createTestPanelAccount(request: TestPanelAccountDto): Result<TestPanelAccountDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createTestPanelAccount(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getServices(isActive: Boolean?): Result<PaginatedResponse<ServicesDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getServices(isActive)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

// Extension functions
private fun PayoutRateEntity.toDto(): PayoutRateDto = PayoutRateDto(
    id = id, country = country, operator = operator, numberType = numberType,
    ratePerSms = ratePerSms, ratePerMinute = ratePerMinute, currency = currency,
    minVolume = minVolume, maxVolume = maxVolume, effectiveFrom = effectiveFrom,
    effectiveTo = effectiveTo, status = status, createdAt = createdAt, updatedAt = updatedAt
)

private fun PayoutRequestEntity.toDto(): PayoutRequestDto = PayoutRequestDto(
    id = id, agentId = agentId, agentName = agentName, amount = amount,
    currency = currency, status = status, requestedAt = requestedAt,
    approvedAt = approvedAt, approvedBy = approvedBy, approvedByName = approvedByName,
    paidAt = paidAt, paidBy = paidBy, paidByName = paidByName,
    rejectedAt = rejectedAt, rejectedBy = rejectedBy, rejectedByName = rejectedByName,
    rejectionReason = rejectionReason, paymentMethod = paymentMethod,
    paymentDetails = paymentDetails, notes = notes, createdAt = createdAt, updatedAt = updatedAt
)

private fun UserEntity.toDto(): UserDto = UserDto(
    id = id, name = name, email = email, phone = phone, role = role, status = status,
    emailVerifiedAt = emailVerifiedAt, lastLoginAt = lastLoginAt, lastLoginIp = lastLoginIp,
    avatar = avatar, timezone = timezone, language = language, permissions = permissions,
    agentId = agentId, agentName = agentName, clientId = clientId, clientName = clientName,
    createdAt = createdAt, updatedAt = updatedAt
)

private fun ClientEntity.toDto(): ClientDto = ClientDto(
    id = id, name = name, email = email, phone = phone, company = company,
    status = status, assignedAgentId = assignedAgentId, assignedAgentName = assignedAgentName,
    balance = balance, creditLimit = creditLimit, currency = currency, notes = notes,
    createdAt = createdAt, updatedAt = updatedAt
)

private fun RegistrationRequestEntity.toDto(): RegistrationRequestDto = RegistrationRequestDto(
    id = id, name = name, email = email, phone = phone, company = company,
    role = role, status = status, requestedAt = requestedAt, reviewedAt = reviewedAt,
    reviewedBy = reviewedBy, reviewedByName = reviewedByName,
    rejectionReason = rejectionReason, metadata = metadata, createdAt = createdAt, updatedAt = updatedAt
)

private fun SettingEntity.toDto(): SettingDto = SettingDto(
    key = key, value = value, type = type, group = group, label = label,
    description = description, isPublic = isPublic, isEditable = isEditable,
    validation = validation, options = options, createdAt = createdAt, updatedAt = updatedAt
)

private fun AnnouncementEntity.toDto(): AnnouncementDto = AnnouncementDto(
    id = id, title = title, content = content, type = type, targetAudience = targetAudience,
    isPinned = isPinned, isActive = isActive, startsAt = startsAt, endsAt = endsAt,
    createdBy = createdBy, createdByName = createdByName, createdAt = createdAt, updatedAt = updatedAt
)