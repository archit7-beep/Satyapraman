package com.sih26231.narcverify.domain.model

/**
 * Represents the outcome of a presumptive colorimetric drug test.
 *
 * This is a transient in-memory result produced by the CielabClassifier
 * after analyzing the kinetic color reaction. It is later persisted
 * to the Room database as a [com.sih26231.narcverify.data.local.SeizureEntity].
 *
 * STATUTORY NOTICE: This result is PRESUMPTIVE ONLY and does not constitute
 * confirmatory identification. Forensic GC-MS analysis is required for
 * statutory conviction under the NDPS Act, 1985.
 */
data class PresumptiveResult(
    /** The identified substance name (e.g., "Morphine / Heroin"). */
    val substanceName: String,

    /** The reagent type used for this test. */
    val reagentUsed: ChemicalReagent,

    /** The NDPS Act schedule of the identified substance. */
    val ndpsSchedule: String,

    /**
     * The minimum CIEDE2000 Delta E distance between the measured kinetic
     * color profile and the best-matching reference profile.
     * Lower values indicate a closer match.
     *
     * Interpretation:
     * - ΔE < 1.0  : Imperceptible difference (excellent match)
     * - ΔE 1.0–3.5: Noticeable but acceptable match
     * - ΔE 3.5–7.0: Potential adulterant / ambiguous (flagged)
     * - ΔE > 7.0  : No match / inconclusive
     */
    val deltaE: Double,

    /**
     * Confidence score from 0.0 to 1.0.
     * Computed as: max(0, 1.0 - (deltaE / MAX_DELTA_E_THRESHOLD))
     */
    val confidenceScore: Double,

    /** Whether an adulterant is suspected based on ΔE in the ambiguous zone. */
    val isAdulterantSuspected: Boolean,

    /** Human-readable warning message if adulterant flagging was triggered. */
    val adulterantWarning: String?,

    /** The final measured L*a*b* color from the sample. */
    val measuredLab: LabColorVector,

    /** The closest reference L*a*b* color that was matched against. */
    val referenceLab: LabColorVector,

    /** The kinetic reaction type observed. */
    val observedKinetics: ReactionKinetics,

    /** Full kinetic history: L*a*b* samples at each 200ms interval. */
    val kineticHistory: List<LabColorVector>,

    /** Full ΔE history: Delta E at each 200ms interval. */
    val deltaEHistory: List<Double>,

    /** Unix epoch millis when this result was produced. */
    val timestampUtc: Long,

    /** Raw captured image bytes (JPEG) for evidence bundling. */
    val rawImageBytes: ByteArray? = null,

    /** SHA-256 hex string of the raw image bytes. */
    val rawImageSha256: String? = null
) {
    companion object {
        /** Maximum ΔE beyond which no confident match is possible. */
        const val MAX_DELTA_E_THRESHOLD = 15.0

        /** ΔE range considered as adulterant/ambiguous zone. */
        const val ADULTERANT_LOWER_BOUND = 6.0
        const val ADULTERANT_UPPER_BOUND = 11.0

        /**
         * Creates an inconclusive result when no reference profile matches.
         */
        fun inconclusive(
            reagent: ChemicalReagent,
            measuredLab: LabColorVector,
            deltaE: Double,
            kineticHistory: List<LabColorVector>,
            deltaEHistory: List<Double>,
            timestampUtc: Long
        ): PresumptiveResult = PresumptiveResult(
            substanceName = "INCONCLUSIVE — No confident match",
            reagentUsed = reagent,
            ndpsSchedule = "N/A",
            deltaE = deltaE,
            confidenceScore = 0.0,
            isAdulterantSuspected = false,
            adulterantWarning = "Color reaction did not match any certified reference profile. " +
                    "Sample may be an unknown substance or heavily adulterated.",
            measuredLab = measuredLab,
            referenceLab = LabColorVector.ORIGIN,
            observedKinetics = ReactionKinetics.LINEAR,
            kineticHistory = kineticHistory,
            deltaEHistory = deltaEHistory,
            timestampUtc = timestampUtc
        )
    }

    /** Human-readable confidence label. */
    val confidenceLabel: String
        get() = when {
            confidenceScore >= 0.85 -> "HIGH CONFIDENCE"
            confidenceScore >= 0.60 -> "MODERATE CONFIDENCE"
            confidenceScore >= 0.35 -> "LOW CONFIDENCE"
            else -> "INCONCLUSIVE"
        }

    /** Whether this result represents a confident identification. */
    val isConfidentMatch: Boolean
        get() = confidenceScore >= 0.35 && !isAdulterantSuspected

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PresumptiveResult) return false
        return substanceName == other.substanceName &&
                reagentUsed == other.reagentUsed &&
                deltaE == other.deltaE &&
                timestampUtc == other.timestampUtc
    }

    override fun hashCode(): Int {
        var result = substanceName.hashCode()
        result = 31 * result + reagentUsed.hashCode()
        result = 31 * result + deltaE.hashCode()
        result = 31 * result + timestampUtc.hashCode()
        return result
    }
}
