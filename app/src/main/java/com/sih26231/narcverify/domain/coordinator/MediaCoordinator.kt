package com.sih26231.narcverify.domain.coordinator

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.sih26231.narcverify.data.network.ConnectivityObserver
import com.sih26231.narcverify.data.remote.ExecutionMode
import com.sih26231.narcverify.data.remote.ImageAnalysisRepository
import com.sih26231.narcverify.domain.colorimetry.CielabClassifier
import com.sih26231.narcverify.domain.colorimetry.VideoAnalysisProgress
import com.sih26231.narcverify.domain.colorimetry.VideoKineticAnalyzer
import com.sih26231.narcverify.domain.model.AssayResult
import com.sih26231.narcverify.domain.model.ChemicalReagent
import com.sih26231.narcverify.domain.model.LabColorVector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

enum class MediaCategory {
    IMAGE, VIDEO, UNKNOWN
}

fun resolveMimeCategory(mimeType: String?): MediaCategory {
    return when {
        mimeType == null -> MediaCategory.UNKNOWN
        mimeType.startsWith("image/") -> MediaCategory.IMAGE
        mimeType.startsWith("video/") -> MediaCategory.VIDEO
        else -> MediaCategory.UNKNOWN
    }
}

sealed class VideoCoordinatorEvent {
    data class Progress(val frame: VideoAnalysisProgress) : VideoCoordinatorEvent()
    data class Completed(
        val assayResult: AssayResult,
        val executionMode: ExecutionMode,
        val auditTrail: String
    ) : VideoCoordinatorEvent()
    data class Failed(val message: String) : VideoCoordinatorEvent()
}

class MediaAnalysisCoordinator(
    @Suppress("unused") private val context: Context,
    private val connectivityObserver: ConnectivityObserver,
    private val imageRepository: ImageAnalysisRepository,
    private val videoAnalyzer: VideoKineticAnalyzer,
    private val cielabClassifier: CielabClassifier
) {
    suspend fun analyzeImage(
        bitmap: Bitmap,
        reagent: ChemicalReagent
    ): ImageAnalysisRepository.AnalysisOutcome {
        val isOnline = connectivityObserver.isConnected.first()
        return imageRepository.analyzeImage(bitmap, reagent, isOnline)
    }

    fun analyzeVideo(
        uri: Uri,
        reagent: ChemicalReagent
    ): Flow<VideoCoordinatorEvent> = flow {
        val samples = mutableListOf<LabColorVector>()
        val timestamps = mutableListOf<Long>()

        videoAnalyzer.analyzeVideo(uri).collect { progress ->
            if (progress.error != null) {
                emit(VideoCoordinatorEvent.Failed(progress.error))
                return@collect
            }

            if (progress.labColor != null) {
                samples.add(progress.labColor)
                timestamps.add(progress.timestampMs)
            }

            emit(VideoCoordinatorEvent.Progress(progress))

            if (progress.isComplete) {
                if (samples.size < 2) {
                    emit(VideoCoordinatorEvent.Failed("Not enough kinetic samples collected from video"))
                    return@collect
                }

                val assayResult = cielabClassifier.classifyReaction(reagent, samples, timestamps)
                val executionMode = ExecutionMode.OnDeviceKineticSubsampling
                val auditTrail = executionMode.toAuditString()

                emit(
                    VideoCoordinatorEvent.Completed(
                        assayResult = assayResult,
                        executionMode = executionMode,
                        auditTrail = auditTrail
                    )
                )
            }
        }
    }
}
