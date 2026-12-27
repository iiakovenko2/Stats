package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.ApStatsCurriculum
import com.example.data.model.CardMasteryStatus
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardType
import com.example.ui.theme.FormulaLargeTextStyle
import com.example.ui.theme.LocalStatPulseColors
import com.example.ui.viewmodel.FlashcardFilterMode
import com.example.ui.viewmodel.StatPulseUiState
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun FlashcardsScreen(
    uiState: StatPulseUiState,
    onSelectUnit: (String?) -> Unit,
    onSelectMode: (FlashcardFilterMode) -> Unit,
    onShuffle: () -> Unit,
    onRestartSession: () -> Unit,
    onGradeCard: (FlashcardItem, CardMasteryStatus) -> Unit,
    onUndo: () -> Unit,
    onToggleBookmark: (FlashcardItem) -> Unit,
    onSaveCustomCard: (
        editingCardId: String?,
        unitId: String,
        cardType: FlashcardType,
        frontTitle: String,
        frontPrompt: String,
        formula: String?,
        backAnswer: String,
        examTip: String?,
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteCustomCard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    val scope = rememberCoroutineScope()

    var showCustomCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<FlashcardItem?>(null) }

    val activeDeck = uiState.activeDeck
    val topCard = activeDeck.firstOrNull()
    val nextCard = activeDeck.getOrNull(1)
    val completedInSession = uiState.totalFilteredCount - activeDeck.size
    val sessionProgress = if (uiState.totalFilteredCount > 0) {
        completedInSession.toFloat() / uiState.totalFilteredCount.toFloat()
    } else {
        0f
    }

    var isFlipped by remember(topCard?.id) { mutableStateOf(false) }
    val offsetX = remember(topCard?.id) { Animatable(0f) }
    val offsetY = remember(topCard?.id) { Animatable(0f) }

    val swipeThresholdPx = with(LocalDensity.current) { 120.dp.toPx() }
    val flyOutPx = with(LocalDensity.current) { 460.dp.toPx() }

    fun triggerAnimatedGrade(card: FlashcardItem, status: CardMasteryStatus) {
        scope.launch {
            val targetX = if (status == CardMasteryStatus.MASTERED) flyOutPx else -flyOutPx
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            )
            onGradeCard(card, status)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top bar: Title + Shuffle + Add Custom Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Flashcard Deck",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.masteredCount} mastered  •  ${uiState.needsReviewCount} review",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onShuffle,
                        modifier = Modifier.testTag("shuffle_deck_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.action_shuffle),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                editingCard = null
                                showCustomCardSheet = true
                            }
                            .testTag("create_custom_card_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_add_card),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            // Mode filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FlashcardFilterMode.entries) { mode ->
                    val selected = uiState.deckFilter.filterMode == mode
                    val badgeCount = when (mode) {
                        FlashcardFilterMode.NEEDS_REVIEW -> uiState.needsReviewCount
                        FlashcardFilterMode.MASTERED -> uiState.masteredCount
                        else -> null
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMode(mode) },
                        label = {
                            Text(
                                text = if (badgeCount != null && badgeCount > 0) {
                                    "${mode.label} ($badgeCount)"
                                } else {
                                    mode.label
                                }
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (mode == FlashcardFilterMode.NEEDS_REVIEW) {
                                extended.needsReviewContainer
                            } else if (mode == FlashcardFilterMode.MASTERED) {
                                extended.masteredContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ),
                        modifier = Modifier.testTag("filter_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // Unit filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.deckFilter.selectedUnitId == null,
                        onClick = { onSelectUnit(null) },
                        label = { Text("All Units") },
                        modifier = Modifier.testTag("filter_unit_all")
                    )
                }
                items(ApStatsCurriculum.units, key = { it.id }) { unit ->
                    FilterChip(
                        selected = uiState.deckFilter.selectedUnitId == unit.id,
                        onClick = { onSelectUnit(unit.id) },
                        label = { Text("U${unit.number}: ${unit.shortTitle}") },
                        modifier = Modifier.testTag("filter_unit_${unit.id}")
                    )
                }
            }

            // Progress header for current filtered deck
            if (uiState.totalFilteredCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { sessionProgress },
                        color = extended.mastered,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                    Text(
                        text = if (topCard != null) {
                            "${completedInSession + 1} / ${uiState.totalFilteredCount}"
                        } else {
                            "${uiState.totalFilteredCount} / ${uiState.totalFilteredCount}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Main Interactive Swipe Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.totalFilteredCount == 0 -> {
                        EmptyDeckState(
                            mode = uiState.deckFilter.filterMode,
                            onResetFilters = {
                                onSelectUnit(null)
                                onSelectMode(FlashcardFilterMode.ALL)
                            },
                            onCreateCard = {
                                editingCard = null
                                showCustomCardSheet = true
                            }
                        )
                    }

                    topCard == null -> {
                        SessionCompleteCard(
                            sessionMastered = uiState.deckFilter.sessionMasteredCount,
                            sessionReview = uiState.deckFilter.sessionReviewCount,
                            totalReviewInApp = uiState.needsReviewCount,
                            onStudyAgain = onRestartSession,
                            onPracticeNeedsReview = {
                                onSelectUnit(null)
                                onSelectMode(FlashcardFilterMode.NEEDS_REVIEW)
                            }
                        )
                    }

                    else -> {
                        val dragProgress = (abs(offsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)

                        // Background next card for tactile stack depth
                        if (nextCard != null) {
                            val nextScale = 0.94f + 0.06f * dragProgress
                            val nextOffsetY = (14f * (1f - dragProgress)).dp
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset(y = nextOffsetY)
                                    .graphicsLayer {
                                        scaleX = nextScale
                                        scaleY = nextScale
                                        alpha = 0.65f + 0.35f * dragProgress
                                    }
                            ) {
                                FlashcardFaceContent(
                                    card = nextCard,
                                    status = uiState.progressByCardId[nextCard.id]?.masteryStatus()
                                        ?: CardMasteryStatus.NEW,
                                    bookmarked = uiState.progressByCardId[nextCard.id]?.bookmarked
                                        ?: false,
                                    isBackFace = false,
                                    onToggleBookmark = {},
                                    onEditCustom = {},
                                    onDeleteCustom = {}
                                )
                            }
                        }

                        // Active top draggable + 3D-flippable card
                        key(topCard.id) {
                            val cardProgress = uiState.progressByCardId[topCard.id]
                            val cardStatus = cardProgress?.masteryStatus() ?: CardMasteryStatus.NEW
                            val cardBookmarked = cardProgress?.bookmarked ?: false
                            val flipRotation by animateFloatAsState(
                                targetValue = if (isFlipped) 180f else 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "card_flip"
                            )
                            val showingBack = flipRotation > 90f

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .offset {
                                        IntOffset(
                                            offsetX.value.roundToInt(),
                                            offsetY.value.roundToInt()
                                        )
                                    }
                                    .graphicsLayer {
                                        rotationZ = (offsetX.value / 26f).coerceIn(-16f, 16f)
                                        rotationY = flipRotation
                                        cameraDistance = 14f * density
                                    }
                                    .pointerInput(topCard.id) {
                                        detectDragGestures(
                                            onDragEnd = {
                                                scope.launch {
                                                    when {
                                                        offsetX.value >= swipeThresholdPx -> {
                                                            offsetX.animateTo(
                                                                flyOutPx,
                                                                tween(200)
                                                            )
                                                            onGradeCard(
                                                                topCard,
                                                                CardMasteryStatus.MASTERED
                                                            )
                                                        }

                                                        offsetX.value <= -swipeThresholdPx -> {
                                                            offsetX.animateTo(
                                                                -flyOutPx,
                                                                tween(200)
                                                            )
                                                            onGradeCard(
                                                                topCard,
                                                                CardMasteryStatus.NEEDS_REVIEW
                                                            )
                                                        }

                                                        else -> {
                                                            launch {
                                                                offsetX.animateTo(
                                                                    0f,
                                                                    spring(
                                                                        dampingRatio = 0.65f,
                                                                        stiffness = 420f
                                                                    )
                                                                )
                                                            }
                                                            launch {
                                                                offsetY.animateTo(
                                                                    0f,
                                                                    spring(
                                                                        dampingRatio = 0.65f,
                                                                        stiffness = 420f
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                scope.launch {
                                                    offsetX.animateTo(0f, spring())
                                                    offsetY.animateTo(0f, spring())
                                                }
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                scope.launch {
                                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                                    offsetY.snapTo(
                                                        (offsetY.value + dragAmount.y * 0.25f)
                                                            .coerceIn(-48f, 48f)
                                                    )
                                                }
                                            }
                                        )
                                    }
                                    .clickable { isFlipped = !isFlipped }
                                    .testTag("active_flashcard")
                            ) {
                                // Counter-rotate inner content when showing back face so text isn't mirrored
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            if (showingBack) rotationY = 180f
                                        }
                                ) {
                                    FlashcardFaceContent(
                                        card = topCard,
                                        status = cardStatus,
                                        bookmarked = cardBookmarked,
                                        isBackFace = showingBack,
                                        onToggleBookmark = { onToggleBookmark(topCard) },
                                        onEditCustom = {
                                            editingCard = topCard
                                            showCustomCardSheet = true
                                        },
                                        onDeleteCustom = { onDeleteCustomCard(topCard.id) }
                                    )

                                    // Dynamic Swipe Stamp Overlays
                                    val rightAlpha = ((offsetX.value - 24f) / swipeThresholdPx)
                                        .coerceIn(0f, 1f)
                                    val leftAlpha = ((-offsetX.value - 24f) / swipeThresholdPx)
                                        .coerceIn(0f, 1f)

                                    if (rightAlpha > 0.02f) {
                                        SwipeStampBadge(
                                            text = "MASTERED",
                                            color = extended.mastered,
                                            alpha = rightAlpha,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(22.dp)
                                        )
                                    }
                                    if (leftAlpha > 0.02f) {
                                        SwipeStampBadge(
                                            text = "NEEDS REVIEW",
                                            color = extended.needsReview,
                                            alpha = leftAlpha,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Accessible Action Dock (Swipe alternatives + Undo + Flip)
            if (topCard != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = onUndo,
                            enabled = uiState.deckFilter.undoStack.isNotEmpty(),
                            modifier = Modifier.testTag("undo_swipe_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = stringResource(R.string.action_undo),
                                tint = if (uiState.deckFilter.undoStack.isNotEmpty()) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                }
                            )
                        }
                    }

                    Button(
                        onClick = { triggerAnimatedGrade(topCard, CardMasteryStatus.NEEDS_REVIEW) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.needsReviewContainer,
                            contentColor = extended.onNeedsReviewContainer
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("mark_needs_review_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Review",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(50.dp)
                    ) {
                        IconButton(
                            onClick = { isFlipped = !isFlipped },
                            modifier = Modifier.testTag("flip_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = stringResource(R.string.action_flip_card),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Button(
                        onClick = { triggerAnimatedGrade(topCard, CardMasteryStatus.MASTERED) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.mastered,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("mark_mastered_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mastered",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showCustomCardSheet) {
        CustomFlashcardSheet(
            editingCard = editingCard,
            defaultUnitId = uiState.deckFilter.selectedUnitId,
            onDismiss = { showCustomCardSheet = false },
            onSave = { id, unitId, cardType, title, prompt, formula, answer, tip ->
                onSaveCustomCard(
                    id, unitId, cardType, title, prompt, formula, answer, tip
                ) {
                    showCustomCardSheet = false
                    editingCard = null
                }
            }
        )
    }
}

@Composable
private fun SwipeStampBadge(
    text: String,
    color: Color,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(2.5.dp, color),
        modifier = modifier.alpha(alpha)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun FlashcardFaceContent(
    card: FlashcardItem,
    status: CardMasteryStatus,
    bookmarked: Boolean,
    isBackFace: Boolean,
    onToggleBookmark: () -> Unit,
    onEditCustom: () -> Unit,
    onDeleteCustom: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    val unit = ApStatsCurriculum.unitById(card.unitId)
    val borderColor = when (status) {
        CardMasteryStatus.MASTERED -> extended.mastered.copy(alpha = 0.55f)
        CardMasteryStatus.NEEDS_REVIEW -> extended.needsReview.copy(alpha = 0.55f)
        CardMasteryStatus.NEW -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
        border = BorderStroke(1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "UNIT ${unit.number}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (card.customCard) "MY CARD" else card.type.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (card.customCard) {
                        IconButton(
                            onClick = onEditCustom,
                            modifier = Modifier.testTag("edit_custom_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_card),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onDeleteCustom,
                            modifier = Modifier.testTag("delete_custom_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_card),
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_card_button")
                    ) {
                        Icon(
                            imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (bookmarked) {
                                stringResource(R.string.cd_unbookmark_card)
                            } else {
                                stringResource(R.string.cd_bookmark_card)
                            },
                            tint = if (bookmarked) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            // Card Body (Front vs Back)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.Center
            ) {
                if (!isBackFace) {
                    Text(
                        text = unit.shortTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = card.frontTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = card.frontPrompt,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = card.frontTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!card.formula.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = extended.formulaSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = card.formula,
                                style = FormulaLargeTextStyle,
                                color = extended.onFormulaSurface,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    Text(
                        text = card.backAnswer,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (!card.examTip.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "AP Exam Tip",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = card.examTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card Footer: Status Pill + Flip Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(status = status)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isBackFace) "Tap for question" else "Tap to reveal",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: CardMasteryStatus) {
    val extended = LocalStatPulseColors.current
    val (bg, fg) = when (status) {
        CardMasteryStatus.MASTERED -> extended.masteredContainer to extended.onMasteredContainer
        CardMasteryStatus.NEEDS_REVIEW -> extended.needsReviewContainer to extended.onNeedsReviewContainer
        CardMasteryStatus.NEW -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = bg
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SessionCompleteCard(
    sessionMastered: Int,
    sessionReview: Int,
    totalReviewInApp: Int,
    onStudyAgain: () -> Unit,
    onPracticeNeedsReview: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_complete_card")
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = extended.masteredContainer,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = extended.mastered,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Text(
                text = "Deck Session Complete!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Your mastery progress has been saved to your account.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extended.masteredContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$sessionMastered",
                            style = MaterialTheme.typography.headlineMedium,
                            color = extended.onMasteredContainer
                        )
                        Text(
                            text = "Mastered",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onMasteredContainer
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extended.needsReviewContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$sessionReview",
                            style = MaterialTheme.typography.headlineMedium,
                            color = extended.onNeedsReviewContainer
                        )
                        Text(
                            text = "Needs Review",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onNeedsReviewContainer
                        )
                    }
                }
            }

            Button(
                onClick = onStudyAgain,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Study This Deck Again")
            }

            if (totalReviewInApp > 0) {
                OutlinedButton(
                    onClick = onPracticeNeedsReview,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Drill Needs Review ($totalReviewInApp)")
                }
            }
        }
    }
}

@Composable
private fun EmptyDeckState(
    mode: FlashcardFilterMode,
    onResetFilters: () -> Unit,
    onCreateCard: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = when (mode) {
                    FlashcardFilterMode.NEEDS_REVIEW -> "Zero Cards Flagged!"
                    FlashcardFilterMode.CUSTOM -> "No Custom Cards Yet"
                    FlashcardFilterMode.BOOKMARKED -> "No Bookmarked Cards"
                    else -> "No Matching Flashcards"
                },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = when (mode) {
                    FlashcardFilterMode.NEEDS_REVIEW ->
                        "Swipe left on any tricky formula or concept to add it to your review queue."
                    FlashcardFilterMode.CUSTOM ->
                        "Create your own AP Statistics formulas, calculator reminders, or class notes."
                    else ->
                        "Try switching unit filters or viewing all AP Statistics flashcards."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (mode == FlashcardFilterMode.CUSTOM) {
                Button(
                    onClick = onCreateCard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Create Custom Flashcard")
                }
            } else {
                Button(
                    onClick = onResetFilters,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Show All Flashcards")
                }
            }
        }
    }
}
