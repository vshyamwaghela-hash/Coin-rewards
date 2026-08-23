package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AdOffer
import com.example.data.model.AppOffer
import com.example.data.model.PaymentMethodType
import com.example.data.model.QuizCategory
import com.example.data.model.TransactionRecord
import com.example.data.model.UserAccount
import com.example.data.model.WithdrawalMilestone
import com.example.data.repository.RewardRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class MainNavigationTab {
  HOME,
  TASKS,
  GAMES,
  ADS,
  WALLET,
  PROFILE
}

class RewardViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: RewardRepository

  val userAccount: StateFlow<UserAccount?>
  val transactions: StateFlow<List<TransactionRecord>>

  private val _selectedTab = MutableStateFlow(MainNavigationTab.HOME)
  val selectedTab: StateFlow<MainNavigationTab> = _selectedTab.asStateFlow()

  // App Tasks State
  private val _downloadingOfferId = MutableStateFlow<String?>(null)
  val downloadingOfferId: StateFlow<String?> = _downloadingOfferId.asStateFlow()

  private val _downloadProgress = MutableStateFlow(0f)
  val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

  // Ad Watching State
  private val _activeAd = MutableStateFlow<AdOffer?>(null)
  val activeAd: StateFlow<AdOffer?> = _activeAd.asStateFlow()

  private val _adCountdown = MutableStateFlow(15)
  val adCountdown: StateFlow<Int> = _adCountdown.asStateFlow()

  private val _isAdCompleted = MutableStateFlow(false)
  val isAdCompleted: StateFlow<Boolean> = _isAdCompleted.asStateFlow()
  private var adJob: Job? = null

  // Quiz State
  private val _activeQuizCategory = MutableStateFlow<QuizCategory?>(null)
  val activeQuizCategory: StateFlow<QuizCategory?> = _activeQuizCategory.asStateFlow()

  private val _quizQuestionIndex = MutableStateFlow(0)
  val quizQuestionIndex: StateFlow<Int> = _quizQuestionIndex.asStateFlow()

  private val _quizSelectedOption = MutableStateFlow<Int?>(null)
  val quizSelectedOption: StateFlow<Int?> = _quizSelectedOption.asStateFlow()

  private val _quizScore = MutableStateFlow(0)
  val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

  private val _isQuizFinished = MutableStateFlow(false)
  val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

  // Cricket Mini Game State
  private val _isCricketPlaying = MutableStateFlow(false)
  val isCricketPlaying: StateFlow<Boolean> = _isCricketPlaying.asStateFlow()

  private val _cricketRuns = MutableStateFlow(0)
  val cricketRuns: StateFlow<Int> = _cricketRuns.asStateFlow()

  private val _cricketBallsRemaining = MutableStateFlow(6)
  val cricketBallsRemaining: StateFlow<Int> = _cricketBallsRemaining.asStateFlow()

  private val _cricketPitchFeedback = MutableStateFlow("Tap 'HIT SHOT' when the pitch circle enters the Green Strike Zone!")
  val cricketPitchFeedback: StateFlow<String> = _cricketPitchFeedback.asStateFlow()

  private val _cricketBallSpeedMs = MutableStateFlow(1800L)
  val cricketBallSpeedMs: StateFlow<Long> = _cricketBallSpeedMs.asStateFlow()

  private val _cricketBallPosition = MutableStateFlow(0f)
  val cricketBallPosition: StateFlow<Float> = _cricketBallPosition.asStateFlow()

  private var cricketJob: Job? = null

  // Spin & Win State
  private val _isSpinning = MutableStateFlow(false)
  val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()

  private val _spinAngle = MutableStateFlow(0f)
  val spinAngle: StateFlow<Float> = _spinAngle.asStateFlow()

  // Scratch & Win State
  private val _isScratchRevealed = MutableStateFlow(false)
  val isScratchRevealed: StateFlow<Boolean> = _isScratchRevealed.asStateFlow()

  private val _scratchRewardValue = MutableStateFlow(120L)
  val scratchRewardValue: StateFlow<Long> = _scratchRewardValue.asStateFlow()

  // Feedback Notification & Reward Dialog
  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  private val _celebrationReward = MutableStateFlow<Pair<Long, String>?>(null)
  val celebrationReward: StateFlow<Pair<Long, String>?> = _celebrationReward.asStateFlow()

  init {
    val db = AppDatabase.getDatabase(application)
    repository = RewardRepository(db.userDao(), db.transactionDao())

    userAccount = repository.userAccountFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = null
    )

    transactions = repository.allTransactionsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

    viewModelScope.launch {
      repository.ensureUserInitialized()
    }
  }

  fun switchTab(tab: MainNavigationTab) {
    _selectedTab.value = tab
  }

  fun clearToast() {
    _toastMessage.value = null
  }

  fun dismissCelebration() {
    _celebrationReward.value = null
  }

  fun getAppOffers(): List<AppOffer> {
    val user = userAccount.value
    return repository.getAppOffers().map { offer ->
      val completed = when (offer.id) {
        "chatgpt" -> user?.isChatGptInstalled == true
        "gemini" -> user?.isGeminiInstalled == true
        "flow" -> user?.isGoogleFlowInstalled == true
        "cricket" -> user?.isRealCricketInstalled == true
        "loreal" -> user?.isLorealInstalled == true
        else -> false
      }
      offer.copy(isCompleted = completed)
    }
  }

  fun getAdOffers(): List<AdOffer> = repository.getAdOffers()
  fun getQuizCategories(): List<QuizCategory> = repository.getQuizCategories()

  // Instagram Follow & Unfollow Logic (+540 Coins on follow, -540 Coins on unfollow)
  fun toggleInstagramFollow() {
    viewModelScope.launch {
      val (isFollowed, message) = repository.toggleInstagramFollow()
      _toastMessage.value = message
      if (isFollowed) {
        _celebrationReward.value = Pair(540L, "Instagram Follow Bonus! +540 Coins")
      }
    }
  }

  // App Install Task Execution Simulation
  fun startAppDownload(offerId: String) {
    if (_downloadingOfferId.value != null) return
    val offer = repository.getAppOffers().find { it.id == offerId } ?: return

    viewModelScope.launch {
      _downloadingOfferId.value = offerId
      _downloadProgress.value = 0.05f

      // Smooth realistic installation simulation
      for (step in 1..20) {
        delay(120)
        _downloadProgress.value = (step / 20f)
      }
      delay(400) // Verification step
      val (success, message) = repository.completeAppDownloadTask(offerId)
      _downloadingOfferId.value = null
      _downloadProgress.value = 0f
      _toastMessage.value = message
      if (success) {
        _celebrationReward.value = Pair(offer.rewardCoins, "Downloaded ${offer.title}!")
      }
    }
  }

  // Ad Watching Simulation
  fun startWatchingAd(adOffer: AdOffer) {
    adJob?.cancel()
    _activeAd.value = adOffer
    _adCountdown.value = adOffer.durationSeconds
    _isAdCompleted.value = false

    adJob = viewModelScope.launch {
      while (_adCountdown.value > 0) {
        delay(1000)
        _adCountdown.value = _adCountdown.value - 1
      }
      _isAdCompleted.value = true
    }
  }

  fun claimAdReward() {
    val ad = _activeAd.value ?: return
    if (!_isAdCompleted.value) return

    viewModelScope.launch {
      val (success, message) = repository.claimAdWatchReward(ad)
      _activeAd.value = null
      _toastMessage.value = message
      if (success) {
        _celebrationReward.value = Pair(ad.rewardCoins, "Watched ${ad.brandName} Ad!")
      }
    }
  }

  fun closeAd() {
    adJob?.cancel()
    _activeAd.value = null
    _isAdCompleted.value = false
  }

  // Quiz Logic
  fun startQuiz(category: QuizCategory) {
    _activeQuizCategory.value = category
    _quizQuestionIndex.value = 0
    _quizSelectedOption.value = null
    _quizScore.value = 0
    _isQuizFinished.value = false
  }

  fun selectQuizOption(optionIndex: Int) {
    if (_quizSelectedOption.value != null) return
    _quizSelectedOption.value = optionIndex
    val currentCategory = _activeQuizCategory.value ?: return
    val currentQuestion = currentCategory.questions.getOrNull(_quizQuestionIndex.value) ?: return

    if (optionIndex == currentQuestion.correctIndex) {
      _quizScore.value = _quizScore.value + 1
    }
  }

  fun nextQuizQuestion() {
    val category = _activeQuizCategory.value ?: return
    if (_quizQuestionIndex.value + 1 < category.questions.size) {
      _quizQuestionIndex.value = _quizQuestionIndex.value + 1
      _quizSelectedOption.value = null
    } else {
      _isQuizFinished.value = true
      val total = category.questions.size
      val score = _quizScore.value
      val coinsEarned = when {
        score == total -> category.rewardCoins
        score >= (total / 2) -> (category.rewardCoins * 0.7).toLong()
        else -> (category.rewardCoins * 0.3).toLong()
      }

      viewModelScope.launch {
        repository.claimQuizReward(category.title, score, total, coinsEarned)
        _celebrationReward.value = Pair(coinsEarned, "${category.title} Quiz Finished! ($score/$total Correct)")
      }
    }
  }

  fun exitQuiz() {
    _activeQuizCategory.value = null
    _isQuizFinished.value = false
  }

  // Real Cricket Go Batting Game
  fun startCricketMatch() {
    _isCricketPlaying.value = true
    _cricketRuns.value = 0
    _cricketBallsRemaining.value = 6
    _cricketPitchFeedback.value = "Bowler is running in... Tap 'HIT SHOT' in the GREEN zone!"
    bowlNextBall()
  }

  private fun bowlNextBall() {
    cricketJob?.cancel()
    _cricketBallPosition.value = 0f
    cricketJob = viewModelScope.launch {
      val speed = Random.nextLong(1200L, 2000L)
      _cricketBallSpeedMs.value = speed
      val startTime = System.currentTimeMillis()

      while (_cricketBallPosition.value < 1.0f && _isCricketPlaying.value) {
        val elapsed = System.currentTimeMillis() - startTime
        val progress = (elapsed.toFloat() / speed).coerceIn(0f, 1f)
        _cricketBallPosition.value = progress
        delay(16)
      }

      if (_cricketBallPosition.value >= 1.0f && _isCricketPlaying.value) {
        // Missed shot / Bowled or Dot ball
        onCricketHitMissed()
      }
    }
  }

  fun swingBat() {
    if (!_isCricketPlaying.value) return
    cricketJob?.cancel()
    val pos = _cricketBallPosition.value
    val ballsLeft = _cricketBallsRemaining.value - 1
    _cricketBallsRemaining.value = ballsLeft

    val runsGained: Int
    val feedback: String

    when {
      pos in 0.70f..0.85f -> { // Perfect timing -> SIX!
        runsGained = 6
        feedback = "🔥 MASSIVE SIX OUT OF THE STADIUM! (6 Runs)"
      }
      pos in 0.60f..0.92f -> { // Great timing -> FOUR!
        runsGained = 4
        feedback = "⚡ BEAUTIFUL COVER DRIVE FOR FOUR! (4 Runs)"
      }
      pos in 0.45f..0.96f -> { // Decent -> 2 Runs
        runsGained = 2
        feedback = "🏏 Quick double taken into deep mid-wicket! (2 Runs)"
      }
      else -> { // Early or Late
        runsGained = 0
        feedback = if (pos < 0.45f) "Early Swing! Dot ball." else "Missed completely! Edge to keeper."
      }
    }

    _cricketRuns.value = _cricketRuns.value + runsGained
    _cricketPitchFeedback.value = feedback

    if (ballsLeft <= 0) {
      finishCricketMatch()
    } else {
      viewModelScope.launch {
        delay(1200)
        if (_isCricketPlaying.value) {
          bowlNextBall()
        }
      }
    }
  }

  private fun onCricketHitMissed() {
    val ballsLeft = _cricketBallsRemaining.value - 1
    _cricketBallsRemaining.value = ballsLeft
    _cricketPitchFeedback.value = "🎯 Missed! Beaten by pace. Dot ball."

    if (ballsLeft <= 0) {
      finishCricketMatch()
    } else {
      viewModelScope.launch {
        delay(1200)
        if (_isCricketPlaying.value) {
          bowlNextBall()
        }
      }
    }
  }

  private fun finishCricketMatch() {
    _isCricketPlaying.value = false
    val runs = _cricketRuns.value
    val coinsEarned = (runs * 12L + 25L).coerceAtLeast(30L)
    viewModelScope.launch {
      repository.claimGameReward(
        gameName = "Real Cricket Go",
        coinsWon = coinsEarned,
        detail = "Scored $runs runs in 1 Over match"
      )
      _celebrationReward.value = Pair(coinsEarned, "Cricket Match Over! Scored $runs Runs (+ $coinsEarned Coins)")
    }
  }

  // Spin Wheel Game
  fun spinLuckyWheel() {
    if (_isSpinning.value) return
    viewModelScope.launch {
      _isSpinning.value = true
      val prizeOptions = listOf(50L, 100L, 150L, 200L, 250L, 300L)
      val chosenIndex = Random.nextInt(prizeOptions.size)
      val chosenCoins = prizeOptions[chosenIndex]

      // 6 slices of 60 deg each
      val targetAngle = 360f * 4 + (chosenIndex * 60f) + Random.nextFloat() * 15f
      _spinAngle.value = _spinAngle.value + targetAngle

      delay(3200)
      _isSpinning.value = false
      repository.claimGameReward("Lucky Spin & Win", chosenCoins, "Won from Daily Lucky Spinner")
      _celebrationReward.value = Pair(chosenCoins, "Lucky Spin Jackpot! +$chosenCoins Coins")
    }
  }

  // Scratch & Win Game
  fun resetScratchCard() {
    _isScratchRevealed.value = false
    _scratchRewardValue.value = listOf(80L, 120L, 150L, 180L, 220L, 280L).random()
  }

  fun revealScratchReward() {
    if (_isScratchRevealed.value) return
    _isScratchRevealed.value = true
    val coins = _scratchRewardValue.value
    viewModelScope.launch {
      repository.claimGameReward("Scratch & Win", coins, "Revealed Lucky Scratch Card")
      _celebrationReward.value = Pair(coins, "Scratch Card Revealed! +$coins Coins")
    }
  }

  // Daily Check-In
  fun claimDailyBonus() {
    viewModelScope.launch {
      val (success, msg) = repository.claimDailyCheckIn()
      _toastMessage.value = msg
      if (success) {
        _celebrationReward.value = Pair(60L, "Daily Check-in Bonus Claimed!")
      }
    }
  }

  // Withdraw / Redeem Request
  fun requestRedeem(
    milestone: WithdrawalMilestone,
    method: PaymentMethodType,
    accountDetail: String
  ) {
    viewModelScope.launch {
      val (success, msg) = repository.requestWithdrawal(milestone, method, accountDetail)
      _toastMessage.value = msg
      if (success) {
        _celebrationReward.value = Pair(0L, "Redeem Request Placed! ₹${milestone.rupeesAmount} to ${method.displayName}")
      }
    }
  }

  fun updateProfile(name: String, phone: String, avatarIndex: Int) {
    viewModelScope.launch {
      repository.updateProfile(name, phone, avatarIndex)
      _toastMessage.value = "Profile updated successfully!"
    }
  }
}
