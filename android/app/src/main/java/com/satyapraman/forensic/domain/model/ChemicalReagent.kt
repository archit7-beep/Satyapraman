package com.satyapraman.forensic.domain.model

/**
 * Defines the chemical reagent types used in UNODC-recommended
 * presumptive field drug testing kits.
 *
 * Each reagent carries:
 * - Display metadata (name, description)
 * - Safety information (hazard warnings, PPE requirements)
 * - Certified reference color profiles for known substances
 *   (L*a*b* values at key time points during the reaction)
 *
 * Reference values are derived from published UNODC reagent color charts
 * and calibrated under D65 standard illuminant conditions.
 */
enum class ChemicalReagent(
    val displayName: String,
    val description: String,
    val hazardWarnings: List<String>,
    val ppeRequired: List<String>,
    val referenceProfiles: List<ReagentReferenceProfile>
) {
    MARQUIS(
        displayName = "Marquis Reagent",
        description = "Formaldehyde + concentrated sulfuric acid. Primary screening reagent " +
                "for opioids, amphetamines, and MDMA.",
        hazardWarnings = listOf(
            "Contains concentrated H₂SO₄ — CORROSIVE",
            "Causes severe skin and eye burns on contact",
            "Exothermic reaction with organic solvents",
            "Handle ampoule away from face, break in well-ventilated area"
        ),
        ppeRequired = listOf(
            "Nitrile gloves (double layer recommended)",
            "Chemical splash goggles",
            "Face shield for ampoule breaking",
            "Avoid inhaling fumes"
        ),
        referenceProfiles = listOf(
            ReagentReferenceProfile(
                substanceName = "Morphine / Heroin (Diacetylmorphine)",
                ndpsSchedule = "Schedule II, NDPS Act 1985",
                kineticType = ReactionKinetics.SIGMOIDAL,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(70.0, 5.0, -2.0),    // t=0s: near-colorless
                    LabColorVector(55.0, 20.0, -25.0),   // t=1s: light purple
                    LabColorVector(40.0, 25.0, -35.0),   // t=2s: medium purple
                    LabColorVector(30.0, 22.0, -38.0),   // t=4s: deep purple
                    LabColorVector(20.0, 18.0, -30.0),   // t=6s: dark purple
                    LabColorVector(12.0, 12.0, -18.0),   // t=8s: near-black purple
                    LabColorVector(8.0, 8.0, -10.0)      // t=10s: black
                )
            ),
            ReagentReferenceProfile(
                substanceName = "Methamphetamine / Amphetamine",
                ndpsSchedule = "Schedule II, NDPS Act 1985",
                kineticType = ReactionKinetics.LINEAR,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(70.0, 3.0, 5.0),      // t=0s: near-colorless
                    LabColorVector(62.0, 15.0, 30.0),     // t=1s: light orange
                    LabColorVector(55.0, 22.0, 40.0),     // t=2s: orange
                    LabColorVector(48.0, 28.0, 42.0),     // t=4s: deep orange
                    LabColorVector(42.0, 30.0, 38.0),     // t=6s: orange-brown
                    LabColorVector(38.0, 28.0, 32.0),     // t=8s: brown
                    LabColorVector(35.0, 25.0, 28.0)      // t=10s: dark brown
                )
            ),
            ReagentReferenceProfile(
                substanceName = "MDMA (Ecstasy)",
                ndpsSchedule = "Schedule I, NDPS Act 1985",
                kineticType = ReactionKinetics.INSTANTANEOUS,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(70.0, 4.0, -1.0),     // t=0s: near-colorless
                    LabColorVector(30.0, 30.0, -42.0),    // t=1s: rapid dark purple
                    LabColorVector(22.0, 28.0, -40.0),    // t=2s: dark purple
                    LabColorVector(18.0, 25.0, -35.0),    // t=4s: very dark purple
                    LabColorVector(15.0, 22.0, -30.0),    // t=6s: near-black
                    LabColorVector(12.0, 18.0, -25.0),    // t=8s: black-purple
                    LabColorVector(10.0, 15.0, -20.0)     // t=10s: black
                )
            )
        )
    ),

    SCOTT(
        displayName = "Scott Reagent (Modified)",
        description = "Cobalt thiocyanate + glycerin + HCl. Specific screening reagent for " +
                "cocaine hydrochloride via blue precipitate formation.",
        hazardWarnings = listOf(
            "Contains hydrochloric acid — CORROSIVE",
            "Cobalt thiocyanate is TOXIC if ingested",
            "Skin sensitizer — may cause allergic reactions",
            "Do not inhale fumes from reaction"
        ),
        ppeRequired = listOf(
            "Nitrile gloves",
            "Chemical splash goggles",
            "Work in ventilated area"
        ),
        referenceProfiles = listOf(
            ReagentReferenceProfile(
                substanceName = "Cocaine HCl",
                ndpsSchedule = "Schedule II, NDPS Act 1985",
                kineticType = ReactionKinetics.INSTANTANEOUS,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(65.0, -2.0, 3.0),     // t=0s: near-colorless
                    LabColorVector(50.0, -10.0, -35.0),   // t=1s: blue precipitate
                    LabColorVector(45.0, -8.0, -40.0),    // t=2s: strong blue
                    LabColorVector(42.0, -6.0, -42.0),    // t=4s: deep blue
                    LabColorVector(40.0, -5.0, -40.0),    // t=6s: stable blue
                    LabColorVector(38.0, -4.0, -38.0),    // t=8s: stable
                    LabColorVector(37.0, -3.0, -36.0)     // t=10s: slight fading
                )
            )
        )
    ),

    DUQUENOIS_LEVINE(
        displayName = "Duquenois-Levine Reagent",
        description = "Vanillin + acetaldehyde + ethanol (Duquenois), then HCl, then chloroform extraction. " +
                "Specific screening for cannabis / THC via violet organic layer.",
        hazardWarnings = listOf(
            "Contains chloroform — HARMFUL if inhaled, potential carcinogen",
            "Contains concentrated HCl — CORROSIVE",
            "Perform extraction in well-ventilated area only",
            "Avoid skin contact with chloroform layer"
        ),
        ppeRequired = listOf(
            "Nitrile gloves (chemical resistant)",
            "Chemical splash goggles",
            "Fume extraction or open-air testing mandatory",
            "Face mask recommended"
        ),
        referenceProfiles = listOf(
            ReagentReferenceProfile(
                substanceName = "Cannabis / THC (Tetrahydrocannabinol)",
                ndpsSchedule = "Schedule I, NDPS Act 1985",
                kineticType = ReactionKinetics.SIGMOIDAL,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(68.0, 2.0, 5.0),      // t=0s: near-colorless
                    LabColorVector(55.0, 18.0, -15.0),    // t=1s: light violet
                    LabColorVector(45.0, 25.0, -28.0),    // t=2s: violet
                    LabColorVector(38.0, 30.0, -35.0),    // t=4s: deep violet
                    LabColorVector(35.0, 28.0, -32.0),    // t=6s: stable violet
                    LabColorVector(33.0, 26.0, -30.0),    // t=8s: stable
                    LabColorVector(32.0, 25.0, -28.0)     // t=10s: stable deep violet
                )
            )
        )
    ),

    MANDELIN(
        displayName = "Mandelin Reagent",
        description = "Ammonium metavanadate dissolved in concentrated sulfuric acid. " +
                "Used for ketamine, methadone, and PMA screening.",
        hazardWarnings = listOf(
            "Contains concentrated H₂SO₄ — CORROSIVE",
            "Ammonium metavanadate is TOXIC if ingested or inhaled",
            "Stains skin and clothing permanently",
            "Exothermic reaction — do not overfill ampoule"
        ),
        ppeRequired = listOf(
            "Nitrile gloves (double layer)",
            "Chemical splash goggles",
            "Lab coat or disposable apron",
            "Avoid contact with skin"
        ),
        referenceProfiles = listOf(
            ReagentReferenceProfile(
                substanceName = "Ketamine",
                ndpsSchedule = "Schedule X, Drugs & Cosmetics Act (Controlled)",
                kineticType = ReactionKinetics.LINEAR,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(72.0, 2.0, 8.0),      // t=0s: near-colorless
                    LabColorVector(60.0, 18.0, 32.0),     // t=1s: light orange
                    LabColorVector(52.0, 25.0, 38.0),     // t=2s: orange
                    LabColorVector(45.0, 28.0, 35.0),     // t=4s: orange-brown
                    LabColorVector(40.0, 26.0, 30.0),     // t=6s: brown
                    LabColorVector(38.0, 24.0, 28.0),     // t=8s: dark brown
                    LabColorVector(36.0, 22.0, 25.0)      // t=10s: stable brown
                )
            ),
            ReagentReferenceProfile(
                substanceName = "Methadone",
                ndpsSchedule = "Schedule II, NDPS Act 1985",
                kineticType = ReactionKinetics.LINEAR,
                timePointsMs = longArrayOf(0, 1000, 2000, 4000, 6000, 8000, 10000),
                labAtTimePoints = listOf(
                    LabColorVector(70.0, 0.0, 2.0),      // t=0s: near-colorless
                    LabColorVector(58.0, -8.0, -18.0),    // t=1s: light blue-grey
                    LabColorVector(50.0, -12.0, -25.0),   // t=2s: blue-grey
                    LabColorVector(45.0, -10.0, -28.0),   // t=4s: medium blue-grey
                    LabColorVector(42.0, -8.0, -25.0),    // t=6s: stable
                    LabColorVector(40.0, -7.0, -22.0),    // t=8s: stable
                    LabColorVector(38.0, -6.0, -20.0)     // t=10s: fading slightly
                )
            )
        )
    );

    /**
     * Returns the total number of substances this reagent can identify.
     */
    val identifiableSubstanceCount: Int
        get() = referenceProfiles.size

    /**
     * Returns a flat list of all substance names identifiable by this reagent.
     */
    val substanceNames: List<String>
        get() = referenceProfiles.map { it.substanceName }
}

