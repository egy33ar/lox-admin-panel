package com.lox.admin.data.local

import androidx.room.*
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.UserRole
import com.lox.admin.data.api.agents.AgentModels.*
import com.lox.admin.data.api.numbers.NumberModels.*
import com.lox.admin.data.api.sms.SmsModels.*
import com.lox.admin.data.api.smpp.SmppModels.*
import com.lox.admin.data.api.firewall.FirewallModels.*
import com.lox.admin.data.api.payouts.PayoutModels.*
import com.lox.admin.data.api.users.UserModels.*
import com.lox.admin.data.api.settings.SettingsModels.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import java.util.concurrent.Executors

// ==================== TYPE CONVERTERS ====================
class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromEntityStatus(status: EntityStatus?): String? = status?.value

    @TypeConverter
    fun toEntityStatus(value: String?): EntityStatus? = value?.let { EntityStatus.fromValue(it) }

    @TypeConverter
    fun fromUserRole(role: UserRole?): String? = role?.value

    @TypeConverter
    fun toUserRole(value: String?): UserRole? = value?.let { UserRole.fromValue(it) }

    @TypeConverter
    fun fromBindType(type: com.lox.admin.data.api.BaseModels.BindType?): String? = type?.value

    @TypeConverter
    fun toBindType(value: String?): com.lox.admin.data.api.BaseModels.BindType? = value?.let { com.lox.admin.data.api.BaseModels.BindType.fromValue(it) }

    @TypeConverter
    fun fromSeverity(severity: com.lox.admin.data.api.BaseModels.Severity?): String? = severity?.value

    @TypeConverter
    fun toSeverity(value: String?): com.lox.admin.data.api.BaseModels.Severity? = value?.let { com.lox.admin.data.api.BaseModels.Severity.fromValue(it) }

    @TypeConverter
    fun fromPayoutStatus(status: PayoutRequestStatus?): String? = status?.value

    @TypeConverter
    fun toPayoutStatus(value: String?): PayoutRequestStatus? = value?.let { PayoutRequestStatus.fromValue(it) }

    @TypeConverter
    fun fromMap(map: Map<String, String>?): String? = map?.let { json.encodeToString(it) }

    @TypeConverter
    fun toMap(value: String?): Map<String, String>? = value?.let { json.decodeFromString(it) }

    @TypeConverter
    fun fromStringList(list: List<String>?): String? = list?.let { json.encodeToString(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String>? = value?.let { json.decodeFromString(it) }

    @TypeConverter
    fun fromMetadata(metadata: Map<String, String>?): String? = map?.let { json.encodeToString(it) }

    @TypeConverter
    fun toMetadata(value: String?): Map<String, String>? = value?.let { json.decodeFromString(it) }
}

// ==================== ENTITIES ====================
@Entity(tableName = "agents",
    indices = [Index("email", unique = true), Index("status")])
data class AgentEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val company: String?,
    val status: EntityStatus,
    val balance: Double,
    val creditLimit: Double,
    val commissionRate: Double?,
    val parentId: Long?,
    val parentName: String?,
    val currency: String,
    val timezone: String,
    val language: String,
    val notes: String?,
    val lastLoginAt: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: AgentDto): AgentEntity = AgentEntity(
            id = dto.id,
            name = dto.name,
            email = dto.email,
            phone = dto.phone,
            company = dto.company,
            status = dto.status,
            balance = dto.balance,
            creditLimit = dto.creditLimit,
            commissionRate = dto.commissionRate,
            parentId = dto.parentId,
            parentName = dto.parentName,
            currency = dto.currency,
            timezone = dto.timezone,
            language = dto.language,
            notes = dto.notes,
            lastLoginAt = dto.lastLoginAt,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "agent_balances",
    indices = [Index("agent_id")])
data class AgentBalanceEntity(
    @PrimaryKey val id: Long,
    val agentId: Long,
    val agentName: String,
    val balance: Double,
    val creditLimit: Double,
    val availableCredit: Double,
    val currency: String,
    val lastTransactionAt: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: AgentBalanceDto): AgentBalanceEntity = AgentBalanceEntity(
            id = dto.id,
            agentId = dto.agentId,
            agentName = dto.agentName,
            balance = dto.balance,
            creditLimit = dto.creditLimit,
            availableCredit = dto.availableCredit,
            currency = dto.currency,
            lastTransactionAt = dto.lastTransactionAt,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "numbers",
    indices = [Index("phone_number", unique = true), Index("status"), Index("country"), Index("assigned_to_id")])
