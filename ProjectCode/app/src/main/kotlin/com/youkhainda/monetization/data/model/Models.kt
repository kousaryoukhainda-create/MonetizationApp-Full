package com.youkhainda.monetization.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

// ==================== Authentication Models ====================

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("device_id")
    val deviceId: String
)

data class SignupRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("device_id")
    val deviceId: String,
    @SerializedName("referral_code")
    val referralCode: String? = null
)

data class AuthResponse(
    @SerializedName("success")
    val success: Boolean,
    @SerializedName("message")
    val message: String,
    @SerializedName("token")
    val token: String,
    @SerializedName("user")
    val user: UserData
)

// ==================== User Models ====================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val email: String,
    val fullName: String,
    val deviceId: String,
    val profileImageUrl: String? = null,
    val totalEarnings: Double = 0.0,
    val currentBalance: Double = 0.0,
    val level: Int = 1,
    val attentionXp: Long = 0,
    val loginStreak: Int = 0,
    val lastLoginDate: Long = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isVerified: Boolean = false,
    val isBanned: Boolean = false
)

data class UserData(
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("full_name")
    val fullName: String,
    @SerializedName("profile_image_url")
    val profileImageUrl: String? = null,
    @SerializedName("total_earnings")
    val totalEarnings: Double,
    @SerializedName("current_balance")
    val currentBalance: Double,
    @SerializedName("level")
    val level: Int,
    @SerializedName("attention_xp")
    val attentionXp: Long,
    @SerializedName("login_streak")
    val loginStreak: Int,
    @SerializedName("created_at")
    val createdAt: Long
)

// ==================== Transaction Models ====================

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val transactionId: String,
    val userId: String,
    val type: String, // WATCHED_AD, COMPLETED_TASK, REFERRAL_BONUS, WITHDRAWAL
    val amount: Double,
    val description: String,
    val adNetwork: String? = null, // ADMOB, APPLOVIN, META
    val adId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "COMPLETED" // PENDING, COMPLETED, FAILED
)

data class TransactionData(
    @SerializedName("transaction_id")
    val transactionId: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("amount")
    val amount: Double,
    @SerializedName("description")
    val description: String,
    @SerializedName("timestamp")
    val timestamp: Long,
    @SerializedName("status")
    val status: String
)

// ==================== Task/Micro-Task Models ====================

@Entity(tableName = "micro_tasks")
data class MicroTaskEntity(
    @PrimaryKey
    val taskId: String,
    val title: String,
    val description: String,
    val rewardAmount: Double,
    val taskType: String, // WATCH_VIDEO, INSTALL_APP, SIGNUP, SURVEY
    val duration: Long = 0, // in milliseconds
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val payoutStatus: String = "PENDING", // PENDING, COMPLETED, FAILED
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000) // 7 days
)

data class MicroTaskData(
    @SerializedName("task_id")
    val taskId: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("reward_amount")
    val rewardAmount: Double,
    @SerializedName("task_type")
    val taskType: String,
    @SerializedName("duration")
    val duration: Long,
    @SerializedName("expires_at")
    val expiresAt: Long
)

// ==================== Referral Models ====================

@Entity(tableName = "referrals")
data class ReferralEntity(
    @PrimaryKey
    val referralId: String,
    val referrerId: String,
    val referredUserId: String,
    val tier: Int = 1, // 1st level, 2nd level, etc.
    val commissionPercentage: Double = 10.0,
    val totalEarned: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

data class ReferralData(
    @SerializedName("referral_id")
    val referralId: String,
    @SerializedName("referrer_id")
    val referrerId: String,
    @SerializedName("referred_user_id")
    val referredUserId: String,
    @SerializedName("total_earned")
    val totalEarned: Double,
    @SerializedName("tier")
    val tier: Int
)

// ==================== Payout Models ====================

@Entity(tableName = "payouts")
data class PayoutEntity(
    @PrimaryKey
    val payoutId: String,
    val userId: String,
    val amount: Double,
    val payoutMethod: String, // PAYPAL, BANK_TRANSFER, CRYPTO, GIFT_CARD
    val payoutAddress: String?, // Email, bank account, wallet address
    val status: String = "PENDING", // PENDING, PROCESSING, COMPLETED, FAILED
    val requestedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val transactionHash: String? = null, // For crypto transactions
    val failureReason: String? = null
)

data class PayoutRequest(
    @SerializedName("amount")
    val amount: Double,
    @SerializedName("payout_method")
    val payoutMethod: String,
    @SerializedName("payout_address")
    val payoutAddress: String
)

data class PayoutData(
    @SerializedName("payout_id")
    val payoutId: String,
    @SerializedName("amount")
    val amount: Double,
    @SerializedName("status")
    val status: String,
    @SerializedName("requested_at")
    val requestedAt: Long,
    @SerializedName("completed_at")
    val completedAt: Long? = null
)

// ==================== Ad Models ====================

@Entity(tableName = "ad_campaigns")
data class AdCampaignEntity(
    @PrimaryKey
    val campaignId: String,
    val title: String,
    val description: String,
    val rewardAmount: Double,
    val network: String, // ADMOB, APPLOVIN, META
    val adType: String, // REWARDED_VIDEO, BANNER, INTERSTITIAL
    val isActive: Boolean = true,
    val minImpressions: Int = 1,
    val priority: Int = 0,
    val region: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== Engagement Models ====================

@Entity(tableName = "daily_engagement")
data class DailyEngagementEntity(
    @PrimaryKey
    val engagementId: String,
    val userId: String,
    val date: Long, // Timestamp at start of day
    val screenOnDuration: Long = 0, // in milliseconds
    val adsWatched: Int = 0,
    val tasksCompleted: Int = 0,
    val totalEarned: Double = 0.0,
    val streakBonusEarned: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

// ==================== Gamification Models ====================

data class LevelReward(
    @SerializedName("level")
    val level: Int,
    @SerializedName("required_xp")
    val requiredXp: Long,
    @SerializedName("ad_rate_multiplier")
    val adRateMultiplier: Double
)

@Entity(tableName = "loot_boxes")
data class LootBoxEntity(
    @PrimaryKey
    val lootBoxId: String,
    val userId: String,
    val rarity: String, // COMMON, RARE, EPIC, LEGENDARY
    val reward: Double,
    val claimedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000) // 30 days
)

// ==================== Settings Models ====================

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
    val userId: String,
    val notificationsEnabled: Boolean = true,
    val adFrequency: String = "MEDIUM", // LOW, MEDIUM, HIGH
    val autoWithdrawal: Boolean = false,
    val autoWithdrawalThreshold: Double = 5.0,
    val preferredPayoutMethod: String = "PAYPAL",
    val darkModeEnabled: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
