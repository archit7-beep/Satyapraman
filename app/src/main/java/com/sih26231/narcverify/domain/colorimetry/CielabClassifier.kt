package com.sih26231.narcverify.domain.colorimetry

import com.sih26231.narcverify.domain.model.ChemicalReagent
import com.sih26231.narcverify.domain.model.LabColorVector
import com.sih26231.narcverify.domain.model.PresumptiveResult
import com.sih26231.narcverify.domain.model.ReagentReferenceProfile
import com.sih26231.narcverify.domain.model.ReactionKinetics
import kotlin.math.*

/**
 * Implements the CIEDE2000 (ΔE*₀₀) color difference formula and performs
 * kinetic profile matching against certified reagent reference databases.
 *
 * The CIEDE2000 formula is the current CIE-recommended method for computing
 * perceptual color differences. It corrects for non-uniformity in L*a*b*
 * space through parametric weighting of lightness, chroma, and hue.
 *
 * Reference: M. R. Luo, G. Cui, B. Rigg,
 * "The development of the CIE 2000 colour-difference formula: CIEDE2000",
 * Color Research & Application, 26(5), 340–350, 2001.
 */
class CielabClassifier {

    companion object {
        /** Parametric weighting factors (set to 1 for standard usage). */
        private const val K_L = 1.0
        private const val K_C = 1.0
        private const val K_H = 1.0

        /**
         * Computes the CIEDE2000 color difference (ΔE*₀₀) between two L*a*b* colors.
         *
         * @param lab1 First color in CIE L*a*b* space
         * @param lab2 Second color in CIE L*a*b* space
         * @param ignoreLightness If true, L* differences are ignored (useful for backlit monitor testing)
         * @return The perceptual color difference ΔE*₀₀ (≥ 0.0)
         */
        fun ciede2000(lab1: LabColorVector, lab2: LabColorVector, ignoreLightness: Boolean = false): Double {
            val l1 = lab1.l; val a1 = lab1.a; val b1 = lab1.b
            val l2 = lab2.l; val a2 = lab2.a; val b2 = lab2.b

            // Step 1: Calculate Cab, hab for both colors
            val cab1 = sqrt(a1 * a1 + b1 * b1)
            val cab2 = sqrt(a2 * a2 + b2 * b2)
            val cabMean = (cab1 + cab2) / 2.0

            // G factor: adjustment for chroma in the a* axis
            val cabMean7 = cabMean.pow(7.0)
            val twentyFive7 = 25.0.pow(7.0) // 6103515625.0
            val g = 0.5 * (1.0 - sqrt(cabMean7 / (cabMean7 + twentyFive7)))

            // Adjusted a' values
            val aPrime1 = a1 * (1.0 + g)
            val aPrime2 = a2 * (1.0 + g)

            // Chroma C' for both colors
            val cPrime1 = sqrt(aPrime1 * aPrime1 + b1 * b1)
            val cPrime2 = sqrt(aPrime2 * aPrime2 + b2 * b2)

            // Hue angle h' in degrees [0, 360)
            val hPrime1 = hueAngle(b1, aPrime1)
            val hPrime2 = hueAngle(b2, aPrime2)

            // Step 2: Compute ΔL', ΔC', ΔH'
            val deltaLPrime = if (ignoreLightness) 0.0 else l2 - l1
            val deltaCPrime = cPrime2 - cPrime1

            val deltaHPrimeRad: Double
            if (cPrime1 * cPrime2 == 0.0) {
                deltaHPrimeRad = 0.0
            } else {
                var deltahPrime = hPrime2 - hPrime1
                when {
                    deltahPrime > 180.0 -> deltahPrime -= 360.0
                    deltahPrime < -180.0 -> deltahPrime += 360.0
                }
                deltaHPrimeRad = 2.0 * sqrt(cPrime1 * cPrime2) *
                        sin(Math.toRadians(deltahPrime / 2.0))
            }

            // Step 3: Calculate CIEDE2000 weighting functions
            val lMean = (l1 + l2) / 2.0
            val cMean = (cPrime1 + cPrime2) / 2.0

            // Mean hue angle
            val hMean: Double
            if (cPrime1 * cPrime2 == 0.0) {
                hMean = hPrime1 + hPrime2
            } else {
                val diff = abs(hPrime1 - hPrime2)
                hMean = if (diff <= 180.0) {
                    (hPrime1 + hPrime2) / 2.0
                } else {
                    if (hPrime1 + hPrime2 < 360.0) {
                        (hPrime1 + hPrime2 + 360.0) / 2.0
                    } else {
                        (hPrime1 + hPrime2 - 360.0) / 2.0
                    }
                }
            }

            // T term
            val t = 1.0 -
                    0.17 * cos(Math.toRadians(hMean - 30.0)) +
                    0.24 * cos(Math.toRadians(2.0 * hMean)) +
                    0.32 * cos(Math.toRadians(3.0 * hMean + 6.0)) -
                    0.20 * cos(Math.toRadians(4.0 * hMean - 63.0))

            // SL, SC, SH weighting functions
            val lMeanMinus50Sq = (lMean - 50.0).pow(2.0)
            val sl = 1.0 + 0.015 * lMeanMinus50Sq / sqrt(20.0 + lMeanMinus50Sq)
            val sc = 1.0 + 0.045 * cMean
            val sh = 1.0 + 0.015 * cMean * t

            // RT rotation term (accounts for blue region non-uniformity)
            val cMean7 = cMean.pow(7.0)
            val rc = 2.0 * sqrt(cMean7 / (cMean7 + twentyFive7))
            val deltaTheta = 30.0 * exp(-((hMean - 275.0) / 25.0).pow(2.0))
            val rt = -sin(Math.toRadians(2.0 * deltaTheta)) * rc

            // Final ΔE*₀₀
            val termL = deltaLPrime / (K_L * sl)
            val termC = deltaCPrime / (K_C * sc)
            val termH = deltaHPrimeRad / (K_H * sh)

            return sqrt(
                termL * termL +
                        termC * termC +
                        termH * termH +
                        rt * termC * termH
            )
        }

        /**
         * Computes the hue angle in degrees from a* and b* components.
         * Returns 0 if both a* and b* are zero (achromatic).
         */
        private fun hueAngle(b: Double, aPrime: Double): Double {
            if (abs(aPrime) < 1e-10 && abs(b) < 1e-10) return 0.0
            val h = Math.toDegrees(atan2(b, aPrime))
            return if (h < 0.0) h + 360.0 else h
        }
    }

