package com.example.simplifiednotificationclick

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class BaseApp:Application() {
    companion object{
        val CHANNELID = "Channel2"
        val PLAY = "play"
        val NEXT = "next"
        val PREVIOUS = "previous"
        val EXIT = "exit"
    }

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val notificationChannel = NotificationChannel(CHANNELID,"My Channel2",
                NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "this is the importance channel"
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(notificationChannel)

        }
    }
}