package com.lox.admin.data.repository

import com.lox.admin.data.repository.AgentRepositoryImpl
import com.lox.admin.data.repository.AuthRepositoryImpl
import com.lox.admin.data.repository.FirewallRepositoryImpl
import com.lox.admin.data.repository.NumberRepositoryImpl
import com.lox.admin.data.repository.PayoutRepositoryImpl
import com.lox.admin.data.repository.ReportRepositoryImpl
import com.lox.admin.data.repository.SettingsRepositoryImpl
import com.lox.admin.data.repository.SmsRepositoryImpl
import com.lox.admin.data.repository.SmppRepositoryImpl
import com.lox.admin.data.repository.UserRepositoryImpl
import com.lox.admin.domain.repository.*
import dagger.hilt.android.scopes.Singleton
import dagger.Module
import dagger.Provides

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides
    @Singleton
    fun provideAgentRepository(impl: AgentRepositoryImpl): AgentRepository = impl

    @Provides
    @Singleton
    fun provideNumberRepository(impl: NumberRepositoryImpl): NumberRepository = impl

    @Provides
    @Singleton
    fun provideSmsRepository(impl: SmsRepositoryImpl): SmsRepository = impl

    @Provides
    @Singleton
    fun provideSmppRepository(impl: SmppRepositoryImpl): SmppRepository = impl

    @Provides
    @Singleton
    fun provideFirewallRepository(impl: FirewallRepositoryImpl): FirewallRepository = impl

    @Provides
    @Singleton
    fun provideReportRepository(impl: ReportRepositoryImpl): ReportRepository = impl

    @Provides
    @Singleton
    fun providePayoutRepository(impl: PayoutRepositoryImpl): PayoutRepository = impl

    @Provides
    @Singleton
    fun provideUserRepository(impl: UserRepositoryImpl): UserRepository = impl

    @Provides
    @Singleton
    fun provideSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository = impl
}