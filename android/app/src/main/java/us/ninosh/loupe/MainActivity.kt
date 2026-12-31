package us.ninosh.loupe

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val overlayLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.canDrawOverlays(this)) {
                requestScreenCapture()
            } else {
                Toast.makeText(this, "Overlay permission is required for the floating lens.", Toast.LENGTH_LONG).show()
            }
        }

    private val captureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val serviceIntent = Intent(this, MagnifierService::class.java).apply {
                    action = MagnifierService.ACTION_START
                    putExtra(MagnifierService.EXTRA_RESULT_CODE, result.resultCode)
                    putExtra(MagnifierService.EXTRA_DATA, result.data)
                }
                ContextCompat.startForegroundService(this, serviceIntent)
                moveTaskToBack(true)
            } else {
                Toast.makeText(this, "Screen capture permission was denied.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val title = TextView(this).apply {
            text = "Loupe"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Draggable magnifying glass over any app.\nSupports 1.5x, 2x, 3x, and 4x zoom."
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 48)
        }

        val startBtn = Button(this).apply {
            text = "Start Floating Loupe"
            setOnClickListener { ensureOverlayAndCapture() }
        }

        val stopBtn = Button(this).apply {
            text = "Stop Loupe"
            setOnClickListener {
                startService(
                    Intent(this@MainActivity, MagnifierService::class.java).apply {
                        action = MagnifierService.ACTION_STOP
                    }
                )
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(startBtn)
        root.addView(stopBtn)
        setContentView(root)
    }

    private fun ensureOverlayAndCapture() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            overlayLauncher.launch(intent)
            return
        }
        requestScreenCapture()
    }

    private fun requestScreenCapture() {
        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // On Android 14+ ask for the whole display, not a single-app capture.
            mpm.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
        } else {
            mpm.createScreenCaptureIntent()
        }
        captureLauncher.launch(intent)
    }
}
