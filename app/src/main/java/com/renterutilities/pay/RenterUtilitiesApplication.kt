package com.renterutilities.pay

import android.app.Application
import com.renterutilities.pay.data.AppContainer

class RenterUtilitiesApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
