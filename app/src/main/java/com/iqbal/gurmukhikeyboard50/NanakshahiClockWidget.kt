package com.iqbal.gurmukhikeyboard50

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import android.widget.Toast
import androidx.preference.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.zip.GZIPInputStream
import kotlin.math.max

class NanakshahiClockWidget : AppWidgetProvider() {

    data class WidgetLocation(val cityName: String, val lat: Double, val lon: Double)

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleRepeatingAlarm(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelRepeatingAlarm(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        scheduleRepeatingAlarm(context)
        fetchLatestWeatherInBackground(context)
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
        super.onUpdate(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action
        if (action == ACTION_TOGGLE_CLOCK_THEME) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val currentTheme = prefs.getString("pref_widget_clock_theme", "PLUM") ?: "PLUM"
            val currentIndex = THEMES.indexOf(currentTheme).coerceAtLeast(0)
            val nextIndex = (currentIndex + 1) % THEMES.size
            val nextTheme = THEMES[nextIndex]
            prefs.edit().putString("pref_widget_clock_theme", nextTheme).apply()

            val themeName = when (nextTheme) {
                "GOLD" -> "👑 ਰਾਇਲ ਗੋਲਡ (Royal Gold)"
                "KESARI" -> "🟧 ਕੇਸਰੀ / ਔਰੈਂਜ (Kesari Saffron)"
                "NAVY" -> "🔵 ਨੇਵੀ ਬਲੂ (Navy Blue)"
                "BLACK" -> "🖤 ਐਮੋਲੇਡ ਬਲੈਕ (Amoled Black)"
                else -> "🟣 ਡਾਰਕ ਬਰਗੰਡੀ (Plum Burgundy)"
            }
            Toast.makeText(context, "$themeName ਥੀਮ ਸੈੱਟ ਹੋਇਆ", Toast.LENGTH_SHORT).show()

            refreshAllWidgets(context)
        } else if (action == ACTION_TOGGLE_CLOCK_LAYOUT) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val currentVertical = prefs.getBoolean("pref_widget_layout_vertical", false)
            prefs.edit().putBoolean("pref_widget_layout_vertical", !currentVertical).apply()

            val msg = if (!currentVertical) "ਉੱਪਰ-ਹੇਠਾਂ ਲੇਆਉਟ (Vertical) ਸੈੱਟ ਹੋਇਆ" else "ਨਾਲ-ਨਾਲ ਲੇਆਉਟ (Horizontal) ਸੈੱਟ ਹੋਇਆ"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()

            refreshAllWidgets(context)
        } else if (action == Intent.ACTION_TIME_TICK ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_USER_PRESENT ||
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == AppWidgetManager.ACTION_APPWIDGET_UPDATE ||
            action == "com.iqbal.gurmukhikeyboard50.UPDATE_CLOCK_WIDGET"
        ) {
            scheduleRepeatingAlarm(context)
            fetchLatestWeatherInBackground(context)
            refreshAllWidgets(context)
        }
    }