data class NumberEntity(
    @PrimaryKey val id: Long,
    val phoneNumber: String,
    val country: String,
    val countryCode: String,
    val operator: String?,
    val numberType: String,
    val status: EntityStatus,
    val assignedToId: Long?,
    val assignedToName: String?,
    val assignedToType: String?,
    val monthlyRate: Double,
    val setupFee: Double,
    val smsRateInbound: Double?,
    val smsRateOutbound: Double?,
    val voiceRateInbound: Double?,
    val voiceRateOutbound: Double?,
    val allocationDate: String?,
    val expiryDate: String?,
    val autoRenew: Boolean,
    val tags: List<String>,
    val notes: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: NumberDto): NumberEntity = NumberEntity(
            id = dto.id,
            phoneNumber = dto.phoneNumber,
            country = dto.country,
            countryCode = dto.countryCode,
            operator = dto.operator,
            numberType = dto.numberType,
            status = dto.status,
            assignedToId = dto.assignedTo?.id,
            assignedToName = dto.assignedTo?.name,
            assignedToType = dto.assignedTo?.type,
            monthlyRate = dto.monthlyRate,
            setupFee = dto.setupFee,
            smsRateInbound = dto.smsRateInbound,
            smsRateOutbound = dto.smsRateOutbound,
            voiceRateInbound = dto.voiceRateInbound,
            voiceRateOutbound = dto.voiceRateOutbound,
            allocationDate = dto.allocationDate,
            expiryDate = dto.expiryDate,
            autoRenew = dto.autoRenew,
            tags = dto.tags,
            notes = dto.notes,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "sms_logs",
    indices = [Index("direction"), Index("status"), Index("agent_id"), Index("sent_at")])
data class SmsLogEntity(
    @PrimaryKey val id: Long,
    val direction: String,
    val sender: String,
    val recipient: String,
    val content: String,
    val status: EntityStatus,
    val deliveryStatus: String?,
    val sentAt: String?,
    val deliveredAt: String?,
    val failedAt: String?,
    val failureReason: String?,
    val cost: Double?,
    val agentId: Long?,
    val agentName: String?,
    val numberId: Long?,
    val messageId: String?,
    val externalId: String?,
    val createdAt: String
) {
    companion object {
        fun fromDto(dto: SmsLogDto): SmsLogEntity = SmsLogEntity(
            id = dto.id,
            direction = dto.direction,
            sender = dto.sender,
            recipient = dto.recipient,
            content = dto.content,
            status = dto.status,
            deliveryStatus = dto.deliveryStatus,
            sentAt = dto.sentAt,
            deliveredAt = dto.deliveredAt,
            failedAt = dto.failedAt,
            failureReason = dto.failureReason,
            cost = dto.cost,
            agentId = dto.agentId,
            agentName = dto.agentName,
            numberId = dto.numberId,
            messageId = dto.messageId,
            externalId = dto.externalId,
            createdAt = dto.createdAt
        )
    }
}

@Entity(tableName = "inbound_sms",
    indices = [Index("status"), Index("agent_id"), Index("received_at")])
data class InboundSmsEntity(
    @PrimaryKey val id: Long,
    val sender: String,
    val recipient: String,
    val content: String,
    val status: EntityStatus,
    val receivedAt: String,
    val processedAt: String?,
    val sourceIp: String?,
    val destinationNumberId: Long?,
    val destinationNumber: String?,
    val agentId: Long?,
    val agentName: String?,
    val encoding: String?,
    val parts: Int,
    val cost: Double?,
    val metadata: Map<String, String>?
) {
    companion object {
        fun fromDto(dto: InboundSmsDto): InboundSmsEntity = InboundSmsEntity(
            id = dto.id,
            sender = dto.sender,
            recipient = dto.recipient,
            content = dto.content,
            status = dto.status,
            receivedAt = dto.receivedAt,
            processedAt = dto.processedAt,
            sourceIp = dto.sourceIp,
            destinationNumberId = dto.destinationNumberId,
            destinationNumber = dto.destinationNumber,
            agentId = dto.agentId,
            agentName = dto.agentName,
            encoding = dto.encoding,
            parts = dto.parts,
            cost = dto.cost,
            metadata = dto.metadata
        )
    }
}

@Entity(tableName = "test_numbers",
    indices = [Index("status"), Index("assigned_to_id")])
