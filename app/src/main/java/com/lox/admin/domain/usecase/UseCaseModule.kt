package com.lox.admin.domain.usecase

import com.lox.admin.domain.usecase.*
import dagger.hilt.android.scopes.Singleton
import dagger.Module
import dagger.Provides

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    // All UseCases are @Singleton with @Inject constructor, so Hilt will auto-provide them
    // This module is just for documentation/organization
}