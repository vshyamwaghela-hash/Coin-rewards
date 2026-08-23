package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
  EARNED,
  WITHDRAWAL
}

enum class TransactionStatus {
  SUCCESS,
  PROCESSING,
  FAILED
}

@Entity(tableName = "transactions")
data class TransactionRecord(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val description: String,
  val type: TransactionType,
  val coinAmount: Long,
  val rupeeAmount: Long = 0L,
  val paymentMethod: String = "",
  val accountDetail: String = "",
  val status: TransactionStatus = TransactionStatus.SUCCESS,
  val referenceId: String = "",
  val timestamp: Long = System.currentTimeMillis()
)
