package com.lox.admin.data.api.users

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.UserRole
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "role") val role: UserRole,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "email_verified_at") val emailVerifiedAt: String?,
    @Json(name = "last_login_at") val lastLoginAt: String?,
    @Json(name = "last_login_ip") val lastLoginIp: String?,
    @Json(name = "avatar") val avatar: String?,
    @Json(name = "timezone") val timezone: String,
    @Json(name = "language") val language: String,
    @Json(name = "permissions") val permissions: List<String>,
    @Json(name = "agent_id") val agentId: Long?,
    @Json(name = "agent_name") val agentName: String?,
    @Json(name = "client_id") val clientId: Long?,
    @Json(name = "client_name") val clientName: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class ClientDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "assigned_agent_id") val assignedAgentId: Long?,
    @Json(name = "assigned_agent_name") val assignedAgentName: String?,
    @Json(name = "balance") val balance: Double,
    @Json(name = "credit_limit") val creditLimit: Double,
    @Json(name = "currency") val currency: String,
    @Json(name = "notes") val notes: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class RegistrationRequestDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "role") val role: String, // agent, client
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "requested_at") val requestedAt: String,
    @Json(name = "reviewed_at") val reviewedAt: String?,
    @Json(name = "reviewed_by") val reviewedBy: Long?,
    @Json(name = "reviewed_by_name") val reviewedByName: String?,
    @Json(name = "rejection_reason") val rejectionReason: String?,
    @Json(name = "metadata") val metadata: Map<String, String>?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class LoginActivityDto(
    @Json(name = "id") val id: Long,
    @Json(name = "user_id") val userId: Long,
    @Json(name = "user_name") val userName: String,
    @Json(name = "user_email") val userEmail: String,
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "user_agent") val userAgent: String?,
    @Json(name = "device") val device: String?,
    @Json(name = "browser") val browser: String?,
    @Json(name = "os") val os: String?,
    @Json(name = "country") val country: String?,
    @Json(name = "city") val city: String?,
    @Json(name = "success") val success: Boolean,
    @Json(name = "failure_reason") val failureReason: String?,
    @Json(name = "logged_in_at") val loggedInAt: String,
    @Json(name = "logged_out_at") val loggedOutAt: String?
)

@Serializable
data class AuditLogDto(
    @Json(name = "id") val id: Long,
    @Json(name = "user_id") val userId: Long?,
    @Json(name = "user_name") val userName: String?,
    @Json(name = "action") val action: String,
    @Json(name = "model_type") val modelType: String?,
    @Json(name = "model_id") val modelId: Long?,
    @Json(name = "old_values") val oldValues: Map<String, String>?,
    @Json(name = "new_values") val newValues: Map<String, String>?,
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "user_agent") val userAgent: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class HierarchyDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String, // agent, client
    @Json(name = "parent_id") val parentId: Long?,
    @Json(name = "children") val children: List<HierarchyDto>?,
    @Json(name = "level") val level: Int,
    @Json(name = "stats") val hierarchyStats: HierarchyStatsDto?
)

@Serializable
data class HierarchyStatsDto(
    @Json(name = "total_agents") val totalAgents: Int,
    @Json(name = "total_clients") val totalClients: Int,
    @Json(name = "total_balance") val totalBalance: Double,
    @Json(name = "total_numbers") val totalNumbers: Int
)

// Request Models
@Serializable
data class CreateUserRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "role") val role: UserRole,
    @Json(name = "agent_id") val agentId: Long? = null,
    @Json(name = "client_id") val clientId: Long? = null,
    @Json(name = "timezone") val timezone: String = "UTC",
    @Json(name = "language") val language: String = "ar",
    @Json(name = "permissions") val permissions: List<String> = emptyList()
)

@Serializable
data class UpdateUserRequest(
    @Json(name = "name") val name: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "role") val role: UserRole?,
    @Json(name = "status") val status: EntityStatus?,
    @Json(name = "agent_id") val agentId: Long?,
    @Json(name = "client_id") val clientId: Long?,
    @Json(name = "timezone") val timezone: String?,
    @Json(name = "language") val language: String?,
    @Json(name = "permissions") val permissions: List<String>?
)

@Serializable
data class CreateClientRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "assigned_agent_id") val assignedAgentId: Long?,
    @Json(name = "credit_limit") val creditLimit: Double = 0.0,
    @Json(name = "currency") val currency: String = "USD",
    @Json(name = "notes") val notes: String?
)

@Serializable
data class UpdateClientRequest(
    @Json(name = "name") val name: String?,
    @Json(name = "email") val email: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "company") val company: String?,
    @Json(name = "status") val status: EntityStatus?,
    @Json(name = "assigned_agent_id") val assignedAgentId: Long?,
    @Json(name = "credit_limit") val creditLimit: Double?,
    @Json(name = "currency") val currency: String?,
    @Json(name = "notes") val notes: String?
)

@Serializable
data class ReviewRegistrationRequest(
    @Json(name = "action") val action: String, // approve, reject
    @Json(name = "rejection_reason") val rejectionReason: String?
)

// Response Types
typealias UserResponse = ApiResponse<UserDto>
typealias UserListResponse = ApiResponse<PaginatedResponse<UserDto>>
typealias ClientResponse = ApiResponse<ClientDto>
typealias ClientListResponse = ApiResponse<PaginatedResponse<ClientDto>>
typealias RegistrationRequestResponse = ApiResponse<RegistrationRequestDto>
typealias RegistrationRequestListResponse = ApiResponse<PaginatedResponse<RegistrationRequestDto>>
typealias LoginActivityListResponse = ApiResponse<PaginatedResponse<LoginActivityDto>>
typealias AuditLogListResponse = ApiResponse<PaginatedResponse<AuditLogDto>>
typealias HierarchyResponse = ApiResponse<List<HierarchyDto>>