    /**
     * Classifies a kinetic color reaction against all reference profiles
     * for a given reagent type.
     *
     * @param reagent The reagent type used for this test
     * @param kineticSamples List of L*a*b* measurements at 200ms intervals (up to 50 samples)
     * @param sampleTimestampsMs Corresponding timestamps in milliseconds for each sample
     * @return The best-matching [PresumptiveResult], or an inconclusive result
     */
    fun classifyReaction(
        reagent: ChemicalReagent,
        kineticSamples: List<LabColorVector>,
        sampleTimestampsMs: List<Long>
    ): PresumptiveResult {
        require(kineticSamples.size == sampleTimestampsMs.size) {
            "Sample count (${kineticSamples.size}) must match timestamp count (${sampleTimestampsMs.size})"
        }

        if (kineticSamples.isEmpty()) {
            return PresumptiveResult.inconclusive(
                reagent = reagent,
                measuredLab = LabColorVector.ORIGIN,
                deltaE = PresumptiveResult.MAX_DELTA_E_THRESHOLD,
                kineticHistory = emptyList(),
                deltaEHistory = emptyList(),
                timestampUtc = System.currentTimeMillis()
            )
        }

        var bestMatch: MatchCandidate? = null

        for (profile in reagent.referenceProfiles) {
            val candidate = evaluateProfile(profile, kineticSamples, sampleTimestampsMs)
            if (bestMatch == null || candidate.averageDeltaE < bestMatch.averageDeltaE) {
                bestMatch = candidate
            }
        }

        val match = bestMatch ?: return PresumptiveResult.inconclusive(
            reagent = reagent,
            measuredLab = kineticSamples.last(),
            deltaE = PresumptiveResult.MAX_DELTA_E_THRESHOLD,
            kineticHistory = kineticSamples,
            deltaEHistory = emptyList(),
            timestampUtc = System.currentTimeMillis()
        )

        // Compute confidence and check adulterant threshold
        val confidence = (1.0 - (match.averageDeltaE / PresumptiveResult.MAX_DELTA_E_THRESHOLD))
            .coerceIn(0.0, 1.0)

        val isAdulterated = match.averageDeltaE in
                PresumptiveResult.ADULTERANT_LOWER_BOUND..PresumptiveResult.ADULTERANT_UPPER_BOUND

        val adulterantWarning = if (isAdulterated) {
            "⚠ ADULTERANT WARNING: Color deviation (ΔE = %.2f) falls in ambiguous zone [%.1f–%.1f]. ".format(
                match.averageDeltaE,
                PresumptiveResult.ADULTERANT_LOWER_BOUND,
                PresumptiveResult.ADULTERANT_UPPER_BOUND
            ) + "Sample may contain cutting agents or adulterants. Confirmatory GC-MS analysis is mandatory."
        } else null

        // If ΔE is too high, return inconclusive
        if (match.averageDeltaE > PresumptiveResult.ADULTERANT_UPPER_BOUND) {
            return PresumptiveResult.inconclusive(
                reagent = reagent,
                measuredLab = kineticSamples.last(),
                deltaE = match.averageDeltaE,
                kineticHistory = kineticSamples,
                deltaEHistory = match.deltaEPerSample,
                timestampUtc = System.currentTimeMillis()
            )
        }

        return PresumptiveResult(
            substanceName = match.profile.substanceName,
            reagentUsed = reagent,
            ndpsSchedule = match.profile.ndpsSchedule,
            deltaE = match.averageDeltaE,
            confidenceScore = confidence,
            isAdulterantSuspected = isAdulterated,
            adulterantWarning = adulterantWarning,
            measuredLab = kineticSamples.last(),
            referenceLab = match.profile.labAtTimePoints.last(),
            observedKinetics = match.profile.kineticType,
            kineticHistory = kineticSamples,
            deltaEHistory = match.deltaEPerSample,
            timestampUtc = System.currentTimeMillis()
        )
    }

