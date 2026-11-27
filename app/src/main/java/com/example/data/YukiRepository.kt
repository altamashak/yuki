package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.*

class YukiRepository(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val random = SecureRandom()

    private var firebaseAuth: FirebaseAuth? = null
    private var firestore: FirebaseFirestore? = null
    private var isFirebaseAvailable = false

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isOnboardingComplete = MutableStateFlow<Boolean?>(null)
    val isOnboardingComplete: StateFlow<Boolean?> = _isOnboardingComplete.asStateFlow()

    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.map { list ->
        list.filterNot { it.isHidden }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val hiddenConversations: StateFlow<List<Conversation>> = _conversations.map { list ->
        list.filter { it.isHidden }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val _messages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    val messages: StateFlow<Map<String, List<Message>>> = _messages.asStateFlow()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.map { list ->
        list.filterNot { it.isHidden }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val hiddenContacts: StateFlow<List<Contact>> = _contacts.map { list ->
        list.filter { it.isHidden }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val _blockedUsers = MutableStateFlow<List<Contact>>(emptyList())
    val blockedUsers: StateFlow<List<Contact>> = _blockedUsers.asStateFlow()

    private val _stories = MutableStateFlow<List<Story>>(emptyList())
    val stories: StateFlow<List<Story>> = _stories.asStateFlow()

    private val _moments = MutableStateFlow<List<Moment>>(emptyList())
    val moments: StateFlow<List<Moment>> = _moments.asStateFlow()

    private val _momentComments = MutableStateFlow<Map<String, List<MomentComment>>>(emptyMap())
    val momentComments: StateFlow<Map<String, List<MomentComment>>> = _momentComments.asStateFlow()

    private val _savedMoments = MutableStateFlow<List<Moment>>(emptyList())
    val savedMoments: StateFlow<List<Moment>> = _savedMoments.asStateFlow()

    private val _calls = MutableStateFlow<List<CallRecord>>(emptyList())
    val calls: StateFlow<List<CallRecord>> = _calls.asStateFlow()

    private val _privacySettings = MutableStateFlow(PrivacySettings())
    val privacySettings: StateFlow<PrivacySettings> = _privacySettings.asStateFlow()

    private val _communities = MutableStateFlow<List<Community>>(emptyList())
    val communities: StateFlow<List<Community>> = _communities.asStateFlow()

    private val _activeSessions = MutableStateFlow<List<ActiveSession>>(emptyList())
    val activeSessions: StateFlow<List<ActiveSession>> = _activeSessions.asStateFlow()

    private val _reports = MutableStateFlow<List<ReportSubmission>>(emptyList())
    val reports: StateFlow<List<ReportSubmission>> = _reports.asStateFlow()

    private val _visitors = MutableStateFlow<List<ProfileVisitor>>(emptyList())
    val visitors: StateFlow<List<ProfileVisitor>> = _visitors.asStateFlow()

    private val prefs = context.applicationContext.getSharedPreferences("yuki_app_prefs", Context.MODE_PRIVATE)

    private val _coinBalance = MutableStateFlow(prefs.getInt("coin_balance", 75))
    val coinBalance: StateFlow<Int> = _coinBalance.asStateFlow()

    private val _walletTransactions = MutableStateFlow(YukiShowcaseSeeds.defaultWalletTransactions)
    val walletTransactions: StateFlow<List<WalletTransaction>> = _walletTransactions.asStateFlow()

    private val _dailyTasks = MutableStateFlow(YukiShowcaseSeeds.defaultDailyTasks)
    val dailyTasks: StateFlow<List<DailyTaskItem>> = _dailyTasks.asStateFlow()

    private val _rankingEntries = MutableStateFlow(YukiShowcaseSeeds.defaultRankingEntries)
    val rankingEntries: StateFlow<List<RankingEntry>> = _rankingEntries.asStateFlow()

    private val _events = MutableStateFlow(YukiShowcaseSeeds.defaultEvents)
    val events: StateFlow<List<YukiEvent>> = _events.asStateFlow()

    private val _themeMode = MutableStateFlow(prefs.getString("theme_mode", "System") ?: "System")
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _chatBackground = MutableStateFlow(prefs.getString("chat_background", "default") ?: "default")
    val chatBackground: StateFlow<String> = _chatBackground.asStateFlow()

    private val _notifMessages = MutableStateFlow(prefs.getBoolean("notif_messages", true))
    val notifMessages: StateFlow<Boolean> = _notifMessages.asStateFlow()

    private val _notifSound = MutableStateFlow(prefs.getBoolean("notif_sound", true))
    val notifSound: StateFlow<Boolean> = _notifSound.asStateFlow()

    private val _notifVibrate = MutableStateFlow(prefs.getBoolean("notif_vibrate", true))
    val notifVibrate: StateFlow<Boolean> = _notifVibrate.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _goldShopConfig = MutableStateFlow(
        GoldShopFeatureConfig(
            qrPaymentEnabled = false, // §8.0 Release Blocker: OFF by default until verified billing flag
            qrAssetPresent = checkQrAssetPresent()
        )
    )
    val goldShopConfig: StateFlow<GoldShopFeatureConfig> = _goldShopConfig.asStateFlow()

    private val _goldOrders = MutableStateFlow<List<GoldOrder>>(emptyList())
    val goldOrders: StateFlow<List<GoldOrder>> = _goldOrders.asStateFlow()

    private val _activeGoldOrder = MutableStateFlow<GoldOrder?>(null)
    val activeGoldOrder: StateFlow<GoldOrder?> = _activeGoldOrder.asStateFlow()

    private val _bubbleNormX = MutableStateFlow(prefs.getFloat("floating_bubble_x", 0.88f))
    val bubbleNormX: StateFlow<Float> = _bubbleNormX.asStateFlow()

    private val _bubbleNormY = MutableStateFlow(prefs.getFloat("floating_bubble_y", 0.56f))
    val bubbleNormY: StateFlow<Float> = _bubbleNormY.asStateFlow()

    init {
        initFirebase()
        initCleanSession()
    }

    private fun checkQrAssetPresent(): Boolean {
        return runCatching {
            context.applicationContext.assets.open("payment_qr.png").use { true }
        }.getOrDefault(false)
    }

    fun setBubblePosition(normX: Float, normY: Float) {
        val cx = normX.coerceIn(0.04f, 0.96f)
        val cy = normY.coerceIn(0.08f, 0.90f)
        _bubbleNormX.value = cx
        _bubbleNormY.value = cy
        prefs.edit()
            .putFloat("floating_bubble_x", cx)
            .putFloat("floating_bubble_y", cy)
            .apply()
    }

    fun clearBubblePosition() {
        _bubbleNormX.value = 0.88f
        _bubbleNormY.value = 0.56f
        prefs.edit()
            .remove("floating_bubble_x")
            .remove("floating_bubble_y")
            .apply()
    }

    /**
     * Gold Shop QR Purchase flow (§8). Fail-closed:
     * - Returns failure when qrPaymentEnabled == false or payment_qr.png asset is missing.
     * - Never auto-approves or credits Gold balance on proof submission.
     */
    fun createGoldOrder(pkg: GoldPackage): Result<GoldOrder> {
        val cfg = _goldShopConfig.value
        val qrPresent = checkQrAssetPresent()
        if (cfg.qrAssetPresent != qrPresent) {
            _goldShopConfig.value = cfg.copy(qrAssetPresent = qrPresent)
        }
        if (!cfg.qrPaymentEnabled || !qrPresent) {
            return Result.failure(
                IllegalStateException("Payment unavailable. Direct UPI QR payments are disabled until verified merchant billing is active.")
            )
        }
        val uid = _currentUser.value?.id.orEmpty()
        if (uid.isBlank()) {
            return Result.failure(IllegalStateException("Please sign in before purchasing Gold."))
        }
        val now = System.currentTimeMillis()
        val order = GoldOrder(
            id = "YKG-${now.toString().takeLast(6)}-${100 + random.nextInt(900)}",
            userId = uid,
            packageId = pkg.id,
            baseGold = pkg.baseGold,
            bonusGold = pkg.bonusGold,
            totalGold = pkg.totalGold,
            amountPaise = pkg.amountPaise,
            priceInr = pkg.priceInr,
            status = GoldOrderStatus.AWAITING_PAYMENT,
            createdAtMs = now,
            expiresAtMs = now + 15 * 60_000L
        )
        _goldOrders.value = listOf(order) + _goldOrders.value
        _activeGoldOrder.value = order
        return Result.success(order)
    }

    fun selectActiveGoldOrder(orderId: String) {
        _activeGoldOrder.value = _goldOrders.value.find { it.id == orderId }
    }

    fun validateProofAttachment(
        mimeType: String?,
        sizeBytes: Long,
        utr: String,
        confirmedPaid: Boolean
    ): Result<String> {
        val cleanUtr = utr.trim()
        if (!confirmedPaid) {
            return Result.failure(IllegalArgumentException("Please confirm that you paid this order."))
        }
        if (cleanUtr.length < 8 || cleanUtr.length > 32) {
            return Result.failure(IllegalArgumentException("Enter a valid 8–32 character UTR / transaction reference."))
        }
        val normalizedMime = mimeType?.lowercase().orEmpty()
        val allowed = normalizedMime in setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
        if (normalizedMime.isNotBlank() && !allowed) {
            return Result.failure(IllegalArgumentException("Only JPG, PNG, or WebP payment screenshots are accepted."))
        }
        if (sizeBytes > 8L * 1024L * 1024L) {
            return Result.failure(IllegalArgumentException("Screenshot file must be 8 MB or smaller."))
        }
        val duplicateAccepted = _goldOrders.value.any {
            it.utr.equals(cleanUtr, ignoreCase = true) &&
                it.status in setOf(GoldOrderStatus.PENDING, GoldOrderStatus.APPROVED, GoldOrderStatus.SUBMITTED)
        }
        if (duplicateAccepted) {
            return Result.failure(IllegalStateException("This UTR / transaction reference is already attached to another order."))
        }
        return Result.success(cleanUtr)
    }

    /**
     * Submits payment proof -> transitions to PENDING (NEVER auto-approves or credits Gold!).
     */
    fun submitGoldPaymentProof(
        orderId: String,
        proofUri: String?,
        utr: String,
        paymentDateNote: String,
        mimeType: String? = "image/png",
        sizeBytes: Long = 1024L,
        confirmedPaid: Boolean = true
    ): Result<GoldOrder> {
        val current = _goldOrders.value.find { it.id == orderId }
            ?: return Result.failure(IllegalStateException("Order not found."))
        if (proofUri.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Please upload a payment screenshot."))
        }
        if (System.currentTimeMillis() > current.expiresAtMs && current.status == GoldOrderStatus.AWAITING_PAYMENT) {
            val expired = current.copy(status = GoldOrderStatus.EXPIRED)
            updateGoldOrder(expired)
            return Result.failure(IllegalStateException("This order expired before submission."))
        }
        val validatedUtr = validateProofAttachment(mimeType, sizeBytes, utr, confirmedPaid)
            .getOrElse { err ->
                updateGoldOrder(current.copy(status = GoldOrderStatus.SUBMIT_FAILED, reviewReason = err.message))
                return Result.failure(err)
            }
        val pending = current.copy(
            status = GoldOrderStatus.PENDING,
            proofUri = proofUri,
            utr = validatedUtr,
            paymentDateNote = paymentDateNote.trim().take(64),
            submittedAtMs = System.currentTimeMillis(),
            reviewReason = null
        )
        updateGoldOrder(pending)
        return Result.success(pending)
    }

    fun expireGoldOrderIfNeeded(orderId: String, nowMs: Long = System.currentTimeMillis()) {
        val order = _goldOrders.value.find { it.id == orderId } ?: return
        if (order.status == GoldOrderStatus.AWAITING_PAYMENT && nowMs >= order.expiresAtMs) {
            updateGoldOrder(order.copy(status = GoldOrderStatus.EXPIRED))
        }
    }

    private fun updateGoldOrder(updated: GoldOrder) {
        _goldOrders.value = _goldOrders.value.map { if (it.id == updated.id) updated else it }
        if (_activeGoldOrder.value?.id == updated.id) {
            _activeGoldOrder.value = updated
        }
    }

    fun rechargeCoins(amount: Int) {
        if (amount <= 0) return
        val next = (_coinBalance.value + amount).coerceAtLeast(0)
        _coinBalance.value = next
        prefs.edit().putInt("coin_balance", next).apply()
        _walletTransactions.value = listOf(
            WalletTransaction(
                id = "wt_${System.currentTimeMillis()}",
                title = "Coin Recharge",
                subtitle = "+$amount Coins added",
                deltaCoins = amount,
                timestampText = "Just now"
            )
        ) + _walletTransactions.value
    }

    fun spendCoins(amount: Int, reason: String): Boolean {
        if (amount <= 0 || _coinBalance.value < amount) return false
        val next = _coinBalance.value - amount
        _coinBalance.value = next
        prefs.edit().putInt("coin_balance", next).apply()
        _walletTransactions.value = listOf(
            WalletTransaction(
                id = "wt_${System.currentTimeMillis()}",
                title = reason,
                subtitle = "Spent in app",
                deltaCoins = -amount,
                timestampText = "Just now"
            )
        ) + _walletTransactions.value
        return true
    }

    fun claimTask(taskId: String) {
        var rewardToAdd = 0
        var taskTitle = ""
        _dailyTasks.value = _dailyTasks.value.map { task ->
            if (task.id == taskId && !task.claimed && task.progress >= task.target) {
                rewardToAdd = task.rewardCoins
                taskTitle = task.title
                task.copy(claimed = true)
            } else task
        }
        if (rewardToAdd > 0) {
            val next = _coinBalance.value + rewardToAdd
            _coinBalance.value = next
            prefs.edit().putInt("coin_balance", next).apply()
            _walletTransactions.value = listOf(
                WalletTransaction(
                    id = "wt_${System.currentTimeMillis()}",
                    title = "Task Reward: $taskTitle",
                    subtitle = "Completed daily task",
                    deltaCoins = rewardToAdd,
                    timestampText = "Just now"
                )
            ) + _walletTransactions.value
        }
    }

    fun toggleJoinEvent(eventId: String) {
        _events.value = _events.value.map { ev ->
            if (ev.id == eventId) {
                val nowJoined = !ev.joined
                ev.copy(
                    joined = nowJoined,
                    participants = if (nowJoined) ev.participants + 1 else (ev.participants - 1).coerceAtLeast(0)
                )
            } else ev
        }
    }

    fun ensureShowcaseSeedsIfEmpty() {
        if (_contacts.value.isEmpty()) {
            _contacts.value = YukiShowcaseSeeds.defaultContacts
        }
        if (_conversations.value.isEmpty()) {
            _conversations.value = YukiShowcaseSeeds.defaultConversations
        }
        if (_messages.value.isEmpty()) {
            _messages.value = YukiShowcaseSeeds.defaultMessages
        }
        if (_stories.value.isEmpty()) {
            _stories.value = YukiShowcaseSeeds.defaultStories
        }
        if (_moments.value.isEmpty()) {
            _moments.value = YukiShowcaseSeeds.defaultMoments
        }
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    fun setChatBackground(bg: String) {
        _chatBackground.value = bg
        prefs.edit().putString("chat_background", bg).apply()
    }

    fun setNotificationPrefs(messages: Boolean? = null, sound: Boolean? = null, vibrate: Boolean? = null) {
        messages?.let {
            _notifMessages.value = it
            prefs.edit().putBoolean("notif_messages", it).apply()
        }
        sound?.let {
            _notifSound.value = it
            prefs.edit().putBoolean("notif_sound", it).apply()
        }
        vibrate?.let {
            _notifVibrate.value = it
            prefs.edit().putBoolean("notif_vibrate", it).apply()
        }
    }

    fun togglePinConversation(conversationId: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(isPinned = !it.isPinned) else it
        }
    }

    fun toggleMuteConversation(conversationId: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(isMuted = !it.isMuted) else it
        }
    }

    fun markConversationRead(conversationId: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(unreadCount = 0) else it
        }
    }

    private fun initFirebase() {
        try {
            firebaseAuth = FirebaseAuth.getInstance()
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            firestore = FirebaseFirestore.getInstance(dbId)
            isFirebaseAvailable = true
            Log.d("YukiRepository", "Firebase Auth & Firestore ($dbId) available")
        } catch (e: Exception) {
            isFirebaseAvailable = false
            Log.w("YukiRepository", "Firebase offline fallback active: ${e.message}")
        }
    }

    fun syncAuthenticatedUser(fbUser: FirebaseUser?) {
        if (fbUser == null) {
            _currentUser.value = null
            _isOnboardingComplete.value = null
            return
        }
        val uid = fbUser.uid
        val email = fbUser.email ?: ""
        val fallbackName = email.substringBefore("@")
            .split(".", "_", "-")
            .filter { it.isNotBlank() }
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
            .ifBlank { "YUKI Member" }
        val displayName = fbUser.displayName?.takeIf { it.isNotBlank() } ?: fallbackName
        val handle = "@" + displayName.lowercase().replace(Regex("[^a-z0-9_]+"), "_").trim('_').ifBlank { "yuki_user" }
        val avatar = fbUser.photoUrl?.toString() ?: ""
        val existing = _currentUser.value

        val localDone = prefs.getBoolean("onboarding_done_$uid", false)
        val localGender = prefs.getString("user_gender_$uid", "") ?: ""
        val localAge = prefs.getString("user_age_$uid", "") ?: ""

        val user = if (existing != null && existing.id == uid) {
            existing.copy(
                name = existing.name.ifBlank { displayName },
                email = email.ifBlank { existing.email },
                avatarUrl = existing.avatarUrl.ifBlank { avatar },
                gender = existing.gender.ifBlank { localGender },
                ageRange = existing.ageRange.ifBlank { localAge },
                onboardingCompleted = localDone
            )
        } else {
            User(
                id = uid,
                name = displayName,
                yukiId = generateYukiId(),
                username = handle,
                bio = "Calm conversations on 雪 YUKI.",
                avatarUrl = avatar,
                email = email,
                qrToken = generateQrToken(),
                gender = localGender,
                ageRange = localAge,
                onboardingCompleted = localDone,
                createdAt = System.currentTimeMillis()
            )
        }
        _currentUser.value = user
        if (localDone) {
            _isOnboardingComplete.value = true
        }

        val db = firestore
        if (db == null) {
            _isOnboardingComplete.value = localDone
            return
        }
        scope.launch {
            try {
                val docRef = db.collection("users").document(uid)
                val profileSettingsRef = docRef.collection("settings").document("profile")
                val snap = docRef.get().awaitResult()
                val profileSettingsSnap = profileSettingsRef.get().awaitResult()

                val remoteDone = profileSettingsSnap?.getBoolean("onboardingCompleted") == true
                val remoteGender = profileSettingsSnap?.getString("gender") ?: localGender
                val remoteAge = profileSettingsSnap?.getString("ageRange") ?: localAge
                val finalDone = localDone || remoteDone

                if (finalDone) {
                    prefs.edit()
                        .putBoolean("onboarding_done_$uid", true)
                        .putString("user_gender_$uid", remoteGender)
                        .putString("user_age_$uid", remoteAge)
                        .apply()
                }
                _isOnboardingComplete.value = finalDone

                if (snap != null && snap.exists()) {
                    val savedName = (snap.getString("name") ?: "").takeIf { it.isNotBlank() } ?: user.name
                    val savedYukiId = (snap.getString("yukiId") ?: "").takeIf { it.isNotBlank() } ?: user.yukiId
                    val savedUsername = (snap.getString("username") ?: "").takeIf { it.isNotBlank() } ?: user.username
                    val savedBio = snap.getString("bio") ?: user.bio
                    val savedAvatar = (snap.getString("avatarUrl") ?: "").takeIf { it.isNotBlank() } ?: user.avatarUrl
                    _currentUser.value = user.copy(
                        name = savedName,
                        yukiId = savedYukiId,
                        username = savedUsername,
                        bio = savedBio,
                        avatarUrl = savedAvatar,
                        gender = remoteGender,
                        ageRange = remoteAge,
                        onboardingCompleted = finalDone
                    )
                    docRef.update(
                        mapOf(
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val payload = mapOf(
                        "uid" to uid,
                        "name" to user.name.take(60),
                        "yukiId" to user.yukiId.take(20),
                        "username" to user.username.take(40),
                        "bio" to user.bio.take(240),
                        "avatarUrl" to user.avatarUrl.take(800),
                        "email" to user.email.take(120),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(payload)
                }
            } catch (e: Exception) {
                FirestoreErrorHandler.logFirestoreError(e, OperationType.WRITE, "users/$uid")
                if (_isOnboardingComplete.value == null) {
                    _isOnboardingComplete.value = localDone
                }
            }
        }
    }

    suspend fun completeUserOnboarding(
        name: String,
        gender: String,
        ageRange: String,
        avatarUrl: String
    ): Result<Unit> {
        val cleanName = name.trim().take(60)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your name"))
        }
        val uid = firebaseAuth?.currentUser?.uid ?: _currentUser.value?.id ?: return Result.failure(
            IllegalStateException("No authenticated user")
        )
        val current = _currentUser.value
        val updated = current?.copy(
            name = cleanName,
            gender = gender,
            ageRange = ageRange,
            avatarUrl = avatarUrl,
            onboardingCompleted = true
        )
        if (updated != null) {
            _currentUser.value = updated
        }
        prefs.edit()
            .putBoolean("onboarding_done_$uid", true)
            .putString("user_gender_$uid", gender)
            .putString("user_age_$uid", ageRange)
            .apply()
        _isOnboardingComplete.value = true

        val db = firestore ?: return Result.success(Unit)
        return try {
            val docRef = db.collection("users").document(uid)
            docRef.update(
                mapOf(
                    "name" to cleanName,
                    "avatarUrl" to avatarUrl.take(800),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitResult()
            docRef.collection("settings").document("profile").set(
                mapOf(
                    "gender" to gender,
                    "ageRange" to ageRange,
                    "onboardingCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.WRITE, "users/$uid/settings/profile")
            Result.success(Unit)
        }
    }

    private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T? =
        try {
            this.await()
        } catch (_: Exception) {
            null
        }

    fun generateYukiId(): String {
        // 9-digit non-zero starting ID: format "XXX XXX XXX"
        val firstDigit = 1 + random.nextInt(9)
        val remaining = (1..8).map { random.nextInt(10) }.joinToString("")
        val full = "$firstDigit$remaining"
        return "${full.substring(0, 3)} ${full.substring(3, 6)} ${full.substring(6, 9)}"
    }

    fun generateQrToken(): String {
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun initCleanSession() {
        val fbUser = firebaseAuth?.currentUser
        val id = fbUser?.uid ?: "user_${System.currentTimeMillis()}"
        val email = fbUser?.email ?: "altamashkhan27ah@gmail.com"
        val derivedName = email.substringBefore("@")
            .split(".", "_", "-")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        val name = fbUser?.displayName?.takeIf { it.isNotBlank() } ?: derivedName
        val handle = if (!fbUser?.displayName.isNullOrBlank()) "@${fbUser!!.displayName!!.lowercase().replace(" ", "_")}" else ""
        val avatar = fbUser?.photoUrl?.toString() ?: ""

        _currentUser.value = User(
            id = id,
            name = name,
            yukiId = generateYukiId(),
            username = handle,
            bio = "Minimalism in communication. 雪 YUKI.",
            avatarUrl = avatar,
            email = email,
            qrToken = generateQrToken(),
            createdAt = System.currentTimeMillis()
        )

        _activeSessions.value = listOf(
            ActiveSession(
                id = "sess_current",
                deviceName = "Android Device",
                platform = "Android",
                lastActive = "Active now",
                isCurrentDevice = true
            )
        )

        // Empty baseline as required by §9
        _conversations.value = emptyList()
        _messages.value = emptyMap()
        _contacts.value = emptyList()
        _blockedUsers.value = emptyList()
        _stories.value = emptyList()
        _moments.value = emptyList()
        _calls.value = emptyList()
        _savedMoments.value = emptyList()
        _communities.value = emptyList()
    }

    @androidx.annotation.VisibleForTesting
    fun loadDevSampleFixtures() {
        // Only invoked explicitly from tests; never invoked in app runtime
        val sampleContacts = listOf(
            Contact(
                id = "c_sakura",
                name = "Sakura Tanaka",
                yukiId = "819 402 771",
                username = "@sakura_t",
                bio = "Kyoto tea master & calligraphy artist 🍵",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400&auto=format&fit=crop&q=80",
                isOnline = true,
                hasMoment = true,
                momentImageUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=800&auto=format&fit=crop&q=80",
                momentCaption = "Morning frost in Arashiyama bamboo forest 🎋❄️",
                relationship = RelationshipStatus.CONTACT
            ),
            Contact(
                id = "c_kenji",
                name = "Kenji Sato",
                yukiId = "492 118 630",
                username = "@kenji_sato",
                bio = "Architectural acoustics | Tokyo",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&auto=format&fit=crop&q=80",
                isOnline = true,
                hasMoment = true,
                momentImageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=800&auto=format&fit=crop&q=80",
                momentCaption = "Tokyo snow dusk over Roppongi hills",
                relationship = RelationshipStatus.CONTACT
            )
        )
        _contacts.value = sampleContacts

        val initialConversations = listOf(
            Conversation(
                id = "conv_sakura",
                isGroup = false,
                title = "Sakura Tanaka",
                subtitle = "Online",
                avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400&auto=format&fit=crop&q=80",
                isPinned = true,
                unreadCount = 1,
                lastMessageText = "The winter exhibition layout looks serene ✨",
                lastMessageTime = "14:22",
                isOnline = true,
                hasUnseenMoment = true
            )
        )
        _conversations.value = initialConversations

        val sakuraMessages = listOf(
            Message(
                id = "m1",
                conversationId = "conv_sakura",
                senderId = "c_sakura",
                senderName = "Sakura Tanaka",
                text = "Konnichiwa! Welcome to 雪 YUKI.",
                timestamp = System.currentTimeMillis() - 3600000L,
                status = MessageStatus.READ,
                isSelf = false
            ),
            Message(
                id = "m2",
                conversationId = "conv_sakura",
                senderId = "c_sakura",
                senderName = "Sakura Tanaka",
                text = "The winter exhibition layout looks serene ✨",
                timestamp = System.currentTimeMillis() - 1800000L,
                status = MessageStatus.READ,
                isSelf = false
            )
        )
        _messages.value = mapOf("conv_sakura" to sakuraMessages)

        _stories.value = listOf(
            Story(
                id = "s_sakura",
                userId = "c_sakura",
                userName = "Sakura Tanaka",
                userAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400&auto=format&fit=crop&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=800&auto=format&fit=crop&q=80",
                caption = "Morning snow in Kyoto garden 🌸"
            )
        )

        _moments.value = listOf(
            Moment(
                id = "m_sample_1",
                userId = "c_sakura",
                userName = "Sakura Tanaka",
                userUsername = "@sakura_t",
                userAvatar = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=400&auto=format&fit=crop&q=80",
                imageUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=800&auto=format&fit=crop&q=80",
                caption = "Morning frost in Arashiyama bamboo forest 🎋❄️",
                likeCount = 14,
                isLiked = false,
                commentsCount = 2,
                isFollowingAuthor = true
            )
        )
    }

    fun getUserProfile(userId: String): Contact? {
        val user = _currentUser.value
        if (user != null && (userId == user.id || userId == "self" || userId == "me")) {
            return Contact(
                id = user.id,
                name = user.name,
                yukiId = user.yukiId,
                username = user.username,
                bio = user.bio,
                avatarUrl = user.avatarUrl,
                isOnline = true,
                relationship = RelationshipStatus.SELF
            )
        }
        val found = _contacts.value.find { it.id == userId }
        if (found != null) return found

        val blocked = _blockedUsers.value.find { it.id == userId }
        if (blocked != null) return blocked.copy(relationship = RelationshipStatus.BLOCKED_BY_ME)

        return null
    }

    fun sendMessage(
        conversationId: String,
        text: String,
        type: MessageType = MessageType.TEXT,
        mediaUrl: String? = null,
        voiceDurationSec: Int = 0,
        replyTo: Message? = null
    ) {
        val user = _currentUser.value ?: return
        val newMsg = Message(
            id = "msg_${System.currentTimeMillis()}",
            conversationId = conversationId,
            senderId = user.id,
            senderName = user.name,
            text = text,
            timestamp = System.currentTimeMillis(),
            status = MessageStatus.SENT,
            type = type,
            mediaUrl = mediaUrl,
            voiceDurationSec = voiceDurationSec,
            replyToId = replyTo?.id,
            replyToText = replyTo?.text,
            isSelf = true
        )

        val currentList = _messages.value[conversationId] ?: emptyList()
        val updatedList = currentList + newMsg
        _messages.value = _messages.value + (conversationId to updatedList)

        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val timeStr = timeFormat.format(Date())
        val preview = when (type) {
            MessageType.TEXT -> text
            MessageType.IMAGE -> "📷 Photo"
            MessageType.VOICE -> "🎤 Voice note (${voiceDurationSec}s)"
            MessageType.LOCATION -> "📍 Location"
            MessageType.SYSTEM -> text
        }

        _conversations.value = _conversations.value.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    lastMessageText = preview,
                    lastMessageTime = timeStr
                )
            } else conv
        }

        if (isFirebaseAvailable) {
            try {
                val firestoreMsg = hashMapOf(
                    "id" to newMsg.id,
                    "conversationId" to conversationId,
                    "senderId" to newMsg.senderId,
                    "senderName" to newMsg.senderName,
                    "text" to newMsg.text,
                    "timestamp" to newMsg.timestamp,
                    "status" to newMsg.status.name,
                    "type" to newMsg.type.name,
                    "mediaUrl" to newMsg.mediaUrl,
                    "voiceDurationSec" to newMsg.voiceDurationSec
                )
                firestore?.collection("conversations")
                    ?.document(conversationId)
                    ?.collection("messages")
                    ?.document(newMsg.id)
                    ?.set(firestoreMsg)
            } catch (e: Exception) {
                Log.w("YukiRepository", "Firestore write: ${e.message}")
            }
        }
    }

    fun lookupYukiUser(query: String): Contact? {
        val clean = query.replace("YK-", "").replace(" ", "").trim()
        val inContacts = _contacts.value.find {
            it.yukiId.replace(" ", "") == clean ||
                it.id.equals(query.trim(), ignoreCase = true) ||
                it.username.equals(query.trim(), ignoreCase = true)
        }
        return inContacts
    }

    suspend fun lookupYukiUserRemote(query: String): Result<Contact?> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return Result.success(null)
        lookupYukiUser(trimmed)?.let { return Result.success(it) }
        val db = firestore ?: return Result.success(null)
        return try {
            val byUidSnap = db.collection("users").document(trimmed).get().awaitResult()
            if (byUidSnap != null && byUidSnap.exists()) {
                return Result.success(contactFromUserDoc(byUidSnap))
            }
            val cleanDigits = trimmed.replace("YK-", "").replace(" ", "")
            val formatted = if (cleanDigits.length == 9 && cleanDigits.all { it.isDigit() }) {
                "${cleanDigits.substring(0, 3)} ${cleanDigits.substring(3, 6)} ${cleanDigits.substring(6, 9)}"
            } else trimmed
            val byYukiId = db.collection("users")
                .whereEqualTo("yukiId", formatted)
                .limit(1)
                .get()
                .awaitResult()
            val match = byYukiId?.documents?.firstOrNull()?.let { contactFromUserDoc(it) }
            Result.success(match)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun contactFromUserDoc(doc: com.google.firebase.firestore.DocumentSnapshot): Contact {
        val uid = doc.getString("uid") ?: doc.id
        return Contact(
            id = uid,
            name = doc.getString("name") ?: "YUKI Member",
            yukiId = doc.getString("yukiId") ?: "",
            username = doc.getString("username") ?: "",
            bio = doc.getString("bio") ?: "",
            avatarUrl = doc.getString("avatarUrl") ?: "",
            isOnline = false,
            relationship = if (uid == _currentUser.value?.id) RelationshipStatus.SELF
            else if (_contacts.value.any { it.id == uid }) RelationshipStatus.CONTACT
            else RelationshipStatus.NONE
        )
    }

    fun addContact(contact: Contact) {
        val updated = contact.copy(relationship = RelationshipStatus.CONTACT)
        if (_contacts.value.none { it.id == contact.id }) {
            _contacts.value = _contacts.value + updated
        }
        // Create conversation if not exists
        if (_conversations.value.none { it.title == contact.name }) {
            val newConv = Conversation(
                id = "conv_${contact.id}",
                isGroup = false,
                title = contact.name,
                subtitle = if (contact.isOnline) "Online" else contact.lastSeen,
                avatarUrl = contact.avatarUrl,
                lastMessageText = "Contact connected",
                lastMessageTime = "Just now",
                isOnline = contact.isOnline
            )
            _conversations.value = listOf(newConv) + _conversations.value
        }
    }

    fun removeContact(contactId: String) {
        _contacts.value = _contacts.value.filterNot { it.id == contactId }
    }

    fun blockUser(contact: Contact) {
        removeContact(contact.id)
        val blocked = contact.copy(relationship = RelationshipStatus.BLOCKED_BY_ME)
        if (_blockedUsers.value.none { it.id == contact.id }) {
            _blockedUsers.value = _blockedUsers.value + blocked
        }
        _conversations.value = _conversations.value.filterNot { it.title == contact.name }
    }

    fun unblockUser(contactId: String) {
        val blocked = _blockedUsers.value.find { it.id == contactId }
        _blockedUsers.value = _blockedUsers.value.filterNot { it.id == contactId }
        if (blocked != null) {
            val unblocked = blocked.copy(relationship = RelationshipStatus.NONE)
            _contacts.value = _contacts.value + unblocked
        }
    }

    fun createGroup(name: String, memberIds: List<String>): Conversation {
        val newConv = Conversation(
            id = "group_${System.currentTimeMillis()}",
            isGroup = true,
            title = name,
            subtitle = "${memberIds.size + 1} members",
            avatarUrl = "",
            lastMessageText = "Group created",
            lastMessageTime = "Just now",
            memberCount = memberIds.size + 1
        )
        _conversations.value = listOf(newConv) + _conversations.value
        return newConv
    }

    fun createCommunity(name: String, description: String): Community {
        val newComm = Community(
            id = "comm_${System.currentTimeMillis()}",
            name = name,
            description = description,
            avatarUrl = "",
            memberCount = 1,
            announcement = "Welcome to $name!",
            channels = listOf("announcements", "general", "resources")
        )
        _communities.value = listOf(newComm) + _communities.value
        return newComm
    }

    fun hideConversation(conversationId: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(isHidden = true) else it
        }
        val conv = _conversations.value.find { it.id == conversationId }
        if (conv != null) {
            _contacts.value = _contacts.value.map {
                if (it.name == conv.title) it.copy(isHidden = true) else it
            }
        }
    }

    fun unhideConversation(conversationId: String) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(isHidden = false) else it
        }
        val conv = _conversations.value.find { it.id == conversationId }
        if (conv != null) {
            _contacts.value = _contacts.value.map {
                if (it.name == conv.title) it.copy(isHidden = false) else it
            }
        }
    }

    fun isConversationHidden(conversationId: String): Boolean {
        return _conversations.value.find { it.id == conversationId }?.isHidden == true
    }

    fun reportUserOrContent(targetType: String, targetId: String, targetName: String, reason: String, note: String) {
        val submission = ReportSubmission(
            id = "rep_${System.currentTimeMillis()}",
            targetType = targetType,
            targetId = targetId,
            targetName = targetName,
            reason = reason,
            note = note
        )
        _reports.value = _reports.value + submission
    }

    fun postStory(mediaUrl: String, caption: String) {
        val user = _currentUser.value ?: return
        val newStory = Story(
            id = "story_${System.currentTimeMillis()}",
            userId = user.id,
            userName = user.name,
            userAvatar = user.avatarUrl,
            mediaUrl = mediaUrl,
            caption = caption,
            timestamp = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 86400000L,
            isOwn = true
        )
        _stories.value = listOf(newStory) + _stories.value
    }

    fun deleteOwnStory(storyId: String) {
        _stories.value = _stories.value.filterNot { it.id == storyId }
    }

    fun postMoment(imageUrl: String, caption: String) {
        val user = _currentUser.value ?: return
        val newMoment = Moment(
            id = "moment_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            userName = user.name,
            userUsername = user.username,
            userAvatar = user.avatarUrl,
            imageUrl = imageUrl,
            caption = caption,
            timestamp = System.currentTimeMillis(),
            isFollowingAuthor = true
        )
        _moments.value = listOf(newMoment) + _moments.value
    }

    fun deleteOwnMoment(momentId: String) {
        _moments.value = _moments.value.filterNot { it.id == momentId }
        _savedMoments.value = _savedMoments.value.filterNot { it.id == momentId }
    }

    fun toggleLikeMoment(momentId: String) {
        _moments.value = _moments.value.map { m ->
            if (m.id == momentId) {
                val newLiked = !m.isLiked
                val newCount = if (newLiked) m.likeCount + 1 else (m.likeCount - 1).coerceAtLeast(0)
                m.copy(isLiked = newLiked, likeCount = newCount)
            } else m
        }
    }

    fun toggleReactMoment(momentId: String) {
        _moments.value = _moments.value.map { m ->
            if (m.id == momentId) {
                val nextReacted = !m.hasReacted
                val nextCount = if (nextReacted) m.reactionCount + 1 else (m.reactionCount - 1).coerceAtLeast(0)
                m.copy(hasReacted = nextReacted, reactionCount = nextCount)
            } else m
        }
    }

    fun toggleSaveMoment(momentId: String) {
        val moment = _moments.value.find { it.id == momentId } ?: return
        val isNowSaved = !moment.isSaved
        _moments.value = _moments.value.map {
            if (it.id == momentId) it.copy(isSaved = isNowSaved) else it
        }
        if (isNowSaved) {
            if (_savedMoments.value.none { it.id == momentId }) {
                _savedMoments.value = _savedMoments.value + moment.copy(isSaved = true)
            }
        } else {
            _savedMoments.value = _savedMoments.value.filterNot { it.id == momentId }
        }
    }

    fun addMomentComment(momentId: String, text: String) {
        val user = _currentUser.value ?: return
        val newComment = MomentComment(
            id = "comment_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}",
            momentId = momentId,
            userId = user.id,
            userName = user.name,
            userAvatar = user.avatarUrl,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        val currentList = _momentComments.value[momentId] ?: emptyList()
        _momentComments.value = _momentComments.value + (momentId to (currentList + newComment))
        _moments.value = _moments.value.map {
            if (it.id == momentId) it.copy(commentsCount = it.commentsCount + 1) else it
        }
    }

    fun toggleFollowUser(userId: String) {
        _moments.value = _moments.value.map {
            if (it.userId == userId) it.copy(isFollowingAuthor = !it.isFollowingAuthor) else it
        }
    }

    fun recordCall(contact: Contact, type: CallType, direction: CallDirection, durationText: String) {
        val call = CallRecord(
            id = "call_${System.currentTimeMillis()}",
            contactId = contact.id,
            contactName = contact.name,
            contactAvatar = contact.avatarUrl,
            type = type,
            direction = direction,
            timestamp = System.currentTimeMillis(),
            durationText = durationText
        )
        _calls.value = listOf(call) + _calls.value
    }

    fun setDisappearingTtl(conversationId: String, ttlSeconds: Long) {
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(disappearingTtlSeconds = ttlSeconds) else it
        }
        val ttlText = when (ttlSeconds) {
            0L -> "Disappearing messages turned off."
            86400L -> "Disappearing messages set to 24 hours."
            604800L -> "Disappearing messages set to 7 days."
            2592000L -> "Disappearing messages set to 30 days."
            else -> "Disappearing messages updated."
        }
        sendMessage(conversationId, ttlText, MessageType.SYSTEM)
    }

    fun clearChat(conversationId: String) {
        _messages.value = _messages.value + (conversationId to emptyList())
        _conversations.value = _conversations.value.map {
            if (it.id == conversationId) it.copy(lastMessageText = "Chat cleared", unreadCount = 0) else it
        }
    }

    fun deleteConversation(conversationId: String) {
        _conversations.value = _conversations.value.filterNot { it.id == conversationId }
        _messages.value = _messages.value.filterKeys { it != conversationId }
    }

    fun runAutoChatCleanup24h() {
        val cutoff = System.currentTimeMillis() - 86400000L
        val updatedMap = _messages.value.mapValues { (_, msgs) ->
            msgs.filter { it.timestamp > cutoff }
        }
        _messages.value = updatedMap
    }

    fun updatePrivacySettings(newSettings: PrivacySettings) {
        _privacySettings.value = newSettings
        if (newSettings.autoCleanup24h) {
            runAutoChatCleanup24h()
        }
        if (isFirebaseAvailable) {
            try {
                val userId = _currentUser.value?.id ?: "user_me"
                firestore?.collection("users")?.document(userId)?.collection("settings")
                    ?.document("privacy")?.set(newSettings, SetOptions.merge())
            } catch (e: Exception) {
                Log.w("YukiRepository", "Privacy sync: ${e.message}")
            }
        }
    }

    fun resetQrToken() {
        _currentUser.value = _currentUser.value?.copy(qrToken = generateQrToken())
    }

    fun updateUserProfile(name: String, username: String, bio: String, avatarUrl: String) {
        val updated = _currentUser.value?.copy(
            name = name,
            username = username,
            bio = bio,
            avatarUrl = avatarUrl
        ) ?: return
        _currentUser.value = updated
        val uid = firebaseAuth?.currentUser?.uid ?: return
        val db = firestore ?: return
        scope.launch {
            try {
                db.collection("users").document(uid).update(
                    mapOf(
                        "name" to name.take(60).ifBlank { "YUKI Member" },
                        "username" to username.take(40),
                        "bio" to bio.take(240),
                        "avatarUrl" to avatarUrl.take(800),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } catch (e: Exception) {
                FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    fun signOutOtherSessions() {
        _activeSessions.value = _activeSessions.value.filter { it.isCurrentDevice }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _isSearchActive.value = query.isNotBlank()
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _isSearchActive.value = false
    }

    fun recordProfileVisit(visitorId: String, visitorName: String, visitorAvatar: String) {
        if (!_privacySettings.value.appearInVisitors) return
        val newVisitor = ProfileVisitor(
            id = "vis_${System.currentTimeMillis()}",
            visitorId = visitorId,
            name = visitorName,
            avatarUrl = visitorAvatar,
            timeAgo = "Just now",
            timestamp = System.currentTimeMillis()
        )
        _visitors.value = listOf(newVisitor) + _visitors.value.filterNot { it.visitorId == visitorId }
    }

    fun deleteAccount(onSuccess: () -> Unit) {
        initCleanSession()
        onSuccess()
    }
}
