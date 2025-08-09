package com.example.simplifiednotificationclick

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceObj {
    val BASE_URL = "http://192.168.184.85"
    fun getAuthService(): PlayerInterface {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(PlayerInterface::class.java)
    }
}