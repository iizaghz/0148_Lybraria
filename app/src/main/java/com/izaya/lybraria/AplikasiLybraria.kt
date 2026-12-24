package com.izaya.lybraria

import android.app.Application
import com.izaya.lybraria.repositori.ContainerApp
import com.izaya.lybraria.repositori.DefaultContainerApp

class AplikasiLybraria : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
