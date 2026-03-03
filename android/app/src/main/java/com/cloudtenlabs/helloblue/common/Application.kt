package com.cloudtenlabs.helloblue.common

import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.multidex.MultiDex
import androidx.multidex.MultiDexApplication
import java.security.MessageDigest

class Application : MultiDexApplication() {

    var foreground = false

    override fun onCreate() {
        super.onCreate()
        MultiDex.install(this)
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
        instance = this
        ProcessLifecycleOwner.get().lifecycle.addObserver(BackgroundListener())

    }

    companion object {
        lateinit var instance: Application
        @JvmStatic
        fun getAppInstance() = instance
    }
}

class BackgroundListener : LifecycleObserver {

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    internal fun onBackground() {
        Application.instance.foreground = false
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    internal fun onForeground(){
        Application.instance.foreground = true
    }
}
