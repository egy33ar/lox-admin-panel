package com.lox.admin.data.api.sms

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class InboundSmsDto(
    @Json(name = "id") val id: Long,
    @Json(name = "sender") val sender: String,
    @Json(name = "recipient") val recipient: String,
    @Json(name = "content") val content: String,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "received_at") val receivedAt: String,
    @Json(name = "processed_at") val processedAt: String?,
    @Json(name = "source_ip") val sourceIp: String?,
    @Json(name = "destination_number_id") val destinationNumberId: Long?,
    @Json(name = "destination_number") val destinationNumber: String?,
    @Json(name = "agent_id") val agentId: Long?,
    @Json(name = "agent_name") val agentName: String?,
    @Json(name = "encoding") val encoding: String?,
    @Json(name = "parts") val parts: Int,
    @Json(name = "cost") val cost: Double?,
    @Json(name = "metadata") val metadata: Map<String, String>?
)

@Serializable
data class SmsLogDto(
    @Json(name = "id") val id: Long,
    @Json(name = "direction") val direction: String, // inbound, outbound
    @Json(name = "sender") val sender: String,
    @Json(name = "recipient") val recipient: String,
    @Json(name = "content") val content: String,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "delivery_status") val deliveryStatus: String?, // delivered, pending, failed, expired
    @Json(name = "sent_at") val sentAt: String?,
    @Json(name = "delivered_at") val deliveredAt: String?,
    @Json(name = "failed_at") val failedAt: String?,
    @Json(name = "failure_reason") val failureReason: String?,
    @Json(name = "cost") val cost: Double?,
    @Json(name = "agent_id") val agentId: Long?,
    @Json(name = "agent_name") val agentName: String?,
    @Json(name = "number_id") val numberId: Long?,
    @Json(name = "message_id") val messageId: String?,
    @Json(name = "external_id") val externalId: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class SmsStatsDto(
    @Json(name = "total_sent") val totalSent: Long,
    @Json(name = "total_received") val totalReceived: Long,
    @Json(name = "total_delivered") val totalDelivered: Long,
    @Json(name = "total_failed") val totalFailed: Long,
    @Json(name = "delivery_rate") val deliveryRate: Double,
    @Json(name = "total_cost") val totalCost: Double,
    @Json(name = "by_status") val byStatus: Map<String, Long>,
    @Json(name = "by_country") val byCountry: Map<String, Long>,
    @Json(name = "by_agent") val byAgent: Map<String, Long>,
    @Json(name = "hourly_distribution") val hourlyDistribution: Map<String, Long>
)

@Serializable
data class DailyStatsDto(
    @Json(name = "date") val date: String,
    @Json(name = "sent") val sent: Long,
    @Json(name = "received") val received: Long,
    @Json(name = "delivered") val delivered: Long,
    @Json(name = "failed") val failed: Long,
    @Json(name = "cost") val cost: Double,
    @Json(name = "delivery_rate") val deliveryRate: Double
)

@Serializable
data class TestNumberDto(
    @Json(name = "id") val id: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "assigned_to") val assignedTo: AssignedToDto?,
    @Json(name = "last_test_at") val lastTestAt: String?,
    @Json(name = "tests_count") val testsCount: Int,
    @Json(name = "success_rate") val successRate: Double,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class TestSmsLogDto(
    @Json(name = "id") val id: Long,
    @Json(name = "test_number_id") val testNumberId: Long,
    @Json(name = "test_number") val testNumber: String,
    @Json(name = "sent_at") val sentAt: String,
    @Json(name = "delivered_at") val deliveredAt: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "latency_ms") val latencyMs: Long?,
    @Json(name = "content") val content: String,
    @Json(name = "error") val error: String?
)

@Serializable
data class TestStatsDto(
    @Json(name = "total_tests") val totalTests: Long,
    @Json(name = "successful_tests") val successfulTests: Long,
    @Json(name = "failed_tests") val failedTests: Long,
    @Json(name = "average_latency_ms") val averageLatencyMs: Double,
    @Json(name = "success_rate") val successRate: Double,
    @Json(name = "by_number") val byNumber: Map<String, TestNumberStats>
)

@Serializable
data class TestNumberStats(
    @Json(name = "tests") val tests: Int,
    @Json(name = "successful") val successful: Int,
    @Json(name = "failed") val failed: Int,
    @Json(name = "avg_latency") val avgLatency: Double,
    @Json(name = "success_rate") val successRate: Double
)

@Serializable
data class AssignedToDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String,
    @Json(name = "email") val email: String?
)

// Request Models
@Serializable
data class CreateTestNumberRequest(
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "assign_to_agent_id") val assignToAgentId: Long?
)

@Serializable
data class BulkTestNumbersRequest(
    @Json(name = "count") val count: Int,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?
)

@Serializable
data class SendTestSmsRequest(
    @Json(name = "test_number_id") val testNumberId: Long,
    @Json(name = "content") val content: String,
    @Json(name = "encoding") val encoding: String? = "UTF-8"
)

// Response Types
typealias InboundSmsResponse = ApiResponse<InboundSmsDto>
typealias InboundSmsListResponse = ApiResponse<PaginatedResponse<InboundSmsDto>>
typealias SmsLogResponse = ApiResponse<SmsLogDto>
typealias SmsLogListResponse = ApiResponse<PaginatedResponse<SmsLogDto>>
typealias SmsStatsResponse = ApiResponse<SmsStatsDto>
typealias DailyStatsResponse = ApiResponse<PaginatedResponse<DailyStatsDto>>
typealias TestNumberResponse = ApiResponse<TestNumberDto>
typealias TestNumberListResponse = ApiResponse<PaginatedResponse<TestNumberDto>>
typealias TestSmsLogResponse = ApiResponse<TestSmsLogDto>
typealias TestSmsLogListResponse = ApiResponse<PaginatedResponse<TestSmsLogDto>>
typealias TestStatsResponse = ApiResponse<TestStatsDto>