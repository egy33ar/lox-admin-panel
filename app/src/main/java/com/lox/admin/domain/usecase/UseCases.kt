package com.lox.admin.domain.usecase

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
import dagger.hilt.android.scopes.Singleton
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

// ==================== USE CASES ====================

@Singleton
class LoginUseCase @Inject constructor(private val authRepository: AuthRepository) {
    operator fun invoke(email: String, password: String, remember: Boolean) = authRepository.login(email, password, remember)
}

@Singleton
class LogoutUseCase @Inject constructor(private val authRepository: AuthRepository) {
    operator fun invoke() = authRepository.logout()
}

@Singleton
class ChangePasswordUseCase @Inject constructor(private val authRepository: AuthRepository) {
    operator fun invoke(current: String, newPassword: String) = authRepository.changePassword(current, newPassword)
}

@Singleton
class ObserveAuthStateUseCase @Inject constructor(private val authRepository: AuthRepository) {
    val isLoggedIn: Flow<Boolean> = authRepository.isLoggedIn
    val currentUser: Flow<UserDto?> = authRepository.currentUser
}

// Agent Use Cases
@Singleton
class GetAgentsUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null, status: String? = null) =
        agentRepository.getAgents(page, perPage, search, status)
}

@Singleton
class GetAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(id: Long) = agentRepository.getAgent(id)
}

@Singleton
class CreateAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(request: CreateAgentRequest) = agentRepository.createAgent(request)
}

@Singleton
class UpdateAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(id: Long, request: UpdateAgentRequest) = agentRepository.updateAgent(id, request)
}

@Singleton
class DeleteAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(id: Long) = agentRepository.deleteAgent(id)
}

@Singleton
class TopUpAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(id: Long, amount: Double, description: String?) = agentRepository.topUpAgent(id, amount, description)
}

@Singleton
class DeductAgentUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(id: Long, amount: Double, description: String?) = agentRepository.deductAgent(id, amount, description)
}

@Singleton
class GetAgentBalancesUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = agentRepository.getAgentBalances(page, perPage)
}

@Singleton
class GetAgentBalanceHistoryUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    operator fun invoke(agentId: Long, page: Int = 1, perPage: Int = 20) = agentRepository.getAgentBalanceHistory(agentId, page, perPage)
}

@Singleton
class ObserveAgentsUseCase @Inject constructor(private val agentRepository: AgentRepository) {
    val agentsFlow: Flow<PaginatedResponse<AgentDto>?> = agentRepository.agentsFlow
}

// Number Use Cases
@Singleton
class GetNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(
        page: Int = 1, perPage: Int = 20,
        search: String? = null, status: String? = null,
        country: String? = null, operator: String? = null, agentId: Long? = null
    ) = numberRepository.getNumbers(page, perPage, search, status, country, operator, agentId)
}

@Singleton
class GetNumberUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(id: Long) = numberRepository.getNumber(id)
}

@Singleton
class CreateNumberUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: CreateNumberRequest) = numberRepository.createNumber(request)
}

@Singleton
class UpdateNumberUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(id: Long, request: CreateNumberRequest) = numberRepository.updateNumber(id, request)
}

@Singleton
class DeleteNumberUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(id: Long) = numberRepository.deleteNumber(id)
}

@Singleton
class BulkAllocateNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: BulkAllocateRequest) = numberRepository.bulkAllocate(request)
}

@Singleton
class BulkAssignNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: BulkAssignRequest) = numberRepository.bulkAssign(request)
}

@Singleton
class BulkDeleteNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: BulkDeleteRequest) = numberRepository.bulkDelete(request)
}

@Singleton
class BulkUnassignNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: BulkUnassignRequest) = numberRepository.bulkUnassign(request)
}

@Singleton
class BulkRangeImportNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: ImportRangeRequest) = numberRepository.bulkRangeImport(request)
}

@Singleton
class DownloadNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(format: String = "csv", status: String? = null, country: String? = null) =
        numberRepository.downloadNumbers(format, status, country)
}

@Singleton
class UploadNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(file: ByteArray, country: String?) = numberRepository.uploadNumbers(file, country)
}

@Singleton
class GetRateCardUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(country: String?, operator: String?) = numberRepository.getRateCard(country, operator)
}

@Singleton
class RevokeNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: RevokeRequest) = numberRepository.revokeNumbers(request)
}

@Singleton
class GetAllocationHistoryUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, numberId: Long? = null, agentId: Long? = null) =
        numberRepository.getAllocationHistory(page, perPage, numberId, agentId)
}

@Singleton
class GetSmsRangesUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = numberRepository.getSmsRanges(page, perPage)
}

@Singleton
class TestNumberUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: NumberTestRequest) = numberRepository.testNumber(request)
}

