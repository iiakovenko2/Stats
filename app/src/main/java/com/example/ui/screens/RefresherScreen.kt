package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.ApStatsCurriculum
import com.example.data.model.FormulaEntry
import com.example.data.model.RefresherTopic
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.LocalStatPulseColors
import com.example.ui.viewmodel.StatPulseUiState

private enum class RefresherFilter(val label: String) {
    ALL("All Units"),
    BOOKMARKED("Saved"),
    UNREAD("To Read"),
    FORMULAS("Formula Sheet")
}

@Composable
fun RefresherScreen(
    uiState: StatPulseUiState,
    selectedTopicId: String?,
    onSelectTopic: (String?) -> Unit,
    onToggleCompleted: (topicId: String, unitId: String) -> Unit,
    onToggleBookmark: (topicId: String, unitId: String) -> Unit,
    onStudyUnitFlashcards: (unitId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTopic = selectedTopicId?.let { id ->
        ApStatsCurriculum.refresherTopics.firstOrNull { it.id == id }
    }

    if (activeTopic != null) {
        BackHandler { onSelectTopic(null) }
        val progress = uiState.refresherProgressByTopicId[activeTopic.id]
        RefresherDetailView(
            topic = activeTopic,
            completed = progress?.completed ?: false,
            bookmarked = progress?.bookmarked ?: false,
            onBack = { onSelectTopic(null) },
            onToggleCompleted = { onToggleCompleted(activeTopic.id, activeTopic.unitId) },
            onToggleBookmark = { onToggleBookmark(activeTopic.id, activeTopic.unitId) },
            onStudyUnitFlashcards = { onStudyUnitFlashcards(activeTopic.unitId) },
            modifier = modifier
        )
    } else {
        RefresherIndexView(
            uiState = uiState,
            onOpenTopic = onSelectTopic,
            onToggleBookmark = onToggleBookmark,
            modifier = modifier
        )
    }
}

@Composable
private fun RefresherIndexView(
    uiState: StatPulseUiState,
    onOpenTopic: (String) -> Unit,
    onToggleBookmark: (topicId: String, unitId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(RefresherFilter.ALL) }

    val filteredTopics = remember(searchQuery, activeFilter, uiState.refresherProgressByTopicId) {
        val query = searchQuery.trim().lowercase()
        ApStatsCurriculum.refresherTopics.filter { topic ->
            val unit = ApStatsCurriculum.unitById(topic.unitId)
            val progress = uiState.refresherProgressByTopicId[topic.id]
            val matchesQuery = query.isEmpty() ||
                topic.title.lowercase().contains(query) ||
                topic.subtitle.lowercase().contains(query) ||
                unit.title.lowercase().contains(query) ||
                topic.formulas.any {
                    it.name.lowercase().contains(query) || it.expression.lowercase().contains(query)
                } ||
                topic.keyPoints.any { it.lowercase().contains(query) }

            val matchesFilter = when (activeFilter) {
                RefresherFilter.ALL, RefresherFilter.FORMULAS -> true
                RefresherFilter.BOOKMARKED -> progress?.bookmarked == true
                RefresherFilter.UNREAD -> progress?.completed != true
            }
            matchesQuery && matchesFilter
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Content Refresher",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Exam-focused summaries, conditions, worked FRQ examples & formula sheet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search z-score, CLT, chi-square, LINE…") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("refresher_search_input")
                )
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RefresherFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = activeFilter == filter,
                            onClick = { activeFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("refresher_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            if (activeFilter == RefresherFilter.FORMULAS) {
                items(filteredTopics, key = { "formula_${it.id}" }) { topic ->
                    val unit = ApStatsCurriculum.unitById(topic.unitId)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "UNIT ${unit.number}  •  ${unit.shortTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            topic.formulas.forEach { entry ->
                                FormulaReferenceBox(entry = entry)
                            }
                        }
                    }
                }
            } else if (filteredTopics.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = extended.cardElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No refresher topics match your filter",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Clear your search or switch to All Units.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTopics, key = { it.id }) { topic ->
                    val unit = ApStatsCurriculum.unitById(topic.unitId)
                    val progress = uiState.refresherProgressByTopicId[topic.id]
                    val completed = progress?.completed ?: false
                    val bookmarked = progress?.bookmarked ?: false

                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onOpenTopic(topic.id) }
                            .testTag("refresher_topic_${topic.id}")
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
                                            modifier = Modifier.padding(
                                                horizontal = 8.dp,
                                                vertical = 4.dp
                                            )
                                        )
                                    }
                                    Text(
                                        text = "${topic.readMinutes} min read  •  ${topic.formulas.size} formulas",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                IconButton(
                                    onClick = { onToggleBookmark(topic.id, topic.unitId) }
                                ) {
                                    Icon(
                                        imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark refresher",
                                        tint = if (bookmarked) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }

                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = topic.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (completed) {
                                        extended.masteredContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = if (completed) {
                                                extended.mastered
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (completed) "Completed" else "Unread",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (completed) {
                                                extended.onMasteredContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }

                                Text(
                                    text = unit.examWeight,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun RefresherDetailView(
    topic: RefresherTopic,
    completed: Boolean,
    bookmarked: Boolean,
    onBack: () -> Unit,
    onToggleCompleted: () -> Unit,
    onToggleBookmark: () -> Unit,
    onStudyUnitFlashcards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = LocalStatPulseColors.current
    val unit = ApStatsCurriculum.unitById(topic.unitId)
    var showSolution by remember(topic.id) { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("refresher_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_navigate_back)
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("refresher_detail_bookmark")
                        ) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark refresher",
                                tint = if (bookmarked) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(
                            onClick = onToggleCompleted,
                            modifier = Modifier.testTag("refresher_detail_complete")
                        ) {
                            Icon(
                                imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = if (completed) "Mark unread" else "Mark completed",
                                tint = if (completed) {
                                    extended.mastered
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = topic.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Key Concepts Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Core Takeaways",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        topic.keyPoints.forEachIndexed { index, point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Formula Sheet Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Functions,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Essential Formulas",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    topic.formulas.forEach { formula ->
                        FormulaReferenceBox(entry = formula)
                    }
                }
            }

            // AP Conditions Checklist
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = extended.masteredContainer.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "AP FRQ Conditions & Rubric Check",
                            style = MaterialTheme.typography.titleMedium,
                            color = extended.onMasteredContainer
                        )
                        topic.conditionsChecklist.forEach { item ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = extended.mastered,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onMasteredContainer
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Worked Example
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = extended.cardElevated),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Worked AP Example",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = topic.workedExample.scenario,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = topic.workedExample.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Button(
                            onClick = { showSolution = !showSolution },
                            colors = ButtonDefaults.filledTonalButtonColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("toggle_worked_solution_button")
                        ) {
                            Text(if (showSolution) "Hide Step-by-Step Solution" else "Reveal Step-by-Step Solution")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (showSolution) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null
                            )
                        }

                        AnimatedVisibility(visible = showSolution) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 6.dp)
                            ) {
                                HorizontalDivider()
                                topic.workedExample.steps.forEachIndexed { idx, step ->
                                    Text(
                                        text = "${idx + 1}. $step",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Conclusion: ${topic.workedExample.conclusion}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Common Pitfalls
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = extended.needsReviewContainer.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = extended.needsReview
                            )
                            Text(
                                text = "Common Exam Pitfalls",
                                style = MaterialTheme.typography.titleMedium,
                                color = extended.onNeedsReviewContainer
                            )
                        }
                        topic.commonPitfalls.forEach { pitfall ->
                            Text(
                                text = "• $pitfall",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onNeedsReviewContainer
                            )
                        }
                    }
                }
            }

            // Action Footer
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleCompleted,
                        colors = if (completed) {
                            ButtonDefaults.filledTonalButtonColors()
                        } else {
                            ButtonDefaults.buttonColors(
                                containerColor = extended.mastered,
                                contentColor = androidx.compose.ui.graphics.Color.White
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("mark_refresher_complete_button")
                    ) {
                        Text(if (completed) "Completed ✓" else "Mark Complete")
                    }
                    Button(
                        onClick = onStudyUnitFlashcards,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("detail_study_unit_flashcards")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Study Cards")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FormulaReferenceBox(entry: FormulaEntry) {
    val extended = LocalStatPulseColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = extended.formulaSurface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.labelMedium,
                color = extended.formulaAccent
            )
            Text(
                text = entry.expression,
                style = FormulaTextStyle,
                color = extended.onFormulaSurface
            )
            Text(
                text = entry.variables,
                style = MaterialTheme.typography.bodySmall,
                color = extended.onFormulaSurface.copy(alpha = 0.78f)
            )
        }
    }
}
