package com.liquidglass.vncalendar.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidglass.vncalendar.data.ScheduleEvent
import com.liquidglass.vncalendar.data.WidgetBgPreset
import com.liquidglass.vncalendar.data.WidgetTextMode
import com.liquidglass.vncalendar.ui.components.LiquidAmbientBackground
import com.liquidglass.vncalendar.ui.components.LiquidGlassCard
import com.liquidglass.vncalendar.ui.components.LiquidGlassPill
import com.liquidglass.vncalendar.widget.LockScreenLiveCard
import com.liquidglass.vncalendar.widget.WidgetBackgroundRenderer
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun LiquidGlassDashboardScreen(viewModel: DashboardViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val zoneId = remember { ZoneId.of("Asia/Ho_Chi_Minh") }

    var activeTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshEvents()
        if (granted) {
            Toast.makeText(context, "Đã đồng bộ lịch trên máy", Toast.LENGTH_SHORT).show()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setLockScreenCardEnabled(true)
            Toast.makeText(context, "Đã bật thẻ Âm lịch ngoài Màn hình khóa!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Cần cấp quyền thông báo để hiện trên Màn hình khóa", Toast.LENGTH_SHORT).show()
        }
    }

    val isDark = state.isDarkMode
    val primaryText = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val secondaryText = if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
    val accentCyan = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0284C7)
    val accentAmber = if (isDark) Color(0xFFFDE68A) else Color(0xFFD97706)

    LiquidAmbientBackground(isDark = isDark) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(vietnameseGreeting(state.now.hour), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = secondaryText)
                        Text(
                            text = if (activeTab == 0) "Hôm nay của bạn" else "Studio Widget",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryText
                        )
                    }

                    LiquidGlassPill(isDark = isDark, onClick = { viewModel.toggleTheme() }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Đổi giao diện",
                                tint = primaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isDark) "Sáng" else "Tối", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = primaryText)
                        }
                    }
                }

                if (activeTab == 0) {
                    CalendarHomeContent(
                        state = state,
                        zoneId = zoneId,
                        isDark = isDark,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        accentCyan = accentCyan,
                        accentAmber = accentAmber,
                        onSyncCalendar = { calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
                        onOpenAddDialog = { showAddDialog = true },
                        onDeleteLocalEvent = { viewModel.deleteLocalEvent(it) },
                        onToggleLockCard = {
                            val nextEnabled = !state.widgetStyle.lockScreenCardEnabled
                            if (!nextEnabled) {
                                viewModel.setLockScreenCardEnabled(false)
                            } else if (LockScreenLiveCard.hasNotificationPermission(context)) {
                                viewModel.setLockScreenCardEnabled(true)
                                Toast.makeText(context, "Đã bật thẻ Âm lịch ngoài Màn hình khóa!", Toast.LENGTH_SHORT).show()
                            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                viewModel.setLockScreenCardEnabled(true)
                            }
                        }
                    )
                } else {
                    WidgetStudioContent(
                        state = state,
                        isDark = isDark,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        accentCyan = accentCyan,
                        onSelectPreset = { viewModel.updateWidgetPreset(it) },
                        onChangeOpacity = { viewModel.updateWidgetOpacity(it) },
                        onSelectTextMode = { viewModel.updateWidgetTextMode(it) },
                        onToggleLuminousEdge = { viewModel.toggleLuminousEdge() }
                    )
                }
            }

            LiquidGlassCard(
                isDark = isDark,
                cornerRadius = 99.dp,
                contentPadding = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 32.dp, vertical = 14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (activeTab == 0) accentCyan else null,
                        onClick = { activeTab = 0 }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Today, contentDescription = null, tint = primaryText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lịch & Sự kiện", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                        }
                    }

                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (activeTab == 1) accentCyan else null,
                        onClick = { activeTab = 1 }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = primaryText, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nền Widget", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddEventDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, daysOffset, hour, minute, loc ->
                viewModel.addLocalEvent(title, daysOffset, hour, minute, loc)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun CalendarHomeContent(
    state: DashboardUiState,
    zoneId: ZoneId,
    isDark: Boolean,
    primaryText: Color,
    secondaryText: Color,
    accentCyan: Color,
    accentAmber: Color,
    onSyncCalendar: () -> Unit,
    onOpenAddDialog: () -> Unit,
    onDeleteLocalEvent: (String) -> Unit,
    onToggleLockCard: () -> Unit
) {
    LiquidGlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = state.now.format(DateTimeFormatter.ofPattern("HH:mm")),
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-1.5).sp,
                        color = primaryText
                    )
                    Text(
                        text = state.now.format(DateTimeFormatter.ofPattern(":ss")),
                        fontSize = 20.sp,
                        color = secondaryText,
                        modifier = Modifier.padding(bottom = 10.dp, start = 4.dp)
                    )
                }

                LiquidGlassPill(isDark = isDark, accentColor = accentCyan) {
                    Text("UTC+7 VN", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                }
            }

            Text(
                text = "${vietnameseWeekday(state.now.dayOfWeek)}, ${state.now.dayOfMonth} tháng ${state.now.monthValue}, ${state.now.year}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = primaryText
            )

            HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentAmber.copy(alpha = if (isDark) 0.22f else 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.NightsStay, contentDescription = "Lịch Âm", tint = accentAmber, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("ÂM LỊCH VIỆT NAM", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = secondaryText)
                    Text("${state.lunarDate.formattedDate} • Năm ${state.lunarDate.yearCanChi}", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                    Text("Ngày ${state.lunarDate.dayCanChi} • Tháng ${state.lunarDate.monthCanChi}", fontSize = 12.sp, color = secondaryText)
                }
            }

            state.lunarDate.specialLabel?.let { label ->
                LiquidGlassPill(isDark = isDark, accentColor = accentAmber) {
                    Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                }
            }
        }
    }

    // Thẻ bật hiển thị ngoài Màn hình khóa (giải pháp cho ColorOS 17)
    LiquidGlassCard(isDark = isDark, cornerRadius = 24.dp, contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = accentCyan, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Hiện trên Màn hình khóa", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                    Text("Hiển thị Âm lịch & sự kiện dạng thẻ thông báo trên Lock Screen ColorOS 17", fontSize = 11.sp, color = secondaryText)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            LiquidGlassPill(
                isDark = isDark,
                accentColor = if (state.widgetStyle.lockScreenCardEnabled) accentCyan else null,
                onClick = onToggleLockCard
            ) {
                Text(
                    text = if (state.widgetStyle.lockScreenCardEnabled) "ĐANG BẬT" else "BẬT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )
            }
        }
    }

    LiquidGlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = accentCyan, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("LỊCH SẮP TỚI", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, color = secondaryText)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!state.hasCalendarPermission) {
                        LiquidGlassPill(isDark = isDark, accentColor = accentCyan, onClick = onSyncCalendar) {
                            Text("Đồng bộ lịch", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                        }
                    }

                    LiquidGlassPill(isDark = isDark, onClick = onOpenAddDialog) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Add, contentDescription = "Thêm lịch", tint = primaryText, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Thêm", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                        }
                    }
                }
            }

            if (state.upcomingEvents.isEmpty()) {
                Text(
                    text = "Chưa có sự kiện nào trong 14 ngày tới. Nhấn 'Thêm' hoặc 'Đồng bộ lịch' để hiển thị.",
                    fontSize = 13.sp,
                    color = secondaryText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                val today = state.now.toLocalDate()
                state.upcomingEvents.take(10).forEachIndexed { idx, event ->
                    EventRow(
                        event = event,
                        today = today,
                        zoneId = zoneId,
                        isDark = isDark,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        accentColor = if (event.isLocal) accentAmber else accentCyan,
                        onDelete = if (event.isLocal) { { onDeleteLocalEvent(event.id) } } else null
                    )
                    if (idx < state.upcomingEvents.take(10).lastIndex) {
                        HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.06f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetStudioContent(
    state: DashboardUiState,
    isDark: Boolean,
    primaryText: Color,
    secondaryText: Color,
    accentCyan: Color,
    onSelectPreset: (WidgetBgPreset) -> Unit,
    onChangeOpacity: (Int) -> Unit,
    onSelectTextMode: (WidgetTextMode) -> Unit,
    onToggleLuminousEdge: () -> Unit
) {
    val context = LocalContext.current
    val style = state.widgetStyle
    var sampleWallpaperIdx by remember { mutableIntStateOf(0) }

    val sampleWallpapers = listOf(
        "Cầu vồng" to Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF8B5CF6), Color(0xFFF43F5E))),
        "Nền tối" to Brush.horizontalGradient(listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF0F172A))),
        "Nền sáng" to Brush.horizontalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE0F2FE), Color(0xFFFEF3C7))),
        "Hoàng hôn" to Brush.horizontalGradient(listOf(Color(0xFFFB7185), Color(0xFFF97316), Color(0xFFFACC15)))
    )

    val previewBmp = remember(style) {
        WidgetBackgroundRenderer.renderBackgroundBitmap(context, style, widthPx = 560, heightPx = 210, cornerRadiusPx = 46f)
    }
    val previewPalette = remember(style) {
        WidgetBackgroundRenderer.textPaletteFor(context, style)
    }

    LiquidGlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("XEM TRƯỚC TRÊN CÁC HÌNH NỀN KHÁC NHAU", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = secondaryText)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(sampleWallpapers[sampleWallpaperIdx].second)
                    .padding(10.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Xem trước nền widget",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.now.format(DateTimeFormatter.ofPattern("HH:mm")),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Light,
                            color = Color(previewPalette.primaryColor)
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${vietnameseWeekday(state.now.dayOfWeek)}, ${state.now.dayOfMonth}/${state.now.monthValue}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(previewPalette.primaryColor)
                            )
                            Text(
                                text = "ÂL: ${state.lunarDate.formattedDate}",
                                fontSize = 11.5.sp,
                                color = Color(previewPalette.lunarAccentColor)
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                sampleWallpapers.forEachIndexed { idx, (name, _) ->
                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (sampleWallpaperIdx == idx) accentCyan else null,
                        modifier = Modifier.weight(1f),
                        onClick = { sampleWallpaperIdx = idx }
                    ) {
                        Text(name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = primaryText, maxLines = 1)
                    }
                }
            }
        }
    }

    LiquidGlassCard(isDark = isDark, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("CHẤT LIỆU KÍNH COLOROS 17", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = secondaryText)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(WidgetBgPreset.DYNAMIC_WALLPAPER, WidgetBgPreset.DARK_LUMINOUS).forEach { p ->
                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (style.preset == p) accentCyan else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectPreset(p) }
                    ) {
                        Text(p.labelVi, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = primaryText, maxLines = 1)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(WidgetBgPreset.FROSTED_LIGHT, WidgetBgPreset.SMOKED_MIST, WidgetBgPreset.CLEAR_GLASS).forEach { p ->
                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (style.preset == p) accentCyan else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectPreset(p) }
                    ) {
                        Text(p.labelVi, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = primaryText, maxLines = 1)
                    }
                }
            }

            HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f))

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Độ đậm nền kính", fontSize = 12.5.sp, color = secondaryText)
                    Text("${style.opacityPercent}%", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                }
                Slider(
                    value = style.opacityPercent.toFloat(),
                    onValueChange = { onChangeOpacity(it.toInt()) },
                    valueRange = 0f..90f
                )
            }

            Text("MÀU CHỮ TRÊN WIDGET", fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = secondaryText)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WidgetTextMode.entries.forEach { mode ->
                    LiquidGlassPill(
                        isDark = isDark,
                        accentColor = if (style.textMode == mode) accentCyan else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTextMode(mode) }
                    ) {
                        Text(mode.labelVi, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = primaryText)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hiệu ứng Luminous Glow", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = primaryText)
                    Text("Ánh sáng khuếch tán nhẹ và viền kính phản xạ", fontSize = 11.sp, color = secondaryText)
                }
                LiquidGlassPill(
                    isDark = isDark,
                    accentColor = if (style.luminousEdge) accentCyan else null,
                    onClick = onToggleLuminousEdge
                ) {
                    Text(if (style.luminousEdge) "BẬT" else "TẮT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = primaryText)
                }
            }
        }
    }
}

