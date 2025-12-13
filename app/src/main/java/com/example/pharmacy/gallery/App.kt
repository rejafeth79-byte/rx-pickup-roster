package com.example.pharmacy.gallery

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("rx-pickup-roster", "engine ready=$ok ($message)") }
    }
}
