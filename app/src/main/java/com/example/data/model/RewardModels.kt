package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class AppOffer(
  val id: String,
  val title: String,
  val developer: String,
  val category: String,
  val rewardCoins: Long,
  val description: String,
  val badgeText: String,
  val isCompleted: Boolean = false,
  val appSize: String = "45 MB",
  val iconEmoji: String = "🚀"
)

data class AdOffer(
  val id: String,
  val brandName: String,
  val tagLine: String,
  val rewardCoins: Long,
  val durationSeconds: Int,
  val bannerTitle: String,
  val category: String,
  val videoDescription: String,
  val highlightColorHex: Long = 0xFF4F46E5
)

enum class PaymentMethodType(val displayName: String, val inputPlaceholder: String, val inputLabel: String) {
  PHONEPE("PhonePe", "e.g. 9876543210@ybl or mobile number", "PhonePe Number / VPA"),
  GPAY("Google Pay", "e.g. name@okaxis / 9876543210", "Google Pay UPI ID / Phone"),
  UPI("Any UPI ID", "e.g. yourname@okhdfcbank", "UPI Virtual Payment Address"),
  PAYTM("Paytm Wallet / UPI", "e.g. 9876543210 or name@paytm", "Paytm Mobile / UPI ID"),
  REDEEM_CODE("Play Redeem Code", "e.g. your_email@gmail.com", "Email for Voucher Code")
}

data class WithdrawalMilestone(
  val tierNumber: Int,
  val rupeesAmount: Long,
  val requiredCoins: Long,
  val isPopular: Boolean = false,
  val badge: String = ""
)

val REDEEM_MILESTONES = listOf(
  WithdrawalMilestone(
    tierNumber = 1,
    rupeesAmount = 10L,
    requiredCoins = 1100L,
    isPopular = true,
    badge = "Starter Instant"
  ),
  WithdrawalMilestone(
    tierNumber = 2,
    rupeesAmount = 50L,
    requiredCoins = 10000L,
    isPopular = false,
    badge = "Pro Choice"
  ),
  WithdrawalMilestone(
    tierNumber = 3,
    rupeesAmount = 200L,
    requiredCoins = 30000L,
    isPopular = false,
    badge = "Super Jackpot"
  )
)

data class QuizQuestion(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class QuizCategory(
  val id: String,
  val title: String,
  val subtitle: String,
  val iconEmoji: String,
  val rewardCoins: Long,
  val questions: List<QuizQuestion>
)
