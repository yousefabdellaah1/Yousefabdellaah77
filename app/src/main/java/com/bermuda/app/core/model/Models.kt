package com.bermuda.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage(val code: String, val labelEn: String, val labelAr: String) {
    ARABIC("ar", "Arabic", "العربية"),
    ENGLISH("en", "English", "English")
}

@Serializable
enum class ThemeMode(val labelEn: String, val labelAr: String) {
    DARK("Dark", "داكن"),
    LIGHT("Light", "فاتح"),
    SYSTEM("System", "النظام")
}

@Serializable
enum class AccentPreset(val hex: Long, val labelEn: String, val labelAr: String) {
    FOREST(0xFF3FA98F, "Forest Emerald", "زمرد الغابة"),
    OCEAN(0xFF3A8FB7, "Ocean Blue", "أزرق المحيط"),
    TEAL(0xFF2FA4A9, "Deep Lagoon", "لاجون عميق"),
    MOSS(0xFF6DA36A, "Quiet Moss", "طحلب هادئ"),
    SLATE(0xFF7D93A8, "Mist Slate", "رمادي الضباب"),
    AMBER(0xFFD69F59, "Warm Ember", "كهرمان دافئ")
}

@Serializable
enum class FontChoice(val labelEn: String, val labelAr: String) {
    SANS("Clean Sans", "حديث"),
    SERIF("Classic Serif", "كلاسيكي"),
    MONOSPACE("Mono Digital", "رقمي أحادي"),
    CURSIVE("Soft Script", "ناعم")
}

@Serializable
enum class ClockStyle(val labelEn: String, val labelAr: String, val descriptionAr: String) {
    DIGITAL("Digital", "رقمية", "ساعة رقمية واضحة ومتوازنة"),
    FLIP("Flip Clock", "مقلوبة", "بطاقات وقت كلاسيكية متباينة"),
    ANALOG("Analog", "عقارب", "قرص ساعة هادئ بعقارب انسيابية"),
    MINIMAL("Minimal", "بسيطة", "أرقام رفيعة بتركيز بصري فائق"),
    RETRO("Retro", "عتيقة", "طابع LED دافئ مستوحى من الثمانينات"),
    TYPOGRAPHY("Typography", "نصية", "عرض الوقت بأسلوب طباعي فني"),
    TRANSPARENT("Transparent", "شفافة", "إطار زجاجي شفاف فوق الخلفية"),
    LARGE_NUMBER("Large Number", "أرقام ضخمة", "أرقام عملاقة عمودية تملأ الشاشة"),
    NEON("Neon", "نيون", "توهج خافت وأنيق على خلفية داكنة"),
    ELEGANT("Elegant", "أنيقة", "أسلوب Serif فاخر بمساحات مريحة"),
    MODERN("Modern", "عصرية", "تصميم مزدوج مع حلقة ثوانٍ ديناميكية")
}

@Serializable
enum class ClockPosition(val labelEn: String, val labelAr: String) {
    TOP("Top", "أعلى"),
    CENTER("Center", "وسط"),
    BOTTOM("Bottom", "أسفل")
}

@Serializable
enum class OrientationPreference(val labelEn: String, val labelAr: String) {
    AUTO("Auto Rotate", "تدوير تلقائي"),
    PORTRAIT("Portrait", "طولي"),
    LANDSCAPE("Landscape", "عرضي")
}

@Serializable
enum class WallpaperCategory(val labelEn: String, val labelAr: String) {
    FORESTS("Forests", "الغابات"),
    OCEANS("Oceans & Seas", "البحار والمحيطات"),
    WATERFALLS("Waterfalls & Rivers", "الشلالات والأنهار"),
    RAIN("Rain", "الأمطار"),
    SKY_STARS("Sky & Stars", "السماء والنجوم"),
    MOUNTAINS("Mountains", "الجبال"),
    FLOWERS("Flowers & Plants", "الزهور والنباتات"),
    SUNRISE_SUNSET("Sunrise & Sunset", "الشروق والغروب"),
    LANDSCAPES("Landscapes", "المناظر الطبيعية"),
    DARK("Dark", "الخلفيات الداكنة"),
    MINIMAL("Minimal", "الخلفيات البسيطة"),
    IMPORTED("My Photos", "صوري المضافة")
}

@Serializable
enum class LiveWallpaperEffect(val labelEn: String, val labelAr: String) {
    NONE("Static", "ثابتة"),
    RAIN("Rain", "مطر متحرك"),
    WATER("Water Ripples", "حركة المياه"),
    CLOUDS("Drifting Clouds", "حركة السحاب"),
    LEAVES("Falling Leaves", "أوراق الأشجار"),
    STARS("Twinkling Stars", "النجوم المتلألئة")
}

