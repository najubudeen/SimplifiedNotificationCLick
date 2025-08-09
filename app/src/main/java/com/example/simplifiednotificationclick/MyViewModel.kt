package com.example.simplifiednotificationclick

import androidx.lifecycle.ViewModel

class MyViewModel:ViewModel() {

    suspend fun getList():List<Dta>?{
        val playerRepository = PlayerRepository()
        var lists = playerRepository.getPlayList()

        return lists.body()?.toList()?.distinct()
    }
    suspend fun getSongListByCat(termId:String,termSlug:String):List<Dta>?{
        val playerRepository = PlayerRepository()
        var lists = playerRepository.listSongsByCat(termId,termSlug)

        return lists.body()?.toList()?.distinct()
    }
}