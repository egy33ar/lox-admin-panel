package com.lox.admin.data.api.reports

import com.lox.admin.data.api.BaseModels.ApiResponse
import com.lox.admin.data.api.BaseModels.PaginatedResponse
import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

@Serializable
data class BusinessReportDto(
    @Json(name = "period") val period: ReportPeriodDto,
    @Json(name = "summary") val summary: ReportSummaryDto,
    @Json(name = "revenue_breakdown") val revenueBreakdown: RevenueBreakdownDto,
    @Json(name = "cost_breakdown") val costBreakdown: CostBreakdownDto,
    @Json(name = "top_agents") val topAgents: List<AgentPerformanceDto>,
    @Json(name = "top_numbers") val topNumbers: List<NumberPerformanceDto>,
    @Json(name = "sms_metrics") val smsMetrics: SmsMetricsDto,
    @Json(name = "daily_trends") val dailyTrends: List<DailyTrendDto>
)

@Serializable
data class ReportPeriodDto(
    @Json(name = "from") val from: String,
    @Json(name = "to") val to: String,
    @Json(name = "granularity") val granularity: String // daily, weekly, monthly
)

@Serializable
data class ReportSummaryDto(
    @Json(name = "total_revenue") val totalRevenue: Double,
    @Json(name = "total_cost") val totalCost: Double,
    @Json(name = "gross_profit") val grossProfit: Double,
    @Json(name = "profit_margin") val profitMargin: Double,
    @Json(name = "total_sms_sent") val totalSmsSent: Long,
    @Json(name = "total_sms_received") val totalSmsReceived: Long,
    @Json(name = "delivery_rate") val deliveryRate: Double,
    @Json(name = "active_agents") val activeAgents: Int,
    @Json(name = "active_numbers") val activeNumbers: Int,
    @Json(name = "new_agents") val newAgents: Int,
    @Json(name = "churned_agents") val churnedAgents: Int
)

@Serializable
data class RevenueBreakdownDto(
    @Json(name = "sms_revenue") val smsRevenue: Double,
    @Json(name = "voice_revenue") val voiceRevenue: Double,
    @Json(name = "number_rental_revenue") val numberRentalRevenue: Double,
    @Json(name = "setup_fees") val setupFees: Double,
    @Json(name = "commission_revenue") val commissionRevenue: Double,
    @Json(name = "other_revenue") val otherRevenue: Double,
    @Json(name = "by_country") val byCountry: Map<String, Double>,
    @Json(name = "by_agent") val byAgent: Map<String, Double>
)

@Serializable
data class CostBreakdownDto(
    @Json(name = "sms_cost") val smsCost: Double,
    @Json(name = "voice_cost") val voiceCost: Double,
    @Json(name = "number_cost") val numberCost: Double,
    @Json(name = "infrastructure_cost") val infrastructureCost: Double,
    @Json(name = "support_cost") val supportCost: Double,
    @Json(name = "by_provider") val byProvider: Map<String, Double>
)

@Serializable
data class AgentPerformanceDto(
    @Json(name = "agent_id") val agentId: Long,
    @Json(name = "agent_name") val agentName: String,
    @Json(name = "revenue") val revenue: Double,
    @Json(name = "cost") val cost: Double,
    @Json(name = "profit") val profit: Double,
    @Json(name = "margin") val margin: Double,
    @Json(name = "sms_count") val smsCount: Long,
    @Json(name = "numbers_count") val numbersCount: Int,
    @Json(name = "balance") val balance: Double
)

@Serializable
data class NumberPerformanceDto(
    @Json(name = "number_id") val numberId: Long,
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "revenue") val revenue: Double,
    @Json(name = "cost") val cost: Double,
    @Json(name = "profit") val profit: Double,
    @Json(name = "sms_inbound") val smsInbound: Long,
    @Json(name = "sms_outbound") val smsOutbound: Long,
    @Json(name = "agent_name") val agentName: String?
)

@Serializable
data class SmsMetricsDto(
    @Json(name = "total_sent") val totalSent: Long,
    @Json(name = "total_received") val totalReceived: Long,
    @Json(name = "total_delivered") val totalDelivered: Long,
    @Json(name = "total_failed") val totalFailed: Long,
    @Json(name = "delivery_rate") val deliveryRate: Double,
    @Json(name = "avg_latency_ms") val avgLatencyMs: Double,
    @Json(name = "by_direction") val byDirection: Map<String, Long>,
    @Json(name = "by_status") val byStatus: Map<String, Long>
)

@Serializable
data class DailyTrendDto(
    @Json(name = "date") val date: String,
    @Json(name = "revenue") val revenue: Double,
    @Json(name = "cost") val cost: Double,
    @Json(name = "profit") val profit: Double,
    @Json(name = "sms_sent") val smsSent: Long,
    @Json(name = "sms_received") val smsReceived: Long,
    @Json(name = "new_agents") val newAgents: Int,
    @Json(name = "active_agents") val activeAgents: Int
)

// Search
@Serializable
data class SearchResultDto(
    @Json(name = "type") val type: String, // agent, number, sms, user
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "subtitle") val subtitle: String?,
    @Json(name = "metadata") val metadata: Map<String, String>?
)

@Serializable
data class SearchResponseDto(
    @Json(name = "query") val query: String,
    @Json(name = "total_results") val totalResults: Long,
    @Json(name = "results") val results: List<SearchResultDto>
)

// Request Models
@Serializable
data class ReportRequest(
    @Json(name = "date_from") val dateFrom: String,
    @Json(name = "date_to") val dateTo: String,
    @Json(name = "granularity") val granularity: String = "daily", // daily, weekly, monthly
    @Json(name = "agent_id") val agentId: Long? = null,
    @Json(name = "country") val country: String? = null
)

@Serializable
data class SearchRequest(
    @Json(name = "query") val query: String,
    @Json(name = "types") val types: List<String>? = null, // agent, number, sms, user
    @Json(name = "limit") val limit: Int = 20
)

// Response Types
typealias BusinessReportResponse = ApiResponse<BusinessReportDto>
typealias SearchResponse = ApiResponse<SearchResponseDto>