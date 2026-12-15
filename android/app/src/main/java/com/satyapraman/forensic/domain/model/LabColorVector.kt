package com.satyapraman.forensic.domain.model

import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Represents a color coordinate in the CIE 1976 L*a*b* color space.
 *
 * L* = Lightness (0 = black, 100 = white)
 * a* = Green–Red axis (negative = green, positive = red)
 * b* = Blue–Yellow axis (negative = blue, positive = yellow)
 *
 * Used for perceptual color difference computation (CIEDE2000) in the
 * colorimetric analysis pipeline for reagent reaction matching.
 */
data class LabColorVector(
    val l: Double,
    val a: Double,
    val b: Double
) {
    /**
     * Chroma (C*ab): the colorfulness, computed as the Euclidean distance
     * from the neutral axis in the a*b* plane.
     */
    val chroma: Double
        get() = sqrt(a * a + b * b)

    /**
     * Hue angle (h_ab) in degrees [0, 360).
     * Represents the angular position of the color in the a*b* plane.
     */
    val hueAngleDegrees: Double
        get() {
            val radians = atan2(b, a)
            val degrees = Math.toDegrees(radians)
            return if (degrees < 0.0) degrees + 360.0 else degrees
        }

    /**
     * Returns a human-readable string of the L*a*b* values rounded to 2 decimals.
     */
    fun toFormattedString(): String =
        "L*=%.2f, a*=%.2f, b*=%.2f".format(l, a, b)

    companion object {
        /** The zero/origin vector in L*a*b* space (pure black). */
        val ORIGIN = LabColorVector(0.0, 0.0, 0.0)

        /**
         * Converts sRGB (0–255) to CIE L*a*b* using the D65 standard illuminant.
         *
         * Pipeline: sRGB → Linear RGB → XYZ (D65) → L*a*b*
         */
        fun fromSrgb(r: Int, g: Int, b: Int): LabColorVector {
            // Step 1: sRGB to linear RGB
            fun linearize(channel: Int): Double {
                val normalized = channel / 255.0
                return if (normalized <= 0.04045) {
                    normalized / 12.92
                } else {
                    Math.pow((normalized + 0.055) / 1.055, 2.4)
                }
            }

            val rLin = linearize(r)
            val gLin = linearize(g)
            val bLin = linearize(b)

            // Step 2: Linear RGB to XYZ (sRGB D65 matrix)
            val x = 0.4124564 * rLin + 0.3575761 * gLin + 0.1804375 * bLin
            val y = 0.2126729 * rLin + 0.7151522 * gLin + 0.0721750 * bLin
            val z = 0.0193339 * rLin + 0.1191920 * gLin + 0.9503041 * bLin

            // Step 3: XYZ to L*a*b* (D65 white point: Xn=0.95047, Yn=1.0, Zn=1.08883)
            val xn = 0.95047
            val yn = 1.00000
            val zn = 1.08883

            fun labTransform(t: Double): Double {
                val delta = 6.0 / 29.0
                return if (t > delta * delta * delta) {
                    Math.cbrt(t)
                } else {
                    t / (3.0 * delta * delta) + 4.0 / 29.0
                }
            }

            val fx = labTransform(x / xn)
            val fy = labTransform(y / yn)
            val fz = labTransform(z / zn)

            val lStar = 116.0 * fy - 16.0
            val aStar = 500.0 * (fx - fy)
            val bStar = 200.0 * (fy - fz)

            return LabColorVector(lStar, aStar, bStar)
        }
    }
}
