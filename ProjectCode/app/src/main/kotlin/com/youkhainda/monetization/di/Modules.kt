package com.youkhainda.monetization.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.okhttp3.OkHttpClient
import com.squareup.okhttp3.logging.HttpLoggingInterceptor
import com.youkhainda.monetization.BuildConfig
import com.youkhainda.monetization.data.local.MonetizationDatabase
import com.youkhainda.monetization.data.remote.ApiService
import com.youkhainda.monetization.data.remote.AuthInterceptor
import com.youkhainda.monetization.data.remote.NetworkResponseInterceptor
import com.youkhainda.monetization.data.remote.SecurityHeaderInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private const val PREFERENCES_NAME = "monetization_preferences"
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_NAME,
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, PREFERENCES_NAME))
    }
)

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Singleton
    @Provides
    fun provideMonetizationDatabase(@ApplicationContext context: Context): MonetizationDatabase {
        return MonetizationDatabase.getInstance(context)
    }

    @Singleton
    @Provides
    fun provideUserDao(database: MonetizationDatabase) = database.userDao()

    @Singleton
    @Provides
    fun provideTransactionDao(database: MonetizationDatabase) = database.transactionDao()

    @Singleton
    @Provides
    fun provideMicroTaskDao(database: MonetizationDatabase) = database.microTaskDao()

    @Singleton
    @Provides
    fun provideReferralDao(database: MonetizationDatabase) = database.referralDao()

    @Singleton
    @Provides
    fun providePayoutDao(database: MonetizationDatabase) = database.payoutDao()

    @Singleton
    @Provides
    fun provideAdCampaignDao(database: MonetizationDatabase) = database.adCampaignDao()

    @Singleton
    @Provides
    fun provideDailyEngagementDao(database: MonetizationDatabase) = database.dailyEngagementDao()

    @Singleton
    @Provides
    fun provideLootBoxDao(database: MonetizationDatabase) = database.lootBoxDao()

    @Singleton
    @Provides
    fun provideUserSettingsDao(database: MonetizationDatabase) = database.userSettingsDao()
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Singleton
    @Provides
    fun provideOkHttpClient(@ApplicationContext context: Context): OkHttpClient {
        val logging = HttpLoggingInterceptor { message ->
            Timber.tag("OkHttp").d(message)
        }.apply {
            setLevel(
                if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BODY
                } else {
                    HttpLoggingInterceptor.Level.BASIC
                }
            )
        }

        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(context))
            .addInterceptor(NetworkResponseInterceptor())
            .addInterceptor(SecurityHeaderInterceptor())
            .addInterceptor(logging)
            .retryOnConnectionFailure(true)
            .build()
    }

    @Singleton
    @Provides
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Singleton
    @Provides
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }
}
