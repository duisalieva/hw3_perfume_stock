package com.example.perfumestockmanager.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL

@Database(
    entities = [
        PerfumeEntity::class,
        DecantTransactionEntity::class,
        MarketProductEntity::class
    ],
    version = 3
)
abstract class PerfumeDatabase : RoomDatabase() {

    abstract fun perfumeDao(): PerfumeDao
    abstract fun transactionDao(): TransactionDao
    abstract fun marketDao(): MarketDao

    companion object {
        @Volatile
        private var INSTANCE: PerfumeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `market_products` (
                        `id` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `price` REAL NOT NULL,
                        `rating` REAL NOT NULL,
                        `stock` INTEGER NOT NULL,
                        `brand` TEXT,
                        `thumbnail` TEXT NOT NULL,
                        `lastUpdatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override suspend fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "ALTER TABLE `perfumes` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''"
                )
                connection.execSQL(
                    "ALTER TABLE `perfumes` ADD COLUMN `remoteId` TEXT NOT NULL DEFAULT ''"
                )
                connection.execSQL(
                    "ALTER TABLE `decant_transactions` ADD COLUMN `ownerUid` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        fun getDatabase(context: Context): PerfumeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder<PerfumeDatabase>(
                    context.applicationContext,
                    "perfume_database"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
