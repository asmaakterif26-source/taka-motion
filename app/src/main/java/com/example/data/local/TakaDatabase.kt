package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

class TakaTypeConverters {
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(raw: String): TransactionType =
        runCatching { TransactionType.valueOf(raw) }.getOrDefault(TransactionType.EXPENSE)

    @TypeConverter
    fun fromDebtDirection(dir: DebtDirection): String = dir.name

    @TypeConverter
    fun toDebtDirection(raw: String): DebtDirection =
        runCatching { DebtDirection.valueOf(raw) }.getOrDefault(DebtDirection.TO_RECEIVE)

    @TypeConverter
    fun fromBillingCycle(cycle: BillingCycle): String = cycle.name

    @TypeConverter
    fun toBillingCycle(raw: String): BillingCycle =
        runCatching { BillingCycle.valueOf(raw) }.getOrDefault(BillingCycle.MONTHLY)

    @TypeConverter
    fun fromRepeatFrequency(freq: RepeatFrequency): String = freq.name

    @TypeConverter
    fun toRepeatFrequency(raw: String): RepeatFrequency =
        runCatching { RepeatFrequency.valueOf(raw) }.getOrDefault(RepeatFrequency.MONTHLY)
}

@Database(
    entities = [
        UserProfileEntity::class,
        TransactionEntity::class,
        SavingsGoalEntity::class,
        BillReminderEntity::class,
        DebtRecordEntity::class,
        SubscriptionEntity::class,
        RecurringRuleEntity::class,
        ChatMessageEntity::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(TakaTypeConverters::class)
abstract class TakaDatabase : RoomDatabase() {
    abstract fun takaDao(): TakaDao

    companion object {
        @Volatile
        private var INSTANCE: TakaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bill_reminders` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `dueDayOfMonth` INTEGER NOT NULL,
                        `lastPaidYearMonth` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `debt_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `personName` TEXT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `totalAmount` REAL NOT NULL,
                        `paidAmount` REAL NOT NULL,
                        `dueDateMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `isSettled` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `subscriptions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `price` REAL NOT NULL,
                        `cycle` TEXT NOT NULL,
                        `nextBillingMillis` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `isPaused` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recurring_rules` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `type` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `frequency` TEXT NOT NULL,
                        `nextRunMillis` INTEGER NOT NULL,
                        `isPaused` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chat_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `richCardType` TEXT NOT NULL,
                        `richCardPayload` TEXT NOT NULL,
                        `pendingActionType` TEXT NOT NULL,
                        `pendingActionJson` TEXT NOT NULL,
                        `actionResolved` INTEGER NOT NULL,
                        `timestampMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN deletedAtMillis INTEGER DEFAULT NULL")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `roleTag` TEXT NOT NULL,
                        `avatarColorIndex` INTEGER NOT NULL,
                        `pinEnabled` INTEGER NOT NULL,
                        `pinHash` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `user_profiles` (`id`, `name`, `roleTag`, `avatarColorIndex`, `pinEnabled`, `pinHash`, `createdAtMillis`)
                    VALUES (1, 'My Wallet', '', 0, 0, '', ${System.currentTimeMillis()})
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE transactions ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE savings_goals ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE bill_reminders ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE debt_records ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE recurring_rules ADD COLUMN profileId INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): TakaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TakaDatabase::class.java,
                    "taka_motion_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
