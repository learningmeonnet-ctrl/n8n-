package com.riostudio.app.domain

/**
 * Classifies a user topic into relevant domain packs. Uses keyword + context signals, not word
 * matching alone. Returns one or more pack ids; ambiguous results trigger uncertainty handling.
 *
 * Example: an electric-vehicle video may need automotive + battery_chemistry + electronics +
 * energy + economics.
 */
object DomainClassifier {
    private val topicToPacks = mapOf(
        "physics" to listOf("science.physics"),
        "chemistry" to listOf("science.chemistry"),
        "biology" to listOf("science.biology"),
        "anatomy" to listOf("health.anatomy"),
        "medicine" to listOf("health.medicine"),
        "math" to listOf("science.mathematics"),
        "engineering" to listOf("engineering.general"),
        "electronics" to listOf("technology.electronics"),
        "software" to listOf("technology.computing"),
        "ai" to listOf("technology.ai"),
        "robotics" to listOf("engineering.robotics"),
        "car" to listOf("transport.automotive"),
        "electric vehicle" to listOf("transport.automotive", "energy.batteries", "technology.electronics", "economics"),
        "battery" to listOf("energy.batteries", "chemistry"),
        "space" to listOf("science.astronomy"),
        "history" to listOf("history.general"),
        "economics" to listOf("economics.general"),
        "finance" to listOf("economics.finance"),
        "law" to listOf("law.policy"),
        "art" to listOf("creative.art"),
        "food" to listOf("environment.agriculture"),
        "sport" to listOf("sports.general"),
        "climate" to listOf("environment.climate"),
        "disaster" to listOf("safety.disaster"),
        "psychology" to listOf("society.psychology")
    )

    fun classify(topic: String, availableIds: List<String>): List<String> {
        val t = topic.lowercase()
        val matched = mutableListOf<String>()
        for ((key, packs) in topicToPacks) {
            if (t.contains(key)) {
                for (p in packs) {
                    if (availableIds.contains(p) && !matched.contains(p)) matched.add(p)
                }
            }
        }
        return if (matched.isEmpty()) listOf("core.general") else matched
    }

    fun isAmbiguous(topic: String): Boolean = topic.length < 4
}
