package com.lox.admin.domain.repository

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
import kotlinx.coroutines.flow.Flow

// ==================== REPOSITORY INTERFACES ====================
interface AuthRepository {
    suspend fun login(email: String, password: String, remember: Boolean): Result<LoginResponse>
    suspend fun logout(): Result<Unit>
    suspend fun refreshToken(): Result<LoginResponse>
    suspend fun changePassword(current: String, newPassword: String): Result<Unit>
    val isLoggedIn: Flow<Boolean>
    val currentUser: Flow<UserDto?>
}

interface AgentRepository {
    suspend fun getAgents(page: Int, perPage: Int, search: String?, status: String?): Result<PaginatedResponse<AgentDto>>
    suspend fun getAgent(id: Long): Result<AgentDto>
    suspend fun createAgent(request: CreateAgentRequest): Result<AgentDto>
    suspend fun updateAgent(id: Long, request: UpdateAgentRequest): Result<AgentDto>
    suspend fun deleteAgent(id: Long): Result<Unit>
    suspend fun topUpAgent(id: Long, amount: Double, description: String?): Result<AgentBalanceDto>
    suspend fun deductAgent(id: Long, amount: Double, description: String?): Result<AgentBalanceDto>
    suspend fun getAgentBalances(page: Int, perPage: Int): Result<PaginatedResponse<AgentBalanceDto>>
    suspend fun getAgentBalanceHistory(agentId: Long, page: Int, perPage: Int): Result<PaginatedResponse<AgentBalanceHistoryDto>>
    val agentsFlow: Flow<PaginatedResponse<AgentDto>>
}

interface NumberRepository {
    suspend fun getNumbers(page: Int, perPage: Int, search: String?, status: String?, country: String?, operator: String?, agentId: Long?): Result<PaginatedResponse<NumberDto>>
    suspend fun getNumber(id: Long): Result<NumberDto>
    suspend fun createNumber(request: CreateNumberRequest): Result<NumberDto>
    suspend fun updateNumber(id: Long, request: CreateNumberRequest): Result<NumberDto>
    suspend fun deleteNumber(id: Long): Result<Unit>
    suspend fun bulkAllocate(request: BulkAllocateRequest): Result<BulkOperationResult>
    suspend fun bulkAssign(request: BulkAssignRequest): Result<BulkOperationResult>
    suspend fun bulkDelete(request: BulkDeleteRequest): Result<BulkOperationResult>
    suspend fun bulkUnassign(request: BulkUnassignRequest): Result<BulkOperationResult>
    suspend fun bulkRangeImport(request: ImportRangeRequest): Result<BulkOperationResult>
    suspend fun downloadNumbers(format: String, status: String?, country: String?): Result<ByteArray>
    suspend fun uploadNumbers(file: ByteArray, country: String?): Result<BulkOperationResult>
    suspend fun getRateCard(country: String?, operator: String?): Result<List<RateCardDto>>
    suspend fun revokeNumbers(request: RevokeRequest): Result<BulkOperationResult>
    suspend fun getAllocationHistory(page: Int, perPage: Int, numberId: Long?, agentId: Long?): Result<PaginatedResponse<AllocationHistoryDto>>
    suspend fun getSmsRanges(page: Int, perPage: Int): Result<PaginatedResponse<SmsRangeDto>>
    suspend fun testNumber(request: NumberTestRequest): Result<NumberTestResult>
    suspend fun getBlacklist(page: Int, perPage: Int, search: String?): Result<PaginatedResponse<BlacklistDto>>
    suspend fun addToBlacklist(request: BlacklistRequest): Result<BlacklistDto>
    suspend fun removeFromBlacklist(id: Long): Result<Unit>
    val numbersFlow: Flow<PaginatedResponse<NumberDto>>
    val blacklistFlow: Flow<PaginatedResponse<BlacklistDto>>
}

