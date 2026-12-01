package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.AiSliderUiState

private data class AiPromptPreset(
    val title: String,
    val prompt: String,
    val requirements: String,
    val tags: Set<String>
)

private val aiPromptPresets = listOf(
    AiPromptPreset(
        title = "Cyberpunk Neon",
        prompt = "Futuristic cyberpunk samurai HUD volume bar with razor sharp accents",
        requirements = "Dark smoky backing, electric cyan fill, neon magenta RGB edge glow, segmented sliders",
        tags = setOf("Vertical", "RGB Glow", "Segmented", "AMOLED Dark")
    ),
    AiPromptPreset(
        title = "Liquid Glass",
        prompt = "Translucent frost ocean liquid glass panel with soft aqua glow",
        requirements = "High glass transparency, smooth spring animation, pill sliders, subtle icy border",
        tags = setOf("Liquid Glass", "High Contrast")
    ),
    AiPromptPreset(
        title = "Dot Matrix Minimal",
        prompt = "Monochrome industrial dot-matrix audio controller inspired by precision hardware",
        requirements = "Matte obsidian background, crisp white dots track, bright crimson accent, clean mono font",
        tags = setOf("Dotted Track", "Vertical", "AMOLED Dark")
    ),
    AiPromptPreset(
        title = "Aurora Horizontal",
        prompt = "Sleek floating northern-lights dock bar across the top edge",
        requirements = "Horizontal compact capsule, emerald and violet aurora RGB border, 75% opacity",
        tags = setOf("Horizontal", "RGB Glow", "Liquid Glass")
    )
)

private val quickRequirementOptions = listOf(
    "Vertical",
    "Horizontal",
    "RGB Glow",
    "Liquid Glass",
    "Dotted Track",
    "Segmented",
    "M3 Split",
    "AMOLED Dark",
    "Pastel Light",
    "High Contrast"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSliderGeneratorTab(
    aiState: AiSliderUiState,
    onGenerate: (prompt: String, requirements: String, quickTags: Set<String>) -> Unit,
    onClearError: () -> Unit,
    onApplyGenerated: () -> Unit,
    onSaveGenerated: () -> Unit,
    onSwitchToCustomize: () -> Unit
) {
    var promptText by rememberSaveable { mutableStateOf("") }
    var requirementsText by rememberSaveable { mutableStateOf("") }
    var selectedTags by rememberSaveable { mutableStateOf(emptyList<String>()) }

    val isLoading = aiState is AiSliderUiState.Loading

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "AI Slider Designer",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Slider Designer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Describe your style & constraints to generate a live custom slider",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "Quick Ideas",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(aiPromptPresets) { preset ->
                        AssistChip(
                            onClick = {
                                promptText = preset.prompt
                                requirementsText = preset.requirements
                                selectedTags = preset.tags.toList()
                                onClearError()
                            },
                            label = { Text(preset.title) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = promptText,
                    onValueChange = {
                        promptText = it.take(320)
                        onClearError()
                    },
                    label = { Text("Style Prompt") },
                    placeholder = { Text("e.g. Glowing emerald cyberpunk slider with frosted depth") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_prompt_input")
                )

                OutlinedTextField(
                    value = requirementsText,
                    onValueChange = {
                        requirementsText = it.take(320)
                        onClearError()
                    },
                    label = { Text("Requirements (Optional)") },
                    placeholder = { Text("e.g. Right edge vertical, thick segmented bar, cyan/pink RGB") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_requirements_input")
                )

                Text(
                    text = "Requirement Tags",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickRequirementOptions.forEach { tag ->
                        val active = tag in selectedTags
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedTags = if (active) {
                                    selectedTags - tag
                                } else {
                                    val conflicts = when (tag) {
                                        "Vertical" -> setOf("Horizontal")
                                        "Horizontal" -> setOf("Vertical")
                                        "AMOLED Dark" -> setOf("Pastel Light")
                                        "Pastel Light" -> setOf("AMOLED Dark")
                                        else -> emptySet()
                                    }
                                    (selectedTags - conflicts) + tag
                                }
                            },
                            label = { Text(tag) }
                        )
                    }
                }

                Button(
                    onClick = {
                        onGenerate(promptText, requirementsText, selectedTags.toSet())
                    },
                    enabled = !isLoading && (
                        promptText.isNotBlank() ||
                            requirementsText.isNotBlank() ||
                            selectedTags.isNotEmpty()
                        ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ai_generate_slider_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Designing with Gemini...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Slider", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        when (aiState) {
            is AiSliderUiState.Error -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.testTag("ai_error_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Generation error",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "Could not generate slider",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onClearError) {
                                Text("Dismiss", color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            FilledTonalButton(
                                onClick = {
                                    onGenerate(promptText, requirementsText, selectedTags.toSet())
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Retry generation",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
            }

            is AiSliderUiState.Success -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("ai_success_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Slider generated",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Generated: ${aiState.theme.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = aiState.designNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSwitchToCustomize,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tweak", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = onSaveGenerated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save", maxLines = 1)
                            }
                            Button(
                                onClick = onApplyGenerated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Apply", maxLines = 1)
                            }
                        }
                    }
                }
            }

            AiSliderUiState.Idle, AiSliderUiState.Loading -> Unit
        }
    }
}
