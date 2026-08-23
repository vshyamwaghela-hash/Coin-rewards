package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.RubyRed

@Composable
fun GamesScreen(
  user: UserAccount?,
  isCricketPlaying: Boolean,
  cricketRuns: Int,
  cricketBallsRemaining: Int,
  cricketPitchFeedback: String,
  cricketBallPosition: Float,
  onStartCricket: () -> Unit,
  onSwingBat: () -> Unit,
  isSpinning: Boolean,
  spinAngle: Float,
  onSpinWheel: () -> Unit,
  isScratchRevealed: Boolean,
  scratchRewardValue: Long,
  onRevealScratch: () -> Unit,
  onResetScratch: () -> Unit,
  modifier: Modifier = Modifier
) {
  var gameSubTab by remember { mutableIntStateOf(0) }
  val gameTitles = listOf("🏏 Cricket Go", "🎡 Spin & Win", "🎁 Scratch Card")
  val scrollState = rememberScrollState()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("games_screen_content")
  ) {
    Text(
      text = "🎮 Games Arena",
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Black,
      color = MaterialTheme.colorScheme.onBackground
    )
    Text(
      text = "Play exciting mini-games, score boundaries and unlock free coins!",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(modifier = Modifier.height(14.dp))

    // High Density Tab selector
    TabRow(
      selectedTabIndex = gameSubTab,
      containerColor = MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
    ) {
      gameTitles.forEachIndexed { index, title ->
        Tab(
          selected = gameSubTab == index,
          onClick = { gameSubTab = index },
          text = {
            Text(
              text = title,
              fontWeight = if (gameSubTab == index) FontWeight.Bold else FontWeight.Normal,
              fontSize = 12.sp
            )
          }
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    when (gameSubTab) {
      0 -> {
        // REAL CRICKET GO GAME
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
            .testTag("cricket_game_arena_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Cricket Header
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Real Cricket Go",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Black,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "1 Over (6 Balls) Match",
                  style = MaterialTheme.typography.bodySmall,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              // Runs Score Badge
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(Brush.linearGradient(listOf(EmeraldGreen, Color(0xFF047857))))
                  .padding(horizontal = 12.dp, vertical = 4.dp)
              ) {
                Text(
                  text = "$cricketRuns Runs",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color.White
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // CRICKET PITCH & TIMING SIMULATION
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                  Brush.verticalGradient(
                    listOf(
                      Color(0xFF2E7D32), // Grass
                      Color(0xFF8D6E63), // Pitch clay
                      Color(0xFF3E2723), // Batting crease
                      Color(0xFF1B5E20)  // Outfield
                    )
                  )
                )
                .padding(10.dp)
            ) {
              // Stumps & Bat at bottom
              Column(
                modifier = Modifier
                  .fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                // Bowler end
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                  Text(text = "🏃 Bowler", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                // Pitch Lane with Strike Zone
                Box(
                  modifier = Modifier
                    .width(80.dp)
                    .weight(1f)
                    .background(Color(0xFFD7CCC8).copy(alpha = 0.5f)),
                  contentAlignment = Alignment.TopCenter
                ) {
                  // Perfect Strike Zone Highlight (Green Area)
                  Box(
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(40.dp)
                      .align(Alignment.BottomCenter)
                      .background(EmeraldGreen.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "STRIKE ZONE",
                      color = Color.White,
                      fontSize = 8.sp,
                      fontWeight = FontWeight.Black
                    )
                  }

                  // Moving Cricket Ball
                  if (isCricketPlaying) {
                    val ballOffset = (cricketBallPosition * 105).dp
                    Box(
                      modifier = Modifier
                        .padding(top = ballOffset)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(RubyRed)
                        .border(1.dp, Color.White, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      Box(
                        modifier = Modifier
                          .size(5.dp)
                          .clip(CircleShape)
                          .background(Color.White)
                      )
                    }
                  }
                }

                // Batsman Crease & Stumps
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Text(text = "🏏 🪵🪵🪵", fontSize = 18.sp)
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Match Status / Feedback
            Text(
              text = cricketPitchFeedback,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
              color = if (cricketPitchFeedback.contains("SIX") || cricketPitchFeedback.contains("FOUR")) EmeraldDark
              else MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = "Balls Left: $cricketBallsRemaining/6",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            if (!isCricketPlaying) {
              Button(
                onClick = onStartCricket,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("start_cricket_match_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = EmeraldGreen,
                  contentColor = Color.White
                )
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.Default.SportsCricket, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Start 1-Over Match (+Coins)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
              }
            } else {
              Button(
                onClick = onSwingBat,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("hit_cricket_shot_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = IndigoPrimary,
                  contentColor = Color.White
                )
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.Default.TouchApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("HIT SHOT NOW!", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
              }
            }
          }
        }
      }

      1 -> {
        // SPIN & WIN WHEEL
        val animatedSpinAngle by animateFloatAsState(
          targetValue = spinAngle,
          animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
          label = "wheel_anim"
        )

        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
            .testTag("spin_wheel_card"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "🎡 Lucky Spin & Win",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Black
            )
            Text(
              text = "Spin the wheel to win up to 300 Coins!",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Wheel Canvas Visual
            Box(
              modifier = Modifier
                .size(180.dp)
                .rotate(animatedSpinAngle)
                .clip(CircleShape)
                .background(
                  Brush.sweepGradient(
                    listOf(
                      GoldPrimary,
                      IndigoPrimary,
                      EmeraldGreen,
                      RubyRed,
                      IndigoSecondary,
                      GoldDark,
                      GoldPrimary
                    )
                  )
                )
                .border(3.dp, Color.White, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(text = "⭐", fontSize = 24.sp)
                Text(text = "LUCKY", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pointer Indicator
            Text(text = "▲ PRIZE POINTER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = GoldDark, fontSize = 10.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = onSpinWheel,
              enabled = !isSpinning,
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("spin_wheel_action_btn"),
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = IndigoPrimary,
                contentColor = Color.White
              )
            ) {
              Text(
                text = if (isSpinning) "Spinning Wheel..." else "SPIN NOW! 🎯",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
              )
            }
          }
        }
      }

      2 -> {
        // SCRATCH & WIN
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, BorderLight, RoundedCornerShape(18.dp))
            .testTag("scratch_card_container"),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "🎁 Scratch & Win Card",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Black
            )
            Text(
              text = "Scratch off the silver seal to reveal your hidden prize",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Scratch Card Surface
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  if (!isScratchRevealed) onRevealScratch()
                }
                .background(
                  if (isScratchRevealed)
                    Brush.radialGradient(listOf(GoldLight, GoldPrimary, GoldDark))
                  else
                    Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF475569)))
                )
                .border(1.5.dp, if (isScratchRevealed) GoldPrimary else BorderLight, RoundedCornerShape(16.dp))
                .testTag("scratch_interactive_surface"),
              contentAlignment = Alignment.Center
            ) {
              if (isScratchRevealed) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "🎉 JACKPOT! 🎉", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = Color.Black)
                  Spacer(modifier = Modifier.height(4.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.MonetizationOn, contentDescription = null, tint = Color.Black, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "+$scratchRewardValue", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Coins", fontWeight = FontWeight.Bold, color = Color.Black)
                  }
                  Text(text = "Credited to Wallet", style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = Color.Black.copy(alpha = 0.7f))
                }
              } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "🪙", fontSize = 32.sp)
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(text = "TAP TO SCRATCH & REVEAL", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                  Text(text = "Guaranteed 80 - 280 Coins", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isScratchRevealed) {
              OutlinedButton(
                onClick = onResetScratch,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp),
                shape = RoundedCornerShape(12.dp)
              ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Get Next Scratch Card", fontSize = 12.sp)
              }
            } else {
              Button(
                onClick = onRevealScratch,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(44.dp)
                  .testTag("scratch_reveal_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary, contentColor = Color.White)
              ) {
                Text("Scratch Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

