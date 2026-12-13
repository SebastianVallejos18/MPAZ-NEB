package cl.duoc.mpazneb

import android.app.Application
import cl.duoc.mpazneb.di.AppModule

// Se ejecuta una vez al abrir la app: entrega el contexto a AppModule para crear la base local (Room)
class MpazApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppModule.iniciar(this)
    }
}
