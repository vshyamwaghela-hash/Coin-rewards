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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppOffer
import com.example.data.model.REDEEM_MILESTONES
import com.example.data.model.UserAccount
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.RosePink
import com.example.ui.theme.RubyRed

@Composable
fun HomeScreen(
  user: UserAccount?,
  appOffers: List<AppOffer>,
  onInstagramToggle: () -> Unit,
  onDailyCheckIn: () -> Unit,
  onNavigateToGames: () -> Unit,
  onNavigateToQuiz: () -> Unit,
  onNavigateToTasks: () -> Unit,
  onNavigateToAds: () -> Unit,
  onNavigateToWallet: () -> Unit,
  onStartAppTask: (String) -> Unit,
  downloadingOfferId: String?,
  downloadProgress: Float,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()
  val coins = user?.coinBalance ?: 250L

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("home_screen_content")
  ) {
    // 1. HERO BALANCE & MILESTONE BANNER (High Density Indigo-Violet Gradient)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .clickable { onNavigateToWallet() }
        .testTag("home_hero_wallet_card"),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                text = "YOUR WALLET BALANCE",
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

            Button(
              onClick = onNavigateToWallet,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = IndigoPrimary
              ),
              modifier = Modifier.testTag("withdraw_shortcut_button")
            ) {
              Text(
                text = "Withdraw",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Target Milestone Bar: Milestone 1 is ₹10 (1100 coins)
          val nextMilestone = REDEEM_MILESTONES.firstOrNull { coins < it.requiredCoins }
            ?: REDEEM_MILESTONES.last()
          val progress = (coins.toFloat() / nextMilestone.requiredCoins).coerceIn(0f, 1f)

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.18f))
              .padding(12.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Next Target: ₹${nextMilestone.rupeesAmount} Cash Payout",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "$coins / ${nextMilestone.requiredCoins} Coins",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { progress },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
              color = GoldSecondary,
              trackColor = Color.White.copy(alpha = 0.25f)
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 2. INSTAGRAM SPECIAL TASK (540 COINS REWARD & UNFOLLOW DEDUCTION)
    val isInstaFollowed = user?.isInstagramFollowed == true
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(
          width = 1.dp,
          color = if (isInstaFollowed) EmeraldGreen.copy(alpha = 0.4f) else Color(0xFFF472B6),
          shape = RoundedCornerShape(18.dp)
        )
        .testTag("instagram_task_card"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(
        containerColor = if (isInstaFollowed) EmeraldGreen.copy(alpha = 0.08f)
        else Color(0xFFFDF2F8)
      ),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  Brush.linearGradient(
                    listOf(Color(0xFF833AB4), Color(0xFFFD1D1D), Color(0xFFF77737))
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              Text(text = "📸", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Follow on Instagram",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Reward: +540 Coins instantly",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isInstaFollowed) EmeraldGreen else Color(0xFFDB2777)
              )
            }
          }

          // Follow / Unfollow Button
          Button(
            onClick = onInstagramToggle,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isInstaFollowed) MaterialTheme.colorScheme.surfaceVariant
              else Color(0xFFDB2777),
              contentColor = if (isInstaFollowed) RubyRed else Color.White
            ),
            modifier = Modifier.testTag("instagram_action_button")
          ) {
            if (isInstaFollowed) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Following",
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Following", fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            } else {
              Text("Follow (+540)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Warning / Status Note
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(
              if (isInstaFollowed) EmeraldGreen.copy(alpha = 0.1f)
              else RubyRed.copy(alpha = 0.08f)
            )
            .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
          Icon(
            imageVector = if (isInstaFollowed) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = if (isInstaFollowed) EmeraldGreen else RubyRed,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = if (isInstaFollowed)
              "You earned +540 coins! If you unfollow, 540 coins will be deducted."
            else
              "Earn 540 coins now. Note: Unfollowing will deduct 540 coins.",
            style = MaterialTheme.typography.bodySmall,
            fontSize = 10.sp,
            color = if (isInstaFollowed) EmeraldGreen else RubyRed,
            fontWeight = FontWeight.Medium
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3. DAILY LOGIN STREAK REWARD
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
        .clickable { onDailyCheckIn() }
        .testTag("daily_checkin_card"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(Color(0xFFFF7043).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.LocalFireDepartment,
              contentDescription = "Streak",
              tint = Color(0xFFFF7043),
              modifier = Modifier.size(22.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Daily Login Streak",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Day ${user?.dailyCheckInStreak ?: 1} Streak (+60 - 200 Coins)",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Button(
          onClick = onDailyCheckIn,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFFBEB),
            contentColor = Color(0xFF92400E)
          ),
          modifier = Modifier
            .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
            .testTag("claim_daily_button")
        ) {
          Text("Claim", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // 4. QUICK GAMES & QUIZ SECTION (High Density 2-Column Grid)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "🎮 Play Games & Quizzes",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "View All",
        style = MaterialTheme.typography.labelMedium,
        color = IndigoPrimary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clickable { onNavigateToGames() }
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Real Cricket Go Game Card
      Card(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(16.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
          .clickable { onNavigateToGames() }
          .testTag("cricket_game_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(EmeraldGreen.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Text("🏏", fontSize = 18.sp)
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Real Cricket Go",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Hit 4s & 6s (+120 Coins)",
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = EmeraldGreen,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      // Quiz Master Card
      Card(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(16.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
          .clickable { onNavigateToQuiz() }
          .testTag("quiz_hub_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(IndigoPrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
          ) {
            Text("🧠", fontSize = 18.sp)
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Live Quiz Arena",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "GK & Tech (+100 Coins)",
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = IndigoPrimary,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    // 5. DOWNLOAD APPS & OFFERS
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "📱 Download & Earn Tasks",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "See All",
        style = MaterialTheme.typography.labelMedium,
        color = IndigoPrimary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.clickable { onNavigateToTasks() }
      )
    }

    Spacer(modifier = Modifier.height(8.dp))

    // App Offers List Preview
    appOffers.take(3).forEach { offer ->
      val isDownloading = downloadingOfferId == offer.id
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clip(RoundedCornerShape(16.dp))
          .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
          .testTag("offer_card_${offer.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(10.dp))
                  .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
              ) {
                Text(text = offer.iconEmoji, fontSize = 20.sp)
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = offer.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "${offer.developer} • ${offer.appSize}",
                  style = MaterialTheme.typography.bodySmall,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            if (offer.isCompleted) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(EmeraldGreen.copy(alpha = 0.12f))
                  .padding(horizontal = 8.dp, vertical = 5.dp)
              ) {
                Text(
                  text = "Claimed ✓",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = EmeraldGreen,
                  fontSize = 11.sp
                )
              }
            } else if (isDownloading) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(GoldPrimary.copy(alpha = 0.15f))
                  .padding(horizontal = 8.dp, vertical = 5.dp)
              ) {
                Text(
                  text = "Installing...",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = GoldDark,
                  fontSize = 11.sp
                )
              }
            } else {
              Button(
                onClick = { onStartAppTask(offer.id) },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = IndigoPrimary,
                  contentColor = Color.White
                ),
                modifier = Modifier.testTag("install_btn_${offer.id}")
              ) {
                Text(
                  text = "+${offer.rewardCoins}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          if (isDownloading) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
              progress = { downloadProgress },
              modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
              color = GoldPrimary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 6. WATCH ADS SHORTCUT BANNER (High Density Amber/Yellow Action Card)
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(18.dp))
        .clickable { onNavigateToAds() }
        .testTag("watch_ads_banner_home"),
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f)
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(Color(0xFFFEF3C7)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Play Ads",
              tint = Color(0xFFB45309),
              modifier = Modifier.size(24.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Watch Sponsored Ads",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF92400E)
            )
            Text(
              text = "Gemini, ChatGPT, L'Oréal (+120 Coins/ad)",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = Color(0xFFB45309)
            )
          }
        }
        Icon(
          imageVector = Icons.Default.ArrowForward,
          contentDescription = null,
          tint = Color(0xFF92400E),
          modifier = Modifier.size(18.dp)
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
  }
}