data class TestNumberEntity(
    @PrimaryKey val id: Long,
    val phoneNumber: String,
    val country: String,
    val operator: String?,
    val status: EntityStatus,
    val assignedToId: Long?,
    val assignedToName: String?,
    val assignedToType: String?,
    val lastTestAt: String?,
    val testsCount: Int,
    val successRate: Double,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: TestNumberDto): TestNumberEntity = TestNumberEntity(
            id = dto.id,
            phoneNumber = dto.phoneNumber,
            country = dto.country,
            operator = dto.operator,
            status = dto.status,
            assignedToId = dto.assignedTo?.id,
            assignedToName = dto.assignedTo?.name,
            assignedToType = dto.assignedTo?.type,
            lastTestAt = dto.lastTestAt,
            testsCount = dto.testsCount,
            successRate = dto.successRate,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "test_sms_logs",
    indices = [Index("test_number_id"), Index("status"), Index("sent_at")])
data class TestSmsLogEntity(
    @PrimaryKey val id: Long,
    val testNumberId: Long,
    val testNumber: String,
    val sentAt: String,
    val deliveredAt: String?,
    val status: EntityStatus,
    val latencyMs: Long?,
    val content: String,
    val error: String?
) {
    companion object {
        fun fromDto(dto: TestSmsLogDto): TestSmsLogEntity = TestSmsLogEntity(
            id = dto.id,
            testNumberId = dto.testNumberId,
            testNumber = dto.testNumber,
            sentAt = dto.sentAt,
            deliveredAt = dto.deliveredAt,
            status = dto.status,
            latencyMs = dto.latencyMs,
            content = dto.content,
            error = dto.error
        )
    }
}

@Entity(tableName = "smpp_accounts",
    indices = [Index("system_id", unique = true), Index("status")])
data class SmppAccountEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val systemId: String,
    val password: String?,
    val host: String,
    val port: Int,
    val bindType: com.lox.admin.data.api.BaseModels.BindType,
    val systemType: String?,
    val addressRange: String?,
    val interfaceVersion: Int,
    val addrTon: Int,
    val addrNpi: Int,
    val enquireLinkInterval: Int,
    val maxPendingSubmits: Int,
    val throughputLimit: Int,
    val sslEnabled: Boolean,
    val status: EntityStatus,
    val connectedAt: String?,
    val disconnectedAt: String?,
    val lastError: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: SmppAccountDto): SmppAccountEntity = SmppAccountEntity(
            id = dto.id,
            name = dto.name,
            systemId = dto.systemId,
            password = dto.password,
            host = dto.host,
            port = dto.port,
            bindType = dto.bindType,
            systemType = dto.systemType,
            addressRange = dto.addressRange,
            interfaceVersion = dto.interfaceVersion,
            addrTon = dto.addrTon,
            addrNpi = dto.addrNpi,
            enquireLinkInterval = dto.enquireLinkInterval,
            maxPendingSubmits = dto.maxPendingSubmits,
            throughputLimit = dto.throughputLimit,
            sslEnabled = dto.sslEnabled,
            status = dto.status,
            connectedAt = dto.connectedAt,
            disconnectedAt = dto.disconnectedAt,
            lastError = dto.lastError,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "smpp_sessions",
    indices = [Index("account_id"), Index("state"), Index("connected_at")])
data class SmppSessionEntity(
    @PrimaryKey val id: Long,
    val accountId: Long,
    val accountName: String,
    val sessionId: String,
    val bindType: com.lox.admin.data.api.BaseModels.BindType,
    val sourceIp: String,
    val sourcePort: Int,
    val systemId: String,
    val state: String,
    val connectedAt: String,
    val disconnectedAt: String?,
    val bytesSent: Long,
    val bytesReceived: Long,
    val pdusSent: Long,
    val pdusReceived: Long,
    val lastActivityAt: String,
    val createdAt: String
) {
    companion object {
        fun fromDto(dto: SmppSessionDto): SmppSessionEntity = SmppSessionEntity(
            id = dto.id,
            accountId = dto.accountId,
            accountName = dto.accountName,
            sessionId = dto.sessionId,
            bindType = dto.bindType,
            sourceIp = dto.sourceIp,
            sourcePort = dto.sourcePort,
            systemId = dto.systemId,
            state = dto.state,
            connectedAt = dto.connectedAt,
            disconnectedAt = dto.disconnectedAt,
            bytesSent = dto.bytesSent,
            bytesReceived = dto.bytesReceived,
            pdusSent = dto.pdusSent,
            pdusReceived = dto.pdusReceived,
            lastActivityAt = dto.lastActivityAt,
            createdAt = dto.createdAt
        )
    }
}

@Entity(tableName = "blocked_ips",
    indices = [Index("ip_address", unique = true), Index("is_active"), Index("severity")])
