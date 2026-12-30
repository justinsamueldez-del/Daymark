package com.daymark.app.ui

import android.app.Activity
import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.core.view.WindowCompat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.builditcode.glass.BackdropFilter
import com.builditcode.glass.LocalBackdropLayerManager
import com.builditcode.glass.glassBorder
import com.builditcode.glass.layeredBackdropCapture
import com.builditcode.glass.layeredBackdropSource
import com.builditcode.glass.rememberBackdropManager
import com.daymark.app.data.DayRecord
import com.daymark.app.data.DaymarkExporter
import com.daymark.app.data.DaymarkRepository
import com.daymark.app.data.DaymarkSettings
import com.daymark.app.data.PRESENT
import com.daymark.app.data.ABSENT
import com.daymark.app.widget.DaymarkWidget
import java.time.LocalDate

private enum class DaymarkTab { TODAY, CALENDAR, LOGBOOK, INSIGHTS, SETTINGS }

@Composable
fun DaymarkApp() {
    val context = LocalContext.current
    val repository = remember(context) { DaymarkRepository(context) }
    var revision by remember { mutableIntStateOf(0) }
    var settings by remember { mutableStateOf(repository.settings()) }
    val records = remember(revision) { repository.records() }
    val todayRecord = remember(revision) { repository.record(LocalDate.now()) }
    var tab by remember { mutableStateOf(DaymarkTab.TODAY) }
    var previousTab by remember { mutableStateOf(DaymarkTab.TODAY) }
    var editingDate by remember { mutableStateOf<LocalDate?>(null) }

    val csvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val ok = DaymarkExporter.writeCsv(context, uri, repository.records())
            Toast.makeText(context, if (ok) "CSV exported" else "Could not export CSV", Toast.LENGTH_SHORT).show()
        }
    }
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            val ok = DaymarkExporter.writePdf(context, uri, repository.records())
            Toast.makeText(context, if (ok) "PDF exported" else "Could not export PDF", Toast.LENGTH_SHORT).show()
        }
    }

    fun saveSettings(next: DaymarkSettings) {
        settings = next
        repository.saveSettings(next)
        revision++
    }

    fun saveRecord(date: LocalDate, status: String?, note: String) {
        if (status == null && note.isBlank()) repository.remove(date)
        else if (status != null) repository.save(DayRecord(date, status, note.trim()))
        revision++
        DaymarkWidget.refresh(context)
        editingDate = null
    }

    fun openDatePicker(initial: LocalDate = LocalDate.now().minusDays(1)) {
        val start = if (initial.isAfter(LocalDate.now())) LocalDate.now() else initial
        DatePickerDialog(
            context,
            { _, year, month, day -> editingDate = LocalDate.of(year, month + 1, day) },
            start.year,
            start.monthValue - 1,
            start.dayOfMonth
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }

    val backdropManager = rememberBackdropManager(defaultScaleFactor = 0.42f, defaultDebounceMs = 32L)
    CompositionLocalProvider(LocalBackdropLayerManager provides backdropManager) {
        DaymarkTheme(settings) { palette ->
            val haptics = LocalHapticFeedback.current
            val view = LocalView.current
            SideEffect {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    window.statusBarColor = palette.background.toArgb()
                    window.navigationBarColor = palette.background.toArgb()
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = !palette.isDark
                    insetsController.isAppearanceLightNavigationBars = !palette.isDark
                }
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(palette.background, palette.backgroundAlt, palette.background)))
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .layeredBackdropSource(BACKDROP_LAYER)
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        DaymarkTopBar(
                            tab = tab,
                            palette = palette,
                            onSettings = {
                                previousTab = tab
                                tab = DaymarkTab.SETTINGS
                            },
                            onBack = { tab = previousTab },
                            onAdd = { openDatePicker() }
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                                .padding(top = 10.dp, bottom = 8.dp)
                        ) {
                            AnimatedContent(
                                targetState = tab,
                                modifier = Modifier.fillMaxSize(),
                                label = "daymark-screen-transition",
                                transitionSpec = {
                                    when (settings.motion) {
                                        "REDUCED" -> fadeIn(tween(100)) togetherWith fadeOut(tween(80))
                                        "SMOOTH" -> (slideInHorizontally(tween(340)) { it / 10 } + fadeIn(tween(280))) togetherWith
                                            (slideOutHorizontally(tween(280)) { -it / 10 } + fadeOut(tween(220)))
                                        else -> (slideInHorizontally(spring(stiffness = 420f)) { it / 8 } + fadeIn(tween(180))) togetherWith
                                            (slideOutHorizontally(spring(stiffness = 520f)) { -it / 8 } + fadeOut(tween(130)))
                                    }
                                }
                            ) { destination ->
                                when (destination) {
                                    DaymarkTab.TODAY -> HomeScreen(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        records = records,
                                        todayRecord = todayRecord,
                                        palette = palette,
                                        radius = settings.radius,
                                        onMarkPresent = {
                                            if (settings.haptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            saveRecord(LocalDate.now(), PRESENT, todayRecord?.note.orEmpty())
                                        },
                                        onMarkAbsent = {
                                            if (settings.haptics) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            saveRecord(LocalDate.now(), ABSENT, todayRecord?.note.orEmpty())
                                        },
                                        onAddPrevious = { openDatePicker() },
                                        onEditToday = { editingDate = LocalDate.now() }
                                    )
                                    DaymarkTab.CALENDAR -> CalendarScreen(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        records = records,
                                        palette = palette,
                                        radius = settings.radius,
                                        onSelectDate = { editingDate = it }
                                    )
                                    DaymarkTab.LOGBOOK -> LogbookScreen(
                                        modifier = Modifier.fillMaxSize(),
                                        records = records,
                                        palette = palette,
                                        radius = settings.radius,
                                        onEdit = { editingDate = it }
                                    )
                                    DaymarkTab.INSIGHTS -> InsightsScreen(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        records = records,
                                        palette = palette,
                                        radius = settings.radius
                                    )
                                    DaymarkTab.SETTINGS -> SettingsScreen(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                                        settings = settings,
                                        palette = palette,
                                        radius = settings.radius,
                                        onChange = ::saveSettings,
                                        onExportCsv = { csvLauncher.launch("daymark-logbook.csv") },
                                        onExportPdf = { pdfLauncher.launch("daymark-logbook.pdf") },
                                        onReset = { saveSettings(DaymarkSettings()) }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(84.dp))
                    }
                }

                if (tab != DaymarkTab.SETTINGS) {
                    DaymarkBottomNavigation(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 18.dp, vertical = 9.dp),
                        selected = tab,
                        settings = settings,
                        palette = palette,
                        onSelect = {
                            if (settings.haptics) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            tab = it
                        }
                    )
                }
            }
            editingDate?.let { date ->
                val existing = remember(revision, date) { repository.record(date) }
                RecordEditorDialog(
                    date = date,
                    initial = existing,
                    palette = palette,
                    onDismiss = { editingDate = null },
                    onSave = { status, note -> saveRecord(date, status, note) },
                    onRemove = { saveRecord(date, null, "") }
                )
            }
        }
    }
}

