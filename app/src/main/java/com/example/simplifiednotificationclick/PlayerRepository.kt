package com.example.simplifiednotificationclick

import kotlinx.coroutines.runBlocking
import retrofit2.Response

class PlayerRepository {
    suspend fun getPlayList(): Response<List<Dta>> {
        val playService = ServiceObj.getAuthService()
        return playService.getPlayListByCat("13","sb-balasubramanian")
    }
    suspend fun listSongsByCat(termId:String,termSlug:String): Response<List<Dta>> {
        val playService = ServiceObj.getAuthService()
        return playService.getPlayListByCat(termId,termSlug)
    }
    fun globalSongList(termId: String,termSlug: String):List<Dta>{
        return runBlocking {
            val playService = ServiceObj.getAuthService()
            val response = playService.getPlayListByCat(termId,termSlug)
            response.body()?.let {
                it
            }!!
        }
    }

}