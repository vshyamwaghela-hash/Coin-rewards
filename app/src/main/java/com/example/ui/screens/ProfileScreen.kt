package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.UserAccount
import com.example.ui.components.AVATAR_EMOJIS
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSecondary

@Composable
fun ProfileScreen(
  user: UserAccount?,
  onUpdateProfile: (name: String, phone: String, avatarIndex: Int) -> Unit,
  modifier: Modifier = Modifier
) {
  var nameInput by remember(user?.userName) { mutableStateOf(user?.userName ?: "Player_99") }
  var phoneInput by remember(user?.userPhone) { mutableStateOf(user?.userPhone ?: "") }
  var selectedAvatar by remember(user?.avatarIndex) { mutableIntStateOf(user?.avatarIndex ?: 0) }
  var isEditing by remember { mutableStateOf(false) }
  val focusManager = LocalFocusManager.current
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("profile_screen_content")
  ) {
    Text(
      text = "👤 User Profile & Settings",
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Black,
      color = MaterialTheme.colorScheme.onBackground
    )
    Text(
      text = "Manage your account, view lifetime performance and redeem guidelines.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Profile Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .testTag("profile_main_card"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        // Selected Avatar
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(listOf(IndigoSecondary, IndigoPrimary, IndigoDark))
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = AVATAR_EMOJIS.getOrElse(selectedAvatar) { "👑" },
            fontSize = 38.sp
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isEditing) {
          Text(
            text = "Choose Your Avatar",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            AVATAR_EMOJIS.forEachIndexed { index, emoji ->
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .clickable { selectedAvatar = index }
                  .background(
                    if (selectedAvatar == index) GoldPrimary.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surfaceVariant
                  )
                  .border(
                    width = if (selectedAvatar == index) 2.dp else 0.dp,
                    color = if (selectedAvatar == index) GoldPrimary else Color.Transparent,
                    shape = CircleShape
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(text = emoji, fontSize = 20.sp)
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            label = { Text("Display Name") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              imeAction = ImeAction.Next,
              keyboardType = KeyboardType.Text
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = phoneInput,
            onValueChange = { phoneInput = it },
            label = { Text("Mobile Number (Optional)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
              imeAction = ImeAction.Done,
              keyboardType = KeyboardType.Phone
            ),
            keyboardActions = KeyboardActions(
              onDone = { focusManager.clearFocus() }
            ),
            modifier = Modifier.fillMaxWidth()
          )

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = {
              focusManager.clearFocus()
              onUpdateProfile(nameInput, phoneInput, selectedAvatar)
              isEditing = false
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldPrimary,
              contentColor = Color.Black
            ),
            modifier = Modifier.fillMaxWidth().height(48.dp)
          ) {
            Text("Save Profile", fontWeight = FontWeight.Bold)
          }
        } else {
          Text(
            text = user?.userName ?: "Player_99",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black
          )
          if (user?.userPhone?.isNotBlank() == true) {
            Text(
              text = "📱 ${user.userPhone}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = { isEditing = true },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurface
            )
          ) {
            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Edit Profile", fontSize = 12.sp)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Lifetime Stats Grid
    Text(
      text = "📊 Lifetime Achievements",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Card(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text("Total Earned", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text("${user?.totalCoinsEarned ?: 250}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = GoldDark)
          Text("Coins", style = MaterialTheme.typography.labelSmall)
        }
      }
      Card(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text("Withdrawn", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text("₹${user?.totalWithdrawnRupees ?: 0}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = EmeraldGreen)
          Text("Real Cash", style = MaterialTheme.typography.labelSmall)
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // FAQ & RULES ACCORDION CARD
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = IndigoPrimary)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "App Rules & Milestones FAQ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = "• 1st Milestone: 1,100 Coins = ₹10 Instant Withdrawal\n" +
            "• 2nd Milestone: 10,000 Coins = ₹50 Instant Withdrawal\n" +
            "• 3rd Milestone: 30,000 Coins = ₹200 Instant Withdrawal\n" +
            "• Instagram Rule: Following credits +540 coins. If unfollowed, -540 coins are deducted from your balance.\n" +
            "• Supported Payout Modes: PhonePe, Google Pay (GPay), UPI ID, Paytm, Google Play Redeem Code.\n" +
            "• Watch Ads: Watch 15s sponsored ads (Gemini, ChatGPT, L'Oréal) to earn +120 coins each.\n" +
            "• App Tasks: Download & explore ChatGPT, Gemini, Flow, Real Cricket Go, L'Oréal Paris for high coin bonuses.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          lineHeight = 20.sp
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}
