package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.curriculum.ApStatsCurriculum
import com.example.data.model.CardMasteryStatus
import com.example.data.model.StatsUnit
import com.example.ui.theme.LocalStatPulseColors
import com.example.ui.viewmodel.FlashcardFilterMode
import com.example.ui.viewmodel.StatPulseUiState

@Composable
fun HomeDashboardScreen(
    uiState: StatPulseUiState,
    onStartFlashcards: (unitId: String?, mode: FlashcardFilterMode) -> Unit,
    onOpenRefresherUnit: (topicId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    val totalCards = uiState.allCards.size.coerceAtLeast(1)
    val masteryFraction = (uiState.masteredCount.toFloat() / totalCards.toFloat()).coerceIn(0f, 1f)
    val masteryPercent = (masteryFraction * 100).toInt()
    val streakDays = uiState.profile?.streakDays ?: 0L
    val totalReviews = uiState.profile?.totalReviews ?: 0L

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HeroBannerCard(
                    displayName = uiState.profile?.displayName ?: "AP Stats Learner",
                    masteryPercent = masteryPercent,
                    masteryFraction = masteryFraction,
                    masteredCount = uiState.masteredCount,
                    totalCards = uiState.allCards.size,
                    onQuickStudy = { onStartFlashcards(null, FlashcardFilterMode.ALL) }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricPillCard(
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = extended.needsReview,
                        containerColor = extended.needsReviewContainer,
                        value = "${streakDays}d",
                        label = "Streak",
                        modifier = Modifier.weight(1f)
                    )
                    MetricPillCard(
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = extended.mastered,
                        containerColor = extended.masteredContainer,
                        value = "${uiState.masteredCount}",
                        label = "Mastered",
                        modifier = Modifier.weight(1f)
                    )
                    MetricPillCard(
                        icon = Icons.Rounded.Bolt,
                        iconTint = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        value = "$totalReviews",
                        label = "Reviews",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.needsReviewCount > 0) {
                item {
                    NeedsReviewCalloutCard(
                        count = uiState.needsReviewCount,
                        onClick = { onStartFlashcards(null, FlashcardFilterMode.NEEDS_REVIEW) }
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickDeckActionCard(
                        title = "Formula Drill",
                        subtitle = "Key AP formulas",
                        icon = Icons.Rounded.Functions,
                        accent = MaterialTheme.colorScheme.primary,
                        container = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { onStartFlashcards(null, FlashcardFilterMode.FORMULAS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_formula_drill")
                    )
                    QuickDeckActionCard(
                        title = "Definitions",
                        subtitle = "Exam terms & rules",
                        icon = Icons.Rounded.Style,
                        accent = extended.mastered,
                        container = extended.masteredContainer,
                        onClick = { onStartFlashcards(null, FlashcardFilterMode.DEFINITIONS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_definitions_drill")
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AP Statistics Units",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${uiState.completedRefreshersCount} of ${ApStatsCurriculum.refresherTopics.size} refreshers read",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(ApStatsCurriculum.units, key = { it.id }) { unit ->
                val unitCards = uiState.allCards.filter { it.unitId == unit.id }
                val unitMastered = unitCards.count { card ->
                    uiState.progressByCardId[card.id]?.masteryStatus() == CardMasteryStatus.MASTERED
                }
                val unitReview = unitCards.count { card ->
                    uiState.progressByCardId[card.id]?.masteryStatus() == CardMasteryStatus.NEEDS_REVIEW
                }
                val topic = ApStatsCurriculum.refresherTopics.firstOrNull { it.unitId == unit.id }
                val refresherDone = topic != null &&
                    uiState.refresherProgressByTopicId[topic.id]?.completed == true

                UnitOverviewCard(
                    unit = unit,
                    totalCards = unitCards.size,
                    masteredCards = unitMastered,
                    needsReviewCards = unitReview,
                    refresherDone = refresherDone,
                    onStudyCards = { onStartFlashcards(unit.id, FlashcardFilterMode.ALL) },
                    onOpenRefresher = {
                        if (topic != null) onOpenRefresherUnit(topic.id)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun HeroBannerCard(
    displayName: String,
    masteryPercent: Int,
    masteryFraction: Float,
    masteredCount: Int,
    totalCards: Int,
    onQuickStudy: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_stats_hero_1798391717094)
    } else {
        null
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
            ) {
                AsyncImage(
                    model = R.drawable.img_stats_hero_1798391717094,
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "AP STATS STUDIO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Welcome back,\n${displayName.substringBefore(" ")}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$masteredCount of $totalCards flashcards mastered",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    ReadinessRing(
                        progress = masteryFraction,
                        percent = masteryPercent,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        arcColor = extended.formulaAccent
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Interactive Swipe Deck",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Swipe right to master, left to review",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onQuickStudy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_start_flashcards_button")
                ) {
                    Text("Study Now")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadinessRing(
    progress: Float,
    percent: Int,
    trackColor: Color,
    arcColor: Color
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(84.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = (progress.coerceIn(0f, 1f) * 360f).coerceAtLeast(8f),
                useCenter = false,
                style = stroke
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Ready",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun MetricPillCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    containerColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extended.cardElevated,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = containerColor,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NeedsReviewCalloutCard(
    count: Int,
    onClick: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extended.needsReviewContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("needs_review_callout")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = extended.needsReview,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "$count ${if (count == 1) "card needs" else "cards need"} review",
                        style = MaterialTheme.typography.titleMedium,
                        color = extended.onNeedsReviewContainer
                    )
                    Text(
                        text = "Jump straight into your flagged review queue",
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.onNeedsReviewContainer.copy(alpha = 0.85f)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = extended.onNeedsReviewContainer,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun QuickDeckActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = extended.cardElevated,
        tonalElevation = 1.dp,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = container,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UnitOverviewCard(
    unit: StatsUnit,
    totalCards: Int,
    masteredCards: Int,
    needsReviewCards: Int,
    refresherDone: Boolean,
    onStudyCards: () -> Unit,
    onOpenRefresher: () -> Unit
) {
    val extended = LocalStatPulseColors.current
    val fraction = if (totalCards > 0) masteredCards.toFloat() / totalCards else 0f

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unit_card_${unit.id}")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "UNIT ${unit.number}  •  ${unit.examWeight}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                if (refresherDone) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extended.masteredContainer
                    ) {
                        Text(
                            text = "Refresher Read",
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.onMasteredContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = unit.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = unit.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { fraction },
                    color = extended.mastered,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
                Text(
                    text = "$masteredCards/$totalCards",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenRefresher,
                    colors = ButtonDefaults.filledTonalButtonColors(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("unit_refresher_btn_${unit.id}")
                ) {
                    Text("Refresher")
                }
                Button(
                    onClick = onStudyCards,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("unit_flashcards_btn_${unit.id}")
                ) {
                    Text(
                        text = if (needsReviewCards > 0) "Cards ($needsReviewCards!)" else "Flashcards"
                    )
                }
            }
        }
    }
}
