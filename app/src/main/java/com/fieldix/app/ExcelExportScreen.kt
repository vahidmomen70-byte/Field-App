package com.fieldix.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fieldix.app.data.FieldixDao
import com.fieldix.app.data.exportFieldixXls
import kotlinx.coroutines.launch

@Composable
fun ExcelExportScreen(dao: FieldixDao, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    val createDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                message = "در حال تهیه فایل Excel..."
                try {
                    exportFieldixXls(context, dao, uri)
                    message = "فایل Excel با موفقیت ذخیره شد."
                } catch (error: Exception) {
                    message = "تهیه خروجی ناموفق بود: ${error.localizedMessage ?: "خطای ناشناخته"}"
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Navy).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("خروجی Excel", "ذخیره اطلاعات برداشت‌شده به‌صورت فایل XLS", onBack)
        SettingsCard {
            Text(
                "خروجی شامل یک جدول یکپارچه FIELDIX است؛ هر نقطه در یک ردیف و تمام اطلاعات شش بخش در همان ردیف قرار می‌گیرند.",
                color = LightText, fontSize = 14.sp, lineHeight = 22.sp
            )
            Text(
                "فایل با فرمت واقعی Excel 97–2003 و پسوند .xls ساخته می‌شود. داده‌ها از پایگاه‌داده محلی خوانده می‌شوند و هیچ رکوردی حذف یا تغییر نمی‌کند.",
                color = SecondaryText, fontSize = 13.sp, lineHeight = 20.sp
            )
            Text(
                "ساختار خروجی: یک شیت FIELDIX با تمام ستون‌های اطلاعاتی؛ FID و Id نیز در خروجی حفظ می‌شوند.",
                color = SecondaryText, fontSize = 13.sp, lineHeight = 20.sp
            )
        }
        Button(
            onClick = { createDocument.launch("FIELDIX_Export.xls") },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (busy) "در حال آماده‌سازی..." else "ساخت و ذخیره فایل XLS")
        }
        if (message.isNotBlank()) Text(message, color = MineralGreen, fontSize = 13.sp)
    }
}
