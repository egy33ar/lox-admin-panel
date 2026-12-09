package com.lox.admin.data.api

import com.squareup.moshi.Json
import kotlinx.serialization.Serializable

// Base Response Wrappers
@Serializable
data class ApiResponse<T>(
    @Json(name = "success") val success: Boolean,
    @Json(name = "data") val data: T?,
    @Json(name = "message") val message: String?,
    @Json(name = "errors") val errors: Map<String, List<String>>?,
    @Json(name = "meta") val meta: Meta?
)

@Serializable
data class PaginatedResponse<T>(
    @Json(name = "data") val data: List<T>,
    @Json(name = "meta") val meta: PaginationMeta
)

@Serializable
data class Meta(
    @Json(name = "pagination") val pagination: PaginationMeta?,
    @Json(name = "timestamp") val timestamp: String?,
    @Json(name = "version") val version: String?
)

@Serializable
data class PaginationMeta(
    @Json(name = "current_page") val currentPage: Int,
    @Json(name = "last_page") val lastPage: Int,
    @Json(name = "per_page") val perPage: Int,
    @Json(name = "total") val total: Long,
    @Json(name = "from") val from: Int?,
    @Json(name = "to") val to: Int?
)

@Serializable
data class ErrorResponse(
    @Json(name = "message") val message: String,
    @Json(name = "errors") val errors: Map<String, List<String>>?,
    @Json(name = "status_code") val statusCode: Int
)

// Base Request Models
@Serializable
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "remember") val remember: Boolean = true
)

@Serializable
data class LoginResponse(
    @Json(name = "token") val token: String,
    @Json(name = "token_type") val tokenType: String,
    @Json(name = "expires_in") val expiresIn: Int,
    @Json(name = "user") val user: UserDto
)

@Serializable
data class ChangePasswordRequest(
    @Json(name = "current_password") val currentPassword: String,
    @Json(name = "new_password") val newPassword: String,
    @Json(name = "new_password_confirmation") val newPasswordConfirmation: String
)

@Serializable
data class TokenDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "token") val token: String,
    @Json(name = "abilities") val abilities: List<String>,
    @Json(name = "last_used_at") val lastUsedAt: String?,
    @Json(name = "expires_at") val expiresAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
)

// User Model
@Serializable
data class UserDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "role") val role: String,
    @Json(name = "status") val status: String,
    @Json(name = "email_verified_at") val emailVerifiedAt: String?,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String,
    @Json(name = "avatar") val avatar: String?,
    @Json(name = "phone") val phone: String?,
    @Json(name = "last_login_at") val lastLoginAt: String?,
    @Json(name = "permissions") val permissions: List<String>?
)

// Status Enum
enum class EntityStatus(@Json(name = "value") val value: String) {
    @Json(name = "active") ACTIVE("active"),
    @Json(name = "inactive") INACTIVE("inactive"),
    @Json(name = "pending") PENDING("pending"),
    @Json(name = "suspended") SUSPENDED("suspended"),
    @Json(name = "expired") EXPIRED("expired"),
    @Json(name = "available") AVAILABLE("available"),
    @Json(name = "assigned") ASSIGNED("assigned"),
    @Json(name = "reserved") RESERVED("reserved"),
    @Json(name = "blacklisted") BLACKLISTED("blacklisted"),
    @Json(name = "approved") APPROVED("approved"),
    @Json(name = "rejected") REJECTED("rejected"),
    @Json(name = "paid") PAID("paid"),
    @Json(name = "connected") CONNECTED("connected"),
    @Json(name = "disconnected") DISCONNECTED("disconnected"),
    @Json(name = "delivered") DELIVERED("delivered"),
    @Json(name = "failed") FAILED("failed")
    
    companion object {
        fun fromValue(value: String): EntityStatus = values().firstOrNull { it.value == value } ?: ACTIVE
    }
}

// Role Enum
enum class UserRole(@Json(name = "value") val value: String) {
    @Json(name = "admin") ADMIN("admin"),
    @Json(name = "agent") AGENT("agent"),
    @Json(name = "client") CLIENT("client"),
    @Json(name = "viewer") VIEWER("viewer"),
    @Json(name = "super_admin") SUPER_ADMIN("super_admin")
    
    companion object {
        fun fromValue(value: String): UserRole = values().firstOrNull { it.value == value } ?: CLIENT
    }
}

// Bind Type Enum (SMPP)
enum class BindType(@Json(name = "value") val value: String) {
    @Json(name = "transceiver") TRANSCEIVER("transceiver"),
    @Json(name = "transmitter") TRANSMITTER("transmitter"),
    @Json(name = "receiver") RECEIVER("receiver")
    
    companion object {
        fun fromValue(value: String): BindType = values().firstOrNull { it.value == value } ?: TRANSCEIVER
    }
}

// Severity Enum (Firewall)
enum class Severity(@Json(name = "value") val value: String) {
    @Json(name = "low") LOW("low"),
    @Json(name = "medium") MEDIUM("medium"),
    @Json(name = "high") HIGH("high"),
    @Json(name = "critical") CRITICAL("critical")
    
    companion object {
        fun fromValue(value: String): Severity = values().firstOrNull { it.value == value } ?: LOW
    }
}