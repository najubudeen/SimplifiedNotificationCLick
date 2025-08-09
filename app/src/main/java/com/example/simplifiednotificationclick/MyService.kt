package com.example.simplifiednotificationclick

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.StrictMode
import android.support.v4.media.session.MediaSessionCompat
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.IOException
import java.net.URL

@Suppress("UNREACHABLE_CODE")
class MyService:Service() {
    private var myBinder = MyBinder()
    var mediaPlayer: MediaPlayer? =null
    var isPlaying:Boolean = false
    var length = 0
    var BASE_URL = "http://192.168.184.85"
    private lateinit var mediaSession: MediaSessionCompat

    val repo = PlayerRepository()
    override fun onBind(p0: Intent?): IBinder? {
        mediaSession = MediaSessionCompat(baseContext,"My Music")
        return myBinder
    }
    inner class MyBinder:Binder(){
        fun currentService():MyService{
            return this@MyService
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
    }
    fun showNotification(dta:Dta?=null) {
        val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)
        val previousIntent =
            Intent(baseContext, MyBroadCaste::class.java).setAction(BaseApp.PREVIOUS)
        val previousPendingIntent = PendingIntent.getBroadcast(
            baseContext, 0, previousIntent,
            PendingIntent.FLAG_MUTABLE
        )
        val playIntent = Intent(baseContext, MyBroadCaste::class.java).setAction(BaseApp.PLAY)
        val playPendingIntent =
            PendingIntent.getBroadcast(baseContext, 0, playIntent, PendingIntent.FLAG_MUTABLE)
        val nextIntent = Intent(baseContext, MyBroadCaste::class.java).setAction(BaseApp.NEXT)
        val nextPendingIntent =
            PendingIntent.getBroadcast(baseContext, 0, nextIntent, PendingIntent.FLAG_MUTABLE)
        val exitIntent = Intent(baseContext, MyBroadCaste::class.java).setAction(BaseApp.EXIT)
        val exitPendingIntent =
            PendingIntent.getBroadcast(baseContext, 0, exitIntent, PendingIntent.FLAG_MUTABLE)

        //for lower version like api30
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val notification = NotificationCompat.Builder(baseContext, BaseApp.CHANNELID)
                .setContentTitle(dta?.song_title)
                .setContentText(dta?.artist)
                .setSmallIcon(R.drawable.listening)
                .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.playheadphone))
                .setStyle(androidx.media.app.NotificationCompat.MediaStyle())
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOnlyAlertOnce(true)
                .build()
            startForeground(13, notification)
        }
        //for api 34
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            var bmp: Bitmap? = null
            try {
                val ins =
                    URL(BASE_URL + dta?.song_image_path).openStream()
                bmp = BitmapFactory.decodeStream(ins)
            } catch (e: IOException) {
                e.printStackTrace()
            }
            val notification =
                NotificationCompat.Builder(baseContext, BaseApp.CHANNELID)
                    .setContentTitle(dta?.song_title)
                    .setContentText(dta?.artist)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setLargeIcon(bmp)
                    .setStyle(
                        androidx.media.app.NotificationCompat.MediaStyle()
                            .setMediaSession(mediaSession.sessionToken)
                    )
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                    .setOnlyAlertOnce(true)
                    /*.addAction(R.drawable.baseline_skip_previous_24, "Previous", previousPendingIntent)
                        .addAction(R.drawable.baseline_play_arrow_24, "Play", playPendingIntent)
                        .addAction(R.drawable.baseline_skip_next_24, "Next", nextPendingIntent)
                        .addAction(R.drawable.baseline_close_24, "Exit", exitPendingIntent)*/
                    .build()
            startForeground(13, notification)
        }

    }
}