# BERMUDA — Android Native App

> **Your time. Your space. Your calm.**
> **وقتك. مساحتك. هدوؤك.**

تطبيق Android Native حقيقي مبني بلغة **Kotlin** و **Jetpack Compose** مع **Room Database** و **DataStore** و **Media3 ExoPlayer**، يعمل **Offline** بالكامل في وظائفه الأساسية.

---

## المعمارية والقرارات التقنية

1. **إدارة البيانات الدائمة (Offline-First Persistence):**
   - **Room Database (`bermuda_database.db`):** لحفظ المهام (`tasks`)، الملاحظات (`notes`)، الصوتيات المستوردة (`sounds`)، الخلطات (`sound_mixes`)، الخلفيات المضافة (`custom_wallpapers` و `favorite_wallpapers`)، سجل جلسات التركيز (`focus_sessions`)، والمشاهد (`scenes`).
   - **DataStore Preferences:** لحفظ جميع إعدادات المظهر، اللغة، الساعة، الشاشة، البطارية، والاتجاه.
   - **نسخ التخزين المحلي (`FileImportManager`):** أي صورة أو ملف صوتي يختاره المستخدم عبر **Android Photo Picker** أو مدير الملفات يتم نسخه فعليًا داخل مساحة التطبيق الخاصة (`filesDir/wallpapers` و `filesDir/imported_audio`) لضمان عدم فقدانه بعد إغلاق التطبيق أو إعادة تشغيل الهاتف.
   - **النسخ الاحتياطي (`BackupManager`):** تصدير واستعادة جميع البيانات والإعدادات بصيغة **JSON** عبر Storage Access Framework. (حذف التطبيق نفسه قد يحذف بياناته المحلية إذا لم تحتفظ بنسخة احتياطية خارجية).

2. **محرك الصوتيات المتعدد المسارات (`AmbientAudioEngine` + `AmbientAudioService`):**
   - **لماذا نستخدم مولّد الصوت الإجرائي `ProceduralSoundTrack` (`AudioTrack` PCM) مع `Media3 ExoPlayer`؟**
     - حتى يعمل التطبيق فورًا **Offline** دون تضخيم حجم الـ APK بعشرات الميجابايت من ملفات MP3 أو الاعتماد على روابط إنترنت قد تتعطل، تُولَّد أصوات الطبيعة المدمجة الـ **25** (المطر، المياه، الطبيعة، الليل، الأماكن) بحلقات صوتية ناعمة ومتداخلة (Seamless Crossfade Loops) دون فواصل.
     - الملفات الصوتية التي يستوردها المستخدم (`MP3`, `WAV`, `M4A`, `OGG`) تُشغَّل عبر **Media3 ExoPlayer** بوضع التكرار السلس `REPEAT_MODE_ONE`.
   - يدعم التشغيل في الخلفية عبر **Foreground Service** (`foregroundServiceType="mediaPlayback"`) مع إشعار للتحكم في التشغيل/الإيقاف المؤقت والإيقاف الكامل.

3. **الساعات والخلفيات:**
   - **11 شكلًا للساعة** في `ClockRenderers.kt`: `Digital`, `Flip`, `Analog`, `Minimal`, `Retro`, `Typography`, `Transparent`, `Large Number`, `Neon`, `Elegant`, `Modern` مع معاينة فورية وتخصيص الحجم والشفافية واللون والخط والموضع والثواني ونظام 12/24 ساعة.
   - **22 خلفية مدمجة مقسمة إلى 11 تصنيفًا** + استيراد صور من المعرض/مدير الملفات + **5 تأثيرات حية اختيارية** (`Rain`, `Water Ripples`, `Drifting Clouds`, `Falling Leaves`, `Twinkling Stars`) مع خيار إيقاف الحركات لتوفير البطارية.

4. **الإنتاجية والتركيز:**
   - **المهام (`TasksScreen`):** اليوم، الغد، القادمة، المتأخرة، المكتملة، الكل، بحث، أولوية، ملاحظات، تعديل، حذف.
   - **مؤقت التركيز (`FocusTimerScreen`):** `Pomodoro`، `Countdown`، `Stopwatch`، نغمة بداية ونهاية، وإحصائيات يومية/أسبوعية وسجل جلسات.
   - **المفكرة (`NotesScreen`):** إنشاء، تعديل، بحث، تصنيف، تثبيت، وحفظ تلقائي عند الإغلاق.
   - **المشاهد (`ScenesScreen`):** مشاهد جاهزة (`Rainy Night`, `Forest Morning`, `Ocean Calm`, `Cozy Library`) + حفظ حالتك الحالية كمشهد مخصص.

---

## طريقة بناء ملف APK وتثبيته

> ملاحظة: لأن بيئة التوليد لا تحتوي على Android SDK، تم تسليم مشروع Android Studio كامل وقابل للبناء مباشرة بطريقتين:

### الطريقة الأولى: عبر Android Studio (موصى بها)
1. فك الضغط عن `BERMUDA-Android-Project.zip`.
2. افتح مجلد `BERMUDA` من داخل **Android Studio** (إصدار Koala أو أحدث مع JDK 17).
3. انتظر حتى ينتهي **Gradle Sync** من تحميل المكتبات.
4. من القائمة العلوية اختر:
   `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`.
5. ستجد ملف APK في المسار:
   `app/build/outputs/apk/debug/app-debug.apk`
6. انقله إلى هاتفك الأندرويد واضغط عليه لتثبيته (مع السماح بالتثبيت من مصادر غير معروفة عند الطلب).

### الطريقة الثانية: بناء تلقائي عبر GitHub Actions (بدون تثبيت Android Studio)
1. ارفع محتويات مجلد `BERMUDA` إلى مستودع (Repository) على GitHub.
2. سيبدأ ملف `.github/workflows/build-apk.yml` تلقائيًا في بناء الـ APK.
3. من تبويب **Actions** افتح أحدث عملية بناء وحمّل الملف `BERMUDA-debug-apk`.

---

## طريقة تعديل المشروع مستقبلًا
- **إضافة صوتيات MP3 مدمجة:** ضع الملفات في `app/src/main/res/raw/` وأضفها في `BuiltInContent.kt`، ثم حدّث `startTrackInternal()` في `AmbientAudioEngine.kt` لاستخدام `MediaItem.fromUri("android.resource://${context.packageName}/raw/...")`.
- **إضافة شكل ساعة جديد:** أضف عنصرًا في `enum class ClockStyle` داخل `Models.kt` ثم نفّذ رسمه داخل `when (config.style)` في `ClockRenderers.kt`.
- **تعديل قاعدة البيانات:** عند إضافة حقول جديدة لـ Entities، ارفع `version` في `BermudaDatabase.kt` وأضف `Migration` مناسبة للحفاظ على بيانات المستخدمين.
