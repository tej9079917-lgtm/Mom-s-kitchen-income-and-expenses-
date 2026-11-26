package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TransactionEntity::class,
        CustomerBalanceEntity::class,
        QuickMenuItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MomsKitchenDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun customerBalanceDao(): CustomerBalanceDao
    abstract fun quickMenuDao(): QuickMenuDao

    companion object {
        @Volatile
        private var INSTANCE: MomsKitchenDatabase? = null

        fun getInstance(context: Context): MomsKitchenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MomsKitchenDatabase::class.java,
                    "moms_kitchen.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
