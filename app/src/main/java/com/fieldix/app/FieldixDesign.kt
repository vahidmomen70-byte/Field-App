package com.fieldix.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A small, consistent palette for outdoor work. The old "ocean" preference
// remains the stored key for the combined scheme.
internal data class FieldixPalette(
    val background: Color, val surface: Color, val soft: Color,
    val text: Color, val muted: Color, val line: Color,
    val accent: Color, val onAccent: Color,
    val header: Color, val headerText: Color, val headerMuted: Color,
    val error: Color
)

private val LightField = FieldixPalette(
    Color(0xFFF3F5F2), Color(0xFFFFFFFF), Color(0xFFE4EFE8),
    Color(0xFF24352E), Color(0xFF566B60), Color(0xFFD8E3DB),
    Color(0xFF216D53), Color.White,
    Color.White, Color(0xFF24352E), Color(0xFF566B60),
    Color(0xFFB32C38)
)
private val DarkField = FieldixPalette(
    Color(0xFF101C1B), Color(0xFF182927), Color(0xFF263E35),
    Color(0xFFE9F1ED), Color(0xFFACBEB4), Color(0xFF354D42),
    Color(0xFF9BD9B4), Color(0xFF173529),
    Color(0xFF182927), Color(0xFFE9F1ED), Color(0xFFACBEB4),
    Color(0xFFFFA9A9)
)
private val CombinedField = LightField.copy(
    background = Color(0xFFEEF2EE),
    header = Color(0xFF1D382F), headerText = Color(0xFFE8F4EC),
    headerMuted = Color(0xFFBBD4C6)
)
internal fun fieldixPalette(mode: String): FieldixPalette = when (mode) {
    "light" -> LightField
    "dark" -> DarkField
    else -> CombinedField
}

private val LocalFieldixPalette = staticCompositionLocalOf { CombinedField }
internal val fieldixColors: FieldixPalette
    @Composable get() = LocalFieldixPalette.current

@Composable
internal fun FieldixTheme(mode: String, content: @Composable () -> Unit) {
    val p = fieldixPalette(mode)
    val scheme = if (mode == "dark") darkColorScheme(
        primary = p.accent, onPrimary = p.onAccent,
        primaryContainer = p.soft, onPrimaryContainer = p.text,
        secondary = p.accent, onSecondary = p.onAccent,
        secondaryContainer = p.soft, onSecondaryContainer = p.text,
        background = p.background, onBackground = p.text,
        surface = p.surface, onSurface = p.text,
        surfaceVariant = p.soft, onSurfaceVariant = p.muted,
        outline = p.line, outlineVariant = p.line, error = p.error,
        surfaceTint = Color.Transparent
    ) else lightColorScheme(
        primary = p.accent, onPrimary = p.onAccent,
        primaryContainer = p.soft, onPrimaryContainer = p.text,
        secondary = p.accent, onSecondary = p.onAccent,
        secondaryContainer = p.soft, onSecondaryContainer = p.text,
        background = p.background, onBackground = p.text,
        surface = p.surface, onSurface = p.text,
        surfaceVariant = p.soft, onSurfaceVariant = p.muted,
        outline = p.line, outlineVariant = p.line, error = p.error,
        surfaceTint = Color.Transparent
    )
    CompositionLocalProvider(LocalFieldixPalette provides p) {
        MaterialTheme(
            colorScheme = scheme,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(6.dp),
                small = RoundedCornerShape(8.dp),
                medium = RoundedCornerShape(12.dp),
                large = RoundedCornerShape(14.dp),
                extraLarge = RoundedCornerShape(18.dp)
            ),
            content = content
        )
    }
}

@Composable
internal fun FieldixHeader(
    title: String, subtitle: String = "", brand: Boolean = false,
    onBack: (() -> Unit)? = null
) {
    val p = fieldixColors
    Column(Modifier.fillMaxWidth().background(p.header)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp)
                .heightIn(min = 45.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (brand) {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(p.soft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Terrain, contentDescription = null, tint = p.accent, modifier = Modifier.size(25.dp))
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, color = p.headerText, fontSize = if (brand) 21.sp else 18.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = if (brand) 1.4.sp else 0.sp)
                if (subtitle.isNotBlank()) Text(subtitle, color = p.headerMuted, fontSize = 11.sp)
            }
            if (onBack != null) {
                // In the Persian UI the return chevron points right.
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowForward, contentDescription = "بازگشت", tint = p.headerText)
                }
            }
        }
        HorizontalDivider(color = p.line)
    }
}

