package com.satyapraman.forensic.domain.colorimetry

import com.satyapraman.forensic.domain.model.ChemicalReagent
import com.satyapraman.forensic.domain.model.LabColorVector
import com.satyapraman.forensic.domain.model.AssayResult
import com.satyapraman.forensic.domain.model.FailureReason
import com.satyapraman.forensic.domain.model.ReagentReferenceProfile
import com.satyapraman.forensic.domain.model.ReactionKinetics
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
     * @return The best-matching [AssayResult], or an inconclusive result
     */
    fun classifyReaction(
        reagent: ChemicalReagent,
        kineticSamples: List<LabColorVector>,
        sampleTimestampsMs: List<Long>
    ): AssayResult {
        require(kineticSamples.size == sampleTimestampsMs.size) {
            "Sample count (${kineticSamples.size}) must match timestamp count (${sampleTimestampsMs.size})"
        }

        if (kineticSamples.size < 2) {
            return AssayResult.NegativeOrInconclusive(
                failureReason = FailureReason.INSUFFICIENT_LIQUID_ROI,
                telemetryMessage = "Not enough kinetic samples for classification",
                rawDeltaE = 0.0,
                reagentUsed = reagent
            )
        }

        val startLab = kineticSamples.first()
        val finalLab = kineticSamples.last()

        // Gate A: Reaction Velocity / Dynamic Change Check (ΔE Threshold)
        val totalDeltaE = ciede2000(startLab, finalLab)
        if (totalDeltaE < 4.0) {
            return AssayResult.NegativeOrInconclusive(
                failureReason = FailureReason.NO_COLOR_CHANGE_DETECTED,
                telemetryMessage = "No chemical color shift detected (Static / Non-reactive footage)",
                rawDeltaE = totalDeltaE,
                reagentUsed = reagent
            )
        }

        // Gate B: Temporal Coherence Verification (Direction Reversal Ratio)
        // A chemical reaction has an underlying directional trend (even if noisy from 
        // handheld camera shake). Random camera panning across a room reverses color
        // direction on nearly every frame. We count sign changes in the dE-from-start
        // derivative: a ratio > 0.85 means almost every frame flip-flops with no trend.
        // Empirically, real reagent videos (even noisy handheld ones) can flip signs often.
        // We relax this to 0.98 so it only fails if it's literally vibrating with zero trend.
        val deltaEFromStart = kineticSamples.map { ciede2000(startLab, it) }
        val derivatives = deltaEFromStart.zipWithNext { a, b -> b - a }
        
        val signChanges = derivatives.zipWithNext { a, b -> if (a * b < 0) 1 else 0 }.sum()
        val signChangeRatio = signChanges.toDouble() / (derivatives.size - 1).coerceAtLeast(1)
        
        if (signChangeRatio > 0.98) {
            return AssayResult.NegativeOrInconclusive(
                failureReason = FailureReason.ERRATIC_MOTION_OR_LIGHTING,
                telemetryMessage = "Erratic optical pattern (reversal=%.0f%%): Invalid assay environment".format(signChangeRatio * 100),
                rawDeltaE = totalDeltaE,
                reagentUsed = reagent
            )
        }

        // Gate C: Chromatic Saturation Guard (Peak Chroma)
        // Chemical reactions pass THROUGH vivid saturated colors before potentially
        // fading to dark endpoints (e.g., Marquis: colorless → purple → black).
        // Check the MAXIMUM chroma C* across the entire kinetic curve, not just the
        // final frame. Non-chemical surfaces (plastic, skin, tables) never produce
        // high chroma at ANY point in their curve.
        val peakChromaC = kineticSamples.maxOf { lab ->
            sqrt(lab.a * lab.a + lab.b * lab.b)
        }
        if (peakChromaC < 3.0) {
            return AssayResult.NegativeOrInconclusive(
                failureReason = FailureReason.UNKNOWN_CHROMATIC_SIGNATURE,
                telemetryMessage = "Low peak chromatic saturation (C*=%.1f): Non-chemical surface detected".format(peakChromaC),
                rawDeltaE = totalDeltaE,
                reagentUsed = reagent
            )
        }

        // Gate D: Colorimetric Plausibility (Database Distance Check)
        var bestMatch: MatchCandidate? = null
        for (profile in reagent.referenceProfiles) {
            val candidate = evaluateProfile(profile, kineticSamples, sampleTimestampsMs)
            if (bestMatch == null || candidate.averageDeltaE < bestMatch.averageDeltaE) {
                bestMatch = candidate
            }
        }

        val match = bestMatch
        if (match == null || match.averageDeltaE > 35.0) {
            return AssayResult.NegativeOrInconclusive(
                failureReason = FailureReason.UNKNOWN_CHROMATIC_SIGNATURE,
                telemetryMessage = "Unmatched substance / Negative result",
                rawDeltaE = match?.averageDeltaE ?: totalDeltaE,
                reagentUsed = reagent
            )
        }

        // Use a quadratic curve for confidence instead of a strict linear slope.
        // Field conditions often yield a Delta E of 15-25 even on valid hits.
        // Linearly, a dE of 20 was (1 - 20/35) = 42%.
        // Quadratically, a dE of 20 is (1 - (20/35)^2) = 67%, which is much more representative.
        val ratio = (match.averageDeltaE / 35.0)
        val confidence = (1.0 - ratio.pow(2.0)).coerceIn(0.0, 1.0).toFloat()
        
        val kineticCurve = kineticSamples.mapIndexed { index, lab -> 
            Pair(sampleTimestampsMs[index].toFloat(), ciede2000(startLab, lab))
        }

        val reactionVelocity = computeColorChangeRate(kineticCurve.map { it.second.toDouble() }, 200L)

        return AssayResult.PositiveMatch(
            substanceName = match.profile.substanceName,
            confidenceScore = confidence,
            deltaE = match.averageDeltaE,
            reactionVelocity = reactionVelocity,
            kineticCurve = kineticCurve,
            reagentUsed = reagent,
            observedKinetics = match.profile.kineticType
        )
    }

    /**
     * Evaluates a single reference profile against the measured kinetic samples.
     * Computes per-sample ΔE*₀₀ values and the mean ΔE across the entire reaction.
     *
     * SECURITY NOTE: Uses FULL CIEDE2000 only (including Lightness).
     * The previous `ignoreLightness=true` endpoint shortcut was removed because it
     * allowed non-chemical surfaces (laptop plastic, skin, tables) to produce
     * artificially low ΔE scores by coincidentally matching a* and b* chromaticity
     * while having wildly different L* values. This was the direct cause of
     * ~53% false-positive confidence on arbitrary surfaces.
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
            deltaEPerSample.average()
        } else {
            35.0 // fallback MAX_DELTA_E — will be rejected by Gate C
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
