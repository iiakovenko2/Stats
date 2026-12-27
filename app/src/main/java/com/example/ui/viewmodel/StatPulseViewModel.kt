package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.ApStatsCurriculum
import com.example.data.curriculum.ApStatsFlashcards
import com.example.data.model.CardMasteryStatus
import com.example.data.model.CardProgress
import com.example.data.model.CustomFlashcard
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardType
import com.example.data.model.RefresherProgress
import com.example.data.model.UserStudyProfile
import com.example.data.remote.StatsFirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FlashcardFilterMode(val label: String) {
    ALL("All"),
    NEEDS_REVIEW("Needs Review"),
    NEW("Unseen"),
    MASTERED("Mastered"),
    FORMULAS("Formulas"),
    DEFINITIONS("Definitions"),
    BOOKMARKED("Saved"),
    CUSTOM("My Cards")
}

data class SwipeUndoAction(
    val cardId: String,
    val unitId: String,
    val previousProgress: CardProgress?,
    val appliedStatus: CardMasteryStatus
)

data class DeckFilterState(
    val selectedUnitId: String? = null,
    val filterMode: FlashcardFilterMode = FlashcardFilterMode.ALL,
    val shuffledOrder: List<String>? = null,
    val completedCardIdsInSession: Set<String> = emptySet(),
    val sessionMasteredCount: Int = 0,
    val sessionReviewCount: Int = 0,
    val undoStack: List<SwipeUndoAction> = emptyList()
)

sealed interface SyncState<out T> {
    data object Loading : SyncState<Nothing>
    data class Success<T>(val data: T) : SyncState<T>
    data class Error(val message: String) : SyncState<Nothing>
}

data class StatPulseUiState(
    val isLoading: Boolean = true,
    val syncError: String? = null,
    val snackbarMessage: String? = null,
    val profile: UserStudyProfile? = null,
    val allCards: List<FlashcardItem> = ApStatsFlashcards.builtInCards,
    val progressByCardId: Map<String, CardProgress> = emptyMap(),
    val refresherProgressByTopicId: Map<String, RefresherProgress> = emptyMap(),
    val deckFilter: DeckFilterState = DeckFilterState(),
    val activeDeck: List<FlashcardItem> = emptyList(),
    val totalFilteredCount: Int = 0,
    val masteredCount: Int = 0,
    val needsReviewCount: Int = 0,
    val completedRefreshersCount: Int = 0
)

