package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FlashcardType(val label: String) {
    FORMULA("Formula"),
    DEFINITION("Definition"),
    CONCEPT("Concept"),
    CALCULATOR("Calculator");

    companion object {
        fun fromWire(raw: String?): FlashcardType =
            entries.firstOrNull { it.name == raw } ?: CONCEPT
    }
}

enum class CardMasteryStatus(val label: String) {
    NEW("New"),
    NEEDS_REVIEW("Needs Review"),
    MASTERED("Mastered");

    companion object {
        fun fromWire(raw: String?): CardMasteryStatus =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

data class StatsUnit(
    val id: String,
    val number: Int,
    val shortTitle: String,
    val title: String,
    val examWeight: String,
    val summary: String
)

data class FlashcardItem(
    val id: String,
    val unitId: String,
    val type: FlashcardType,
    val frontTitle: String,
    val frontPrompt: String,
    val formula: String? = null,
    val backAnswer: String,
    val examTip: String? = null,
    val customCard: Boolean = false
)

data class FormulaEntry(
    val name: String,
    val expression: String,
    val variables: String
)

data class WorkedExample(
    val scenario: String,
    val question: String,
    val steps: List<String>,
    val conclusion: String
)

data class RefresherTopic(
    val id: String,
    val unitId: String,
    val title: String,
    val subtitle: String,
    val readMinutes: Int,
    val keyPoints: List<String>,
    val conditionsChecklist: List<String>,
    val formulas: List<FormulaEntry>,
    val workedExample: WorkedExample,
    val commonPitfalls: List<String>
)

@Keep
@IgnoreExtraProperties
data class UserStudyProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "AP Stats Learner",
    val streakDays: Long = 0L,
    val totalReviews: Long = 0L,
    val lastStudiedDay: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CardProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cardId: String = "",
    val unitId: String = "",
    val status: String = CardMasteryStatus.NEW.name,
    val reviewCount: Long = 0L,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun masteryStatus(): CardMasteryStatus = CardMasteryStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class CustomFlashcard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val unitId: String = "unit_1",
    val cardType: String = FlashcardType.FORMULA.name,
    val frontTitle: String = "",
    val frontPrompt: String = "",
    val formula: String? = null,
    val backAnswer: String = "",
    val examTip: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toFlashcardItem(): FlashcardItem = FlashcardItem(
        id = id,
        unitId = unitId,
        type = FlashcardType.fromWire(cardType),
        frontTitle = frontTitle,
        frontPrompt = frontPrompt,
        formula = formula?.takeIf { it.isNotBlank() },
        backAnswer = backAnswer,
        examTip = examTip?.takeIf { it.isNotBlank() },
        customCard = true
    )
}

@Keep
@IgnoreExtraProperties
data class RefresherProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val unitId: String = "",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
