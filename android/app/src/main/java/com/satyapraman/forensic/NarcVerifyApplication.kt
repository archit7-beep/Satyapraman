package com.satyapraman.forensic

import android.app.Application
import android.util.Log
import net.sqlcipher.database.SQLiteDatabase

/**
 * NarcVerify Application class.
 *
 * Initializes OpenCV and the SQLCipher-encrypted Room database on first boot.
 * All processing is strictly on-device with zero network dependencies.
 */
class NarcVerifyApplication : Application() {

    companion object {
        private const val TAG = "NarcVerifyApp"

        @Volatile
        var isOpenCvInitialized: Boolean = false
            private set
    }

    override fun onCreate() {
        super.onCreate()
        initializeSqlCipher()
        initializeOpenCv()
    }

    private fun initializeSqlCipher() {
        try {
            SQLiteDatabase.loadLibs(this)
            Log.i(TAG, "SQLCipher native libraries loaded")
        } catch (e: Throwable) {
            Log.e(TAG, "Failed to load SQLCipher libraries", e)
        }
    }

    /**
     * Loads the OpenCV native library.
     * Uses the OpenCV Android SDK module linked as a project dependency.
     * Falls back gracefully so the app can still function for non-vision screens.
     */
    private fun initializeOpenCv() {
        try {
            val loaderClass = Class.forName("org.opencv.android.OpenCVLoader")
            val initMethod = loaderClass.getMethod("initLocal")
            val success = initMethod.invoke(null) as? Boolean == true
            isOpenCvInitialized = success
            if (success) {
                Log.i(TAG, "OpenCV initialized successfully")
            } else {
                Log.e(TAG, "OpenCV initialization failed — colorimetry engine unavailable")
            }
        } catch (e: Throwable) {
            Log.w(TAG, "OpenCV native library or module not linked. Import the OpenCV Android SDK module.", e)
            isOpenCvInitialized = false
        }
    }
}
