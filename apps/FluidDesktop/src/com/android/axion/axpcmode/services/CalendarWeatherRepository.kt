/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axpcmode.services

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.provider.CalendarContract
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

data class WeatherData(val temp: String, val tempUnit: String?, val condition: String, val city: String?)

data class CalendarEvent(
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val allDay: Boolean,
    val color: Int,
)

class CalendarWeatherRepository(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())

    private val _weather = MutableStateFlow<WeatherData?>(null)
    val weather: StateFlow<WeatherData?> = _weather.asStateFlow()

    private val _weatherIcon = MutableStateFlow<Bitmap?>(null)
    val weatherIcon: StateFlow<Bitmap?> = _weatherIcon.asStateFlow()

    private val _todayEvents = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val todayEvents: StateFlow<List<CalendarEvent>> = _todayEvents.asStateFlow()

    private var calendarObserver: ContentObserver? = null
    private val weatherUri = android.net.Uri.parse("content://org.omnirom.omnijaws.provider/weather")

    fun start() {
        if (calendarObserver != null) return
        scope.launch { refreshTodayEvents(); refreshWeather() }

        calendarObserver = object : ContentObserver(handler) {
            override fun onChange(selfChange: Boolean) {
                scope.launch { refreshTodayEvents(); refreshWeather() }
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                CalendarContract.Events.CONTENT_URI, true, calendarObserver!!
            )
            context.contentResolver.registerContentObserver(weatherUri, true, calendarObserver!!)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register calendar observer", e)
        }
    }

    fun stop() {
        calendarObserver?.let {
            try { context.contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
            calendarObserver = null
        }
        handler.removeCallbacksAndMessages(null)
    }

    private fun refreshWeather() {
        val resolver = context.contentResolver
        _weather.value = runCatching {
            val units = resolver.query(weatherUri.buildUpon().path("settings").build(),
                arrayOf("units"), null, null, null)?.use {
                    if (it.moveToFirst() && it.getInt(0) != 0) "°F" else "°C"
                }
            resolver.query(weatherUri, arrayOf("temperature", "condition", "city"),
                null, null, null)?.use {
                if (!it.moveToFirst()) null else WeatherData(
                    "%.0f".format(it.getDouble(0)), units, it.getString(1).orEmpty(), it.getString(2))
            }
        }.getOrNull()
    }

    private fun refreshTodayEvents() {
        try {
            val now = Calendar.getInstance()
            val startOfDay = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            val endOfDay = startOfDay + DAY_MS - 1

            val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
                .appendPath(startOfDay.toString())
                .appendPath(endOfDay.toString())
                .build()

            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.CALENDAR_COLOR,
            )

            val events = mutableListOf<CalendarEvent>()
            context.contentResolver.query(
                uri, projection, null, null, CalendarContract.Instances.BEGIN
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    events.add(
                        CalendarEvent(
                            title = cursor.getString(0) ?: "",
                            startMs = cursor.getLong(1),
                            endMs = cursor.getLong(2),
                            allDay = cursor.getInt(3) != 0,
                            color = cursor.getInt(4),
                        )
                    )
                }
            }
            _todayEvents.value = events
        } catch (e: Exception) {
            Log.w(TAG, "Calendar query failed", e)
            _todayEvents.value = emptyList()
        }
    }

    companion object {
        private const val TAG = "CalendarWeatherRepo"
        private const val DAY_MS = 24 * 60 * 60 * 1000L
    }
}
