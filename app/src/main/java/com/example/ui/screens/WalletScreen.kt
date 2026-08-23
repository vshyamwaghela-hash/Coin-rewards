package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentMethodType
import com.example.data.model.REDEEM_MILESTONES
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserAccount
import com.example.data.model.WithdrawalMilestone
import com.example.ui.components.MilestoneCard
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GPayBlue
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.PaytmCyan
import com.example.ui.theme.PhonePePurple
import com.example.ui.theme.PlayCodeAmber
import com.example.ui.theme.RubyRed
import com.example.ui.theme.UpiGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
  user: UserAccount?,
  transactions: List<TransactionRecord>,
  onRequestRedeem: (WithdrawalMilestone, PaymentMethodType, String) -> Unit,
  modifier: Modifier = Modifier
) {
  val coins = user?.coinBalance ?: 250L
  val focusManager = LocalFocusManager.current
  var selectedMilestone by remember { mutableStateOf(REDEEM_MILESTONES.first()) }
  var selectedMethod by remember { mutableStateOf(PaymentMethodType.PHONEPE) }
  var accountDetailInput by remember { mutableStateOf("") }
  var selectedHistoryTab by remember { mutableIntStateOf(0) }
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("wallet_screen_content")
  ) {
    // Header
    Text(
      text = "💰 Cash Wallet & Redeem",
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Black,
      color = MaterialTheme.colorScheme.onBackground
    )
    Text(
      text = "Redeem your earned coins directly into PhonePe, Google Pay, UPI, Paytm, or Google Play Redeem Code!",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Total Balance Card (High Density Indigo-Violet Gradient)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .testTag("wallet_balance_overview_card"),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF4F46E5), Color(0xFF6366F1), Color(0xFF7C3AED))
            )
          )
          .padding(18.dp)
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "AVAILABLE COIN BALANCE",
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.85f)
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.MonetizationOn,
                  contentDescription = null,
                  tint = GoldSecondary,
                  modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "$coins",
                  style = MaterialTheme.typography.headlineLarge,
                  fontWeight = FontWeight.Black,
                  color = Color.White
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Coins",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White.copy(alpha = 0.9f)
                )
              }
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = "Total Withdrawn",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.85f),
                  fontSize = 10.sp
                )
                Text(
                  text = "₹${user?.totalWithdrawnRupees ?: 0}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                  color = EmeraldGreen
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // 1. SELECT WITHDRAWAL MILESTONES
    Text(
      text = "🎯 1. Choose Withdrawal Milestone",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )
    Text(
      text = "Tier 1: 1,100 Coins = ₹10 | Tier 2: 10,000 Coins = ₹50 | Tier 3: 30,000 Coins = ₹200",
      style = MaterialTheme.typography.bodySmall,
      fontSize = 11.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(8.dp))

    REDEEM_MILESTONES.forEach { milestone ->
      MilestoneCard(
        milestone = milestone,
        currentCoins = coins,
        isSelected = selectedMilestone == milestone,
        onSelect = { selectedMilestone = milestone },
        modifier = Modifier.padding(vertical = 4.dp)
      )
    }

    Spacer(modifier = Modifier.height(18.dp))

    // 2. SELECT PAYMENT METHOD
    Text(
      text = "💳 2. Select Payment Mode",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 2.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      PaymentMethodType.values().forEach { method ->
        val isSelected = selectedMethod == method
        val methodColor = when (method) {
          PaymentMethodType.PHONEPE -> PhonePePurple
          PaymentMethodType.GPAY -> GPayBlue
          PaymentMethodType.UPI -> UpiGreen
          PaymentMethodType.PAYTM -> PaytmCyan
          PaymentMethodType.REDEEM_CODE -> PlayCodeAmber
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable { 
              focusManager.clearFocus()
              selectedMethod = method 
            }
            .background(
              if (isSelected) methodColor.copy(alpha = 0.12f)
              else MaterialTheme.colorScheme.surface
            )
            .border(
              width = if (isSelected) 2.dp else 1.dp,
              color = if (isSelected) methodColor else BorderLight,
              shape = RoundedCornerShape(12.dp)
            )
            .padding(vertical = 8.dp, horizontal = 2.dp)
            .testTag("payment_method_${method.name}"),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = when (method) {
                PaymentMethodType.PHONEPE -> "🟣"
                PaymentMethodType.GPAY -> "🔵"
                PaymentMethodType.UPI -> "🟢"
                PaymentMethodType.PAYTM -> "🔷"
                PaymentMethodType.REDEEM_CODE -> "🎟️"
              },
              fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = method.displayName,
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.sp,
              fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
              color = if (isSelected) methodColor else MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3. ENTER ACCOUNT DETAILS & SUBMIT
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
        .testTag("payout_form_card"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text(
          text = "Enter ${selectedMethod.inputLabel}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = accountDetailInput,
          onValueChange = { accountDetailInput = it },
          placeholder = { Text(selectedMethod.inputPlaceholder, fontSize = 12.sp) },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("payout_account_input"),
          shape = RoundedCornerShape(12.dp),
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done,
            keyboardType = if (selectedMethod == PaymentMethodType.REDEEM_CODE) KeyboardType.Email else KeyboardType.Text
          ),
          keyboardActions = KeyboardActions(
            onDone = { focusManager.clearFocus() }
          )
        )

        Spacer(modifier = Modifier.height(12.dp))

        val isEligible = coins >= selectedMilestone.requiredCoins

        Button(
          onClick = {
            focusManager.clearFocus()
            onRequestRedeem(selectedMilestone, selectedMethod, accountDetailInput)
            accountDetailInput = ""
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("submit_redeem_button"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isEligible) IndigoPrimary else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (isEligible) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
          )
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.AccountBalanceWallet,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isEligible)
                "Redeem ₹${selectedMilestone.rupeesAmount} to ${selectedMethod.displayName}"
              else
                "Need ${selectedMilestone.requiredCoins - coins} more coins to Redeem",
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // 4. TRANSACTION & WITHDRAWAL HISTORY
    Text(
      text = "📜 Transaction History",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface
    )

    Spacer(modifier = Modifier.height(8.dp))

    TabRow(
      selectedTabIndex = selectedHistoryTab,
      containerColor = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
    ) {
      Tab(
        selected = selectedHistoryTab == 0,
        onClick = { selectedHistoryTab = 0 },
        text = { Text("All Transactions", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedHistoryTab == 1,
        onClick = { selectedHistoryTab = 1 },
        text = { Text("Withdrawals Only", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
    }

    Spacer(modifier = Modifier.height(10.dp))

    val filteredList = if (selectedHistoryTab == 1) {
      transactions.filter { it.type == TransactionType.WITHDRAWAL }
    } else {
      transactions
    }

    if (filteredList.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "No transactions yet. Complete tasks or withdraw rewards to see history!",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 12.sp
        )
      }
    } else {
      filteredList.forEach { record ->
        val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        val dateString = dateFormat.format(Date(record.timestamp))
        val isEarned = record.type == TransactionType.EARNED

        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(14.dp))
            .testTag("tx_item_${record.id}"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(
                    if (isEarned) EmeraldGreen.copy(alpha = 0.12f)
                    else RubyRed.copy(alpha = 0.12f)
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = if (isEarned) "🪙" else "💸",
                  fontSize = 16.sp
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = record.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = dateString,
                  style = MaterialTheme.typography.bodySmall,
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (record.referenceId.isNotBlank()) {
                  Text(
                    text = "Ref: ${record.referenceId}",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = if (isEarned) "+${record.coinAmount} Coins" else "-${record.coinAmount} Coins",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Black,
                color = if (isEarned) EmeraldDark else RubyRed
              )
              if (record.rupeeAmount > 0) {
                Text(
                  text = "₹${record.rupeeAmount}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldDark
                )
              }
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(
                    when (record.status) {
                      TransactionStatus.SUCCESS -> EmeraldGreen.copy(alpha = 0.12f)
                      TransactionStatus.PROCESSING -> GoldPrimary.copy(alpha = 0.15f)
                      TransactionStatus.FAILED -> RubyRed.copy(alpha = 0.12f)
                    }
                  )
                  .padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(
                  text = record.status.name,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  color = when (record.status) {
                    TransactionStatus.SUCCESS -> EmeraldDark
                    TransactionStatus.PROCESSING -> GoldDark
                    TransactionStatus.FAILED -> RubyRed
                  }
                )
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

