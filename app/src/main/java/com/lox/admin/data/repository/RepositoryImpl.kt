package com.lox.admin.data.repository

import com.lox.admin.data.api.ApiService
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
import com.lox.admin.data.local.*
import com.lox.admin.domain.repository.*
import dagger.hilt.android.scopes.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import retrofit2.Response

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val preferencesManager: PreferencesManager,
    private val tokenManager: TokenManager
) : AuthRepository {

    private val _isLoggedIn = MutableStateFlow(false)
    override val isLoggedIn = _isLoggedIn.asStateFlow().distinctUntilChanged()

    private val _currentUser = MutableStateFlow<UserDto?>(null)
    override val currentUser = _currentUser.asStateFlow().distinctUntilChanged()

    init {
        _isLoggedIn.value = preferencesManager.isLoggedIn()
        loadCurrentUser()
    }

    private suspend fun loadCurrentUser() {
        val userId = preferencesManager.getUserId()
        val email = preferencesManager.getUserEmail()
        val name = preferencesManager.getUserName()
        val role = preferencesManager.getUserRole()
        if (userId != null && email != null && name != null && role != null) {
            _currentUser.value = UserDto(
                id = userId,
                name = name,
                email = email,
                role = role,
                status = com.lox.admin.data.api.BaseModels.EntityStatus.ACTIVE,
                emailVerifiedAt = null,
                createdAt = "",
                updatedAt = "",
                avatar = null,
                phone = null,
                lastLoginAt = null,
                permissions = null
            )
        }
    }

    override suspend fun login(email: String, password: String, remember: Boolean): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.login(LoginRequest(email, password, remember))
            if (response.isSuccessful) {
                response.body()?.data?.let { loginResponse ->
                    tokenManager.setAccessToken(loginResponse.token)
                    preferencesManager.setLoggedIn(true)
                    preferencesManager.setUserId(loginResponse.user.id)
                    preferencesManager.setUserEmail(loginResponse.user.email)
                    preferencesManager.setUserName(loginResponse.user.name)
                    preferencesManager.setUserRole(loginResponse.user.role)
                    _isLoggedIn.value = true
                    _currentUser.value = loginResponse.user
                    Result.success(loginResponse)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.logout()
            tokenManager.clearToken()
            preferencesManager.clearSession()
            preferencesManager.clearTokens()
            _isLoggedIn.value = false
            _currentUser.value = null
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun refreshToken(): Result<LoginResponse> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.refreshToken()
            if (response.isSuccessful) {
                response.body()?.data?.let { loginResponse ->
                    tokenManager.setAccessToken(loginResponse.token)
                    Result.success(loginResponse)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                logout()
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun changePassword(current: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.changePassword(ChangePasswordRequest(current, newPassword, newPassword))
            if (response.isSuccessful) Result.success(Unit) else Result.failure(Exception(response.message()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Singleton
class AgentRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val agentDao: AgentDao,
    private val agentBalanceDao: AgentBalanceDao
) : AgentRepository {

    private val _agentsFlow = MutableStateFlow<PaginatedResponse<AgentDto>?>(null)
    override val agentsFlow = _agentsFlow.asStateFlow().distinctUntilChanged()

    override suspend fun getAgents(page: Int, perPage: Int, search: String?, status: String?): Result<PaginatedResponse<AgentDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAgents(page, perPage, search, status)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    // Cache first page
                    if (page == 1) {
                        agentDao.insertAll(data.data.map { AgentEntity.fromDto(it) })
                        _agentsFlow.value = data
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                // Fallback to cache
                val cached = agentDao.getPaged(perPage, (page - 1) * perPage)
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAgent(id: Long): Result<AgentDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAgent(id)
            if (response.isSuccessful) {
                response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = agentDao.getById(id)?.toDto()
                cached?.let { Result.success(it) } ?: Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createAgent(request: CreateAgentRequest): Result<AgentDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createAgent(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { agent ->
                    agentDao.insert(AgentEntity.fromDto(agent))
                    Result.success(agent)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateAgent(id: Long, request: UpdateAgentRequest): Result<AgentDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateAgent(id, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { agent ->
                    agentDao.insert(AgentEntity.fromDto(agent))
                    Result.success(agent)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAgent(id: Long): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteAgent(id)
            if (response.isSuccessful) {
                // Note: We don't delete from cache to maintain referential integrity
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun topUpAgent(id: Long, amount: Double, description: String?): Result<AgentBalanceDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.topUpAgent(id, TopUpRequest(amount, description))
            if (response.isSuccessful) {
                response.body()?.data?.let { balance ->
                    agentBalanceDao.insert(AgentBalanceEntity.fromDto(balance))
                    Result.success(balance)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deductAgent(id: Long, amount: Double, description: String?): Result<AgentBalanceDto> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deductAgent(id, DeductRequest(amount, description))
            if (response.isSuccessful) {
                response.body()?.data?.let { balance ->
                    agentBalanceDao.insert(AgentBalanceEntity.fromDto(balance))
                    Result.success(balance)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAgentBalances(page: Int, perPage: Int): Result<PaginatedResponse<AgentBalanceDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAgentBalances(page, perPage)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    if (page == 1) {
                        agentBalanceDao.insertAll(data.data.map { AgentBalanceEntity.fromDto(it) })
                    }
                    Result.success(data)
                } ?: Result.failure(Exception("Empty response"))
            } else {
                val cached = agentBalanceDao.getAll()
                val meta = PaginationMeta(page, 1, perPage, cached.size.toLong(), 1, cached.size)
                Result.success(PaginatedResponse(cached.map { it.toDto() }, meta))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAgentBalanceHistory(agentId: Long, page: Int, perPage: Int): Result<PaginatedResponse<AgentBalanceHistoryDto>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAgentBalanceHistory(agentId, page, perPage)
            if (response.isSuccessful) {
                response.body()?.data?.let { Result.success(it) } ?: Result.failure(Exception("Empty response"))
            } else {
                Result.failure(Exception(response.message()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// Extension functions for DTO conversion
private fun AgentEntity.toDto(): AgentDto = AgentDto(
    id = id,
    name = name,
    email = email,
    phone = phone,
    company = company,
    status = status,
    balance = balance,
    creditLimit = creditLimit,
    commissionRate = commissionRate,
    parentId = parentId,
    parentName = parentName,
    currency = currency,
    timezone = timezone,
    language = language,
    notes = notes,
    lastLoginAt = lastLoginAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun AgentBalanceEntity.toDto(): AgentBalanceDto = AgentBalanceDto(
    id = id,
    agentId = agentId,
    agentName = agentName,
    balance = balance,
    creditLimit = creditLimit,
    availableCredit = availableCredit,
    currency = currency,
    lastTransactionAt = lastTransactionAt,
    createdAt = createdAt,
    updatedAt = updatedAt
)