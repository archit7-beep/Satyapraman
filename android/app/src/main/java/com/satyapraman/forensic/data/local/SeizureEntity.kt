package com.satyapraman.forensic.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Room entity representing a complete drug test seizure record.
 * Persisted in the SQLCipher-encrypted local database.
 *
 * Maps to the combined seizure_events + chemical_tests schema
 * as defined in the SatyaPraman forensic specification.
 *
 * Each record is a self-contained, cryptographically signed evidence bundle
 * admissible under Section 65B BSA (Bharatiya Sakshya Adhiniyam, 2023).
 */
@Entity(
    tableName = "seizure_records",
    indices = [
        Index(value = ["caseDiaryRef"]),
        Index(value = ["officerBadgeId"]),
        Index(value = ["createdAtUtc"])
    ]
)
data class SeizureEntity(
    /** Unique seizure record identifier (UUID v4). */
    @PrimaryKey
    val seizureId: String = UUID.randomUUID().toString(),

    // ── Officer Information ──────────────────────────────────────
    /** Officer's badge ID who conducted the test. */
    val officerBadgeId: String,
    /** Officer's full name. */
    val officerFullName: String,
    /** Station code of the officer's posting. */
    val stationCode: String,

    // ── Case Reference ──────────────────────────────────────────
    /** NDPS case diary reference number (e.g., "CR/NDPS/2026/00451"). */
    val caseDiaryRef: String,

    // ── GNSS Location ──────────────────────────────────────────
    /** GPS latitude at the time of seizure (WGS84). */
    val gnssLatitude: Double,
    /** GPS longitude at the time of seizure (WGS84). */
    val gnssLongitude: Double,
    /** GPS altitude in meters above sea level (nullable if unavailable). */
    val gnssAltitude: Double?,
    /** GPS horizontal accuracy in meters. */
    val gnssAccuracy: Float,

    // ── Timestamp ──────────────────────────────────────────────
    /** UTC timestamp from network/NTP source (ISO-8601 stored as epoch millis). */
    val networkTimestampUtc: Long,
    /** Device-local timestamp as fallback. */
    val deviceTimestampLocal: Long = System.currentTimeMillis(),

    // ── Environmental Conditions ──────────────────────────────
    /** Ambient light level in lux at the time of capture. */
    val ambientLux: Float?,

    // ── Device Information ────────────────────────────────────
    /** SHA-256 hash of the device IMEI (not stored in plaintext). */
    val deviceImeiHash: String,
    /** Device model string for evidence records. */
    val deviceModel: String = android.os.Build.MODEL,

    // ── Chemical Test Data ────────────────────────────────────
    /** Reagent type used (Marquis, Scott, Duquenois-Levine, Mandelin). */
    val reagentType: String,

    /** SHA-256 hash of the raw captured image bytes. */
    val rawImageSha256: String,

    /** File path to the raw image stored on device (internal storage). */
    val rawImagePath: String,

    // ── CIE L*a*b* Colorimetry Results ───────────────────────
    /** Final measured L* (Lightness). */
    val cielabL: Float,
    /** Final measured a* (Green-Red axis). */
    val cielabA: Float,
    /** Final measured b* (Blue-Yellow axis). */
    val cielabB: Float,
    /** CIEDE2000 ΔE distance to the best-matching reference profile. */
    val deltaEReference: Float,

    // ── Presumptive Result ───────────────────────────────────
    /** Identified substance name (e.g., "Morphine / Heroin"). */
    val presumptiveResult: String,
    /** Confidence score from 0.0 to 1.0. */
    val confidenceScore: Float,
    /** Comma-separated adulterant warning flags (nullable). */
    val adulterantFlags: String?,

    // ── Kinetic Data ─────────────────────────────────────────
    /** JSON-serialized kinetic L*a*b* history (list of [L, a, b] arrays). */
    val kineticHistoryJson: String,
    /** JSON-serialized ΔE history (list of doubles). */
    val deltaEHistoryJson: String,

    // ── Cryptographic Evidence Seal ──────────────────────────
    /** Base64-encoded ECDSA P-256 digital signature of the evidence payload. */
    val ecdsaSignature: String,
    /** Hex-encoded public key used for signature verification. */
    val publicKeyHex: String,

    // ── Record Metadata ──────────────────────────────────────
    /** Timestamp when this record was created (epoch millis). */
    val createdAtUtc: Long = System.currentTimeMillis(),
    /** Whether the PDF dossier has been exported. */
    val isPdfExported: Boolean = false,
    /** File path to the exported PDF (nullable until export). */
    val pdfExportPath: String? = null,

    // ── Evidentiary Engine Provenance (Section 63(4)(c) BSA) ────────────────
    /**
     * Full audit trail describing the analysis engine used for this record.
     * Examples:
     *   "Engine: REMOTE_API_INSPECTION | Image-SHA256: ... | Endpoint: ..."
     *   "Engine: ON_DEVICE_OPENCV_SYSTEM (CIEDE2000 Local Engine) | Reason: ..."
     *   "Engine: ON_DEVICE_KINETIC_SUBSAMPLING (Temporal Slope dE/dt)"
     */
    val analysisEngineAudit: String = "Engine: ON_DEVICE_OPENCV_SYSTEM (CIEDE2000 Local Engine)"
)
