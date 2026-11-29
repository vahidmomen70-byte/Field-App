package com.fieldix.app

import android.content.Context
import android.util.Base64
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val SAMPLE_DESC_KEY = "sample_desc_records"
private const val SAMPLE_DESC_PREFS = "fieldix_local_data"
private val SampleNavy = Color(0xFF111820)
private val SampleCard = Color(0xFF202D38)
private val SampleGreen = Color(0xFF8ED7B5)
private val SampleText = Color(0xFFF2F5F7)

private data class SampleDescRecord(
    val waypoint: String,
    val sampleId: String,
    val analysisType: String,
    val property: String,
    val description: String
) {
    fun encode(): String = listOf(waypoint, sampleId, analysisType, property, description)
        .joinToString("|") { Base64.encodeToString(it.toByteArray(Charsets.UTF_8), Base64.NO_WRAP) }

    companion object {
        fun decode(value: String): SampleDescRecord? {
            val fields = value.split("|")
            if (fields.size != 5) return null
            return try {
                val decoded = fields.map { String(Base64.decode(it, Base64.NO_WRAP), Charsets.UTF_8) }
                SampleDescRecord(decoded[0], decoded[1], decoded[2], decoded[3], decoded[4])
            } catch (_: IllegalArgumentException) {
                null
            }
        }
    }
}

private fun loadSampleDesc(context: Context): List<SampleDescRecord> =
    context.getSharedPreferences(SAMPLE_DESC_PREFS, Context.MODE_PRIVATE)
        .getStringSet(SAMPLE_DESC_KEY, emptySet())
        ?.mapNotNull { SampleDescRecord.decode(it) } ?: emptyList()

private fun saveSampleDesc(context: Context, records: List<SampleDescRecord>) {
    context.getSharedPreferences(SAMPLE_DESC_PREFS, Context.MODE_PRIVATE)
        .edit().putStringSet(SAMPLE_DESC_KEY, records.map { it.encode() }.toSet()).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SampleDescScreen(pointNumbers: List<String>, onBack: () -> Unit) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(loadSampleDesc(context)) }
    var waypoint by rememberSaveable { mutableStateOf(pointNumbers.lastOrNull().orEmpty()) }
    var sampleId by rememberSaveable { mutableStateOf(records.lastOrNull()?.sampleId.orEmpty()) }
    var analysisType by rememberSaveable { mutableStateOf("") }
    var property by rememberSaveable { mutableStateOf("BH") }
    var description by rememberSaveable { mutableStateOf("") }
    var suggestionsExpanded by remember { mutableStateOf(false) }
    var propertyExpanded by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    val suggestions = remember(sampleId, records) {
        records.map { it.sampleId }.distinct()
            .filter { sampleId.isBlank() || it.contains(sampleId, ignoreCase = true) }.take(8)
    }

    Column(Modifier.fillMaxSize().background(SampleNavy).padding(horizontal = 18.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("SMP & DESC", color = SampleGreen, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onBack) { Text("بازگشت") }
        }
        Text("ثبت نمونه و توضیحات مرتبط با نقطه برداشت", color = Color.LightGray, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        if (pointNumbers.isEmpty()) Text("برای ثبت نمونه، ابتدا یک نقطه در بخش WP & CS ثبت کنید.", color = SampleGreen)

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                OutlinedTextField(
                    value = waypoint,
                    onValueChange = { waypoint = it.filter(Char::isDigit).take(6) },
                    label = { Text("WPT_NO") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Box(Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = sampleId,
                        onValueChange = { sampleId = it; suggestionsExpanded = true },
                        label = { Text("Sample ID") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    DropdownMenu(
                        expanded = suggestionsExpanded && suggestions.isNotEmpty(),
                        onDismissRequest = { suggestionsExpanded = false },
                        modifier = Modifier.background(SampleCard)
                    ) {
                        suggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion, color = SampleText) },
                                onClick = { sampleId = suggestion; suggestionsExpanded = false }
                            )
                        }
                    }
                }
                Text("کدهای ثبت‌شده قبلی به‌عنوان پیشنهاد نمایش داده می‌شوند؛ ورود کد جدید نیز مجاز است.", color = Color.LightGray, fontSize = 11.sp)
                OutlinedTextField(
                    value = analysisType, onValueChange = { analysisType = it },
                    label = { Text("Anlz_Typ") }, modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Text("این فیلد کاملاً دستی است و از فهرست مرجع استفاده نمی‌کند.", color = Color.LightGray, fontSize = 11.sp)

                ExposedDropdownMenuBox(expanded = propertyExpanded, onExpandedChange = { propertyExpanded = !propertyExpanded }) {
                    OutlinedTextField(
                        value = property, onValueChange = {}, readOnly = true,
                        label = { Text("Prop_BH/TR") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = propertyExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = propertyExpanded, onDismissRequest = { propertyExpanded = false }) {
                        listOf("BH", "TR").forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { property = option; propertyExpanded = false })
                        }
                    }
                }

                OutlinedTextField(
                    value = waypoint.trim().toIntOrNull()?.toString()?.padStart(3, '0') ?: "",
                    onValueChange = {}, readOnly = true,
                    label = { Text("Pic_Num (خودکار از WPT_NO)") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Describe") }, modifier = Modifier.fillMaxWidth(),
                    minLines = 3, maxLines = 8, singleLine = false
                )
                Button(
                    onClick = {
                        val normalized = waypoint.toIntOrNull()?.toString()?.padStart(3, '0')
                        when {
                            normalized == null || pointNumbers.none { it.toIntOrNull()?.toString()?.padStart(3, '0') == normalized } ->
                                message = "شماره نقطه باید با یکی از نقاط ثبت‌شده مطابقت داشته باشد."
                            sampleId.isBlank() -> message = "Sample ID را وارد کنید."
                            property !in listOf("BH", "TR") -> message = "Prop_BH/TR فقط می‌تواند BH یا TR باشد."
                            else -> {
                                val record = SampleDescRecord(normalized, sampleId, analysisType, property, description)
                                records = records + record
                                saveSampleDesc(context, records)
                                analysisType = ""
                                description = ""
                                message = "اطلاعات نمونه ${record.sampleId} برای نقطه $normalized ذخیره شد."
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(), enabled = pointNumbers.isNotEmpty()
                ) { Text("ذخیره اطلاعات SMP & DESC") }
                if (message.isNotBlank()) Text(message, color = SampleGreen, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Text("سوابق ثبت‌شده", color = SampleGreen, fontWeight = FontWeight.SemiBold)
            }
            items(records.asReversed()) { record ->
                Card(colors = CardDefaults.cardColors(containerColor = SampleCard), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("نقطه ${record.waypoint}  |  Sample ID: ${record.sampleId}", color = SampleGreen, fontWeight = FontWeight.Bold)
                        Text("Anlz_Typ: ${record.analysisType}  |  Prop_BH/TR: ${record.property}", color = SampleText)
                        Text("Pic_Num: ${record.waypoint}", color = SampleText)
                        if (record.description.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(record.description, color = SampleText)
                        }
                    }
                }
            }
        }
    }
}
