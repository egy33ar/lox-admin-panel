package com.lox.admin.data.api.settings

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class SettingDto(
    @Json(name = "key") val key: String,
    @Json(name = "value") val value: String,
    @Json(name = "type") val type: String, // string, integer, boolean, json, encrypted
    @Json(name = "group") val group: String,
    @Json(name = "label") val label: String,
    @Json(name = "description") val description: String?,
    @Json(name = "is_public") val isPublic: Boolean,
    @Json(name = "is_editable") val isEditable: Boolean,
    @Json(name = "validation") val validation: String?, // regex or validation rule
    @Json(name = "options") val options: List<String>?, // for select type
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class AnnouncementDto(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "type") val type: String, // info, warning, success, danger
    @Json(name = "target_audience") val targetAudience: String, // all, agents, clients, admins
    @Json(name = "is_pinned") val isPinned: Boolean,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "starts_at") val startsAt: String?,
    @Json(name = "ends_at") val endsAt: String?,
    @Json(name = "created_by") val createdBy: Long,
    @Json(name = "created_by_name") val createdByName: String,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class AutoReclaimDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String?,
    @Json(name = "schedule") val schedule: String, // cron expression
    @Json(name = "conditions") val conditions: Map<String, String>,
    @Json(name = "actions") val actions: List<String>, // revoke_numbers, suspend_agent, notify
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "last_run_at") val lastRunAt: String?,
    @Json(name = "next_run_at") val nextRunAt: String?,
    @Json(name = "last_run_result") val lastRunResult: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class BackupDto(
    @Json(name = "id") val id: Long,
    @Json(name = "filename") val filename: String,
    @Json(name = "size_bytes") val sizeBytes: Long,
    @Json(name = "tables") val tables: List<String>,
    @Json(name = "status") val status: String, // creating, completed, failed
    @Json(name = "started_at") val startedAt: String,
    @Json(name = "completed_at") val completedAt: String?,
    @Json(name = "error_message") val errorMessage: String?,
    @Json(name = "download_url") val downloadUrl: String?,
    @Json(name = "created_by") val createdBy: Long,
    @Json(name = "created_by_name") val createdByName: String
)

@Serializable
data class CliRouteDto(
    @Json(name = "id") val id: Long,
    @Json(name = "command") val command: String,
    @Json(name = "description") val description: String?,
    @Json(name = "parameters") val parameters: List<CliParameterDto>,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class CliParameterDto(
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String, // string, integer, boolean, option
    @Json(name = "required") val required: Boolean,
    @Json(name = "default_value") val defaultValue: String?,
    @Json(name = "options") val options: List<String>?,
    @Json(name = "description") val description: String?
)

@Serializable
data class CrApiConnectionDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "base_url") val baseUrl: String,
    @Json(name = "api_key") val apiKey: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "last_sync_at") val lastSyncAt: String?,
    @Json(name = "sync_frequency") val syncFrequency: String, // hourly, daily, weekly
    @Json(name = "mapping_rules") val mappingRules: Map<String, String>?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class DashboardStatsDto(
    @Json(name = "total_agents") val totalAgents: Int,
    @Json(name = "active_agents") val activeAgents: Int,
    @Json(name = "total_clients") val totalClients: Int,
    @Json(name = "total_numbers") val totalNumbers: Int,
    @Json(name = "active_numbers") val activeNumbers: Int,
    @Json(name = "total_balance") val totalBalance: Double,
    @Json(name = "sms_today") val smsToday: Long,
    @Json(name = "sms_this_month") val smsThisMonth: Long,
    @Json(name = "revenue_today") val revenueToday: Double,
    @Json(name = "revenue_this_month") val revenueThisMonth: Double,
    @Json(name = "pending_payouts") val pendingPayouts: Int,
    @Json(name = "pending_registrations") val pendingRegistrations: Int,
    @Json(name = "blocked_ips") val blockedIps: Int,
    @Json(name = "active_smpp_sessions") val activeSmppSessions: Int,
    @Json(name = "system_health") val systemHealth: SystemHealthDto
)

@Serializable
data class SystemHealthDto(
    @Json(name = "api_status") val apiStatus: String, // healthy, degraded, down
    @Json(name = "database_status") val databaseStatus: String,
    @Json(name = "redis_status") val redisStatus: String,
    @Json(name = "queue_status") val queueStatus: String,
    @Json(name = "sms_gateway_status") val smsGatewayStatus: String,
    @Json(name = "smpp_status") val smppStatus: String,
    @Json(name = "last_check") val lastCheck: String
)

