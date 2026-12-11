package com.pongai

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.media.projection.MediaProjectionManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var projectionManager: MediaProjectionManager

    companion object {
        private const val REQUEST_CAPTURE = 4102
        private const val REQUEST_OVERLAY = 4103
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager =
            getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "PONG AI"
            textSize = 32f
            gravity = Gravity.CENTER
        }

        val description = TextView(this).apply {
            text = "دستیار تحلیل زنده بازی"
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 20, 0, 24)
        }

        status = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }

        val overlayButton = Button(this).apply {
            text = "فعال‌سازی مجوز پنجره شناور"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val i = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivityForResult(i, REQUEST_OVERLAY)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "مجوز پنجره شناور فعال است",
                        Toast.LENGTH_SHORT
                    ).show()
                    updateStatus()
                }
            }
        }

        val startButton = Button(this).apply {
            text = "شروع تحلیل صفحه"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    status.text = "ابتدا مجوز پنجره شناور را فعال کن."
                } else {
                    startActivityForResult(
                        projectionManager.createScreenCaptureIntent(),
                        REQUEST_CAPTURE
                    )
                }
            }
        }

        val stopButton = Button(this).apply {
            text = "توقف تحلیل"
            setOnClickListener {
                stopService(
                    Intent(this@MainActivity, CaptureOverlayService::class.java)
                )
                status.text = "تحلیل متوقف شد."
            }
        }

        layout.addView(title)
        layout.addView(description)
        layout.addView(status)
        layout.addView(overlayButton)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
        updateStatus()
    }

    @Deprecated("Deprecated by Android; retained for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            REQUEST_CAPTURE -> {
                if (resultCode == RESULT_OK && data != null) {
                    val serviceIntent = Intent(
                        this,
                        CaptureOverlayService::class.java
                    ).apply {
                        putExtra(
                            CaptureOverlayService.EXTRA_RESULT_CODE,
                            resultCode
                        )
                        putExtra(
                            CaptureOverlayService.EXTRA_RESULT_DATA,
                            data
                        )
                    }

                    if (android.os.Build.VERSION.SDK_INT >= 26) {
                        startForegroundService(serviceIntent)
                    } else {
                        startService(serviceIntent)
                    }

                    status.text = "درخواست دریافت تصویر ارسال شد."
                } else {
                    status.text = "مجوز دریافت تصویر داده نشد."
                }
            }

            REQUEST_OVERLAY -> updateStatus()
        }
    }

    private fun updateStatus() {
        status.text =
            if (Settings.canDrawOverlays(this)) {
                "مجوز پنجره شناور فعال است."
            } else {
                "مجوز پنجره شناور هنوز فعال نیست."
            }
    }
}
