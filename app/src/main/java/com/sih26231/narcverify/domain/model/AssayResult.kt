package com.sih26231.narcverify.domain.model

sealed class AssayResult {
    abstract val reagentUsed: ChemicalReagent
    abstract val substanceName: String
    abstract val confidenceScore: Double
    abstract val deltaE: Double
    abstract val observedKinetics: ReactionKinetics

    data class PositiveMatch(
        override val substanceName: String,
        override val confidenceScore: Double,
        override val deltaE: Double,
        val reactionVelocity: Double,
        val kineticCurve: List<Pair<Float, Double>>,
        override val reagentUsed: ChemicalReagent,
        override val observedKinetics: ReactionKinetics = ReactionKinetics.LINEAR
    ) : AssayResult() {
        constructor(
            substanceName: String,
            confidenceScore: Float,
            deltaE: Double,
            reactionVelocity: Double,
            kineticCurve: List<Pair<Float, Double>>,
            reagentUsed: ChemicalReagent,
            observedKinetics: ReactionKinetics = ReactionKinetics.LINEAR
        ) : this(
            substanceName = substanceName,
            confidenceScore = confidenceScore.toDouble(),
            deltaE = deltaE,
            reactionVelocity = reactionVelocity,
            kineticCurve = kineticCurve,
            reagentUsed = reagentUsed,
            observedKinetics = observedKinetics
        )
    }

    data class NegativeOrInconclusive(
        val failureReason: FailureReason,
        val telemetryMessage: String,
        val rawDeltaE: Double,
        override val reagentUsed: ChemicalReagent
    ) : AssayResult() {
        override val substanceName: String
            get() = "INCONCLUSIVE — ${failureReason.name.replace("_", " ")}"
        override val confidenceScore: Double
            get() = 0.0
        override val deltaE: Double
            get() = rawDeltaE
        override val observedKinetics: ReactionKinetics
            get() = ReactionKinetics.LINEAR
    }

    val isAdulterantSuspected: Boolean
        get() = when (this) {
            is PositiveMatch -> deltaE in 6.0..11.0
            is NegativeOrInconclusive -> false
        }

    val adulterantWarning: String?
        get() = when (this) {
            is PositiveMatch -> if (isAdulterantSuspected) "⚠ ADULTERANT WARNING: Color deviation falls in ambiguous zone. Sample may contain adulterants." else null
            is NegativeOrInconclusive -> telemetryMessage
        }

    val isConfidentMatch: Boolean
        get() = when (this) {
            is PositiveMatch -> confidenceScore >= 0.35 && !isAdulterantSuspected
            is NegativeOrInconclusive -> false
        }

    val confidenceLabel: String
        get() = when {
            confidenceScore >= 0.85 -> "HIGH CONFIDENCE"
            confidenceScore >= 0.60 -> "MODERATE CONFIDENCE"
            confidenceScore >= 0.35 -> "LOW CONFIDENCE"
            else -> "INCONCLUSIVE"
        }

    val ndpsSchedule: String
        get() = when (this) {
            is PositiveMatch -> "NDPS ACT 1985 SCHEDULE — CONTROLLED SUBSTANCE"
            is NegativeOrInconclusive -> "N/A"
        }

    val deltaEHistory: List<Double>
        get() = when (this) {
            is PositiveMatch -> kineticCurve.map { it.second }
            is NegativeOrInconclusive -> emptyList()
        }
}

enum class FailureReason {
    UNKNOWN_CHROMATIC_SIGNATURE,
    INSUFFICIENT_LIQUID_ROI,
    NO_COLOR_CHANGE_DETECTED,
    ERRATIC_MOTION_OR_LIGHTING,
    API_ERROR,
    NETWORK_ERROR,
    FILE_IO_ERROR
}
