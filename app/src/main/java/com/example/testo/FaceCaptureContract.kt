package com.example.testo


import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.activity.result.contract.ActivityResultContract


class FaceCaptureContract(
    private val sdkCaptureActivityClassName: String,
    private val resultExtraKey: String
) : ActivityResultContract<Unit, Bitmap?>() {

    override fun createIntent(context: Context, input: Unit): Intent {
        val cls = Class.forName(sdkCaptureActivityClassName) as Class<out Activity>
        return Intent(context, cls).apply {
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Bitmap? {
        if (resultCode != Activity.RESULT_OK || intent == null) return null
        return intent.getParcelableExtra(resultExtraKey)
    }
}
