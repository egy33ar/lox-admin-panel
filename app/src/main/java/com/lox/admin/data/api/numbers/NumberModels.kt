package com.lox.admin.data.api.numbers

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class NumberDto(
    @Json(name = "id") val id: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "country_code") val countryCode: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String, // mobile, landline, toll_free, short_code
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "assigned_to") val assignedTo: AssignedToDto?,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double,
    @Json(name = "sms_rate_inbound") val smsRateInbound: Double?,
    @Json(name = "sms_rate_outbound") val smsRateOutbound: Double?,
    @Json(name = "voice_rate_inbound") val voiceRateInbound: Double?,
    @Json(name = "voice_rate_outbound") val voiceRateOutbound: Double?,
    @Json(name = "allocation_date") val allocationDate: String?,
    @Json(name = "expiry_date") val expiryDate: String?,
    @Json(name = "auto_renew") val autoRenew: Boolean,
    @Json(name = "tags") val tags: List<String>,
    @Json(name = "notes") val notes: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class AssignedToDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String, // agent, client, user
    @Json(name = "email") val email: String?
)

@Serializable
data class NumberRangeDto(
    @Json(name = "id") val id: Long,
    @Json(name = "prefix") val prefix: String,
    @Json(name = "start_number") val startNumber: String,
    @Json(name = "end_number") val endNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "total_numbers") val totalNumbers: Int,
    @Json(name = "allocated_numbers") val allocatedNumbers: Int,
    @Json(name = "available_numbers") val availableNumbers: Int,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class SmsRangeDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "prefix") val prefix: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "price_per_sms") val pricePerSms: Double,
    @Json(name = "currency") val currency: String,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class BlacklistDto(
    @Json(name = "id") val id: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "reason") val reason: String?,
    @Json(name = "blocked_by") val blockedBy: Long,
    @Json(name = "blocked_by_name") val blockedByName: String,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class AllocationHistoryDto(
    @Json(name = "id") val id: Long,
    @Json(name = "number_id") val numberId: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "action") val action: String, // allocated, unassigned, reassigned, expired
    @Json(name = "from_agent_id") val fromAgentId: Long?,
    @Json(name = "from_agent_name") val fromAgentName: String?,
    @Json(name = "to_agent_id") val toAgentId: Long?,
    @Json(name = "to_agent_name") val toAgentName: String?,
    @Json(name = "performed_by") val performedBy: Long,
    @Json(name = "performed_by_name") val performedByName: String,
    @Json(name = "notes") val notes: String?,
    @Json(name = "created_at") val createdAt: String
)

@Serializable
data class RateCardDto(
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double,
    @Json(name = "sms_rate_inbound") val smsRateInbound: Double?,
    @Json(name = "sms_rate_outbound") val smsRateOutbound: Double?,
    @Json(name = "voice_rate_inbound") val voiceRateInbound: Double?,
    @Json(name = "voice_rate_outbound") val voiceRateOutbound: Double?,
    @Json(name = "currency") val currency: String
)

// Request Models
@Serializable
data class CreateNumberRequest(
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double = 0.0,
    @Json(name = "sms_rate_inbound") val smsRateInbound: Double? = null,
    @Json(name = "sms_rate_outbound") val smsRateOutbound: Double? = null,
    @Json(name = "voice_rate_inbound") val voiceRateInbound: Double? = null,
    @Json(name = "voice_rate_outbound") val voiceRateOutbound: Double? = null,
    @Json(name = "expiry_date") val expiryDate: String? = null,
    @Json(name = "auto_renew") val autoRenew: Boolean = true,
    @Json(name = "tags") val tags: List<String> = emptyList(),
    @Json(name = "notes") val notes: String? = null
)

@Serializable
data class BulkAllocateRequest(
    @Json(name = "count") val count: Int,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double = 0.0,
    @Json(name = "assign_to_agent_id") val assignToAgentId: Long? = null,
    @Json(name = "tags") val tags: List<String> = emptyList()
)

@Serializable
data class BulkAssignRequest(
    @Json(name = "number_ids") val numberIds: List<Long>,
    @Json(name = "agent_id") val agentId: Long
)

@Serializable
data class BulkDeleteRequest(
    @Json(name = "number_ids") val numberIds: List<Long>,
    @Json(name = "force") val force: Boolean = false
)

@Serializable
data class BulkUnassignRequest(
    @Json(name = "number_ids") val numberIds: List<Long>
)

@Serializable
data class ImportRangeRequest(
    @Json(name = "prefix") val prefix: String,
    @Json(name = "start_number") val startNumber: String,
    @Json(name = "end_number") val endNumber: String,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "monthly_rate") val monthlyRate: Double,
    @Json(name = "setup_fee") val setupFee: Double = 0.0
)

@Serializable
data class BlacklistRequest(
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "reason") val reason: String?
)

@Serializable
data class RevokeRequest(
    @Json(name = "number_ids") val numberIds: List<Long>,
    @Json(name = "reason") val reason: String?
)

@Serializable
data class NumberTestRequest(
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "test_type") val testType: String // sms, voice, both
)

// Response Types
typealias NumberResponse = ApiResponse<NumberDto>
typealias NumberListResponse = ApiResponse<PaginatedResponse<NumberDto>>
typealias NumberRangeResponse = ApiResponse<NumberRangeDto>
typealias NumberRangeListResponse = ApiResponse<PaginatedResponse<NumberRangeDto>>
typealias SmsRangeListResponse = ApiResponse<PaginatedResponse<SmsRangeDto>>
typealias BlacklistResponse = ApiResponse<BlacklistDto>
typealias BlacklistListResponse = ApiResponse<PaginatedResponse<BlacklistDto>>
typealias AllocationHistoryResponse = ApiResponse<PaginatedResponse<AllocationHistoryDto>>
typealias RateCardResponse = ApiResponse<List<RateCardDto>>
typealias BulkOperationResponse = ApiResponse<BulkOperationResult>

@Serializable
data class BulkOperationResult(
    @Json(name = "success_count") val successCount: Int,
    @Json(name = "failed_count") val failedCount: Int,
    @Json(name = "errors") val errors: List<BulkError>?
)

@Serializable
data class BulkError(
    @Json(name = "id") val id: Long?,
    @Json(name = "phone_number") val phoneNumber: String?,
    @Json(name = "error") val error: String
)

@Serializable
data class NumberStatsDto(
    @Json(name = "total") val total: Long,
    @Json(name = "available") val available: Long,
    @Json(name = "assigned") val assigned: Long,
    @Json(name = "reserved") val reserved: Long,
    @Json(name = "expired") val expired: Long,
    @Json(name = "blacklisted") val blacklisted: Long,
    @Json(name = "by_country") val byCountry: Map<String, Long>,
    @Json(name = "by_operator") val byOperator: Map<String, Long>,
    @Json(name = "by_type") val byType: Map<String, Long>
)