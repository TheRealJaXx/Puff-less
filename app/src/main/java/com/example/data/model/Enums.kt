package com.example.data.model

enum class SmokingTrigger(
    val displayName: String,
    val subtitle: String,
    val quickTip: String
) {
    CRAVING(
        displayName = "Craving",
        subtitle = "Physical urge or nicotine dip",
        quickTip = "Cravings peak and fade in 3–5 minutes. Ride the wave with deep breaths."
    ),
    CONVENIENCE(
        displayName = "Convenience",
        subtitle = "Routine break, coffee, or driving",
        quickTip = "Break autopilot loops by swapping your hand habit with cold water or gum."
    ),
    SOCIAL_PRESSURE(
        displayName = "Social Pressure",
        subtitle = "Friends, drinks, or work breaks",
        quickTip = "Keep a drink or mint in hand and step away briefly during smoke breaks."
    ),
    STRESS(
        displayName = "Stress",
        subtitle = "Tension, overwhelm, or frustration",
        quickTip = "Box breathing lowers cortisol faster than nicotine without the rebound spike."
    )
}

enum class GoalType(val label: String, val description: String) {
    NONE("Flexible Tracking", "Track freely and beat your Day 1 baseline at your own pace"),
    QUIT_BY_DATE("Quit Completely", "Taper down to 0 cigarettes by a target quit date"),
    REDUCE_TO_TARGET("Reduce Daily Limit", "Cut down to a target number of cigarettes per day by a date")
}

enum class HouseRoomType(
    val displayName: String,
    val subtitle: String,
    val repairCostCredits: Int
) {
    LOUNGE("Lounge", "Sunlit living area & tatami hearth", 30),
    DINING("Dining Room", "Warm timber table & tea corner", 35),
    STUDY("Study", "Quiet reading desk & bookshelf", 40),
    BATHROOM("Bathroom", "Cedar soaking tub & vanity", 45),
    BEDROOM_1("Bedroom 1", "Primary resting room & shoji window", 50),
    BEDROOM_2("Bedroom 2", "Guest room & afternoon reading nook", 50)
}

enum class FurnitureColor(
    val displayName: String,
    val primaryHex: Long,
    val shadowHex: Long
) {
    MATCHA("Matcha Sage", 0xFF6B9E78, 0xFF477253),
    SAKURA("Sakura Coral", 0xFFE38B7B, 0xFFB86254),
    INDIGO("Aizome Indigo", 0xFF496A8F, 0xFF2F4967),
    HINOKI("Warm Hinoki", 0xFFD2A368, 0xFFA47A44),
    CHARCOAL("Sumi Charcoal", 0xFF4A504E, 0xFF2B302E)
}
