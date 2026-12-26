package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TransactionEntity::class,
        CustomerBalanceEntity::class,
        QuickMenuItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MomsKitchenDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun customerBalanceDao(): CustomerBalanceDao
    abstract fun quickMenuDao(): QuickMenuDao

    companion object {
        @Volatile
        private var INSTANCE: MomsKitchenDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN time TEXT")
            }
        }

        fun getInstance(context: Context): MomsKitchenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MomsKitchenDatabase::class.java,
                    "moms_kitchen.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
