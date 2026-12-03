package io.github.tvfork.music

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.eygraber.uri.toKmpUriOrNull
import com.maxrave.domain.data.model.intent.GenericIntent
import com.maxrave.domain.mediaservice.handler.MediaPlayerHandler
import com.maxrave.domain.mediaservice.handler.ToastType
import com.maxrave.media3.di.setServiceActivitySession
import com.maxrave.media3.di.startService
import com.maxrave.simpmusic.SimpMusicTvApp
import com.maxrave.simpmusic.viewModel.SharedViewModel
import org.koin.android.ext.android.inject
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

class MainActivity : AppCompatActivity() {
    val viewModel: SharedViewModel by inject()
    private val mediaPlayerHandler: MediaPlayerHandler by inject()
    private var bound = false

    private val serviceConnection =
        object : ServiceConnection {
            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?,
            ) {
                setServiceActivitySession(this@MainActivity, MainActivity::class.java, service)
            }

            override fun onServiceDisconnected(name: ComponentName?) = Unit
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ShareImage and openUrl in the shared UI look this up from Koin.
        loadKoinModules(
            module {
                single<AppCompatActivity> { this@MainActivity }
            },
        )

        mediaPlayerHandler.showToast = { type ->
            viewModel.makeToast(
                when (type) {
                    is ToastType.ExplicitContent -> "Explicit content is blocked"
                    is ToastType.PlayerError -> "Playback error: ${type.error}"
                    is ToastType.SponsorBlockSkip -> "Skipped: ${type.category}"
                },
            )
        }

        readIntent(intent)
        viewModel.checkIsRestoring()
        setContent {
            SimpMusicTvApp(viewModel)
        }
    }

    override fun onStart() {
        super.onStart()
        startService(this, serviceConnection)
        bound = true
        // Every return to the screen asks; the pass itself runs at most once a day.
        viewModel.runSmartDownloadsIfDue()
    }

    override fun onStop() {
        if (bound) {
            unbindService(serviceConnection)
            bound = false
        }
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIntent(intent)
    }

    override fun onDestroy() {
        // The player outlives the activity, so drop callbacks that capture it.
        mediaPlayerHandler.showToast = {}
        super.onDestroy()
    }

    private fun readIntent(intent: Intent?) {
        val intent = intent ?: return
        val data =
            (intent.data ?: intent.getStringExtra(Intent.EXTRA_TEXT)?.toUri())
                ?.toKmpUriOrNull()
                ?: return
        viewModel.setIntent(
            GenericIntent(
                action = intent.action,
                data = data,
                type = intent.type,
            ),
        )
    }
}
