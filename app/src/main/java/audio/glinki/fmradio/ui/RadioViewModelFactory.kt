package audio.glinki.fmradio.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import audio.glinki.fmradio.FmRadioApp

class RadioViewModelFactory(private val app: FmRadioApp) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return RadioViewModel(app, app.prefs, app.api, app.mapData) as T
    }
}
