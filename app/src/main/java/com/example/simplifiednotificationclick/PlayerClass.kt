package com.example.simplifiednotificationclick

import android.content.Context
import android.media.MediaPlayer

class PlayerClass(context: Context) {
    var musicService:MyService?=null
    private lateinit var mediaPlayer:MediaPlayer
    var isPlaying:Boolean = false
    fun play(data: Dta, musicService: MyService?){
        if (musicService?.isPlaying == true){
            musicService?.mediaPlayer?.reset()
        }

        musicService?.mediaPlayer = MediaPlayer()
        musicService?.mediaPlayer?.setDataSource(ServiceObj.BASE_URL +data?.song)
        musicService?.mediaPlayer?.prepare()
        musicService?.mediaPlayer?.start()
        musicService?.isPlaying = true

    }
}