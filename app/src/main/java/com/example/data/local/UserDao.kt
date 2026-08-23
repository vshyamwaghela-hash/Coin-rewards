package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
  @Query("SELECT * FROM user_account WHERE id = 1")
  fun getUserAccount(): Flow<UserAccount?>

  @Query("SELECT * FROM user_account WHERE id = 1")
  suspend fun getUserAccountDirect(): UserAccount?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUser(userAccount: UserAccount)

  @Update
  suspend fun updateUser(userAccount: UserAccount)

  @Query("UPDATE user_account SET coinBalance = coinBalance + :coins, totalCoinsEarned = totalCoinsEarned + :coins WHERE id = 1")
  suspend fun addCoins(coins: Long)

  @Query("UPDATE user_account SET coinBalance = CASE WHEN coinBalance >= :coins THEN coinBalance - :coins ELSE 0 END WHERE id = 1")
  suspend fun deductCoins(coins: Long)
}
