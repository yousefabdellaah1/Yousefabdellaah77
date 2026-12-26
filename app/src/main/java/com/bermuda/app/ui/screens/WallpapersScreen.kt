package com.bermuda.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bermuda.app.core.model.AppLanguage
import com.bermuda.app.core.model.AppSettings
import com.bermuda.app.core.model.LiveWallpaperEffect
import com.bermuda.app.core.model.WallpaperCategory
import com.bermuda.app.data.local.WallpaperEntity
import com.bermuda.app.data.repository.BuiltInContent
import com.bermuda.app.ui.components.BuiltInWallpaperSurface
import com.bermuda.app.ui.components.GlassCard
import com.bermuda.app.ui.components.ScreenHeader
import java.io.File

@Composable
fun WallpapersScreen(
    settings: AppSettings,
    customWallpapers: List<WallpaperEntity>,
    favoriteIds: List<String>,
    onSelectWallpaper: (String, LiveWallpaperEffect?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onImportWallpaper: (Uri) -> Unit,
    onDeleteCustomWallpaper: (WallpaperEntity) -> Unit,
    onUpdateLiveEffect: (LiveWallpaperEffect) -> Unit,
    onUpdateDimAlpha: (Float) -> Unit,
    onBack: () -> Unit
) {
    val isAr = settings.language == AppLanguage.ARABIC
    val accent = Color(settings.customAccentHex ?: settings.accentPreset.hex)

    var selectedCategory by remember { mutableStateOf<WallpaperCategory?>(null) }
    var showFavoritesOnly by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) onImportWallpaper(uri) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportWallpaper(uri) }

    val filteredBuiltIn = remember(selectedCategory, showFavoritesOnly, favoriteIds) {
        BuiltInContent.wallpapers.filter { wp ->
            val catOk = selectedCategory == null || wp.category == selectedCategory
            val favOk = !showFavoritesOnly || favoriteIds.contains(wp.id)
            catOk && favOk
        }
    }

    val filteredCustom = remember(customWallpapers, selectedCategory, showFavoritesOnly, favoriteIds) {
        customWallpapers.filter { wp ->
            val catOk = selectedCategory == null || selectedCategory == WallpaperCategory.IMPORTED
            val favOk = !showFavoritesOnly || favoriteIds.contains(wp.id)
            catOk && favOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        ScreenHeader(
            title = if (isAr) "الخلفيات" else "Wallpapers",
            subtitle = if (isAr) "خلفيات طبيعية ومتحركة ومحلية" else "Nature, live effects & local imports",
            trailing = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        // Import buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                Text(if (isAr) " المعرض" else " Gallery")
            }
            OutlinedButton(
                onClick = { filePicker.launch(arrayOf("image/*")) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                Text(if (isAr) " الملفات" else " Files")
            }
        }

        Spacer(Modifier.height(10.dp))

        // Live effect & dim controls
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(if (isAr) "التأثير المتحرك (اختياري)" else "Live Effect (Optional)", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(LiveWallpaperEffect.entries) { eff ->
                    FilterChip(
                        selected = settings.liveEffect == eff,
                        onClick = { onUpdateLiveEffect(eff) },
                        label = { Text(if (isAr) eff.labelAr else eff.labelEn) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("${if (isAr) "تعتيم الخلفية لوضوح الساعة" else "Dim Overlay"}: ${(settings.wallpaperDimAlpha * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = settings.wallpaperDimAlpha,
                onValueChange = onUpdateDimAlpha,
                valueRange = 0f..0.75f
            )
        }

        Spacer(Modifier.height(8.dp))

        // Category Filter Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !showFavoritesOnly,
                    onClick = { selectedCategory = null; showFavoritesOnly = false },
                    label = { Text(if (isAr) "الكل" else "All") }
                )
            }
            item {
                FilterChip(
                    selected = showFavoritesOnly,
                    onClick = { showFavoritesOnly = !showFavoritesOnly },
                    label = { Text(if (isAr) "المفضلة" else "Favorites") }
                )
            }
            items(WallpaperCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(if (isAr) cat.labelAr else cat.labelEn) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredCustom, key = { it.id }) { wp ->
                val isSelected = settings.activeWallpaperId == wp.id
                val isFav = favoriteIds.contains(wp.id)
                Box(
                    modifier = Modifier
                        .height(145.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) accent else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectWallpaper(wp.id, null) }
                ) {
                    AsyncImage(
                        model = File(wp.localFilePath),
                        contentDescription = wp.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        IconButton(onClick = { onToggleFavorite(wp.id) }) {
                            Icon(
                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                null,
                                tint = if (isFav) Color(0xFFE57373) else Color.White
                            )
                        }
                        IconButton(onClick = { onDeleteCustomWallpaper(wp) }) {
                            Icon(Icons.Rounded.Delete, null, tint = Color.White)
                        }
                    }
                    Text(
                        text = wp.title,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    )
                }
            }

            items(filteredBuiltIn, key = { it.id }) { wp ->
                val isSelected = settings.activeWallpaperId == wp.id
                val isFav = favoriteIds.contains(wp.id)
                Box(
                    modifier = Modifier
                        .height(145.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) accent else Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectWallpaper(wp.id, wp.defaultLiveEffect) }
                ) {
                    BuiltInWallpaperSurface(wallpaper = wp, modifier = Modifier.fillMaxSize())
                    IconButton(
                        onClick = { onToggleFavorite(wp.id) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                    ) {
                        Icon(
                            if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            null,
                            tint = if (isFav) Color(0xFFE57373) else Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (isAr) wp.titleAr else wp.titleEn,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = if (isAr) wp.category.labelAr else wp.category.labelEn,
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