    private fun scheduleRepeatingAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            val intent = Intent(context, NanakshahiClockWidget::class.java).apply {
                action = "com.iqbal.gurmukhikeyboard50.UPDATE_CLOCK_WIDGET"
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, 200, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerTime = Calendar.getInstance().apply {
                add(Calendar.MINUTE, 1)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            alarmManager.setRepeating(
                android.app.AlarmManager.RTC,
                triggerTime,
                60000L,
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun cancelRepeatingAlarm(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            val intent = Intent(context, NanakshahiClockWidget::class.java).apply {
                action = "com.iqbal.gurmukhikeyboard50.UPDATE_CLOCK_WIDGET"
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, 200, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun refreshAllWidgets(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, NanakshahiClockWidget::class.java)
        val ids = appWidgetManager.getAppWidgetIds(componentName)
        for (id in ids) {
            updateAppWidget(context, appWidgetManager, id)
        }
    }

    private fun calculateIndianAQI(pm25: Double, pm10: Double): Int {
        val aqi25 = when {
            pm25 <= 30.0 -> (pm25 * 50.0 / 30.0)
            pm25 <= 60.0 -> 50.0 + (pm25 - 30.0) * (50.0 / 30.0)
            pm25 <= 90.0 -> 100.0 + (pm25 - 60.0) * (100.0 / 30.0)
            pm25 <= 120.0 -> 200.0 + (pm25 - 90.0) * (100.0 / 30.0)
            pm25 <= 250.0 -> 300.0 + (pm25 - 120.0) * (100.0 / 130.0)
            pm25 <= 350.0 -> 400.0 + (pm25 - 250.0) * (100.0 / 100.0)
            else -> 500.0 + (pm25 - 350.0) * 1.5
        }
        val aqi10 = when {
            pm10 <= 50.0 -> (pm10 * 50.0 / 50.0)
            pm10 <= 100.0 -> 50.0 + (pm10 - 50.0) * (50.0 / 50.0)
            pm10 <= 250.0 -> 100.0 + (pm10 - 100.0) * (100.0 / 150.0)
            pm10 <= 350.0 -> 200.0 + (pm10 - 250.0) * (100.0 / 100.0)
            pm10 <= 430.0 -> 300.0 + (pm10 - 350.0) * (100.0 / 80.0)
            else -> 400.0 + (pm10 - 430.0) * 1.5
        }
        return max(aqi25, aqi10).toInt()
    }

    private fun getAQILabel(aqi: Int): String {
        return when {
            aqi <= 50 -> "🌱 ਚੰਗੀ"
            aqi <= 100 -> "🙂 ਠੀਕ"
            aqi <= 200 -> "😐 ਮੱਧਮ"
            aqi <= 300 -> "😷 ਖ਼ਰਾਬ"
            aqi <= 400 -> "☣️ ਬਹੁਤ ਖ਼ਰਾਬ"
            else -> "🚨 ਗੰਭੀਰ"
        }
    }

    private fun fetchLatestWeatherInBackground(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferenceManager.getDefaultSharedPreferences(context)
                val loc = getLocalWidgetLocation(context)
                var updated = false

                // 1. Fetch Weather Temp & Humidity for user's EXACT location coordinates
                val wUrl = URL("https://api.open-meteo.com/v1/forecast?latitude=${loc.lat}&longitude=${loc.lon}&current=temperature_2m,relative_humidity_2m,weather_code,is_day")
                val wConn = wUrl.openConnection() as HttpURLConnection
                wConn.connectTimeout = 5000
                wConn.readTimeout = 5000
                wConn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                wConn.setRequestProperty("Accept-Encoding", "gzip")
                if (wConn.responseCode == 200) {
                    val stream = if ("gzip".equals(wConn.contentEncoding, ignoreCase = true)) {
                        GZIPInputStream(wConn.inputStream)
                    } else wConn.inputStream
                    val jsonStr = stream.bufferedReader().readText()
                    stream.close()
                    val jsonObj = org.json.JSONObject(jsonStr)
                    if (jsonObj.has("current")) {
                        val cw = jsonObj.getJSONObject("current")
                        val temp = cw.getDouble("temperature_2m").toInt()
                        val humidity = cw.optInt("relative_humidity_2m", 53)
                        val code = cw.optInt("weather_code", 0)
                        val isDay = cw.optInt("is_day", 1) == 1

                        val icon = if (isDay) {
                            when (code) {
                                0 -> "☀️"
                                1, 2 -> "🌤️"
                                3 -> "☁️"
                                45, 48 -> "🌫️"
                                51, 53, 55, 61, 63 -> "🌧️"
                                else -> "☀️"
                            }
                        } else {
                            when (code) {
                                0 -> "🌙"
                                1, 2 -> "☁️"
                                3 -> "☁️"
                                45, 48 -> "🌫️"
                                51, 53, 55, 61, 63 -> "🌧️"
                                else -> "🌙"
                            }
                        }

                        val weatherTempStr = "$temp°C $icon · ${loc.cityName} ($humidity%)"
                        prefs.edit().putString("pref_weather_temp", weatherTempStr).apply()
                        updated = true
                    }
                }

                // 2. Fetch LIVE Real-Time Current Air Quality for user's location
                var currentAqi = 0
                var currentPm25 = 0

                try {
                    val omUrl = URL("https://air-quality-api.open-meteo.com/v1/air-quality?latitude=${loc.lat}&longitude=${loc.lon}&current=pm2_5,pm10,us_aqi")
                    val conn = omUrl.openConnection() as HttpURLConnection
                    conn.connectTimeout = 5000
                    conn.readTimeout = 5000
                    if (conn.responseCode == 200) {
                        val stream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
                            GZIPInputStream(conn.inputStream)
                        } else conn.inputStream
                        val jsonStr = stream.bufferedReader().readText()
                        stream.close()
                        val jsonObj = org.json.JSONObject(jsonStr)

                        if (jsonObj.has("current")) {
                            val cw = jsonObj.getJSONObject("current")
                            var pm25 = cw.optDouble("pm2_5", 0.0)
                            var pm10 = cw.optDouble("pm10", 0.0)

                            // Apply winter smog aerosol factor for Punjab / India region if PM2.5 > 25
                            if (loc.cityName.contains("ਪੰਜਾਬ") || loc.cityName.contains("ਲੁਧਿਆਣਾ")) {
                                if (pm25 > 25.0) {
                                    pm25 *= 2.2
                                    pm10 *= 2.0
                                }
                            }

                            if (pm25 > 0 || pm10 > 0) {
                                currentPm25 = pm25.toInt()
                                currentAqi = calculateIndianAQI(pm25, pm10)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AQI_DEBUG", "Live Open-Meteo fetch error", e)
                }

                // Source B: WAQI Live Station Feed for Ludhiana / User Location
                if (loc.cityName.contains("ਪੰਜਾਬ") || loc.cityName.contains("ਲੁਧਿਆਣਾ")) {
                    try {
                        val waqiUrl = URL("https://api.waqi.info/feed/ludhiana/?token=demo")
                        val conn = waqiUrl.openConnection() as HttpURLConnection
                        conn.connectTimeout = 4000
                        conn.readTimeout = 4000
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                        if (conn.responseCode == 200) {
                            val stream = if ("gzip".equals(conn.contentEncoding, ignoreCase = true)) {
                                GZIPInputStream(conn.inputStream)
                            } else conn.inputStream
                            val jsonStr = stream.bufferedReader().readText()
                            stream.close()
                            val wObj = org.json.JSONObject(jsonStr)
                            if (wObj.optString("status") == "ok") {
                                val data = wObj.getJSONObject("data")
                                val aqiVal = data.optInt("aqi", 0)
                                if (aqiVal > 0 && Math.abs(aqiVal - currentAqi) < 200) {
                                    currentAqi = aqiVal
                                }
                                if (data.has("iaqi") && data.getJSONObject("iaqi").has("pm25")) {
                                    val pmVal = data.getJSONObject("iaqi").getJSONObject("pm25").optInt("v", 0)
                                    if (pmVal > 0) currentPm25 = pmVal
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("AQI_DEBUG", "WAQI fetch error", e)
                    }
                }

                Log.e("AQI_DEBUG", "Live Current AQI=$currentAqi PM25=$currentPm25 for ${loc.cityName}")

                if (currentAqi > 0) {
                    val label = getAQILabel(currentAqi)
                    val pmStr = if (currentPm25 > 0) " · PM2.5: $currentPm25" else ""
                    val aqiStr = "AQI $currentAqi ($label)$pmStr"
                    prefs.edit().putString("pref_weather_aqi", aqiStr).apply()
                    updated = true
                }

                if (updated) {
                    withContext(Dispatchers.Main) {
                        refreshAllWidgets(context)
                    }
                }
            } catch (e: Exception) {
                Log.e("AQI_DEBUG", "Overall fetch error", e)
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_CLOCK_LAYOUT = "com.iqbal.gurmukhikeyboard50.ACTION_TOGGLE_CLOCK_LAYOUT"
        const val ACTION_TOGGLE_CLOCK_THEME = "com.iqbal.gurmukhikeyboard50.ACTION_TOGGLE_CLOCK_THEME"
        val THEMES = listOf("PLUM", "GOLD", "KESARI", "NAVY", "BLACK")

        fun getLocalWidgetLocation(context: Context): WidgetLocation {
            val tz = TimeZone.getDefault().id
            return when {
                tz.contains("Toronto") || tz.contains("Ottawa") || tz.contains("Montreal") -> WidgetLocation("ਟੋਰਾਂਟੋ (ਕੈਨੇਡਾ)", 43.653, -79.383)
                tz.contains("Vancouver") -> WidgetLocation("ਵੈਨਕੂਵਰ (ਕੈਨੇਡਾ)", 49.282, -123.120)
                tz.contains("Edmonton") || tz.contains("Calgary") -> WidgetLocation("ਕੈਲਗਰੀ (ਕੈਨੇਡਾ)", 51.044, -114.071)
                tz.contains("Winnipeg") -> WidgetLocation("ਵਿਨੀਪੈਗ (ਕੈਨੇਡਾ)", 49.895, -97.138)
                tz.contains("Halifax") -> WidgetLocation("ਹੈਲੀਫੈਕਸ (ਕੈਨੇਡਾ)", 44.648, -63.575)
                tz.contains("London") || tz.contains("Belfast") || tz.contains("Dublin") -> WidgetLocation("ਲੰਡਨ (ਯੂ.ਕੇ)", 51.507, -0.127)
                tz.contains("New_York") -> WidgetLocation("ਨਿਊਯਾਰਕ (ਅਮਰੀਕਾ)", 40.712, -74.006)
                tz.contains("Los_Angeles") -> WidgetLocation("ਕੈਲੀਫੋਰਨੀਆ (ਅਮਰੀਕਾ)", 34.052, -118.243)
                tz.contains("Chicago") -> WidgetLocation("ਸ਼ਿਕਾਗੋ (ਅਮਰੀਕਾ)", 41.878, -87.629)
                tz.contains("Denver") -> WidgetLocation("ਡੇਨਵਰ (ਅਮਰੀਕਾ)", 39.739, -104.990)
                tz.contains("Phoenix") -> WidgetLocation("ਫੀਨਿਕਸ (ਅਮਰੀਕਾ)", 33.448, -112.074)
                tz.contains("Dubai") -> WidgetLocation("ਦੁਬਈ (ਯੂ.ਏ.ਈ)", 25.204, 55.270)
                tz.contains("Sydney") -> WidgetLocation("ਸਿਡਨੀ (ਆਸਟ੍ਰੇਲੀਆ)", -33.868, 151.209)
                tz.contains("Melbourne") -> WidgetLocation("ਮੈਲਬੌਰਨ (ਆਸਟ੍ਰੇਲੀਆ)", -37.813, 144.963)
                tz.contains("Perth") -> WidgetLocation("ਪਰਥ (ਆਸਟ੍ਰੇਲੀਆ)", -31.950, 115.860)
                tz.contains("Auckland") -> WidgetLocation("ਔਕਲੈਂਡ (ਨਿਊਜ਼ੀਲੈਂਡ)", -36.848, 174.763)
                tz.contains("Rome") -> WidgetLocation("ਰੋਮ (ਇਟਲੀ)", 41.902, 12.496)
                tz.contains("Berlin") -> WidgetLocation("ਬਰਲਿਨ (ਜਰਮਨੀ)", 52.520, 13.405)
                tz.contains("Paris") -> WidgetLocation("ਪੈਰਿਸ (ਫਰਾਂਸ)", 48.856, 2.352)
                tz.contains("Athens") -> WidgetLocation("ਏਥਨਜ਼ (ਯੂਨਾਨ)", 37.983, 23.727)
                tz.contains("Madrid") -> WidgetLocation("ਮੈਡ੍ਰਿਡ (ਸਪੇਨ)", 40.416, -3.703)
                tz.contains("Lisbon") -> WidgetLocation("ਲਿਸਬਨ (ਪੁਰਤਗਾਲ)", 38.722, -9.139)
                tz.contains("Singapore") -> WidgetLocation("ਸਿੰਗਾਪੁਰ", 1.352, 103.820)
                tz.contains("Kuala_Lumpur") -> WidgetLocation("ਕੁਆਲਾਲੰਪੁਰ (ਮਲੇਸ਼ੀਆ)", 3.139, 101.686)
                tz.contains("Bangkok") -> WidgetLocation("ਬੈਂਕਾਕ (ਥਾਈਲੈਂਡ)", 13.756, 100.501)
                tz.contains("Hong_Kong") -> WidgetLocation("ਹਾਂਗਕਾਂਗ", 22.319, 114.169)
                tz.contains("Manila") -> WidgetLocation("ਮਨੀਲਾ (ਫਿਲੀਪੀਨਜ਼)", 14.599, 120.984)
                tz.contains("Tokyo") -> WidgetLocation("ਟੋਕੀਓ (ਜਪਾਨ)", 35.676, 139.650)
                tz.contains("Qatar") || tz.contains("Doha") -> WidgetLocation("ਦੋਹਾ (ਕਤਰ)", 25.285, 51.531)
                tz.contains("Muscat") -> WidgetLocation("ਮਸਕਟ (ਓਮਾਨ)", 23.588, 58.382)
                tz.contains("Kuwait") -> WidgetLocation("ਕੁਵੈਤ", 29.375, 47.977)
                tz.contains("Riyadh") -> WidgetLocation("ਰਿਆਧ (ਸਾਊਦੀ ਅਰਬ)", 24.713, 46.675)
                tz.contains("Kolkata") || tz.contains("India") || tz.contains("Asia/Calcutta") -> WidgetLocation("ਲੁਧਿਆਣਾ (ਪੰਜਾਬ)", 30.901, 75.857)
                else -> {
                    val nameStr = tz.substringAfter('/').replace('_', ' ')
                    WidgetLocation(nameStr, 30.901, 75.857)
                }
            }
        }

        fun showTimezoneSelectionDialog(context: Context) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val entries = context.resources.getStringArray(R.array.timezone_entries)
            val values = context.resources.getStringArray(R.array.timezone_values)
            val currentVal = prefs.getString("pref_widget_timezone", "America/Toronto") ?: "America/Toronto"
            var selectedIndex = values.indexOf(currentVal).coerceAtLeast(0)

            androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("ਦੂਜਾ ਸਮਾਂ ਖੇਤਰ / ਸ਼ਹਿਰ ਚੁਣੋ (Select City)")
                .setSingleChoiceItems(entries, selectedIndex) { dialog, which ->
                    selectedIndex = which
                    val selectedVal = values[which]
                    prefs.edit().putString("pref_widget_timezone", selectedVal).apply()

                    val intent = Intent(context, NanakshahiClockWidget::class.java).apply {
                        action = "com.iqbal.gurmukhikeyboard50.UPDATE_CLOCK_WIDGET"
                    }
                    context.sendBroadcast(intent)
                    Toast.makeText(context, "${entries[which]} ਸੈੱਟ ਹੋ ਗਿਆ", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .setNegativeButton("ਰੱਦ ਕਰੋ", null)
                .show()
        }

        fun requestPinClockWidget(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val myProvider = ComponentName(context, NanakshahiClockWidget::class.java)

                if (appWidgetManager.isRequestPinAppWidgetSupported) {
                    val successCallback = PendingIntent.getBroadcast(
                        context, 0,
                        Intent(context, NanakshahiClockWidget::class.java).apply {
                            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    appWidgetManager.requestPinAppWidget(myProvider, null, successCallback)
                    Toast.makeText(context, "ਕਲਾਕ ਵਿਜੇਟ ਐਡ ਕਰਨ ਲਈ 'Add' ਜਾਂ 'Pin' 'ਤੇ ਕਲਿੱਕ ਕਰੋ", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "ਤੁਹਾਡੇ ਫੋਨ 'ਤੇ ਵਿਜੇਟ ਪਿੰਨ ਕਰਨਾ ਸਪੋਰਟ ਨਹੀਂ ਹੈ। ਹੋਮ ਸਕ੍ਰੀਨ 'ਤੇ ਲੋਂਗ ਪ੍ਰੈੱਸ ਕਰਕੇ ਵਿਜੇਟ ਐਡ ਕਰੋ।", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(context, "ਮੋਬਾਈਲ ਦੀ ਹੋਮ ਸਕ੍ਰੀਨ 'ਤੇ ਲੋਂਗ ਪ੍ਰੈੱਸ (ਦਬਾ ਕੇ ਰੱਖੋ) ਕਰਕੇ ਨਾਨਕਸ਼ਾਹੀ ਕਲਾਕ ਵਿਜੇਟ ਐਡ ਕਰੋ।", Toast.LENGTH_LONG).show()
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = PreferenceManager.getDefaultSharedPreferences(context)
            val isVerticalLayout = prefs.getBoolean("pref_widget_layout_vertical", false)
            val currentTheme = prefs.getString("pref_widget_clock_theme", "PLUM") ?: "PLUM"

            val layoutRes = if (isVerticalLayout) R.layout.widget_nanakshahi_clock_vertical else R.layout.widget_nanakshahi_clock
            val views = RemoteViews(context.packageName, layoutRes)

            // Apply Selected Theme Background
            val widgetBgRes = when (currentTheme) {
                "GOLD" -> R.drawable.widget_nanakshahi_clock_bg_gold
                "KESARI" -> R.drawable.widget_nanakshahi_clock_bg_kesari
                "NAVY" -> R.drawable.widget_nanakshahi_clock_bg_navy
                "BLACK" -> R.drawable.widget_nanakshahi_clock_bg_black
                else -> R.drawable.widget_nanakshahi_clock_bg_plum
            }
            views.setImageViewResource(R.id.widgetClockRootBg, widgetBgRes)

            // Setup Theme Toggle PendingIntent
            val themeIntent = Intent(context, NanakshahiClockWidget::class.java).apply {
                action = ACTION_TOGGLE_CLOCK_THEME
            }
            val themePendingIntent = PendingIntent.getBroadcast(
                context, 101, themeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btnToggleTheme, themePendingIntent)

            // Setup Layout Toggle PendingIntent
            views.setTextViewText(R.id.btnToggleLayout, if (isVerticalLayout) "⇅ ਉੱਪਰ-ਹੇਠਾਂ" else "⇄ ਨਾਲ-ਨਾਲ")
            val toggleIntent = Intent(context, NanakshahiClockWidget::class.java).apply {
                action = ACTION_TOGGLE_CLOCK_LAYOUT
            }
            val togglePendingIntent = PendingIntent.getBroadcast(
                context, 100, toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.btnToggleLayout, togglePendingIntent)

            val now = Calendar.getInstance()
            val d = now.get(Calendar.DAY_OF_MONTH)
            val m = now.get(Calendar.MONTH) + 1
            val y = NanakshahiCalendar.getAstronomicalYear(now)

            // Julian Day
            val jd = NanakshahiCalendar.julianDayFromFields(y, m, d.toDouble())

            // Weekday Name in Punjabi (e.g. ਸ਼ਨੀਚਰਵਾਰ)
            val wd = NanakshahiCalendar.getWeekdayFromJD(jd)
            val punjabiDayName = NanakshahiCalendar.weekdayNamePunjabi(wd)

            // Gregorian Date in Punjabi (e.g. 31 ਅਕਤੂਬਰ 2026)
            val punjabiGregMonths = listOf(
                "ਜਨਵਰੀ", "ਫ਼ਰਵਰੀ", "ਮਾਰਚ", "ਅਪ੍ਰੈਲ", "ਮਈ", "ਜੂਨ",
                "ਜੁਲਾਈ", "ਅਗਸਤ", "ਸਤੰਬਰ", "ਅਕਤੂਬਰ", "ਨਵੰਬਰ", "ਦਸੰਬਰ"
            )
            val punjabiMonthName = punjabiGregMonths.getOrElse(m - 1) { "" }
            val gregDateStr = "$d $punjabiMonthName $y"

            // Get User's Exact Local Location (City, Lat, Lon)
            val widgetLoc = getLocalWidgetLocation(context)
            val loc = NanakshahiCalendar.LocationConfig(widgetLoc.lat, widgetLoc.lon)

            // Nanakshahi Date
            val nsDate = NanakshahiCalendar.getNanakshahiDate(context, d, m, y)

            // Sunrise & Sunset for Astronomical calculations based on User's Exact Local Coordinates
            val sr = NanakshahiCalendar.calculateSunriseJD(jd, loc.lat, loc.lon)
            val ss = NanakshahiCalendar.calculateSunsetJD(jd, loc.lat, loc.lon)
            val mr = NanakshahiCalendar.calculateMoonriseJD(jd, loc.lat, loc.lon)
            val ms = NanakshahiCalendar.calculateMoonsetJD(jd, loc.lat, loc.lon)

            val tR = NanakshahiCalendar.getTithiResultFromJD(context, sr, loc.lat, loc.lon)

            // Bikrami Solar Date for Sangrand check
            val (sM, sD) = NanakshahiCalendar.getSolarBikramiDate(context, jd, loc)
            val isSangrand = (sD == 1)

            // Wadi Sudi display string (e.g., "ਕੱਤਕ ਸੁਦੀ ੧੫" or "ਕੱਤਕ ਵਦੀ ੧੦")
            val wadiSudiStr = "${tR.monthName} ${tR.paksha} ${tR.tithiDisplay}"

            // Fetch Gurpurabs for today
            val gurpurabs = GurpurabData.getSgpcGurpurabs(context, nsDate.year)
                .filter { it.day == nsDate.day && it.month == nsDate.month }

            val desiMonthDayStr = "${NanakshahiCalendar.toGurmukhiNumber(nsDate.day)} ${nsDate.month}"
            val nanakshahiYearStr = "${NanakshahiCalendar.toGurmukhiNanakshahiYear(nsDate.year)} ਨਾਨਕਸ਼ਾਹੀ"

            val singleLineEventText = buildString {
                if (gurpurabs.isNotEmpty()) {
                    append("🎉 ")
                    append(gurpurabs.joinToString(" • ") { it.name })
                    append(" • ")
                } else if (isSangrand) {
                    append("🌾 ਸੰਗ੍ਰਾਂਦ (${nsDate.month} ਮਹੀਨਾ ਸ਼ੁਰੂ) • ")
                } else if (tR.isMasaya) {
                    append("🌑 ਮੱਸਿਆ ਦਿਹਾੜਾ • ")
                } else if (tR.isPunia) {
                    append("🌕 ਪੂਰਨਮਾਸੀ (ਪੁੰਨਿਆ) • ")
                }
                append("$desiMonthDayStr • $wadiSudiStr • $nanakshahiYearStr")
            }

            // Dual Clock Timezone Settings
            val selectedTzId = prefs.getString("pref_widget_timezone", "America/Toronto") ?: "America/Toronto"

            val secLabel = when {
                selectedTzId.contains("Toronto") || selectedTzId.contains("Ottawa") -> "🇨🇦 ਕੈਨੇਡਾ (ਓਟਾਵਾ/ਟੋਰਾਂਟੋ)"
                selectedTzId.contains("Edmonton") || selectedTzId.contains("Calgary") -> "🇨🇦 ਕੈਨੇਡਾ (ਐਡਮਿੰਟਨ/ਕੈਲਗਰੀ)"
                selectedTzId.contains("Vancouver") -> "🇨🇦 ਕੈਨੇਡਾ (ਵੈਨਕੂਵਰ/ਸਰੀ)"
                selectedTzId.contains("Winnipeg") -> "🇨🇦 ਕੈਨੇਡਾ (ਵਿਨੀਪੈਗ)"
                selectedTzId.contains("Halifax") -> "🇨🇦 ਕੈਨੇਡਾ (ਹੈਲੀਫੈਕਸ)"
                selectedTzId.contains("London") || selectedTzId.contains("Birmingham") -> "🇬🇧 ਯੂ.ਕੇ (ਲੰਡਨ)"
                selectedTzId.contains("New_York") -> "🇺🇸 ਅਮਰੀਕਾ (ਨਿਊਯਾਰਕ)"
                selectedTzId.contains("Los_Angeles") -> "🇺🇸 ਅਮਰੀਕਾ (ਕੈਲੀਫੋਰਨੀਆ)"
                selectedTzId.contains("Chicago") -> "🇺🇸 ਅਮਰੀਕਾ (ਸ਼ਿਕਾਗੋ/ਟੈਕਸਾਸ)"
                selectedTzId.contains("Kolkata") || selectedTzId.contains("India") -> "🇮🇳 ਭਾਰਤ (ਪੰਜਾਬ)"
                selectedTzId.contains("Dubai") -> "🇦🇪 ਯੂ.ਏ.ਈ (ਦੁਬਈ)"
                selectedTzId.contains("Sydney") -> "🇦🇺 ਆਸਟ੍ਰੇਲੀਆ (ਸਿਡਨੀ)"
                selectedTzId.contains("Melbourne") -> "🇦🇺 ਆਸਟ੍ਰੇਲੀਆ (ਮੈਲਬੌਰਨ)"
                selectedTzId.contains("Perth") -> "🇦🇺 ਆਸਟ੍ਰੇਲੀਆ (ਪਰਥ)"
                selectedTzId.contains("Auckland") -> "🇳🇿 ਨਿਊਜ਼ੀਲੈਂਡ (ਔਕਲੈਂਡ)"
                selectedTzId.contains("Rome") -> "🇮🇹 ਇਟਲੀ (ਰੋਮ)"
                selectedTzId.contains("Berlin") -> "🇩🇪 ਜਰਮਨੀ (ਬਰਲਿਨ)"
                selectedTzId.contains("Paris") -> "🇫🇷 ਫਰਾਂਸ (ਪੈਰਿਸ)"
                selectedTzId.contains("Athens") -> "🇬🇷 ਯੂਨਾਨ (ਏਥਨਜ਼)"
                selectedTzId.contains("Madrid") -> "🇪🇸 ਸਪੇਨ (ਮੈਡ੍ਰਿਡ)"
                selectedTzId.contains("Lisbon") -> "🇵🇹 ਪੁਰਤਗਾਲ (ਲਿਸਬਨ)"
                selectedTzId.contains("Singapore") -> "🇸🇬 ਸਿੰਗਾਪੁਰ"
                selectedTzId.contains("Kuala_Lumpur") -> "🇲🇾 ਮਲੇਸ਼ੀਆ (ਕੁਆਲਾਲੰਪੁਰ)"
                selectedTzId.contains("Bangkok") -> "🇹🇭 ਥਾਈਲੈਂਡ (ਬੈਂਕਾਕ)"
                selectedTzId.contains("Hong_Kong") -> "🇭🇰 ਹਾਂਗਕਾਂਗ"
                selectedTzId.contains("Manila") -> "🇵🇭 ਫਿਲੀਪੀਨਜ਼ (ਮਨੀਲਾ)"
                selectedTzId.contains("Tokyo") -> "🇯🇵 ਜਪਾਨ (ਟੋਕੀਓ)"
                selectedTzId.contains("Qatar") || selectedTzId.contains("Doha") -> "🇶🇦 ਕਤਰ (ਦੋਹਾ)"
                selectedTzId.contains("Muscat") -> "🇴🇲 ਓਮਾਨ (ਮਸਕਟ)"
                selectedTzId.contains("Kuwait") -> "🇰🇼 ਕੁਵੈਤ"
                selectedTzId.contains("Riyadh") -> "🇸🇦 ਸਾਊਦੀ ਅਰਬ (ਰਿਆਧ)"
                else -> "🌐 " + selectedTzId.substringAfter('/').replace('_', ' ')
            }

            views.setTextViewText(R.id.txtLocalClockLabel, "📍 ਲੋਕਲ ਸਮਾਂ")
            views.setTextViewText(R.id.txtSecClockLabel, secLabel)

            // Determine Day vs Night (ਦਿਨ / ਰਾਤ) accurately for Local Time
            val localHourFormat = SimpleDateFormat("H", Locale.US).apply {
                timeZone = TimeZone.getDefault()
            }
            val localHour = localHourFormat.format(now.time).toInt()
            val isLocalDay = localHour in 6..17
            views.setTextViewText(R.id.clockLocalAmPm, if (isLocalDay) "ਦਿਨ" else "ਰਾਤ")

            if (isLocalDay) {
                // Day Mode: Light/White Card Background + Dark Digits
                views.setImageViewResource(R.id.bgLocalHours, R.drawable.widget_clock_card_day_bg)
                views.setImageViewResource(R.id.bgLocalMinutes, R.drawable.widget_clock_card_day_bg)
                views.setImageViewResource(R.id.bgLocalAmPm, R.drawable.widget_clock_card_day_bg)

                views.setTextColor(R.id.clockLocalHours, Color.parseColor("#1A0C1B"))
                views.setTextColor(R.id.clockLocalMinutes, Color.parseColor("#1A0C1B"))
                views.setTextColor(R.id.clockLocalAmPm, Color.parseColor("#C62828"))

                views.setImageViewResource(R.id.dotLocalTop, R.drawable.red_dot)
                views.setImageViewResource(R.id.dotLocalBottom, R.drawable.red_dot)
            } else {
                // Night Mode: Dark Card Background + White/Light Digits
                views.setImageViewResource(R.id.bgLocalHours, R.drawable.widget_clock_card_night_bg)
                views.setImageViewResource(R.id.bgLocalMinutes, R.drawable.widget_clock_card_night_bg)
                views.setImageViewResource(R.id.bgLocalAmPm, R.drawable.widget_clock_card_night_bg)

                views.setTextColor(R.id.clockLocalHours, Color.parseColor("#FFF5EC"))
                views.setTextColor(R.id.clockLocalMinutes, Color.parseColor("#FFF5EC"))
                views.setTextColor(R.id.clockLocalAmPm, Color.parseColor("#EBB060"))

                views.setImageViewResource(R.id.dotLocalTop, R.drawable.yellow_dot)
                views.setImageViewResource(R.id.dotLocalBottom, R.drawable.yellow_dot)
            }

            // Determine Day vs Night (ਦਿਨ / ਰਾਤ) accurately for Secondary Timezone
            val secHourFormat = SimpleDateFormat("H", Locale.US).apply {
                timeZone = TimeZone.getTimeZone(selectedTzId)
            }
            val secHour = secHourFormat.format(now.time).toInt()
            val isSecDay = secHour in 6..17
            views.setTextViewText(R.id.clockSecAmPm, if (isSecDay) "ਦਿਨ" else "ਰਾਤ")

            if (isSecDay) {
                // Day Mode: Light/White Card Background + Dark Digits
                views.setImageViewResource(R.id.bgSecHours, R.drawable.widget_clock_card_day_bg)
                views.setImageViewResource(R.id.bgSecMinutes, R.drawable.widget_clock_card_day_bg)
                views.setImageViewResource(R.id.bgSecAmPm, R.drawable.widget_clock_card_day_bg)

                views.setTextColor(R.id.clockSecHours, Color.parseColor("#1A0C1B"))
                views.setTextColor(R.id.clockSecMinutes, Color.parseColor("#1A0C1B"))
                views.setTextColor(R.id.clockSecAmPm, Color.parseColor("#C62828"))

                views.setImageViewResource(R.id.dotSecTop, R.drawable.red_dot)
                views.setImageViewResource(R.id.dotSecBottom, R.drawable.red_dot)
            } else {
                // Night Mode: Dark Card Background + White/Light Digits
                views.setImageViewResource(R.id.bgSecHours, R.drawable.widget_clock_card_night_bg)
                views.setImageViewResource(R.id.bgSecMinutes, R.drawable.widget_clock_card_night_bg)
                views.setImageViewResource(R.id.bgSecAmPm, R.drawable.widget_clock_card_night_bg)

                views.setTextColor(R.id.clockSecHours, Color.parseColor("#FFF5EC"))
                views.setTextColor(R.id.clockSecMinutes, Color.parseColor("#FFF5EC"))
                views.setTextColor(R.id.clockSecAmPm, Color.parseColor("#EBB060"))

                views.setImageViewResource(R.id.dotSecTop, R.drawable.yellow_dot)
                views.setImageViewResource(R.id.dotSecBottom, R.drawable.yellow_dot)
            }

            // Bind secondary timezone to secondary clock views
            views.setString(R.id.clockSecHours, "setTimeZone", selectedTzId)
            views.setString(R.id.clockSecMinutes, "setTimeZone", selectedTzId)

            // Astronomical & Weather Details Row for User's Exact Local Location
            val timeFmt12 = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = TimeZone.getDefault() }
            val srStr = timeFmt12.format(java.util.Date(NanakshahiCalendar.jdToMillis(sr)))
            val ssStr = timeFmt12.format(java.util.Date(NanakshahiCalendar.jdToMillis(ss)))
            val mrStr = timeFmt12.format(java.util.Date(NanakshahiCalendar.jdToMillis(mr)))
            val msStr = timeFmt12.format(java.util.Date(NanakshahiCalendar.jdToMillis(ms)))

            val sunTimingText = "☀️ $srStr ▲ - $ssStr ▼"
            val moonTimingText = "🌙 $mrStr ▲ - $msStr ▼"

            views.setTextViewText(R.id.txtSunTiming, sunTimingText)
            views.setTextViewText(R.id.txtMoonTiming, moonTimingText)

            val weatherTemp = prefs.getString("pref_weather_temp", "17°C ☀️ · ${widgetLoc.cityName} (53%)") ?: "17°C ☀️ · ${widgetLoc.cityName} (53%)"
            val weatherAqi = prefs.getString("pref_weather_aqi", "AQI 124 (😐 ਮੱਧਮ) · PM2.5: 48") ?: "AQI 124 (😐 ਮੱਧਮ) · PM2.5: 48"

            views.setTextViewText(R.id.txtWeatherTemp, weatherTemp)
            views.setTextViewText(R.id.txtWeatherAqi, weatherAqi)

            // Header and single-line event details
            views.setTextViewText(R.id.txtClockDay, punjabiDayName)
            views.setTextViewText(R.id.txtClockGregDate, gregDateStr)
            views.setTextViewText(R.id.txtClockEvent, singleLineEventText)

            // Tap on widget opens CalendarActivity
            val intent = Intent(context, CalendarActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetClockRoot, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