data class BlockedIpEntity(
    @PrimaryKey val id: Long,
    val ipAddress: String,
    val ipVersion: Int,
    val reason: String?,
    val blockedBy: Long,
    val blockedByName: String,
    val severity: com.lox.admin.data.api.BaseModels.Severity,
    val isActive: Boolean,
    val expiresAt: String?,
    val blockedAt: String,
    val unblockedAt: String?,
    val unblockedBy: Long?,
    val unblockedByName: String?,
    val attemptsCount: Int,
    val lastAttemptAt: String?,
    val country: String?,
    val asn: String?,
    val notes: String?
) {
    companion object {
        fun fromDto(dto: BlockedIpDto): BlockedIpEntity = BlockedIpEntity(
            id = dto.id,
            ipAddress = dto.ipAddress,
            ipVersion = dto.ipVersion,
            reason = dto.reason,
            blockedBy = dto.blockedBy,
            blockedByName = dto.blockedByName,
            severity = dto.severity,
            isActive = dto.isActive,
            expiresAt = dto.expiresAt,
            blockedAt = dto.blockedAt,
            unblockedAt = dto.unblockedAt,
            unblockedBy = dto.unblockedBy,
            unblockedByName = dto.unblockedByName,
            attemptsCount = dto.attemptsCount,
            lastAttemptAt = dto.lastAttemptAt,
            country = dto.country,
            asn = dto.asn,
            notes = dto.notes
        )
    }
}

@Entity(tableName = "firewall_events",
    indices = [Index("event_type"), Index("ip_address"), Index("created_at")])
data class FirewallEventEntity(
    @PrimaryKey val id: Long,
    val eventType: String,
    val ipAddress: String,
    val action: String,
    val ruleId: Long?,
    val ruleName: String?,
    val severity: com.lox.admin.data.api.BaseModels.Severity,
    val details: Map<String, String>?,
    val requestPath: String?,
    val requestMethod: String?,
    val userAgent: String?,
    val country: String?,
    val asn: String?,
    val createdAt: String
) {
    companion object {
        fun fromDto(dto: FirewallEventDto): FirewallEventEntity = FirewallEventEntity(
            id = dto.id,
            eventType = dto.eventType,
            ipAddress = dto.ipAddress,
            action = dto.action,
            ruleId = dto.ruleId,
            ruleName = dto.ruleName,
            severity = dto.severity,
            details = dto.details,
            requestPath = dto.requestPath,
            requestMethod = dto.requestMethod,
            userAgent = dto.userAgent,
            country = dto.country,
            asn = dto.asn,
            createdAt = dto.createdAt
        )
    }
}

@Entity(tableName = "payout_rates",
    indices = [Index("country"), Index("status")])
data class PayoutRateEntity(
    @PrimaryKey val id: Long,
    val country: String,
    val operator: String?,
    val numberType: String,
    val ratePerSms: Double,
    val ratePerMinute: Double?,
    val currency: String,
    val minVolume: Int,
    val maxVolume: Int?,
    val effectiveFrom: String,
    val effectiveTo: String?,
    val status: EntityStatus,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: PayoutRateDto): PayoutRateEntity = PayoutRateEntity(
            id = dto.id,
            country = dto.country,
            operator = dto.operator,
            numberType = dto.numberType,
            ratePerSms = dto.ratePerSms,
            ratePerMinute = dto.ratePerMinute,
            currency = dto.currency,
            minVolume = dto.minVolume,
            maxVolume = dto.maxVolume,
            effectiveFrom = dto.effectiveFrom,
            effectiveTo = dto.effectiveTo,
            status = dto.status,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "payout_requests",
    indices = [Index("agent_id"), Index("status"), Index("requested_at")])
data class PayoutRequestEntity(
    @PrimaryKey val id: Long,
    val agentId: Long,
    val agentName: String,
    val amount: Double,
    val currency: String,
    val status: PayoutRequestStatus,
    val requestedAt: String,
    val approvedAt: String?,
    val approvedBy: Long?,
    val approvedByName: String?,
    val paidAt: String?,
    val paidBy: Long?,
    val paidByName: String?,
    val rejectedAt: String?,
    val rejectedBy: Long?,
    val rejectedByName: String?,
    val rejectionReason: String?,
    val paymentMethod: String?,
    val paymentDetails: Map<String, String>?,
    val notes: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: PayoutRequestDto): PayoutRequestEntity = PayoutRequestEntity(
            id = dto.id,
            agentId = dto.agentId,
            agentName = dto.agentName,
            amount = dto.amount,
            currency = dto.currency,
            status = dto.status,
            requestedAt = dto.requestedAt,
            approvedAt = dto.approvedAt,
            approvedBy = dto.approvedBy,
            approvedByName = dto.approvedByName,
            paidAt = dto.paidAt,
            paidBy = dto.paidBy,
            paidByName = dto.paidByName,
            rejectedAt = dto.rejectedAt,
            rejectedBy = dto.rejectedBy,
            rejectedByName = dto.rejectedByName,
            rejectionReason = dto.rejectionReason,
            paymentMethod = dto.paymentMethod,
            paymentDetails = dto.paymentDetails,
            notes = dto.notes,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "users",
    indices = [Index("email", unique = true), Index("role"), Index("status")])
