package com.lox.admin.data.api

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.lox.admin.util.JsonSerializersModule
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.Singleton
import dagger.Module
import dagger.Provides
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addNetworkInterceptor(loggingInterceptor)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val accessToken = tokenManager.getAccessToken()

        val authorizedRequest = if (accessToken != null) {
            originalRequest.newBuilder()
                .header(ApiConstants.Headers.AUTHORIZATION, "${ApiConstants.Headers.BEARER}$accessToken")
                .header(ApiConstants.Headers.ACCEPT_LANGUAGE, ApiConstants.Headers.ARABIC)
                .build()
        } else {
            originalRequest.newBuilder()
                .header(ApiConstants.Headers.ACCEPT_LANGUAGE, ApiConstants.Headers.ARABIC)
                .build()
        }

        return chain.proceed(authorizedRequest)
    }
}

interface TokenManager {
    fun getAccessToken(): String?
    fun setAccessToken(token: String)
    fun clearToken()
}

class TokenManagerImpl @Inject constructor(
    private val dataStore: android.content.SharedPreferences
) : TokenManager {
    private val TOKEN_KEY = "access_token"

    override fun getAccessToken(): String? = dataStore.getString(TOKEN_KEY, null)

    override fun setAccessToken(token: String) {
        dataStore.edit().putString(TOKEN_KEY, token).apply()
    }

    override fun clearToken() {
        dataStore.edit().remove(TOKEN_KEY).apply()
    }
}