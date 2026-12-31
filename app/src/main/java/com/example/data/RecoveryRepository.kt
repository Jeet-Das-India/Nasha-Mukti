package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecoveryRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(createNamedFirestore(context))

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google to access your recovery records.")
        }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCravings(userId: String): Flow<List<CravingLog>> = flow {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val path = "users/$userId/cravings"
        emitAll(
            db.collection("users").document(userId).collection("cravings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CravingLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGoals(userId: String): Flow<List<SavingsGoal>> = flow {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val path = "users/$userId/goals"
        emitAll(
            db.collection("users").document(userId).collection("goals")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavingsGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCheckIns(userId: String): Flow<List<DailyCheckIn>> = flow {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val path = "users/$userId/checkins"
        emitAll(
            db.collection("users").document(userId).collection("checkins")
                .orderBy("dateKey", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DailyCheckIn::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTriggerPlans(userId: String): Flow<List<TriggerPlan>> = flow {
        require(userId.isNotBlank()) { "User ID cannot be blank" }
        val path = "users/$userId/plans"
        emitAll(
            db.collection("users").document(userId).collection("plans")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TriggerPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveInitialProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val safeName = profile.displayName.trim().take(80).ifEmpty { "Sankalp Warrior" }
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "email" to profile.email.trim().take(120),
                "contactPhone" to profile.contactPhone.trim().take(20),
                "recoveryEmail" to profile.recoveryEmail.trim().take(120),
                "buddyName" to profile.buddyName.trim().take(80),
                "buddyPhone" to profile.buddyPhone.trim().take(20),
                "stateCode" to profile.stateCode.trim().take(60),
                "languageCode" to profile.languageCode.take(10),
                "onboardingCompleted" to profile.onboardingCompleted,
                "tobaccoTypes" to profile.tobaccoTypes.take(6),
                "dailyUnits" to profile.dailyUnits.coerceIn(0, 200),
                "dailySpendInr" to profile.dailySpendInr.coerceIn(0, 25000),
                "yearsUsed" to profile.yearsUsed.coerceIn(0, 80),
                "triggers" to profile.triggers.take(10),
                "motivation" to profile.motivation.trim().take(160),
                "quitStartMillis" to profile.quitStartMillis.coerceIn(0L, 4102444800000L),
                "longestStreakDays" to profile.longestStreakDays.coerceIn(0, 36500),
                "totalResets" to profile.totalResets.coerceIn(0, 1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val allowed = setOf(
                "displayName", "email", "contactPhone", "recoveryEmail",
                "buddyName", "buddyPhone",
                "stateCode", "languageCode", "onboardingCompleted", "tobaccoTypes",
                "dailyUnits", "dailySpendInr", "yearsUsed", "triggers", "motivation",
                "quitStartMillis", "longestStreakDays", "totalResets"
            )
            val safeMap = fields.filterKeys { it in allowed }.toMutableMap()
            safeMap["updatedAt"] = FieldValue.serverTimestamp()
            db.collection("users").document(uid).update(safeMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCraving(log: CravingLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cravings"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cravings").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "intensity" to log.intensity.coerceIn(1, 10),
                "tobaccoType" to log.tobaccoType.trim().take(30).ifEmpty { TobaccoType.CIGARETTE.code },
                "trigger" to log.trigger.trim().take(60).ifEmpty { TriggerType.STRESS.code },
                "copingAction" to log.copingAction.trim().take(80),
                "resisted" to log.resisted,
                "note" to log.note.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCraving(log: CravingLog): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cravings/${log.id}"
        return try {
            val uid = requireUserId()
            require(log.id.isNotBlank()) { "Craving ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("cravings").document(log.id)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "intensity" to log.intensity.coerceIn(1, 10),
                    "tobaccoType" to log.tobaccoType.trim().take(30).ifEmpty { TobaccoType.CIGARETTE.code },
                    "trigger" to log.trigger.trim().take(60).ifEmpty { TriggerType.STRESS.code },
                    "copingAction" to log.copingAction.trim().take(80),
                    "resisted" to log.resisted,
                    "note" to log.note.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCraving(cravingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cravings/$cravingId"
        return try {
            val uid = requireUserId()
            require(cravingId.isNotBlank()) { "Craving ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("cravings").document(cravingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addGoal(title: String, targetAmountInr: Int, iconKey: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Goal title cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("goals").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "targetAmountInr" to targetAmountInr.coerceIn(1, 10000000),
                "iconKey" to iconKey.trim().take(30).ifEmpty { "GOLD" },
                "achieved" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoalAchieved(goalId: String, achieved: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            require(goalId.isNotBlank()) { "Goal ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.update(
                mapOf("achieved" to achieved, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoal(goalId: String, title: String, targetAmountInr: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            require(goalId.isNotBlank()) { "Goal ID cannot be blank" }
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "Goal title cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "targetAmountInr" to targetAmountInr.coerceIn(1, 10000000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            require(goalId.isNotBlank()) { "Goal ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTodayCheckIn(
        tobaccoFree: Boolean,
        mood: Int,
        energy: Int,
        pranayamaDone: Boolean,
        peakTrigger: String = "",
        note: String = ""
    ): Result<Unit> {
        val dateKey = todayDateKey()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checkins/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("checkins").document(dateKey)
            docPath = docRef.path
            val existing = docRef.get().await()
            val cleanTrigger = peakTrigger.trim().take(60)
            val cleanNote = note.trim().take(240)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "tobaccoFree" to tobaccoFree,
                        "mood" to mood.coerceIn(1, 5),
                        "energy" to energy.coerceIn(1, 5),
                        "pranayamaDone" to pranayamaDone,
                        "peakTrigger" to cleanTrigger,
                        "note" to cleanNote,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "tobaccoFree" to tobaccoFree,
                        "mood" to mood.coerceIn(1, 5),
                        "energy" to energy.coerceIn(1, 5),
                        "pranayamaDone" to pranayamaDone,
                        "peakTrigger" to cleanTrigger,
                        "note" to cleanNote,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTriggerPlan(trigger: String, copingAction: String, thenPlan: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans"
        return try {
            val uid = requireUserId()
            val cleanPlan = thenPlan.trim().take(240)
            require(cleanPlan.isNotEmpty()) { "Plan description cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("plans").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "trigger" to trigger.trim().take(60).ifEmpty { TriggerType.CHAI_BREAK.code },
                    "copingAction" to copingAction.trim().take(80).ifEmpty { CopingAction.SAUNF_CHEW.code },
                    "thenPlan" to cleanPlan,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTriggerPlan(planId: String, trigger: String, copingAction: String, thenPlan: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank()) { "Plan ID cannot be blank" }
            val cleanPlan = thenPlan.trim().take(240)
            require(cleanPlan.isNotEmpty()) { "Plan description cannot be empty" }
            val docRef = db.collection("users").document(uid).collection("plans").document(planId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "trigger" to trigger.trim().take(60).ifEmpty { TriggerType.CHAI_BREAK.code },
                    "copingAction" to copingAction.trim().take(80).ifEmpty { CopingAction.SAUNF_CHEW.code },
                    "thenPlan" to cleanPlan,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTriggerPlan(planId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/plans/$planId"
        return try {
            val uid = requireUserId()
            require(planId.isNotBlank()) { "Plan ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("plans").document(planId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val subCollections = listOf("cravings", "goals", "checkins", "plans")
            for (name in subCollections) {
                val snap = userRef.collection(name).get().await()
                for (doc in snap.documents) {
                    doc.reference.delete().await()
                }
            }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun createNamedFirestore(context: Context): FirebaseFirestore {
            val appCtx = context.applicationContext
            val db = FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                db.firestoreSettings = settings
            } catch (_: Exception) {
                // Settings already locked after first use; safe to continue with cached instance.
            }
            return db
        }
    }
}
