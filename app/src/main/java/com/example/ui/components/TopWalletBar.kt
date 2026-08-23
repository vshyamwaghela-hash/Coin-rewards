package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSecondary

val AVATAR_EMOJIS = listOf("👑", "⚡", "🦁", "🎯", "🔥", "🚀")

@Composable
fun TopWalletBar(
  user: UserAccount?,
  onWalletClick: () -> Unit,
  onProfileClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val avatar = AVATAR_EMOJIS.getOrElse(user?.avatarIndex ?: 0) { "👑" }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("top_wallet_bar"),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    shadowElevation = 2.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // User Profile Chip (High Density Compact Pill)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(20.dp))
          .clickable { onProfileClick() }
          .background(MaterialTheme.colorScheme.surfaceVariant)
          .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
          .testTag("profile_header_chip")
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(IndigoPrimary, IndigoSecondary))
            ),
          contentAlignment = Alignment.Center
        ) {
          Text(text = avatar, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = user?.userName ?: "Player",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.LocalFireDepartment,
              contentDescription = "Streak",
              tint = Color(0xFFFF7043),
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = "${user?.dailyCheckInStreak ?: 1} Day Streak",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // High Density Coin Capsule Pill Badge
      val infiniteTransition = rememberInfiniteTransition(label = "pulse")
      val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
          animation = tween(1000, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse
        ),
        label = "coin_scale"
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .scale(scale)
          .clip(RoundedCornerShape(20.dp))
          .clickable { onWalletClick() }
          .background(Color(0xFFFFFBEB))
          .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(20.dp))
          .padding(horizontal = 12.dp, vertical = 7.dp)
          .testTag("wallet_badge_button")
      ) {
        Icon(
          imageVector = Icons.Default.MonetizationOn,
          contentDescription = "Coin Balance",
          tint = GoldDark,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text = "${user?.coinBalance ?: 250}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Black,
          color = Color(0xFF92400E)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
          text = "Coins",
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFB45309)
        )
      }
    }
  }
}