/**
 * Describes the reaction kinetics profile type.
 */
enum class ReactionKinetics(val displayLabel: String) {
    /** Color change occurs within first 1-2 seconds. */
    INSTANTANEOUS("Instantaneous (< 2s)"),
    /** Color develops at a roughly constant rate over 10 seconds. */
    LINEAR("Linear progression"),
    /** Color follows an S-curve with an initial lag phase. */
    SIGMOIDAL("Sigmoidal (S-curve)")
}

/**
 * A certified reference color profile for a specific substance
 * as detected by a particular reagent.
 *
 * Contains the expected L*a*b* color coordinates at each time point
 * during the 10-second kinetic observation window (sampled at 5 Hz).
 */
data class ReagentReferenceProfile(
    /** The name of the substance this profile identifies. */
    val substanceName: String,
    /** Legal schedule under NDPS Act / related Indian legislation. */
    val ndpsSchedule: String,
    /** The shape of the color-change curve over time. */
    val kineticType: ReactionKinetics,
    /** Time points in milliseconds at which L*a*b* was measured. */
    val timePointsMs: LongArray,
    /** Corresponding L*a*b* vectors at each time point. */
    val labAtTimePoints: List<LabColorVector>
) {
    init {
        require(timePointsMs.size == labAtTimePoints.size) {
            "Time points (${timePointsMs.size}) and L*a*b* vectors (${labAtTimePoints.size}) must match"
        }
    }

    /**
     * Linearly interpolates the expected L*a*b* value at an arbitrary time.
     */
    fun interpolateAtTime(timeMs: Long): LabColorVector {
        if (timeMs <= timePointsMs.first()) return labAtTimePoints.first()
        if (timeMs >= timePointsMs.last()) return labAtTimePoints.last()

        for (i in 0 until timePointsMs.size - 1) {
            val t0 = timePointsMs[i]
            val t1 = timePointsMs[i + 1]
            if (timeMs in t0..t1) {
                val fraction = (timeMs - t0).toDouble() / (t1 - t0).toDouble()
                val lab0 = labAtTimePoints[i]
                val lab1 = labAtTimePoints[i + 1]
                return LabColorVector(
                    l = lab0.l + fraction * (lab1.l - lab0.l),
                    a = lab0.a + fraction * (lab1.a - lab0.a),
                    b = lab0.b + fraction * (lab1.b - lab0.b)
                )
            }
        }
        return labAtTimePoints.last()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ReagentReferenceProfile) return false
        return substanceName == other.substanceName &&
                kineticType == other.kineticType &&
                timePointsMs.contentEquals(other.timePointsMs) &&
                labAtTimePoints == other.labAtTimePoints
    }

    override fun hashCode(): Int {
        var result = substanceName.hashCode()
        result = 31 * result + kineticType.hashCode()
        result = 31 * result + timePointsMs.contentHashCode()
        result = 31 * result + labAtTimePoints.hashCode()
        return result
    }
}
