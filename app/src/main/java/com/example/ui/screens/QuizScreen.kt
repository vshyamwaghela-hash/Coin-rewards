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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuizCategory
import com.example.data.model.UserAccount
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IndigoCard
import com.example.ui.theme.IndigoDark
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.IndigoSecondary
import com.example.ui.theme.RubyRed

@Composable
fun QuizScreen(
  user: UserAccount?,
  categories: List<QuizCategory>,
  activeCategory: QuizCategory?,
  questionIndex: Int,
  selectedOption: Int?,
  score: Int,
  isFinished: Boolean,
  onStartCategory: (QuizCategory) -> Unit,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  onExitQuiz: () -> Unit,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()

  if (activeCategory == null) {
    // CATEGORY SELECTION LIST
    Column(
      modifier = modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .testTag("quiz_category_list")
    ) {
      Text(
        text = "🧠 Quiz Arena",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Black,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        text = "Test your knowledge in Cricket, Tech, AI, and GK to earn 90-100 Coins per quiz!",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      categories.forEach { category ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onStartCategory(category) }
            .testTag("quiz_category_${category.id}"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(52.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(
                    Brush.linearGradient(listOf(IndigoCard, IndigoPrimary))
                  ),
                contentAlignment = Alignment.Center
              ) {
                Text(text = category.iconEmoji, fontSize = 26.sp)
              }
              Spacer(modifier = Modifier.width(14.dp))
              Column {
                Text(
                  text = category.title,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = category.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "+${category.rewardCoins} Coins",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = GoldDark
                  )
                }
              }
            }

            Button(
              onClick = { onStartCategory(category) },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = Color.Black
              ),
              modifier = Modifier.testTag("play_quiz_btn_${category.id}")
            ) {
              Text("Play", fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  } else if (!isFinished) {
    // ACTIVE QUIZ QUESTIONS VIEW
    val currentQuestion = activeCategory.questions.getOrNull(questionIndex)

    if (currentQuestion != null) {
      val progress = (questionIndex + 1).toFloat() / activeCategory.questions.size

      Column(
        modifier = modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = 16.dp, vertical = 12.dp)
          .testTag("active_quiz_screen")
      ) {
        // Quiz Header with Back & Progress
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = onExitQuiz) {
            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Exit Quiz")
          }
          Text(
            text = activeCategory.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(IndigoPrimary.copy(alpha = 0.15f))
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = "Score: $score",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = IndigoPrimary
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
          color = GoldPrimary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = "Question ${questionIndex + 1} of ${activeCategory.questions.size}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Question Card
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(
              text = currentQuestion.question,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              lineHeight = 24.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Options
        currentQuestion.options.forEachIndexed { index, optionText ->
          val isSelected = selectedOption == index
          val isCorrect = index == currentQuestion.correctIndex
          val hasAnswered = selectedOption != null

          val (bgColor, borderColor, textColor) = when {
            hasAnswered && isCorrect -> Triple(EmeraldGreen.copy(alpha = 0.15f), EmeraldGreen, EmeraldGreen)
            hasAnswered && isSelected && !isCorrect -> Triple(RubyRed.copy(alpha = 0.15f), RubyRed, RubyRed)
            isSelected -> Triple(IndigoPrimary.copy(alpha = 0.15f), IndigoPrimary, IndigoPrimary)
            else -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.onSurface)
          }

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 5.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(enabled = !hasAnswered) { onSelectOption(index) }
              .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
              .testTag("quiz_option_$index"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = bgColor)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${('A' + index)}. $optionText",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected || (hasAnswered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                modifier = Modifier.weight(1f)
              )

              if (hasAnswered && isCorrect) {
                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Correct", tint = EmeraldGreen)
              } else if (hasAnswered && isSelected && !isCorrect) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Wrong", tint = RubyRed)
              }
            }
          }
        }

        if (selectedOption != null) {
          Spacer(modifier = Modifier.height(14.dp))
          // Explanation Card
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = "💡 Explanation",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = GoldDark
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = currentQuestion.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = onNextQuestion,
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("quiz_next_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = GoldPrimary,
              contentColor = Color.Black
            )
          ) {
            Text(
              text = if (questionIndex + 1 < activeCategory.questions.size) "Next Question →" else "Finish & Collect Coins 🏆",
              fontWeight = FontWeight.Bold
            )
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  } else {
    // QUIZ COMPLETED SUMMARY VIEW
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(90.dp)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(listOf(GoldLight, GoldPrimary, GoldDark))
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.EmojiEvents,
          contentDescription = "Trophy",
          tint = Color.Black,
          modifier = Modifier.size(50.dp)
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Quiz Completed!",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Black
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "You scored $score out of ${activeCategory.questions.size} correct!",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onExitQuiz,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("quiz_return_hub_btn"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = GoldPrimary,
          contentColor = Color.Black
        )
      ) {
        Text("Play Another Quiz", fontWeight = FontWeight.Bold, fontSize = 15.sp)
      }
    }
  }
}
