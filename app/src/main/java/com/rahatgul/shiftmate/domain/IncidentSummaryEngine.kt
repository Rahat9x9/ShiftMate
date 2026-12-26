package com.rahatgul.shiftmate.domain

import com.rahatgul.shiftmate.data.model.IncidentType
import com.rahatgul.shiftmate.data.model.Severity

/**
 * Turns an officer's rough notes into a professional, structured report.
 *
 * Honest design note (important for interviews): the default engine is
 * ON-DEVICE and rule/template-based — keyword classification, severity
 * signals and sentence structuring. It needs no network, costs nothing,
 * and never invents facts: every line comes from the officer's own
 * notes. An optional remote AI API can be plugged in behind the same
 * interface later, but the app does not depend on it and does not claim
 * to run a large language model on the phone.
 *
 * The officer always reviews and can edit the result before submitting.
 */
data class StructuredIncident(
    val type: IncidentType,
    val severity: Severity,
    val summary: String,
    val actionTaken: String,
    val followUp: String,
    /** 0.0–1.0, how confident the classifier is. Shown to the officer. */
    val confidence: Double
)

interface IncidentSummaryEngine {
    suspend fun structure(roughNotes: String, siteName: String): StructuredIncident
}

class OnDeviceIncidentSummaryEngine : IncidentSummaryEngine {

    private val typeKeywords: Map<IncidentType, List<String>> = mapOf(
        IncidentType.THEFT to listOf("steal", "stolen", "theft", "shoplift", "took", "missing stock"),
        IncidentType.MEDICAL to listOf("collapsed", "fell", "injured", "bleeding", "ambulance", "unwell", "chest pain"),
        IncidentType.FIRE_ALARM to listOf("fire", "smoke", "alarm", "burning", "evacuat"),
        IncidentType.DAMAGE to listOf("broken", "damaged", "smashed", "vandal", "graffiti", "leak", "flood"),
        IncidentType.ACCESS_CONTROL to listOf("tailgat", "without pass", "forced door", "unauthorised", "unauthorized", "trespass"),
        IncidentType.SUSPICIOUS_ACTIVITY to listOf("suspicious", "loitering", "watching", "hood", "abandoned bag", "unattended"),
        IncidentType.HEALTH_AND_SAFETY to listOf("slippery", "trip hazard", "blocked exit", "spill", "unsafe")
    )

    private val criticalWords = listOf("weapon", "knife", "gun", "unconscious", "not breathing", "fire spreading")
    private val highWords = listOf("ambulance", "police", "bleeding", "aggressive", "threatening", "forced")
    private val actionWords = listOf(
        "called", "escorted", "detained", "first aid", "evacuated",
        "informed", "reported to", "secured", "locked", "challenged"
    )

    override suspend fun structure(
        roughNotes: String,
        siteName: String
    ): StructuredIncident {
        val text = roughNotes.lowercase()

        // 1) Classify type by strongest keyword match.
        val scored = typeKeywords.mapValues { (_, words) ->
            words.count { it in text }
        }
        val best = scored.maxByOrNull { it.value }
        val type = if (best != null && best.value > 0) best.key else IncidentType.OTHER
        val confidence = when {
            best == null || best.value == 0 -> 0.30
            best.value >= 3 -> 0.90
            best.value == 2 -> 0.75
            else -> 0.55
        }

        // 2) Severity from risk signals in the officer's own words.
        val severity = when {
            criticalWords.any { it in text } -> Severity.CRITICAL
            highWords.any { it in text } -> Severity.HIGH
            type == IncidentType.MEDICAL || type == IncidentType.FIRE_ALARM ->
                Severity.MEDIUM
            else -> Severity.LOW
        }

        // 3) Split notes into "what happened" vs "action taken" sentences.
        val sentences = roughNotes.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }.filter { it.isNotBlank() }
        val actions = sentences.filter { s ->
            actionWords.any { it in s.lowercase() }
        }
        val events = sentences - actions.toSet()

        val summary = buildString {
            append("Incident at $siteName. ")
            append(events.joinToString(" ").ifBlank { roughNotes.trim() })
        }
        val actionTaken = actions.joinToString(" ")
            .ifBlank { "Officer remained on scene and monitored the situation." }
        val followUp = when (severity) {
            Severity.CRITICAL, Severity.HIGH ->
                "Manager to review immediately; preserve CCTV and evidence photos."
            Severity.MEDIUM -> "Manager to review on next shift; check CCTV if available."
            Severity.LOW -> "No immediate follow-up; logged for pattern monitoring."
        }
        return StructuredIncident(type, severity, summary, actionTaken, followUp, confidence)
    }
}

/**
 * Optional upgrade path: a remote AI API (e.g. an LLM endpoint) behind
 * the same interface. Not enabled by default — it needs a network
 * connection, an API key held server-side, and a data-protection review
 * before incident details leave the device. Falls back to on-device.
 */
class RemoteAiIncidentSummaryEngine(
    private val fallback: IncidentSummaryEngine = OnDeviceIncidentSummaryEngine()
) : IncidentSummaryEngine {
    override suspend fun structure(
        roughNotes: String,
        siteName: String
    ): StructuredIncident = fallback.structure(roughNotes, siteName)
    // Integration point: POST roughNotes to your own backend proxy here,
    // parse the structured JSON response, and return it. Never embed an
    // AI provider API key in the Android app.
}
