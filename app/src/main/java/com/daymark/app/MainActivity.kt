package com.daymark.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Ink = Color(0xFF090E18)
private val Mint = Color(0xFF9AE8D2)
private val Muted = Color(0xFF9BA8BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DaymarkScreen() }
    }
}

@Composable
fun DaymarkScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val today = AttendanceStore.today()
    val status = remember(refresh) { AttendanceStore.get(context, today) }
    val all = remember(refresh) { AttendanceStore.all(context).toSortedMap(compareByDescending { it }) }
    val present = all.values.count { it == "PRESENT" }
    val absent = all.values.count { it == "ABSENT" }
    val total = present + absent
    val percent = if (total == 0) 0 else (present * 100 / total)

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Color(0xFF182235), primary = Mint,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.linearGradient(listOf(Color(0xFF101A2A), Ink, Color(0xFF142B32)))
            )
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("DAYMARK", color = Mint, fontSize = 12.sp, letterSpacing = 4.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Your days,\naccounted for.", color = Color.White, fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(7.dp))
                    Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")), color = Muted, fontSize = 13.sp)
                }
                item {
                    GlassCard {
                        Text("TODAY'S ATTENDANCE", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (status == "PRESENT") "Present ✓" else if (status == "ABSENT") "Absent" else "Not marked yet",
                            color = if (status == "PRESENT") Mint else Color.White,
                            fontSize = 25.sp, fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { AttendanceStore.set(context, today, "PRESENT"); refresh++ },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Ink)
                            ) { Text("Present", fontWeight = FontWeight.Bold) }
                            OutlinedButton(
                                onClick = { AttendanceStore.set(context, today, "ABSENT"); refresh++ },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) { Text("Absent") }
                        }
                        TextButton(
                            onClick = { AttendanceStore.set(context, today, "UNMARKED"); refresh++ },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Clear today's entry", color = Muted, fontSize = 12.sp) }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("PRESENT", present.toString(), Mint, Modifier.weight(1f))
                        StatCard("ABSENT", absent.toString(), Color(0xFFFFA7A7), Modifier.weight(1f))
                        StatCard("RATE", "$percent%", Color.White, Modifier.weight(1f))
                    }
                }
                item {
                    Text("Recent logbook", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    Text("Your saved daily records", color = Muted, fontSize = 12.sp)
                }
                if (all.isEmpty()) {
                    item {
                        GlassCard {
                            Text("Your logbook is empty.", color = Color.White, fontWeight = FontWeight.Medium)
                            Text("Mark today's attendance to create your first entry.", color = Muted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(all.entries.toList()) { entry ->
                        GlassCard {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        runCatching { LocalDate.parse(entry.key).format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")) }.getOrDefault(entry.key),
                                        color = Color.White, fontWeight = FontWeight.Medium
                                    )
                                    Text(entry.key, color = Muted, fontSize = 11.sp)
                                }
                                Text(
                                    if (entry.value == "PRESENT") "PRESENT" else "ABSENT",
                                    color = if (entry.value == "PRESENT") Mint else Color(0xFFFFA7A7),
                                    fontSize = 11.sp, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(8.dp))
                                var expanded by remember { mutableStateOf(false) }
                                Box {
                                    TextButton(onClick = { expanded = true }) { Text("Edit", color = Muted) }
                                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                        DropdownMenuItem(text = { Text("Present") }, onClick = {
                                            AttendanceStore.set(context, entry.key, "PRESENT"); refresh++; expanded = false
                                        })
                                        DropdownMenuItem(text = { Text("Absent") }, onClick = {
                                            AttendanceStore.set(context, entry.key, "ABSENT"); refresh++; expanded = false
                                        })
                                        DropdownMenuItem(text = { Text("Unmark") }, onClick = {
                                            AttendanceStore.set(context, entry.key, "UNMARKED"); refresh++; expanded = false
                                        })
                                    }
                                }
                            }
                        }
                    }
                }
                item { Text("Stored locally on this device • Daymark v1.0", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 12.dp)) }
            }
        }
    }
}

@Composable
private fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(Color(0xCC26354A), Color(0xAA172334))),
                RoundedCornerShape(25.dp)
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content
    )
}

@Composable
private fun StatCard(label: String, value: String, valueColor: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xAA202D40), RoundedCornerShape(20.dp))
            .padding(13.dp)
    ) {
        Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        Spacer(Modifier.height(7.dp))
        Text(value, color = valueColor, fontSize = 23.sp, fontWeight = FontWeight.Bold)
    }
}
