package com.mpepe.holocron

import android.app.Application
import com.mpepe.holocron.di.AppContainer

/** Vive mientras viva el proceso: aquí se crea el contenedor una sola vez. */
class HolocronApp : Application() {
    val container = AppContainer()
}
