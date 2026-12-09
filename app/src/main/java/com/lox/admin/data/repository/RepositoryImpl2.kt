package com.lox.admin.data.repository

import com.lox.admin.data.api.ApiService
import com.lox.admin.data.api.numbers.NumberModels.*
import com.lox.admin.data.api.sms.SmsModels.*
import com.lox.admin.data.api.smpp.SmppModels.*
import com.lox.admin.data.api.firewall.FirewallModels.*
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
import okhttp3.ResponseBody

@Singleton
class NumberRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val numberDao: NumberDao
) : NumberRepository {

    private val _numbersFlow = MutableStateFlow<PaginatedResponse<NumberDto>?>(null)
    override val numbersFlow = _numbersFlow.asStateFlow().distinctUntilChanged()

    private val _blacklistFlow = MutableStateFlow<PaginatedResponse<BlacklistDto>?>(null)
    override val blacklistFlow = _blacklistFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getNumbers(page: Int, perPage: Int, search: String?, status: String?, country: String?, operator: String?, agentId: Long?): Result<PaginatedResponse<NumberDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNumbers(page, perPage, search, status, country, operator, agentId)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        numberDao.insertAll(data.data.map { NumberEntity.fromDto(it) })
                        _numbersFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = if (search != null) {
                    numberDao.search(search, perPage, (page - 1) * perPage)
                } else {
                    numberDao.getPaged(perPage, (page - 1) * perPage)
                }
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getNumber(id: Long): Result<NumberDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNumber(id)
            if (response.isSuccessful) {
                response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            } else {
                numberDao.getById(id)?.toDto()?.let { Result.success(it) } ?: Result.failure(Exception("Not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createNumber(request: CreateNumberRequest): Result<NumberDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createNumber(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { number ->
                    numberDao.insert(NumberEntity.fromDto(number))
                    Result.success(number)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateNumber(id: Long, request: CreateNumberRequest): Result<NumberDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateNumber(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { number ->
                    numberDao.insert(NumberEntity.fromDto(number))
                    Result.success(number)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNumber(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteNumber(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun bulkAllocate(request: BulkAllocateRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkAllocate(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun bulkAssign(request: BulkAssignRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkAssign(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun bulkDelete(request: BulkDeleteRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkDelete(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun bulkUnassign(request: BulkUnassignRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkUnassign(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun bulkRangeImport(request: ImportRangeRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkRangeImport(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun downloadNumbers(format: String, status: String?, country: String?): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.downloadNumbers(format, status, country)
            if (response.isSuccessful) {
                response.body()?.bytes()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun uploadNumbers(file: ByteArray, country: String?): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val requestBody = okhttp3.RequestBody.create(file, okhttp3.MediaType.parse("text/csv"))
            val part = okhttp3.MultipartBody.Part.createFormData("file", "numbers.csv", requestBody)
            val response = apiService.uploadNumbers(part, country)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getRateCard(country: String?, operator: String?): Result<List<RateCardDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRateCard(country, operator)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun revokeNumbers(request: RevokeRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.revokeNumbers(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAllocationHistory(page: Int, perPage: Int, numberId: Long?, agentId: Long?): Result<PaginatedResponse<AllocationHistoryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllocationHistory(page, perPage, numberId, agentId)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSmsRanges(page: Int, perPage: Int): Result<PaginatedResponse<SmsRangeDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmsRanges(page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun testNumber(request: NumberTestRequest): Result<NumberTestResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.testNumber(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getBlacklist(page: Int, perPage: Int, search: String?): Result<PaginatedResponse<BlacklistDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBlacklist(page, perPage, search)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) _blacklistFlow.value = data
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun addToBlacklist(request: BlacklistRequest): Result<BlacklistDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.addToBlacklist(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun removeFromBlacklist(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.removeFromBlacklist(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class SmsRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val smsLogDao: SmsLogDao,
    private val inboundSmsDao: InboundSmsDao,
    private val testNumberDao: TestNumberDao,
    private val testSmsLogDao: TestSmsLogDao
) : SmsRepository {

    private val _inboundSmsFlow = MutableStateFlow<PaginatedResponse<InboundSmsDto>?>(null)
    override val inboundSmsFlow = _inboundSmsFlow.asStateFlow().distinctUntilChanged()

    private val _smsLogsFlow = MutableStateFlow<PaginatedResponse<SmsLogDto>?>(null)
    override val smsLogsFlow = _smsLogsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getInboundSms(page: Int, perPage: Int, search: String?, status: String?, dateFrom: String?, dateTo: String?, agentId: Long?): Result<PaginatedResponse<InboundSmsDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getInboundSms(page, perPage, search, status, dateFrom, dateTo, agentId)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        inboundSmsDao.insertAll(data.data.map { InboundSmsEntity.fromDto(it) })
                        _inboundSmsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = inboundSmsDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSmsLogs(page: Int, perPage: Int, direction: String?, status: String?, dateFrom: String?, dateTo: String?, agentId: Long?): Result<PaginatedResponse<SmsLogDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmsLogs(page, perPage, direction, status, dateFrom, dateTo, agentId)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        smsLogDao.insertAll(data.data.map { SmsLogEntity.fromDto(it) })
                        _smsLogsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = smsLogDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSmsStats(dateFrom: String?, dateTo: String?, agentId: Long?): Result<SmsStatsDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmsStats(dateFrom, dateTo, agentId)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getDailyStats(dateFrom: String?, dateTo: String?, page: Int, perPage: Int): Result<PaginatedResponse<DailyStatsDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDailyStats(dateFrom, dateTo, page, perPage)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getTestNumbers(page: Int, perPage: Int, status: String?, agentId: Long?): Result<PaginatedResponse<TestNumberDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTestNumbers(page, perPage, status, agentId)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createTestNumber(request: CreateTestNumberRequest): Result<TestNumberDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createTestNumber(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { number ->
                    testNumberDao.insert(TestNumberEntity.fromDto(number))
                    Result.success(number)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateTestNumber(id: Long, request: CreateTestNumberRequest): Result<TestNumberDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateTestNumber(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { number ->
                    testNumberDao.insert(TestNumberEntity.fromDto(number))
                    Result.success(number)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteTestNumber(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteTestNumber(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createBulkTestNumbers(request: BulkTestNumbersRequest): Result<BulkOperationResult> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createBulkTestNumbers(request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getTestSmsLogs(page: Int, perPage: Int, testNumberId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<TestSmsLogDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTestSmsLogs(page, perPage, testNumberId, dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getTestStats(dateFrom: String?, dateTo: String?): Result<TestStatsDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getTestStats(dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun sendTestSms(testNumberId: Long, request: SendTestSmsRequest): Result<TestSmsLogDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.sendTestSms(testNumberId, request)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class SmppRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val smppAccountDao: SmppAccountDao,
    private val smppSessionDao: SmppSessionDao
) : SmppRepository {

    private val _accountsFlow = MutableStateFlow<PaginatedResponse<SmppAccountDto>?>(null)
    override val accountsFlow = _accountsFlow.asStateFlow().distinctUntilChanged()

    private val _sessionsFlow = MutableStateFlow<PaginatedResponse<SmppSessionDto>?>(null)
    override val sessionsFlow = _sessionsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getAccounts(page: Int, perPage: Int, status: String?): Result<PaginatedResponse<SmppAccountDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppAccounts(page, perPage, status)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        smppAccountDao.insertAll(data.data.map { SmppAccountEntity.fromDto(it) })
                        _accountsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = smppAccountDao.getAll()
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getAccount(id: Long): Result<SmppAccountDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppAccount(id)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else smppAccountDao.getById(id)?.toDto()?.let { Result.success(it) } ?: Result.failure(Exception("Not found"))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun createAccount(request: CreateSmppAccountRequest): Result<SmppAccountDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createSmppAccount(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { account ->
                    smppAccountDao.insert(SmppAccountEntity.fromDto(account))
                    Result.success(account)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun updateAccount(id: Long, request: UpdateSmppAccountRequest): Result<SmppAccountDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateSmppAccount(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { account ->
                    smppAccountDao.insert(SmppAccountEntity.fromDto(account))
                    Result.success(account)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun deleteAccount(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteSmppAccount(id)
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getSessions(page: Int, perPage: Int, accountId: Long?, state: String?): Result<PaginatedResponse<SmppSessionDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppSessions(page, perPage, accountId, state)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        smppSessionDao.insertAll(data.data.map { SmppSessionEntity.fromDto(it) })
                        _sessionsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = accountId?.let { smppSessionDao.getByAccountId(it, perPage, (page - 1) * perPage) } ?: emptyList()
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getThroughput(accountId: Long?): Result<PaginatedResponse<SmppThroughputDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppThroughput(accountId)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getDlr(page: Int, perPage: Int, accountId: Long?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<SmppDlrDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppDlr(page, perPage, accountId, dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getConnectionLogs(page: Int, perPage: Int, accountId: Long?, eventType: String?): Result<PaginatedResponse<SmppConnectionLogDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppConnectionLogs(page, perPage, accountId, eventType)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getServerInfo(): Result<SmppServerInfoDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getSmppServerInfo()
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

@Singleton
class FirewallRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val blockedIpDao: BlockedIpDao,
    private val firewallEventDao: FirewallEventDao
) : FirewallRepository {

    private val _blockedIpsFlow = MutableStateFlow<PaginatedResponse<BlockedIpDto>?>(null)
    override val blockedIpsFlow = _blockedIpsFlow.asStateFlow().distinctUntilChanged()

    private val _eventsFlow = MutableStateFlow<PaginatedResponse<FirewallEventDto>?>(null)
    override val eventsFlow = _eventsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun blockIp(request: BlockIpRequest): Result<BlockedIpDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.blockIp(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { ip ->
                    blockedIpDao.insert(BlockedIpEntity.fromDto(ip))
                    Result.success(ip)
                } ?: Result.failure(Exception("Empty response"))
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getBlockedIps(page: Int, perPage: Int, search: String?, isActive: Boolean?): Result<PaginatedResponse<BlockedIpDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBlockedIps(page, perPage, search, isActive)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) _blockedIpsFlow.value = data
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = isActive?.let { blockedIpDao.getByActiveStatus(it, perPage, (page - 1) * perPage) }
                    ?: blockedIpDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun unblockIp(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.unblockIp(id)
            if (response.isSuccessful) {
                blockedIpDao.deleteById(id)
                Result.success(Unit)
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun bulkUnblockIps(ids: List<Long>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.bulkUnblockIps(UnblockIpRequest(ids))
            if (response.isSuccessful) {
                ids.forEach { blockedIpDao.deleteById(it) }
                Result.success(Unit)
            } else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getEvents(page: Int, perPage: Int, eventType: String?, severity: String?, dateFrom: String?, dateTo: String?): Result<PaginatedResponse<FirewallEventDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFirewallEvents(page, perPage, eventType, severity, dateFrom, dateTo)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) _eventsFlow.value = data
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = firewallEventDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) { Result.failure(e) }
    }

    override suspend fun getStats(dateFrom: String?, dateTo: String?): Result<FirewallStatsDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getFirewallStats(dateFrom, dateTo)
            if (response.isSuccessful) response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            else Result.failure(Exception(response.message()))
        } catch (e: Exception) { Result.failure(e) }
    }
}

// Extension functions
private fun NumberEntity.toDto(): NumberDto = NumberDto(
    id = id, phoneNumber = phoneNumber, country = country, countryCode = countryCode,
    operator = operator, numberType = numberType, status = status,
    assignedTo = assignedToId?.let { AssignedToDto(it, assignedToName!!, assignedToType!!) },
    monthlyRate = monthlyRate, setupFee = setupFee, smsRateInbound = smsRateInbound,
    smsRateOutbound = smsRateOutbound, voiceRateInbound = voiceRateInbound,
    voiceRateOutbound = voiceRateOutbound, allocationDate = allocationDate,
    expiryDate = expiryDate, autoRenew = autoRenew, tags = tags,
    notes = notes, createdAt = createdAt, updatedAt = updatedAt
)

private fun InboundSmsEntity.toDto(): InboundSmsDto = InboundSmsDto(
    id = id, sender = sender, recipient = recipient, content = content,
    status = status, receivedAt = receivedAt, processedAt = processedAt,
    sourceIp = sourceIp, destinationNumberId = destinationNumberId,
    destinationNumber = destinationNumber, agentId = agentId, agentName = agentName,
    encoding = encoding, parts = parts, cost = cost, metadata = metadata
)

private fun SmsLogEntity.toDto(): SmsLogDto = SmsLogDto(
    id = id, direction = direction, sender = sender, recipient = recipient,
    content = content, status = status, deliveryStatus = deliveryStatus,
    sentAt = sentAt, deliveredAt = deliveredAt, failedAt = failedAt,
    failureReason = failureReason, cost = cost, agentId = agentId,
    agentName = agentName, numberId = numberId, messageId = messageId,
    externalId = externalId, createdAt = createdAt
)

private fun TestNumberEntity.toDto(): TestNumberDto = TestNumberDto(
    id = id, phoneNumber = phoneNumber, country = country, operator = operator,
    status = status, assignedTo = assignedToId?.let { AssignedToDto(it, assignedToName!!, assignedToType!!) },
    lastTestAt = lastTestAt, testsCount = testsCount, successRate = successRate,
    createdAt = createdAt, updatedAt = updatedAt
)

private fun SmppAccountEntity.toDto(): SmppAccountDto = SmppAccountDto(
    id = id, name = name, systemId = systemId, password = password, host = host,
    port = port, bindType = bindType, systemType = systemType, addressRange = addressRange,
    interfaceVersion = interfaceVersion, addrTon = addrTon, addrNpi = addrNpi,
    enquireLinkInterval = enquireLinkInterval, maxPendingSubmits = maxPendingSubmits,
    throughputLimit = throughputLimit, sslEnabled = sslEnabled, status = status,
    connectedAt = connectedAt, disconnectedAt = disconnectedAt, lastError = lastError,
    createdAt = createdAt, updatedAt = updatedAt
)

private fun SmppSessionEntity.toDto(): SmppSessionDto = SmppSessionDto(
    id = id, accountId = accountId, accountName = accountName, sessionId = sessionId,
    bindType = bindType, sourceIp = sourceIp, sourcePort = sourcePort, systemId = systemId,
    state = state, connectedAt = connectedAt, disconnectedAt = disconnectedAt,
    bytesSent = bytesSent, bytesReceived = bytesReceived, pdusSent = pdusSent,
    pdusReceived = pdusReceived, lastActivityAt = lastActivityAt, createdAt = createdAt
)

private fun BlockedIpEntity.toDto(): BlockedIpDto = BlockedIpDto(
    id = id, ipAddress = ipAddress, ipVersion = ipVersion, reason = reason,
    blockedBy = blockedBy, blockedByName = blockedByName, severity = severity,
    isActive = isActive, expiresAt = expiresAt, blockedAt = blockedAt,
    unblockedAt = unblockedAt, unblockedBy = unblockedBy, unblockedByName = unblockedByName,
    attemptsCount = attemptsCount, lastAttemptAt = lastAttemptAt, country = country,
    asn = asn, notes = notes
)

private fun FirewallEventEntity.toDto(): FirewallEventDto = FirewallEventDto(
    id = id, eventType = eventType, ipAddress = ipAddress, action = action,
    ruleId = ruleId, ruleName = ruleName, severity = severity, details = details,
    requestPath = requestPath, requestMethod = requestMethod, userAgent = userAgent,
    country = country, asn = asn, createdAt = createdAt
)