data class UserEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val role: UserRole,
    val status: EntityStatus,
    val emailVerifiedAt: String?,
    val lastLoginAt: String?,
    val lastLoginIp: String?,
    val avatar: String?,
    val timezone: String,
    val language: String,
    val permissions: List<String>,
    val agentId: Long?,
    val agentName: String?,
    val clientId: Long?,
    val clientName: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: UserDto): UserEntity = UserEntity(
            id = dto.id,
            name = dto.name,
            email = dto.email,
            phone = dto.phone,
            role = dto.role,
            status = dto.status,
            emailVerifiedAt = dto.emailVerifiedAt,
            lastLoginAt = dto.lastLoginAt,
            lastLoginIp = dto.lastLoginIp,
            avatar = dto.avatar,
            timezone = dto.timezone,
            language = dto.language,
            permissions = dto.permissions,
            agentId = dto.agentId,
            agentName = dto.agentName,
            clientId = dto.clientId,
            clientName = dto.clientName,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "clients",
    indices = [Index("email", unique = true), Index("status"), Index("assigned_agent_id")])
data class ClientEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val company: String?,
    val status: EntityStatus,
    val assignedAgentId: Long?,
    val assignedAgentName: String?,
    val balance: Double,
    val creditLimit: Double,
    val currency: String,
    val notes: String?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: ClientDto): ClientEntity = ClientEntity(
            id = dto.id,
            name = dto.name,
            email = dto.email,
            phone = dto.phone,
            company = dto.company,
            status = dto.status,
            assignedAgentId = dto.assignedAgentId,
            assignedAgentName = dto.assignedAgentName,
            balance = dto.balance,
            creditLimit = dto.creditLimit,
            currency = dto.currency,
            notes = dto.notes,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "registration_requests",
    indices = [Index("status"), Index("role"), Index("requested_at")])
data class RegistrationRequestEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val email: String,
    val phone: String?,
    val company: String?,
    val role: String,
    val status: EntityStatus,
    val requestedAt: String,
    val reviewedAt: String?,
    val reviewedBy: Long?,
    val reviewedByName: String?,
    val rejectionReason: String?,
    val metadata: Map<String, String>?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: RegistrationRequestDto): RegistrationRequestEntity = RegistrationRequestEntity(
            id = dto.id,
            name = dto.name,
            email = dto.email,
            phone = dto.phone,
            company = dto.company,
            role = dto.role,
            status = dto.status,
            requestedAt = dto.requestedAt,
            reviewedAt = dto.reviewedAt,
            reviewedBy = dto.reviewedBy,
            reviewedByName = dto.reviewedByName,
            rejectionReason = dto.rejectionReason,
            metadata = dto.metadata,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "settings",
    indices = [Index("group"), Index("is_public")])
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String,
    val type: String,
    val group: String,
    val label: String,
    val description: String?,
    val isPublic: Boolean,
    val isEditable: Boolean,
    val validation: String?,
    val options: List<String>?,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: SettingDto): SettingEntity = SettingEntity(
            key = dto.key,
            value = dto.value,
            type = dto.type,
            group = dto.group,
            label = dto.label,
            description = dto.description,
            isPublic = dto.isPublic,
            isEditable = dto.isEditable,
            validation = dto.validation,
            options = dto.options,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

@Entity(tableName = "announcements",
    indices = [Index("is_active"), Index("target_audience"), Index("starts_at")])
data class AnnouncementEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val content: String,
    val type: String,
    val targetAudience: String,
    val isPinned: Boolean,
    val isActive: Boolean,
    val startsAt: String?,
    val endsAt: String?,
    val createdBy: Long,
    val createdByName: String,
    val createdAt: String,
    val updatedAt: String
) {
    companion object {
        fun fromDto(dto: AnnouncementDto): AnnouncementEntity = AnnouncementEntity(
            id = dto.id,
            title = dto.title,
            content = dto.content,
            type = dto.type,
            targetAudience = dto.targetAudience,
            isPinned = dto.isPinned,
            isActive = dto.isActive,
            startsAt = dto.startsAt,
            endsAt = dto.endsAt,
            createdBy = dto.createdBy,
            createdByName = dto.createdByName,
            createdAt = dto.createdAt,
            updatedAt = dto.updatedAt
        )
    }
}

