package com.jians.xweather.ui.weather

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.jians.xweather.logic.Repository
import com.jians.xweather.logic.model.Location

class WeatherViewModel  : ViewModel() {
    private val locationLiveData1 = MutableLiveData<Location>()
    private val locationLiveData2 = MutableLiveData<Location>()
    var locationLng = ""
    var locationLat = ""
    var placeName = ""
    val weatherLiveData1 =locationLiveData1.switchMap{ location ->
        Repository.refreshWeather1(location.lng, location.lat)
    }
    val weatherLiveData2 =locationLiveData2.switchMap{ location ->
        Repository.refreshWeather2(location.lng, location.lat)
    }
    fun refreshWeather(lng: String, lat: String) {
        locationLiveData1.value = Location(lng, lat)
        locationLiveData2.value = Location(lng, lat)
    }
}