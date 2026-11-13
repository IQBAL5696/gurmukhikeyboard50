package com.iqbal.gurmukhikeyboard50

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.util.Calendar

object GurpurabNotificationManager {
    const val CHANNEL_ID = "nanakshahi_gurpurab_events"
    const val NOTIFICATION_ID = 2001
    const val ACTION_SHOW_GURPURAB = "com.iqbal.gurmukhikeyboard50.SHOW_GURPURAB_NOTIFICATION"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "ਨਾਨਕਸ਼ਾਹੀ ਗੁਰਪੁਰਬ ਤੇ ਦਿਹਾੜੇ (Nanakshahi Events)"
            val descriptionText = "ਰੋਜ਼ਾਨਾ ਗੁਰਪੁਰਬ, ਸੰਗ੍ਰਾਂਦ, ਮੱਸਿਆ ਅਤੇ ਥਿਤੀ ਨੋਟੀਫਿਕੇਸ਼ਨ"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showTodayEventNotification(context: Context) {
        createNotificationChannel(context)

        val now = Calendar.getInstance()
        val d = now.get(Calendar.DAY_OF_MONTH)
        val m = now.get(Calendar.MONTH) + 1
        val y = NanakshahiCalendar.getAstronomicalYear(now)

        val loc = NanakshahiCalendar.LocationConfig.AMRITSAR
        val jd = NanakshahiCalendar.julianDayFromFields(y, m, d.toDouble())
        val sr = NanakshahiCalendar.calculateSunriseJD(jd, loc.lat, loc.lon)

        val nsDate = NanakshahiCalendar.getNanakshahiDate(context, d, m, y)
        val tR = NanakshahiCalendar.getTithiResultFromJD(context, sr, loc.lat, loc.lon)
        val (sM, sD) = NanakshahiCalendar.getSolarBikramiDate(context, jd, loc)
        val wd = NanakshahiCalendar.getWeekdayFromJD(jd)

        val isSangrand = (sD == 1)
        val wadiSudiStr = "${tR.monthName} ${tR.paksha} ${tR.tithiDisplay}"

        val gurpurabs = GurpurabData.getSgpcGurpurabs(context, nsDate.year)
            .filter { it.day == nsDate.day && it.month == nsDate.month }

        var notifTitle: String
        var notifText: String

        when {
            gurpurabs.isNotEmpty() -> {
                val names = gurpurabs.joinToString(" • ") { it.name }
                notifTitle = "🎉 ਅੱਜ ਦਾ ਗੁਰਪੁਰਬ / ਦਿਹਾੜਾ"
                notifText = "$names ($wadiSudiStr)"
            }
            isSangrand -> {
                notifTitle = "🌾 ਅੱਜ ਸੰਗ੍ਰਾਂਦ ਹੈ (${nsDate.month} ਮਹੀਨਾ ਸ਼ੁਰੂ)"
                notifText = "${NanakshahiCalendar.toGurmukhiNumber(nsDate.day)} ${nsDate.month}, $wadiSudiStr"
            }
            tR.isMasaya -> {
                notifTitle = "🌑 ਅੱਜ ਮੱਸਿਆ ਦਾ ਦਿਹਾੜਾ ਹੈ"
                notifText = "$wadiSudiStr • ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ ${NanakshahiCalendar.toGurmukhiNanakshahiYear(nsDate.year)}"
            }
            tR.isPunia -> {
                notifTitle = "🌕 ਅੱਜ ਪੂਰਨਮਾਸੀ (ਪੁੰਨਿਆ) ਹੈ"
                notifText = "$wadiSudiStr • ਨਾਨਕਸ਼ਾਹੀ ਸੰਮਤ ${NanakshahiCalendar.toGurmukhiNanakshahiYear(nsDate.year)}"
            }
            else -> {
                val gurmukhiDayStr = NanakshahiCalendar.toGurmukhiNumber(nsDate.day)
                val weekdayStr = NanakshahiCalendar.weekdayNamePunjabi(wd)
                notifTitle = "📅 ਅੱਜ ਦੀ ਨਾਨਕਸ਼ਾਹੀ ਤਾਰੀਖ: $gurmukhiDayStr ${nsDate.month}"
                notifText = "$wadiSudiStr ($weekdayStr, $d ${nsDate.month})"
            }
        }

        val activityIntent = Intent(context, CalendarActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calender)
            .setContentTitle(notifTitle)
            .setContentText(notifText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(notifText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }

    fun scheduleDailyNotification(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, GurpurabNotificationReceiver::class.java).apply {
            action = ACTION_SHOW_GURPURAB
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7) // 7:00 AM morning
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
