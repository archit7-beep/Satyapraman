# SatyaPraman ProGuard Rules
# ────────────────────────────────────

# Room entities must not be obfuscated
-keep class com.satyapraman.forensic.data.local.** { *; }

# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class net.sqlcipher.database.* { *; }

# ZXing QR
-keep class com.google.zxing.** { *; }

# OpenCV
-keep class org.opencv.** { *; }

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Compose
-dontwarn androidx.compose.**