@Singleton
class GetBlacklistUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null) = numberRepository.getBlacklist(page, perPage, search)
}

@Singleton
class AddToBlacklistUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(request: BlacklistRequest) = numberRepository.addToBlacklist(request)
}

@Singleton
class RemoveFromBlacklistUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    operator fun invoke(id: Long) = numberRepository.removeFromBlacklist(id)
}

@Singleton
class ObserveNumbersUseCase @Inject constructor(private val numberRepository: NumberRepository) {
    val numbersFlow: Flow<PaginatedResponse<NumberDto>?> = numberRepository.numbersFlow
    val blacklistFlow: Flow<PaginatedResponse<BlacklistDto>?> = numberRepository.blacklistFlow
}

// SMS Use Cases
@Singleton
class GetInboundSmsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null, status: String? = null, dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null) =
        smsRepository.getInboundSms(page, perPage, search, status, dateFrom, dateTo, agentId)
}

@Singleton
class GetSmsLogsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, direction: String? = null, status: String? = null, dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null) =
        smsRepository.getSmsLogs(page, perPage, direction, status, dateFrom, dateTo, agentId)
}

@Singleton
class GetSmsStatsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(dateFrom: String? = null, dateTo: String? = null, agentId: Long? = null) = smsRepository.getSmsStats(dateFrom, dateTo, agentId)
}

@Singleton
class GetDailyStatsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(dateFrom: String? = null, dateTo: String? = null, page: Int = 1, perPage: Int = 30) = smsRepository.getDailyStats(dateFrom, dateTo, page, perPage)
}

@Singleton
class GetTestNumbersUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null, agentId: Long? = null) = smsRepository.getTestNumbers(page, perPage, status, agentId)
}

@Singleton
class CreateTestNumberUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(request: CreateTestNumberRequest) = smsRepository.createTestNumber(request)
}

@Singleton
class UpdateTestNumberUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(id: Long, request: CreateTestNumberRequest) = smsRepository.updateTestNumber(id, request)
}

@Singleton
class DeleteTestNumberUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(id: Long) = smsRepository.deleteTestNumber(id)
}

@Singleton
class CreateBulkTestNumbersUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(request: BulkTestNumbersRequest) = smsRepository.createBulkTestNumbers(request)
}

@Singleton
class GetTestSmsLogsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, testNumberId: Long? = null, dateFrom: String? = null, dateTo: String? = null) =
        smsRepository.getTestSmsLogs(page, perPage, testNumberId, dateFrom, dateTo)
}

@Singleton
class GetTestStatsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(dateFrom: String? = null, dateTo: String? = null) = smsRepository.getTestStats(dateFrom, dateTo)
}

@Singleton
class SendTestSmsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    operator fun invoke(testNumberId: Long, request: SendTestSmsRequest) = smsRepository.sendTestSms(testNumberId, request)
}

@Singleton
class ObserveSmsUseCase @Inject constructor(private val smsRepository: SmsRepository) {
    val inboundSmsFlow: Flow<PaginatedResponse<InboundSmsDto>?> = smsRepository.inboundSmsFlow
    val smsLogsFlow: Flow<PaginatedResponse<SmsLogDto>?> = smsRepository.smsLogsFlow
}

// SMPP Use Cases
@Singleton
class GetSmppAccountsUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null) = smppRepository.getAccounts(page, perPage, status)
}

@Singleton
class GetSmppAccountUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(id: Long) = smppRepository.getAccount(id)
}

@Singleton
class CreateSmppAccountUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(request: CreateSmppAccountRequest) = smppRepository.createAccount(request)
}

@Singleton
class UpdateSmppAccountUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(id: Long, request: UpdateSmppAccountRequest) = smppRepository.updateAccount(id, request)
}

@Singleton
class DeleteSmppAccountUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(id: Long) = smppRepository.deleteAccount(id)
}

@Singleton
class GetSmppSessionsUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, accountId: Long? = null, state: String? = null) = smppRepository.getSessions(page, perPage, accountId, state)
}

@Singleton
class GetSmppThroughputUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(accountId: Long?) = smppRepository.getThroughput(accountId)
}

@Singleton
class GetSmppDlrUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, accountId: Long? = null, dateFrom: String? = null, dateTo: String? = null) =
        smppRepository.getDlr(page, perPage, accountId, dateFrom, dateTo)
}

@Singleton
class GetSmppConnectionLogsUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, accountId: Long? = null, eventType: String? = null) =
        smppRepository.getConnectionLogs(page, perPage, accountId, eventType)
}

@Singleton
class GetSmppServerInfoUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    operator fun invoke() = smppRepository.getServerInfo()
}

