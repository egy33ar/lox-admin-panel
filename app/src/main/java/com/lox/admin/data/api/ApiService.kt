package com.lox.admin.data.api

import com.lox.admin.data.api.agents.AgentModels.*
import com.lox.admin.data.api.numbers.NumberModels.*
import com.lox.admin.data.api.sms.SmsModels.*
import com.lox.admin.data.api.smpp.SmppModels.*
import com.lox.admin.data.api.firewall.FirewallModels.*
import com.lox.admin.data.api.reports.ReportModels.*
import com.lox.admin.data.api.payouts.PayoutModels.*
import com.lox.admin.data.api.users.UserModels.*
import com.lox.admin.data.api.settings.SettingsModels.*
import com.lox.admin.data.api.ApiConstants.Endpoints
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== AUTH ====================
    @POST(Endpoints.LOGIN)
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginResponse>>

    @POST(Endpoints.LOGOUT)
    suspend fun logout(): Response<ApiResponse<Unit>>

    @POST(Endpoints.REFRESH_TOKEN)
    suspend fun refreshToken(): Response<ApiResponse<LoginResponse>>

    @POST(Endpoints.CHANGE_PASSWORD)
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<ApiResponse<Unit>>

    @GET(Endpoints.TOKENS)
    suspend fun getTokens(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<ApiResponse<PaginatedResponse<TokenDto>>>

    @POST(Endpoints.TOKENS)
    suspend fun createToken(@Body name: String): Response<ApiResponse<TokenDto>>

    @DELETE(Endpoints.TOKENS_ID + "{id}")
    suspend fun revokeToken(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // ==================== AGENTS ====================
    @GET(Endpoints.AGENTS)
    suspend fun getAgents(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("sort") sort: String? = "created_at",
        @Query("order") order: String? = "desc"
    ): Response<AgentListResponse>

    @GET(Endpoints.AGENTS_ID + "{id}")
    suspend fun getAgent(@Path("id") id: Long): Response<AgentResponse>

    @POST(Endpoints.AGENTS)
    suspend fun createAgent(@Body request: CreateAgentRequest): Response<AgentResponse>

    @PUT(Endpoints.AGENTS_ID + "{id}")
    suspend fun updateAgent(@Path("id") id: Long, @Body request: UpdateAgentRequest): Response<AgentResponse>

    @DELETE(Endpoints.AGENTS_ID + "{id}")
    suspend fun deleteAgent(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @POST(Endpoints.AGENTS_ID + "{id}/topup")
    suspend fun topUpAgent(@Path("id") id: Long, @Body request: TopUpRequest): Response<AgentBalanceResponse>

    @POST(Endpoints.AGENTS_ID + "{id}/deduct")
    suspend fun deductAgent(@Path("id") id: Long, @Body request: DeductRequest): Response<AgentBalanceResponse>

    // Agent Balances
    @GET(Endpoints.AGENT_BALANCES)
    suspend fun getAgentBalances(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null
    ): Response<AgentBalanceListResponse>

    @GET(Endpoints.AGENT_BALANCES_ID + "{id}")
    suspend fun getAgentBalance(@Path("id") id: Long): Response<AgentBalanceResponse>

    @GET(Endpoints.AGENT_BALANCES_ID + "{id}/history")
    suspend fun getAgentBalanceHistory(
        @Path("id") id: Long,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<AgentBalanceHistoryResponse>

    // ==================== NUMBERS ====================
    @GET(Endpoints.NUMBERS)
    suspend fun getNumbers(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("country") country: String? = null,
        @Query("operator") operator: String? = null,
        @Query("assigned_to") assignedTo: Long? = null,
        @Query("sort") sort: String? = "created_at",
        @Query("order") order: String? = "desc"
    ): Response<NumberListResponse>

    @GET(Endpoints.NUMBERS_ID + "{id}")
    suspend fun getNumber(@Path("id") id: Long): Response<NumberResponse>

    @POST(Endpoints.NUMBERS)
    suspend fun createNumber(@Body request: CreateNumberRequest): Response<NumberResponse>

    @PUT(Endpoints.NUMBERS_ID + "{id}")
    suspend fun updateNumber(@Path("id") id: Long, @Body request: CreateNumberRequest): Response<NumberResponse>

    @DELETE(Endpoints.NUMBERS_ID + "{id}")
    suspend fun deleteNumber(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @POST(Endpoints.NUMBERS_BULK_ALLOCATE)
    suspend fun bulkAllocate(@Body request: BulkAllocateRequest): Response<BulkOperationResponse>

    @POST(Endpoints.NUMBERS_BULK_ASSIGN)
    suspend fun bulkAssign(@Body request: BulkAssignRequest): Response<BulkOperationResponse>

    @POST(Endpoints.NUMBERS_BULK_DELETE)
    suspend fun bulkDelete(@Body request: BulkDeleteRequest): Response<BulkOperationResponse>

    @POST(Endpoints.NUMBERS_BULK_UNASSIGN)
    suspend fun bulkUnassign(@Body request: BulkUnassignRequest): Response<BulkOperationResponse>

    @POST(Endpoints.NUMBERS_BULK_RANGE_IMPORT)
    suspend fun bulkRangeImport(@Body request: ImportRangeRequest): Response<BulkOperationResponse>

    @GET(Endpoints.NUMBERS_DOWNLOAD)
    suspend fun downloadNumbers(
        @Query("format") format: String = "csv",
        @Query("status") status: String? = null,
        @Query("country") country: String? = null
    ): Response<okhttp3.ResponseBody>

    @POST(Endpoints.NUMBERS_UPLOAD)
    suspend fun uploadNumbers(
        @Multipart file: okhttp3.MultipartBody.Part,
        @Query("country") country: String? = null
    ): Response<BulkOperationResponse>

    @GET(Endpoints.NUMBERS_RATE_CARD)
    suspend fun getRateCard(
        @Query("country") country: String? = null,
        @Query("operator") operator: String? = null
    ): Response<RateCardResponse>

    @POST(Endpoints.NUMBERS_REVOKE)
    suspend fun revokeNumbers(@Body request: RevokeRequest): Response<BulkOperationResponse>

    @GET(Endpoints.NUMBERS_ALLOCATION_HISTORY)
    suspend fun getAllocationHistory(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("number_id") numberId: Long? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<AllocationHistoryResponse>

    @GET(Endpoints.NUMBERS_SMS_RANGES)
    suspend fun getSmsRanges(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<SmsRangeListResponse>

    @POST(Endpoints.NUMBERS_TEST)
    suspend fun testNumber(@Body request: NumberTestRequest): Response<ApiResponse<NumberTestResult>>

    @GET(Endpoints.NUMBERS_BLACKLIST)
    suspend fun getBlacklist(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null
    ): Response<BlacklistListResponse>

    @POST(Endpoints.NUMBERS_BLACKLIST)
    suspend fun addToBlacklist(@Body request: BlacklistRequest): Response<BlacklistResponse>

    @DELETE(Endpoints.NUMBERS_BLACKLIST_ID + "{id}")
    suspend fun removeFromBlacklist(@Path("id") id: Long): Response<ApiResponse<Unit>>

    // ==================== SMS ====================
    @GET(Endpoints.SMS_INBOUND)
    suspend fun getInboundSms(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<InboundSmsListResponse>

    @GET(Endpoints.SMS_LOGS)
    suspend fun getSmsLogs(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("direction") direction: String? = null,
        @Query("status") status: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<SmsLogListResponse>

    @GET(Endpoints.SMS_STATS)
    suspend fun getSmsStats(
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<SmsStatsResponse>

    @GET(Endpoints.SMS_DAILY_STATS)
    suspend fun getDailyStats(
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 30
    ): Response<DailyStatsResponse>

    @GET(Endpoints.SMS_TEST_NUMBERS)
    suspend fun getTestNumbers(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<TestNumberListResponse>

    @POST(Endpoints.SMS_TEST_NUMBERS)
    suspend fun createTestNumber(@Body request: CreateTestNumberRequest): Response<TestNumberResponse>

    @PUT(Endpoints.SMS_TEST_NUMBERS_ID + "{id}")
    suspend fun updateTestNumber(@Path("id") id: Long, @Body request: CreateTestNumberRequest): Response<TestNumberResponse>

    @DELETE(Endpoints.SMS_TEST_NUMBERS_ID + "{id}")
    suspend fun deleteTestNumber(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @POST(Endpoints.SMS_TEST_NUMBERS_BULK)
    suspend fun createBulkTestNumbers(@Body request: BulkTestNumbersRequest): Response<BulkOperationResponse>

    @GET(Endpoints.SMS_TEST_LOGS)
    suspend fun getTestSmsLogs(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("test_number_id") testNumberId: Long? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<TestSmsLogListResponse>

    @GET(Endpoints.SMS_TEST_STATS)
    suspend fun getTestStats(
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<TestStatsResponse>

    @POST(Endpoints.SMS_TEST_NUMBERS_ID + "{id}/send")
    suspend fun sendTestSms(@Path("id") id: Long, @Body request: SendTestSmsRequest): Response<ApiResponse<TestSmsLogDto>>

    // ==================== SMPP ====================
    @GET(Endpoints.SMPP_ACCOUNTS)
    suspend fun getSmppAccounts(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null
    ): Response<SmppAccountListResponse>

    @GET(Endpoints.SMPP_ACCOUNTS_ID + "{id}")
    suspend fun getSmppAccount(@Path("id") id: Long): Response<SmppAccountResponse>

    @POST(Endpoints.SMPP_ACCOUNTS)
    suspend fun createSmppAccount(@Body request: CreateSmppAccountRequest): Response<SmppAccountResponse>

    @PUT(Endpoints.SMPP_ACCOUNTS_ID + "{id}")
    suspend fun updateSmppAccount(@Path("id") id: Long, @Body request: UpdateSmppAccountRequest): Response<SmppAccountResponse>

    @DELETE(Endpoints.SMPP_ACCOUNTS_ID + "{id}")
    suspend fun deleteSmppAccount(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.SMPP_SESSIONS)
    suspend fun getSmppSessions(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("account_id") accountId: Long? = null,
        @Query("state") state: String? = null
    ): Response<SmppSessionListResponse>

    @GET(Endpoints.SMPP_THROUGHPUT)
    suspend fun getSmppThroughput(
        @Query("account_id") accountId: Long? = null
    ): Response<SmppThroughputListResponse>

    @GET(Endpoints.SMPP_DLR)
    suspend fun getSmppDlr(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("account_id") accountId: Long? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<SmppDlrListResponse>

    @GET(Endpoints.SMPP_CONNECTION_LOGS)
    suspend fun getSmppConnectionLogs(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("account_id") accountId: Long? = null,
        @Query("event_type") eventType: String? = null
    ): Response<SmppConnectionLogListResponse>

    @GET(Endpoints.SMPP_SERVER_INFO)
    suspend fun getSmppServerInfo(): Response<SmppServerInfoResponse>

    // ==================== FIREWALL ====================
    @POST(Endpoints.FIREWALL_BLOCK_IP)
    suspend fun blockIp(@Body request: BlockIpRequest): Response<BlockedIpResponse>

    @GET(Endpoints.FIREWALL_BLOCKED_IPS)
    suspend fun getBlockedIps(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("is_active") isActive: Boolean? = null
    ): Response<BlockedIpListResponse>

    @POST(Endpoints.FIREWALL_BLOCKED_IPS_ID + "bulk-unblock")
    suspend fun bulkUnblockIps(@Body request: UnblockIpRequest): Response<ApiResponse<Unit>>

    @DELETE(Endpoints.FIREWALL_BLOCKED_IPS_ID + "{id}")
    suspend fun unblockIp(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.FIREWALL_EVENTS)
    suspend fun getFirewallEvents(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("event_type") eventType: String? = null,
        @Query("severity") severity: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<FirewallEventListResponse>

    @GET(Endpoints.FIREWALL_STATS)
    suspend fun getFirewallStats(
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<FirewallStatsResponse>

    // ==================== REPORTS ====================
    @POST(Endpoints.REPORTS_BUSINESS)
    suspend fun getBusinessReport(@Body request: ReportRequest): Response<BusinessReportResponse>

    @GET(Endpoints.SEARCH)
    suspend fun search(
        @Query("q") query: String,
        @Query("types") types: List<String>? = null,
        @Query("limit") limit: Int = 20
    ): Response<SearchResponse>

    // ==================== PAYOUTS ====================
    @GET(Endpoints.PAYOUT_RATES)
    suspend fun getPayoutRates(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("country") country: String? = null,
        @Query("status") status: String? = null
    ): Response<PayoutRateListResponse>

    @POST(Endpoints.PAYOUT_RATES)
    suspend fun createPayoutRate(@Body request: CreatePayoutRateRequest): Response<PayoutRateResponse>

    @PUT(Endpoints.PAYOUT_RATES + "/{id}")
    suspend fun updatePayoutRate(@Path("id") id: Long, @Body request: CreatePayoutRateRequest): Response<PayoutRateResponse>

    @DELETE(Endpoints.PAYOUT_RATES + "/{id}")
    suspend fun deletePayoutRate(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.PAYOUT_REQUESTS)
    suspend fun getPayoutRequests(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null,
        @Query("agent_id") agentId: Long? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<PayoutRequestListResponse>

    @GET(Endpoints.PAYOUT_REQUESTS_ID + "{id}")
    suspend fun getPayoutRequest(@Path("id") id: Long): Response<PayoutRequestResponse>

    @POST(Endpoints.PAYOUT_REQUESTS)
    suspend fun createPayoutRequest(@Body request: CreatePayoutRequestRequest): Response<PayoutRequestResponse>

    @POST(Endpoints.PAYOUT_REQUESTS_ID + "{id}/approve")
    suspend fun approvePayoutRequest(@Path("id") id: Long, @Body request: ApprovePayoutRequest): Response<PayoutRequestResponse>

    @POST(Endpoints.PAYOUT_REQUESTS_ID + "{id}/reject")
    suspend fun rejectPayoutRequest(@Path("id") id: Long, @Body request: RejectPayoutRequest): Response<PayoutRequestResponse>

    // ==================== USERS ====================
    @GET(Endpoints.USERS)
    suspend fun getUsers(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("role") role: String? = null,
        @Query("status") status: String? = null
    ): Response<UserListResponse>

    @GET(Endpoints.USERS_ID + "{id}")
    suspend fun getUser(@Path("id") id: Long): Response<UserResponse>

    @POST(Endpoints.USERS)
    suspend fun createUser(@Body request: CreateUserRequest): Response<UserResponse>

    @PUT(Endpoints.USERS_ID + "{id}")
    suspend fun updateUser(@Path("id") id: Long, @Body request: UpdateUserRequest): Response<UserResponse>

    @DELETE(Endpoints.USERS_ID + "{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.CLIENTS)
    suspend fun getClients(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("agent_id") agentId: Long? = null
    ): Response<ClientListResponse>

    @POST(Endpoints.CLIENTS)
    suspend fun createClient(@Body request: CreateClientRequest): Response<ClientResponse>

    @PUT(Endpoints.CLIENTS_ID + "{id}")
    suspend fun updateClient(@Path("id") id: Long, @Body request: UpdateClientRequest): Response<ClientResponse>

    @DELETE(Endpoints.CLIENTS_ID + "{id}")
    suspend fun deleteClient(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.REGISTRATION_REQUESTS)
    suspend fun getRegistrationRequests(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null,
        @Query("role") role: String? = null
    ): Response<RegistrationRequestListResponse>

    @POST(Endpoints.REGISTRATION_REQUESTS_ID + "{id}/review")
    suspend fun reviewRegistrationRequest(@Path("id") id: Long, @Body request: ReviewRegistrationRequest): Response<RegistrationRequestResponse>

    @GET(Endpoints.LOGIN_ACTIVITY)
    suspend fun getLoginActivity(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("user_id") userId: Long? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<LoginActivityListResponse>

    @GET(Endpoints.AUDIT_LOGS)
    suspend fun getAuditLogs(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("user_id") userId: Long? = null,
        @Query("action") action: String? = null,
        @Query("date_from") dateFrom: String? = null,
        @Query("date_to") dateTo: String? = null
    ): Response<AuditLogListResponse>

    @GET(Endpoints.HIERARCHY)
    suspend fun getHierarchy(
        @Query("type") type: String? = null
    ): Response<HierarchyResponse>

    // ==================== SETTINGS ====================
    @GET(Endpoints.SETTINGS)
    suspend fun getSettings(
        @Query("group") group: String? = null,
        @Query("is_public") isPublic: Boolean? = null
    ): Response<SettingsListResponse>

    @PUT(Endpoints.SETTINGS + "/{key}")
    suspend fun updateSetting(@Path("key") key: String, @Body request: UpdateSettingRequest): Response<SettingResponse>

    @GET(Endpoints.DASHBOARD_STATS)
    suspend fun getDashboardStats(): Response<DashboardStatsResponse>

    @GET(Endpoints.ANNOUNCEMENTS)
    suspend fun getAnnouncements(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("is_active") isActive: Boolean? = null,
        @Query("target_audience") targetAudience: String? = null
    ): Response<AnnouncementListResponse>

    @POST(Endpoints.ANNOUNCEMENTS)
    suspend fun createAnnouncement(@Body request: CreateAnnouncementRequest): Response<AnnouncementResponse>

    @PUT(Endpoints.ANNOUNCEMENTS_ID + "{id}")
    suspend fun updateAnnouncement(@Path("id") id: Long, @Body request: CreateAnnouncementRequest): Response<AnnouncementResponse>

    @DELETE(Endpoints.ANNOUNCEMENTS_ID + "{id}")
    suspend fun deleteAnnouncement(@Path("id") id: Long): Response<ApiResponse<Unit>>

    @GET(Endpoints.AUTO_RECLAIM)
    suspend fun getAutoReclaim(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<AutoReclaimListResponse>

    @POST(Endpoints.AUTO_RECLAIM)
    suspend fun createAutoReclaim(@Body request: CreateAutoReclaimRequest): Response<AutoReclaimResponse>

    @PUT(Endpoints.AUTO_RECLAIM + "/{id}")
    suspend fun updateAutoReclaim(@Path("id") id: Long, @Body request: CreateAutoReclaimRequest): Response<AutoReclaimResponse>

    @POST(Endpoints.AUTO_RECLAIM_RUN)
    suspend fun runAutoReclaim(): Response<ApiResponse<AutoReclaimResult>>

    @GET(Endpoints.BACKUP_EXPORT)
    suspend fun getBackups(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<BackupListResponse>

    @POST(Endpoints.BACKUP_EXPORT)
    suspend fun createBackup(@Body request: CreateBackupRequest): Response<BackupResponse>

    @POST(Endpoints.BACKUP_RESTORE)
    suspend fun restoreBackup(@Body request: RestoreBackupRequest): Response<ApiResponse<Unit>>

    @GET(Endpoints.CLI_ROUTES)
    suspend fun getCliRoutes(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<CliRouteListResponse>

    @GET(Endpoints.CR_API_CONNECTIONS)
    suspend fun getCrApiConnections(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<CrApiConnectionListResponse>

    @GET(Endpoints.NUMBER_TRANSFERS)
    suspend fun getNumberTransfers(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null
    ): Response<NumberTransferListResponse>

    @GET(Endpoints.SUPPORT_TICKETS)
    suspend fun getSupportTickets(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20,
        @Query("status") status: String? = null,
        @Query("priority") priority: String? = null,
        @Query("user_id") userId: Long? = null
    ): Response<SupportTicketListResponse>

    @GET(Endpoints.TESTPANEL_ACCOUNTS)
    suspend fun getTestPanelAccounts(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Response<TestPanelAccountListResponse>

    @POST(Endpoints.TESTPANEL_ACCOUNTS)
    suspend fun createTestPanelAccount(@Body request: TestPanelAccountDto): Response<TestPanelAccountResponse>

    @GET(Endpoints.SERVICES)
    suspend fun getServices(
        @Query("is_active") isActive: Boolean? = null
    ): Response<ServicesListResponse>
}

@Serializable
data class NumberTestResult(
    val success: Boolean,
    val latencyMs: Long?,
    val details: String?
)

@Serializable
data class AutoReclaimResult(
    val processed: Int,
    @Json(name = "revoked_numbers") val revokedNumbers: Int,
    @Json(name = "suspended_agents") val suspendedAgents: Int,
    val notifications: Int,
    val errors: List<String>
)