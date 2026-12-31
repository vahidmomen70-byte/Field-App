package com.fieldix.app

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.*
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
    val p = fieldixColors
    val points by dao.observeFieldPoints().collectAsState(initial = emptyList())
    var failed by remember { mutableStateOf(false) }

    val createDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                busy = true
                failed = false
                message = "در حال تهیه فایل Excel..."
                try {
                    exportFieldixXls(context, dao, uri)
                    message = "فایل Excel با موفقیت ذخیره شد."
                } catch (error: Exception) {
                    failed = true
                    message = "تهیه خروجی ناموفق بود: ${error.localizedMessage ?: "خطای ناشناخته"}"
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        FieldixHeader("خروجی Excel", subtitle = "Excel 97–2003", onBack = onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FieldixPanel {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FieldixIconTile(Icons.Outlined.Description)
                    Column(Modifier.weight(1f)) {
                        Text("FIELDIX_Export.xls", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = p.text)
                        Text("${points.size} نقطه ثبت‌شده", fontSize = 12.sp, color = p.muted)
                    }
                }
                HorizontalDivider(color = p.line)
                Text("یک شیت FIELDIX؛ هر نقطه در یک ردیف با تمام ستون‌های اطلاعاتی.", color = p.text, fontSize = 13.sp)
                Text("خروجی بدون حذف یا تغییر رکوردها تهیه می‌شود.", color = p.muted, fontSize = 12.sp)
            }
            if (message.isNotBlank()) {
                FieldixPanel(soft = true) {
                    Text(message, color = if (failed) p.error else p.accent, fontSize = 13.sp)
                }
            }
        }
        Column(Modifier.padding(14.dp)) {
            FieldixPrimary(
                label = if (busy) "در حال آماده‌سازی..." else "ساخت و ذخیره فایل XLS",
                icon = Icons.Outlined.FileDownload,
                onClick = { createDocument.launch("FIELDIX_Export.xls") },
                enabled = !busy
            )
        }
    }
}