@Serializable
enum class SoundCategory(val labelEn: String, val labelAr: String) {
    RAIN("Rain", "المطر"),
    WATER("Water", "المياه"),
    NATURE("Nature", "الطبيعة"),
    NIGHT("Night", "أصوات الليل"),
    PLACES("Places", "أجواء الأماكن"),
    IMPORTED("Imported", "صوتياتي")
}

@Serializable
enum class TaskPriority(val labelEn: String, val labelAr: String, val rank: Int) {
    HIGH("High", "عالية", 3),
    MEDIUM("Medium", "متوسطة", 2),
    LOW("Low", "منخفضة", 1)
}

@Serializable
enum class TaskFilter(val labelEn: String, val labelAr: String) {
    TODAY("Today", "اليوم"),
    TOMORROW("Tomorrow", "الغد"),
    UPCOMING("Upcoming", "القادمة"),
    OVERDUE("Overdue", "المتأخرة"),
    COMPLETED("Completed", "المكتملة"),
    ALL("All", "الكل")
}

@Serializable
enum class FocusMode(val labelEn: String, val labelAr: String) {
    POMODORO("Pomodoro", "بومودورو"),
    COUNTDOWN("Countdown", "تنازلي"),
    STOPWATCH("Stopwatch", "مؤقت عادي")
}

@Serializable
data class ClockConfig(
    val style: ClockStyle = ClockStyle.MODERN,
    val sizeScale: Float = 1.0f,
    val colorHex: Long = 0xFFEAF2F0,
    val useAccentColor: Boolean = false,
    val fontChoice: FontChoice = FontChoice.SANS,
    val position: ClockPosition = ClockPosition.CENTER,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val is24Hour: Boolean = false,
    val alpha: Float = 0.96f,
    val letterSpacingSp: Float = 1.5f
)

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentPreset: AccentPreset = AccentPreset.FOREST,
    val customAccentHex: Long? = null,
    val fontChoice: FontChoice = FontChoice.SANS,
    val clockConfig: ClockConfig = ClockConfig(),
    val activeWallpaperId: String = "wp_forest_mist",
    val liveEffect: LiveWallpaperEffect = LiveWallpaperEffect.NONE,
    val wallpaperDimAlpha: Float = 0.35f,
    val showHomeTasks: Boolean = true,
    val showHomeAudioControls: Boolean = true,
    val minimalClockOnlyMode: Boolean = false,
    val immersiveFullScreen: Boolean = false,
    val keepScreenOn: Boolean = false,
    val orientationPreference: OrientationPreference = OrientationPreference.AUTO,
    val autoPlaySoundOnOpen: Boolean = false,
    val lastActiveMixId: String? = null,
    val focusWorkMinutes: Int = 25,
    val focusBreakMinutes: Int = 5,
    val focusTotalSessions: Int = 4,
    val focusChimeEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val batterySaverAnimations: Boolean = false
)

@Serializable
data class SoundTrackMixEntry(
    val soundId: String,
    val volume: Float = 0.6f,
    val isMuted: Boolean = false
)

@Serializable
data class BuiltInWallpaper(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val category: WallpaperCategory,
    val gradientColors: List<Long>,
    val defaultLiveEffect: LiveWallpaperEffect = LiveWallpaperEffect.NONE
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAtMillis: Long,
    val settings: AppSettings,
    val tasks: List<TaskBackupItem>,
    val notes: List<NoteBackupItem>,
    val mixes: List<MixBackupItem>,
    val scenes: List<SceneBackupItem>,
    val focusSessions: List<FocusBackupItem>
)

@Serializable
data class TaskBackupItem(
    val title: String,
    val description: String,
    val notes: String,
    val dueDateEpochDay: Long,
    val dueTimeMinutes: Int?,
    val priority: String,
    val isCompleted: Boolean,
    val reminderEnabled: Boolean,
    val categoryTag: String,
    val createdAt: Long
)

@Serializable
data class NoteBackupItem(
    val title: String,
    val content: String,
    val category: String,
    val isPinned: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class MixBackupItem(
    val name: String,
    val entriesJson: String,
    val createdAt: Long
)

@Serializable
data class SceneBackupItem(
    val name: String,
    val wallpaperId: String,
    val liveEffect: String,
    val clockStyle: String,
    val accentHex: Long,
    val entriesJson: String,
    val showTasks: Boolean,
    val showAudioControls: Boolean,
    val showDate: Boolean,
    val showSeconds: Boolean,
    val dimAlpha: Float
)

@Serializable
data class FocusBackupItem(
    val mode: String,
    val durationSeconds: Int,
    val completedAt: Long,
    val label: String
)
