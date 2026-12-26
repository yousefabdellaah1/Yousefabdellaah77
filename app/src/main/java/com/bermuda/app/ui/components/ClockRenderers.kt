package com.bermuda.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bermuda.app.core.model.ClockConfig
import com.bermuda.app.core.model.ClockStyle
import com.bermuda.app.core.theme.fontFamilyFor
import com.bermuda.app.core.util.DateTimeUtils
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BermudaClockDisplay(
    time: LocalTime,
    date: LocalDate,
    config: ClockConfig,
    accentColor: Color,
    isArabic: Boolean,
    previewMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scale = (if (previewMode) 0.58f else 1.0f) * config.sizeScale.coerceIn(0.6f, 1.5f)
    val ink = if (config.useAccentColor) accentColor else Color(config.colorHex)
    val fontFamily = fontFamilyFor(config.fontChoice)

    val hourInt = if (config.is24Hour) time.hour else {
        val h = time.hour % 12
        if (h == 0) 12 else h
    }
    val hh = String.format(Locale.ENGLISH, "%02d", hourInt)
    val mm = String.format(Locale.ENGLISH, "%02d", time.minute)
    val ss = String.format(Locale.ENGLISH, "%02d", time.second)
    val amPm = if (!config.is24Hour) DateTimeUtils.formatAmPm(time, isArabic) else ""

    Column(
        modifier = modifier.alpha(config.alpha.coerceIn(0.25f, 1f)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (config.style) {
            ClockStyle.DIGITAL -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$hh:$mm",
                        color = ink,
                        fontFamily = fontFamily,
                        fontSize = (66f * scale).sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = config.letterSpacingSp.sp
                    )
                    if (config.showSeconds) {
                        Text(
                            text = ":$ss",
                            color = ink.copy(alpha = 0.7f),
                            fontFamily = fontFamily,
                            fontSize = (32f * scale).sp,
                            fontWeight = FontWeight.Light,
                            modifier = Modifier.padding(bottom = (9f * scale).dp, start = 2.dp)
                        )
                    }
                    if (amPm.isNotEmpty()) {
                        Text(
                            text = amPm,
                            color = accentColor,
                            fontSize = (16f * scale).sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = (11f * scale).dp, start = 6.dp)
                        )
                    }
                }
            }

            ClockStyle.FLIP -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((10f * scale).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlipCard(text = hh, color = ink, scale = scale, fontFamily = fontFamily)
                    FlipCard(text = mm, color = ink, scale = scale, fontFamily = fontFamily)
                    if (config.showSeconds) {
                        FlipCard(text = ss, color = accentColor, scale = scale * 0.72f, fontFamily = fontFamily)
                    }
                }
            }

            ClockStyle.ANALOG -> {
                AnalogClockFace(
                    time = time,
                    ink = ink,
                    accent = accentColor,
                    showSeconds = config.showSeconds,
                    sizeDp = 210f * scale
                )
            }

            ClockStyle.MINIMAL -> {
                Text(
                    text = if (config.showSeconds) "$hh · $mm · $ss" else "$hh · $mm",
                    color = ink,
                    fontFamily = fontFamily,
                    fontSize = (46f * scale).sp,
                    fontWeight = FontWeight.ExtraLight,
                    letterSpacing = (config.letterSpacingSp + 4f).sp
                )
            }

            ClockStyle.RETRO -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0A0D0A).copy(alpha = 0.75f))
                        .border(1.5.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(horizontal = (20f * scale).dp, vertical = (12f * scale).dp)
                ) {
                    Text(
                        text = if (config.showSeconds) "$hh:$mm:$ss" else "$hh:$mm",
                        color = accentColor,
                        fontFamily = FontFamily.Monospace,
                        fontSize = (50f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (config.letterSpacingSp + 3f).sp,
                        style = TextStyle(
                            shadow = Shadow(
                                color = accentColor.copy(alpha = 0.7f),
                                offset = Offset.Zero,
                                blurRadius = 18f
                            )
                        )
                    )
                }
            }

            ClockStyle.TYPOGRAPHY -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = hh,
                        color = ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = (56f * scale).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (config.letterSpacingSp + 5f).sp
                    )
                    Text(
                        text = if (isArabic) "الساعة الآن" else "MOMENT",
                        color = accentColor,
                        fontSize = (12f * scale).sp,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = mm,
                        color = ink.copy(alpha = 0.85f),
                        fontFamily = FontFamily.Serif,
                        fontSize = (56f * scale).sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (config.letterSpacingSp + 5f).sp
                    )
                }
            }

            ClockStyle.TRANSPARENT -> {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                        .padding(horizontal = (28f * scale).dp, vertical = (16f * scale).dp)
                ) {
                    Text(
                        text = if (config.showSeconds) "$hh:$mm:$ss" else "$hh:$mm",
                        color = ink.copy(alpha = 0.9f),
                        fontFamily = fontFamily,
                        fontSize = (56f * scale).sp,
                        fontWeight = FontWeight.Thin,
                        letterSpacing = config.letterSpacingSp.sp
                    )
                }
            }

            ClockStyle.LARGE_NUMBER -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = hh,
                        color = ink,
                        fontFamily = fontFamily,
                        fontSize = (94f * scale).sp,
                        lineHeight = (88f * scale).sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = config.letterSpacingSp.sp
                    )
                    Text(
                        text = mm,
                        color = accentColor,
                        fontFamily = fontFamily,
                        fontSize = (94f * scale).sp,
                        lineHeight = (88f * scale).sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = config.letterSpacingSp.sp
                    )
                }
            }

            ClockStyle.NEON -> {
                Text(
                    text = if (config.showSeconds) "$hh:$mm:$ss" else "$hh:$mm",
                    color = accentColor,
                    fontFamily = fontFamily,
                    fontSize = (58f * scale).sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (config.letterSpacingSp + 2f).sp,
                    style = TextStyle(
                        shadow = Shadow(
                            color = accentColor.copy(alpha = 0.95f),
                            offset = Offset.Zero,
                            blurRadius = 28f
                        )
                    )
                )
            }

            ClockStyle.ELEGANT -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalDivider(
                        modifier = Modifier.width((90f * scale).dp),
                        thickness = 1.dp,
                        color = accentColor.copy(alpha = 0.6f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (config.showSeconds) "$hh : $mm : $ss" else "$hh : $mm",
                        color = ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = (52f * scale).sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = (config.letterSpacingSp + 3f).sp
                    )
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(
                        modifier = Modifier.width((90f * scale).dp),
                        thickness = 1.dp,
                        color = accentColor.copy(alpha = 0.6f)
                    )
                }
            }

            ClockStyle.MODERN -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size((210f * scale).dp)) {
                        val stroke = 3.5.dp.toPx()
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            style = Stroke(width = stroke)
                        )
                        if (config.showSeconds) {
                            drawArc(
                                color = accentColor,
                                startAngle = -90f,
                                sweepAngle = (time.second / 60f) * 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$hh:$mm",
                            color = ink,
                            fontFamily = fontFamily,
                            fontSize = (48f * scale).sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = config.letterSpacingSp.sp
                        )
                        if (config.showSeconds) {
                            Text(
                                text = ss,
                                color = accentColor,
                                fontSize = (18f * scale).sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (config.showDate) {
            Spacer(Modifier.height((12f * scale).dp))
            Text(
                text = DateTimeUtils.formatFullDate(date, isArabic),
                color = ink.copy(alpha = 0.78f),
                style = MaterialTheme.typography.titleMedium,
                fontSize = (14f * scale).sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FlipCard(text: String, color: Color, scale: Float, fontFamily: FontFamily) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape((16f * scale).dp))
            .background(Color(0xFF141C20).copy(alpha = 0.88f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape((16f * scale).dp))
            .padding(horizontal = (18f * scale).dp, vertical = (14f * scale).dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontSize = (54f * scale).sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(Color.Black.copy(alpha = 0.55f))
                .align(Alignment.Center)
        )
    }
}

@Composable
private fun AnalogClockFace(
    time: LocalTime,
    ink: Color,
    accent: Color,
    showSeconds: Boolean,
    sizeDp: Float
) {
    Canvas(modifier = Modifier.size(sizeDp.dp)) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = radius)
        drawCircle(color = ink.copy(alpha = 0.3f), radius = radius, style = Stroke(width = 2.dp.toPx()))

        for (i in 0 until 12) {
            val angle = (i * 30 - 90) * PI / 180.0
            val inner = radius * if (i % 3 == 0) 0.78f else 0.86f
            val outer = radius * 0.93f
            drawLine(
                color = if (i % 3 == 0) ink else ink.copy(alpha = 0.5f),
                start = Offset(center.x + (inner * cos(angle)).toFloat(), center.y + (inner * sin(angle)).toFloat()),
                end = Offset(center.x + (outer * cos(angle)).toFloat(), center.y + (outer * sin(angle)).toFloat()),
                strokeWidth = if (i % 3 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        val hourAngle = (((time.hour % 12) + time.minute / 60f) * 30f - 90f) * PI / 180.0
        val minAngle = ((time.minute + time.second / 60f) * 6f - 90f) * PI / 180.0
        val secAngle = (time.second * 6f - 90f) * PI / 180.0

        drawLine(
            color = ink,
            start = center,
            end = Offset(center.x + (radius * 0.52f * cos(hourAngle)).toFloat(), center.y + (radius * 0.52f * sin(hourAngle)).toFloat()),
            strokeWidth = 5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = ink.copy(alpha = 0.9f),
            start = center,
            end = Offset(center.x + (radius * 0.74f * cos(minAngle)).toFloat(), center.y + (radius * 0.74f * sin(minAngle)).toFloat()),
            strokeWidth = 3.2.dp.toPx(),
            cap = StrokeCap.Round
        )
        if (showSeconds) {
            drawLine(
                color = accent,
                start = center,
                end = Offset(center.x + (radius * 0.82f * cos(secAngle)).toFloat(), center.y + (radius * 0.82f * sin(secAngle)).toFloat()),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(color = accent, radius = 5.dp.toPx(), center = center)
    }
}
