package com.lox.admin.data.api.smpp

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.BindType
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class SmppAccountDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "system_id") val systemId: String,
    @Json(name = "password") val password: String?,
    @Json(name = "host") val host: String,
    @Json(name = "port") val port: Int,
    @Json(name = "bind_type") val bindType: BindType,
    @Json(name = "system_type") val systemType: String?,
    @Json(name = "address_range") val addressRange: String?,
    @Json(name = "interface_version") val interfaceVersion: Int = 34,
    @Json(name = "addr_ton") val addrTon: Int = 0,
    @Json(name = "addr_npi") val addrNpi: Int = 0,
    @Json(name = "enquire_link_interval") val enquireLinkInterval: Int = 30,
    @Json(name = "max_pending_submits") val maxPendingSubmits: Int = 100,
    @Json(name = "throughput_limit") val throughputLimit: Int = 100,
    @Json(name = "ssl_enabled") val sslEnabled: Boolean = false,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "connected_at") val connectedAt: String?,
    @Json(name = "disconnected_at") val disconnectedAt: String?,
    @Json(name = "last_error") val lastError: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class SmppSessionDto(
    @Json(name = "id") val id: Long,
    @Json(name = "account_id") val accountId: Long,
    @Json(name = "account_name") val accountName: String,
    @Json(name = "session_id") val sessionId: String,
    @Json(name = "bind_type") val bindType: BindType,
    @Json(name = "source_ip") val sourceIp: String,
    @Json(name = "source_port") val sourcePort: Int,
    @Json(name = "system_id") val systemId: String,
    @Json(name = "state") val state: String, // open, closed, binding, unbound
    @Json(name = "connected_at") val connectedAt: String,
    @Json(name = "disconnected_at") val disconnectedAt: String?,
    @Json(name = "bytes_sent") val bytesSent: Long,
    @Json(name = "bytes_received") val bytesReceived: Long,
    @Json(name = "pdus_sent") val pdusSent: Long,
    @Json(name = "pdus_received") val pdusReceived: Long,
    @Json(name = "last_activity_at") val lastActivityAt: String,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class SmppThroughputDto(
    @Json(name = "account_id") val accountId: Long,
    @Json(name = "account_name") val accountName: String,
    @Json(name = "current_throughput") val currentThroughput: Int,
    @Json(name = "max_throughput") val maxThroughput: Int,
    @Json(name = "submits_per_second") val submitsPerSecond: Double,
    @Json(name = "delivers_per_second") val deliversPerSecond: Double,
    @Json(name = "queue_size") val queueSize: Int,
    @Json(name = "pending_submits") val pendingSubmits: Int,
    @Json(name = "timestamp") val timestamp: String
)

@Serializable
data class SmppDlrDto(
    @Json(name = "id") val id: Long,
    @Json(name = "message_id") val messageId: String,
    @Json(name = "destination") val destination: String,
    @Json(name = "source") val source: String,
    @Json(name = "status") val status: String, // DELIVRD, EXPIRED, DELETED, UNDELIV, ACCEPTD, UNKNOWN, REJECTD
    @Json(name = "error_code") val errorCode: String?,
    @Json(name = "submitted_at") val submittedAt: String,
    @Json(name = "delivered_at") val deliveredAt: String?,
    @Json(name = "latency_ms") val latencyMs: Long?,
    @Json(name = "account_id") val accountId: Long?,
    @Json(name = "account_name") val accountName: String?
)

@Serializable
data class SmppConnectionLogDto(
    @Json(name = "id") val id: Long,
    @Json(name = "account_id") val accountId: Long,
    @Json(name = "account_name") val accountName: String,
    @Json(name = "event_type") val eventType: String, // bind, unbind, enquire_link, submit_sm, deliver_sm, error
    @Json(name = "source_ip") val sourceIp: String,
    @Json(name = "details") val details: String?,
    @Json(name = "success") val success: Boolean,
    @Json(name = "error_message") val errorMessage: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class SmppServerInfoDto(
    @Json(name = "version") val version: String,
    @Json(name = "uptime") val uptime: String,
    @Json(name = "total_accounts") val totalAccounts: Int,
    @Json(name = "active_sessions") val activeSessions: Int,
    @Json(name = "total_throughput") val totalThroughput: Int,
    @Json(name = "queue_size") val queueSize: Int,
    @Json(name = "memory_usage") val memoryUsage: String,
    @Json(name = "cpu_usage") val cpuUsage: Double
)

// Request Models
@Serializable
data class CreateSmppAccountRequest(
    @Json(name = "name") val name: String,
    @Json(name = "system_id") val systemId: String,
    @Json(name = "password") val password: String,
    @Json(name = "host") val host: String,
    @Json(name = "port") val port: Int,
    @Json(name = "bind_type") val bindType: BindType,
    @Json(name = "system_type") val systemType: String? = null,
    @Json(name = "address_range") val addressRange: String? = null,
    @Json(name = "interface_version") val interfaceVersion: Int = 34,
    @Json(name = "addr_ton") val addrTon: Int = 0,
    @Json(name = "addr_npi") val addrNpi: Int = 0,
    @Json(name = "enquire_link_interval") val enquireLinkInterval: Int = 30,
    @Json(name = "max_pending_submits") val maxPendingSubmits: Int = 100,
    @Json(name = "throughput_limit") val throughputLimit: Int = 100,
    @Json(name = "ssl_enabled") val sslEnabled: Boolean = false
)

@Serializable
data class UpdateSmppAccountRequest(
    @Json(name = "name") val name: String?,
    @Json(name = "password") val password: String?,
    @Json(name = "host") val host: String?,
    @Json(name = "port") val port: Int?,
    @Json(name = "bind_type") val bindType: BindType?,
    @Json(name = "system_type") val systemType: String?,
    @Json(name = "address_range") val addressRange: String?,
    @Json(name = "enquire_link_interval") val enquireLinkInterval: Int?,
    @Json(name = "max_pending_submits") val maxPendingSubmits: Int?,
    @Json(name = "throughput_limit") val throughputLimit: Int?,
    @Json(name = "ssl_enabled") val sslEnabled: Boolean?,
    @Json(name = "status") val status: EntityStatus?
)

// Response Types
typealias SmppAccountResponse = ApiResponse<SmppAccountDto>
typealias SmppAccountListResponse = ApiResponse<PaginatedResponse<SmppAccountDto>>
typealias SmppSessionListResponse = ApiResponse<PaginatedResponse<SmppSessionDto>>
typealias SmppThroughputResponse = ApiResponse<SmppThroughputDto>
typealias SmppThroughputListResponse = ApiResponse<PaginatedResponse<SmppThroughputDto>>
typealias SmppDlrListResponse = ApiResponse<PaginatedResponse<SmppDlrDto>>
typealias SmppConnectionLogListResponse = ApiResponse<PaginatedResponse<SmppConnectionLogDto>>
typealias SmppServerInfoResponse = ApiResponse<SmppServerInfoDto>