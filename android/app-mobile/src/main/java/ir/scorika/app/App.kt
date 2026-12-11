package ir.scorika.app

import android.app.Application
import android.widget.Toast
import ir.scorika.app.audio.AudioBootstrap
import ir.scorika.tv.data.local.DatabaseProvider
import ir.scorika.tv.network.NetworkMonitor
import ir.scorika.tv.playback.PlaybackManager
import ir.scorika.tv.player.PlayerManager
import ir.scorika.tv.player.PlayerNotifier
import ir.scorika.tv.settings.SettingsManager
import ir.scorika.tv.data.taxonomy.TaxonomyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class App : Application() {

    override fun onCreate() {
        super.onCreate()

        DatabaseProvider.init(applicationContext)
        val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        startupScope.launch {
            runCatching { TaxonomyRepository.refreshIfExpired() }
        }
        // Do not make local score playback wait for a network taxonomy refresh.
        startupScope.launch {
            runCatching { AudioBootstrap.init(applicationContext) }
        }
        NetworkMonitor.init(this)
        SettingsManager.init(this)

        PlayerManager.notifier = object : PlayerNotifier {
            override fun info(text: String) = toast(text)
            override fun warning(text: String) = toast(text)
            override fun error(text: String) = toast(text)
        }
        PlaybackManager.init(this)
        PlayerManager.remote = ir.scorika.app.cast.RemotePlaybackRouter
        ir.scorika.app.cast.RemotePlaybackRouter.init(this)
        ir.scorika.app.remote.LocalMediaServer.init(this)
        ir.scorika.app.remote.DlnaMediaServer.init(this)
        ir.scorika.app.remote.TvLink.init(this)
        ir.scorika.app.cast.CastBridge.init(this)
    }

    private fun toast(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
}
