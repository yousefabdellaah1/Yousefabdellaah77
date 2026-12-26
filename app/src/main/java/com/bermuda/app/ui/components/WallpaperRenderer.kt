package com.bermuda.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.bermuda.app.core.model.BuiltInWallpaper
import com.bermuda.app.core.model.LiveWallpaperEffect
import com.bermuda.app.data.local.WallpaperEntity
import com.bermuda.app.data.repository.BuiltInContent
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BermudaWallpaperBackground(
    activeWallpaperId: String,
    customWallpapers: List<WallpaperEntity>,
    liveEffect: LiveWallpaperEffect,
    dimAlpha: Float,
    batterySaver: Boolean,
    modifier: Modifier = Modifier
) {
    val customWp = remember(activeWallpaperId, customWallpapers) {
        customWallpapers.find { it.id == activeWallpaperId }
    }
    val builtInWp = remember(activeWallpaperId) {
        BuiltInContent.wallpapers.find { it.id == activeWallpaperId } ?: BuiltInContent.wallpapers.first()
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (customWp != null && File(customWp.localFilePath).exists()) {
            AsyncImage(
                model = File(customWp.localFilePath),
                contentDescription = customWp.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            BuiltInWallpaperSurface(wallpaper = builtInWp, modifier = Modifier.fillMaxSize())
        }

        if (liveEffect != LiveWallpaperEffect.NONE && !batterySaver) {
            LiveWallpaperOverlay(effect = liveEffect, modifier = Modifier.fillMaxSize())
        }

        // Gentle atmospheric dim layer for crisp clock readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimAlpha.coerceIn(0f, 0.85f)))
        )
    }
}

@Composable
fun BuiltInWallpaperSurface(
    wallpaper: BuiltInWallpaper,
    modifier: Modifier = Modifier
) {
    val colors = wallpaper.gradientColors.map { Color(it) }
    val brush = remember(wallpaper.id) {
        Brush.verticalGradient(colors = if (colors.size >= 2) colors else listOf(Color(0xFF0A1014), Color(0xFF1A2A2D)))
    }
    Box(modifier = modifier.background(brush)) {
        // Subtle radial horizon glow for depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            val accentGlow = colors.lastOrNull()?.copy(alpha = 0.28f) ?: Color(0xFF2B6F73).copy(alpha = 0.2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentGlow, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.35f),
                    radius = size.maxDimension * 0.65f
                ),
                radius = size.maxDimension * 0.65f,
                center = Offset(size.width * 0.5f, size.height * 0.35f)
            )
        }
    }
}

private data class ParticleSeed(val x: Float, val y: Float, val speed: Float, val size: Float, val alpha: Float)

@Composable
fun LiveWallpaperOverlay(
    effect: LiveWallpaperEffect,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "bermuda_live_bg")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "live_progress"
    )

    val seeds = remember(effect) {
        val rnd = Random(effect.ordinal * 997 + 42)
        List(45) {
            ParticleSeed(
                x = rnd.nextFloat(),
                y = rnd.nextFloat(),
                speed = 0.5f + rnd.nextFloat() * 1.6f,
                size = 0.4f + rnd.nextFloat() * 1.4f,
                alpha = 0.15f + rnd.nextFloat() * 0.45f
            )
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (effect) {
            LiveWallpaperEffect.RAIN -> {
                seeds.forEach { p ->
                    val yPos = ((p.y + progress * p.speed * 4f) % 1f) * h
                    val xPos = (p.x * w) - (yPos * 0.08f)
                    val len = 26f * p.size
                    drawLine(
                        color = Color(0xFFBDE0EB).copy(alpha = p.alpha * 0.45f),
                        start = Offset(xPos, yPos),
                        end = Offset(xPos - 4f, yPos + len),
                        strokeWidth = 1.6f
                    )
                }
            }
            LiveWallpaperEffect.STARS -> {
                seeds.forEach { p ->
                    val twinkle = 0.3f + 0.7f * sin((progress * 2f * PI * p.speed + p.x * 10f)).toFloat().let { (it + 1f) / 2f }
                    drawCircle(
                        color = Color(0xFFEAF2F0).copy(alpha = p.alpha * twinkle),
                        radius = 2.2f * p.size,
                        center = Offset(p.x * w, p.y * h * 0.85f)
                    )
                }
            }
            LiveWallpaperEffect.WATER -> {
                for (i in 0..5) {
                    val phase = (progress + i / 6f) % 1f
                    val radius = phase * size.minDimension * 0.7f
                    drawCircle(
                        color = Color(0xFF7ECAD8).copy(alpha = (1f - phase) * 0.22f),
                        radius = radius,
                        center = Offset(w * 0.5f, h * 0.62f),
                        style = Stroke(width = 2.2f)
                    )
                }
            }
            LiveWallpaperEffect.CLOUDS -> {
                for (i in 0..4) {
                    val cx = ((i * 0.28f + progress * (0.4f + i * 0.08f)) % 1.4f - 0.2f) * w
                    val cy = h * (0.18f + i * 0.14f)
                    val rx = w * (0.28f + i * 0.05f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = rx
                        ),
                        radius = rx,
                        center = Offset(cx, cy)
                    )
                }
            }
            LiveWallpaperEffect.LEAVES -> {
                seeds.take(22).forEach { p ->
                    val yPos = ((p.y + progress * p.speed) % 1f) * h
                    val drift = cos(progress * 2f * PI * p.speed + p.y * 8f).toFloat() * 34f
                    val xPos = (p.x * w) + drift
                    drawCircle(
                        color = Color(0xFF68B692).copy(alpha = p.alpha * 0.55f),
                        radius = 4.5f * p.size,
                        center = Offset(xPos, yPos)
                    )
                }
            }
            LiveWallpaperEffect.NONE -> Unit
        }
    }
}
