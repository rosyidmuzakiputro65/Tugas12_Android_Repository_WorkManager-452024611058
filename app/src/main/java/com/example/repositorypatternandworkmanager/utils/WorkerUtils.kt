@file:Suppress("DEPRECATION")

package com.example.repositorypatternandworkmanager.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.graphics.createBitmap
import com.example.repositorypatternandworkmanager.DELAY_TIME_MILLIS
import com.example.repositorypatternandworkmanager.OUTPUT_PATH
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Create a Notification that is shown as a heads-up notification if possible.
 */
fun makeStatusNotification(message: String, context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "WorkManager Notifications"
        val description = "Shows notifications when jobs run"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("OUTPUT_PATH", name, importance)
        channel.description = description

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager?
        notificationManager?.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, "OUTPUT_PATH")
        .setSmallIcon(android.R.drawable.ic_menu_report_image)
        .setContentTitle("WorkManager Message")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVibrate(LongArray(0))

    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    ) {
        NotificationManagerCompat.from(context).notify(1, builder.build())
    }
}

/**
 * Method for sleeping for a fixed amount of time to emulate slower work
 */
fun sleep() {
    try {
        Thread.sleep(DELAY_TIME_MILLIS, 0)
    } catch (_: InterruptedException) {
        // ignore
    }
}

/**
 * Blurs the given Bitmap image
 * @param bitmap Image to blur
 * @param applicationContext Application context
 * @return Blurred bitmap
 */
fun blurBitmap(bitmap: Bitmap, applicationContext: Context): Bitmap {
    var rsContext: RenderScript? = null
    try {
        // Create the output bitmap
        val output = createBitmap(
            bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888
        )

        // Blur the image
        rsContext = RenderScript.create(applicationContext, RenderScript.ContextType.DEBUG)
        val inAlloc = Allocation.createFromBitmap(rsContext, bitmap)
        val outAlloc = Allocation.createTyped(rsContext, inAlloc.type)
        val theIntrinsic = ScriptIntrinsicBlur.create(rsContext, Element.U8_4(rsContext))
        theIntrinsic.setRadius(10f)
        theIntrinsic.setInput(inAlloc)
        theIntrinsic.forEach(outAlloc)
        outAlloc.copyTo(output)

        return output
    } finally {
        rsContext?.finish()
    }
}

/**
 * Writes bitmap to a temporary file and returns the Uri for the file
 * @param applicationContext Application context
 * @param bitmap Bitmap to write to temp file
 * @return Uri for temp file with bitmap
 */
fun writeBitmapToFile(applicationContext: Context, bitmap: Bitmap): Uri {
    val name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString())
    val outputDir = File(applicationContext.filesDir, OUTPUT_PATH)
    if (!outputDir.exists()) {
        outputDir.mkdirs() // should succeed
    }
    val outputFile = File(outputDir, name)
    var out: FileOutputStream? = null
    try {
        out = FileOutputStream(outputFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 0 /* ignored for PNG */, out)
    } finally {
        out?.let {
            try {
                it.close()
            } catch (_: Exception) {
            }
        }
    }
    return Uri.fromFile(outputFile)
}
