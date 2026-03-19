package com.youkhainda.monetization.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.youkhainda.monetization.data.model.*
import timber.log.Timber

@Database(
    entities = [
        UserEntity::class,
        TransactionEntity::class,
        MicroTaskEntity::class,
        ReferralEntity::class,
        PayoutEntity::class,
        AdCampaignEntity::class,
        DailyEngagementEntity::class,
        LootBoxEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class MonetizationDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun microTaskDao(): MicroTaskDao
    abstract fun referralDao(): ReferralDao
    abstract fun payoutDao(): PayoutDao
    abstract fun adCampaignDao(): AdCampaignDao
    abstract fun dailyEngagementDao(): DailyEngagementDao
    abstract fun lootBoxDao(): LootBoxDao
    abstract fun userSettingsDao(): UserSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: MonetizationDatabase? = null

        fun getInstance(context: Context): MonetizationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MonetizationDatabase::class.java,
                    "monetization_database"
                )
                    .addMigrations(MIGRATION_EMPTY_1)
                    .fallbackToDestructiveMigration()
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .enableMultiInstanceInvalidation()
                    .build()

                INSTANCE = instance
                instance
            }
        }

        /**
         * Migration placeholder for future database schema updates
         * When updating database version, create new migration:
         * val MIGRATION_1_2 = object : Migration(1, 2) {
         *     override fun migrate(db: SupportSQLiteDatabase) {
         *         db.execSQL("ALTER TABLE users ADD COLUMN new_field TEXT")
         *     }
         * }
         */
        private val MIGRATION_EMPTY_1 = object : Migration(0, 1) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Initial schema creation happens automatically
                Timber.d("Database migration completed")
            }
        }
    }
}
