package com.example.simplifiednotificationclick

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.simplifiednotificationclick.ServiceObj.BASE_URL
import com.example.simplifiednotificationclick.ui.theme.SimplifiedNotificationCLickTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(){
    var musicService:MyService?=null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val serviceConnection = remember {
                object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                        val binder = service as MyService.MyBinder
                        musicService = binder.currentService()
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        musicService =null
                    }
                }
            }
            DisposableEffect(context) {
                Log.i("play", "connetctio from main activity")
                val intent = Intent(context, MyService::class.java)
                context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)

                onDispose {
                    context.unbindService(serviceConnection)
                }
            }
            SimplifiedNotificationCLickTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Greeting()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()

    }
}

@SuppressLint("RememberReturnType")
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun Greeting() {
    //this is the way to call viewmodel inside comosable
    val myViewModel:MyViewModel = viewModel()

    val data = remember { mutableStateOf(listOf<Dta>()) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var musicService:MyService?=null

    val intent = Intent(context,MyService::class.java)
    var serviceConnection = remember {
        object :ServiceConnection {
        override fun onServiceConnected(p0: ComponentName?, service: IBinder?) {
            Log.i("play", "onServiceConnected: from composable")
            val binder = service as MyService.MyBinder
            musicService = binder.currentService()
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            musicService = null
        }
    }
    }
    DisposableEffect(context) {
        Log.i("play", "from main composable")
        val intent = Intent(context, MyService::class.java)
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        context.startService(intent)

        onDispose {
            context.unbindService(serviceConnection)
        }
    }

    LaunchedEffect(key1 = true) {
        coroutineScope.launch(Dispatchers.IO) {
            val playList = myViewModel.getList()
            if (playList != null) {
                data.value = playList
            }
        }
    }

    LazyColumn() {
        itemsIndexed(items = data.value){ index,data ->
            MyData(dataHandler = data) {
                context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
                context.startService(intent)
                musicService?.showNotification(data)

                val playerClass = PlayerClass(context)
                playerClass.play(data,musicService)

            }
        }
    }
}

@Composable
fun MyData(dataHandler:Dta,clickedItems:(String) -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .clickable {
                    clickedItems(dataHandler.artist.toString())
                },
            shape = RoundedCornerShape(10.dp),
            elevation =CardDefaults.cardElevation(defaultElevation = 10.dp),

            ) {
            Row(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                Text(text = "${dataHandler.artist}")
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "${dataHandler.song_title}")
            }
        }

}

fun playSong(dta: Dta? = null,musicService: MyService) {

    //val musicService:MyService?=null
    musicService?.showNotification(dta)
    Log.i("play", BASE_URL+dta?.song)

    musicService?.mediaPlayer = MediaPlayer()
    musicService?.mediaPlayer?.setDataSource(BASE_URL+dta?.song)
    musicService?.mediaPlayer?.prepare()
    musicService?.mediaPlayer?.start()
    musicService?.isPlaying = true


}


data class Data(
    val artist: String? = null,
    val duration: String? = null,
    val song: String? = null,
    val song_image_path: String? = null,
    val song_title: String? = null,
    val term_id: String? = null,
    val term_slug: String? = null
)
