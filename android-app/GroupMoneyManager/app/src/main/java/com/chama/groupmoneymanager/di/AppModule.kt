package com.chama.groupmoneymanager.di

import android.content.Context
import com.chama.groupmoneymanager.data.local.TokenManager
import com.chama.groupmoneymanager.data.remote.*
import com.chama.groupmoneymanager.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)

    @Provides
    @Singleton
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor =
        AuthInterceptor(tokenManager)

    @Provides
    @Singleton
    fun provideOkHttpClient(loggingInterceptor: HttpLoggingInterceptor, authInterceptor: AuthInterceptor): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl("http://192.168.1.114:8081/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService = retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideNestApiService(retrofit: Retrofit): NestApiService = retrofit.create(NestApiService::class.java)

    @Provides
    @Singleton
    fun provideUserApiService(retrofit: Retrofit): UserApiService = retrofit.create(UserApiService::class.java)

    @Provides
    @Singleton
    fun provideContributionApiService(retrofit: Retrofit): ContributionApiService = retrofit.create(ContributionApiService::class.java)

    @Provides
    @Singleton
    fun provideLoanApiService(retrofit: Retrofit): LoanApiService = retrofit.create(LoanApiService::class.java)

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager = TokenManager(context)

    @Provides
    @Singleton
    fun provideAuthRepository(apiService: AuthApiService, tokenManager: TokenManager): AuthRepository =
        AuthRepositoryImpl(apiService, tokenManager)

    @Provides
    @Singleton
    fun provideNestRepository(apiService: NestApiService): NestRepository = NestRepositoryImpl(apiService)

    @Provides
    @Singleton
    fun provideUserRepository(apiService: UserApiService): UserRepository = UserRepositoryImpl(apiService)

    @Provides
    @Singleton
    fun provideContributionRepository(apiService: ContributionApiService): ContributionRepository =
        ContributionRepositoryImpl(apiService)

    @Provides
    @Singleton
    fun provideLoanRepository(apiService: LoanApiService): LoanRepository = LoanRepositoryImpl(apiService)
}