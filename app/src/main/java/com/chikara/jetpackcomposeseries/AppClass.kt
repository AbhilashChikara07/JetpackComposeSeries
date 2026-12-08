package com.chikara.jetpackcomposeseries

import android.app.Application
import com.chikara.jetpackcomposeseries.core.di.AppContainer

/**
 * Created by CHIKARA on 09/10/25.
 */
class AppClass : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}
