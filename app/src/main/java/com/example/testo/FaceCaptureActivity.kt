package com.example.testo

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.regula.facesdk.FaceSDK
import com.regula.facesdk.configuration.FaceCaptureConfiguration
import com.regula.facesdk.model.results.FaceCaptureResponse

class FaceCaptureActivity : ComponentActivity() {
    private var launched = false

    override fun onResume() {
        super.onResume()
        if (launched) return
        launched = true

        val cfg = FaceCaptureConfiguration.Builder()
            .setCameraId(0)                // frontal
            .setCameraSwitchEnabled(true)
            .build()

        FaceSDK.Instance().presentFaceCaptureActivity(this, cfg) { response ->
            val result = Intent()
            val bmp = response?.image?.bitmap
            val err = response?.exception

            when {
                bmp != null -> {
                    result.putExtra("face_bitmap_result", bmp)
                    setResult(Activity.RESULT_OK, result)
                }
                err != null -> {
                    result.putExtra("face_capture_error", err.message ?: err.toString())
                    setResult(Activity.RESULT_CANCELED, result)
                }
                else -> {
                    result.putExtra("face_capture_error", "Captura cancelada sin detalle")
                    setResult(Activity.RESULT_CANCELED, result)
                }
            }
            finish()
        }
    }

    /*override fun onBackPressed() {
        setResult(Activity.RESULT_CANCELED, Intent().putExtra("face_capture_error", "Back pressed"))
        super.onBackPressed()
    }*/
}


/*
class FaceCaptureActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val configuration = FaceCaptureConfiguration.Builder()
            .setCameraId(0)
            .setCameraSwitchEnabled(true)
            .build()

        FaceSDK.Instance().presentFaceCaptureActivity(this, configuration) { response: FaceCaptureResponse? ->
            if (response == null) {
                setResult(RESULT_CANCELED)
                finish()
                return@presentFaceCaptureActivity
            }

            val bmp = response.image?.bitmap
            if (bmp != null) {
                val data = Intent().putExtra("face_bitmap_result", bmp)
                setResult(RESULT_OK, data)
            } else {
                setResult(RESULT_CANCELED)
            }
            finish()
        }
    }
*/
    /*override fun onBackPressed() {
        setResult(Activity.RESULT_CANCELED)
        super.onBackPressed()
    }*/
//}
