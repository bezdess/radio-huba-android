package audio.glinki.fmradio

import android.app.Application
import audio.glinki.fmradio.data.PrefsRepository
import audio.glinki.fmradio.radio.RadioBrowserClient
import audio.glinki.fmradio.ui.countries.WorldMapData

class FmRadioApp : Application() {
    lateinit var prefs: PrefsRepository
        private set
    lateinit var api: RadioBrowserClient
        private set
    lateinit var mapData: WorldMapData
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        mapData = WorldMapData.load(this)
        val names = mapData.countries.associate { it.iso to it.name }
        api = RadioBrowserClient(names)
        prefs = PrefsRepository(this)
    }

    companion object {
        lateinit var instance: FmRadioApp
            private set
    }
}
