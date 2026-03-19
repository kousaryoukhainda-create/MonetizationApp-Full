package com.youkhainda.monetization.data.remote

import com.youkhainda.monetization.data.model.*
import retrofit2.http.*

interface ApiService {

    // ==================== Authentication ====================

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<AuthResponse>

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): ApiResponse<AuthResponse>

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Header("Authorization") token: String): ApiResponse<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(@Header("Authorization") token: String): ApiResponse<Unit>

    @POST("auth/verify-email")
    suspend fun verifyEmail(
        @Header("Authorization") token: String,
        @Query("code") verificationCode: String
    ): ApiResponse<Unit>

    // ==================== User Profile ====================

    @GET("user/profile")
    suspend fun getUserProfile(@Header("Authorization") token: String): ApiResponse<UserData>

    @PUT("user/profile")
    suspend fun updateUserProfile(
        @Header("Authorization") token: String,
        @Body updates: Map<String, Any>
    ): ApiResponse<UserData>

    @GET("user/profile/image")
    suspend fun uploadProfileImage(
        @Header("Authorization") token: String,
        @Query("image_url") imageUrl: String
    ): ApiResponse<Unit>

    // ==================== Earnings & Balance ====================

    @GET("earnings/balance")
    suspend fun getBalance(@Header("Authorization") token: String): ApiResponse<BalanceData>

    @GET("earnings/summary")
    suspend fun getEarningsSummary(
        @Header("Authorization") token: String,
        @Query("period") period: String = "month" // day, week, month, all
    ): ApiResponse<EarningsSummary>

    @GET("earnings/transactions")
    suspend fun getTransactions(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("type") type: String? = null
    ): ApiResponse<List<TransactionData>>

    // ==================== Micro Tasks ====================

    @GET("tasks/available")
    suspend fun getAvailableTasks(@Header("Authorization") token: String): ApiResponse<List<MicroTaskData>>

    @GET("tasks/completed")
    suspend fun getCompletedTasks(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<MicroTaskData>>

    @POST("tasks/{taskId}/complete")
    suspend fun completeTask(
        @Header("Authorization") token: String,
        @Path("taskId") taskId: String,
        @Body data: Map<String, Any>? = null
    ): ApiResponse<TransactionData>

    @GET("tasks/{taskId}")
    suspend fun getTaskDetails(
        @Header("Authorization") token: String,
        @Path("taskId") taskId: String
    ): ApiResponse<MicroTaskData>

    // ==================== Ads & Engagement ====================

    @POST("ads/report-watched")
    suspend fun reportAdWatched(
        @Header("Authorization") token: String,
        @Body data: AdWatchedReport
    ): ApiResponse<TransactionData>

    @GET("ads/campaigns")
    suspend fun getAdCampaigns(@Header("Authorization") token: String): ApiResponse<List<AdCampaignData>>

    @POST("ads/report-impression")
    suspend fun reportAdImpression(
        @Header("Authorization") token: String,
        @Body data: AdImpressionReport
    ): ApiResponse<Unit>

    @GET("engagement/today")
    suspend fun getTodayEngagement(@Header("Authorization") token: String): ApiResponse<EngagementData>

    @GET("engagement/history")
    suspend fun getEngagementHistory(
        @Header("Authorization") token: String,
        @Query("days") days: Int = 30
    ): ApiResponse<List<EngagementData>>

    // ==================== Referrals ====================

    @GET("referral/code")
    suspend fun getReferralCode(@Header("Authorization") token: String): ApiResponse<ReferralCodeData>

    @GET("referral/earnings")
    suspend fun getReferralEarnings(@Header("Authorization") token: String): ApiResponse<ReferralEarningsData>

    @GET("referral/tree")
    suspend fun getReferralTree(@Header("Authorization") token: String): ApiResponse<List<ReferralData>>

    // ==================== Payouts ====================

    @POST("payouts/request")
    suspend fun requestPayout(
        @Header("Authorization") token: String,
        @Body request: PayoutRequest
    ): ApiResponse<PayoutData>

    @GET("payouts/history")
    suspend fun getPayoutHistory(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<PayoutData>>

    @GET("payouts/{payoutId}")
    suspend fun getPayoutStatus(
        @Header("Authorization") token: String,
        @Path("payoutId") payoutId: String
    ): ApiResponse<PayoutData>

    @GET("payouts/minimum-thresholds")
    suspend fun getMinimumThresholds(@Header("Authorization") token: String): ApiResponse<MinimumThresholdsData>

    // ==================== Gamification ====================

    @GET("gamification/level")
    suspend fun getCurrentLevel(@Header("Authorization") token: String): ApiResponse<LevelData>

    @GET("gamification/streak")
    suspend fun getLoginStreak(@Header("Authorization") token: String): ApiResponse<StreakData>

    @POST("gamification/claim-streak-bonus")
    suspend fun claimStreakBonus(@Header("Authorization") token: String): ApiResponse<TransactionData>

    @GET("gamification/loot-boxes")
    suspend fun getUnclaimedLootBoxes(@Header("Authorization") token: String): ApiResponse<List<LootBoxData>>

    @POST("gamification/loot-boxes/{lootBoxId}/claim")
    suspend fun claimLootBox(
        @Header("Authorization") token: String,
        @Path("lootBoxId") lootBoxId: String
    ): ApiResponse<LootBoxClaimData>

    // ==================== Settings ====================

    @GET("settings")
    suspend fun getSettings(@Header("Authorization") token: String): ApiResponse<SettingsData>

    @PUT("settings")
    suspend fun updateSettings(
        @Header("Authorization") token: String,
        @Body settings: SettingsData
    ): ApiResponse<SettingsData>

    // ==================== Anti-Fraud ====================

    @POST("fraud/report")
    suspend fun reportFraudAttempt(
        @Header("Authorization") token: String,
        @Body data: FraudReportData
    ): ApiResponse<Unit>
}

// ==================== Request/Response Data Classes ====================

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val error: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class BalanceData(
    val totalEarnings: Double,
    val currentBalance: Double,
    val pendingBalance: Double
)

data class EarningsSummary(
    val period: String,
    val totalEarned: Double,
    val adEarnings: Double,
    val taskEarnings: Double,
    val referralEarnings: Double,
    val bonusEarnings: Double
)

data class AdWatchedReport(
    val adId: String,
    val network: String, // ADMOB, APPLOVIN, META
    val duration: Long,
    val timestamp: Long = System.currentTimeMillis()
)

data class AdImpressionReport(
    val campaignId: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class EngagementData(
    val date: Long,
    val screenOnDuration: Long,
    val adsWatched: Int,
    val tasksCompleted: Int,
    val totalEarned: Double
)

data class ReferralCodeData(
    val code: String,
    val createdAt: Long
)

data class ReferralEarningsData(
    val totalEarnings: Double,
    val tier1Earnings: Double,
    val tier2Earnings: Double,
    val activeReferrals: Int
)

data class LevelData(
    val currentLevel: Int,
    val currentXp: Long,
    val requiredXpForNext: Long,
    val xpProgress: Double // 0.0 to 1.0
)

data class StreakData(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastClaimedDate: Long,
    val bonusMultiplier: Double
)

data class LootBoxData(
    val lootBoxId: String,
    val rarity: String,
    val reward: Double,
    val expiresAt: Long
)

data class LootBoxClaimData(
    val reward: Double,
    val rarity: String,
    val message: String
)

data class MinimumThresholdsData(
    val paypal: Double,
    val bankTransfer: Double,
    val crypto: Double,
    val giftCard: Double
)

data class SettingsData(
    val notificationsEnabled: Boolean,
    val adFrequency: String,
    val autoWithdrawal: Boolean,
    val autoWithdrawalThreshold: Double,
    val preferredPayoutMethod: String,
    val darkModeEnabled: Boolean
)

data class FraudReportData(
    val type: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class AdCampaignData(
    val campaignId: String,
    val title: String,
    val rewardAmount: Double,
    val adType: String
)
