package com.satyapraman.forensic.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import org.json.JSONObject
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.Signature
import java.security.spec.ECGenParameterSpec

/**
 * Manages hardware-backed cryptographic key generation and evidence signing
 * using the Android Keystore (StrongBox Keymaster when available).
 *
 * Generates an ECDSA P-256 keypair that:
 * - Never leaves the hardware security module
 * - Cannot be exported or extracted even with root access
 * - Is bound to the physical device
 *
 * Used to create tamper-evident digital signatures for seizure evidence bundles,
 * ensuring chain-of-custody integrity for Section 65B BSA compliance.
 */
class HardwareKeystoreManager {

    companion object {
        private const val TAG = "HardwareKeystoreMgr"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "narcverify_evidence_signing_key"
        private const val SIGNATURE_ALGORITHM = "SHA256withECDSA"
    }

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    }

    /**
     * Ensures the ECDSA P-256 signing keypair exists in the Android Keystore.
     * If not, generates a new keypair with StrongBox backing (if available).
     *
     * @return true if the key is ready for signing operations
     */
    fun ensureKeyExists(): Boolean {
        return try {
            if (keyStore.containsAlias(KEY_ALIAS)) {
                Log.i(TAG, "Evidence signing key already exists in Keystore")
                true
            } else {
                generateSigningKey()
                Log.i(TAG, "Generated new ECDSA P-256 evidence signing key")
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize signing key", e)
            false
        }
    }

    /**
     * Generates the ECDSA P-256 keypair inside the Android Keystore.
     * Attempts StrongBox hardware backing first, falls back to TEE.
     */
    private fun generateSigningKey() {
        val keyGenSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setUserAuthenticationRequired(false) // Allow offline signing without biometric per-use
            .setIsStrongBoxBacked(true) // Request StrongBox hardware module
            .build()

        try {
            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_EC,
                ANDROID_KEYSTORE
            )
            keyPairGenerator.initialize(keyGenSpec)
            keyPairGenerator.generateKeyPair()
            Log.i(TAG, "Key generated with StrongBox backing")
        } catch (e: Exception) {
            // StrongBox not available — retry without it (TEE-backed instead)
            Log.w(TAG, "StrongBox not available, falling back to TEE-backed key", e)
            val fallbackSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
            )
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setUserAuthenticationRequired(false)
                .build()

            val keyPairGenerator = KeyPairGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_EC,
                ANDROID_KEYSTORE
            )
            keyPairGenerator.initialize(fallbackSpec)
            keyPairGenerator.generateKeyPair()
            Log.i(TAG, "Key generated with TEE backing (StrongBox unavailable)")
        }
    }

    /**
     * Cryptographically signs an evidence payload for tamper-evident sealing.
     *
     * The signing process:
     * 1. Computes SHA-256 of the raw image bytes
     * 2. Constructs a canonical JSON metadata string
     * 3. Combines hash + metadata into a signing payload
     * 4. Signs with the hardware-protected ECDSA private key
     *
     * @param rawImageBytes The raw captured image JPEG bytes
     * @param metadata Evidence metadata (timestamp, GPS, officer ID, etc.)
     * @return Base64-encoded ECDSA signature string
     * @throws SecurityException if the signing key is unavailable
     */
    fun signEvidencePayload(
        rawImageBytes: ByteArray,
        metadata: Map<String, Any?>
    ): String {
        // Step 1: SHA-256 hash of raw image
        val imageDigest = MessageDigest.getInstance("SHA-256")
        val imageHash = imageDigest.digest(rawImageBytes)
        val imageHashHex = imageHash.joinToString("") { "%02x".format(it) }

        // Step 2: Canonical JSON metadata (sorted keys for deterministic output)
        val canonicalJson = JSONObject().apply {
            put("image_sha256", imageHashHex)
            // Sort metadata keys for canonical representation
            metadata.toSortedMap().forEach { (key, value) ->
                put(key, value ?: JSONObject.NULL)
            }
        }.toString()

        // Step 3: Compute SHA-256 of the combined payload
        val payloadDigest = MessageDigest.getInstance("SHA-256")
        payloadDigest.update(canonicalJson.toByteArray(Charsets.UTF_8))
        val payloadHash = payloadDigest.digest()

        // Step 4: Sign with ECDSA private key from Keystore
        val privateKeyEntry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
            ?: throw SecurityException("Evidence signing key not found in Keystore. Call ensureKeyExists() first.")

        val signature = Signature.getInstance(SIGNATURE_ALGORITHM)
        signature.initSign(privateKeyEntry.privateKey)
        signature.update(payloadHash)
        val signatureBytes = signature.sign()

        Log.d(TAG, "Evidence payload signed: imageHash=${imageHashHex.take(16)}..., " +
                "metadataKeys=${metadata.keys}")

        return Base64.encodeToString(signatureBytes, Base64.NO_WRAP)
    }

    /**
     * Verifies an evidence signature against the stored public key.
     *
     * @param payloadHash The SHA-256 hash of the original signing payload
     * @param signatureBase64 The Base64-encoded signature to verify
     * @return true if the signature is valid and untampered
     */
    fun verifySignature(payloadHash: ByteArray, signatureBase64: String): Boolean {
        return try {
            val privateKeyEntry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
                ?: return false

            val publicKey = privateKeyEntry.certificate.publicKey
            val signature = Signature.getInstance(SIGNATURE_ALGORITHM)
            signature.initVerify(publicKey)
            signature.update(payloadHash)

            val signatureBytes = Base64.decode(signatureBase64, Base64.NO_WRAP)
            signature.verify(signatureBytes)
        } catch (e: Exception) {
            Log.e(TAG, "Signature verification failed", e)
            false
        }
    }

    /**
     * Returns the hex-encoded public key for embedding in certificates and QR codes.
     */
    fun getPublicKeyHex(): String {
        val privateKeyEntry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
            ?: throw SecurityException("Signing key not found")

        val publicKeyBytes = privateKeyEntry.certificate.publicKey.encoded
        return publicKeyBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Computes the SHA-256 hash of raw bytes and returns the hex string.
     */
    fun computeSha256Hex(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(data)
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}
