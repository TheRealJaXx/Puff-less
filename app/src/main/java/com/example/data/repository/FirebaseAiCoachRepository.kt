package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FirebaseAiCoach"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class FirebaseAiCoachRepository : CravingCoachRepository {

    private val promptSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Short punchy 3-7 word motivational headline"),
            "promptBody" to Schema.string(description = "Warm, personalized 2-sentence coaching message tailored to the user's trigger, time of day, and progress"),
            "microAction" to Schema.string(description = "One concrete 30-to-60 second physical or mental action to curb the urge right now")
        )
    )

    private val insightSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string(description = "Concise 4-8 word summary of the user's primary smoking pattern"),
            "insightBody" to Schema.string(description = "Clear 2-sentence behavioral analysis explaining their top trigger, peak window, and reduction pace"),
            "strategyTip" to Schema.string(description = "One practical habit-loop interruption strategy tailored to their top trigger and peak time window")
        )
    )

    private val promptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = promptSchema
                temperature = 0.7f
            }
        )
    }

    private val insightModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = insightSchema
                temperature = 0.6f
            }
        )
    }

    override suspend fun getPersonalizedPrompt(context: CoachContext): CoachingPromptResult {
        val prompt = buildString {
            appendLine("You are PuffLess, an encouraging, practical smoking reduction coach.")
            appendLine("Generate a personalized craving-curbing prompt for a user right now.")
            appendLine("User context:")
            appendLine("- Current trigger: ${context.trigger.displayName} (${context.trigger.subtitle})")
            appendLine("- Hour of day (0-23): ${context.hourOfDay}")
            appendLine("- Cigarettes logged today: ${context.todayCount}")
            appendLine("- Day 1 baseline cigarettes/day: ${context.baselineCount}")
            appendLine("- Daily target: ${context.dailyTarget ?: "Flexible"}")
            appendLine("- Goal mode: ${context.goalType.label}")
            appendLine("- Minutes since last cigarette: ${context.minutesSinceLastCig}")
            appendLine("- Total money saved so far: ${context.totalMoneySavedFormatted}")
            appendLine("Keep it empathetic, non-judgmental, specific to their trigger and numbers, and concise.")
        }

        val response = withTimeout(AI_TIMEOUT_MS) {
            promptModel.generateContent(prompt)
        }
        val jsonText = response.text
        if (jsonText.isNullOrBlank()) {
            Log.e(TAG, "Gemini returned empty text for personalized prompt")
            throw IllegalStateException("Coach returned an empty response.")
        }

        val json = JSONObject(jsonText)
        return CoachingPromptResult(
            headline = json.getString("headline"),
            promptBody = json.getString("promptBody"),
            microAction = json.getString("microAction"),
            isSamplePreview = false
        )
    }

    override suspend fun getBehavioralInsight(summary: BehavioralSummary): BehavioralInsightResult {
        val breakdownText = summary.triggerStats.joinToString(", ") {
            "${it.trigger.displayName}: ${it.count} (${it.percentage.toInt()}%)"
        }
        val prompt = buildString {
            appendLine("You are PuffLess, a supportive behavioral habit analyst helping a user reduce smoking.")
            appendLine("Analyze the user's smoking trigger patterns and give one actionable strategy.")
            appendLine("User behavioral summary:")
            appendLine("- Total logged cigarettes: ${summary.totalLogs}")
            appendLine("- Top trigger: ${summary.topTrigger?.displayName ?: "None yet"}")
            appendLine("- Trigger breakdown: $breakdownText")
            appendLine("- Peak smoking time window: ${summary.peakTimeWindow ?: "Not enough data yet"}")
            appendLine("- Day 1 baseline: ${summary.baselineCount} cigarettes/day")
            appendLine("- Recent daily average: ${String.format("%.1f", summary.averagePostBaseline)} cigarettes/day")
            appendLine("Be concise, encouraging, and grounded in their actual numbers.")
        }

        val response = withTimeout(AI_TIMEOUT_MS) {
            insightModel.generateContent(prompt)
        }
        val jsonText = response.text
        if (jsonText.isNullOrBlank()) {
            Log.e(TAG, "Gemini returned empty text for behavioral insight")
            throw IllegalStateException("Pattern analyst returned an empty response.")
        }

        val json = JSONObject(jsonText)
        return BehavioralInsightResult(
            headline = json.getString("headline"),
            insightBody = json.getString("insightBody"),
            strategyTip = json.getString("strategyTip"),
            isSamplePreview = false
        )
    }
}