@Composable
private fun EventRow(
    event: ScheduleEvent,
    today: LocalDate,
    zoneId: ZoneId,
    isDark: Boolean,
    primaryText: Color,
    secondaryText: Color,
    accentColor: Color,
    onDelete: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(4.dp).height(38.dp).clip(RoundedCornerShape(4.dp)).background(accentColor))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(event.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = buildString {
                    append("${event.formattedShortDate(zoneId)} • ${event.formattedTime(zoneId)}")
                    if (!event.location.isNullOrBlank()) append(" • ${event.location}")
                },
                fontSize = 12.sp,
                color = secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        LiquidGlassPill(isDark = isDark) {
            Text(event.relativeDayLabel(today, zoneId), fontSize = 11.sp, fontWeight = FontWeight.Medium, color = primaryText)
        }
        if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Xóa sự kiện", tint = secondaryText, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun AddEventDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, daysFromToday: Long, hour: Int, minute: Int, location: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var daysOffset by remember { mutableLongStateOf(0L) }
    var hour by remember { mutableIntStateOf(9) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm lịch sắp tới") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tên sự kiện") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Địa điểm / Ghi chú (tuỳ chọn)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Ngày: " + when (daysOffset) { 0L -> "Hôm nay"; 1L -> "Ngày mai"; else -> "+$daysOffset ngày" })
                    Row {
                        TextButton(onClick = { if (daysOffset > 0) daysOffset-- }) { Text("-1 ngày") }
                        TextButton(onClick = { daysOffset++ }) { Text("+1 ngày") }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Giờ: %02d:00".format(hour))
                    Row {
                        TextButton(onClick = { hour = (hour + 23) % 24 }) { Text("-1 giờ") }
                        TextButton(onClick = { hour = (hour + 1) % 24 }) { Text("+1 giờ") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(title, daysOffset, hour, 0, location) }, enabled = title.isNotBlank()) { Text("Lưu") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

private fun vietnameseWeekday(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "Thứ Hai"
    DayOfWeek.TUESDAY -> "Thứ Ba"
    DayOfWeek.WEDNESDAY -> "Thứ Tư"
    DayOfWeek.THURSDAY -> "Thứ Năm"
    DayOfWeek.FRIDAY -> "Thứ Sáu"
    DayOfWeek.SATURDAY -> "Thứ Bảy"
    DayOfWeek.SUNDAY -> "Chủ Nhật"
}

private fun vietnameseGreeting(hour: Int): String = when (hour) {
    in 5..10 -> "Chào buổi sáng"
    in 11..13 -> "Chào buổi trưa"
    in 14..17 -> "Chào buổi chiều"
    else -> "Chào buổi tối"
}
