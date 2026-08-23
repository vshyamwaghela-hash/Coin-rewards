package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_account")
data class UserAccount(
  @PrimaryKey val id: Int = 1,
  val userName: String = "LuckyPlayer",
  val userPhone: String = "",
  val avatarIndex: Int = 0,
  val coinBalance: Long = 250L,
  val totalCoinsEarned: Long = 250L,
  val totalWithdrawnRupees: Long = 0L,
  val isInstagramFollowed: Boolean = false,
  val isSignupBonusClaimed: Boolean = true,
  val isChatGptInstalled: Boolean = false,
  val isGeminiInstalled: Boolean = false,
  val isGoogleFlowInstalled: Boolean = false,
  val isRealCricketInstalled: Boolean = false,
  val isLorealInstalled: Boolean = false,
  val adsWatchedCount: Int = 0,
  val lastDailyCheckInDate: Long = 0L,
  val dailyCheckInStreak: Int = 1,
  val gamesPlayedCount: Int = 0,
  val quizzesCompletedCount: Int = 0
)
