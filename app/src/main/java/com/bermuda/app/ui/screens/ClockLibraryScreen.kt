package com.bermuda.app.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.ClockConfig
import com.bermuda.app.core.model.ClockPosition
import com.bermuda.app.core.model.ClockStyle
import com.bermuda.app.core.model.FontChoice
import com.bermuda.app.ui.components.BermudaClockDisplay
import com.bermuda.app.ui.components.ColorSwatchRow
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun ClockLibraryScreen(
    settings: AppSettings,
    onUpdateClock: ((ClockConfig) -> ClockConfig) -> Unit,
    onBack: () -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val config = settings.clockConfig
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)
    val sampleTime = remember { LocalTime.now() }
    val sampleDate = remember { LocalDate.now() }

    val colorPalette = listOf(0xFFEAF2F0, 0xFF3FA98F, 0xFF5FA8B8, 0xFFD69F59, 0xFF9EB4FF, 0xFFE5989B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "مكتبة الساعات" else "Clock Library",
            subtitle = if (isAr) "معاينة وتخصيص 11 شكلًا للساعة" else "Preview & customize 11 clock styles",
            trailing = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        // Live Preview Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                contentAlignment = Alignment.Center
            ) {
                BermudaClockDisplay(
                    time = sampleTime,
                    date = sampleDate,
                    config = config,
                    accentColor = accent,
                    isArabic = isAr,
                    previewMode = true
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (isAr) "اختر التصميم" else "Clock Style",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ClockStyle.entries) { style ->
                        val selected = style == config.style
                        GlassCard(
                            onClick = { onUpdateClock { it.copy(style = style) } },
                            modifier = Modifier.then(
                                if (selected) Modifier.border(2.dp, accent, RoundedCornerShape(20.dp))
                                else Modifier
                            )
                        ) {
                            Text(
                                text = if (isAr) style.labelAr else style.labelEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isAr) style.descriptionAr else style.labelEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (isAr) "العناصر والعرض" else "Display Options",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleRow(if (isAr) "إظهار الثواني" else "Show seconds", config.showSeconds) { v ->
                        onUpdateClock { it.copy(showSeconds = v) }
                    }
                    ToggleRow(if (isAr) "إظهار التاريخ واليوم" else "Show date", config.showDate) { v ->
                        onUpdateClock { it.copy(showDate = v) }
                    }
                    ToggleRow(if (isAr) "نظام 24 ساعة" else "24-hour format", config.is24Hour) { v ->
                        onUpdateClock { it.copy(is24Hour = v) }
                    }
                    ToggleRow(if (isAr) "استخدام لون الهوية للأرقام" else "Use theme accent color", config.useAccentColor) { v ->
                        onUpdateClock { it.copy(useAccentColor = v) }
                    }
                }
            }

            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(text = if (isAr) "الأبعاد والموضع" else "Scale & Position", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))

                    Text("${if (isAr) "حجم الساعة" else "Size"}: ${(config.sizeScale * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = config.sizeScale,
                        onValueChange = { v -> onUpdateClock { it.copy(sizeScale = v) } },
                        valueRange = 0.65f..1.35f
                    )

                    Text("${if (isAr) "الشفافية" else "Opacity"}: ${(config.alpha * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = config.alpha,
                        onValueChange = { v -> onUpdateClock { it.copy(alpha = v) } },
                        valueRange = 0.35f..1f
                    )

                    Text("${if (isAr) "تباعد الأرقام" else "Letter spacing"}: ${String.format("%.1f", config.letterSpacingSp)}", style = MaterialTheme.typography.bodyMedium)
                    Slider(
                        value = config.letterSpacingSp,
                        onValueChange = { v -> onUpdateClock { it.copy(letterSpacingSp = v) } },
                        valueRange = 0f..8f
                    )

                    Spacer(Modifier.height(6.dp))
                    Text(if (isAr) "موضع الساعة" else "Position", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClockPosition.entries.forEach { pos ->
                            FilterChip(
                                selected = config.position == pos,
                                onClick = { onUpdateClock { it.copy(position = pos) } },
                                label = { Text(if (isAr) pos.labelAr else pos.labelEn) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(if (isAr) "نوع الخط" else "Font Family", style = MaterialTheme.typography.bodyMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FontChoice.entries) { font ->
                            FilterChip(
                                selected = config.fontChoice == font,
                                onClick = { onUpdateClock { it.copy(fontChoice = font) } },
                                label = { Text(if (isAr) font.labelAr else font.labelEn) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(if (isAr) "لون الأرقام" else "Digit Color", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    ColorSwatchRow(
                        colors = colorPalette,
                        selectedHex = config.colorHex,
                        onSelect = { hex -> onUpdateClock { it.copy(colorHex = hex, useAccentColor = false) } }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