@Composable
internal fun FieldixPanel(
    modifier: Modifier = Modifier,
    soft: Boolean = false,
    padding: Dp = 12.dp,
    gap: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = fieldixColors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (soft) p.soft else p.surface,
        contentColor = p.text,
        border = if (soft) null else BorderStroke(1.dp, p.line)
    ) {
        Column(Modifier.fillMaxWidth().padding(padding), verticalArrangement = Arrangement.spacedBy(gap), content = content)
    }
}

@Composable
internal fun FieldixPrimary(
    label: String, icon: ImageVector, onClick: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true
) {
    Button(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(9.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun FieldixSectionLabel(title: String, note: String = "") {
    val p = fieldixColors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = p.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (note.isNotBlank()) Text(note, color = p.muted, fontSize = 11.sp)
    }
}

@Composable
internal fun FieldixIconTile(icon: ImageVector, modifier: Modifier = Modifier) {
    val p = fieldixColors
    Box(modifier.size(35.dp).clip(RoundedCornerShape(8.dp)).background(p.soft), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = p.accent, modifier = Modifier.size(20.dp))
    }
}

@Composable
internal fun FieldixEmpty(title: String, detail: String = "", icon: ImageVector = Icons.Outlined.Place) {
    val p = fieldixColors
    FieldixPanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.CenterVertically) {
            FieldixIconTile(icon)
            Column(Modifier.weight(1f)) {
                Text(title, color = p.text, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                if (detail.isNotBlank()) Text(detail, color = p.muted, fontSize = 12.sp)
            }
        }
    }
}

private data class FieldixTab(val key: String, val title: String, val icon: ImageVector)
private val fieldixTabs = listOf(
    FieldixTab("home", "خانه", Icons.Outlined.Home),
    FieldixTab("recorded", "نقاط", Icons.Outlined.Place),
    FieldixTab("export", "اکسل", Icons.Outlined.Description),
    FieldixTab("settings", "تنظیمات", Icons.Outlined.Settings)
)

@Composable
internal fun FieldixNavigation(page: String, onNavigate: (String) -> Unit) {
    val p = fieldixColors
    Column(Modifier.fillMaxWidth().background(p.surface)) {
        HorizontalDivider(color = p.line)
        Row(
            Modifier.fillMaxWidth().selectableGroup().padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            fieldixTabs.forEach { tab ->
                val selected = tab.key == page
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(9.dp))
                        .background(if (selected) p.soft else Color.Transparent)
                        .selectable(selected = selected, onClick = { onNavigate(tab.key) }, role = Role.Tab)
                        .heightIn(min = 53.dp).padding(horizontal = 3.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val tint = if (selected) p.accent else p.muted
                    Icon(tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(tab.title, color = tint, fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

// Compact editor with a real native text field, a persistent label and at
// least a 48dp touch target. Long values scroll within the editable line.
@Composable
internal fun FieldixField(
    label: String, value: String, onValueChange: (String) -> Unit,
    numeric: Boolean = false, readOnly: Boolean = false
) {
    val p = fieldixColors
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = p.muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            BasicTextField(
                value = value, onValueChange = onValueChange,
                readOnly = readOnly, singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = p.text),
                cursorBrush = SolidColor(p.accent),
                keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    .clip(shape).background(if (readOnly) p.soft else p.surface)
                    .border(if (focused) 2.dp else 1.dp, if (focused) p.accent else p.line, shape)
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = label },
                decorationBox = { inner ->
                    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = 11.dp, vertical = 9.dp),
                        contentAlignment = Alignment.CenterStart) { inner() }
                }
            )
        }
    }
}

// Use two columns only when real device width and the user's chosen font
// size permit it. The single-column fallback protects long UTM values.
@Composable
internal fun FieldixPair(first: @Composable () -> Unit, second: @Composable () -> Unit) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 290.dp && fontScale <= 1.15f) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) { first() }
                    Column(Modifier.weight(1f)) { second() }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) { first(); second() }
        }
    }
}
