package com.lox.admin.data.local

import android.content.Context
import androidx.room.Room
import com.lox.admin.data.local.LoxAdminDatabase.Companion.getInstance
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.Singleton
import dagger.Module
import dagger.Provides

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LoxAdminDatabase {
        return getInstance(context)
    }

    @Provides
    @Singleton
    fun provideAgentDao(database: LoxAdminDatabase): AgentDao = database.agentDao()

    @Provides
    @Singleton
    fun provideAgentBalanceDao(database: LoxAdminDatabase): AgentBalanceDao = database.agentBalanceDao()

    @Provides
    @Singleton
    fun provideNumberDao(database: LoxAdminDatabase): NumberDao = database.numberDao()

    @Provides
    @Singleton
    fun provideSmsLogDao(database: LoxAdminDatabase): SmsLogDao = database.smsLogDao()

    @Provides
    @Singleton
    fun provideInboundSmsDao(database: LoxAdminDatabase): InboundSmsDao = database.inboundSmsDao()

    @Provides
    @Singleton
    fun provideTestNumberDao(database: LoxAdminDatabase): TestNumberDao = database.testNumberDao()

    @Provides
    @Singleton
    fun provideTestSmsLogDao(database: LoxAdminDatabase): TestSmsLogDao = database.testSmsLogDao()

    @Provides
    @Singleton
    fun provideSmppAccountDao(database: LoxAdminDatabase): SmppAccountDao = database.smppAccountDao()

    @Provides
    @Singleton
    fun provideSmppSessionDao(database: LoxAdminDatabase): SmppSessionDao = database.smppSessionDao()

    @Provides
    @Singleton
    fun provideBlockedIpDao(database: LoxAdminDatabase): BlockedIpDao = database.blockedIpDao()

    @Provides
    @Singleton
    fun provideFirewallEventDao(database: LoxAdminDatabase): FirewallEventDao = database.firewallEventDao()

    @Provides
    @Singleton
    fun providePayoutRateDao(database: LoxAdminDatabase): PayoutRateDao = database.payoutRateDao()

    @Provides
    @Singleton
    fun providePayoutRequestDao(database: LoxAdminDatabase): PayoutRequestDao = database.payoutRequestDao()

    @Provides
    @Singleton
    fun provideUserDao(database: LoxAdminDatabase): UserDao = database.userDao()

    @Provides
    @Singleton
    fun provideClientDao(database: LoxAdminDatabase): ClientDao = database.clientDao()

    @Provides
    @Singleton
    fun provideRegistrationRequestDao(database: LoxAdminDatabase): RegistrationRequestDao = database.registrationRequestDao()

    @Provides
    @Singleton
    fun provideSettingDao(database: LoxAdminDatabase): SettingDao = database.settingDao()

    @Provides
    @Singleton
    fun provideAnnouncementDao(database: LoxAdminDatabase): AnnouncementDao = database.announcementDao()
}