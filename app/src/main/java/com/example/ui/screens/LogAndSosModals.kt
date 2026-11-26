package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.analytics.DashboardSnapshot
import com.example.data.model.GoalType
import com.example.data.model.SmokingTrigger
import com.example.ui.components.GoalDatePickerDialog
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.accentColor
import com.example.ui.state.PromptUiState
import com.example.ui.theme.LocalPuffLessColors
import com.example.util.DateUtils
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogCigaretteSheet(
    costPerCigFormatted: String,
    isDay1: Boolean,
    wouldTriggerRelapse: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmLog: (SmokingTrigger, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalPuffLessColors.current
    var selectedTrigger by remember { mutableStateOf(SmokingTrigger.CRAVING) }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionEyebrow(text = if (isDay1) "DAY 1 BASELINE" else "TRIGGER CAPTURE")
                    Text(
                        text = if (isDay1) "Log Baseline Cigarette" else "What sparked this?",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = "+$costPerCigFormatted",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (wouldTriggerRelapse) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Heads up: You're at today's limit. Logging this cigarette will cause minor wear & tear in your House.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SmokingTrigger.entries.forEachIndexed { idx, trigger ->
                        if (idx > 0) {
                            HorizontalDivider(color = ext.hairline)
                        }
                        val selected = selectedTrigger == trigger
                        val accent = trigger.accentColor()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .background(if (selected) accent.copy(alpha = 0.08f) else Color.Transparent)
                                .clickable { selectedTrigger = trigger }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("trigger_option_${trigger.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trigger.displayName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = trigger.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(80) },
                label = { Text("Context note (optional)") },
                placeholder = { Text("e.g., After morning coffee") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onConfirmLog(selectedTrigger, note)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("confirm_log_cigarette_button")
            ) {
                Text(
                    text = "Confirm Log · ${selectedTrigger.displayName}",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun FinishDay1Dialog(
    currentLoggedCount: Int,
    costPerCig: Double,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onConfirmBaseline: (Int) -> Unit
) {
    var count by remember { mutableIntStateOf(currentLoggedCount.coerceAtLeast(1)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lock Day 1 Baseline", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Your Day 1 baseline anchors your daily savings and taper target. Confirm your normal daily count:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (count > 1) count-- },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("-1") }
                    Text(
                        text = "$count / day",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    OutlinedButton(
                        onClick = { if (count < 60) count++ },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("+1") }
                }
                SectionEyebrow(
                    text = "DAILY SPEND BENCHMARK · ${DateUtils.formatCurrency(currencySymbol, count * costPerCig)}",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmBaseline(count)
                    onDismiss()
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_lock_baseline_button")
            ) {
                Text("Lock Baseline (+75 XP)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep Tracking") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CravingSosModal(
    snapshot: DashboardSnapshot,
    promptState: PromptUiState,
    onRequestPrompt: (SmokingTrigger) -> Unit,
    onVictory: (SmokingTrigger, String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalPuffLessColors.current
    var selectedTrigger by remember { mutableStateOf(snapshot.topTrigger ?: SmokingTrigger.CRAVING) }
    var waveSecondsLeft by remember { mutableIntStateOf(45) }

    LaunchedEffect(Unit) {
        onRequestPrompt(selectedTrigger)
    }

    LaunchedEffect(waveSecondsLeft) {
        if (waveSecondsLeft > 0) {
            delay(1_000L)
            waveSecondsLeft--
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "breath")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.68f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_pulse"
    )
    val breathLabel = if (pulse > 0.84f) "INHALE WITH REN" else "SLOW EXHALE"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SectionEyebrow(text = "BREATHE WITH HOUSE COMPANION", color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Ride the Wave",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Anime House Companion + Breathing Cadence Ring
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = ext.deepBanner,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(126.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(126.dp)) {
                            drawCircle(
                                color = Color(0xFF45D1A1).copy(alpha = 0.16f),
                                radius = (size.minDimension / 2f) * pulse
                            )
                            drawCircle(
                                color = Color(0xFF45D1A1).copy(alpha = 0.7f),
                                radius = (size.minDimension / 2f) * pulse,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                        Image(
                            painter = painterResource(id = R.drawable.img_anime_companion),
                            contentDescription = "Anime house companion breathing with you",
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (waveSecondsLeft > 0) "${waveSecondsLeft}s" else "0s",
                            style = MaterialTheme.typography.displayMedium,
                            color = Color.White
                        )
                        SectionEyebrow(
                            text = if (waveSecondsLeft > 0) breathLabel else "WAVE PASSED",
                            color = Color(0xFF45D1A1)
                        )
                        Text(
                            text = if (pulse > 0.84f) {
                                "\"Deep breath in together... let your shoulders drop.\""
                            } else {
                                "\"Slow exhale... every craving passes and keeps our house bright.\""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD5E5DF)
                        )
                    }
                }
            }

            SectionEyebrow(text = "SELECT URGE TRIGGER")

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmokingTrigger.entries.forEach { trigger ->
                    val selected = selectedTrigger == trigger
                    val accent = trigger.accentColor()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) accent.copy(alpha = 0.14f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (selected) accent else ext.hairline),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedTrigger = trigger
                                onRequestPrompt(trigger)
                            }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = trigger.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, ext.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                when (promptState) {
                    PromptUiState.Idle, PromptUiState.Loading -> {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Crafting personalized coaching...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is PromptUiState.Error -> {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Coach Unavailable",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = promptState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { onRequestPrompt(selectedTrigger) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Retry Coaching Prompt")
                            }
                        }
                    }
                    is PromptUiState.Loaded -> {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = promptState.result.headline,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                IconButton(
                                    onClick = { onRequestPrompt(selectedTrigger) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Refresh prompt",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = promptState.result.promptBody,
                                style = MaterialTheme.typography.bodySmall
                            )
                            HorizontalDivider(color = ext.hairline)
                            Text(
                                text = "Action · ${promptState.result.microAction}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            val promptSummary = (promptState as? PromptUiState.Loaded)?.result?.headline
                ?: selectedTrigger.displayName

            Button(
                onClick = {
                    onVictory(selectedTrigger, promptSummary)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("craving_victory_button")
            ) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "I Beat This Craving (+25 XP)",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingsSheet(
    snapshot: DashboardSnapshot,
    onSave: (
        packPrice: Double,
        cigsPerPack: Int,
        currencySymbol: String,
        goalType: GoalType,
        targetCigsPerDay: Int,
        targetDateEpochDay: Long?
    ) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val profile = snapshot.profile
    val ext = LocalPuffLessColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currency = "Bucks"
    var packPriceText by remember { mutableStateOf(String.format("%.2f", profile.packPrice)) }
    var cigsPerPackText by remember { mutableStateOf(profile.cigsPerPack.toString()) }
    var goalType by remember { mutableStateOf(profile.goalType) }
    var targetCigsPerDay by remember { mutableIntStateOf(profile.targetCigsPerDay.coerceAtLeast(1)) }
    var targetDateEpochDay by remember {
        mutableStateOf(profile.targetDateEpochDay ?: (DateUtils.currentEpochDay() + 30L))
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    val parsedPrice = packPriceText.toDoubleOrNull() ?: 0.0
    val parsedCigs = cigsPerPackText.toIntOrNull() ?: 0
    val isValid = parsedPrice > 0.0 && parsedCigs > 0

    if (showDatePicker) {
        GoalDatePickerDialog(
            initialEpochDay = targetDateEpochDay,
            onDateSelected = { targetDateEpochDay = it },
            onDismiss = { showDatePicker = false }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset All Habit Data?") },
            text = { Text("This clears your cigarette logs, baseline, achievements, and restarts Day 1.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmReset = false
                        onResetAll()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Reset Everything") }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionEyebrow(text = "CONFIGURATION")
            Text(
                text = "Pack Pricing & Goal",
                style = MaterialTheme.typography.titleLarge
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow(text = "CURRENCY")
                    Text(
                        text = "Bucks (Universal)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = packPriceText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            packPriceText = input
                        }
                    },
                    label = { Text("Pack Cost ($currency)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = cigsPerPackText,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.all { it.isDigit() }) {
                            cigsPerPackText = input.take(3)
                        }
                    },
                    label = { Text("Cigs / Pack") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            SectionEyebrow(text = "REDUCTION PLAN")

            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ext.hairline),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    GoalType.entries.forEachIndexed { idx, option ->
                        if (idx > 0) {
                            HorizontalDivider(color = ext.hairline)
                        }
                        val selected = goalType == option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .clickable { goalType = option }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(option.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    option.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (goalType != GoalType.NONE) {
                if (goalType == GoalType.REDUCE_TO_TARGET) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Target daily limit", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "$targetCigsPerDay / day",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = targetCigsPerDay.toFloat(),
                        onValueChange = { targetCigsPerDay = it.roundToInt() },
                        valueRange = 1f..20f,
                        steps = 18
                    )
                }

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ext.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Target Date · ${DateUtils.formatFullDate(targetDateEpochDay)}")
                }
            }

            Button(
                onClick = {
                    if (isValid) {
                        onSave(
                            parsedPrice,
                            parsedCigs,
                            currency,
                            goalType,
                            if (goalType == GoalType.QUIT_BY_DATE) 0 else targetCigsPerDay,
                            if (goalType == GoalType.NONE) null else targetDateEpochDay
                        )
                        onDismiss()
                    }
                },
                enabled = isValid,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_goal_settings_button")
            ) {
                Text("Save Changes")
            }

            OutlinedButton(
                onClick = { confirmReset = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Reset All Data & Restart Day 1")
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