@Composable
private fun DaymarkTopBar(
    tab: DaymarkTab,
    palette: DaymarkPalette,
    onSettings: () -> Unit,
    onBack: () -> Unit,
    onAdd: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent), contentAlignment = Alignment.Center) {
                Text("D", color = Color(0xFF10201D), fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("DAYMARK", color = palette.text, fontSize = 12.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.Bold)
                Text("PERSONAL LOGBOOK", color = palette.muted, fontSize = 8.sp, letterSpacing = 1.2.sp)
            }
        }
        when (tab) {
            DaymarkTab.SETTINGS -> SmallIconAction(Icons.Outlined.ArrowBack, "Back", palette, onBack)
            DaymarkTab.CALENDAR -> SmallIconAction(Icons.Outlined.Add, "Add date", palette, onAdd)
            else -> SmallIconAction(Icons.Outlined.Settings, "Settings", palette, onSettings)
        }
    }
}

@Composable
private fun DaymarkBottomNavigation(
    modifier: Modifier,
    selected: DaymarkTab,
    settings: DaymarkSettings,
    palette: DaymarkPalette,
    onSelect: (DaymarkTab) -> Unit
) {
    val tabs = listOf(
        Triple(DaymarkTab.TODAY, Icons.Outlined.Home, "Today"),
        Triple(DaymarkTab.CALENDAR, Icons.Outlined.CalendarMonth, "Calendar"),
        Triple(DaymarkTab.LOGBOOK, Icons.Outlined.AutoStories, "Logbook"),
        Triple(DaymarkTab.INSIGHTS, Icons.Outlined.Insights, "Insights")
    )
    val shape = RoundedCornerShape(settings.radius.dp)
    val targetIndex = tabs.indexOfFirst { it.first == selected }.coerceAtLeast(0)
    val filter = remember(settings.refraction, settings.blur, palette.accent, settings.radius) {
        BackdropFilter.Glass(
            shape = shape,
            blurRadiusIntensity = settings.blur,
            refraction = settings.refraction,
            dispersion = 0.10f,
            edge = 0.24f,
            tint = palette.surface.copy(alpha = if (palette.isDark) 0.10f else 0.16f)
        )
    }

    BoxWithConstraints(modifier.widthIn(max = 430.dp).fillMaxWidth().height(76.dp)) {
        val slotWidth = maxWidth / tabs.size
        val activeWidth = when (settings.navStyle) {
            "COMPACT" -> 46.dp
            "FLUID" -> 78.dp
            else -> 88.dp
        }
        val navMotion = when (settings.motion) {
            "REDUCED" -> tween(80)
            "SMOOTH" -> tween(300)
            else -> spring(dampingRatio = 0.72f, stiffness = 420f)
        }
        val width by animateDpAsState(
            targetValue = minOf(activeWidth, slotWidth - 10.dp),
            animationSpec = navMotion,
            label = "nav-indicator-width"
        )
        val offset by animateDpAsState(
            targetValue = slotWidth * targetIndex + (slotWidth - width) / 2,
            animationSpec = navMotion,
            label = "nav-indicator-position"
        )
        val glassModifier = if (settings.glassEnabled) {
            Modifier
                .glassBorder(shape = shape, borderColor = Color.White.copy(alpha = 0.70f), borderWidth = 1.dp, gapSize = 0.14f, softness = 0.045f)
                .layeredBackdropCapture(layerName = BACKDROP_LAYER, shape = shape, filter = filter)
                .clip(shape)
        } else {
            Modifier.clip(shape).background(palette.surface.copy(alpha = 0.96f)).border(1.dp, palette.border, shape)
        }
        Box(Modifier.fillMaxSize().then(glassModifier)) {
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(vertical = 10.dp)
                    .width(width)
                    .height(54.dp)
                    .offset(x = offset)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = if (settings.glassEnabled) 0.21f else 0.95f))
                    .border(1.dp, palette.accent.copy(alpha = 0.38f), CircleShape)
                    .animateContentSize()
            )
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                tabs.forEach { (tab, icon, label) ->
                    val active = tab == selected
                    Box(
                        Modifier.weight(1f).fillMaxSize().clickable { onSelect(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(icon, contentDescription = label, tint = if (active) palette.accent else palette.muted, modifier = Modifier.size(20.dp))
                            AnimatedVisibility(visible = active && settings.navStyle != "COMPACT") {
                                Row {
                                    Spacer(Modifier.width(7.dp))
                                    Text(label, color = palette.text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordEditorDialog(
    date: LocalDate,
    initial: DayRecord?,
    palette: DaymarkPalette,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onRemove: () -> Unit
) {
    var status by remember(date, initial) { mutableStateOf(initial?.status ?: PRESENT) }
    var note by remember(date, initial) { mutableStateOf(initial?.note.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Attendance entry", color = palette.text, fontWeight = FontWeight.SemiBold)
                Text(date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")), color = palette.muted, fontSize = 12.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CapsuleAction("Present", palette, Modifier.weight(1f), active = status == PRESENT) { status = PRESENT }
                    CapsuleAction("Absent", palette, Modifier.weight(1f), active = status == ABSENT) { status = ABSENT }
                }
                Text("Training notes", color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 600) note = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    placeholder = { Text("What did you work on or learn?", fontSize = 12.sp) },
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(status, note) }) { Text("Save", color = palette.accent) }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (initial != null) TextButton(onClick = onRemove) { Text("Remove", color = palette.coral) }
                TextButton(onClick = onDismiss) { Text("Cancel", color = palette.muted) }
            }
        }
    )
}

private const val BACKDROP_LAYER = "daymark-scene"