class StatPulseViewModel(
    private val repository: StatsFirestoreRepository,
    private val currentUserId: String,
    private val userDisplayName: String?
) : ViewModel() {

    private val _deckFilter = MutableStateFlow(DeckFilterState())
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private fun <T> Flow<T>.asSyncState(label: String): Flow<SyncState<T>> =
        map<T, SyncState<T>> { SyncState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(SyncState.Error(rootError.message ?: "Unable to sync $label."))
            }

    private val profileFlow: Flow<SyncState<UserStudyProfile?>> =
        repository.observeStudyProfile(currentUserId).asSyncState("study profile")

    private val cardProgressFlow: Flow<SyncState<List<CardProgress>>> =
        repository.observeCardProgress(currentUserId).asSyncState("flashcard progress")

    private val customCardsFlow: Flow<SyncState<List<CustomFlashcard>>> =
        repository.observeCustomCards(currentUserId).asSyncState("custom flashcards")

    private val refresherProgressFlow: Flow<SyncState<List<RefresherProgress>>> =
        repository.observeRefresherProgress(currentUserId).asSyncState("refresher progress")

    private val remoteDataFlow = combine(
        profileFlow,
        cardProgressFlow,
        customCardsFlow,
        refresherProgressFlow
    ) { profileState, cardState, customState, refresherState ->
        RemoteBundle(profileState, cardState, customState, refresherState)
    }

    val uiState: StateFlow<StatPulseUiState> = combine(
        remoteDataFlow,
        _deckFilter,
        _snackbarMessage
    ) { remote, filter, snackbar ->
        val errors = listOfNotNull(
            (remote.profile as? SyncState.Error)?.message,
            (remote.cardProgress as? SyncState.Error)?.message,
            (remote.customCards as? SyncState.Error)?.message,
            (remote.refresherProgress as? SyncState.Error)?.message
        )
        val isLoading = remote.cardProgress is SyncState.Loading &&
            remote.customCards is SyncState.Loading &&
            errors.isEmpty()

        val profile = (remote.profile as? SyncState.Success)?.data
        val progressList = (remote.cardProgress as? SyncState.Success)?.data.orEmpty()
        val customCards = (remote.customCards as? SyncState.Success)?.data.orEmpty()
        val refresherList = (remote.refresherProgress as? SyncState.Success)?.data.orEmpty()

        val progressByCardId = progressList.associateBy { it.cardId.ifBlank { it.id } }
        val refresherByTopicId = refresherList.associateBy { it.topicId.ifBlank { it.id } }

        val customItems = customCards
            .sortedByDescending { it.createdAt?.seconds ?: 0L }
            .map { it.toFlashcardItem() }
        val allCards = customItems + ApStatsFlashcards.builtInCards

        val filtered = allCards.filter { card ->
            val unitMatch = filter.selectedUnitId == null || card.unitId == filter.selectedUnitId
            val progress = progressByCardId[card.id]
            val status = progress?.masteryStatus() ?: CardMasteryStatus.NEW
            val modeMatch = when (filter.filterMode) {
                FlashcardFilterMode.ALL -> true
                FlashcardFilterMode.NEEDS_REVIEW -> status == CardMasteryStatus.NEEDS_REVIEW
                FlashcardFilterMode.NEW -> status == CardMasteryStatus.NEW
                FlashcardFilterMode.MASTERED -> status == CardMasteryStatus.MASTERED
                FlashcardFilterMode.FORMULAS -> card.type == FlashcardType.FORMULA || !card.formula.isNullOrBlank()
                FlashcardFilterMode.DEFINITIONS -> card.type == FlashcardType.DEFINITION
                FlashcardFilterMode.BOOKMARKED -> progress?.bookmarked == true
                FlashcardFilterMode.CUSTOM -> card.customCard
            }
            unitMatch && modeMatch
        }

        val orderedFiltered = if (filter.shuffledOrder != null) {
            val orderIndex = filter.shuffledOrder.withIndex().associate { (i, id) -> id to i }
            filtered.sortedBy { orderIndex[it.id] ?: Int.MAX_VALUE }
        } else {
            filtered
        }

        val remainingDeck = orderedFiltered.filterNot { it.id in filter.completedCardIdsInSession }

        val masteredCount = allCards.count { card ->
            progressByCardId[card.id]?.masteryStatus() == CardMasteryStatus.MASTERED
        }
        val needsReviewCount = allCards.count { card ->
            progressByCardId[card.id]?.masteryStatus() == CardMasteryStatus.NEEDS_REVIEW
        }
        val completedRefreshersCount = ApStatsCurriculum.refresherTopics.count { topic ->
            refresherByTopicId[topic.id]?.completed == true
        }

        StatPulseUiState(
            isLoading = isLoading,
            syncError = errors.firstOrNull(),
            snackbarMessage = snackbar,
            profile = profile,
            allCards = allCards,
            progressByCardId = progressByCardId,
            refresherProgressByTopicId = refresherByTopicId,
            deckFilter = filter,
            activeDeck = remainingDeck,
            totalFilteredCount = orderedFiltered.size,
            masteredCount = masteredCount,
            needsReviewCount = needsReviewCount,
            completedRefreshersCount = completedRefreshersCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StatPulseUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, userDisplayName)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectUnitFilter(unitId: String?) {
        _deckFilter.update {
            it.copy(
                selectedUnitId = unitId,
                completedCardIdsInSession = emptySet(),
                sessionMasteredCount = 0,
                sessionReviewCount = 0,
                undoStack = emptyList(),
                shuffledOrder = null
            )
        }
    }

    fun selectModeFilter(mode: FlashcardFilterMode) {
        _deckFilter.update {
            it.copy(
                filterMode = mode,
                completedCardIdsInSession = emptySet(),
                sessionMasteredCount = 0,
                sessionReviewCount = 0,
                undoStack = emptyList(),
                shuffledOrder = null
            )
        }
    }

    fun openDeckFor(unitId: String?, mode: FlashcardFilterMode) {
        _deckFilter.value = DeckFilterState(
            selectedUnitId = unitId,
            filterMode = mode
        )
    }

    fun shuffleDeck() {
        val currentCards = uiState.value.allCards
        val shuffledIds = currentCards.map { it.id }.shuffled()
        _deckFilter.update {
            it.copy(
                shuffledOrder = shuffledIds,
                completedCardIdsInSession = emptySet(),
                sessionMasteredCount = 0,
                sessionReviewCount = 0,
                undoStack = emptyList()
            )
        }
        _snackbarMessage.value = "Deck shuffled"
    }

    fun restartSession() {
        _deckFilter.update {
            it.copy(
                completedCardIdsInSession = emptySet(),
                sessionMasteredCount = 0,
                sessionReviewCount = 0,
                undoStack = emptyList()
            )
        }
    }

    fun gradeFlashcard(card: FlashcardItem, status: CardMasteryStatus) {
        val snapshot = uiState.value
        val previousProgress = snapshot.progressByCardId[card.id]

        _deckFilter.update { state ->
            state.copy(
                completedCardIdsInSession = state.completedCardIdsInSession + card.id,
                sessionMasteredCount = state.sessionMasteredCount +
                    if (status == CardMasteryStatus.MASTERED) 1 else 0,
                sessionReviewCount = state.sessionReviewCount +
                    if (status == CardMasteryStatus.NEEDS_REVIEW) 1 else 0,
                undoStack = (state.undoStack + SwipeUndoAction(
                    cardId = card.id,
                    unitId = card.unitId,
                    previousProgress = previousProgress,
                    appliedStatus = status
                )).takeLast(15)
            )
        }

        viewModelScope.launch {
            val result = repository.recordCardReview(
                userId = currentUserId,
                cardId = card.id,
                unitId = card.unitId,
                status = status,
                existingProgress = previousProgress,
                currentProfile = snapshot.profile
            )
            result.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Could not save card progress."
            }
        }
    }

    fun undoLastSwipe() {
        val lastAction = _deckFilter.value.undoStack.lastOrNull() ?: return
        _deckFilter.update { state ->
            state.copy(
                completedCardIdsInSession = state.completedCardIdsInSession - lastAction.cardId,
                sessionMasteredCount = (state.sessionMasteredCount -
                    if (lastAction.appliedStatus == CardMasteryStatus.MASTERED) 1 else 0).coerceAtLeast(0),
                sessionReviewCount = (state.sessionReviewCount -
                    if (lastAction.appliedStatus == CardMasteryStatus.NEEDS_REVIEW) 1 else 0).coerceAtLeast(0),
                undoStack = state.undoStack.dropLast(1)
            )
        }
        viewModelScope.launch {
            val result = repository.restoreCardProgress(
                userId = currentUserId,
                cardId = lastAction.cardId,
                unitId = lastAction.unitId,
                previousProgress = lastAction.previousProgress
            )
            result.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Could not undo card review."
            }
        }
    }

    fun toggleCardBookmark(card: FlashcardItem) {
        val existing = uiState.value.progressByCardId[card.id]
        viewModelScope.launch {
            val result = repository.toggleCardBookmark(
                userId = currentUserId,
                cardId = card.id,
                unitId = card.unitId,
                existingProgress = existing
            )
            result.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Could not update bookmark."
            }
        }
    }

    fun saveCustomCard(
        editingCardId: String?,
        unitId: String,
        cardType: FlashcardType,
        frontTitle: String,
        frontPrompt: String,
        formula: String?,
        backAnswer: String,
        examTip: String?,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val result = if (editingCardId == null) {
                repository.createCustomCard(
                    userId = currentUserId,
                    unitId = unitId,
                    cardType = cardType,
                    frontTitle = frontTitle,
                    frontPrompt = frontPrompt,
                    formula = formula,
                    backAnswer = backAnswer,
                    examTip = examTip
                ).map { Unit }
            } else {
                repository.updateCustomCard(
                    userId = currentUserId,
                    cardId = editingCardId,
                    unitId = unitId,
                    cardType = cardType,
                    frontTitle = frontTitle,
                    frontPrompt = frontPrompt,
                    formula = formula,
                    backAnswer = backAnswer,
                    examTip = examTip
                )
            }
            result.onSuccess {
                _snackbarMessage.value = if (editingCardId == null) {
                    "Custom flashcard saved"
                } else {
                    "Flashcard updated"
                }
                onSaved()
            }.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Unable to save flashcard."
            }
        }
    }

    fun deleteCustomCard(cardId: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomCard(currentUserId, cardId)
            result.onSuccess {
                _snackbarMessage.value = "Custom flashcard deleted"
            }.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Unable to delete flashcard."
            }
        }
    }

    fun toggleRefresherCompleted(topicId: String, unitId: String) {
        val existing = uiState.value.refresherProgressByTopicId[topicId]
        val nextCompleted = !(existing?.completed ?: false)
        val currentBookmarked = existing?.bookmarked ?: false
        viewModelScope.launch {
            val result = repository.updateRefresherProgress(
                userId = currentUserId,
                topicId = topicId,
                unitId = unitId,
                completed = nextCompleted,
                bookmarked = currentBookmarked,
                existingProgress = existing
            )
            result.onSuccess {
                _snackbarMessage.value = if (nextCompleted) {
                    "Refresher marked complete"
                } else {
                    "Refresher marked unread"
                }
            }.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Could not save refresher progress."
            }
        }
    }

    fun toggleRefresherBookmark(topicId: String, unitId: String) {
        val existing = uiState.value.refresherProgressByTopicId[topicId]
        val currentCompleted = existing?.completed ?: false
        val nextBookmarked = !(existing?.bookmarked ?: false)
        viewModelScope.launch {
            val result = repository.updateRefresherProgress(
                userId = currentUserId,
                topicId = topicId,
                unitId = unitId,
                completed = currentCompleted,
                bookmarked = nextBookmarked,
                existingProgress = existing
            )
            result.onFailure { error ->
                _snackbarMessage.value = error.localizedMessage ?: "Could not save bookmark."
            }
        }
    }

    private data class RemoteBundle(
        val profile: SyncState<UserStudyProfile?>,
        val cardProgress: SyncState<List<CardProgress>>,
        val customCards: SyncState<List<CustomFlashcard>>,
        val refresherProgress: SyncState<List<RefresherProgress>>
    )

    private companion object {
        const val TAG = "StatPulseVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
