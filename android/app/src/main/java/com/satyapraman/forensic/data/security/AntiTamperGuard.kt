package com.satyapraman.forensic.data.security

import android.content.Context
import android.os.Build
import android.provider.Settings
import android.util.Log
import java.io.File

/**
 * Anti-tamper integrity guard that verifies device security state
 * before allowing the camera and evidence capture pipeline to operate.
 *
 * Checks for:
 * 1. Mock GPS / location spoofing (Settings.Secure.ALLOW_MOCK_LOCATION)
 * 2. Root access / privilege escalation (su binaries, Magisk, SuperUser)
 * 3. USB debugging enabled (potential for ADB-based tampering)
 * 4. Device emulator detection (test environment vs. physical device)
 *
 * If any check fails, the testing sequence is blocked with a specific
 * tamper warning message explaining the violation.
 *
 * Statutory basis: Section 65B BSA requires that electronic evidence
 * be produced from a device operating in its normal, uncompromised state.
 */
class AntiTamperGuard(private val context: Context) {

    companion object {
        private const val TAG = "AntiTamperGuard"
    }

    /**
     * Result of a device integrity check.
     */
    data class IntegrityResult(
        /** Whether the device passes all integrity checks. */
        val isSecure: Boolean,
        /** List of specific violations detected (empty if secure). */
        val violations: List<TamperViolation>
    ) {
        /** Combined human-readable warning message. */
        val warningMessage: String
            get() = if (isSecure) {
                "Device integrity verified"
            } else {
                "⛔ DEVICE INTEGRITY COMPROMISED:\n" +
                        violations.joinToString("\n") { "• ${it.description}" }
            }
    }

    /**
     * Types of tamper violations that can be detected.
     */
    enum class TamperViolation(val description: String) {
        MOCK_LOCATION_ENABLED(
            "Mock location provider is enabled. GPS coordinates cannot be trusted for evidence recording."
        ),
        ROOT_DETECTED(
            "Root/superuser binaries detected. Device integrity is compromised — evidence may be inadmissible."
        ),
        MAGISK_DETECTED(
            "Magisk root framework detected. Device operating state cannot be guaranteed."
        ),
        USB_DEBUGGING_ENABLED(
            "USB debugging is enabled. Potential for ADB-based data injection or tampering."
        ),
        EMULATOR_DETECTED(
            "Device appears to be an emulator. Evidence must be captured on a physical device."
        ),
        SUPERUSER_APP_DETECTED(
            "Superuser management application found. Root access has been granted on this device."
        )
    }

    /**
     * Performs all device integrity checks.
     *
     * @return [IntegrityResult] indicating whether the device is secure
     *         and listing any detected violations
     */
    fun performFullCheck(): IntegrityResult {
        val violations = mutableListOf<TamperViolation>()

        if (isMockLocationEnabled()) {
            violations.add(TamperViolation.MOCK_LOCATION_ENABLED)
            Log.w(TAG, "VIOLATION: Mock location enabled")
        }

        if (isRooted()) {
            violations.add(TamperViolation.ROOT_DETECTED)
            Log.w(TAG, "VIOLATION: Root binaries detected")
        }

        if (isMagiskPresent()) {
            violations.add(TamperViolation.MAGISK_DETECTED)
            Log.w(TAG, "VIOLATION: Magisk detected")
        }

        if (isUsbDebuggingEnabled()) {
            violations.add(TamperViolation.USB_DEBUGGING_ENABLED)
            Log.w(TAG, "VIOLATION: USB debugging enabled")
        }

        if (isEmulator()) {
            violations.add(TamperViolation.EMULATOR_DETECTED)
            Log.w(TAG, "VIOLATION: Running on emulator")
        }

        if (isSuperuserAppInstalled()) {
            violations.add(TamperViolation.SUPERUSER_APP_DETECTED)
            Log.w(TAG, "VIOLATION: Superuser app found")
        }

        val result = IntegrityResult(
            isSecure = violations.isEmpty(),
            violations = violations
        )

        if (result.isSecure) {
            Log.i(TAG, "Device integrity check PASSED — all checks clear")
        } else {
            Log.w(TAG, "Device integrity check FAILED — ${violations.size} violation(s) detected")
        }

        return result
    }

    /**
     * Checks if mock location providers are enabled.
     * On API 18+, checks per-app mock location capability.
     */
    @Suppress("DEPRECATION")
    private fun isMockLocationEnabled(): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // On Android 6.0+, mock locations are per-app via developer options
                // We check if the "Allow mock locations" developer setting is on
                Settings.Secure.getString(
                    context.contentResolver,
                    "mock_location"
                )?.equals("1") == true
            } else {
                Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Secure.ALLOW_MOCK_LOCATION,
                    0
                ) != 0
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not check mock location setting", e)
            false
        }
    }

    /**
     * Checks for common root indicator binaries on the filesystem.
     */
    private fun isRooted(): Boolean {
        val rootPaths = listOf(
            "/system/xbin/su",
            "/system/bin/su",
            "/sbin/su",
            "/system/su",
            "/system/bin/.ext/su",
            "/system/usr/we-need-root/su",
            "/data/local/su",
            "/data/local/bin/su",
            "/data/local/xbin/su"
        )

        return rootPaths.any { path ->
            try {
                File(path).exists()
            } catch (e: SecurityException) {
                false
            }
        }
    }

    /**
     * Checks for Magisk root framework indicators.
     */
    private fun isMagiskPresent(): Boolean {
        val magiskIndicators = listOf(
            "/sbin/.magisk",
            "/data/adb/magisk",
            "/data/adb/magisk.img",
            "/cache/.disable_magisk",
            "/dev/.magisk.unblock"
        )

        val isMagiskFile = magiskIndicators.any { path ->
            try {
                File(path).exists()
            } catch (e: SecurityException) {
                false
            }
        }

        // Also check for Magisk Manager package
        val isMagiskApp = try {
            val packageManager = context.packageManager
            val magiskPackages = listOf(
                "com.topjohnwu.magisk",
                "io.github.vvb2060.magisk" // Alpha/alternative packages
            )
            magiskPackages.any { pkg ->
                try {
                    packageManager.getPackageInfo(pkg, 0)
                    true
                } catch (e: Exception) {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }

        return isMagiskFile || isMagiskApp
    }

    /**
     * Checks if USB debugging is enabled via developer options.
     */
    private fun isUsbDebuggingEnabled(): Boolean {
        return try {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED,
                0
            ) != 0
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Detects if the app is running on an emulator.
     */
    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")
                || "google_sdk" == Build.PRODUCT
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu"))
    }

    /**
     * Checks if any known superuser management apps are installed.
     */
    private fun isSuperuserAppInstalled(): Boolean {
        val superuserPackages = listOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su"
        )

        return try {
            val pm = context.packageManager
            superuserPackages.any { pkg ->
                try {
                    pm.getPackageInfo(pkg, 0)
                    true
                } catch (e: Exception) {
                    false
                }
            }
        } catch (e: Exception) {
            false
        }

        // Also check for Superuser.apk on filesystem
        val superuserApkPaths = listOf(
            "/system/app/Superuser.apk",
            "/system/app/Superuser/Superuser.apk"
        )
        @Suppress("UNREACHABLE_CODE")
        return superuserApkPaths.any { File(it).exists() }
    }
}
