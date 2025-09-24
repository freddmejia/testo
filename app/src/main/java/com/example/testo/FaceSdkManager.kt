package com.example.testo


import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.regula.facesdk.FaceSDK
import com.regula.facesdk.configuration.MatchFacesConfiguration
import com.regula.facesdk.enums.ImageType
import com.regula.facesdk.model.MatchFacesImage
import com.regula.facesdk.model.results.matchfaces.MatchFacesResponse
import com.regula.facesdk.request.MatchFacesRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object FaceSdkManager {

    private const val TAG = "FaceSdkManager"

    fun initialize(app: Application) {
        FaceSDK.Instance().initialize(app) { success, error ->
            if (!success) {
                Log.e(TAG, "FaceSDK init error: $error")
            } else {
                Log.d(TAG, "FaceSDK initialized")
            }
        }
    }

    fun deinitialize() {
        try {
            FaceSDK.Instance().deinitialize()
        } catch (_: Throwable) { }
    }

    fun buildMatchRequest(
        probe: Bitmap,
        candidate: Bitmap
    ): MatchFacesRequest {
        val img1 = MatchFacesImage(probe, ImageType.PRINTED)
        val img2 = MatchFacesImage(candidate, ImageType.PRINTED)
        return MatchFacesRequest(listOf(img1, img2))
    }

    suspend fun compareSimilarityPercent(
        context: Context,
        probe: Bitmap,
        candidate: Bitmap
    ): Float = suspendCancellableCoroutine { cont ->
        val request = buildMatchRequest(probe, candidate)

        FaceSDK.Instance().matchFaces(context, request) { response: MatchFacesResponse? ->
            if (response == null) {
                cont.resumeWithException(IllegalStateException("MatchFacesResponse is null"))
                return@matchFaces
            }
            val pair = response.results?.firstOrNull()
            if (pair == null) {
                cont.resumeWithException(IllegalStateException("No results"))
                return@matchFaces
            }
            val percent = ((pair.similarity ?: 0.0) * 100.0).toFloat()
            cont.resume(percent.coerceIn(0f, 100f))
        }
    }
}
