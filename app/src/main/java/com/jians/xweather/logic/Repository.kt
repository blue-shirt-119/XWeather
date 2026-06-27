package com.jians.xweather.logic

import android.util.Log
import androidx.lifecycle.liveData
import com.jians.xweather.R
import com.jians.xweather.XWeatherApplication
import com.jians.xweather.logic.dao.PlaceDao
import com.jians.xweather.logic.model.AdPlaceData
import com.jians.xweather.logic.model.Location
import com.jians.xweather.logic.model.Place
import com.jians.xweather.logic.network.XWeatherNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import java.io.BufferedReader
import java.io.InputStreamReader

const val TAG = "555"

object Repository {
    private val placeDatabase = ArrayList<AdPlaceData>()
    private var haveReadData = false
    private var sysTime1: Long = System.currentTimeMillis()
    private var sysTime2: Long = sysTime1

    fun searchPlaces(query: String) = liveData(Dispatchers.Default) {
        Log.i(TAG, "searchPlaces: ")
        val result = try {
            if (!haveReadData) {
                val inputStream =
                    XWeatherApplication.context.resources.openRawResource(R.raw.adcode)
                val reader = BufferedReader(InputStreamReader(inputStream))
                reader.use {
                    reader.forEachLine {
                        val strings = it.split(",")
                        if (strings.size >= 4) {
                            placeDatabase.add(
                                AdPlaceData(
                                    strings[0],
                                    strings[1],
                                    strings[2],
                                    strings[3]
                                )
                            )
                        }
                    }
                }
                haveReadData = true
            }
            val places = ArrayList<Place>()
            places.add(
                Place(
                    "当前位置",
                    Location(XWeatherApplication.lng, XWeatherApplication.lat),
                    "当前位置"
                )
            )
            if (placeDatabase.isNotEmpty() && query.isNotEmpty()) {
                for (aplace in placeDatabase) {
                    if (aplace.hanziAddress.contains(query)) {
                        places.add(
                            Place(
                                aplace.hanziAddress,
                                Location(aplace.lng, aplace.lat),
                                aplace.hanziAddress
                            )
                        )
                    }
                }
            }
            Result.success(places)
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }

    fun refreshWeather1(lng: String, lat: String) = liveData(Dispatchers.IO) {
        sysTime1 = 0
        while (sysTime2 == 0L) delay(100)
        val result = try {
            coroutineScope {
                val sysTime = System.currentTimeMillis()
                Log.i(TAG, "01->$sysTime2 -> $sysTime")
                if (sysTime - sysTime2 < 1000) delay(1000 + sysTime2 - sysTime)

                val deferredRealtime = async {
                    XWeatherNetwork.getRealtimeWeather(lng, lat)
                }
                val realtimeResponse = deferredRealtime.await()
                sysTime1 = System.currentTimeMillis()
                if (realtimeResponse.status == "ok") {
                    Result.success(realtimeResponse.result.realtime)
                } else {
                    Result.failure(
                        RuntimeException(
                            "realtime response status is ${realtimeResponse.status}"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }

    fun refreshWeather2(lng: String, lat: String) = liveData(Dispatchers.IO) {
        sysTime2 = 0
        while (sysTime1 == 0L) {
            sysTime2 = System.currentTimeMillis()
            delay(100)
        }
        sysTime2 = 0
        val result = try {
            coroutineScope {
                val sysTime = System.currentTimeMillis()
                Log.i(TAG, "02->$sysTime1 -> $sysTime")
                if (sysTime - sysTime1 < 1000) delay(1000 + sysTime1 - sysTime)
                val deferredDaily = async {
                    XWeatherNetwork.getDailyWeather(lng, lat)
                }
                val dailyResponse = deferredDaily.await()
                sysTime2 = System.currentTimeMillis()
                if (dailyResponse.status == "ok") {
                    Result.success(dailyResponse.result.daily)
                } else {
                    Result.failure(
                        RuntimeException(
                            "daily response status is ${dailyResponse.status}"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
        emit(result)
    }

    fun savePlace(place: Place) = PlaceDao.savePlace(place)
    fun getSavedPlace() = PlaceDao.getSavedPlace()
    fun isPlaceSaved() = PlaceDao.isPlaceSaved()
}
