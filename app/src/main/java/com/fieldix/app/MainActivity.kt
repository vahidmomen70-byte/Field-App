package com.fieldix.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private val Navy = Color(0xFF111820)
private val CardSurface = Color(0xFF202D38)
private val MineralGreen = Color(0xFF8ED7B5)
private val LightText = Color(0xFFF2F5F7)
private const val PREFS = "fieldix_local_data"
private const val POINTS_KEY = "wp_points"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = MineralGreen, background = Navy, surface = CardSurface,
                onPrimary = Navy, onBackground = LightText, onSurface = LightText
            )) { FieldixApp() }
        }
    }
}

private data class Section(val name: String, val detail: String)
private val sections = listOf(
    Section("WP & CS", "نقاط برداشت و مختصات"),
    Section("Lithology", "سنگ‌شناسی و تماس‌ها"),
    Section("MIN & ALT", "کانی‌سازی و دگرسانی"),
    Section("Structural", "ساختارهای زمین‌شناسی"),
    Section("Fault", "اطلاعات گسل‌ها"),
    Section("SMP & DESC", "نمونه‌ها و توضیحات")
)

private data class Waypoint(
    val number: String, val date: String, val geologist: String,
    val profile: String, val x: String, val y: String, val z: String
) {
    fun encode() = listOf(number, date, geologist, profile, x, y, z).joinToString("|")
    companion object {
        fun decode(value: String): Waypoint? {
            val p = value.split("|")
            if (p.size != 7) return null
            return Waypoint(p[0], p[1], p[2], p[3], p[4], p[5], p[6])
        }
    }
}

@Composable
private fun FieldixApp() {
    var page by rememberSaveable { mutableStateOf("home") }
    var selected by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    var points by remember { mutableStateOf(loadPoints(context)) }

    Surface(Modifier.fillMaxSize(), color = Navy) {
        when (page) {
            "about" -> AboutScreen { page = "home" }
            "recorded" -> RecordedPointsScreen(points, onBack = { page = "home" })
            "wp" -> WaypointScreen(
                onBack = { page = "home" },
                onSaved = { point ->
                    points = points + point
                    savePoints(context, points)
                }
            )
            "section" -> PlaceholderScreen(
                selected,
                "فرم این بخش در مرحله بعد مطابق ساختار تأییدشده FIELDIX پیاده‌سازی می‌شود."
            ) { page = "home" }
            else -> HomeScreen(
                onSection = {
                    if (it == "WP & CS") page = "wp"
                    else { selected = it; page = "section" }
                },
                onRecorded = { page = "recorded" },
                onAbout = { page = "about" }
            )
        }
    }
}

private fun loadPoints(context: Context): List<Waypoint> =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getStringSet(POINTS_KEY, emptySet())
        ?.mapNotNull { Waypoint.decode(it) }
        ?.sortedBy { it.number.toIntOrNull() ?: 0 }
        ?: emptyList()

private fun savePoints(context: Context, points: List<Waypoint>) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putStringSet(POINTS_KEY, points.map { it.encode() }.toSet())
        .apply()
}

@Composable
private fun HomeScreen(
    onSection: (String) -> Unit, onRecorded: () -> Unit, onAbout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy).padding(20.dp)) {
        Text("FIELDIX", color = MineralGreen, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("سامانه ثبت اطلاعات صحرایی زمین‌شناسی", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Text("بخش‌های برداشت", color = LightText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2), modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(sections) { section ->
                Card(
                    modifier = Modifier.fillMaxWidth().height(112.dp)
                        .clickable { onSection(section.name) },
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.Center) {
                        Text(section.name, color = MineralGreen, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(7.dp))
                        Text(section.detail, color = LightText, fontSize = 12.sp)
                    }
                }
            }
        }
        Button(onClick = onRecorded, modifier = Modifier.fillMaxWidth()) { Text("نقاط ثبت‌شده") }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth()) {
            Text("درباره نرم‌افزار و سازنده")
        }
    }
}

