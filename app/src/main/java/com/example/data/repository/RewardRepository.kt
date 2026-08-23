package com.example.data.repository

import com.example.data.local.TransactionDao
import com.example.data.local.UserDao
import com.example.data.model.AdOffer
import com.example.data.model.AppOffer
import com.example.data.model.PaymentMethodType
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.TransactionRecord
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserAccount
import com.example.data.model.WithdrawalMilestone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class RewardRepository(
  private val userDao: UserDao,
  private val transactionDao: TransactionDao
) {
  val userAccountFlow: Flow<UserAccount?> = userDao.getUserAccount()
  val allTransactionsFlow: Flow<List<TransactionRecord>> = transactionDao.getAllTransactions()
  val withdrawalTransactionsFlow: Flow<List<TransactionRecord>> = transactionDao.getWithdrawalTransactions()

  suspend fun ensureUserInitialized() {
    val existing = userDao.getUserAccountDirect()
    if (existing == null) {
      val initialUser = UserAccount(
        id = 1,
        userName = "RewardPro",
        userPhone = "",
        avatarIndex = 0,
        coinBalance = 250L,
        totalCoinsEarned = 250L,
        totalWithdrawnRupees = 0L,
        isInstagramFollowed = false,
        isSignupBonusClaimed = true
      )
      userDao.insertUser(initialUser)
      transactionDao.insertTransaction(
        TransactionRecord(
          title = "Welcome Signup Bonus",
          description = "Bonus points credited on app signup!",
          type = TransactionType.EARNED,
          coinAmount = 250L,
          rupeeAmount = 0L,
          referenceId = "SIGNUP-" + UUID.randomUUID().toString().take(6).uppercase()
        )
      )
    }
  }

  suspend fun toggleInstagramFollow(): Pair<Boolean, String> {
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val isCurrentlyFollowed = user.isInstagramFollowed
    val instagramRewardCoins = 540L

    if (!isCurrentlyFollowed) {
      // User is following -> Add +540 coins
      val updatedUser = user.copy(
        isInstagramFollowed = true,
        coinBalance = user.coinBalance + instagramRewardCoins,
        totalCoinsEarned = user.totalCoinsEarned + instagramRewardCoins
      )
      userDao.updateUser(updatedUser)
      transactionDao.insertTransaction(
        TransactionRecord(
          title = "Instagram Follow Reward",
          description = "Followed official Instagram handle (+540 coins)",
          type = TransactionType.EARNED,
          coinAmount = instagramRewardCoins,
          referenceId = "INSTA-FLW-" + UUID.randomUUID().toString().take(6).uppercase()
        )
      )
      return Pair(true, "Followed successfully! +$instagramRewardCoins Coins added to wallet.")
    } else {
      // User unfollowed -> Deduct 540 coins as instructed ("unfollow kiya toh coin - kardo")
      val newBalance = maxOf(0L, user.coinBalance - instagramRewardCoins)
      val updatedUser = user.copy(
        isInstagramFollowed = false,
        coinBalance = newBalance
      )
      userDao.updateUser(updatedUser)
      transactionDao.insertTransaction(
        TransactionRecord(
          title = "Instagram Unfollow Penalty",
          description = "Unfollowed Instagram handle (-540 coins deducted)",
          type = TransactionType.WITHDRAWAL,
          coinAmount = instagramRewardCoins,
          status = TransactionStatus.SUCCESS,
          referenceId = "INSTA-UNF-" + UUID.randomUUID().toString().take(6).uppercase()
        )
      )
      return Pair(false, "Unfollowed! -$instagramRewardCoins Coins deducted from your wallet.")
    }
  }

  suspend fun completeAppDownloadTask(offerId: String): Pair<Boolean, String> {
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val offer = getAppOffers().find { it.id == offerId } ?: return Pair(false, "Invalid offer")

    val isAlreadyDone = when (offerId) {
      "chatgpt" -> user.isChatGptInstalled
      "gemini" -> user.isGeminiInstalled
      "flow" -> user.isGoogleFlowInstalled
      "cricket" -> user.isRealCricketInstalled
      "loreal" -> user.isLorealInstalled
      else -> false
    }

    if (isAlreadyDone) {
      return Pair(false, "You have already completed this app task!")
    }

    val updatedUser = when (offerId) {
      "chatgpt" -> user.copy(isChatGptInstalled = true)
      "gemini" -> user.copy(isGeminiInstalled = true)
      "flow" -> user.copy(isGoogleFlowInstalled = true)
      "cricket" -> user.copy(isRealCricketInstalled = true)
      "loreal" -> user.copy(isLorealInstalled = true)
      else -> user
    }.let {
      it.copy(
        coinBalance = it.coinBalance + offer.rewardCoins,
        totalCoinsEarned = it.totalCoinsEarned + offer.rewardCoins
      )
    }

    userDao.updateUser(updatedUser)
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "App Install: ${offer.title}",
        description = "Downloaded and verified ${offer.title}",
        type = TransactionType.EARNED,
        coinAmount = offer.rewardCoins,
        referenceId = "APP-${offer.id.uppercase()}-" + UUID.randomUUID().toString().take(5).uppercase()
      )
    )

    return Pair(true, "Congratulations! +${offer.rewardCoins} Coins credited for installing ${offer.title}!")
  }

  suspend fun claimAdWatchReward(adOffer: AdOffer): Pair<Boolean, String> {
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val updatedUser = user.copy(
      coinBalance = user.coinBalance + adOffer.rewardCoins,
      totalCoinsEarned = user.totalCoinsEarned + adOffer.rewardCoins,
      adsWatchedCount = user.adsWatchedCount + 1
    )
    userDao.updateUser(updatedUser)
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "Video Ad: ${adOffer.brandName}",
        description = "Watched sponsored advertisement of ${adOffer.brandName}",
        type = TransactionType.EARNED,
        coinAmount = adOffer.rewardCoins,
        referenceId = "AD-${adOffer.id.uppercase()}-" + UUID.randomUUID().toString().take(5).uppercase()
      )
    )
    return Pair(true, "+${adOffer.rewardCoins} Coins added for watching ${adOffer.brandName} ad!")
  }

  suspend fun claimGameReward(gameName: String, coinsWon: Long, detail: String): Pair<Boolean, String> {
    if (coinsWon <= 0) return Pair(false, "No coins earned this round.")
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val updatedUser = user.copy(
      coinBalance = user.coinBalance + coinsWon,
      totalCoinsEarned = user.totalCoinsEarned + coinsWon,
      gamesPlayedCount = user.gamesPlayedCount + 1
    )
    userDao.updateUser(updatedUser)
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "Game Win: $gameName",
        description = detail,
        type = TransactionType.EARNED,
        coinAmount = coinsWon,
        referenceId = "GAME-" + UUID.randomUUID().toString().take(6).uppercase()
      )
    )
    return Pair(true, "Jackpot! +$coinsWon Coins earned in $gameName!")
  }

  suspend fun claimQuizReward(categoryTitle: String, score: Int, total: Int, coinsWon: Long): Pair<Boolean, String> {
    if (coinsWon <= 0) return Pair(false, "Quiz finished. Try again to earn coins!")
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val updatedUser = user.copy(
      coinBalance = user.coinBalance + coinsWon,
      totalCoinsEarned = user.totalCoinsEarned + coinsWon,
      quizzesCompletedCount = user.quizzesCompletedCount + 1
    )
    userDao.updateUser(updatedUser)
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "Quiz Master: $categoryTitle",
        description = "Scored $score/$total correct answers",
        type = TransactionType.EARNED,
        coinAmount = coinsWon,
        referenceId = "QUIZ-" + UUID.randomUUID().toString().take(6).uppercase()
      )
    )
    return Pair(true, "+$coinsWon Coins credited for $categoryTitle quiz!")
  }

  suspend fun claimDailyCheckIn(): Pair<Boolean, String> {
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User not found")
    val now = System.currentTimeMillis()
    val oneDayMillis = 24 * 60 * 60 * 1000L
    if (now - user.lastDailyCheckInDate < oneDayMillis && user.lastDailyCheckInDate != 0L) {
      return Pair(false, "Daily bonus already claimed for today! Come back tomorrow.")
    }

    val streak = if (now - user.lastDailyCheckInDate < 2 * oneDayMillis) user.dailyCheckInStreak + 1 else 1
    val bonusCoins = (50 + (streak * 10)).coerceAtMost(200).toLong()

    val updatedUser = user.copy(
      coinBalance = user.coinBalance + bonusCoins,
      totalCoinsEarned = user.totalCoinsEarned + bonusCoins,
      lastDailyCheckInDate = now,
      dailyCheckInStreak = streak
    )
    userDao.updateUser(updatedUser)
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "Daily Check-in (Day $streak)",
        description = "Daily login attendance reward",
        type = TransactionType.EARNED,
        coinAmount = bonusCoins,
        referenceId = "DAILY-STRK-" + UUID.randomUUID().toString().take(5).uppercase()
      )
    )
    return Pair(true, "Day $streak streak! +$bonusCoins Coins collected!")
  }

  suspend fun requestWithdrawal(
    milestone: WithdrawalMilestone,
    method: PaymentMethodType,
    accountDetail: String
  ): Pair<Boolean, String> {
    val user = userDao.getUserAccountDirect() ?: return Pair(false, "User profile not found")
    if (accountDetail.isBlank()) {
      return Pair(false, "Please enter your valid ${method.inputLabel}")
    }

    if (user.coinBalance < milestone.requiredCoins) {
      val needed = milestone.requiredCoins - user.coinBalance
      return Pair(false, "Insufficient balance! You need $needed more coins to redeem ₹${milestone.rupeesAmount}.")
    }

    val newBalance = user.coinBalance - milestone.requiredCoins
    val updatedUser = user.copy(
      coinBalance = newBalance,
      totalWithdrawnRupees = user.totalWithdrawnRupees + milestone.rupeesAmount
    )
    userDao.updateUser(updatedUser)

    val refId = "PAY-${method.name.take(3)}-" + UUID.randomUUID().toString().take(8).uppercase()
    transactionDao.insertTransaction(
      TransactionRecord(
        title = "Withdrawal to ${method.displayName}",
        description = "Payout of ₹${milestone.rupeesAmount} requested to $accountDetail",
        type = TransactionType.WITHDRAWAL,
        coinAmount = milestone.requiredCoins,
        rupeeAmount = milestone.rupeesAmount,
        paymentMethod = method.displayName,
        accountDetail = accountDetail,
        status = TransactionStatus.PROCESSING,
        referenceId = refId
      )
    )

    return Pair(true, "Redeem successful! ₹${milestone.rupeesAmount} payout initiated via ${method.displayName}. Ref ID: $refId")
  }

  suspend fun updateProfile(name: String, phone: String, avatarIndex: Int) {
    val user = userDao.getUserAccountDirect() ?: return
    userDao.updateUser(
      user.copy(
        userName = name.ifBlank { user.userName },
        userPhone = phone,
        avatarIndex = avatarIndex
      )
    )
  }

  fun getAppOffers(): List<AppOffer> {
    return listOf(
      AppOffer(
        id = "chatgpt",
        title = "ChatGPT AI Assistant",
        developer = "OpenAI",
        category = "AI & Productivity",
        rewardCoins = 350L,
        description = "Download ChatGPT, sign in and ask 1 question to earn instant rewards.",
        badgeText = "+350 Coins",
        appSize = "38 MB",
        iconEmoji = "🤖"
      ),
      AppOffer(
        id = "gemini",
        title = "Google Gemini AI",
        developer = "Google LLC",
        category = "Next-Gen AI",
        rewardCoins = 400L,
        description = "Install Google Gemini, generate creative ideas and claim bonus coins.",
        badgeText = "HOT +400 Coins",
        appSize = "42 MB",
        iconEmoji = "✨"
      ),
      AppOffer(
        id = "flow",
        title = "Google Flow",
        developer = "Google LLC",
        category = "Automation & Tools",
        rewardCoins = 300L,
        description = "Discover Google Flow automated workspace, explore 1 template.",
        badgeText = "+300 Coins",
        appSize = "29 MB",
        iconEmoji = "🌊"
      ),
      AppOffer(
        id = "cricket",
        title = "Real Cricket Go",
        developer = "Nautilus Mobile",
        category = "Sports Gaming",
        rewardCoins = 450L,
        description = "Download Real Cricket Go, hit big boundaries and complete 1 quick over match.",
        badgeText = "HIGH PAY +450",
        appSize = "65 MB",
        iconEmoji = "🏏"
      ),
      AppOffer(
        id = "loreal",
        title = "L'Oréal Paris Beauty",
        developer = "L'Oréal Group",
        category = "Lifestyle & Makeover",
        rewardCoins = 320L,
        description = "Install L'Oréal Paris, try the Virtual Hair & Skin shade finder tool.",
        badgeText = "+320 Coins",
        appSize = "51 MB",
        iconEmoji = "💄"
      )
    )
  }

  fun getAdOffers(): List<AdOffer> {
    return listOf(
      AdOffer(
        id = "gemini_ad",
        brandName = "Google Gemini",
        tagLine = "Your supercharged AI assistant from Google",
        rewardCoins = 120L,
        durationSeconds = 15,
        bannerTitle = "Experience Gemini Live & Multimodal AI",
        category = "Artificial Intelligence",
        videoDescription = "Supercharge your curiosity with Google Gemini. Solve math problems with camera, plan trips in seconds, and create stunning visual art seamlessly.",
        highlightColorHex = 0xFF4F46E5
      ),
      AdOffer(
        id = "chatgpt_ad",
        brandName = "ChatGPT",
        tagLine = "Get answers, find inspiration, be more productive",
        rewardCoins = 120L,
        durationSeconds = 15,
        bannerTitle = "Voice & Vision Intelligence with GPT-4o",
        category = "Productivity AI",
        videoDescription = "Talk to ChatGPT naturally with voice mode, analyze real-time documents, and debug your code on the go.",
        highlightColorHex = 0xFF10A37F
      ),
      AdOffer(
        id = "loreal_ad",
        brandName = "L'Oréal Paris",
        tagLine = "Because You're Worth It — Science of Beauty",
        rewardCoins = 120L,
        durationSeconds = 15,
        bannerTitle = "Glycolic Bright & Hyaluronic Moisture Range",
        category = "Skin & Hair Science",
        videoDescription = "Discover dermatologically tested serums with 1% Glycolic Acid & Micro-Hyaluronic pearls for 5x radiance and intense hydration.",
        highlightColorHex = 0xFFE11D48
      )
    )
  }

  fun getQuizCategories(): List<QuizCategory> {
    return listOf(
      QuizCategory(
        id = "cricket",
        title = "Cricket & Sports Blitz",
        subtitle = "IPL, World Cup & Cricket Legends",
        iconEmoji = "🏏",
        rewardCoins = 100L,
        questions = listOf(
          QuizQuestion(
            question = "Who holds the record for the highest individual score in ODI cricket (264 runs)?",
            options = listOf("Virat Kohli", "Rohit Sharma", "Sachin Tendulkar", "Chris Gayle"),
            correctIndex = 1,
            explanation = "Rohit Sharma scored 264 runs against Sri Lanka at Eden Gardens in 2014."
          ),
          QuizQuestion(
            question = "Which country won the ICC Men's T20 World Cup in 2024?",
            options = listOf("India", "South Africa", "Australia", "England"),
            correctIndex = 0,
            explanation = "India won the 2024 T20 World Cup in Barbados by defeating South Africa in the thrilling final."
          ),
          QuizQuestion(
            question = "How many international centuries did Sachin Tendulkar score in his career?",
            options = listOf("90", "95", "100", "105"),
            correctIndex = 2,
            explanation = "Sachin Tendulkar is the only player to have scored 100 international centuries."
          ),
          QuizQuestion(
            question = "In which stadium is the world's largest cricket stadium located?",
            options = listOf("Melbourne", "Ahmedabad (Narendra Modi Stadium)", "Lord's London", "Sydney"),
            correctIndex = 1,
            explanation = "Narendra Modi Stadium in Ahmedabad, Gujarat has a seating capacity of 132,000 spectators."
          ),
          QuizQuestion(
            question = "Who hit six sixes in an over in the 2007 T20 World Cup?",
            options = listOf("MS Dhoni", "Yuvraj Singh", "Kieron Pollard", "AB de Villiers"),
            correctIndex = 1,
            explanation = "Yuvraj Singh hit 6 sixes in an over bowled by Stuart Broad in 2007."
          )
        )
      ),
      QuizCategory(
        id = "tech",
        title = "Tech & AI Mastermind",
        subtitle = "Gemini, ChatGPT, Coding & Gadgets",
        iconEmoji = "⚡",
        rewardCoins = 100L,
        questions = listOf(
          QuizQuestion(
            question = "Which company created the Gemini AI family of multimodal models?",
            options = listOf("OpenAI", "Google", "Microsoft", "Meta"),
            correctIndex = 1,
            explanation = "Google DeepMind built the Gemini AI models for multimodal reasoning."
          ),
          QuizQuestion(
            question = "What does 'UPI' stand for in digital payments?",
            options = listOf("Unified Payments Interface", "Universal Personal Identity", "United Payment Index", "Uniform Phone Instrument"),
            correctIndex = 0,
            explanation = "UPI stands for Unified Payments Interface, developed by NPCI."
          ),
          QuizQuestion(
            question = "Which programming language is the primary choice for modern native Android development?",
            options = listOf("Python", "Kotlin", "Swift", "C#"),
            correctIndex = 1,
            explanation = "Kotlin is Google's preferred official language for Android app development."
          ),
          QuizQuestion(
            question = "What does AI stand for?",
            options = listOf("Automated Internet", "Artificial Intelligence", "Advanced Integration", "App Interface"),
            correctIndex = 1,
            explanation = "AI stands for Artificial Intelligence."
          ),
          QuizQuestion(
            question = "Which tech company created ChatGPT?",
            options = listOf("Google", "OpenAI", "Apple", "Amazon"),
            correctIndex = 1,
            explanation = "ChatGPT is developed by OpenAI."
          )
        )
      ),
      QuizCategory(
        id = "gk",
        title = "India & General Knowledge",
        subtitle = "Geography, History & Facts",
        iconEmoji = "🇮🇳",
        rewardCoins = 90L,
        questions = listOf(
          QuizQuestion(
            question = "Which is the national river of India?",
            options = listOf("Yamuna", "Ganga", "Godavari", "Brahmaputra"),
            correctIndex = 1,
            explanation = "Ganga is the national river of India declared in 2008."
          ),
          QuizQuestion(
            question = "What is the capital of India?",
            options = listOf("Mumbai", "New Delhi", "Bengaluru", "Kolkata"),
            correctIndex = 1,
            explanation = "New Delhi is the capital city of India."
          ),
          QuizQuestion(
            question = "Which Indian state has the highest literacy rate?",
            options = listOf("Kerala", "Maharashtra", "Tamil Nadu", "Goa"),
            correctIndex = 0,
            explanation = "Kerala has consistently ranked highest in literacy in India."
          ),
          QuizQuestion(
            question = "Which space mission by ISRO successfully landed on the South Pole of Moon?",
            options = listOf("Chandrayaan-1", "Chandrayaan-2", "Chandrayaan-3", "Mangalyaan"),
            correctIndex = 2,
            explanation = "Chandrayaan-3 achieved history by soft-landing near the Moon's South Pole on Aug 23, 2023."
          ),
          QuizQuestion(
            question = "What is the currency of India?",
            options = listOf("Rupee (INR)", "Dollar", "Dinar", "Yen"),
            correctIndex = 0,
            explanation = "Indian Rupee (₹/INR) is the official currency."
          )
        )
      )
    )
  }
}
