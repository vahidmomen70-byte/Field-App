package com.fieldix.app.licensing

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import com.fieldix.app.FieldixHeader
import com.fieldix.app.FieldixPanel
import com.fieldix.app.FieldixPrimary
import com.fieldix.app.fieldixColors
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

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

    val p = fieldixColors
    Column(Modifier.fillMaxSize()) {
        FieldixHeader("مدیریت لایسنس", subtitle = "FIELDIX", onBack = onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FieldixPanel {
                Text(
                    when {
                        status.isValid -> "وضعیت: لایسنس فعال"
                        status.isTrial -> "وضعیت: دوره آزمایشی"
                        else -> "وضعیت: نیازمند فعال‌سازی"
                    },
                    color = if (status.isValid || status.isTrial) p.accent else p.error,
                    fontWeight = FontWeight.Bold
                )
                Text(status.message, color = p.text)
                if (status.isTrial) {
                    Text("پایان دوره آزمایشی: ${java.text.DateFormat.getDateInstance().format(java.util.Date(status.trialEndsAt))}", color = p.text)
                }
                if (status.isValid) {
                    Text("شناسه لایسنس: ${status.licenseId}", color = p.text)
                    Text("ویرایش: ${status.edition}", color = p.text)
                    Text(if (status.expiresAt == 0L) "اعتبار: دائمی" else "اعتبار تا: ${java.text.DateFormat.getDateInstance().format(java.util.Date(status.expiresAt))}", color = p.text)
                }
            }
            FieldixPanel {
                Text("شناسه این دستگاه", color = p.text, fontWeight = FontWeight.SemiBold)
                SelectionContainer {
                    Text(deviceId, color = p.accent, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; feedback = "" },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("کد لایسنس") },
                    placeholder = { Text("کد دریافتی را وارد کنید") },
                    minLines = 3,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                )
                FieldixPrimary(
                    label = "فعال‌سازی", icon = Icons.Outlined.Lock,
                    onClick = { feedback = onActivate(code) ?: "لایسنس با موفقیت فعال شد." },
                    enabled = code.isNotBlank()
                )
                if (feedback.isNotBlank()) Text(feedback, color = p.text, fontSize = 13.sp)
            }
            Text(
                "برای صدور کد، شناسه دستگاه را برای مالک نرم‌افزار ارسال کنید. فعال‌سازی پس از دریافت کد امضاشده، بدون اینترنت نیز قابل بررسی است.",
                color = p.muted, fontSize = 12.sp
            )
        }
    }
}
