package com.chashmayekhoda.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.hardware.camera2.*
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.io.File
import java.io.FileOutputStream

object CameraCommand {
    fun capture(context: Context) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            TelegramSender.send(context, "❌ مجوز دوربین داده نشده")
            return
        }
        showVisibleNotification(context, "در حال گرفتن عکس...")

        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = manager.cameraIdList.firstOrNull { id ->
            val chars = manager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
        } ?: manager.cameraIdList[0]

        val thread = HandlerThread("CamThread").also { it.start() }
        val handler = Handler(thread.looper)

        val reader = ImageReader.newInstance(1280, 720, ImageFormat.JPEG, 1)

        manager.openCamera(cameraId, object : CameraDevice.StateCallback() {
            override fun onOpened(camera: CameraDevice) {
                camera.createCaptureSession(
                    listOf(reader.surface), object : CameraCaptureSession.StateCallback() {
                        override fun onConfigured(s: CameraCaptureSession) {
                            val req = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE)
                                .apply { addTarget(reader.surface) }.build()
                            s.capture(req, null, handler)
                            reader.setOnImageAvailableListener({ r ->
                                val image = r.acquireLatestImage() ?: return@setOnImageAvailableListener
                                val bytes = image.planes[0].buffer.let { b ->
                                    ByteArray(b.remaining()).also { b.get(it) }
                                }
                                image.close()
                                val file = File(context.cacheDir, "capture_${System.currentTimeMillis()}.jpg")
                                FileOutputStream(file).use { it.write(bytes) }
                                TelegramSender.sendPhoto(context, file)
                                showVisibleNotification(context, "عکس گرفته شد و ارسال شد ✅")
                                camera.close(); s.close(); reader.close(); thread.quitSafely()
                            }, handler)
                        }
                        override fun onConfigureFailed(s: CameraCaptureSession) {
                            camera.close(); thread.quitSafely()
                        }
                    }, handler)
            }
            override fun onDisconnected(camera: CameraDevice) = camera.close()
            override fun onError(camera: CameraDevice, error: Int) = camera.close()
        }, handler)
    }

    private fun showVisibleNotification(context: Context, text: String) {
        val channelId = "camera_alerts"
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(channelId, "دوربین", NotificationManager.IMPORTANCE_HIGH)
        )
        val notif = NotificationCompat.Builder(context, channelId)
            .setContentTitle("چشمای خدا")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(1001, notif)
        }
    }
}