@Composable
private fun WaypointScreen(onBack: () -> Unit, onSaved: (Waypoint) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val workDate = remember { todayJalali() }
    val sameWorkDay = prefs.getString("work_date", "") == workDate
    var number by rememberSaveable {
        mutableStateOf(prefs.getInt("next_wpt", 1).toString().padStart(3, '0'))
    }
    var date by rememberSaveable { mutableStateOf(workDate) }
    var geologist by rememberSaveable {
        mutableStateOf(if (sameWorkDay) prefs.getString("geologist", "") ?: "" else "")
    }
    var profile by rememberSaveable {
        mutableStateOf(if (sameWorkDay) prefs.getString("profile_no", "") ?: "" else "")
    }
    var x by rememberSaveable { mutableStateOf("") }
    var y by rememberSaveable { mutableStateOf("") }
    var z by rememberSaveable { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Navy).padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("WP & CS", color = MineralGreen, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        Text("ثبت نقطه برداشت", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                InputField("WPT_NO", number, { number = it }, numeric = true)
                InputField("Date (شمسی)", date, { date = it })
                InputField("Geologist", geologist, { geologist = it })
                InputField("Profile_No", profile, { profile = it })
                Spacer(Modifier.height(6.dp))
                Text("مختصات UTM", color = MineralGreen, fontWeight = FontWeight.SemiBold)
                InputField("X_UTM", x, { x = it }, numeric = true)
                InputField("Y_UTM", y, { y = it }, numeric = true)
                InputField("Z_UTM", z, { z = it }, numeric = true)
                OutlinedButton(
                    onClick = { message = "دریافت خودکار مختصات پس از نهایی‌شدن Zone و Datum سیستم مختصات فعال می‌شود." },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("دریافت مختصات GPS") }
                if (message.isNotBlank()) {
                    Text(message, color = MineralGreen, fontSize = 12.sp)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val pointNo = number.toIntOrNull()
                        if (pointNo == null || geologist.isBlank() || profile.isBlank()) {
                            message = "شماره نقطه، نام زمین‌شناس و شماره پروفیل را کامل کنید."
                        } else {
                            val point = Waypoint(
                                number.padStart(3, '0'), date, geologist.trim(),
                                profile.trim(), x.trim(), y.trim(), z.trim()
                            )
                            onSaved(point)
                            prefs.edit()
                                .putString("work_date", workDate)
                                .putString("geologist", geologist.trim())
                                .putString("profile_no", profile.trim())
                                .putInt("next_wpt", pointNo + 1)
                                .apply()
                            number = (pointNo + 1).toString().padStart(3, '0')
                            x = ""; y = ""; z = ""
                            message = "نقطه ${point.number} ذخیره شد."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ثبت اطلاعات نقطه") }
            }
        }
        if (message.startsWith("نقطه")) {
            Text(message, color = MineralGreen, modifier = Modifier.padding(vertical = 6.dp))
        }
    }
}

@Composable
private fun InputField(
    label: String, value: String, onValueChange: (String) -> Unit, numeric: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MineralGreen,
            focusedLabelColor = MineralGreen,
            cursorColor = MineralGreen
        )
    )
}

@Composable
private fun RecordedPointsScreen(points: List<Waypoint>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Navy).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("نقاط ثبت‌شده", color = MineralGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        if (points.isEmpty()) {
            Text("هنوز نقطه‌ای ثبت نشده است.", color = LightText)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(points) { point ->
                    Card(colors = CardDefaults.cardColors(containerColor = CardSurface)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text("نقطه ${point.number}", color = MineralGreen, fontWeight = FontWeight.Bold)
                            Text("تاریخ: ${point.date}  |  پروفیل: ${point.profile}", color = LightText)
                            Text("زمین‌شناس: ${point.geologist}", color = Color.LightGray)
                            Text("X: ${point.x}   Y: ${point.y}   Z: ${point.z}", color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}

private fun todayJalali(): String {
    val c = Calendar.getInstance()
    val gy = c.get(Calendar.YEAR)
    val gm = c.get(Calendar.MONTH) + 1
    val gd = c.get(Calendar.DAY_OF_MONTH)
    val gDays = intArrayOf(0,31, if (isLeap(gy)) 29 else 28,31,30,31,30,31,31,30,31,30,31)
    var gy2 = gy - 1600
    var gm2 = gm - 1
    val gd2 = gd - 1
    var gDayNo = 365 * gy2 + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400
    for (i in 0 until gm2) gDayNo += gDays[i + 1]
    gDayNo += gd2
    var jDayNo = gDayNo - 79
    val jNp = jDayNo / 12053
    jDayNo %= 12053
    var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
    jDayNo %= 1461
    if (jDayNo >= 366) {
        jy += (jDayNo - 1) / 365
        jDayNo = (jDayNo - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (jDayNo < 186) {
        jm = 1 + jDayNo / 31
        jd = 1 + jDayNo % 31
    } else {
        jm = 7 + (jDayNo - 186) / 30
        jd = 1 + (jDayNo - 186) % 30
    }
    return "$jy/${jm.toString().padStart(2, '0')}/${jd.toString().padStart(2, '0')}"
}

private fun isLeap(year: Int): Boolean =
    year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)

@Composable
private fun AboutScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Navy).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("FIELDIX", color = MineralGreen, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Field Geology Data Collection System", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(32.dp))
        AboutRow("نوع سازنده", "شخص حقیقی")
        AboutRow("نام سازنده", "V.Momen")
        AboutRow("نام تجاری", "FIELDIX")
        AboutRow("ایمیل", "vahidmomen70@gmail.com")
        AboutRow("وب‌سایت", "تعریف نشده")
        Spacer(Modifier.weight(1f))
        Text("Designed & Developed by V.Momen", color = Color.LightGray, fontSize = 12.sp)
        Text("© FIELDIX – All Rights Reserved", color = Color.LightGray, fontSize = 11.sp)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("بازگشت") }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.LightGray)
        Text(value, color = LightText, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun PlaceholderScreen(title: String, detail: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Navy).padding(24.dp)) {
        Text(title, color = MineralGreen, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Text(detail, color = LightText, fontSize = 15.sp)
        Spacer(Modifier.weight(1f))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("بازگشت") }
    }
}
