package com.daymark.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daymark.app.data.ABSENT
import com.daymark.app.data.DayRecord
import com.daymark.app.data.DaymarkSettings
import com.daymark.app.data.PRESENT
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    records: List<DayRecord>,
    todayRecord: DayRecord?,
    palette: DaymarkPalette,
    radius: Int,
    onMarkPresent: () -> Unit,
    onMarkAbsent: () -> Unit,
    onAddPrevious: () -> Unit,
    onEditToday: () -> Unit
) {
    val present = records.count { it.status == PRESENT }
    val absent = records.count { it.status == ABSENT }
    val total = present + absent
    val rate = if (total == 0) 0 else (present * 100 / total)
    val today = LocalDate.now()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(17.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Eyebrow("Personal training logbook  /  Daymark", palette)
            Text("Make each day\ncount.", color = palette.text, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold)
            Text(today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")), color = palette.muted, fontSize = 13.sp)
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Eyebrow("Today's attendance", palette)
                Text("TODAY", color = palette.accent, fontSize = 9.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                when (todayRecord?.status) {
                    PRESENT -> "You're present."
                    ABSENT -> "Marked absent."
                    else -> "Not marked yet"
                },
                color = if (todayRecord?.status == PRESENT) palette.accent else palette.text,
                fontSize = 25.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CapsuleAction("Present", palette, Modifier.weight(1f), active = true, onClick = onMarkPresent)
                CapsuleAction("Absent", palette, Modifier.weight(1f), onClick = onMarkAbsent)
            }
            if (todayRecord != null) {
                Text(
                    if (todayRecord.note.isBlank()) "Tap to edit today's entry" else todayRecord.note,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surfaceRaised.copy(alpha = 0.65f))
                        .clickable(onClick = onEditToday)
                        .padding(12.dp),
                    color = palette.muted,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text("You can add a training note after marking attendance.", color = palette.muted, fontSize = 11.sp)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricTile("Present", present.toString(), "days recorded", palette.accent, palette, Modifier.weight(1f))
            MetricTile("Absent", absent.toString(), "days recorded", palette.coral, palette, Modifier.weight(1f))
            MetricTile("Rate", "$rate%", "of marked days", palette.text, palette, Modifier.weight(1f))
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Text("Missed a previous day?", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text("Add or correct an earlier date in your logbook. You can choose any date up to today.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            CapsuleAction("Add previous attendance", palette, Modifier.fillMaxWidth(), onClick = onAddPrevious)
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Eyebrow("Your logbook", palette)
            Text("Every entry stays on this device.", color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("Add short notes about what you worked on or learned during training. Export your record whenever you need it.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    records: List<DayRecord>,
    palette: DaymarkPalette,
    radius: Int,
    onSelectDate: (LocalDate) -> Unit
) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    val byDate = records.associateBy { it.date }
    val offset = month.atDay(1).dayOfWeek.value % 7
    val cells = buildList<LocalDate?> {
        repeat(offset) { add(null) }
        for (day in 1..month.lengthOfMonth()) add(month.atDay(day))
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Eyebrow("Your attendance map", palette)
            Text("Calendar", color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Text("Select a date to add or edit an entry.", color = palette.muted, fontSize = 13.sp)
        }
        DaymarkPanel(palette = palette, radius = radius) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                CapsuleAction("‹", palette, onClick = { month = month.minusMonths(1) })
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                CapsuleAction("›", palette, onClick = { month = month.plusMonths(1) })
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    Box(Modifier.weight(1f).height(34.dp), contentAlignment = Alignment.Center) {
                        Text(it, color = palette.muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(Modifier.weight(1f).height(48.dp))
                        } else {
                            val record = byDate[date]
                            CalendarDay(
                                date = date,
                                record = record,
                                palette = palette,
                                modifier = Modifier.weight(1f),
                                enabled = !date.isAfter(LocalDate.now()),
                                onClick = { onSelectDate(date) }
                            )
                        }
                    }
                    repeat(7 - week.size) { Spacer(Modifier.weight(1f).height(48.dp)) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendDot("Present", palette.accent, palette)
                LegendDot("Absent", palette.coral, palette)
                LegendDot("Unmarked", palette.muted.copy(alpha = 0.5f), palette)
            }
        }
        val monthRecords = records.filter { YearMonth.from(it.date) == month }
        DaymarkPanel(palette = palette, radius = radius) {
            Eyebrow("Selected month", palette)
            InfoLine("Present", monthRecords.count { it.status == PRESENT }.toString(), palette)
            InfoLine("Absent", monthRecords.count { it.status == ABSENT }.toString(), palette)
            InfoLine("Marked days", monthRecords.size.toString(), palette)
        }
    }
}

@Composable
private fun CalendarDay(
    date: LocalDate,
    record: DayRecord?,
    palette: DaymarkPalette,
    modifier: Modifier,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tint = when (record?.status) {
        PRESENT -> palette.accent
        ABSENT -> palette.coral
        else -> Color.Transparent
    }
    Column(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (record != null) tint.copy(alpha = 0.13f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(date.dayOfMonth.toString(), color = if (enabled) palette.text else palette.muted.copy(alpha = 0.35f), fontSize = 12.sp, fontWeight = if (record != null) FontWeight.Bold else FontWeight.Normal)
        Box(Modifier.size(5.dp).background(if (record == null) Color.Transparent else tint, CircleShape))
    }
}

@Composable
private fun LegendDot(label: String, tint: Color, palette: DaymarkPalette) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(7.dp).background(tint, CircleShape))
        Text(label, color = palette.muted, fontSize = 10.sp)
    }
}

@Composable
fun LogbookScreen(
    modifier: Modifier = Modifier,
    records: List<DayRecord>,
    palette: DaymarkPalette,
    radius: Int,
    onEdit: (LocalDate) -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Eyebrow("Your record", palette)
            Text("Logbook", color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Text("Tap any day to correct attendance or update notes.", color = palette.muted, fontSize = 13.sp)
        }
        if (records.isEmpty()) {
            DaymarkPanel(palette = palette, radius = radius) {
                Text("Your logbook starts here.", color = palette.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text("Mark today or add a previous date. Your entries will appear here.", color = palette.muted, fontSize = 13.sp, lineHeight = 19.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(records, key = { it.date.toString() }) { record ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.surface.copy(alpha = 0.88f))
                            .clickable { onEdit(record.date) }
                            .padding(15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(record.date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")), color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(record.note.ifBlank { "No training note added" }, color = palette.muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        StatusLabel(record.status, palette)
                    }
                }
            }
        }
    }
}

@Composable
fun InsightsScreen(modifier: Modifier = Modifier, records: List<DayRecord>, palette: DaymarkPalette, radius: Int) {
    val present = records.count { it.status == PRESENT }
    val absent = records.count { it.status == ABSENT }
    val total = present + absent
    val rate = if (total == 0) 0 else present * 100 / total
    val thisMonth = records.filter { YearMonth.from(it.date) == YearMonth.now() }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Eyebrow("Your progress", palette)
            Text("Insights", color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Text("A simple view of the days you've recorded.", color = palette.muted, fontSize = 13.sp)
        }
        DaymarkPanel(palette = palette, radius = radius) {
            Eyebrow("Attendance rate", palette)
            Text("$rate%", color = palette.accent, fontSize = 48.sp, fontWeight = FontWeight.SemiBold)
            Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(palette.surfaceRaised)) {
                Box(Modifier.fillMaxWidth(rate / 100f).height(9.dp).clip(CircleShape).background(palette.accent))
            }
            Text("Present days divided by all marked days.", color = palette.muted, fontSize = 11.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricTile("Present", present.toString(), "total days", palette.accent, palette, Modifier.weight(1f))
            MetricTile("Absent", absent.toString(), "total days", palette.coral, palette, Modifier.weight(1f))
            MetricTile("Tracked", total.toString(), "marked days", palette.text, palette, Modifier.weight(1f))
        }
        DaymarkPanel(palette = palette, radius = radius) {
            Eyebrow("This month", palette)
            InfoLine("Present", thisMonth.count { it.status == PRESENT }.toString(), palette)
            InfoLine("Absent", thisMonth.count { it.status == ABSENT }.toString(), palette)
            InfoLine("Total marked", thisMonth.size.toString(), palette)
        }
        Text("The percentage uses only dates marked Present or Absent. Unmarked dates are not counted.", color = palette.muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settings: DaymarkSettings,
    palette: DaymarkPalette,
    radius: Int,
    onChange: (DaymarkSettings) -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit,
    onReset: () -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Eyebrow("Make it yours", palette)
            Text("Appearance", color = palette.text, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
            Text("Tune the feel, colour and movement of Daymark.", color = palette.muted, fontSize = 13.sp)
        }

        DaymarkPanel(palette = palette, radius = radius) {
            SettingChoices("Theme", listOf("DARK" to "Dark", "LIGHT" to "Light", "SYSTEM" to "System"), settings.theme, palette) { onChange(settings.copy(theme = it)) }
            Spacer(Modifier.height(5.dp))
            SettingChoices("Accent colour", listOf("MINT" to "Mint", "BLUE" to "Blue", "VIOLET" to "Violet", "AMBER" to "Amber", "ROSE" to "Rose"), settings.accent, palette) { onChange(settings.copy(accent = it)) }
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Text("Navigation", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            SettingChoices("Indicator style", listOf("MORPH" to "Morph", "FLUID" to "Fluid", "COMPACT" to "Compact"), settings.navStyle, palette) { onChange(settings.copy(navStyle = it)) }
            SettingChoices("Motion", listOf("SPRING" to "Spring", "SMOOTH" to "Smooth", "REDUCED" to "Reduced"), settings.motion, palette) { onChange(settings.copy(motion = it)) }
            SettingSwitch("Haptic feedback", "Small feedback when you mark attendance or switch tabs.", settings.haptics, palette) { onChange(settings.copy(haptics = it)) }
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Text("Liquid glass", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("Live refraction is used on the floating navigation capsule. Older devices use the library's compatible fallback.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            SettingSwitch("Enable live glass", "Turn the refractive navigation material on or off.", settings.glassEnabled, palette) { onChange(settings.copy(glassEnabled = it)) }
            Text("Refraction  ·  ${(settings.refraction * 100).toInt()}%", color = palette.text, fontSize = 12.sp)
            Slider(value = settings.refraction, onValueChange = { onChange(settings.copy(refraction = it)) }, valueRange = 0.04f..0.34f)
            Text("Backdrop blur  ·  ${settings.blur.toInt()}", color = palette.text, fontSize = 12.sp)
            Slider(value = settings.blur, onValueChange = { onChange(settings.copy(blur = it)) }, valueRange = 0f..6f)
            Text("Capsule roundness  ·  ${settings.radius} dp", color = palette.text, fontSize = 12.sp)
            Slider(value = settings.radius.toFloat(), onValueChange = { onChange(settings.copy(radius = it.toInt())) }, valueRange = 18f..38f, steps = 9)
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Text("Your data", color = palette.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text("Attendance and notes are stored locally on this device. Export a copy whenever you need it.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                CapsuleAction("Export CSV", palette, Modifier.weight(1f), onClick = onExportCsv)
                CapsuleAction("Export PDF", palette, Modifier.weight(1f), onClick = onExportPdf)
            }
            CapsuleAction("Reset appearance", palette, Modifier.fillMaxWidth(), onClick = onReset)
        }

        DaymarkPanel(palette = palette, radius = radius) {
            Text("Home-screen widget", color = palette.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Long-press an empty space on your Android home screen, open Widgets, then add Daymark Attendance. Its Mark Present button works without opening the app.", color = palette.muted, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun SettingChoices(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    palette: DaymarkPalette,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        options.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { (value, label) ->
                    val active = value == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(if (active) palette.accent else palette.surfaceRaised)
                            .clickable { onSelect(value) }
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (active) Color(0xFF10201D) else palette.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: DaymarkPalette,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = palette.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = palette.muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
