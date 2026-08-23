package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CelebrationRewardDialog
import com.example.ui.components.TopWalletBar
import com.example.ui.screens.AdsScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainNavigationTab
import com.example.ui.viewmodel.RewardViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        RewardApp()
      }
    }
  }
}

@Composable
fun RewardApp(rewardViewModel: RewardViewModel = viewModel()) {
  val user by rewardViewModel.userAccount.collectAsStateWithLifecycle()
  val transactions by rewardViewModel.transactions.collectAsStateWithLifecycle()
  val selectedTab by rewardViewModel.selectedTab.collectAsStateWithLifecycle()

  // App tasks
  val appOffers = remember(user) { rewardViewModel.getAppOffers() }
  val downloadingOfferId by rewardViewModel.downloadingOfferId.collectAsStateWithLifecycle()
  val downloadProgress by rewardViewModel.downloadProgress.collectAsStateWithLifecycle()

  // Ad watching
  val adOffers = remember { rewardViewModel.getAdOffers() }
  val activeAd by rewardViewModel.activeAd.collectAsStateWithLifecycle()
  val adCountdown by rewardViewModel.adCountdown.collectAsStateWithLifecycle()
  val isAdCompleted by rewardViewModel.isAdCompleted.collectAsStateWithLifecycle()

  // Quiz
  val quizCategories = remember { rewardViewModel.getQuizCategories() }
  val activeQuizCategory by rewardViewModel.activeQuizCategory.collectAsStateWithLifecycle()
  val quizQuestionIndex by rewardViewModel.quizQuestionIndex.collectAsStateWithLifecycle()
  val quizSelectedOption by rewardViewModel.quizSelectedOption.collectAsStateWithLifecycle()
  val quizScore by rewardViewModel.quizScore.collectAsStateWithLifecycle()
  val isQuizFinished by rewardViewModel.isQuizFinished.collectAsStateWithLifecycle()

  // Cricket game
  val isCricketPlaying by rewardViewModel.isCricketPlaying.collectAsStateWithLifecycle()
  val cricketRuns by rewardViewModel.cricketRuns.collectAsStateWithLifecycle()
  val cricketBallsRemaining by rewardViewModel.cricketBallsRemaining.collectAsStateWithLifecycle()
  val cricketPitchFeedback by rewardViewModel.cricketPitchFeedback.collectAsStateWithLifecycle()
  val cricketBallPosition by rewardViewModel.cricketBallPosition.collectAsStateWithLifecycle()

  // Spin & Scratch
  val isSpinning by rewardViewModel.isSpinning.collectAsStateWithLifecycle()
  val spinAngle by rewardViewModel.spinAngle.collectAsStateWithLifecycle()
  val isScratchRevealed by rewardViewModel.isScratchRevealed.collectAsStateWithLifecycle()
  val scratchRewardValue by rewardViewModel.scratchRewardValue.collectAsStateWithLifecycle()

  // Feedback notifications
  val toastMessage by rewardViewModel.toastMessage.collectAsStateWithLifecycle()
  val celebrationReward by rewardViewModel.celebrationReward.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(toastMessage) {
    toastMessage?.let {
      snackbarHostState.showSnackbar(it)
      rewardViewModel.clearToast()
    }
  }

  // Back navigation handling
  if (celebrationReward != null) {
    BackHandler { rewardViewModel.dismissCelebration() }
  } else if (activeAd != null) {
    BackHandler { rewardViewModel.closeAd() }
  } else if (selectedTab != MainNavigationTab.HOME) {
    BackHandler { rewardViewModel.switchTab(MainNavigationTab.HOME) }
  }

  // Celebration Dialog Popup
  celebrationReward?.let { (coins, title) ->
    CelebrationRewardDialog(
      coinsWon = coins,
      title = title,
      onDismiss = { rewardViewModel.dismissCelebration() }
    )
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      TopWalletBar(
        user = user,
        onWalletClick = { rewardViewModel.switchTab(MainNavigationTab.WALLET) },
        onProfileClick = { rewardViewModel.switchTab(MainNavigationTab.PROFILE) }
      )
    },
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        modifier = Modifier
      ) {
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = if (selectedTab == MainNavigationTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
              contentDescription = "Home"
            )
          },
          label = { Text("Home", fontSize = 11.sp) },
          selected = selectedTab == MainNavigationTab.HOME,
          onClick = { rewardViewModel.switchTab(MainNavigationTab.HOME) },
          modifier = Modifier.testTag("nav_tab_home")
        )
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = if (selectedTab == MainNavigationTab.TASKS) Icons.Filled.Download else Icons.Outlined.Download,
              contentDescription = "Tasks"
            )
          },
          label = { Text("Tasks", fontSize = 11.sp) },
          selected = selectedTab == MainNavigationTab.TASKS,
          onClick = { rewardViewModel.switchTab(MainNavigationTab.TASKS) },
          modifier = Modifier.testTag("nav_tab_tasks")
        )
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = if (selectedTab == MainNavigationTab.GAMES) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
              contentDescription = "Games"
            )
          },
          label = { Text("Games", fontSize = 11.sp) },
          selected = selectedTab == MainNavigationTab.GAMES,
          onClick = { rewardViewModel.switchTab(MainNavigationTab.GAMES) },
          modifier = Modifier.testTag("nav_tab_games")
        )
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = if (selectedTab == MainNavigationTab.ADS) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircle,
              contentDescription = "Ads"
            )
          },
          label = { Text("Ads", fontSize = 11.sp) },
          selected = selectedTab == MainNavigationTab.ADS,
          onClick = { rewardViewModel.switchTab(MainNavigationTab.ADS) },
          modifier = Modifier.testTag("nav_tab_ads")
        )
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = if (selectedTab == MainNavigationTab.WALLET) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
              contentDescription = "Wallet"
            )
          },
          label = { Text("Wallet", fontSize = 11.sp) },
          selected = selectedTab == MainNavigationTab.WALLET,
          onClick = { rewardViewModel.switchTab(MainNavigationTab.WALLET) },
          modifier = Modifier.testTag("nav_tab_wallet")
        )
      }
    },
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (selectedTab) {
        MainNavigationTab.HOME -> {
          HomeScreen(
            user = user,
            appOffers = appOffers,
            onInstagramToggle = { rewardViewModel.toggleInstagramFollow() },
            onDailyCheckIn = { rewardViewModel.claimDailyBonus() },
            onNavigateToGames = { rewardViewModel.switchTab(MainNavigationTab.GAMES) },
            onNavigateToQuiz = { rewardViewModel.switchTab(MainNavigationTab.GAMES) },
            onNavigateToTasks = { rewardViewModel.switchTab(MainNavigationTab.TASKS) },
            onNavigateToAds = { rewardViewModel.switchTab(MainNavigationTab.ADS) },
            onNavigateToWallet = { rewardViewModel.switchTab(MainNavigationTab.WALLET) },
            onStartAppTask = { offerId -> rewardViewModel.startAppDownload(offerId) },
            downloadingOfferId = downloadingOfferId,
            downloadProgress = downloadProgress
          )
        }

        MainNavigationTab.TASKS -> {
          TasksScreen(
            user = user,
            appOffers = appOffers,
            onInstagramToggle = { rewardViewModel.toggleInstagramFollow() },
            onStartAppTask = { offerId -> rewardViewModel.startAppDownload(offerId) },
            downloadingOfferId = downloadingOfferId,
            downloadProgress = downloadProgress
          )
        }

        MainNavigationTab.GAMES -> {
          GamesScreen(
            user = user,
            isCricketPlaying = isCricketPlaying,
            cricketRuns = cricketRuns,
            cricketBallsRemaining = cricketBallsRemaining,
            cricketPitchFeedback = cricketPitchFeedback,
            cricketBallPosition = cricketBallPosition,
            onStartCricket = { rewardViewModel.startCricketMatch() },
            onSwingBat = { rewardViewModel.swingBat() },
            isSpinning = isSpinning,
            spinAngle = spinAngle,
            onSpinWheel = { rewardViewModel.spinLuckyWheel() },
            isScratchRevealed = isScratchRevealed,
            scratchRewardValue = scratchRewardValue,
            onRevealScratch = { rewardViewModel.revealScratchReward() },
            onResetScratch = { rewardViewModel.resetScratchCard() }
          )
        }

        MainNavigationTab.ADS -> {
          AdsScreen(
            user = user,
            adOffers = adOffers,
            activeAd = activeAd,
            adCountdown = adCountdown,
            isAdCompleted = isAdCompleted,
            onStartWatchAd = { ad -> rewardViewModel.startWatchingAd(ad) },
            onClaimAdReward = { rewardViewModel.claimAdReward() },
            onCloseAd = { rewardViewModel.closeAd() }
          )
        }

        MainNavigationTab.WALLET -> {
          WalletScreen(
            user = user,
            transactions = transactions,
            onRequestRedeem = { milestone, method, detail ->
              rewardViewModel.requestRedeem(milestone, method, detail)
            }
          )
        }

        MainNavigationTab.PROFILE -> {
          ProfileScreen(
            user = user,
            onUpdateProfile = { name, phone, avatar ->
              rewardViewModel.updateProfile(name, phone, avatar)
            }
          )
        }
      }
    }
  }
}