@Serializable
data class NumberTransferDto(
    @Json(name = "id") val id: Long,
    @Json(name = "number_id") val numberId: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "from_agent_id") val fromAgentId: Long,
    @Json(name = "from_agent_name") val fromAgentName: String,
    @Json(name = "to_agent_id") val toAgentId: Long,
    @Json(name = "to_agent_name") val toAgentName: String,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "requested_at") val requestedAt: String,
    @Json(name = "completed_at") val completedAt: String?,
    @Json(name = "requested_by") val requestedBy: Long,
    @Json(name = "requested_by_name") val requestedByName: String,
    @Json(name = "notes") val notes: String?
)

@Serializable
data class SupportTicketDto(
    @Json(name = "id") val id: Long,
    @Json(name = "subject") val subject: String,
    @Json(name = "description") val description: String,
    @Json(name = "priority") val priority: String, // low, medium, high, urgent
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "category") val category: String, // technical, billing, general, feature
    @Json(name = "user_id") val userId: Long,
    @Json(name = "user_name") val userName: String,
    @Json(name = "user_email") val userEmail: String,
    @Json(name = "assigned_to") val assignedTo: Long?,
    @Json(name = "assigned_to_name") val assignedToName: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "resolved_at") val resolvedAt: String?
)

@Serializable
data class TestPanelAccountDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "api_key") val apiKey: String,
    @Json(name = "api_secret") val apiSecret: String?,
    @Json(name = "webhook_url") val webhookUrl: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "rate_limit") val rateLimit: Int,
    @Json(name = "allowed_ips") val allowedIps: List<String>,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class ServicesDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "slug") val slug: String,
    @Json(name = "description") val description: String?,
    @Json(name = "icon") val icon: String?,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "sort_order") val sortOrder: Int,
    @Json(name = "configuration") val configuration: Map<String, String>?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// Request Models
@Serializable
data class UpdateSettingRequest(
    @Json(name = "value") val value: String
)

@Serializable
data class CreateAnnouncementRequest(
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "type") val type: String = "info",
    @Json(name = "target_audience") val targetAudience: String = "all",
    @Json(name = "is_pinned") val isPinned: Boolean = false,
    @Json(name = "starts_at") val startsAt: String? = null,
    @Json(name = "ends_at") val endsAt: String? = null
)

@Serializable
data class CreateAutoReclaimRequest(
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String?,
    @Json(name = "schedule") val schedule: String,
    @Json(name = "conditions") val conditions: Map<String, String>,
    @Json(name = "actions") val actions: List<String>,
    @Json(name = "is_active") val isActive: Boolean = true
)

@Serializable
data class CreateBackupRequest(
    @Json(name = "tables") val tables: List<String>? = null,
    @Json(name = "include_data") val includeData: Boolean = true
)

@Serializable
data class RestoreBackupRequest(
    @Json(name = "backup_id") val backupId: Long,
    @Json(name = "confirm") val confirm: Boolean = true
)

// Response Types
typealias SettingResponse = ApiResponse<SettingDto>
typealias SettingsListResponse = ApiResponse<PaginatedResponse<SettingDto>>
typealias AnnouncementResponse = ApiResponse<AnnouncementDto>
typealias AnnouncementListResponse = ApiResponse<PaginatedResponse<AnnouncementDto>>
typealias AutoReclaimResponse = ApiResponse<AutoReclaimDto>
typealias AutoReclaimListResponse = ApiResponse<PaginatedResponse<AutoReclaimDto>>
typealias BackupResponse = ApiResponse<BackupDto>
typealias BackupListResponse = ApiResponse<PaginatedResponse<BackupDto>>
typealias CliRouteResponse = ApiResponse<CliRouteDto>
typealias CliRouteListResponse = ApiResponse<PaginatedResponse<CliRouteDto>>
typealias CrApiConnectionResponse = ApiResponse<CrApiConnectionDto>
typealias CrApiConnectionListResponse = ApiResponse<PaginatedResponse<CrApiConnectionDto>>
typealias DashboardStatsResponse = ApiResponse<DashboardStatsDto>
typealias NumberTransferListResponse = ApiResponse<PaginatedResponse<NumberTransferDto>>
typealias SupportTicketResponse = ApiResponse<SupportTicketDto>
typealias SupportTicketListResponse = ApiResponse<PaginatedResponse<SupportTicketDto>>
typealias TestPanelAccountResponse = ApiResponse<TestPanelAccountDto>
typealias TestPanelAccountListResponse = ApiResponse<PaginatedResponse<TestPanelAccountDto>>
typealias ServicesListResponse = ApiResponse<PaginatedResponse<ServicesDto>>