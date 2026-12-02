package com.dam.showstream

import android.app.Application
import com.dam.showstream.data.AppContainer

/** Contenedor simple de dependencias: evita crear Retrofit y Room en cada pantalla. */
class ShowStreamApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
