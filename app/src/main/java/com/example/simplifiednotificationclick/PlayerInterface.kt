package com.example.simplifiednotificationclick

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PlayerInterface {
    @GET("/kicker-music/wordpress/wp-json/kicker-api/get-postsby-categary-term")
    suspend fun getPlayListByCat(@Query("term_id") term_id:String, @Query("term_slug") term_slug:String): Response<List<Dta>>
}