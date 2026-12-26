package io.github.tvfork.music

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.IBinder
import com.maxrave.common.AppIdentity
import com.maxrave.data.di.loader.loadAllModules
import com.maxrave.logger.Logger
import com.maxrave.simpmusic.di.viewModelModule
import com.maxrave.simpmusic.utils.ExtractorSession
import java.io.File
import multiplatform.network.cmptoast.AppContext
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import org.simpmusic.crashlytics.configCrashlytics
import org.simpmusic.discord.configDiscord
import org.simpmusic.lastfm.configLastfm

// Core's MediaLibraryService, named as the manifest names it: it is internal to the media3
// module, so the class itself is not reachable from here.
private const val MEDIA_SERVICE_CLASS = "com.maxrave.media3.service.SimpleMediaService"

class TvApplication : Application() {
    private var mediaServiceBinding: ServiceConnection? = null

    override fun onCreate() {
        super.onCreate()
        // First, so the rest of startup reaches the App log too (Settings > Developer option).
        Logger.enableFileLogging(File(filesDir, "logs").path)
        configCrashlytics(this, BuildConfig.sentryDsn)
        configLastfm(BuildConfig.lastfmApiKey, BuildConfig.lastfmSecret)
        // Before Koin: DiscordRepository is created at start and reads which login this build uses.
        configDiscord(BuildConfig.discordClientId)
        startKoin {
            androidLogger(level = Level.DEBUG)
            androidContext(this@TvApplication)
            // The same core the phone app loads: database, repositories and Media3.
            loadAllModules(
                AppIdentity(
                    applicationId = BuildConfig.APPLICATION_ID,
                    versionName = BuildConfig.VERSION_NAME,
                    platform = "Android TV ${Build.VERSION.RELEASE}",
                    isDevBuild = BuildConfig.DEBUG,
                ),
            )
            // The full UI's screens resolve their view models from here.
            loadKoinModules(viewModelModule)
        }
        // The extractor stays anonymous while the app's own requests stay signed in: signed in, it
        // falls to its slowest tier for every fresh song (see ExtractorSession).
        ExtractorSession.keepAnonymous()
        keepMediaServiceAlive()
        // cmptoast needs the application context before the first toast from a view model.
        AppContext.apply {
            set(applicationContext)
        }
    }

    /**
     * Holds one connection to the media service for the life of the process.
     *
     * Core's SimpleMediaService releases its MediaSession only when the app's kill-on-exit setting
     * is on, and a MediaSession id may be held by one session per process — a second one dies with
     * "Session ID must be unique". Something on the TV (its media controls, the system's browser
     * of media apps) binds the service for a moment as the app opens and lets go again; a service
     * created and dropped that way kept the id, so the next create in the same process — the one
     * MainActivity asks for — crashed. That is why the first opening failed and the second worked:
     * the crash left a fresh process. This binding keeps the one instance, and its one session,
     * from being dropped.
     */
    private fun keepMediaServiceAlive() {
        val connection =
            object : ServiceConnection {
                override fun onServiceConnected(name: ComponentName?, service: IBinder?) = Unit

                override fun onServiceDisconnected(name: ComponentName?) = Unit
            }
        mediaServiceBinding = connection
        bindService(
            Intent().setComponent(ComponentName(packageName, MEDIA_SERVICE_CLASS)),
            connection,
            Context.BIND_AUTO_CREATE,
        )
    }
}
