package com.satyapraman.forensic.presentation.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.graphics.Color

class SatyapramanColors(
    darkNavy: Color,
    deepCharcoal: Color,
    cardSurface: Color,
    cardSurfaceElevated: Color,
    inputFieldBg: Color,
    electricBlue: Color,
    cyanAccent: Color,
    emeraldGreen: Color,
    amberWarning: Color,
    redAlert: Color,
    redAlertBg: Color,
    adulterantOrange: Color,
    adulterantBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    textTertiary: Color,
    textOnAccent: Color,
    borderSubtle: Color,
    borderAccent: Color,
    dividerDark: Color,
    reticleGreen: Color,
    reticleWarning: Color,
    isLight: Boolean
) {
    var DarkNavy by mutableStateOf(darkNavy, structuralEqualityPolicy())
        internal set
    var DeepCharcoal by mutableStateOf(deepCharcoal, structuralEqualityPolicy())
        internal set
    var CardSurface by mutableStateOf(cardSurface, structuralEqualityPolicy())
        internal set
    var CardSurfaceElevated by mutableStateOf(cardSurfaceElevated, structuralEqualityPolicy())
        internal set
    var InputFieldBg by mutableStateOf(inputFieldBg, structuralEqualityPolicy())
        internal set
    var ElectricBlue by mutableStateOf(electricBlue, structuralEqualityPolicy())
        internal set
    var CyanAccent by mutableStateOf(cyanAccent, structuralEqualityPolicy())
        internal set
    var EmeraldGreen by mutableStateOf(emeraldGreen, structuralEqualityPolicy())
        internal set
    var AmberWarning by mutableStateOf(amberWarning, structuralEqualityPolicy())
        internal set
    val SignalAmber: Color
        get() = AmberWarning
    var RedAlert by mutableStateOf(redAlert, structuralEqualityPolicy())
        internal set
    var RedAlertBg by mutableStateOf(redAlertBg, structuralEqualityPolicy())
        internal set
    var AdulterantOrange by mutableStateOf(adulterantOrange, structuralEqualityPolicy())
        internal set
    var AdulterantBg by mutableStateOf(adulterantBg, structuralEqualityPolicy())
        internal set
    var TextPrimary by mutableStateOf(textPrimary, structuralEqualityPolicy())
        internal set
    var TextSecondary by mutableStateOf(textSecondary, structuralEqualityPolicy())
        internal set
    var TextTertiary by mutableStateOf(textTertiary, structuralEqualityPolicy())
        internal set
    var TextOnAccent by mutableStateOf(textOnAccent, structuralEqualityPolicy())
        internal set
    var BorderSubtle by mutableStateOf(borderSubtle, structuralEqualityPolicy())
        internal set
    var BorderAccent by mutableStateOf(borderAccent, structuralEqualityPolicy())
        internal set
    var DividerDark by mutableStateOf(dividerDark, structuralEqualityPolicy())
        internal set
    var ReticleGreen by mutableStateOf(reticleGreen, structuralEqualityPolicy())
        internal set
    var ReticleWarning by mutableStateOf(reticleWarning, structuralEqualityPolicy())
        internal set
    var isLight by mutableStateOf(isLight, structuralEqualityPolicy())
        internal set

    // Fixed utility colors
    val ConfidenceHigh = emeraldGreen
    val ConfidenceModerate = amberWarning
    val ConfidenceLow = redAlert

    fun updateColorsFrom(other: SatyapramanColors) {
        DarkNavy = other.DarkNavy
        DeepCharcoal = other.DeepCharcoal
        CardSurface = other.CardSurface
        CardSurfaceElevated = other.CardSurfaceElevated
        InputFieldBg = other.InputFieldBg
        ElectricBlue = other.ElectricBlue
        CyanAccent = other.CyanAccent
        EmeraldGreen = other.EmeraldGreen
        AmberWarning = other.AmberWarning
        RedAlert = other.RedAlert
        RedAlertBg = other.RedAlertBg
        AdulterantOrange = other.AdulterantOrange
        AdulterantBg = other.AdulterantBg
        TextPrimary = other.TextPrimary
        TextSecondary = other.TextSecondary
        TextTertiary = other.TextTertiary
        TextOnAccent = other.TextOnAccent
        BorderSubtle = other.BorderSubtle
        BorderAccent = other.BorderAccent
        DividerDark = other.DividerDark
        ReticleGreen = other.ReticleGreen
        ReticleWarning = other.ReticleWarning
        isLight = other.isLight
    }
}

fun satyapramanDarkColors(): SatyapramanColors = SatyapramanColors(
    darkNavy = Color(0xFF0F172A),
    deepCharcoal = Color(0xFF0F172A),
    cardSurface = Color(0xFF1E293B),
    cardSurfaceElevated = Color(0xFF1E293B),
    inputFieldBg = Color(0xFF0F172A),
    electricBlue = Color(0xFFF59E0B), // Signal Amber
    cyanAccent = Color(0xFF10B981), // Terminal Mint
    emeraldGreen = Color(0xFF10B981),
    amberWarning = Color(0xFFF59E0B),
    redAlert = Color(0xFFEF4444),
    redAlertBg = Color(0xFF2D1216),
    adulterantOrange = Color(0xFFEF4444),
    adulterantBg = Color(0xFF2D1216),
    textPrimary = Color(0xFFF8FAFC), // Chalk White
    textSecondary = Color(0xFF94A3B8), // Slate Zinc
    textTertiary = Color(0xFF64748B),
    textOnAccent = Color(0xFF0F172A),
    borderSubtle = Color(0xFF334155),
    borderAccent = Color(0xFF334155),
    dividerDark = Color(0xFF334155),
    reticleGreen = Color(0xFF10B981),
    reticleWarning = Color(0xFFF59E0B),
    isLight = false
)

fun satyapramanLightColors(): SatyapramanColors = SatyapramanColors(
    darkNavy = Color(0xFFF8FAFC), // Clean Concrete
    deepCharcoal = Color(0xFFF8FAFC),
    cardSurface = Color(0xFFFFFFFF), // Pure White
    cardSurfaceElevated = Color(0xFFFFFFFF),
    inputFieldBg = Color(0xFFF8FAFC),
    electricBlue = Color(0xFFD97706), // Deep Ochre / Amber
    cyanAccent = Color(0xFF059669), // Dark Forest Green
    emeraldGreen = Color(0xFF059669),
    amberWarning = Color(0xFFD97706),
    redAlert = Color(0xFFDC2626),
    redAlertBg = Color(0xFFFEE2E2),
    adulterantOrange = Color(0xFFDC2626),
    adulterantBg = Color(0xFFFEE2E2),
    textPrimary = Color(0xFF0F172A), // Deep Charcoal
    textSecondary = Color(0xFF475569), // Muted Slate
    textTertiary = Color(0xFF64748B),
    textOnAccent = Color(0xFFFFFFFF),
    borderSubtle = Color(0xFFCBD5E1), // Heavy Boundary
    borderAccent = Color(0xFFCBD5E1),
    dividerDark = Color(0xFFCBD5E1),
    reticleGreen = Color(0xFF059669),
    reticleWarning = Color(0xFFD97706),
    isLight = true
)
