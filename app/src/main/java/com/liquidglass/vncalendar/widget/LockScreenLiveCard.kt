package com.liquidglass.vncalendar.widget

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.liquidglass.vncalendar.MainActivity
import com.liquidglass.vncalendar.R
import com.liquidglass.vncalendar.data.ScheduleRepository
import com.liquidglass.vncalendar.data.VietnameseLunarCalendar
import com.liquidglass.vncalendar.data.WidgetStyleRepository
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Thẻ thông báo cố định trên Màn hình khóa (VISIBILITY_PUBLIC):
 * Hiển thị Dương lịch + Âm lịch Việt Nam + Lịch sắp tới trực tiếp ngoài Lock Screen ColorOS 17
 * mà không bị launcher chặn như widget bên thứ ba.
 */
object LockScreenLiveCard {

    private const val CHANNEL_ID = "lich_kinh_lock_screen_card"
    private const val NOTIFICATION_ID = 1701

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sync(context: Context) {
        val style = WidgetStyleRepository(context).load()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (!style.lockScreenCardEnabled || !hasNotificationPermission(context)) {
            manager.cancel(NOTIFICATION_ID)
            return
        }

        ensureChannel(manager)

        val zoneId = ZoneId.of("Asia/Ho_Chi_Minh")
        val now = ZonedDateTime.now(zoneId)
        val today = now.toLocalDate()
        val lunar = VietnameseLunarCalendar.convertSolarToLunar(today.dayOfMonth, today.monthValue, today.year)
        val nextEvent = ScheduleRepository(context).loadUpcomingEvents().firstOrNull()

        val title = buildString {
            append("${LiquidGlassWidgetProvider.weekdayShort(now.dayOfWeek)}, %02d/%02d".format(today.dayOfMonth, today.monthValue))
            append(" • ÂL ${lunar.compactDate} (${lunar.yearCanChi})")
            lunar.specialLabel?.let { append(" • $it") }
        }

        val detail = if (nextEvent != null) {
            "Sắp tới: ${nextEvent.relativeDayLabel(today, zoneId)} ${nextEvent.formattedTime(zoneId)} — ${nextEvent.title}"
        } else {
            "Ngày ${lunar.dayCanChi} • Tháng ${lunar.monthCanChi}"
        }

        val openPending = PendingIntent.getActivity(
            context,
            3001,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val refreshPending = PendingIntent.getBroadcast(
            context,
            3002,
            Intent(context, LiquidGlassWidgetProvider::class.java).apply {
                action = LiquidGlassWidgetProvider.ACTION_REFRESH
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lock_calendar)
            .setContentTitle(title)
            .setContentText(detail)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$detail\nNgày ${lunar.dayCanChi} • Tháng ${lunar.monthCanChi}"))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(openPending)
            .addAction(0, "Làm mới", refreshPending)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun ensureChannel(manager: NotificationManager) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Thẻ Lịch Âm Màn Hình Khóa",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Hiển thị ngày Âm lịch và sự kiện sắp tới trên màn hình khóa."
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }
}