@Singleton
class ObserveSmppUseCase @Inject constructor(private val smppRepository: SmppRepository) {
    val accountsFlow: Flow<PaginatedResponse<SmppAccountDto>?> = smppRepository.accountsFlow
    val sessionsFlow: Flow<PaginatedResponse<SmppSessionDto>?> = smppRepository.sessionsFlow
}

// Firewall Use Cases
@Singleton
class BlockIpUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(request: BlockIpRequest) = firewallRepository.blockIp(request)
}

@Singleton
class GetBlockedIpsUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null, isActive: Boolean? = null) = firewallRepository.getBlockedIps(page, perPage, search, isActive)
}

@Singleton
class UnblockIpUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(id: Long) = firewallRepository.unblockIp(id)
}

@Singleton
class BulkUnblockIpsUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(ids: List<Long>) = firewallRepository.bulkUnblockIps(ids)
}

@Singleton
class GetFirewallEventsUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, eventType: String? = null, severity: String? = null, dateFrom: String? = null, dateTo: String? = null) =
        firewallRepository.getEvents(page, perPage, eventType, severity, dateFrom, dateTo)
}

@Singleton
class GetFirewallStatsUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    operator fun invoke(dateFrom: String? = null, dateTo: String? = null) = firewallRepository.getStats(dateFrom, dateTo)
}

@Singleton
class ObserveFirewallUseCase @Inject constructor(private val firewallRepository: FirewallRepository) {
    val blockedIpsFlow: Flow<PaginatedResponse<BlockedIpDto>?> = firewallRepository.blockedIpsFlow
    val eventsFlow: Flow<PaginatedResponse<FirewallEventDto>?> = firewallRepository.eventsFlow
}

// Report Use Cases
@Singleton
class GetBusinessReportUseCase @Inject constructor(private val reportRepository: ReportRepository) {
    operator fun invoke(request: ReportRequest) = reportRepository.getBusinessReport(request)
}

@Singleton
class SearchUseCase @Inject constructor(private val reportRepository: ReportRepository) {
    operator fun invoke(query: String, types: List<String>? = null, limit: Int = 20) = reportRepository.search(query, types, limit)
}

// Payout Use Cases
@Singleton
class GetPayoutRatesUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, country: String? = null, status: String? = null) = payoutRepository.getRates(page, perPage, country, status)
}

@Singleton
class CreatePayoutRateUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(request: CreatePayoutRateRequest) = payoutRepository.createRate(request)
}

@Singleton
class UpdatePayoutRateUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(id: Long, request: CreatePayoutRateRequest) = payoutRepository.updateRate(id, request)
}

@Singleton
class DeletePayoutRateUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(id: Long) = payoutRepository.deleteRate(id)
}

@Singleton
class GetPayoutRequestsUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null, agentId: Long? = null, dateFrom: String? = null, dateTo: String? = null) =
        payoutRepository.getRequests(page, perPage, status, agentId, dateFrom, dateTo)
}

@Singleton
class GetPayoutRequestUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(id: Long) = payoutRepository.getRequest(id)
}

@Singleton
class CreatePayoutRequestUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(request: CreatePayoutRequestRequest) = payoutRepository.createRequest(request)
}

@Singleton
class ApprovePayoutRequestUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(id: Long, notes: String?) = payoutRepository.approveRequest(id, notes)
}

@Singleton
class RejectPayoutRequestUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    operator fun invoke(id: Long, reason: String) = payoutRepository.rejectRequest(id, reason)
}

@Singleton
class ObservePayoutsUseCase @Inject constructor(private val payoutRepository: PayoutRepository) {
    val ratesFlow: Flow<PaginatedResponse<PayoutRateDto>?> = payoutRepository.ratesFlow
    val requestsFlow: Flow<PaginatedResponse<PayoutRequestDto>?> = payoutRepository.requestsFlow
}

// User Use Cases
@Singleton
class GetUsersUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null, role: String? = null, status: String? = null) =
        userRepository.getUsers(page, perPage, search, role, status)
}

@Singleton
class GetUserUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long) = userRepository.getUser(id)
}

@Singleton
class CreateUserUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(request: CreateUserRequest) = userRepository.createUser(request)
}

@Singleton
class UpdateUserUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long, request: UpdateUserRequest) = userRepository.updateUser(id, request)
}

@Singleton
class DeleteUserUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long) = userRepository.deleteUser(id)
}

@Singleton
class GetClientsUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, search: String? = null, status: String? = null, agentId: Long? = null) =
        userRepository.getClients(page, perPage, search, status, agentId)
}

@Singleton
class CreateClientUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(request: CreateClientRequest) = userRepository.createClient(request)
}

@Singleton
class UpdateClientUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long, request: UpdateClientRequest) = userRepository.updateClient(id, request)
}

@Singleton
class DeleteClientUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long) = userRepository.deleteClient(id)
}

