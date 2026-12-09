package com.lox.admin.data.api.payouts

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class PayoutRateDto(
    @Json(name = "id") val id: Long,
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String,
    @Json(name = "rate_per_sms") val ratePerSms: Double,
    @Json(name = "rate_per_minute") val ratePerMinute: Double?,
    @Json(name = "currency") val currency: String,
    @Json(name = "min_volume") val minVolume: Int,
    @Json(name = "max_volume") val maxVolume: Int?,
    @Json(name = "effective_from") val effectiveFrom: String,
    @Json(name = "effective_to") val effectiveTo: String?,
    @Json(name = "status") val status: EntityStatus,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

@Serializable
data class PayoutRequestDto(
    @Json(name = "id") val id: Long,
    @Json(name = "agent_id") val agentId: Long,
    @Json(name = "agent_name") val agentName: String,
    @Json(name = "amount") val amount: Double,
    @Json(name = "currency") val currency: String,
    @Json(name = "status") val status: PayoutRequestStatus,
    @Json(name = "requested_at") val requestedAt: String,
    @Json(name = "approved_at") val approvedAt: String?,
    @Json(name = "approved_by") val approvedBy: Long?,
    @Json(name = "approved_by_name") val approvedByName: String?,
    @Json(name = "paid_at") val paidAt: String?,
    @Json(name = "paid_by") val paidBy: Long?,
    @Json(name = "paid_by_name") val paidByName: String?,
    @Json(name = "rejected_at") val rejectedAt: String?,
    @Json(name = "rejected_by") val rejectedBy: Long?,
    @Json(name = "rejected_by_name") val rejectedByName: String?,
    @Json(name = "rejection_reason") val rejectionReason: String?,
    @Json(name = "payment_method") val paymentMethod: String?,
    @Json(name = "payment_details") val paymentDetails: Map<String, String>?,
    @Json(name = "notes") val notes: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

enum class PayoutRequestStatus(@Json(name = "value") val value: String) {
    @Json(name = "pending") PENDING("pending"),
    @Json(name = "approved") APPROVED("approved"),
    @Json(name = "rejected") REJECTED("rejected"),
    @Json(name = "paid") PAID("paid"),
    @Json(name = "cancelled") CANCELLED("cancelled")
    
    companion object {
        fun fromValue(value: String): PayoutRequestStatus = values().firstOrNull { it.value == value } ?: PENDING
    }
}

// Request Models
@Serializable
data class CreatePayoutRequestRequest(
    @Json(name = "agent_id") val agentId: Long,
    @Json(name = "amount") val amount: Double,
    @Json(name = "currency") val currency: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "payment_details") val paymentDetails: Map<String, String>,
    @Json(name = "notes") val notes: String?
)

@Serializable
data class ApprovePayoutRequest(
    @Json(name = "notes") val notes: String?
)

@Serializable
data class RejectPayoutRequest(
    @Json(name = "reason") val reason: String
)

@Serializable
data class CreatePayoutRateRequest(
    @Json(name = "country") val country: String,
    @Json(name = "operator") val operator: String?,
    @Json(name = "number_type") val numberType: String,
    @Json(name = "rate_per_sms") val ratePerSms: Double,
    @Json(name = "rate_per_minute") val ratePerMinute: Double?,
    @Json(name = "currency") val currency: String,
    @Json(name = "min_volume") val minVolume: Int,
    @Json(name = "max_volume") val maxVolume: Int?,
    @Json(name = "effective_from") val effectiveFrom: String,
    @Json(name = "effective_to") val effectiveTo: String?
)

// Response Types
typealias PayoutRateResponse = ApiResponse<PayoutRateDto>
typealias PayoutRateListResponse = ApiResponse<PaginatedResponse<PayoutRateDto>>
typealias PayoutRequestResponse = ApiResponse<PayoutRequestDto>
typealias PayoutRequestListResponse = ApiResponse<PaginatedResponse<PayoutRequestDto>>