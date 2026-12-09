package com.lox.admin.data.api.firewall

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.Severity
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class BlockedIpDto(
    @Json(name = "id") val id: Long,
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "ip_version") val ipVersion: Int, // 4 or 6
    @Json(name = "reason") val reason: String?,
    @Json(name = "blocked_by") val blockedBy: Long,
    @Json(name = "blocked_by_name") val blockedByName: String,
    @Json(name = "severity") val severity: Severity,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "expires_at") val expiresAt: String?,
    @Json(name = "blocked_at") val blockedAt: String,
    @Json(name = "unblocked_at") val unblockedAt: String?,
    @Json(name = "unblocked_by") val unblockedBy: Long?,
    @Json(name = "unblocked_by_name") val unblockedByName: String?,
    @Json(name = "attempts_count") val attemptsCount: Int,
    @Json(name = "last_attempt_at") val lastAttemptAt: String?,
    @Json(name = "country") val country: String?,
    @Json(name = "asn") val asn: String?,
    @Json(name = "notes") val notes: String?
)

@Serializable
data class FirewallEventDto(
    @Json(name = "id") val id: Long,
    @Json(name = "event_type") val eventType: String, // block, unblock, attempt, rule_match
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "action") val action: String, // blocked, allowed, challenged
    @Json(name = "rule_id") val ruleId: Long?,
    @Json(name = "rule_name") val ruleName: String?,
    @Json(name = "severity") val severity: Severity,
    @Json(name = "details") val details: Map<String, String>?,
    @Json(name = "request_path") val requestPath: String?,
    @Json(name = "request_method") val requestMethod: String?,
    @Json(name = "user_agent") val userAgent: String?,
    @Json(name = "country") val country: String?,
    @Json(name = "asn") val asn: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class FirewallStatsDto(
    @Json(name = "total_blocked_ips") val totalBlockedIps: Long,
    @Json(name = "active_blocks") val activeBlocks: Long,
    @Json(name = "expired_blocks") val expiredBlocks: Long,
    @Json(name = "blocked_today") val blockedToday: Long,
    @Json(name = "attempts_today") val attemptsToday: Long,
    @Json(name = "blocked_by_country") val blockedByCountry: Map<String, Long>,
    @Json(name = "events_by_type") val eventsByType: Map<String, Long>,
    @Json(name = "events_by_severity") val eventsBySeverity: Map<String, Long>,
    @Json(name = "top_blocked_ips") val topBlockedIps: List<TopBlockedIp>,
    @Json(name = "hourly_attempts") val hourlyAttempts: Map<String, Long>
)

@Serializable
data class TopBlockedIp(
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "attempts") val attempts: Long,
    @Json(name = "country") val country: String?,
    @Json(name = "first_seen") val firstSeen: String,
    @Json(name = "last_seen") val lastSeen: String
)

// Request Models
@Serializable
data class BlockIpRequest(
    @Json(name = "ip_address") val ipAddress: String,
    @Json(name = "reason") val reason: String?,
    @Json(name = "severity") val severity: Severity = Severity.MEDIUM,
    @Json(name = "expires_at") val expiresAt: String? = null,
    @Json(name = "notes") val notes: String? = null
)

@Serializable
data class UnblockIpRequest(
    @Json(name = "ip_ids") val ipIds: List<Long>
)

// Response Types
typealias BlockedIpResponse = ApiResponse<BlockedIpDto>
typealias BlockedIpListResponse = ApiResponse<PaginatedResponse<BlockedIpDto>>
typealias FirewallEventListResponse = ApiResponse<PaginatedResponse<FirewallEventDto>>
typealias FirewallStatsResponse = ApiResponse<FirewallStatsDto>