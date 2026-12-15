package com.fieldix.app.licensing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.fieldix.app.LightText
import com.fieldix.app.MenuText
import com.fieldix.app.MineralGreen
import com.fieldix.app.Navy
import com.fieldix.app.ScreenHeader
import com.fieldix.app.SecondaryText
import com.fieldix.app.SectionTitle
import com.fieldix.app.SettingsCard
import com.fieldix.app.SubtleText

@Composable
fun LicenseScreen(
    status: LicenseStatus,
    onActivate: (String) -> String?,
    onBack: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var deviceId by remember { mutableStateOf("") }
    val context = LocalContext.current
    LaunchedEffect(Unit) { deviceId = LicenseManager.getDeviceId(context) }

    Column(
        Modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ScreenHeader("مدیریت لایسنس", "وضعیت و فعال‌سازی FIELDIX", onBack)
        SettingsCard {
            Text(
                when {
                    status.isValid -> "وضعیت: لایسنس فعال"
                    status.isTrial -> "وضعیت: دوره آزمایشی"
                    else -> "وضعیت: نیازمند فعال‌سازی"
                },
                color = MineralGreen,
                fontWeight = FontWeight.Bold
            )
            Text(status.message, color = LightText)
            if (status.isTrial) {
                Text("پایان دوره آزمایشی: ${java.text.DateFormat.getDateInstance().format(java.util.Date(status.trialEndsAt))}", color = LightText)
            }
            if (status.isValid) {
                Text("شناسه لایسنس: ${status.licenseId}", color = LightText)
                Text("ویرایش: ${status.edition}", color = LightText)
                Text(if (status.expiresAt == 0L) "اعتبار: دائمی" else "اعتبار تا: ${java.text.DateFormat.getDateInstance().format(java.util.Date(status.expiresAt))}", color = LightText)
            }
        }
        SectionTitle("شناسه این دستگاه")
        SettingsCard {
            SelectionContainer {
                Text(deviceId, color = MineralGreen, fontSize = 13.sp)
            }
        }
        SectionTitle("فعال‌سازی")
        OutlinedTextField(
            value = code,
            onValueChange = { code = it; feedback = "" },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("کد لایسنس") },
            placeholder = { Text("کد دریافتی را وارد کنید") },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MenuText, unfocusedTextColor = MenuText,
                focusedBorderColor = MineralGreen, unfocusedBorderColor = SubtleText,
                focusedLabelColor = MineralGreen, unfocusedLabelColor = SubtleText,
                unfocusedPlaceholderColor = SubtleText, focusedPlaceholderColor = SubtleText,
                cursorColor = MineralGreen
            )
        )
        Button(
            onClick = { feedback = onActivate(code) ?: "لایسنس با موفقیت فعال شد." },
            enabled = code.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("فعال‌سازی") }
        if (feedback.isNotBlank()) Text(feedback, color = MineralGreen)
        Text(
            "برای صدور کد، شناسه دستگاه را برای مالک نرم‌افزار ارسال کنید. فعال‌سازی پس از دریافت کد امضاشده، بدون اینترنت نیز قابل بررسی است.",
            color = SubtleText,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
    }
}
