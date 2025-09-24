package com.example.testo


import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.ContentResolver
import android.graphics.BitmapFactory

data class UiState(
    val probeFace: Bitmap? = null,
    val galleryImage: Bitmap? = null,
    val similarityPercent: Float? = null,
    val loading: Boolean = false,
    val error: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    var state = androidx.compose.runtime.mutableStateOf(UiState())
        private set

    fun setProbeFace(bmp: Bitmap?) {
        state.value = state.value.copy(probeFace = bmp, similarityPercent = null, error = null)
    }

    fun setGalleryImageFromUri(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) { decodeBitmapFromUri(uri) }
            state.value = state.value.copy(galleryImage = bmp, similarityPercent = null, error = null)
        }
    }

    fun compare() {
        val probe = state.value.probeFace
        val cand = state.value.galleryImage
        if (probe == null || cand == null) {
            state.value = state.value.copy(error = "Faltan imágenes para comparar")
            return
        }
        viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null, similarityPercent = null)
            try {
                val percent = FaceSdkManager.compareSimilarityPercent(
                    context = getApplication<Application>().applicationContext,
                    probe = probe,
                    candidate = cand
                )
                state.value = state.value.copy(similarityPercent = percent, loading = false)
            } catch (t: Throwable) {
                state.value = state.value.copy(error = t.message ?: "Error desconocido", loading = false)
            }
        }
    }

    fun reset() { state.value = UiState() }

    private fun decodeBitmapFromUri(uri: Uri, maxSize: Int = 1024): Bitmap? {
        val cr: ContentResolver = getApplication<Application>().contentResolver
        cr.openInputStream(uri)?.use { input ->
            val original = BitmapFactory.decodeStream(input) ?: return null
            val w = original.width
            val h = original.height
            val scale = maxOf(1, maxOf(w, h) / maxSize)
            return if (scale > 1) Bitmap.createScaledBitmap(original, w / scale, h / scale, true)
            else original
        }
        return null
    }
}
