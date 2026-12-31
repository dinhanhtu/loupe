package us.ninosh.loupe

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.view.WindowManager
import androidx.core.app.NotificationCompat

/** Foreground service that keeps screen capture and the floating lens alive. */
class MagnifierService : Service() {

    companion object {
        const val ACTION_START = "us.ninosh.loupe.START"
        const val ACTION_STOP = "us.ninosh.loupe.STOP"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "data"
        private const val CHANNEL_ID = "loupe_channel"
        private const val NOTIF_ID = 1001
    }

    private var capture: ScreenCapture? = null
    private var overlay: LensOverlay? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSelf()
            ACTION_START -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIF_ID,
                        buildNotification(),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                    )
                } else {
                    startForeground(NOTIF_ID, buildNotification())
                }
                val code = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_DATA)
                }
                if (code == Activity.RESULT_OK && data != null) start(code, data) else stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun start(resultCode: Int, data: Intent) {
        tearDown()
        val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection = mpm.getMediaProjection(resultCode, data) ?: return stopSelf()
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val screenCapture = ScreenCapture(projection, wm.screenSize(), resources.displayMetrics.densityDpi, ::stopSelf)
        capture = screenCapture
        overlay = LensOverlay(this, screenCapture, ::stopSelf).also { it.show() }
    }

    private fun tearDown() {
        overlay?.remove()
        capture?.release()
        overlay = null
        capture = null
    }

    private fun buildNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Loupe is active")
            .setContentText("Drag the ring or lens to magnify screen content.")
            .setSmallIcon(android.R.drawable.ic_menu_zoom)
            .setOngoing(true)
            .build()

    private fun createNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Loupe Overlay", NotificationManager.IMPORTANCE_LOW)
        )
    }

    override fun onDestroy() {
        tearDown()
        super.onDestroy()
    }
}
