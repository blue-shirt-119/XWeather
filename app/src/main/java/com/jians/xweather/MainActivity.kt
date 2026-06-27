package com.jians.xweather

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (XWeatherApplication.TOKEN.isEmpty()) {
            Toast.makeText(
                this,
                "请在XWeatherApplication中填入你申请到的令牌值",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
        }
        val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f,listener)
    }

    private val listener= object : LocationListener{
        var locTimes=-2
        var lng=0.0
        var lat=0.0
        override fun onLocationChanged(location: Location) {
            Log.i(TAG, "$locTimes: ${location.latitude}/${location.longitude}")
            XWeatherApplication.lat = String.format(Locale.CHINESE, "%.6f", location.latitude)
            XWeatherApplication.lng = String.format(Locale.CHINESE, "%.6f", location.longitude)
            if(locTimes>=0) {
                lat += location.latitude
                lng += location.longitude
            }
            locTimes++
            if(locTimes>=3) {
                XWeatherApplication.lat = String.format(Locale.CHINESE, "%.6f", lat / locTimes)
                XWeatherApplication.lng = String.format(Locale.CHINESE, "%.6f", lng / locTimes)
                val locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
                locationManager.removeUpdates(this)
                XWeatherApplication.haveGetPlace.postValue(true)
            }
        }
    }
}