interface SmsRepository {
    suspend fun getInboundSms(page: Int, perPage: Int, search: String?, status: String?, dateFrom: String?, dateTo: String?, agentId: Long?): Result<PaginatedResponse<InboundSmsDto>>
    suspend fun getSmsLogs(page: Int, perPage: Int, direction: String?, status: String?, dateFrom: String?, dateTo: String?, agentId: Long?): Result<PaginatedResponse<SmsLogDto>>
    suspend fun getSmsStats(dateFrom: String?, dateTo: String?, agentId: Long?): Result<SmsStatsDto>
    suspend fun getDailyStats(dateFrom: String?, dateTo: String?, page: Int, perPage: Int): Result<PaginatedResponse<DailyStatsDto>>
    suspend fun getTestNumbers(page: Int, perPage: Int, status: String?, agentId: Long?): Result<PaginatedResponse<TestNumberDto>>
    suspend fun createTestNumber(request: CreateTestNumberRequest): Result<TestNumberDto>
    suspend fun updateTestNumber(id: Long, request: CreateTestNumberRequest): Result<TestNumberDto>
    suspend fun deleteTestNumber(id: Long): Result<Unit>
    suspend fun createBulkTestNumbers(request: BulkTestNumbersRequest): Result<BulkOperationResult>
    suspend fun getTestSmsLogs(page: Int, perPage: Int, testNumberId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<TestSmsLogDto>>
    suspend fun getTestStats(dateFrom: String?, dateTo: String?): Result<TestStatsDto>
    suspend fun sendTestSms(testNumberId: Long, request: SendTestSmsRequest): Result<TestSmsLogDto>
    val inboundSmsFlow: Flow<PaginatedResponse<InboundSmsDto>>
    val smsLogsFlow: Flow<PaginatedResponse<SmsLogDto>>
}

interface SmppRepository {
    suspend fun getAccounts(page: Int, perPage: Int, status: String?): Result<PaginatedResponse<SmppAccountDto>>
    suspend fun getAccount(id: Long): Result<SmppAccountDto>
    suspend fun createAccount(request: CreateSmppAccountRequest): Result<SmppAccountDto>
    suspend fun updateAccount(id: Long, request: UpdateSmppAccountRequest): Result<SmppAccountDto>
    suspend fun deleteAccount(id: Long): Result<Unit>
    suspend fun getSessions(page: Int, perPage: Int, accountId: Long?, state: String?): Result<PaginatedResponse<SmppSessionDto>>
    suspend fun getThroughput(accountId: Long?): Result<PaginatedResponse<SmppThroughputDto>>
    suspend fun getDlr(page: Int, perPage: Int, accountId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<SmppDlrDto>>
    suspend fun getConnectionLogs(page: Int, perPage: Int, accountId: Long?, eventType: String?): Result<PaginatedResponse<SmppConnectionLogDto>>
    suspend fun getServerInfo(): Result<SmppServerInfoDto>
    val accountsFlow: Flow<PaginatedResponse<SmppAccountDto>>
    val sessionsFlow: Flow<PaginatedResponse<SmppSessionDto>>
}

interface FirewallRepository {
    suspend fun blockIp(request: BlockIpRequest): Result<BlockedIpDto>
    suspend fun getBlockedIps(page: Int, perPage: Int, search: String?, isActive: Boolean?): Result<PaginatedResponse<BlockedIpDto>>
    suspend fun unblockIp(id: Long): Result<Unit>
    suspend fun bulkUnblockIps(ids: List<Long>): Result<Unit>
    suspend fun getEvents(page: Int, perPage: Int, eventType: String?, severity: String?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<FirewallEventDto>>
    suspend fun getStats(dateFrom: String?, dateTo: String?): Result<FirewallStatsDto>
    val blockedIpsFlow: Flow<PaginatedResponse<BlockedIpDto>>
    val eventsFlow: Flow<PaginatedResponse<FirewallEventDto>>
}

interface ReportRepository {
    suspend fun getBusinessReport(request: ReportRequest): Result<BusinessReportDto>
    suspend fun search(query: String, types: List<String>?, limit: Int): Result<SearchResponseDto>
}

interface PayoutRepository {
    suspend fun getRates(page: Int, perPage: Int, country: String?, status: String?): Result<PaginatedResponse<PayoutRateDto>>
    suspend fun createRate(request: CreatePayoutRateRequest): Result<PayoutRateDto>
    suspend fun updateRate(id: Long, request: CreatePayoutRateRequest): Result<PayoutRateDto>
    suspend fun deleteRate(id: Long): Result<Unit>
    suspend fun getRequests(page: Int, perPage: Int, status: String?, agentId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<PayoutRequestDto>>
    suspend fun getRequest(id: Long): Result<PayoutRequestDto>
    suspend fun createRequest(request: CreatePayoutRequestRequest): Result<PayoutRequestDto>
    suspend fun approveRequest(id: Long, notes: String?): Result<PayoutRequestDto>
    suspend fun rejectRequest(id: Long, reason: String): Result<PayoutRequestDto>
    val ratesFlow: Flow<PaginatedResponse<PayoutRateDto>>
    val requestsFlow: Flow<PaginatedResponse<PayoutRequestDto>>
}

interface UserRepository {
    suspend fun getUsers(page: Int, perPage: Int, search: String?, role: String?, status: String?): Result<PaginatedResponse<UserDto>>
    suspend fun getUser(id: Long): Result<UserDto>
    suspend fun createUser(request: CreateUserRequest): Result<UserDto>
    suspend fun updateUser(id: Long, request: UpdateUserRequest): Result<UserDto>
    suspend fun deleteUser(id: Long): Result<Unit>
    suspend fun getClients(page: Int, perPage: Int, search: String?, status: String?, agentId: Long?): Result<PaginatedResponse<ClientDto>>
    suspend fun createClient(request: CreateClientRequest): Result<ClientDto>
    suspend fun updateClient(id: Long, request: UpdateClientRequest): Result<ClientDto>
    suspend fun deleteClient(id: Long): Result<Unit>
    suspend fun getRegistrationRequests(page: Int, perPage: Int, status: String?, role: String?): Result<PaginatedResponse<RegistrationRequestDto>>
    suspend fun reviewRegistrationRequest(id: Long, action: String, rejectionReason: String?): Result<RegistrationRequestDto>
    suspend fun getLoginActivity(page: Int, perPage: Int, userId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<LoginActivityDto>>
    suspend fun getAuditLogs(page: Int, perPage: Int, userId: Long?, action: String?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<AuditLogDto>>
    suspend fun getHierarchy(type: String?): Result<List<HierarchyDto>>
    val usersFlow: Flow<PaginatedResponse<UserDto>>
    val clientsFlow: Flow<PaginatedResponse<ClientDto>>
    val registrationRequestsFlow: Flow<PaginatedResponse<RegistrationRequestDto>>
}

interface SettingsRepository {
    suspend fun getSettings(group: String?, isPublic: Boolean?): Result<PaginatedResponse<SettingDto>>
    suspend fun updateSetting(key: String, value: String): Result<SettingDto>
    suspend fun getDashboardStats(): Result<DashboardStatsDto>
    suspend fun getAnnouncements(page: Int, perPage: Int, isActive: Boolean?, audience: String?): Result<PaginatedResponse<AnnouncementDto>>
    suspend fun createAnnouncement(request: CreateAnnouncementRequest): Result<AnnouncementDto>
    suspend fun updateAnnouncement(id: Long, request: CreateAnnouncementRequest): Result<AnnouncementDto>
    suspend fun deleteAnnouncement(id: Long): Result<Unit>
    suspend fun getAutoReclaim(page: Int, perPage: Int): Result<PaginatedResponse<AutoReclaimDto>>
    suspend fun createAutoReclaim(request: CreateAutoReclaimRequest): Result<AutoReclaimDto>
    suspend fun updateAutoReclaim(id: Long, request: CreateAutoReclaimRequest): Result<AutoReclaimDto>
    suspend fun runAutoReclaim(): Result<AutoReclaimResult>
    suspend fun getBackups(page: Int, perPage: Int): Result<PaginatedResponse<BackupDto>>
    suspend fun createBackup(request: CreateBackupRequest): Result<BackupDto>
    suspend fun restoreBackup(backupId: Long): Result<Unit>
    suspend fun getCliRoutes(page: Int, perPage: Int): Result<PaginatedResponse<CliRouteDto>>
    suspend fun getCrApiConnections(page: Int, perPage: Int): Result<PaginatedResponse<CrApiConnectionDto>>
    suspend fun getNumberTransfers(page: Int, perPage: Int, status: String?): Result<PaginatedResponse<NumberTransferDto>>
    suspend fun getSupportTickets(page: Int, perPage: Int, status: String?, priority: String?, userId: Long?): Result<PaginatedResponse<SupportTicketDto>>
    suspend fun getTestPanelAccounts(page: Int, perPage: Int): Result<PaginatedResponse<TestPanelAccountDto>>
    suspend fun createTestPanelAccount(request: TestPanelAccountDto): Result<TestPanelAccountDto>
    suspend fun getServices(isActive: Boolean?): Result<PaginatedResponse<ServicesDto>>
    val settingsFlow: Flow<PaginatedResponse<SettingDto>>
    val announcementsFlow: Flow<PaginatedResponse<AnnouncementDto>>
    val dashboardStatsFlow: Flow<DashboardStatsDto?>
}