package com.fieldix.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF111820)
private val CardSurface = Color(0xFF202D38)
private val MineralGreen = Color(0xFF8ED7B5)
private val LightText = Color(0xFFF2F5F7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = MineralGreen,
                background = Navy,
                surface = CardSurface,
                onPrimary = Navy,
                onBackground = LightText,
                onSurface = LightText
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

@Composable
private fun FieldixApp() {
    var page by rememberSaveable { mutableStateOf("home") }
    var selected by rememberSaveable { mutableStateOf("") }
    Surface(Modifier.fillMaxSize(), color = Navy) {
        when (page) {
            "about" -> AboutScreen { page = "home" }
            "recorded" -> PlaceholderScreen(
                "نقاط ثبت‌شده",
                "فهرست نقاط برداشت‌شده، جست‌وجو و ویرایش اطلاعات در مرحله بعد تکمیل می‌شود."
            ) { page = "home" }
            "section" -> PlaceholderScreen(
                selected,
                "فرم این بخش در مرحله بعد مطابق ساختار تأییدشده FIELDIX پیاده‌سازی می‌شود."
            ) { page = "home" }
            else -> HomeScreen(
                onSection = { selected = it; page = "section" },
                onRecorded = { page = "recorded" },
                onAbout = { page = "about" }
            )
        }
    }
}

@Composable
private fun HomeScreen(
    onSection: (String) -> Unit,
    onRecorded: () -> Unit,
    onAbout: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Navy).padding(20.dp)) {
        Text("FIELDIX", color = MineralGreen, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("سامانه ثبت اطلاعات صحرایی زمین‌شناسی", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Text("بخش‌های برداشت", color = LightText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sections) { section ->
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
        Button(onClick = onRecorded, modifier = Modifier.fillMaxWidth()) {
            Text("نقاط ثبت‌شده")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth()) {
            Text("درباره نرم‌افزار و سازنده")
        }
    }
}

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
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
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
