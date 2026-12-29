package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY id ASC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY id ASC")
    suspend fun getAllOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TransactionEntity>)

    @Update
    suspend fun update(item: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<TransactionEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}

@Dao
interface CustomerBalanceDao {
    @Query("SELECT * FROM balances ORDER BY id ASC")
    fun observeAll(): Flow<List<CustomerBalanceEntity>>

    @Query("SELECT * FROM balances ORDER BY id ASC")
    suspend fun getAllOnce(): List<CustomerBalanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CustomerBalanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CustomerBalanceEntity>)

    @Update
    suspend fun update(item: CustomerBalanceEntity)

    @Query("SELECT * FROM balances WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CustomerBalanceEntity?

    @Query("DELETE FROM balances WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM balances")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<CustomerBalanceEntity>) {
        clearAll()
        if (items.isNotEmpty()) {
            insertAll(items)
        }
    }
}

@Dao
interface QuickMenuDao {
    @Query("SELECT * FROM menu_items ORDER BY id ASC")
    fun observeAll(): Flow<List<QuickMenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: QuickMenuItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QuickMenuItemEntity>)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SyncTombstoneDao {
    @Query("SELECT * FROM sync_tombstones")
    suspend fun getAllOnce(): List<SyncTombstoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(tombstone: SyncTombstoneEntity)

    @Query("DELETE FROM sync_tombstones WHERE key = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM sync_tombstones")
    suspend fun clearAll()
}
