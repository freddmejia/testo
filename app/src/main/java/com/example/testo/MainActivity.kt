package com.example.testo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.testo.ui.theme.TestoTheme




import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()


    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    private val readImagesPermission =
        if (Build.VERSION.SDK_INT >= 33)
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
        else
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val pickImage33Plus = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        vm.setGalleryImageFromUri(uri)
    }

    private val pickImageLegacy = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        vm.setGalleryImageFromUri(uri)
    }

    private val captureFace = registerForActivityResult(
        FaceCaptureContract(
            sdkCaptureActivityClassName = "com.example.testo.FaceCaptureActivity",
            resultExtraKey = "face_bitmap_result"
        )
    ) { bmp: Bitmap? ->
        vm.setProbeFace(bmp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraPermission.launch(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= 33) {
            readImagesPermission.launch(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            @Suppress("DEPRECATION")
            readImagesPermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        enableEdgeToEdge()
        setContent {
            TestoTheme {
                val state by vm.state
                FaceScreen(
                    state = state,
                    onCapture = { captureFace.launch(Unit) },
                    onPick = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            pickImage33Plus.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        } else {
                            pickImageLegacy.launch("image/*")
                        }
                    },
                    onCompare = { vm.compare() },
                    onReset = { vm.reset() }
                )
            }
        }



    }
}

@Composable
private fun FaceScreen(
    state: UiState,
    onCapture: () -> Unit,
    onPick: () -> Unit,
    onCompare: () -> Unit,
    onReset: () -> Unit
) {
    Scaffold { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text("Prueba de similitud facial", style = MaterialTheme.typography.titleLarge)

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Rostro (SDK)")
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.probeFace != null) {
                            Image(
                                bitmap = state.probeFace.asImageBitmap(),
                                contentDescription = null
                            )
                        } else {
                            Text("Sin captura")
                        }
                    }
                    Button(onClick = onCapture) { Text("Capturar rostro") }
                }

                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Imagen (Galería)")
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.galleryImage != null) {
                            Image(
                                bitmap = state.galleryImage.asImageBitmap(),
                                contentDescription = null
                            )
                        } else {
                            Text("Sin imagen")
                        }
                    }
                    Button(onClick = onPick) { Text("Seleccionar imagen") }
                }
            }

            if (state.loading) {
                CircularProgressIndicator()
            }

            if (state.similarityPercent != null) {
                Text(
                    text = "Similitud: ${"%.2f".format(state.similarityPercent)} %",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center
                )
            }

            if (state.error != null) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    enabled = state.probeFace != null && state.galleryImage != null && !state.loading,
                    onClick = onCompare
                ) { Text("Comparar") }

                OutlinedButton(onClick = onReset, enabled = !state.loading) { Text("Reiniciar") }
            }
        }
    }
}