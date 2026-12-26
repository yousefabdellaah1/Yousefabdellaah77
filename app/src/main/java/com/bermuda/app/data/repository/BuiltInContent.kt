package com.bermuda.app.data.repository

import com.bermuda.app.core.model.BuiltInWallpaper
import com.bermuda.app.core.model.ClockStyle
import com.bermuda.app.core.model.LiveWallpaperEffect
import com.bermuda.app.core.model.SoundCategory
import com.bermuda.app.core.model.SoundTrackMixEntry
import com.bermuda.app.core.model.WallpaperCategory
import com.bermuda.app.data.local.SceneEntity
import com.bermuda.app.data.local.SoundEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object BuiltInContent {

    val sounds: List<SoundEntity> = listOf(
        // Rain
        SoundEntity("snd_rain_light", "مطر خفيف", "Light Rain", SoundCategory.RAIN.name, synthProfile = "RAIN_LIGHT"),
        SoundEntity("snd_rain_heavy", "مطر غزير", "Heavy Rain", SoundCategory.RAIN.name, synthProfile = "RAIN_HEAVY"),
        SoundEntity("snd_rain_window", "المطر على النافذة", "Rain on Window", SoundCategory.RAIN.name, synthProfile = "RAIN_WINDOW"),
        SoundEntity("snd_rain_trees", "المطر على الأشجار", "Rain on Trees", SoundCategory.RAIN.name, synthProfile = "RAIN_TREES"),
        SoundEntity("snd_rain_roof", "المطر على الأسطح", "Rain on Roof", SoundCategory.RAIN.name, synthProfile = "RAIN_ROOF"),
        SoundEntity("snd_thunder", "الرعد البعيد", "Distant Thunder", SoundCategory.RAIN.name, synthProfile = "THUNDER"),

        // Water
        SoundEntity("snd_ocean_waves", "أمواج البحر", "Ocean Waves", SoundCategory.WATER.name, synthProfile = "OCEAN"),
        SoundEntity("snd_river", "نهر", "Flowing River", SoundCategory.WATER.name, synthProfile = "RIVER"),
        SoundEntity("snd_waterfall", "شلال", "Waterfall", SoundCategory.WATER.name, synthProfile = "WATERFALL"),
        SoundEntity("snd_fountain", "نافورة", "Fountain", SoundCategory.WATER.name, synthProfile = "FOUNTAIN"),
        SoundEntity("snd_stream", "جدول مياه صغير", "Small Stream", SoundCategory.WATER.name, synthProfile = "STREAM"),
        SoundEntity("snd_water_drops", "قطرات المياه", "Water Drops", SoundCategory.WATER.name, synthProfile = "DROPS"),

        // Nature
        SoundEntity("snd_birds", "العصافير", "Birds", SoundCategory.NATURE.name, synthProfile = "BIRDS"),
        SoundEntity("snd_forest", "الغابات", "Forest", SoundCategory.NATURE.name, synthProfile = "FOREST"),
        SoundEntity("snd_leaves", "أوراق الأشجار", "Rustling Leaves", SoundCategory.NATURE.name, synthProfile = "LEAVES"),
        SoundEntity("snd_wind", "الرياح", "Gentle Wind", SoundCategory.NATURE.name, synthProfile = "WIND"),
        SoundEntity("snd_garden", "الحدائق", "Calm Garden", SoundCategory.NATURE.name, synthProfile = "GARDEN"),
        SoundEntity("snd_morning_nature", "الطبيعة في الصباح", "Morning Nature", SoundCategory.NATURE.name, synthProfile = "MORNING"),

        // Night
        SoundEntity("snd_night_ambient", "أصوات الليل الطبيعية", "Night Ambience", SoundCategory.NIGHT.name, synthProfile = "NIGHT"),
        SoundEntity("snd_crickets", "الحشرات الليلية", "Night Crickets", SoundCategory.NIGHT.name, synthProfile = "CRICKETS"),
        SoundEntity("snd_night_wind", "الرياح الليلية", "Night Wind", SoundCategory.NIGHT.name, synthProfile = "NIGHT_WIND"),

        // Places
        SoundEntity("snd_cafe", "مقهى هادئ", "Quiet Cafe", SoundCategory.PLACES.name, synthProfile = "CAFE"),
        SoundEntity("snd_library", "مكتبة", "Library Ambience", SoundCategory.PLACES.name, synthProfile = "LIBRARY"),
        SoundEntity("snd_fireplace", "مدفأة", "Fireplace", SoundCategory.PLACES.name, synthProfile = "FIREPLACE"),
        SoundEntity("snd_city_rain", "أمطار المدينة", "City Rain", SoundCategory.PLACES.name, synthProfile = "CITY_RAIN")
    )

    val wallpapers: List<BuiltInWallpaper> = listOf(
        // Forests
        BuiltInWallpaper("wp_forest_mist", "ضباب الغابة", "Misty Forest", WallpaperCategory.FORESTS, listOf(0xFF07130F, 0xFF123228, 0xFF1D4D3E), LiveWallpaperEffect.LEAVES),
        BuiltInWallpaper("wp_forest_deep", "أعماق الصنوبر", "Deep Pine", WallpaperCategory.FORESTS, listOf(0xFF050E0B, 0xFF0D241C, 0xFF214A3B), LiveWallpaperEffect.NONE),

        // Oceans & Seas
        BuiltInWallpaper("wp_ocean_abyss", "أعماق المحيط", "Ocean Abyss", WallpaperCategory.OCEANS, listOf(0xFF050E17, 0xFF0A2639, 0xFF134863), LiveWallpaperEffect.WATER),
        BuiltInWallpaper("wp_ocean_horizon", "أفق البحر الهادئ", "Calm Sea Horizon", WallpaperCategory.OCEANS, listOf(0xFF071821, 0xFF0E3A4A, 0xFF1D6273), LiveWallpaperEffect.WATER),

        // Waterfalls & Rivers
        BuiltInWallpaper("wp_waterfall_emerald", "شلال الزمرد", "Emerald Falls", WallpaperCategory.WATERFALLS, listOf(0xFF07191A, 0xFF113F42, 0xFF2B6F73), LiveWallpaperEffect.WATER),
        BuiltInWallpaper("wp_river_dusk", "نهر الغسق", "Dusk River", WallpaperCategory.WATERFALLS, listOf(0xFF0C151D, 0xFF193545, 0xFF2B5B6E), LiveWallpaperEffect.WATER),

        // Rain
        BuiltInWallpaper("wp_rain_window", "مطر الليل على الزجاج", "Night Rain Glass", WallpaperCategory.RAIN, listOf(0xFF090F14, 0xFF182733, 0xFF2B4152), LiveWallpaperEffect.RAIN),
        BuiltInWallpaper("wp_rain_canopy", "مطر الغابة الداكن", "Forest Downpour", WallpaperCategory.RAIN, listOf(0xFF081110, 0xFF142A27, 0xFF23423E), LiveWallpaperEffect.RAIN),

        // Sky & Stars
        BuiltInWallpaper("wp_stars_midnight", "سماء النجوم", "Midnight Stars", WallpaperCategory.SKY_STARS, listOf(0xFF04060D, 0xFF0D1429, 0xFF1D294D), LiveWallpaperEffect.STARS),
        BuiltInWallpaper("wp_aurora_calm", "شفق قطبي هادئ", "Quiet Aurora", WallpaperCategory.SKY_STARS, listOf(0xFF050B14, 0xFF0E3138, 0xFF1F5D52), LiveWallpaperEffect.STARS),

        // Mountains
        BuiltInWallpaper("wp_mountain_shadow", "ظلال الجبال", "Mountain Shadow", WallpaperCategory.MOUNTAINS, listOf(0xFF0B0E14, 0xFF1C2636, 0xFF34485E), LiveWallpaperEffect.CLOUDS),
        BuiltInWallpaper("wp_mountain_fog", "قمم في الضباب", "Misty Peaks", WallpaperCategory.MOUNTAINS, listOf(0xFF10161C, 0xFF25323E, 0xFF435666), LiveWallpaperEffect.CLOUDS),

        // Flowers & Plants
        BuiltInWallpaper("wp_botanical_sage", "أوراق الميرمية", "Botanical Sage", WallpaperCategory.FLOWERS, listOf(0xFF0B1410, 0xFF1D352A, 0xFF385E4C), LiveWallpaperEffect.LEAVES),
        BuiltInWallpaper("wp_lotus_dusk", "لوتس الغسق", "Dusk Lotus", WallpaperCategory.FLOWERS, listOf(0xFF140E1A, 0xFF2D1F38, 0xFF543C5E), LiveWallpaperEffect.NONE),

        // Sunrise & Sunset
        BuiltInWallpaper("wp_sunset_ember", "غروب هادئ", "Calm Sunset", WallpaperCategory.SUNRISE_SUNSET, listOf(0xFF120C14, 0xFF3D2130, 0xFF7D453B), LiveWallpaperEffect.CLOUDS),
        BuiltInWallpaper("wp_sunrise_mist", "فجر الضباب", "Misty Sunrise", WallpaperCategory.SUNRISE_SUNSET, listOf(0xFF0E1621, 0xFF293B4E, 0xFF6B5B53), LiveWallpaperEffect.CLOUDS),

        // Landscapes
        BuiltInWallpaper("wp_valley_calm", "الوادي الهادئ", "Serene Valley", WallpaperCategory.LANDSCAPES, listOf(0xFF091315, 0xFF1A3436, 0xFF3B6158), LiveWallpaperEffect.CLOUDS),
        BuiltInWallpaper("wp_desert_night", "ليل الصحراء", "Desert Night", WallpaperCategory.LANDSCAPES, listOf(0xFF0D0B0E, 0xFF241E22, 0xFF4D3E36), LiveWallpaperEffect.STARS),

        // Dark
        BuiltInWallpaper("wp_dark_obsidian", "أوبسيديان داكن", "Obsidian Void", WallpaperCategory.DARK, listOf(0xFF050708, 0xFF0B1014, 0xFF131A20), LiveWallpaperEffect.NONE),
        BuiltInWallpaper("wp_dark_slate", "رمادي ليلي فخم", "Midnight Slate", WallpaperCategory.DARK, listOf(0xFF0A0D10, 0xFF151C22, 0xFF1E2830), LiveWallpaperEffect.NONE),

        // Minimal
        BuiltInWallpaper("wp_minimal_fog", "ضباب بسيط", "Minimal Fog", WallpaperCategory.MINIMAL, listOf(0xFF0F1619, 0xFF1A262B, 0xFF24343B), LiveWallpaperEffect.NONE),
        BuiltInWallpaper("wp_minimal_moss", "هدوء الطحلب", "Minimal Moss", WallpaperCategory.MINIMAL, listOf(0xFF0D1412, 0xFF182622, 0xFF233832), LiveWallpaperEffect.NONE)
    )

    val scenes: List<SceneEntity> by lazy {
        val json = Json { encodeDefaults = true }
        listOf(
            SceneEntity(
                name = "Rainy Night",
                wallpaperId = "wp_rain_window",
                liveEffect = LiveWallpaperEffect.RAIN.name,
                clockStyle = ClockStyle.FLIP.name,
                accentHex = 0xFF5FA8B8,
                entriesJson = json.encodeToString(
                    listOf(
                        SoundTrackMixEntry("snd_rain_window", 0.72f),
                        SoundTrackMixEntry("snd_thunder", 0.28f)
                    )
                ),
                isBuiltIn = true
            ),
            SceneEntity(
                name = "Forest Morning",
                wallpaperId = "wp_forest_mist",
                liveEffect = LiveWallpaperEffect.LEAVES.name,
                clockStyle = ClockStyle.MINIMAL.name,
                accentHex = 0xFF3FA98F,
                entriesJson = json.encodeToString(
                    listOf(
                        SoundTrackMixEntry("snd_birds", 0.55f),
                        SoundTrackMixEntry("snd_stream", 0.45f),
                        SoundTrackMixEntry("snd_leaves", 0.30f)
                    )
                ),
                isBuiltIn = true
            ),
            SceneEntity(
                name = "Ocean Calm",
                wallpaperId = "wp_ocean_abyss",
                liveEffect = LiveWallpaperEffect.WATER.name,
                clockStyle = ClockStyle.TRANSPARENT.name,
                accentHex = 0xFF3A8FB7,
                entriesJson = json.encodeToString(
                    listOf(
                        SoundTrackMixEntry("snd_ocean_waves", 0.75f),
                        SoundTrackMixEntry("snd_wind", 0.25f)
                    )
                ),
                isBuiltIn = true
            ),
            SceneEntity(
                name = "Cozy Library",
                wallpaperId = "wp_dark_slate",
                liveEffect = LiveWallpaperEffect.NONE.name,
                clockStyle = ClockStyle.ELEGANT.name,
                accentHex = 0xFFD69F59,
                entriesJson = json.encodeToString(
                    listOf(
                        SoundTrackMixEntry("snd_library", 0.50f),
                        SoundTrackMixEntry("snd_fireplace", 0.45f),
                        SoundTrackMixEntry("snd_rain_light", 0.30f)
                    )
                ),
                isBuiltIn = true
            )
        )
    }
}
