package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.CardMasteryStatus
import com.example.data.model.CardProgress
import com.example.data.model.CustomFlashcard
import com.example.data.model.FlashcardType
import com.example.data.model.RefresherProgress
import com.example.data.model.UserStudyProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class StatsFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val idRegex = Regex("^[a-zA-Z0-9_\\-]+$")

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) {
            "User must be signed in with Google before accessing Firestore."
        }
        if (expectedUserId != null) {
            check(uid == expectedUserId) {
                "Signed-in user changed; refusing cross-user Firestore operation."
            }
        }
        return uid
    }

    private fun validateId(id: String, label: String) {
        require(id.isNotBlank() && id.length <= 80 && idRegex.matches(id)) {
            "Invalid $label identifier."
        }
    }

    private fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(cal.time)
    }

    fun observeStudyProfile(userId: String): Flow<UserStudyProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserStudyProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeCardProgress(userId: String): Flow<List<CardProgress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/card_progress"
        emitAll(
            db.collection("users").document(uid).collection("card_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CardProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeCustomCards(userId: String): Flow<List<CustomFlashcard>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/custom_cards"
        emitAll(
            db.collection("users").document(uid).collection("custom_cards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomFlashcard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeRefresherProgress(userId: String): Flow<List<RefresherProgress>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/refresher_progress"
        emitAll(
            db.collection("users").document(uid).collection("refresher_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RefresherProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }

    suspend fun ensureProfileExists(userId: String, rawDisplayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeName = rawDisplayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
                ?: "AP Stats Learner"
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "streakDays" to 0L,
                    "totalReviews" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordCardReview(
        userId: String,
        cardId: String,
        unitId: String,
        status: CardMasteryStatus,
        existingProgress: CardProgress?,
        currentProfile: UserStudyProfile?
    ): Result<Unit> {
        val path = "users/$userId/card_progress/$cardId"
        return try {
            val uid = requireUserId(userId)
            validateId(cardId, "cardId")
            require(unitId.isNotBlank() && unitId.length <= 40) { "Invalid unitId." }

            val cardRef = db.collection("users").document(uid)
                .collection("card_progress").document(cardId)

            if (existingProgress == null) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "cardId" to cardId,
                    "unitId" to unitId,
                    "status" to status.name,
                    "reviewCount" to 1L,
                    "bookmarked" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                cardRef.set(createPayload).await()
            } else {
                val nextCount = (existingProgress.reviewCount + 1L).coerceAtMost(100000L)
                val updatePayload = mapOf(
                    "status" to status.name,
                    "reviewCount" to nextCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                cardRef.update(updatePayload).await()
            }

            incrementStudyProfileStats(uid, currentProfile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun incrementStudyProfileStats(
        uid: String,
        currentProfile: UserStudyProfile?
    ) {
        val profileRef = db.collection("users").document(uid)
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()

        val snapshot = if (currentProfile != null) null else profileRef.get().await()
        val existing = currentProfile ?: snapshot?.takeIf { it.exists() }
            ?.toObject(UserStudyProfile::class.java)

        if (existing == null) {
            val createPayload = mapOf(
                "userId" to uid,
                "displayName" to (auth.currentUser?.displayName?.trim()?.take(60)
                    ?.takeIf { it.isNotEmpty() } ?: "AP Stats Learner"),
                "streakDays" to 1L,
                "totalReviews" to 1L,
                "lastStudiedDay" to today,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            profileRef.set(createPayload).await()
        } else {
            val newStreak = when (existing.lastStudiedDay) {
                today -> existing.streakDays.coerceAtLeast(1L)
                yesterday -> (existing.streakDays + 1L).coerceAtMost(36500L)
                else -> 1L
            }
            val newTotal = (existing.totalReviews + 1L).coerceAtMost(1000000L)
            profileRef.update(
                mapOf(
                    "streakDays" to newStreak,
                    "totalReviews" to newTotal,
                    "lastStudiedDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun toggleCardBookmark(
        userId: String,
        cardId: String,
        unitId: String,
        existingProgress: CardProgress?
    ): Result<Unit> {
        val path = "users/$userId/card_progress/$cardId"
        return try {
            val uid = requireUserId(userId)
            validateId(cardId, "cardId")
            require(unitId.isNotBlank() && unitId.length <= 40) { "Invalid unitId." }

            val cardRef = db.collection("users").document(uid)
                .collection("card_progress").document(cardId)

            if (existingProgress == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "cardId" to cardId,
                    "unitId" to unitId,
                    "status" to CardMasteryStatus.NEW.name,
                    "reviewCount" to 0L,
                    "bookmarked" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                cardRef.set(payload).await()
            } else {
                cardRef.update(
                    mapOf(
                        "bookmarked" to !existingProgress.bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun restoreCardProgress(
        userId: String,
        cardId: String,
        unitId: String,
        previousProgress: CardProgress?
    ): Result<Unit> {
        val path = "users/$userId/card_progress/$cardId"
        return try {
            val uid = requireUserId(userId)
            validateId(cardId, "cardId")
            val cardRef = db.collection("users").document(uid)
                .collection("card_progress").document(cardId)
            if (previousProgress == null) {
                cardRef.delete().await()
            } else {
                cardRef.update(
                    mapOf(
                        "status" to previousProgress.status,
                        "reviewCount" to previousProgress.reviewCount,
                        "bookmarked" to previousProgress.bookmarked,
                        "unitId" to unitId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCustomCard(
        userId: String,
        unitId: String,
        cardType: FlashcardType,
        frontTitle: String,
        frontPrompt: String,
        formula: String?,
        backAnswer: String,
        examTip: String?
    ): Result<String> {
        var path = "users/$userId/custom_cards"
        return try {
            val uid = requireUserId(userId)
            val trimmedTitle = frontTitle.trim()
            val trimmedPrompt = frontPrompt.trim()
            val trimmedAnswer = backAnswer.trim()
            val trimmedFormula = formula?.trim()?.takeIf { it.isNotEmpty() }
            val trimmedTip = examTip?.trim()?.takeIf { it.isNotEmpty() }

            require(unitId.isNotBlank() && unitId.length <= 40) { "Select a valid AP unit." }
            require(trimmedTitle.length in 1..140) { "Title must be 1 to 140 characters." }
            require(trimmedPrompt.length in 1..400) { "Prompt must be 1 to 400 characters." }
            require(trimmedAnswer.length in 1..600) { "Answer must be 1 to 600 characters." }
            require(trimmedFormula == null || trimmedFormula.length <= 240) { "Formula must be at most 240 characters." }
            require(trimmedTip == null || trimmedTip.length <= 300) { "Exam tip must be at most 300 characters." }

            val docRef = db.collection("users").document(uid).collection("custom_cards").document()
            path = docRef.path

            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "unitId" to unitId,
                "cardType" to cardType.name,
                "frontTitle" to trimmedTitle,
                "frontPrompt" to trimmedPrompt,
                "formula" to trimmedFormula,
                "backAnswer" to trimmedAnswer,
                "examTip" to trimmedTip,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCustomCard(
        userId: String,
        cardId: String,
        unitId: String,
        cardType: FlashcardType,
        frontTitle: String,
        frontPrompt: String,
        formula: String?,
        backAnswer: String,
        examTip: String?
    ): Result<Unit> {
        val path = "users/$userId/custom_cards/$cardId"
        return try {
            val uid = requireUserId(userId)
            validateId(cardId, "cardId")
            val trimmedTitle = frontTitle.trim()
            val trimmedPrompt = frontPrompt.trim()
            val trimmedAnswer = backAnswer.trim()
            val trimmedFormula = formula?.trim()?.takeIf { it.isNotEmpty() }
            val trimmedTip = examTip?.trim()?.takeIf { it.isNotEmpty() }

            require(unitId.isNotBlank() && unitId.length <= 40) { "Select a valid AP unit." }
            require(trimmedTitle.length in 1..140) { "Title must be 1 to 140 characters." }
            require(trimmedPrompt.length in 1..400) { "Prompt must be 1 to 400 characters." }
            require(trimmedAnswer.length in 1..600) { "Answer must be 1 to 600 characters." }
            require(trimmedFormula == null || trimmedFormula.length <= 240) { "Formula must be at most 240 characters." }
            require(trimmedTip == null || trimmedTip.length <= 300) { "Exam tip must be at most 300 characters." }

            val updatePayload = mutableMapOf<String, Any>(
                "unitId" to unitId,
                "cardType" to cardType.name,
                "frontTitle" to trimmedTitle,
                "frontPrompt" to trimmedPrompt,
                "backAnswer" to trimmedAnswer,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            updatePayload["formula"] = trimmedFormula ?: FieldValue.delete()
            updatePayload["examTip"] = trimmedTip ?: FieldValue.delete()

            db.collection("users").document(uid)
                .collection("custom_cards").document(cardId)
                .update(updatePayload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomCard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/custom_cards/$cardId"
        return try {
            val uid = requireUserId(userId)
            validateId(cardId, "cardId")
            db.collection("users").document(uid)
                .collection("custom_cards").document(cardId)
                .delete()
                .await()
            // Also clean up any progress doc if it exists
            db.collection("users").document(uid)
                .collection("card_progress").document(cardId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRefresherProgress(
        userId: String,
        topicId: String,
        unitId: String,
        completed: Boolean,
        bookmarked: Boolean,
        existingProgress: RefresherProgress?
    ): Result<Unit> {
        val path = "users/$userId/refresher_progress/$topicId"
        return try {
            val uid = requireUserId(userId)
            validateId(topicId, "topicId")
            require(unitId.isNotBlank() && unitId.length <= 40) { "Invalid unitId." }

            val docRef = db.collection("users").document(uid)
                .collection("refresher_progress").document(topicId)

            if (existingProgress == null) {
                val payload = mapOf(
                    "userId" to uid,
                    "topicId" to topicId,
                    "unitId" to unitId,
                    "completed" to completed,
                    "bookmarked" to bookmarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "bookmarked" to bookmarked,
                        "unitId" to unitId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