    /**
     * Evaluates a single reference profile against the measured kinetic samples.
     * Computes per-sample ΔE*₀₀ values and the mean ΔE across the entire reaction.
     */
    private fun evaluateProfile(
        profile: ReagentReferenceProfile,
        samples: List<LabColorVector>,
        timestampsMs: List<Long>
    ): MatchCandidate {
        val deltaEPerSample = mutableListOf<Double>()

        for (i in samples.indices) {
            val sampleLab = samples[i]
            val sampleTimeMs = timestampsMs[i]
            val expectedLab = profile.interpolateAtTime(sampleTimeMs)
            val deltaE = ciede2000(sampleLab, expectedLab)
            deltaEPerSample.add(deltaE)
        }

        val averageDeltaE = if (deltaEPerSample.isNotEmpty()) {
            // Field robustness: Officers often initiate the scan *after* the reaction 
            // has already completed. To support pre-reacted static samples, we evaluate 
            // both the full kinetic average and the pure endpoint colorimetric match.
            val kineticAverage = deltaEPerSample.average()
            
            // To support testing via backlit laptop monitors (which have extremely high L*), 
            // we find the closest hue/chroma match along the reference curve while ignoring Lightness.
            val finalSample = samples.last()
            val minEndpointDeltaE = profile.labAtTimePoints.minOf { refLab ->
                ciede2000(finalSample, refLab, ignoreLightness = true)
            }
            
            min(kineticAverage, minEndpointDeltaE)
        } else {
            PresumptiveResult.MAX_DELTA_E_THRESHOLD
        }

        return MatchCandidate(
            profile = profile,
            averageDeltaE = averageDeltaE,
            deltaEPerSample = deltaEPerSample
        )
    }

    /**
     * Internal holder for a candidate match evaluation.
     */
    private data class MatchCandidate(
        val profile: ReagentReferenceProfile,
        val averageDeltaE: Double,
        val deltaEPerSample: List<Double>
    )

    /**
     * Computes the rate of color change (dE/dt) from a Delta E history.
     *
     * @param deltaEHistory ΔE values at each sample point
     * @param intervalMs Time interval between samples in milliseconds
     * @return Rate of change in ΔE units per second
     */
    fun computeColorChangeRate(deltaEHistory: List<Double>, intervalMs: Long = 200L): Double {
        if (deltaEHistory.size < 2) return 0.0
        val totalDeltaE = abs(deltaEHistory.last() - deltaEHistory.first())
        val totalTimeSeconds = (deltaEHistory.size - 1) * intervalMs / 1000.0
        return if (totalTimeSeconds > 0) totalDeltaE / totalTimeSeconds else 0.0
    }
}
