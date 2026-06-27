package com.jians.xweather

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import androidx.lifecycle.MutableLiveData

const val TAG="555"

class XWeatherApplication: Application() {
    companion object {
        @SuppressLint("StaticFieldLeak")
        lateinit var context: Context
        const val TOKEN="mW6HWQsElYr2Th2w"
        var lat="定位中..."
        var lng="定位中..."
        var haveGetPlace=MutableLiveData<Boolean>()
    }
    override fun onCreate() {
        super.onCreate()
        context=applicationContext
    }
}