package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.TransactionRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
  fun getAllTransactions(): Flow<List<TransactionRecord>>

  @Query("SELECT * FROM transactions WHERE type = 'WITHDRAWAL' ORDER BY timestamp DESC")
  fun getWithdrawalTransactions(): Flow<List<TransactionRecord>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionRecord): Long

  @Query("DELETE FROM transactions")
  suspend fun clearAll()
}
