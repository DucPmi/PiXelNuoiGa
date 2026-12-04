package com.liquidglass.vncalendar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liquidglass.vncalendar.data.LunarDate
import com.liquidglass.vncalendar.data.ScheduleEvent
import com.liquidglass.vncalendar.data.ScheduleRepository
import com.liquidglass.vncalendar.data.VietnameseLunarCalendar
import com.liquidglass.vncalendar.data.WidgetBgPreset
import com.liquidglass.vncalendar.data.WidgetStyleConfig
import com.liquidglass.vncalendar.data.WidgetStyleRepository
import com.liquidglass.vncalendar.data.WidgetTextMode
import com.liquidglass.vncalendar.widget.LiquidGlassWidgetProvider
import com.liquidglass.vncalendar.widget.LockScreenLiveCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class DashboardUiState(
    val now: ZonedDateTime,
    val lunarDate: LunarDate,
    val upcomingEvents: List<ScheduleEvent>,
    val hasCalendarPermission: Boolean,
    val isDarkMode: Boolean,
    val widgetStyle: WidgetStyleConfig
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val zoneId = ZoneId.of("Asia/Ho_Chi_Minh")
    private val scheduleRepository = ScheduleRepository(application)
    private val widgetStyleRepository = WidgetStyleRepository(application)

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        startClockTicker()
        LockScreenLiveCard.sync(application)
    }

    private fun buildInitialState(): DashboardUiState {
        val now = ZonedDateTime.now(zoneId)
        val today = now.toLocalDate()
        return DashboardUiState(
            now = now,
            lunarDate = VietnameseLunarCalendar.convertSolarToLunar(today.dayOfMonth, today.monthValue, today.year),
            upcomingEvents = scheduleRepository.loadUpcomingEvents(),
            hasCalendarPermission = scheduleRepository.hasCalendarPermission(),
            isDarkMode = true,
            widgetStyle = widgetStyleRepository.load()
        )
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val now = ZonedDateTime.now(zoneId)
                val today = now.toLocalDate()
                _uiState.update { current ->
                    val dateChanged = current.now.toLocalDate() != today
                    if (dateChanged) {
                        LiquidGlassWidgetProvider.updateAll(getApplication())
                    }
                    current.copy(
                        now = now,
                        lunarDate = if (dateChanged) {
                            VietnameseLunarCalendar.convertSolarToLunar(today.dayOfMonth, today.monthValue, today.year)
                        } else current.lunarDate
                    )
                }
            }
        }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun updateWidgetPreset(preset: WidgetBgPreset) {
        val defaultOpacity = when (preset) {
            WidgetBgPreset.DYNAMIC_WALLPAPER -> 58
            WidgetBgPreset.DARK_LUMINOUS -> 56
            WidgetBgPreset.FROSTED_LIGHT -> 68
            WidgetBgPreset.SMOKED_MIST -> 52
            WidgetBgPreset.CLEAR_GLASS -> 20
        }
        val next = _uiState.value.widgetStyle.copy(preset = preset, opacityPercent = defaultOpacity)
        applyWidgetStyle(next)
    }

    fun updateWidgetOpacity(opacityPercent: Int) {
        applyWidgetStyle(_uiState.value.widgetStyle.copy(opacityPercent = opacityPercent.coerceIn(0, 90)))
    }

    fun updateWidgetTextMode(mode: WidgetTextMode) {
        applyWidgetStyle(_uiState.value.widgetStyle.copy(textMode = mode))
    }

    fun toggleLuminousEdge() {
        val cur = _uiState.value.widgetStyle
        applyWidgetStyle(cur.copy(luminousEdge = !cur.luminousEdge))
    }

    fun setLockScreenCardEnabled(enabled: Boolean) {
        applyWidgetStyle(_uiState.value.widgetStyle.copy(lockScreenCardEnabled = enabled))
    }

    private fun applyWidgetStyle(config: WidgetStyleConfig) {
        widgetStyleRepository.save(config)
        _uiState.update { it.copy(widgetStyle = config) }
        LiquidGlassWidgetProvider.updateAll(getApplication())
    }

    fun refreshEvents() {
        _uiState.update {
            it.copy(
                hasCalendarPermission = scheduleRepository.hasCalendarPermission(),
                upcomingEvents = scheduleRepository.loadUpcomingEvents()
            )
        }
        LiquidGlassWidgetProvider.updateAll(getApplication())
    }

    fun addLocalEvent(title: String, daysFromToday: Long, hour: Int, minute: Int, location: String?) {
        if (title.isBlank()) return
        val targetDate = LocalDate.now(zoneId).plusDays(daysFromToday.coerceAtLeast(0))
        scheduleRepository.addLocalEvent(title, targetDate, hour, minute, location)
        refreshEvents()
    }

    fun deleteLocalEvent(eventId: String) {
        scheduleRepository.deleteLocalEvent(eventId)
        refreshEvents()
    }
}
