package com.youkhainda.monetization.data.local

import androidx.room.*
import com.youkhainda.monetization.data.model.*
import kotlinx.coroutines.flow.Flow

// ==================== User DAO ====================

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("UPDATE users SET currentBalance = currentBalance + :amount WHERE userId = :userId")
    suspend fun incrementBalance(userId: String, amount: Double)

    @Query("UPDATE users SET attentionXp = attentionXp + :xp, level = :newLevel WHERE userId = :userId")
    suspend fun updateXpAndLevel(userId: String, xp: Long, newLevel: Int)

    @Query("UPDATE users SET loginStreak = :streak, lastLoginDate = :timestamp WHERE userId = :userId")
    suspend fun updateLoginStreak(userId: String, streak: Int, timestamp: Long)
}

// ==================== Transaction DAO ====================

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("SELECT * FROM transactions WHERE transactionId = :transactionId LIMIT 1")
    suspend fun getTransactionById(transactionId: String): TransactionEntity?

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit OFFSET :offset")
    suspend fun getUserTransactions(userId: String, limit: Int = 50, offset: Int = 0): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeUserTransactions(userId: String): Flow<List<TransactionEntity>>

    @Query("SELECT SUM(amount) FROM transactions WHERE userId = :userId AND type = 'WATCHED_AD'")
    suspend fun getTotalAdEarnings(userId: String): Double?

    @Query("SELECT * FROM transactions WHERE userId = :userId AND type IN ('WATCHED_AD', 'COMPLETED_TASK') AND timestamp >= :startDate ORDER BY timestamp DESC")
    suspend fun getEarningsSince(userId: String, startDate: Long): List<TransactionEntity>

    @Query("DELETE FROM transactions WHERE timestamp < :cutoffDate")
    suspend fun deleteOldTransactions(cutoffDate: Long)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)
}

// ==================== Micro Task DAO ====================

@Dao
interface MicroTaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: MicroTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<MicroTaskEntity>)

    @Query("SELECT * FROM micro_tasks WHERE taskId = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: String): MicroTaskEntity?

    @Query("SELECT * FROM micro_tasks WHERE isCompleted = 0 AND expiresAt > :currentTime ORDER BY rewardAmount DESC")
    suspend fun getAvailableTasks(currentTime: Long = System.currentTimeMillis()): List<MicroTaskEntity>

    @Query("SELECT * FROM micro_tasks WHERE isCompleted = 0 AND expiresAt > :currentTime ORDER BY rewardAmount DESC")
    fun observeAvailableTasks(currentTime: Long = System.currentTimeMillis()): Flow<List<MicroTaskEntity>>

    @Query("SELECT * FROM micro_tasks WHERE isCompleted = 1 ORDER BY completedAt DESC LIMIT :limit")
    suspend fun getCompletedTasks(limit: Int = 50): List<MicroTaskEntity>

    @Query("UPDATE micro_tasks SET isCompleted = 1, completedAt = :completedAt, payoutStatus = :status WHERE taskId = :taskId")
    suspend fun completeTask(taskId: String, completedAt: Long, status: String = "COMPLETED")

    @Query("SELECT COUNT(*) FROM micro_tasks WHERE isCompleted = 1")
    suspend fun getCompletedTaskCount(): Int

    @Query("SELECT SUM(rewardAmount) FROM micro_tasks WHERE isCompleted = 1")
    suspend fun getTotalTaskRewards(): Double?

    @Update
    suspend fun updateTask(task: MicroTaskEntity)

    @Delete
    suspend fun deleteTask(task: MicroTaskEntity)
}

// ==================== Referral DAO ====================

@Dao
interface ReferralDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferral(referral: ReferralEntity)

    @Query("SELECT * FROM referrals WHERE referralId = :referralId LIMIT 1")
    suspend fun getReferralById(referralId: String): ReferralEntity?

    @Query("SELECT * FROM referrals WHERE referrerId = :referrerId ORDER BY createdAt DESC")
    suspend fun getReferralsForUser(referrerId: String): List<ReferralEntity>

    @Query("SELECT * FROM referrals WHERE referrerId = :referrerId ORDER BY createdAt DESC")
    fun observeReferralsForUser(referrerId: String): Flow<List<ReferralEntity>>

    @Query("SELECT SUM(totalEarned) FROM referrals WHERE referrerId = :referrerId")
    suspend fun getTotalReferralEarnings(referrerId: String): Double?

    @Query("SELECT COUNT(*) FROM referrals WHERE referrerId = :referrerId AND tier = 1")
    suspend fun getDirectReferralCount(referrerId: String): Int

    @Query("UPDATE referrals SET totalEarned = totalEarned + :amount WHERE referralId = :referralId")
    suspend fun addReferralEarnings(referralId: String, amount: Double)

    @Update
    suspend fun updateReferral(referral: ReferralEntity)

    @Delete
    suspend fun deleteReferral(referral: ReferralEntity)
}

// ==================== Payout DAO ====================

