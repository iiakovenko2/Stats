package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ApStatsCurriculum
import com.example.data.model.FlashcardItem
import com.example.data.model.FlashcardType
import com.example.ui.theme.FormulaTextStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomFlashcardSheet(
    editingCard: FlashcardItem?,
    defaultUnitId: String?,
    onDismiss: () -> Unit,
    onSave: (
        editingCardId: String?,
        unitId: String,
        cardType: FlashcardType,
        frontTitle: String,
        frontPrompt: String,
        formula: String?,
        backAnswer: String,
        examTip: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedUnitId by remember(editingCard, defaultUnitId) {
        mutableStateOf(editingCard?.unitId ?: defaultUnitId ?: "unit_1")
    }
    var selectedType by remember(editingCard) {
        mutableStateOf(editingCard?.type ?: FlashcardType.FORMULA)
    }
    var frontTitle by remember(editingCard) { mutableStateOf(editingCard?.frontTitle.orEmpty()) }
    var frontPrompt by remember(editingCard) { mutableStateOf(editingCard?.frontPrompt.orEmpty()) }
    var formula by remember(editingCard) { mutableStateOf(editingCard?.formula.orEmpty()) }
    var backAnswer by remember(editingCard) { mutableStateOf(editingCard?.backAnswer.orEmpty()) }
    var examTip by remember(editingCard) { mutableStateOf(editingCard?.examTip.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingCard == null) "Create AP Stats Flashcard" else "Edit Flashcard",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Card Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlashcardType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.label) },
                        modifier = Modifier.testTag("custom_type_${type.name.lowercase()}")
                    )
                }
            }

            Text(
                text = "AP Statistics Unit",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ApStatsCurriculum.units.forEach { unit ->
                    FilterChip(
                        selected = selectedUnitId == unit.id,
                        onClick = { selectedUnitId = unit.id },
                        label = { Text("U${unit.number}") }
                    )
                }
            }

            OutlinedTextField(
                value = frontTitle,
                onValueChange = {
                    if (it.length <= 140) frontTitle = it
                    validationError = null
                },
                label = { Text("Card Title (Front) *") },
                placeholder = { Text("e.g., Margin of Error for 1-Prop z-Interval") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_card_title_input")
            )

            OutlinedTextField(
                value = frontPrompt,
                onValueChange = {
                    if (it.length <= 400) frontPrompt = it
                    validationError = null
                },
                label = { Text("Question or Prompt (Front) *") },
                placeholder = { Text("What question should appear before flipping?") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_card_prompt_input")
            )

            OutlinedTextField(
                value = formula,
                onValueChange = { if (it.length <= 240) formula = it },
                label = { Text("Formula or Calculator Syntax (Optional)") },
                placeholder = { Text("e.g., z* · √[ p̂(1 − p̂) / n ]") },
                textStyle = FormulaTextStyle,
                minLines = 1,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_card_formula_input")
            )

            OutlinedTextField(
                value = backAnswer,
                onValueChange = {
                    if (it.length <= 600) backAnswer = it
                    validationError = null
                },
                label = { Text("Answer / Explanation (Back) *") },
                placeholder = { Text("Clear definition, derivation, or condition check") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_card_answer_input")
            )

            OutlinedTextField(
                value = examTip,
                onValueChange = { if (it.length <= 300) examTip = it },
                label = { Text("AP Exam Tip (Optional)") },
                placeholder = { Text("e.g., Remember to check Large Counts!") },
                minLines = 1,
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_card_tip_input")
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        when {
                            frontTitle.trim().isEmpty() ->
                                validationError = "Please enter a card title."
                            frontPrompt.trim().isEmpty() ->
                                validationError = "Please enter a question or prompt."
                            backAnswer.trim().isEmpty() ->
                                validationError = "Please enter an explanation or answer."
                            else -> onSave(
                                editingCard?.id,
                                selectedUnitId,
                                selectedType,
                                frontTitle,
                                frontPrompt,
                                formula.takeIf { it.isNotBlank() },
                                backAnswer,
                                examTip.takeIf { it.isNotBlank() }
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_custom_card_button")
                ) {
                    Text(if (editingCard == null) "Save Card" else "Update")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
