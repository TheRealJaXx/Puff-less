package com.example.data.repository

import com.example.data.model.GoalType
import com.example.data.model.SmokingTrigger
import com.example.data.model.TriggerStat
import kotlinx.coroutines.delay

data class CoachContext(
    val trigger: SmokingTrigger,
    val todayCount: Int,
    val baselineCount: Int,
    val dailyTarget: Int?,
    val goalType: GoalType,
    val totalMoneySavedFormatted: String,
    val minutesSinceLastCig: Long,
    val hourOfDay: Int
)

data class CoachingPromptResult(
    val headline: String,
    val promptBody: String,
    val microAction: String,
    val isSamplePreview: Boolean = true
)

data class BehavioralSummary(
    val totalLogs: Int,
    val topTrigger: SmokingTrigger?,
    val triggerStats: List<TriggerStat>,
    val peakTimeWindow: String?,
    val baselineCount: Int,
    val averagePostBaseline: Double
)

data class BehavioralInsightResult(
    val headline: String,
    val insightBody: String,
    val strategyTip: String,
    val isSamplePreview: Boolean = true
)

/**
 * Abstraction for personalized craving-curbing prompts and behavioral pattern analysis.
 * Backed by [SampleCravingCoachRepository] when Firebase AI Logic is not enabled.
 */
interface CravingCoachRepository {
    suspend fun getPersonalizedPrompt(context: CoachContext): CoachingPromptResult
    suspend fun getBehavioralInsight(summary: BehavioralSummary): BehavioralInsightResult
}

/**
 * Sample coaching implementation used when Firebase setup is declined.
 * Returns clearly labeled sample responses tailored to the user's trigger and progress.
 */
class SampleCravingCoachRepository : CravingCoachRepository {

    override suspend fun getPersonalizedPrompt(context: CoachContext): CoachingPromptResult {
        delay(250)
        val timeCue = when (context.hourOfDay) {
            in 5..11 -> "morning routine"
            in 12..16 -> "midday reset"
            in 17..21 -> "evening wind-down"
            else -> "late-night quiet"
        }

        val savedNote = if (context.baselineCount > 0) {
            "You have already saved ${context.totalMoneySavedFormatted} toward your freedom."
        } else {
            "Every pause builds momentum for your baseline."
        }

        return when (context.trigger) {
            SmokingTrigger.CRAVING -> CoachingPromptResult(
                headline = "Ride Out This $timeCue Craving",
                promptBody = "Sample Coaching Preview: This physical urge peaks in about 3 minutes and then drops fast. You're at ${context.todayCount} today—delaying just one smoke protects your ${context.minutesSinceLastCig}m reset streak. $savedNote",
                microAction = "Take 4 slow box breaths (4s in, 4s hold, 4s out) and drink a glass of cold water.",
                isSamplePreview = true
            )
            SmokingTrigger.CONVENIENCE -> CoachingPromptResult(
                headline = "Interrupt the Autopilot Loop",
                promptBody = "Sample Coaching Preview: Convenience smokes happen before you even decide to smoke. During your $timeCue, your brain expects a familiar hand-to-mouth cue rather than actual nicotine. $savedNote",
                microAction = "Swap the autopilot trigger: stand up, stretch your shoulders for 30 seconds, or chew a mint.",
                isSamplePreview = true
            )
            SmokingTrigger.SOCIAL_PRESSURE -> CoachingPromptResult(
                headline = "Own Your Social Moment",
                promptBody = "Sample Coaching Preview: Being around smokers makes stepping out feel automatic. Remember you don't need a cigarette to belong in the conversation. $savedNote",
                microAction = "Hold a cold drink in your dominant hand and step inside or change your spot for 2 minutes.",
                isSamplePreview = true
            )
            SmokingTrigger.STRESS -> CoachingPromptResult(
                headline = "Decompress Without the Rebound",
                promptBody = "Sample Coaching Preview: Nicotine briefly masks stress, then raises your heart rate and anxiety 20 minutes later. Give your nervous system a real reset during this $timeCue. $savedNote",
                microAction = "Drop your shoulders, unclench your jaw, and take 3 long physiological sighs (double inhale, slow exhale).",
                isSamplePreview = true
            )
        }
    }

    override suspend fun getBehavioralInsight(summary: BehavioralSummary): BehavioralInsightResult {
        delay(250)
        val top = summary.topTrigger
        val window = summary.peakTimeWindow ?: "daytime"

        if (summary.totalLogs == 0 || top == null) {
            return BehavioralInsightResult(
                headline = "Start Mapping Your Rhythm",
                insightBody = "Sample Coaching Preview: Log your first few cigarettes and triggers so PuffLess can spotlight when and why cravings hit.",
                strategyTip = "Day 1 is all about curiosity—tap a trigger each time you light up.",
                isSamplePreview = true
            )
        }

        val topPct = summary.triggerStats.firstOrNull { it.trigger == top }?.percentage?.toInt() ?: 0
        val reductionNote = if (summary.baselineCount > 0 && summary.averagePostBaseline > 0) {
            val diff = summary.baselineCount - summary.averagePostBaseline
            if (diff > 0) "You're averaging ${String.format("%.1f", diff)} fewer cigarettes per day than your Day 1 baseline."
            else "Keep tracking daily—each trigger you notice weakens the habit loop."
        } else {
            "Once your Day 1 baseline locks in, we'll compare your daily pace against it."
        }

        val strategy = when (top) {
            SmokingTrigger.CRAVING -> "Set a 5-minute timer before acting on $window cravings—most urges subside before it rings."
            SmokingTrigger.CONVENIENCE -> "Rearrange your $window routine (move ashtrays/lighters out of reach, keep sugar-free gum handy)."
            SmokingTrigger.SOCIAL_PRESSURE -> "Prepare a simple go-to line ('I'm taking a breather from smoking today') before $window hangouts."
            SmokingTrigger.STRESS -> "Schedule a 2-minute walk or breathing reset right before your peak $window stress window."
        }

        return BehavioralInsightResult(
            headline = "${top.displayName} Drives $topPct% of Your Logs",
            insightBody = "Sample Coaching Preview: Most of your logged smokes happen during $window and are triggered by ${top.displayName.lowercase()}. $reductionNote",
            strategyTip = strategy,
            isSamplePreview = true
        )
    }
}