// ==================== DAOs ====================
@Dao
interface AgentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(agents: List<AgentEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(agent: AgentEntity)

    @Query("SELECT * FROM agents WHERE id = :id")
    suspend fun getById(id: Long): AgentEntity?

    @Query("SELECT * FROM agents WHERE status = :status ORDER BY created_at DESC")
    suspend fun getByStatus(status: EntityStatus): List<AgentEntity>

    @Query("SELECT * FROM agents ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<AgentEntity>

    @Query("SELECT COUNT(*) FROM agents")
    suspend fun count(): Int

    @Query("DELETE FROM agents")
    suspend fun clear()

    @Query("SELECT * FROM agents WHERE email = :email")
    suspend fun getByEmail(email: String): AgentEntity?
}

@Dao
interface AgentBalanceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(balances: List<AgentBalanceEntity>)

    @Query("SELECT * FROM agent_balances WHERE agent_id = :agentId")
    suspend fun getByAgentId(agentId: Long): AgentBalanceEntity?

    @Query("SELECT * FROM agent_balances ORDER BY agent_name ASC")
    suspend fun getAll(): List<AgentBalanceEntity>

    @Query("DELETE FROM agent_balances")
    suspend fun clear()
}

@Dao
interface NumberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(numbers: List<NumberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(number: NumberEntity)

    @Query("SELECT * FROM numbers WHERE id = :id")
    suspend fun getById(id: Long): NumberEntity?

    @Query("SELECT * FROM numbers WHERE phone_number = :phoneNumber")
    suspend fun getByPhoneNumber(phoneNumber: String): NumberEntity?

    @Query("SELECT * FROM numbers WHERE status = :status ORDER BY created_at DESC")
    suspend fun getByStatus(status: EntityStatus): List<NumberEntity>

    @Query("SELECT * FROM numbers WHERE assigned_to_id = :agentId ORDER BY created_at DESC")
    suspend fun getByAgentId(agentId: Long): List<NumberEntity>

    @Query("SELECT * FROM numbers WHERE country = :country ORDER BY created_at DESC")
    suspend fun getByCountry(country: String): List<NumberEntity>

    @Query("SELECT * FROM numbers ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<NumberEntity>

    @Query("SELECT * FROM numbers WHERE phone_number LIKE :search ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun search(search: String, limit: Int, offset: Int): List<NumberEntity>

    @Query("SELECT COUNT(*) FROM numbers")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM numbers WHERE status = :status")
    suspend fun countByStatus(status: EntityStatus): Int

    @Query("DELETE FROM numbers")
    suspend fun clear()
}

@Dao
interface SmsLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<SmsLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SmsLogEntity)

    @Query("SELECT * FROM sms_logs ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<SmsLogEntity>

    @Query("SELECT * FROM sms_logs WHERE agent_id = :agentId ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByAgentId(agentId: Long, limit: Int, offset: Int): List<SmsLogEntity>

    @Query("SELECT * FROM sms_logs WHERE direction = :direction ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByDirection(direction: String, limit: Int, offset: Int): List<SmsLogEntity>

    @Query("SELECT * FROM sms_logs WHERE status = :status ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByStatus(status: EntityStatus, limit: Int, offset: Int): List<SmsLogEntity>

    @Query("SELECT * FROM sms_logs WHERE date(sent_at) BETWEEN :from AND :to ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByDateRange(from: String, to: String, limit: Int, offset: Int): List<SmsLogEntity>

    @Query("DELETE FROM sms_logs WHERE sent_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)

    @Query("SELECT COUNT(*) FROM sms_logs")
    suspend fun count(): Int
}

@Dao
interface InboundSmsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sms: List<InboundSmsEntity>)

    @Query("SELECT * FROM inbound_sms ORDER BY received_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<InboundSmsEntity>

    @Query("SELECT * FROM inbound_sms WHERE agent_id = :agentId ORDER BY received_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByAgentId(agentId: Long, limit: Int, offset: Int): List<InboundSmsEntity>

    @Query("SELECT * FROM inbound_sms WHERE status = :status ORDER BY received_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByStatus(status: EntityStatus, limit: Int, offset: Int): List<InboundSmsEntity>

    @Query("DELETE FROM inbound_sms WHERE received_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)

    @Query("SELECT COUNT(*) FROM inbound_sms")
    suspend fun count(): Int
}

@Dao
interface TestNumberDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(numbers: List<TestNumberEntity>)

    @Query("SELECT * FROM test_numbers ORDER BY created_at DESC")
    suspend fun getAll(): List<TestNumberEntity>

    @Query("SELECT * FROM test_numbers WHERE status = :status")
    suspend fun getByStatus(status: EntityStatus): List<TestNumberEntity>

    @Query("DELETE FROM test_numbers")
    suspend fun clear()
}

@Dao
interface TestSmsLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<TestSmsLogEntity>)

    @Query("SELECT * FROM test_sms_logs WHERE test_number_id = :testNumberId ORDER BY sent_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByTestNumberId(testNumberId: Long, limit: Int, offset: Int): List<TestSmsLogEntity>

    @Query("DELETE FROM test_sms_logs WHERE sent_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)
}

@Dao
interface SmppAccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<SmppAccountEntity>)

    @Query("SELECT * FROM smpp_accounts ORDER BY created_at DESC")
    suspend fun getAll(): List<SmppAccountEntity>

    @Query("SELECT * FROM smpp_accounts WHERE status = :status")
    suspend fun getByStatus(status: EntityStatus): List<SmppAccountEntity>

    @Query("SELECT * FROM smpp_accounts WHERE system_id = :systemId")
    suspend fun getBySystemId(systemId: String): SmppAccountEntity?

    @Query("DELETE FROM smpp_accounts")
    suspend fun clear()
}

@Dao
interface SmppSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<SmppSessionEntity>)

    @Query("SELECT * FROM smpp_sessions WHERE account_id = :accountId ORDER BY connected_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByAccountId(accountId: Long, limit: Int, offset: Int): List<SmppSessionEntity>

    @Query("SELECT * FROM smpp_sessions WHERE state = :state ORDER BY connected_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByState(state: String, limit: Int, offset: Int): List<SmppSessionEntity>

    @Query("DELETE FROM smpp_sessions WHERE connected_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)
}

@Dao
interface BlockedIpDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspended fun insertAll(ips: List<BlockedIpEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ip: BlockedIpEntity)

    @Query("SELECT * FROM blocked_ips WHERE ip_address = :ipAddress")
    suspend fun getByIpAddress(ipAddress: String): BlockedIpEntity?

    @Query("SELECT * FROM blocked_ips WHERE is_active = :isActive ORDER BY blocked_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByActiveStatus(isActive: Boolean, limit: Int, offset: Int): List<BlockedIpEntity>

    @Query("SELECT * FROM blocked_ips ORDER BY blocked_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<BlockedIpEntity>

    @Query("DELETE FROM blocked_ips WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM blocked_ips")
    suspend fun clear()
}

@Dao
interface FirewallEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<FirewallEventEntity>)

    @Query("SELECT * FROM firewall_events ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<FirewallEventEntity>

    @Query("SELECT * FROM firewall_events WHERE event_type = :eventType ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByEventType(eventType: String, limit: Int, offset: Int): List<FirewallEventEntity>

    @Query("DELETE FROM firewall_events WHERE created_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)
}

@Dao
interface PayoutRateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<PayoutRateEntity>)

    @Query("SELECT * FROM payout_rates ORDER BY country, number_type")
    suspend fun getAll(): List<PayoutRateEntity>

    @Query("SELECT * FROM payout_rates WHERE country = :country AND number_type = :numberType")
    suspend fun getByCountryAndType(country: String, numberType: String): List<PayoutRateEntity>

    @Query("DELETE FROM payout_rates")
    suspend fun clear()
}

@Dao
interface PayoutRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<PayoutRequestEntity>)

    @Query("SELECT * FROM payout_requests ORDER BY requested_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<PayoutRequestEntity>

    @Query("SELECT * FROM payout_requests WHERE agent_id = :agentId ORDER BY requested_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByAgentId(agentId: Long, limit: Int, offset: Int): List<PayoutRequestEntity>

    @Query("SELECT * FROM payout_requests WHERE status = :status ORDER BY requested_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByStatus(status: PayoutRequestStatus, limit: Int, offset: Int): List<PayoutRequestEntity>

    @Query("DELETE FROM payout_requests WHERE requested_at < :cutoffDate")
    suspend fun deleteOldLogs(cutoffDate: String)
}

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = :role ORDER BY created_at DESC")
    suspend fun getByRole(role: UserRole): List<UserEntity>

    @Query("SELECT * FROM users ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<UserEntity>

    @Query("DELETE FROM users")
    suspend fun clear()
}

@Dao
interface ClientDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(clients: List<ClientEntity>)

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getById(id: Long): ClientEntity?

    @Query("SELECT * FROM clients WHERE email = :email")
    suspend fun getByEmail(email: String): ClientEntity?

    @Query("SELECT * FROM clients WHERE assigned_agent_id = :agentId ORDER BY created_at DESC")
    suspend fun getByAgentId(agentId: Long): List<ClientEntity>

    @Query("SELECT * FROM clients ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<ClientEntity>

    @Query("DELETE FROM clients")
    suspend fun clear()
}

@Dao
interface RegistrationRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<RegistrationRequestEntity>)

    @Query("SELECT * FROM registration_requests WHERE status = :status ORDER BY requested_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getByStatus(status: EntityStatus, limit: Int, offset: Int): List<RegistrationRequestEntity>

    @Query("SELECT * FROM registration_requests ORDER BY requested_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<RegistrationRequestEntity>

    @Query("DELETE FROM registration_requests")
    suspend fun clear()
}

@Dao
interface SettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(settings: List<SettingEntity>)

    @Query("SELECT * FROM settings WHERE key = :key")
    suspend fun getByKey(key: String): SettingEntity?

    @Query("SELECT * FROM settings WHERE group = :group ORDER BY label")
    suspend fun getByGroup(group: String): List<SettingEntity>

    @Query("SELECT * FROM settings WHERE is_public = :isPublic ORDER BY group, label")
    suspend fun getPublicSettings(isPublic: Boolean): List<SettingEntity>

    @Query("SELECT * FROM settings ORDER BY group, label")
    suspend fun getAll(): List<SettingEntity>

    @Query("DELETE FROM settings")
    suspend fun clear()
}

@Dao
interface AnnouncementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(announcements: List<AnnouncementEntity>)

    @Query("SELECT * FROM announcements WHERE is_active = :isActive AND target_audience = :audience ORDER BY is_pinned DESC, starts_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getForAudience(isActive: Boolean, audience: String, limit: Int, offset: Int): List<AnnouncementEntity>

    @Query("SELECT * FROM announcements ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getPaged(limit: Int, offset: Int): List<AnnouncementEntity>

    @Query("DELETE FROM announcements")
    suspend fun clear()
}

// ==================== DATABASE ====================
@Database(
    entities = [
        AgentEntity::class,
        AgentBalanceEntity::class,
        NumberEntity::class,
        SmsLogEntity::class,
        InboundSmsEntity::class,
        TestNumberEntity::class,
        TestSmsLogEntity::class,
        SmppAccountEntity::class,
        SmppSessionEntity::class,
        BlockedIpEntity::class,
        FirewallEventEntity::class,
        PayoutRateEntity::class,
        PayoutRequestEntity::class,
        UserEntity::class,
        ClientEntity::class,
        RegistrationRequestEntity::class,
        SettingEntity::class,
        AnnouncementEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class LoxAdminDatabase : RoomDatabase() {
    abstract fun agentDao(): AgentDao
    abstract fun agentBalanceDao(): AgentBalanceDao
    abstract fun numberDao(): NumberDao
    abstract fun smsLogDao(): SmsLogDao
    abstract fun inboundSmsDao(): InboundSmsDao
    abstract fun testNumberDao(): TestNumberDao
    abstract fun testSmsLogDao(): TestSmsLogDao
    abstract fun smppAccountDao(): SmppAccountDao
    abstract fun smppSessionDao(): SmppSessionDao
    abstract fun blockedIpDao(): BlockedIpDao
    abstract fun firewallEventDao(): FirewallEventDao
    abstract fun payoutRateDao(): PayoutRateDao
    abstract fun payoutRequestDao(): PayoutRequestDao
    abstract fun userDao(): UserDao
    abstract fun clientDao(): ClientDao
    abstract fun registrationRequestDao(): RegistrationRequestDao
    abstract fun settingDao(): SettingDao
    abstract fun announcementDao(): AnnouncementDao

    companion object {
        @Volatile
        private var INSTANCE: LoxAdminDatabase? = null

        fun getInstance(context: android.content.Context): LoxAdminDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LoxAdminDatabase::class.java,
                    "lox_admin.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Pre-populate if needed
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}