@Singleton
class GetRegistrationRequestsUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null, role: String? = null) =
        userRepository.getRegistrationRequests(page, perPage, status, role)
}

@Singleton
class ReviewRegistrationRequestUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(id: Long, action: String, rejectionReason: String?) = userRepository.reviewRegistrationRequest(id, action, rejectionReason)
}

@Singleton
class GetLoginActivityUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, userId: Long? = null, dateFrom: String? = null, dateTo: String? = null) =
        userRepository.getLoginActivity(page, perPage, userId, dateFrom, dateTo)
}

@Singleton
class GetAuditLogsUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, userId: Long? = null, action: String? = null, dateFrom: String? = null, dateTo: String? = null) =
        userRepository.getAuditLogs(page, perPage, userId, action, dateFrom, dateTo)
}

@Singleton
class GetHierarchyUseCase @Inject constructor(private val userRepository: UserRepository) {
    operator fun invoke(type: String?) = userRepository.getHierarchy(type)
}

@Singleton
class ObserveUsersUseCase @Inject constructor(private val userRepository: UserRepository) {
    val usersFlow: Flow<PaginatedResponse<UserDto>?> = userRepository.usersFlow
    val clientsFlow: Flow<PaginatedResponse<ClientDto>?> = userRepository.clientsFlow
    val registrationRequestsFlow: Flow<PaginatedResponse<RegistrationRequestDto>?> = userRepository.registrationRequestsFlow
}

// Settings Use Cases
@Singleton
class GetSettingsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(group: String? = null, isPublic: Boolean? = null) = settingsRepository.getSettings(group, isPublic)
}

@Singleton
class UpdateSettingUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(key: String, value: String) = settingsRepository.updateSetting(key, value)
}

@Singleton
class GetDashboardStatsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke() = settingsRepository.getDashboardStats()
}

@Singleton
class GetAnnouncementsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, isActive: Boolean? = null, audience: String? = null) =
        settingsRepository.getAnnouncements(page, perPage, isActive, audience)
}

@Singleton
class CreateAnnouncementUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(request: CreateAnnouncementRequest) = settingsRepository.createAnnouncement(request)
}

@Singleton
class UpdateAnnouncementUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(id: Long, request: CreateAnnouncementRequest) = settingsRepository.updateAnnouncement(id, request)
}

@Singleton
class DeleteAnnouncementUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(id: Long) = settingsRepository.deleteAnnouncement(id)
}

@Singleton
class GetAutoReclaimUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = settingsRepository.getAutoReclaim(page, perPage)
}

@Singleton
class CreateAutoReclaimUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(request: CreateAutoReclaimRequest) = settingsRepository.createAutoReclaim(request)
}

@Singleton
class UpdateAutoReclaimUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(id: Long, request: CreateAutoReclaimRequest) = settingsRepository.updateAutoReclaim(id, request)
}

@Singleton
class RunAutoReclaimUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke() = settingsRepository.runAutoReclaim()
}

@Singleton
class GetBackupsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = settingsRepository.getBackups(page, perPage)
}

@Singleton
class CreateBackupUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(request: CreateBackupRequest) = settingsRepository.createBackup(request)
}

@Singleton
class RestoreBackupUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(backupId: Long) = settingsRepository.restoreBackup(backupId)
}

@Singleton
class GetCliRoutesUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = settingsRepository.getCliRoutes(page, perPage)
}

@Singleton
class GetCrApiConnectionsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = settingsRepository.getCrApiConnections(page, perPage)
}

@Singleton
class GetNumberTransfersUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null) = settingsRepository.getNumberTransfers(page, perPage, status)
}

@Singleton
class GetSupportTicketsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20, status: String? = null, priority: String? = null, userId: Long? = null) =
        settingsRepository.getSupportTickets(page, perPage, status, priority, userId)
}

@Singleton
class GetTestPanelAccountsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(page: Int = 1, perPage: Int = 20) = settingsRepository.getTestPanelAccounts(page, perPage)
}

@Singleton
class CreateTestPanelAccountUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(request: TestPanelAccountDto) = settingsRepository.createTestPanelAccount(request)
}

@Singleton
class GetServicesUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    operator fun invoke(isActive: Boolean? = null) = settingsRepository.getServices(isActive)
}

@Singleton
class ObserveSettingsUseCase @Inject constructor(private val settingsRepository: SettingsRepository) {
    val settingsFlow: Flow<PaginatedResponse<SettingDto>?> = settingsRepository.settingsFlow
    val announcementsFlow: Flow<PaginatedResponse<AnnouncementDto>?> = settingsRepository.announcementsFlow
    val dashboardStatsFlow: Flow<DashboardStatsDto?> = settingsRepository.dashboardStatsFlow
}