@Dao
interface PayoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayout(payout: PayoutEntity)

    @Query("SELECT * FROM payouts WHERE payoutId = :payoutId LIMIT 1")
    suspend fun getPayoutById(payoutId: String): PayoutEntity?

    @Query("SELECT * FROM payouts WHERE userId = :userId ORDER BY requestedAt DESC")
    suspend fun getPayoutsForUser(userId: String): List<PayoutEntity>

    @Query("SELECT * FROM payouts WHERE userId = :userId ORDER BY requestedAt DESC")
    fun observePayoutsForUser(userId: String): Flow<List<PayoutEntity>>

    @Query("SELECT * FROM payouts WHERE status = :status ORDER BY requestedAt DESC")
    suspend fun getPayoutsByStatus(status: String): List<PayoutEntity>

    @Query("UPDATE payouts SET status = :status, completedAt = :completedAt WHERE payoutId = :payoutId")
    suspend fun updatePayoutStatus(payoutId: String, status: String, completedAt: Long? = null)

    @Query("UPDATE payouts SET transactionHash = :hash WHERE payoutId = :payoutId")
    suspend fun updateTransactionHash(payoutId: String, hash: String)

    @Query("SELECT SUM(amount) FROM payouts WHERE userId = :userId AND status = 'COMPLETED'")
    suspend fun getTotalPayoutAmount(userId: String): Double?

    @Update
    suspend fun updatePayout(payout: PayoutEntity)

    @Delete
    suspend fun deletePayout(payout: PayoutEntity)
}

// ==================== Ad Campaign DAO ====================

@Dao
interface AdCampaignDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: AdCampaignEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(campaigns: List<AdCampaignEntity>)

    @Query("SELECT * FROM ad_campaigns WHERE campaignId = :campaignId LIMIT 1")
    suspend fun getCampaignById(campaignId: String): AdCampaignEntity?

    @Query("SELECT * FROM ad_campaigns WHERE isActive = 1 ORDER BY priority DESC, rewardAmount DESC")
    suspend fun getActiveCampaigns(): List<AdCampaignEntity>

    @Query("SELECT * FROM ad_campaigns WHERE isActive = 1 ORDER BY priority DESC, rewardAmount DESC")
    fun observeActiveCampaigns(): Flow<List<AdCampaignEntity>>

    @Query("SELECT * FROM ad_campaigns WHERE isActive = 1 AND network = :network ORDER BY priority DESC, rewardAmount DESC")
    suspend fun getCampaignsByNetwork(network: String): List<AdCampaignEntity>

    @Update
    suspend fun updateCampaign(campaign: AdCampaignEntity)

    @Delete
    suspend fun deleteCampaign(campaign: AdCampaignEntity)
}

// ==================== Daily Engagement DAO ====================

@Dao
interface DailyEngagementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEngagement(engagement: DailyEngagementEntity)

    @Query("SELECT * FROM daily_engagement WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getEngagementForDate(userId: String, date: Long): DailyEngagementEntity?

    @Query("SELECT * FROM daily_engagement WHERE userId = :userId ORDER BY date DESC LIMIT :days")
    suspend fun getRecentEngagement(userId: String, days: Int = 30): List<DailyEngagementEntity>

    @Query("SELECT SUM(totalEarned) FROM daily_engagement WHERE userId = :userId AND date >= :startDate")
    suspend fun getEarningsBetweenDates(userId: String, startDate: Long): Double?

    @Query("UPDATE daily_engagement SET screenOnDuration = screenOnDuration + :duration, adsWatched = adsWatched + 1, totalEarned = totalEarned + :earned WHERE userId = :userId AND date = :date")
    suspend fun updateAdWatched(userId: String, date: Long, duration: Long, earned: Double)

    @Query("UPDATE daily_engagement SET tasksCompleted = tasksCompleted + 1, totalEarned = totalEarned + :earned WHERE userId = :userId AND date = :date")
    suspend fun updateTaskCompleted(userId: String, date: Long, earned: Double)

    @Update
    suspend fun updateEngagement(engagement: DailyEngagementEntity)
}

// ==================== Loot Box DAO ====================

@Dao
interface LootBoxDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLootBox(lootBox: LootBoxEntity)

    @Query("SELECT * FROM loot_boxes WHERE lootBoxId = :lootBoxId LIMIT 1")
    suspend fun getLootBoxById(lootBoxId: String): LootBoxEntity?

    @Query("SELECT * FROM loot_boxes WHERE userId = :userId AND claimedAt IS NULL ORDER BY createdAt DESC")
    suspend fun getUnclaimedLootBoxes(userId: String): List<LootBoxEntity>

    @Query("SELECT * FROM loot_boxes WHERE userId = :userId AND claimedAt IS NULL ORDER BY createdAt DESC")
    fun observeUnclaimedLootBoxes(userId: String): Flow<List<LootBoxEntity>>

    @Query("UPDATE loot_boxes SET claimedAt = :claimedAt WHERE lootBoxId = :lootBoxId")
    suspend fun claimLootBox(lootBoxId: String, claimedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM loot_boxes WHERE expiresAt < :currentTime")
    suspend fun deleteExpiredLootBoxes(currentTime: Long = System.currentTimeMillis())

    @Update
    suspend fun updateLootBox(lootBox: LootBoxEntity)

    @Delete
    suspend fun deleteLootBox(lootBox: LootBoxEntity)
}

// ==================== Settings DAO ====================

@Dao
interface UserSettingsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: UserSettingsEntity)

    @Query("SELECT * FROM user_settings WHERE userId = :userId LIMIT 1")
    suspend fun getSettingsForUser(userId: String): UserSettingsEntity?

    @Query("SELECT * FROM user_settings WHERE userId = :userId LIMIT 1")
    fun observeSettingsForUser(userId: String): Flow<UserSettingsEntity?>

    @Update
    suspend fun updateSettings(settings: UserSettingsEntity)

    @Delete
    suspend fun deleteSettings(settings: UserSettingsEntity)
}
