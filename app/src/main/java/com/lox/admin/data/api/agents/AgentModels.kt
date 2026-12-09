package com.lox.admin.data.api.agents

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class AgentDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "balance") val balance: Double,
    @Json(name = "credit_limit") val creditLimit: Double,
    @Json(name = "commission_rate") val commissionRate: Double?,
    @Json(name = "parent_id") val parentId: Long?,
    @Json(name = "parent_name") val parentName: String?,
    @Json(name = "currency") val currency: String,
    @Json(name = "timezone") val timezone: String,
    @Json(name = "language") val language: String,
    @Json(name = "notes") val notes: String?,
    @Json(name = "last_login_at") val lastLoginAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class AgentBalanceDto(
    @Json(name = "id") val id: Long,
    @Json(name = "agent_id") val agentId: Long,
    @Json(name = "agent_name") val agentName: String,
    @Json(name = "balance") val balance: Double,
    @Json(name = "credit_limit") val creditLimit: Double,
    @Json(name = "available_credit") val availableCredit: Double,
    @Json(name = "currency") val currency: String,
    @Json(name = "last_transaction_at") val lastTransactionAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class AgentBalanceHistoryDto(
    @Json(name = "id") val id: Long,
    @Json(name = "agent_id") val agentId: Long,
    @Json(name = "type") val type: String, // credit, debit, commission, adjustment
    @Json(name = "amount") val amount: Double,
    @Json(name = "balance_before") val balanceBefore: Double,
    @Json(name = "balance_after") val balanceAfter: Double,
    @Json(name = "description") val description: String?,
    @Json(name = "reference_id") val referenceId: String?,
    @Json(name = "reference_type") val referenceType: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class CreateAgentRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "credit_limit") val creditLimit: Double = 0.0,
    @Json(name = "commission_rate") val commissionRate: Double? = null,
    @Json(name = "parent_id") val parentId: Long? = null,
    @Json(name = "currency") val currency: String = "USD",
    @Json(name = "timezone") val timezone: String = "UTC",
    @Json(name = "language") val language: String = "ar",
    @Json(name = "notes") val notes: String? = null
)

@Serializable
data class UpdateAgentRequest(
    @Json(name = "name") val name: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "credit_limit") val creditLimit: Double?,
    @Json(name = "commission_rate") val commissionRate: Double?,
    @Json(name = "status") val status: EntityStatus?,
    @Json(name = "currency") val currency: String?,
    @Json(name = "timezone") val timezone: String?,
    @Json(name = "language") val language: String?,
    @Json(name = "notes") val notes: String?
)

@Serializable
data class TopUpRequest(
    @Json(name = "amount") val amount: Double,
    @Json(name = "description") val description: String?
)

@Serializable
data class DeductRequest(
    @Json(name = "amount") val amount: Double,
    @Json(name = "description") val description: String?
)

// Response Types
typealias AgentResponse = ApiResponse<AgentDto>
typealias AgentListResponse = ApiResponse<PaginatedResponse<AgentDto>>
typealias AgentBalanceResponse = ApiResponse<AgentBalanceDto>
typealias AgentBalanceListResponse = ApiResponse<PaginatedResponse<AgentBalanceDto>>
typealias AgentBalanceHistoryResponse = ApiResponse<PaginatedResponse<AgentBalanceHistoryDto>>