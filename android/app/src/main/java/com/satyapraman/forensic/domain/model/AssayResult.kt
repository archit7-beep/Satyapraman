package com.satyapraman.forensic.domain.model

sealed class AssayResult {
    abstract val reagentUsed: ChemicalReagent
    abstract val substanceName: String
    abstract val confidenceScore: Double
    abstract val deltaE: Double
    abstract val observedKinetics: ReactionKinetics
    open val forensicNotes: String = ""
    open val isArucoDetected: Boolean = false
    open val calibrationSource: String = "DIGITAL_REFERENCE_CARD"
    open val calibrationDescription: String = "Verified from Digital Reference Card (Built-in CIE-D65 Optical Standard)"

    data class PositiveMatch(
        override val substanceName: String,
        override val confidenceScore: Double,
        override val deltaE: Double,
        val reactionVelocity: Double,
        val kineticCurve: List<Pair<Float, Double>>,
        override val reagentUsed: ChemicalReagent,
        override val observedKinetics: ReactionKinetics = ReactionKinetics.LINEAR,
        override val forensicNotes: String = "",
        override val isArucoDetected: Boolean = false,
        override val calibrationSource: String = if (isArucoDetected) "PHYSICAL_ARUCO_CARD" else "DIGITAL_REFERENCE_CARD",
        override val calibrationDescription: String = if (isArucoDetected)
            "Calibrated against in-frame physical ArUco reference card. Reaction color normalized via physical fiducial patches."
        else
            "Verified from Digital Reference Card (Built-in CIE-D65 Optical Standard)"
    ) : AssayResult() {
        constructor(
            substanceName: String,
            confidenceScore: Float,
            deltaE: Double,
            reactionVelocity: Double,
            kineticCurve: List<Pair<Float, Double>>,
            reagentUsed: ChemicalReagent,
            observedKinetics: ReactionKinetics = ReactionKinetics.LINEAR,
            forensicNotes: String = "",
            isArucoDetected: Boolean = false,
            calibrationSource: String = if (isArucoDetected) "PHYSICAL_ARUCO_CARD" else "DIGITAL_REFERENCE_CARD",
            calibrationDescription: String = if (isArucoDetected)
                "Calibrated against in-frame physical ArUco reference card. Reaction color normalized via physical fiducial patches."
            else
                "Verified from Digital Reference Card (Built-in CIE-D65 Optical Standard)"
        ) : this(
            substanceName = substanceName,
            confidenceScore = confidenceScore.toDouble(),
            deltaE = deltaE,
            reactionVelocity = reactionVelocity,
            kineticCurve = kineticCurve,
            reagentUsed = reagentUsed,
            observedKinetics = observedKinetics,
            forensicNotes = forensicNotes,
            isArucoDetected = isArucoDetected,
            calibrationSource = calibrationSource,
            calibrationDescription = calibrationDescription
        )
    }

    data class NegativeOrInconclusive(
        val failureReason: FailureReason,
        val telemetryMessage: String,
        val rawDeltaE: Double,
        override val reagentUsed: ChemicalReagent,
        override val isArucoDetected: Boolean = false,
        override val calibrationSource: String = if (isArucoDetected) "PHYSICAL_ARUCO_CARD" else "DIGITAL_REFERENCE_CARD",
        override val calibrationDescription: String = if (isArucoDetected)
            "Calibrated against in-frame physical ArUco reference card. Reaction color normalized via physical fiducial patches."
        else
            "Verified from Digital Reference Card (Built-in CIE-D65 Optical Standard)"
    ) : AssayResult() {
        override val substanceName: String
            get() = if (failureReason == FailureReason.NOT_A_VALID_TEST_IMAGE) {
                "INVALID IMAGE — NOT A TEST SUBSTANCE"
            } else {
                "INCONCLUSIVE — ${failureReason.name.replace("_", " ")}"
            }
        override val confidenceScore: Double
            get() = 0.0
        override val deltaE: Double
            get() = rawDeltaE
        override val observedKinetics: ReactionKinetics
            get() = ReactionKinetics.LINEAR
        override val forensicNotes: String
            get() = telemetryMessage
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
    FILE_IO_ERROR,
    NOT_A_VALID_TEST_IMAGE
}
