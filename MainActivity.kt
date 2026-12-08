package com.mdmoniruzzaman.datemate

import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Public
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Extension
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import java.time.Duration
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.heightIn
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.border
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.drawscope.DrawScope
import java.time.Instant
import java.time.ZoneId

private enum class DayPhase { DAY, EVENING, NIGHT }

private data class DynamicBottomTheme(
    val top: Color, val bottom: Color,
    val hillBack: Color, val hillFront: Color,
    val card: Color, val border: Color,
    val primary: Color, val secondary: Color,
    val accent: Color, val nav: Color,
    val stars: Boolean
)

private fun dateMatePhase(now: LocalDateTime, sunrise: LocalTime, sunset: LocalTime): DayPhase {
    val t = now.toLocalTime()
    return when {
        t >= sunset.minusMinutes(90) && t < sunset.plusMinutes(90) -> DayPhase.EVENING
        t >= sunset.plusMinutes(90) || t < sunrise.plusMinutes(90) -> DayPhase.NIGHT
        else -> DayPhase.DAY
    }
}

private fun dateMateBottomTheme(phase: DayPhase, dark: Boolean): DynamicBottomTheme {
    if (dark) return when (phase) {
        DayPhase.DAY -> DynamicBottomTheme(
            Color(0xFF183C32), Color(0xFF10251F), Color(0xFF245344),
            Color(0xFF173D32), Color(0xD91B3029), Color(0x334ED6A5),
            Color(0xFFE8F8F0), Color(0xFFAACFC0), Color(0xFF70DDB2),
            Color(0xF20B1914), false
        )
        DayPhase.EVENING -> DynamicBottomTheme(
            Color(0xFF49334D), Color(0xFF211B30), Color(0xFF62445F),
            Color(0xFF39283F), Color(0xD92D2334), Color(0x33E4A8D4),
            Color(0xFFFFF0F7), Color(0xFFD6B8D0), Color(0xFFFFB27D),
            Color(0xF2191422), false
        )
        DayPhase.NIGHT -> DynamicBottomTheme(
            Color(0xFF0E241F), Color(0xFF071210), Color(0xFF13332C),
            Color(0xFF0B1F1B), Color(0xD9162922), Color(0x3348C9B0),
            Color(0xFFE8F8F5), Color(0xFF88B8AD), Color(0xFF48C9B0),
            Color(0xF2060E0C), true
        )
    }
    return when (phase) {
        DayPhase.DAY -> DynamicBottomTheme(
            Color(0xFFDDF3E8), Color(0xFFF3FAF6), Color(0xFFB8E2CE),
            Color(0xFF96D1B6), Color(0xDFFFFFFF), Color(0x1F176B50),
            Color(0xFF112E26), Color(0xFF3E6358), Color(0xFF1B8A6B),
            Color(0xF2112A24), false
        )
        DayPhase.EVENING -> DynamicBottomTheme(
            Color(0xFFFCE4C8), Color(0xFFEBD9F2), Color(0xFFD8B8E0),
            Color(0xFFB996C7), Color(0xD9FFFFFF), Color(0x26A05A9A),
            Color(0xFF2E1438), Color(0xFF633D70), Color(0xFFD96B27),
            Color(0xF223132B), false
        )
        DayPhase.NIGHT -> DynamicBottomTheme(
            Color(0xFF0E241F), Color(0xFF071210), Color(0xFF13332C),
            Color(0xFF0B1F1B), Color(0xD9162922), Color(0x3348C9B0),
            Color(0xFFE8F8F5), Color(0xFF88B8AD), Color(0xFF48C9B0),
            Color(0xF2060E0C), true
        )
    }
}

@Composable
private fun DynamicNatureCanvas(theme: DynamicBottomTheme, modifier: Modifier = Modifier) {
    val twinkle = rememberInfiniteTransition(label = "natureTwinkle")
    val alpha by twinkle.animateFloat(
        initialValue = 0.25f, targetValue = 0.9f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                1800, easing = androidx.compose.animation.core.FastOutSlowInEasing
            ),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
        ),
        label = "starAlpha"
    )
    val stars = remember {
        List(28) { Offset(kotlin.random.Random.nextFloat(), kotlin.random.Random.nextFloat() * 0.6f) }
    }
    Canvas(modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(theme.top, theme.bottom)))
        if (theme.stars) {
            stars.forEachIndexed { i, point ->
                drawCircle(
                    Color.White.copy(alpha = if (i % 3 == 0) alpha else 0.42f),
                    radius = if (i % 4 == 0) 2.dp.toPx() else 1.dp.toPx(),
                    center = Offset(point.x * size.width, point.y * size.height)
                )
            }
        }
        val back = Path().apply {
            moveTo(0f, size.height * 0.72f)
            cubicTo(size.width * 0.25f, size.height * 0.55f,
                size.width * 0.45f, size.height * 0.82f,
                size.width * 0.7f, size.height * 0.65f)
            cubicTo(size.width * 0.85f, size.height * 0.56f,
                size.width * 0.94f, size.height * 0.66f,
                size.width, size.height * 0.61f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(back, theme.hillBack)
        val front = Path().apply {
            moveTo(0f, size.height * 0.83f)
            cubicTo(size.width * 0.3f, size.height * 0.68f,
                size.width * 0.55f, size.height * 0.95f,
                size.width, size.height * 0.76f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(front, theme.hillFront)
    }
}

@Composable
private fun GlassActionPill(
    title: String, icon: ImageVector, theme: DynamicBottomTheme,
    modifier: Modifier = Modifier, compact: Boolean = false, onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(if (compact) 32.dp else 39.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = theme.card.copy(alpha = 0.86f),
        border = androidx.compose.foundation.BorderStroke(1.dp, theme.border),
        shadowElevation = 1.dp
    ) {
        Row(
            Modifier.padding(horizontal = if (compact) 3.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = theme.accent, modifier = Modifier.size(if (compact) 12.dp else 14.dp))
            Spacer(Modifier.width(if (compact) 2.dp else 3.dp))
            Text(title, color = theme.primary,
                fontWeight = FontWeight.SemiBold, maxLines = 1,
                fontSize = if (compact) 8.sp else 9.sp)
        }
    }
}

@Composable
private fun DateMateExpandableNavBar(
    selectedPage: Page,
    darkTheme: Boolean,
    onItemSelected: (Page) -> Unit
) {
    val pages = listOf(Page.HOME, Page.MEDICINE, Page.NOTES, Page.VALIDITY, Page.EXPIRY)
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
        shape = RoundedCornerShape(36.dp),
        color = if (darkTheme) Color(0xF20B1914) else Color(0xF2112A24),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        shadowElevation = 12.dp
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            pages.forEach { item ->
                val selected = selectedPage == item
                val label = when (item) {
                    Page.HOME -> tr("Home", "হোম")
                    Page.MEDICINE -> tr("Medicine", "ওষুধ")
                    Page.NOTES -> tr("Notes", "নোট")
                    Page.VALIDITY -> tr("Validity", "মেয়াদ")
                    else -> tr("Product", "পণ্য")
                }
                Row(
                    modifier = Modifier
                        .weight(if (selected) 1.5f else 1f)
                        .height(43.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            if (selected) {
                                if (darkTheme) Color(0xFF245C48) else Color(0xFFBDEBD7)
                            } else Color.Transparent
                        )
                        .clickable { onItemSelected(item) }
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = bottomNavDrawable(item)),
                        contentDescription = label,
                        colorFilter = ColorFilter.tint(
                            if (selected) {
                                if (darkTheme) Color(0xFFB8EBD4) else Color(0xFF075B40)
                            } else Color.White.copy(alpha = 0.78f)
                        ),
                        modifier = Modifier.size(21.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            label,
                            color = if (darkTheme) Color(0xFFE8F8F0) else Color(0xFF064E3B),
                            fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun createDateMateQrBitmap(payload: String, size: Int = 600): Bitmap? {
    return try {
        val matrix = QRCodeWriter().encode(
            payload,
            BarcodeFormat.QR_CODE,
            size,
            size
        )
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                pixels[y * size + x] =
                    if (matrix[x, y]) android.graphics.Color.BLACK
                    else android.graphics.Color.WHITE
            }
        }
        Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    } catch (_: Exception) {
        null
    }
}

val LocalNavy = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFF064E3B) }
val LocalBlue = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFF087A45) }
val LocalPale = androidx.compose.runtime.staticCompositionLocalOf { Color(0xFFF1F7F3) }
val LocalSurface = androidx.compose.runtime.staticCompositionLocalOf { Color.White }
val LocalLanguage = androidx.compose.runtime.staticCompositionLocalOf { "en" }

@Composable
fun tr(english: String, bangla: String): String =
    if (LocalLanguage.current == "bn") bangla else english

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = DateMateDatabase.getInstance(applicationContext)
        // Rebuild alarms on every app launch as a safeguard after force-stop or app update.
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            val now = System.currentTimeMillis()
            database.noteDao().getAlarmNotes().forEach { item ->
                item.alarmAtMillis?.takeIf { it > now }?.let {
                    AlarmScheduler.scheduleNote(applicationContext, item.id, "DateMate Note", item.body, it)
                }
                decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { at -> AlarmScheduler.scheduleExtra(applicationContext, "notes", item.id, "DateMate Note", item.body, at) }
            }
            database.validityDao().getAlarmItems().forEach { item ->
                item.alarmAtMillis?.takeIf { it > now }?.let {
                    AlarmScheduler.scheduleValidity(applicationContext, item.id, item.name, item.note, it)
                }
                decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { at -> AlarmScheduler.scheduleExtra(applicationContext, "validity", item.id, item.name, item.note, at) }
            }
            database.medicineDao().getAll().forEach { medicine ->
                MedicineAlarmScheduler.scheduleNext(applicationContext, medicine)
            }
            database.reminderDao().getAll().forEach { item ->
                val at = item.alarmAtMillis
                at?.takeIf { it > now }?.let {
                    AlarmScheduler.scheduleReminder(applicationContext, item.id, item.name, item.note, it)
                }
                decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { at -> AlarmScheduler.scheduleExtra(applicationContext, "reminder", item.id, item.name, item.note, at) }
            }
        }
        val initialDestination = intent.getStringExtra("destinationType")
        val initialDestinationId = intent.getLongExtra("destinationId", -1L).takeIf { it > 0L }
        setContent { DateMateApp(database, initialDestination, initialDestinationId) }
    }
}

private suspend fun rescheduleAllAlarms(context: android.content.Context, database: DateMateDatabase) {
    kotlinx.coroutines.withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        database.noteDao().getAlarmNotes().forEach { item ->
            item.alarmAtMillis?.takeIf { it > now }?.let {
                AlarmScheduler.scheduleNote(context, item.id, "DateMate Note", item.body, it)
            }
            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                AlarmScheduler.scheduleExtra(context, "notes", item.id, "DateMate Note", item.body, it)
            }
        }
        database.validityDao().getAlarmItems().forEach { item ->
            item.alarmAtMillis?.takeIf { it > now }?.let {
                AlarmScheduler.scheduleValidity(context, item.id, item.name, item.note, it)
            }
            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                AlarmScheduler.scheduleExtra(context, "validity", item.id, item.name, item.note, it)
            }
        }
        database.medicineDao().getAll().forEach { medicine ->
            MedicineAlarmScheduler.scheduleNext(context, medicine)
        }
        database.reminderDao().getAll().forEach { item ->
            item.alarmAtMillis?.takeIf { it > now }?.let {
                AlarmScheduler.scheduleReminder(context, item.id, item.name, item.note, it)
            }
            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                AlarmScheduler.scheduleExtra(context, "reminder", item.id, item.name, item.note, it)
            }
        }
    }
}

private enum class Page(val title: String, val bangla: String, val icon: ImageVector) {
    HOME("Home", "হোম", Icons.Default.Home), DATE("Calendar", "ক্যালেন্ডার", Icons.Default.CalendarMonth), MEDICINE("Medicine", "ওষুধ", Icons.Default.Medication),
    NOTES("Personal Notes", "ব্যক্তিগত নোট", Icons.Default.Notes), VALIDITY("Validity Tracker", "মেয়াদ ট্র্যাকার", Icons.Default.Timelapse),
    EXPIRY("Product Tracker", "পণ্য ট্র্যাকার", Icons.Default.Inventory2),
    WORLD_CLOCK("World Clock", "বিশ্ব ঘড়ি", Icons.Default.AccessTime),
    DAY_CYCLE("Day & Night Cycle", "দিন ও রাতের চক্র", Icons.Default.WbSunny)
}

@androidx.annotation.DrawableRes
private fun bottomNavDrawable(page: Page): Int = when (page) {
    Page.HOME -> R.drawable.nav_home
    Page.MEDICINE -> R.drawable.nav_medicine
    Page.NOTES -> R.drawable.nav_notes
    Page.VALIDITY -> R.drawable.nav_validity
    Page.EXPIRY -> R.drawable.nav_product
    else -> R.drawable.nav_home
}

@Composable
private fun DateMateApp(database: DateMateDatabase, initialDestination: String? = null, initialDestinationId: Long? = null) {
    var page by remember(initialDestination) { mutableStateOf(when (initialDestination) {
        "notes" -> Page.NOTES
        "validity" -> Page.VALIDITY
        "expiry" -> Page.EXPIRY
        "medicine" -> Page.MEDICINE
        else -> Page.HOME
    }) }
    var showGames by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showLaunchScreen by remember { mutableStateOf(true) }
    var showMediaSettings by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var showCalendarEvents by remember { mutableStateOf(false) }
    var showCalendarEventForm by remember { mutableStateOf(false) }
    var editingCalendarEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var backPressedOnce by remember { mutableStateOf(false) }
    val contextForBack = androidx.compose.ui.platform.LocalContext.current
    val backAgainMessage = tr("Press back again to exit", "অ্যাপ থেকে বের হতে আবার Back চাপো")
    BackHandler(enabled = true) {
        when {
            showMediaSettings -> showMediaSettings = false
            showAbout -> showAbout = false
            showSettings -> showSettings = false
            showStats -> showStats = false
            showGames -> showGames = false
            showCalendarEventForm -> {
                showCalendarEventForm = false
                editingCalendarEvent = null
            }
            showCalendarEvents -> showCalendarEvents = false
            page != Page.HOME -> page = Page.HOME
            backPressedOnce -> (contextForBack as? android.app.Activity)?.finish()
            else -> {
                backPressedOnce = true
                android.widget.Toast.makeText(contextForBack, backAgainMessage, android.widget.Toast.LENGTH_SHORT).show()
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
                    kotlinx.coroutines.delay(2000); backPressedOnce = false
                }
            }
        }
    }
    val scope = rememberCoroutineScope()
    val appContext = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { appContext.getSharedPreferences("datemate_settings", android.content.Context.MODE_PRIVATE) }
    var anthemPlaying by remember { mutableStateOf(false) }
    var anthemPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }

    fun stopAnthem() {
        val player = anthemPlayer
        anthemPlayer = null
        anthemPlaying = false
        runCatching { if (player?.isPlaying == true) player.stop() }
        runCatching { player?.release() }
    }

    val failedMessage = tr("Could not play anthem", "জাতীয় সংগীত চালানো যায়নি")

    fun playAnthem() {
        if (anthemPlaying) return
        runCatching {
            val player = android.media.MediaPlayer.create(appContext, R.raw.bangladesh_national_anthem)
                ?: error("Anthem audio unavailable")
            val mediaPrefs = appContext.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE)
            val savedVolume = mediaPrefs.getFloat("media_volume", .65f).coerceIn(0f, 1f)
            player.setVolume(savedVolume, savedVolume)
            player.setOnCompletionListener { finished ->
                runCatching { finished.release() }
                if (anthemPlayer === finished) {
                    anthemPlayer = null
                    anthemPlaying = false
                }
            }
            anthemPlayer = player
            anthemPlaying = true
            player.start()
        }.onFailure {
            android.util.Log.e("DateMateAnthem", "Anthem playback failed", it)
            stopAnthem()
            android.widget.Toast.makeText(appContext, failedMessage, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopAnthem() }
    }


    var exactAlarmAllowed by remember {
        mutableStateOf(AlarmScheduler.hasExactAlarmAccess(appContext))
    }
    var notificationsAllowed by remember {
        mutableStateOf(
            android.os.Build.VERSION.SDK_INT < 33 ||
                appContext.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    var showAlarmSetup by remember {
        mutableStateOf(
            !prefs.getBoolean("alarm_permission_setup_seen", false) &&
                (!exactAlarmAllowed || !notificationsAllowed)
        )
    }

    val exactAlarmSetupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        exactAlarmAllowed = AlarmScheduler.hasExactAlarmAccess(appContext)
        if (exactAlarmAllowed) scope.launch { rescheduleAllAlarms(appContext, database) }
    }

    val notificationSetupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsAllowed = granted
    }

    LaunchedEffect(exactAlarmAllowed, notificationsAllowed) {
        if (exactAlarmAllowed && notificationsAllowed) {
            prefs.edit().putBoolean("alarm_permission_setup_seen", true).apply()
            showAlarmSetup = false
        }
    }

    var themeChoice by remember { mutableStateOf(prefs.getString("theme", "system") ?: "system") }
    var languageChoice by remember { mutableStateOf(prefs.getString("language", "en") ?: "en") }
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val darkTheme = themeChoice == "dark" || (themeChoice == "system" && systemDark)
    val notes by database.noteDao().observeAll().collectAsState(initial = emptyList())
    val noteCategories by database.noteCategoryDao().observeAll().collectAsState(initial = emptyList())
    val trackers by database.validityDao().observeAll().collectAsState(initial = emptyList())
    val reminders by database.reminderDao().observeAll().collectAsState(initial = emptyList())
    val medicines by database.medicineDao().observeAll().collectAsState(initial = emptyList())
    val medicineDoseLogs by database.medicineDoseLogDao().observeAll().collectAsState(initial = emptyList())
    val medicineStockEntries by database.medicineStockEntryDao().observeAll().collectAsState(initial = emptyList())
    val calendarEvents by database.calendarEventDao().observeAll().collectAsState(initial = emptyList())
    val calendarHolidays by database.holidayDao().observeAll().collectAsState(initial = emptyList())
    val medicineFormVisible = remember { mutableStateOf(false) }
    val addFabVisible = remember { mutableStateOf(true) }
    val medicineAddRequest = remember { mutableStateOf(0) }
    val notesFormVisible = remember { mutableStateOf(false) }
    val validityFormVisible = remember { mutableStateOf(false) }
    val expiryFormVisible = remember { mutableStateOf(false) }
    var currentWeather by remember { mutableStateOf<CurrentWeather?>(null) }
    var weatherRefreshing by remember { mutableStateOf(false) }
    val weatherRefreshMutex = remember { kotlinx.coroutines.sync.Mutex() }

    suspend fun refreshWeatherNow() {
        if (!weatherRefreshMutex.tryLock()) return
        weatherRefreshing = true
        try {
            val freshWeather = withContext(Dispatchers.IO) {
                fetchCurrentWeather()
            }
            if (freshWeather != null) currentWeather = freshWeather
        } finally {
            weatherRefreshing = false
            weatherRefreshMutex.unlock()
        }
    }
    var holidayCountryCode by remember {
        mutableStateOf(prefs.getString("holiday_country_code", "") ?: "")
    }
    var holidayCountryManual by remember {
        mutableStateOf(prefs.getBoolean("holiday_country_manual", false))
    }

    LaunchedEffect(currentWeather?.countryCode, holidayCountryManual) {
        val detectedCode = currentWeather?.countryCode
            ?.takeIf { it.matches(Regex("[A-Z]{2}")) }

        if (!holidayCountryManual && detectedCode != null &&
            detectedCode != holidayCountryCode
        ) {
            holidayCountryCode = detectedCode
            prefs.edit().putString("holiday_country_code", detectedCode).apply()
        }
    }

    LaunchedEffect(holidayCountryCode) {
        val code = holidayCountryCode.trim().uppercase()
        if (code.matches(Regex("[A-Z]{2}"))) {
            withContext(Dispatchers.IO) {
                val currentYear = LocalDate.now().year
                for (year in (currentYear - 1)..(currentYear + 5)) {
                    val holidays = fetchPublicHolidays(code, year)
                    if (holidays.isNotEmpty()) {
                        database.holidayDao().insertAll(holidays)
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            refreshWeatherNow()
            kotlinx.coroutines.delay(5 * 60 * 1000L)
        }
    }



    val paletteNavy = if (darkTheme) Color(0xFFE4F2EA) else Color(0xFF064E3B)
    val paletteBlue = if (darkTheme) Color(0xFF75D6A5) else Color(0xFF087A45)
    val paletteBackground = if (darkTheme) Color(0xFF101A16) else Color(0xFFF1F7F3)
    val paletteSurface = if (darkTheme) Color(0xFF1B2922) else Color.White
    androidx.compose.runtime.CompositionLocalProvider(
        LocalNavy provides paletteNavy,
        LocalBlue provides paletteBlue,
        LocalPale provides paletteBackground,
        LocalSurface provides paletteSurface,
        LocalLanguage provides languageChoice
    ) {
      MaterialTheme(colorScheme = if (darkTheme) darkColorScheme(primary = paletteBlue, secondary = paletteNavy, background = paletteBackground, surface = paletteSurface) else lightColorScheme(primary = paletteBlue, secondary = paletteNavy, background = paletteBackground, surface = paletteSurface)) {
        Scaffold(
            containerColor = LocalPale.current,
            topBar = {
                if (!showSettings && !showAbout && !showMediaSettings && !showStats && !showGames && page == Page.HOME) {
                    FloatingHomeHeader(
                        weather = currentWeather,
                        anthemPlaying = anthemPlaying,
                        onPlayAnthem = { playAnthem() },
                        onStopAnthem = { stopAnthem() },
                        onSettings = { showSettings = true },
                        onGames = { showGames = true },
                        onAbout = { showAbout = true }
                    )
                }
            },
            floatingActionButton = {
                val formOpen = when (page) {
                    Page.MEDICINE -> medicineFormVisible.value
                    Page.NOTES -> notesFormVisible.value
                    Page.VALIDITY -> validityFormVisible.value
                    Page.EXPIRY -> expiryFormVisible.value
                    else -> true
                }
                if (!showGames && !showSettings && !showAbout && !formOpen && addFabVisible.value &&
                    page in listOf(Page.MEDICINE, Page.NOTES, Page.VALIDITY, Page.EXPIRY)
                ) {
                    FloatingActionButton(
                        onClick = {
                            when (page) {
                                Page.MEDICINE -> medicineAddRequest.value++
                                Page.NOTES -> notesFormVisible.value = true
                                Page.VALIDITY -> validityFormVisible.value = true
                                Page.EXPIRY -> expiryFormVisible.value = true
                                else -> Unit
                            }
                        },
                        containerColor = fabColor(page),
                        contentColor = Color.White
                    ) {
                        Image(
                            painter = painterResource(id = fabDrawable(page)),
                            contentDescription = when (page) {
                                Page.MEDICINE -> tr("Add medicine", "ওষুধ যোগ করুন")
                                Page.NOTES -> tr("Add note", "নোট যোগ করুন")
                                Page.VALIDITY -> tr("Add validity record", "মেয়াদের রেকর্ড যোগ করুন")
                                else -> tr("Add product", "পণ্য যোগ করুন")
                            },
                            modifier = Modifier.size(25.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                    }
                }
            },
            bottomBar = {
                if (!showGames && !showSettings && !showAbout && !showMediaSettings) {
                    DateMateExpandableNavBar(
                        selectedPage = page,
                        darkTheme = darkTheme,
                        onItemSelected = { item ->
                            page = item
                            addFabVisible.value = true
                            medicineAddRequest.value = 0
                            medicineFormVisible.value = false
                            notesFormVisible.value = false
                            validityFormVisible.value = false
                            expiryFormVisible.value = false
                        }
                    )
                }
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize()) {
                when {
                    showStats -> StatisticsScreen(medicineCount = medicines.size, noteCount = notes.size, trackerCount = trackers.size, reminderCount = reminders.size)
                    showMediaSettings -> SoundMediaSettingsScreen(onBack = { showMediaSettings = false })
                    showAbout -> AboutDateMateScreen(onBack = { showAbout = false })
                    showSettings -> DateMateSettingsScreen(database = database, themeChoice = themeChoice, onThemeChange = { themeChoice = it; prefs.edit().putString("theme", it).apply() }, languageChoice = languageChoice, onLanguageChange = { languageChoice = it; prefs.edit().putString("language", it).apply() }, onBack = { showSettings = false }, onOpenAbout = { showAbout = true }, onOpenMedia = { showMediaSettings = true }, onRestoreCalendarPrefs = { code, manual, weekStart -> holidayCountryCode = code; holidayCountryManual = manual; prefs.edit().putInt("calendar_week_start", weekStart).apply() })
                    showGames -> GamesScreen(onBack = { showGames = false }, onMenu = { showGames = false; showSettings = true })
                    page == Page.HOME -> HomeScreen(
                        medicines = medicines,
                        notes = notes,
                        trackers = trackers,
                        reminders = reminders,
                        calendarEvents = calendarEvents,
                        weather = currentWeather,
                        darkTheme = darkTheme,
                        isRefreshing = weatherRefreshing,
                        onRefresh = { scope.launch { refreshWeatherNow() } },
                        onOpen = { page = it }
                    )
                    showCalendarEventForm -> CalendarEventFormScreen(
                        event = editingCalendarEvent,
                        onBack = {
                            showCalendarEventForm = false
                            editingCalendarEvent = null
                        },
                        onSave = { item ->
                            scope.launch(Dispatchers.IO) {
                                if (item.id == 0L) database.calendarEventDao().insert(item)
                                else database.calendarEventDao().update(item)
                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                    showCalendarEventForm = false
                                    editingCalendarEvent = null
                                    showCalendarEvents = true
                                }
                            }
                        }
                    )
                    showCalendarEvents -> CalendarEventsScreen(
                        events = calendarEvents,
                        onBack = { showCalendarEvents = false },
                        onAdd = {
                            editingCalendarEvent = null
                            showCalendarEventForm = true
                        },
                        onEdit = { item ->
                            editingCalendarEvent = item
                            showCalendarEventForm = true
                        },
                        onDelete = { item ->
                            scope.launch(Dispatchers.IO) {
                                database.calendarEventDao().delete(item)
                            }
                        }
                    )
                    page == Page.DATE -> DateScreen(
                        notes, trackers, reminders, medicines,
                        calendarEvents, calendarHolidays, holidayCountryCode,
                        onHome = { page = Page.HOME },
                        onManageEvents = { showCalendarEvents = true },
                        onAddEvent = { date ->
                            editingCalendarEvent = CalendarEventEntity(
                                title = "", eventType = "Personal",
                                startDate = date.toString(), endDate = date.toString()
                            )
                            showCalendarEventForm = true
                        },
                        onOpenPage = { page = it },
                        onCountrySelected = { code ->
                            holidayCountryManual = true
                            holidayCountryCode = code
                            prefs.edit()
                                .putString("holiday_country_code", code)
                                .putBoolean("holiday_country_manual", true)
                                .apply()
                        },
                        onUseAutomaticCountry = {
                            holidayCountryManual = false
                            prefs.edit()
                                .putBoolean("holiday_country_manual", false)
                                .apply()
                        }
                    )
                    page == Page.WORLD_CLOCK -> WorldClockScreen(
                        onBack = { page = Page.HOME }
                    )
                    page == Page.DAY_CYCLE -> DayCycleScreen(
                        weather = currentWeather,
                        onBack = { page = Page.HOME }
                    )
                    page == Page.MEDICINE -> MedicineScreen(
                        medicines = medicines,
                        doseLogs = medicineDoseLogs,
                        stockEntries = medicineStockEntries,
                        onAddStockEntry = { entry ->
                            scope.launch(Dispatchers.IO) {
                                database.medicineStockEntryDao().insert(entry)
                            }
                        },
                        onDoseChecked = { log -> scope.launch(Dispatchers.IO) { database.medicineDoseLogDao().upsert(log) } },
                        formVisible = medicineFormVisible,
                        onHome = { page = Page.HOME },
                        onMenu = { showSettings = true },
                        onAddFabVisibilityChanged = { addFabVisible.value = it },
                        addRequest = medicineAddRequest.value,
                        onAddRequestHandled = { medicineAddRequest.value = 0 },
                        onSave = { item ->
                            scope.launch(Dispatchers.IO) {
                                val id = database.medicineDao().insert(item)
                                MedicineAlarmScheduler.scheduleNext(
                                    appContext, item.copy(id = id)
                                )
                            }
                        },
                        onUpdate = { item ->
                            scope.launch(Dispatchers.IO) {
                                MedicineAlarmScheduler.cancel(appContext, item.id)
                                database.medicineDao().update(item)
                                MedicineAlarmScheduler.scheduleNext(appContext, item)
                            }
                        },
                        onDelete = { item ->
                            scope.launch(Dispatchers.IO) {
                                MedicineAlarmScheduler.cancel(appContext, item.id)
                                database.medicineDao().delete(item)
                                database.medicineDoseLogDao().deleteForMedicine(item.id)
                                database.medicineStockEntryDao().deleteForMedicine(item.id)
                            }
                        }
                    )
                    page == Page.NOTES -> NotesScreen(
                        notes = notes,
                        categories = noteCategories,
                        formVisible = notesFormVisible,
                        initialSelectedId = initialDestinationId.takeIf { initialDestination == "notes" },
                        onSave = { title, body, category, pinned, alarmAt, extraTimes ->
                            scope.launch(Dispatchers.IO) {
                                val id = database.noteDao().insert(
                                    NoteEntity(
                                        title = title,
                                        body = body,
                                        category = category,
                                        isPinned = pinned,
                                        alarmAtMillis = alarmAt,
                                        extraAlarmTimes = encodeAlarmTimes(extraTimes)
                                    )
                                )
                                if (alarmAt != null && alarmAt > System.currentTimeMillis())
                                    AlarmScheduler.scheduleNote(appContext, id, title, body, alarmAt)
                                extraTimes.filter { it > System.currentTimeMillis() }.forEach {
                                    AlarmScheduler.scheduleExtra(appContext, "notes", id, title, body, it)
                                }
                            }
                        },
                        onUpdate = { note, title, body, category, pinned, alarmAt, extraTimes ->
                            scope.launch(Dispatchers.IO) {
                                database.noteDao().update(
                                    note.copy(
                                        title = title,
                                        body = body,
                                        category = category,
                                        isPinned = pinned,
                                        updatedAt = System.currentTimeMillis(),
                                        alarmAtMillis = alarmAt,
                                        extraAlarmTimes = encodeAlarmTimes(extraTimes)
                                    )
                                )
                                AlarmScheduler.cancelNote(appContext, note.id)
                                AlarmScheduler.cancelExtras(appContext, "notes", note.id, note.extraAlarmTimes)
                                if (alarmAt != null && alarmAt > System.currentTimeMillis())
                                    AlarmScheduler.scheduleNote(appContext, note.id, title, body, alarmAt)
                                extraTimes.filter { it > System.currentTimeMillis() }.forEach {
                                    AlarmScheduler.scheduleExtra(appContext, "notes", note.id, title, body, it)
                                }
                            }
                        },
                        onDelete = { note ->
                            AlarmScheduler.cancelNote(appContext, note.id)
                            AlarmScheduler.cancelExtras(appContext, "notes", note.id, note.extraAlarmTimes)
                            scope.launch(Dispatchers.IO) { database.noteDao().delete(note) }
                        },
                        onCreateCategory = { name ->
                            scope.launch(Dispatchers.IO) {
                                database.noteCategoryDao().insert(NoteCategoryEntity(name = name))
                            }
                        },
                        onRenameCategory = { category, newName ->
                            scope.launch(Dispatchers.IO) {
                                database.noteDao().renameCategoryInNotes(category.name, newName)
                                database.noteCategoryDao().update(category.copy(name = newName))
                            }
                        },
                        onDeleteCategory = { category ->
                            scope.launch(Dispatchers.IO) {
                                database.noteDao().moveCategoryNotesToPersonal(category.name)
                                database.noteCategoryDao().delete(category)
                            }
                        },
                        onHome = { page = Page.HOME },
                        onMenu = { showSettings = true }
                    )
                    page == Page.VALIDITY -> RecordScreen(
                        title = "LifeVault", hint = tr("Secure • Organize • Remember", "নিরাপদ • গোছানো • মনে রাখুন"),
                        fieldLabel = tr("Expiry date (YYYY-MM-DD)", "মেয়াদ শেষের তারিখ (YYYY-MM-DD)"),
                        records = trackers.map { RecordUiItem(it.id, it.name, it.endDate, it.note, it.alarmAtMillis, it.extraAlarmTimes, documentType = it.documentType, startDate = it.startDate, subscriptionType = it.subscriptionType, notificationOffsets = it.notificationOffsets, createdAt = it.createdAt) },
                        formVisible = validityFormVisible,
                        initialSelectedId = initialDestinationId.takeIf { initialDestination == "validity" },
                        onHome = { page = Page.HOME },
                        onMenu = { showSettings = true },
                        onAddFabVisibilityChanged = { addFabVisible.value = it },
                        onSave = { name, date, note, alarmAt, extraTimes, documentType, _, _, _, startDate, subscriptionType, notificationOffsets ->
                            scope.launch(Dispatchers.IO) {
                                val id = database.validityDao().insert(ValidityEntity(name = name, endDate = date, note = note, alarmAtMillis = alarmAt, extraAlarmTimes = encodeAlarmTimes(extraTimes), documentType = documentType, startDate = startDate, subscriptionType = subscriptionType, notificationOffsets = notificationOffsets))
                                if (alarmAt != null && alarmAt > System.currentTimeMillis()) AlarmScheduler.scheduleValidity(appContext, id, name, note, alarmAt)
                                extraTimes.filter { it > System.currentTimeMillis() }.forEach { AlarmScheduler.scheduleExtra(appContext, "validity", id, name, note, it) }
                            }
                        },
                        onUpdate = { old, name, date, note, alarmAt, extraTimes, documentType, _, _, _, startDate, subscriptionType, notificationOffsets -> scope.launch(Dispatchers.IO) {
                            database.validityDao().update(ValidityEntity(id = old.id, name = name, endDate = date, note = note, createdAt = trackers.first { it.id == old.id }.createdAt, alarmAtMillis = alarmAt, extraAlarmTimes = encodeAlarmTimes(extraTimes), documentType = documentType, startDate = startDate, subscriptionType = subscriptionType, notificationOffsets = notificationOffsets))
                            AlarmScheduler.cancelValidity(appContext, old.id)
                            AlarmScheduler.cancelExtras(appContext, "validity", old.id, old.extraAlarmTimes)
                            if (alarmAt != null && alarmAt > System.currentTimeMillis()) AlarmScheduler.scheduleValidity(appContext, old.id, name, note, alarmAt)
                            extraTimes.filter { it > System.currentTimeMillis() }.forEach { AlarmScheduler.scheduleExtra(appContext, "validity", old.id, name, note, it) }
                        } },
                        onDelete = { id -> trackers.firstOrNull { it.id == id }?.let { item ->
                            AlarmScheduler.cancelValidity(appContext, id)
                            AlarmScheduler.cancelExtras(appContext, "validity", id, item.extraAlarmTimes)
                            scope.launch(Dispatchers.IO) { database.validityDao().delete(item) }
                        } }
                    )
                    page == Page.EXPIRY -> RecordScreen(
                        title = tr("Product Tracker", "পণ্য ট্র্যাকার"), hint = tr("Freshness • Safety • Stay Ahead", "সতেজতা • নিরাপত্তা • সময়ের আগে প্রস্তুত"),
                        fieldLabel = tr("Planned end date (YYYY-MM-DD)", "শেষ হওয়ার তারিখ (YYYY-MM-DD)"),
                        records = reminders.map { RecordUiItem(it.id, it.name, it.endDate, it.note, it.alarmAtMillis, it.extraAlarmTimes, productCategory = it.productCategory, quantity = it.quantity, photoPath = it.photoPath, createdAt = it.createdAt) },
                        formVisible = expiryFormVisible,
                        isProductTracker = true,
                        initialSelectedId = initialDestinationId.takeIf { initialDestination == "expiry" },
                        onHome = { page = Page.HOME },
                        onMenu = { showSettings = true },
                        onAddFabVisibilityChanged = { addFabVisible.value = it },
                        onSave = { name, date, note, alarmAt, extraTimes, _, productCategory, quantity, photoPath, _, _, _ ->
                            scope.launch(Dispatchers.IO) {
                                val id = database.reminderDao().insert(ReminderEntity(name = name, endDate = date, note = note, alarmAtMillis = alarmAt, extraAlarmTimes = encodeAlarmTimes(extraTimes), productCategory = productCategory, quantity = quantity, photoPath = photoPath))
                                if (alarmAt != null && alarmAt > System.currentTimeMillis()) AlarmScheduler.scheduleReminder(appContext, id, name, note, alarmAt)
                                extraTimes.filter { it > System.currentTimeMillis() }.forEach { AlarmScheduler.scheduleExtra(appContext, "reminder", id, name, note, it) }
                            }
                        },
                        onUpdate = { old, name, date, note, alarmAt, extraTimes, _, productCategory, quantity, photoPath, _, _, _ -> scope.launch(Dispatchers.IO) {
                            val previousPhoto = reminders.first { it.id == old.id }.photoPath
                            database.reminderDao().update(ReminderEntity(id = old.id, name = name, endDate = date, note = note, createdAt = reminders.first { it.id == old.id }.createdAt, alarmAtMillis = alarmAt, extraAlarmTimes = encodeAlarmTimes(extraTimes), productCategory = productCategory, quantity = quantity, photoPath = photoPath))
                            if (previousPhoto.isNotBlank() && previousPhoto != photoPath) java.io.File(previousPhoto).delete()
                            AlarmScheduler.cancelReminder(appContext, old.id)
                            AlarmScheduler.cancelExtras(appContext, "reminder", old.id, old.extraAlarmTimes)
                            if (alarmAt != null && alarmAt > System.currentTimeMillis()) AlarmScheduler.scheduleReminder(appContext, old.id, name, note, alarmAt)
                            extraTimes.filter { it > System.currentTimeMillis() }.forEach { AlarmScheduler.scheduleExtra(appContext, "reminder", old.id, name, note, it) }
                        } },
                        onDelete = { id -> reminders.firstOrNull { it.id == id }?.let { item ->
                            AlarmScheduler.cancelReminder(appContext, id)
                            AlarmScheduler.cancelExtras(appContext, "reminder", id, item.extraAlarmTimes)
                            scope.launch(Dispatchers.IO) {
                                database.reminderDao().delete(item)
                                if (item.photoPath.isNotBlank()) java.io.File(item.photoPath).delete()
                            }
                        } }
                    )
                }
            }
        }

        if (showLaunchScreen) {
            Box(modifier = Modifier.fillMaxSize()) {
                UniqueDateMateLaunchScreen(
                    onLoadingComplete = { showLaunchScreen = false }
                )
            }
        }

        if (showAlarmSetup) {
            AlertDialog(
                onDismissRequest = {
                    prefs.edit().putBoolean("alarm_permission_setup_seen", true).apply()
                    showAlarmSetup = false
                },
                title = {
                    Text(tr("Set up notifications", "অ্যালার্ম সেটআপ"))
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            tr(
                                "Allow these permissions so DateMate can notify you about notes and tracker dates.",
                                "নোট ও ট্র্যাকার সম্পর্কে সময়মতো নোটিফিকেশন পেতে নিচের অনুমতিগুলো চালু করো।"
                            )
                        )
                        if (android.os.Build.VERSION.SDK_INT >= 31 && !exactAlarmAllowed) {
                            Button(
                                onClick = {
                                    val intent = android.content.Intent(
                                        android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                        android.net.Uri.parse("package:${appContext.packageName}")
                                    )
                                    exactAlarmSetupLauncher.launch(intent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr("Enable Exact Alarm Access", "Exact Alarm Access চালু করো"))
                            }
                        }
                        if (android.os.Build.VERSION.SDK_INT >= 33 && !notificationsAllowed) {
                            Button(
                                onClick = {
                                    notificationSetupLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr("Allow Notifications", "নোটিফিকেশন অনুমতি দাও"))
                            }
                        }
                        Text(
                            tr(
                                "You can also change these permissions later in Settings.",
                                "পরে Settings থেকেও এই অনুমতিগুলো চালু করতে পারবে।"
                            ),
                            color = LocalNavy.current.copy(alpha = 0.68f),
                            fontSize = 12.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            prefs.edit().putBoolean("alarm_permission_setup_seen", true).apply()
                            showAlarmSetup = false
                        }
                    ) {
                        Text(tr("Later", "পরে"))
                    }
                }
            )
        }
      }
    }
}

@Composable
private fun RowScope.FloatingNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.weight(1f).clickable(onClick = onClick).padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(if (selected) 43.dp else 38.dp)
                .background(
                    if (selected) Color(0xFFD5F3E4) else Color.Transparent,
                    RoundedCornerShape(17.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label,
                tint = if (selected) Color(0xFF075B43) else LocalNavy.current.copy(alpha = 0.72f),
                modifier = Modifier.size(if (selected) 24.dp else 21.dp))
        }
        Text(label, fontSize = 9.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color(0xFF087A45) else LocalNavy.current.copy(alpha = 0.7f))
    }
}

@Composable
private fun StatisticsScreen(
    medicineCount: Int,
    noteCount: Int,
    trackerCount: Int,
    reminderCount: Int
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(tr("Your overview", "তোমার সারসংক্ষেপ"), color = LocalNavy.current, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(tr("A quick summary of your saved items", "সংরক্ষিত তথ্যের সংক্ষিপ্ত হিসাব"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 13.sp)
        listOf(
            Triple(tr("Medicines", "ওষুধ"), medicineCount, Icons.Default.Medication),
            Triple(tr("Personal Notes", "ব্যক্তিগত নোট"), noteCount, Icons.Default.Notes),
            Triple(tr("Validity Tracker", "মেয়াদ ট্র্যাকার"), trackerCount, Icons.Default.Timelapse),
            Triple(tr("Product Records", "পণ্য রেকর্ড"), reminderCount, Icons.Default.Notifications)
        ).forEach { (title, count, icon) ->
            Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current), shape = RoundedCornerShape(20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(Color(0xFFDDF4E8), RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = Color(0xFF087A45), modifier = Modifier.size(24.dp))
                    }
                    Text(title, modifier = Modifier.weight(1f).padding(start = 12.dp), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                    Text(count.toString(), color = Color(0xFF087A45), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun FloatingHomeHeader(
    weather: CurrentWeather?,
    anthemPlaying: Boolean,
    onPlayAnthem: () -> Unit,
    onStopAnthem: () -> Unit,
    onSettings: () -> Unit,
    onGames: () -> Unit,
    onAbout: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val mediaPrefs = remember {
        context.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE)
    }
    var anthemEnabled by remember {
        mutableStateOf(mediaPrefs.getBoolean("anthem_enabled", true))
    }
    var menuExpanded by remember { mutableStateOf(false) }

    val zone = remember(weather?.timezoneId) {
        weather?.timezoneId?.let {
            runCatching { java.time.ZoneId.of(it) }.getOrNull()
        } ?: java.time.ZoneId.systemDefault()
    }

    var currentTime by remember { mutableStateOf(java.time.LocalTime.now(zone)) }
    var currentDate by remember { mutableStateOf(java.time.LocalDate.now(zone)) }

    LaunchedEffect(zone) {
        while (true) {
            val now = java.time.ZonedDateTime.now(zone)
            currentTime = now.toLocalTime()
            currentDate = now.toLocalDate()
            kotlinx.coroutines.delay(1000L)
        }
    }

    val sunrise = weather?.sunrise
    val sunset = weather?.sunset
    val hasSunTimes = sunrise != null && sunset != null

    val sunriseMinutes = sunrise?.let { it.hour * 60 + it.minute } ?: 360
    val sunsetMinutes = sunset?.let { it.hour * 60 + it.minute } ?: 1080
    val nowMinutes = currentTime.hour * 60 + currentTime.minute

    val isDay = if (hasSunTimes) {
        nowMinutes >= sunriseMinutes && nowMinutes < sunsetMinutes
    } else {
        currentTime.hour in 6..17
    }

    val morning = isDay && nowMinutes < 660
    val evening = if (hasSunTimes) {
        nowMinutes >= sunsetMinutes - 90 && nowMinutes <= sunsetMinutes + 45
    } else {
        currentTime.hour in 16..17
    }
    val night = !isDay
    val noon = isDay && !morning && !evening

    val weatherCode = weather?.weatherCode ?: -1
    val isStorm = weatherCode in 95..99
    val isRain = weatherCode in 51..67 || weatherCode in 80..82
    val isSnow = weatherCode in 71..77 || weatherCode in 85..86
    val isFog = weatherCode == 45 || weatherCode == 48
    val isCloudy = weatherCode in 1..3 || isFog
    val isOvercast = weatherCode == 3 || isFog

    val skyTop = when {
        night && isStorm -> Color(0xFF101827)
        night && isRain -> Color(0xFF20384D)
        night && isCloudy -> Color(0xFF263B50)
        night -> Color(0xFF102541)
        isStorm -> Color(0xFF46515F)
        isRain -> Color(0xFF607D91)
        isSnow -> Color(0xFF9CBBCB)
        isOvercast -> Color(0xFF829BA8)
        isCloudy -> Color(0xFF91B8C5)
        morning -> Color(0xFFF6B979)
        evening -> Color(0xFFE88770)
        else -> Color(0xFF65BFD0)
    }

    val skyBottom = when {
        night && (isStorm || isRain || isCloudy) -> Color(0xFF263A4C)
        night -> Color(0xFF244C68)
        isStorm -> Color(0xFF87939B)
        isRain -> Color(0xFFA2B8C2)
        isSnow -> Color(0xFFE0EDF0)
        isOvercast -> Color(0xFFC0D0D2)
        isCloudy -> Color(0xFFD2E5E3)
        morning -> Color(0xFFFFE5B8)
        evening -> Color(0xFFFFC18B)
        else -> Color(0xFFD8F3E8)
    }

    val powerManager = remember(context) {
        context.getSystemService(android.content.Context.POWER_SERVICE)
            as? android.os.PowerManager
    }
    var batterySaverEnabled by remember {
        mutableStateOf(powerManager?.isPowerSaveMode == true)
    }

    androidx.compose.runtime.DisposableEffect(context, powerManager) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(
                context: android.content.Context?,
                intent: android.content.Intent?
            ) {
                batterySaverEnabled = powerManager?.isPowerSaveMode == true
            }
        }
        val filter = android.content.IntentFilter(
            android.os.PowerManager.ACTION_POWER_SAVE_MODE_CHANGED
        )
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            context.registerReceiver(
                receiver, filter,
                android.content.Context.RECEIVER_NOT_EXPORTED
            )
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(receiver, filter)
        }
        onDispose { context.unregisterReceiver(receiver) }
    }

    val hasClouds = isCloudy || isRain || isStorm || isSnow
    var cloudDrift by remember { mutableStateOf(0f) }

    LaunchedEffect(batterySaverEnabled, hasClouds) {
        if (batterySaverEnabled || !hasClouds) {
            cloudDrift = 0f
        } else {
            var direction = 1f
            while (true) {
                cloudDrift += direction * 0.35f
                if (cloudDrift >= 4f || cloudDrift <= -4f) {
                    direction *= -1f
                }
                kotlinx.coroutines.delay(100L)
            }
        }
    }

    // Real lunar phase: reference new moon 2000-01-06 18:14 UTC.
    val lunarDays = remember(currentDate) {
        val reference = java.time.Instant.parse("2000-01-06T18:14:00Z")
        val target = currentDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant()
        val days = java.time.Duration.between(reference, target).toMillis() /
            86400000.0
        ((days % 29.530588853) + 29.530588853) % 29.530588853
    }
    val moonPhase = lunarDays / 29.530588853
    val moonPhaseName = when {
        moonPhase < 0.035 || moonPhase >= 0.965 ->
            tr("New Moon", "অমাবস্যা")
        moonPhase < 0.215 ->
            tr("Waxing Crescent", "শুক্লপক্ষের চাঁদ")
        moonPhase < 0.285 ->
            tr("First Quarter", "প্রথম চতুর্থাংশ")
        moonPhase < 0.465 ->
            tr("Waxing Gibbous", "বর্ধিষ্ণু চাঁদ")
        moonPhase < 0.535 ->
            tr("Full Moon", "পূর্ণিমা")
        moonPhase < 0.715 ->
            tr("Waning Gibbous", "ক্ষয়িষ্ণু চাঁদ")
        moonPhase < 0.785 ->
            tr("Last Quarter", "শেষ চতুর্থাংশ")
        else ->
            tr("Waning Crescent", "কৃষ্ণপক্ষের চাঁদ")
    }

    val dayProgress = if (hasSunTimes && isDay) {
        ((nowMinutes - sunriseMinutes).toFloat() /
            (sunsetMinutes - sunriseMinutes).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else {
        ((nowMinutes - 360f) / 720f).coerceIn(0f, 1f)
    }

    val nightProgress = if (hasSunTimes && night) {
        val elapsed = if (nowMinutes >= sunsetMinutes) {
            nowMinutes - sunsetMinutes
        } else {
            1440 - sunsetMinutes + nowMinutes
        }
        val duration = 1440 - sunsetMinutes + sunriseMinutes
        (elapsed.toFloat() / duration.coerceAtLeast(1)).coerceIn(0f, 1f)
    } else {
        ((nowMinutes - sunsetMinutes + 1440) % 1440 / 720f).coerceIn(0f, 1f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
            .background(Brush.verticalGradient(listOf(skyTop, skyBottom)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val density = density

            // Soft atmospheric glow.
            drawCircle(
                color = (if (night) Color(0xFFB7D8EF) else Color(0xFFFFF0C2))
                    .copy(alpha = if (night) 0.08f else 0.18f),
                radius = 70.dp.toPx(),
                center = Offset(w * 0.55f, h * 0.20f)
            )

            // Sun path follows actual local sunrise-to-sunset interval.
            if (isDay) {
                val x = w * (0.10f + dayProgress * 0.80f)
                val y = h * (0.48f - kotlin.math.sin(dayProgress * Math.PI).toFloat() * 0.28f)
                val sunColor = Color(0xFFFFF0B2)
                drawCircle(
                    sunColor.copy(alpha = 0.16f),
                    29.dp.toPx(),
                    Offset(x, y)
                )
                drawCircle(sunColor, 14.dp.toPx(), Offset(x, y))
            } else {
                // Moon moves along the night arc, based on local sunset and sunrise.
                val x = w * (0.10f + nightProgress * 0.80f)
                val y = h * (0.48f - kotlin.math.sin(nightProgress * Math.PI).toFloat() * 0.28f)
                val radius = 13.dp.toPx()
                val moonCenter = Offset(x, y)
                val moonLight = Color(0xFFF5F0D8)
                val moonShadow = Color(0xFF33465A)

                drawCircle(
                    moonLight.copy(alpha = 0.12f),
                    radius * 2.2f,
                    moonCenter
                )
                drawCircle(moonLight, radius, moonCenter)

                // Dark overlay creates the correct waxing/waning illuminated shape.
                val offset = when {
                    moonPhase <= 0.5 -> -radius * (moonPhase * 4f)
                    else -> radius * ((moonPhase - 0.5f) * 4f)
                }
                drawCircle(
                    moonShadow,
                    radius * 1.01f,
                    Offset(x, y).copy(x = x + offset.toFloat())
                )

                // Tiny stars.
                listOf(
                    Offset(w * 0.18f, h * 0.24f),
                    Offset(w * 0.37f, h * 0.17f),
                    Offset(w * 0.69f, h * 0.23f),
                    Offset(w * 0.90f, h * 0.14f)
                ).forEach {
                    drawCircle(Color(0xFFFFF6D5), 1.5.dp.toPx(), it)
                }
            }

            // Layered clouds.
            if (hasClouds) {
                val cloudColor = if (night || isStorm) {
                    Color(0xFF536575)
                } else {
                    Color(0xFFEAF3F2)
                }
                val alpha = if (isStorm) 0.94f else 0.80f
                val cx = w * 0.56f + cloudDrift.dp.toPx()
                val cy = h * 0.38f

                // Back cloud layer.
                drawCircle(
                    cloudColor.copy(alpha = alpha * 0.55f),
                    19.dp.toPx(),
                    Offset(cx - 23.dp.toPx(), cy + 2.dp.toPx())
                )
                drawCircle(
                    cloudColor.copy(alpha = alpha * 0.55f),
                    21.dp.toPx(),
                    Offset(cx + 12.dp.toPx(), cy + 1.dp.toPx())
                )

                // Main cloud.
                drawCircle(cloudColor.copy(alpha = alpha), 17.dp.toPx(),
                    Offset(cx - 19.dp.toPx(), cy + 4.dp.toPx()))
                drawCircle(cloudColor.copy(alpha = alpha), 23.dp.toPx(),
                    Offset(cx, cy - 5.dp.toPx()))
                drawCircle(cloudColor.copy(alpha = alpha), 17.dp.toPx(),
                    Offset(cx + 21.dp.toPx(), cy + 5.dp.toPx()))
                drawRoundRect(
                    cloudColor.copy(alpha = alpha),
                    topLeft = Offset(cx - 24.dp.toPx(), cy),
                    size = androidx.compose.ui.geometry.Size(
                        49.dp.toPx(), 19.dp.toPx()
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx())
                )

                // Rain, snow and fog effects.
                if (isRain || isStorm || isSnow) {
                    val dropColor = if (isSnow) Color.White else Color(0xFFD9F2FF)
                    for (i in 0..7) {
                        val dx = cx - 23.dp.toPx() + i * 7.dp.toPx()
                        val dy = cy + 25.dp.toPx() + (i % 2) * 5.dp.toPx()
                        if (isSnow) {
                            drawCircle(dropColor, 2.dp.toPx(), Offset(dx, dy))
                        } else {
                            drawLine(
                                dropColor.copy(alpha = 0.85f),
                                Offset(dx, dy),
                                Offset(dx - 4.dp.toPx(), dy + 10.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    }
                }

                if (isStorm) {
                    val lightning = Path().apply {
                        moveTo(cx + 5.dp.toPx(), cy + 19.dp.toPx())
                        lineTo(cx - 3.dp.toPx(), cy + 34.dp.toPx())
                        lineTo(cx + 4.dp.toPx(), cy + 34.dp.toPx())
                        lineTo(cx - 2.dp.toPx(), cy + 47.dp.toPx())
                        lineTo(cx + 13.dp.toPx(), cy + 29.dp.toPx())
                        lineTo(cx + 6.dp.toPx(), cy + 29.dp.toPx())
                        close()
                    }
                    drawPath(lightning, Color(0xFFFFE58A))
                }
            }

            // Soft low fog layer.
            if (isFog) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.02f),
                            Color.White.copy(alpha = 0.24f),
                            Color.White.copy(alpha = 0.08f)
                        ),
                        startY = h * 0.42f,
                        endY = h
                    ),
                    topLeft = Offset(0f, h * 0.42f),
                    size = androidx.compose.ui.geometry.Size(w, h * 0.58f)
                )
            }

            // Distant green landscape.
            val hill1 = Path().apply {
                moveTo(0f, h * 0.79f)
                quadraticTo(w * 0.22f, h * 0.56f, w * 0.46f, h * 0.78f)
                quadraticTo(w * 0.76f, h * 0.55f, w, h * 0.76f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            val hill2 = Path().apply {
                moveTo(0f, h * 0.89f)
                quadraticTo(w * 0.34f, h * 0.68f, w * 0.62f, h * 0.88f)
                quadraticTo(w * 0.82f, h * 0.73f, w, h * 0.86f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                hill1,
                if (night) Color(0xFF173D3A) else Color(0xFF4F9A72)
            )
            drawPath(
                hill2,
                if (night) Color(0xFF0C302B) else Color(0xFF267451)
            )
        }

        // DateMate logo and original national anthem action.
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (anthemPlaying) {
                WavingBangladeshFlag()
            } else {
                Image(
                    painter = painterResource(id = R.drawable.datemate_logo),
                    contentDescription = "DateMate — play Bangladesh national anthem",
                    modifier = Modifier
                        .height(54.dp)
                        .width(220.dp)
                        .clickable {
                            if (anthemEnabled && !anthemPlaying) onPlayAnthem()
                        },
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }

            if (anthemPlaying) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFB42318),
                    modifier = Modifier.size(36.dp),
                    shadowElevation = 3.dp
                ) {
                    IconButton(onClick = onStopAnthem) {
                        Icon(
                            Icons.Default.Stop,
                            contentDescription = tr("Stop anthem", "জাতীয় সংগীত বন্ধ"),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Orbit-style menu button with transparent icon artwork.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 13.dp, end = 16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (night) Color(0xFF102C48).copy(alpha = 0.70f)
                    else Color(0xFF075B43).copy(alpha = 0.78f),
                shadowElevation = 4.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { menuExpanded = true },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.size(24.dp)) {
                        val color = Color.White
                        val stroke = 1.8.dp.toPx()
                        val left = size.width * 0.16f
                        val right = size.width * 0.84f

                        val y1 = size.height * 0.27f
                        val y2 = size.height * 0.50f
                        val y3 = size.height * 0.73f

                        drawLine(color, Offset(left, y1), Offset(right, y1), stroke)
                        drawLine(color, Offset(left, y2), Offset(right, y2), stroke)
                        drawLine(color, Offset(left, y3), Offset(right, y3), stroke)

                        drawCircle(color, 3.dp.toPx(), Offset(size.width * 0.40f, y1))
                        drawCircle(color, 3.dp.toPx(), Offset(size.width * 0.65f, y2))
                        drawCircle(color, 3.dp.toPx(), Offset(size.width * 0.35f, y3))
                    }
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text(tr("Settings", "সেটিংস")) },
                    leadingIcon = { Icon(Icons.Default.Settings, null) },
                    onClick = { menuExpanded = false; onSettings() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Mini Games", "মিনি গেমস")) },
                    leadingIcon = { Icon(Icons.Default.SportsEsports, null) },
                    onClick = { menuExpanded = false; onGames() }
                )
                DropdownMenuItem(
                    text = { Text(tr("About DateMate", "DateMate সম্পর্কে")) },
                    leadingIcon = { Icon(Icons.Default.Info, null) },
                    onClick = { menuExpanded = false; onAbout() }
                )
            }
        }

        // Mini Games shortcut retained.
        Surface(
            shape = CircleShape,
            color = Color(0xFF075B43).copy(alpha = 0.94f),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 7.dp)
                .size(32.dp)
        ) {
            IconButton(onClick = onGames) {
                Icon(
                    Icons.Default.SportsEsports,
                    contentDescription = tr("Mini Games", "মিনি গেমস"),
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // Compact weather pill retains the existing weather model.
        if (weather != null) {
            val isBangla = LocalLanguage.current == "bn"
            val weatherSummary =
                "${weatherDescription(weather.weatherCode, isBangla)} ${weather.temperatureC}° · " +
                "${tr("Real feel", "রিয়েল ফিল")} ${weather.apparentTemperatureC}° · " +
                weather.locationName

            Text(
                text = weatherSummary,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 58.dp, bottom = 8.dp)
                    .background(
                        Color(0xFF064E3B).copy(alpha = 0.88f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
@Composable
private fun FloatingPageTopBar(
    title: String,
    onBack: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(22.dp),
        color = LocalSurface.current,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = tr("Back", "পেছনে"),
                    tint = LocalBlue.current
                )
            }

            Text(
                title,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                color = LocalBlue.current,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TopAppBarSimple(title: String, onSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalSurface.current)
            .padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(LocalBlue.current, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "D",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 11.dp)
        ) {
            Text(
                "DateMate",
                color = LocalBlue.current,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                title,
                color = LocalNavy.current,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        IconButton(
            onClick = onSettings,
            modifier = Modifier
                .size(42.dp)
                .background(LocalPale.current, RoundedCornerShape(14.dp))
        ) {
            Icon(
                Icons.Default.Settings,
                contentDescription = tr("Settings", "সেটিংস"),
                tint = LocalNavy.current
            )
        }
    }
}

@Composable
fun DateMateFeatureHeader(
    title: String,
    slogan: String,
    onHome: () -> Unit,
    onSettings: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = LocalSurface.current,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalIconButton(onClick = onHome) {
                Icon(Icons.Default.Home, contentDescription = tr("Home", "হোম"), tint = LocalBlue.current)
            }
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = when {
                            title.contains("Medicine", true) -> Icons.Default.Medication
                            title.contains("LifeVault", true) || title.contains("Validity", true) -> Icons.Default.Security
                            title.contains("Product", true) || title.contains("Expiry", true) -> Icons.Default.Inventory2
                            title.contains("Notes", true) -> Icons.Default.StickyNote2
                            title.contains("Game", true) || title.contains("Arcade", true) -> Icons.Default.SportsEsports
                            else -> Icons.Default.Event
                        },
                        contentDescription = null,
                        tint = LocalBlue.current,
                        modifier = Modifier.size(13.dp)
                    )
                    Text("DateMate", color = LocalBlue.current, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(title, color = LocalNavy.current, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    slogan,
                    color = LocalNavy.current.copy(alpha = 0.70f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            FilledTonalIconButton(onClick = onSettings) {
                Icon(Icons.Default.MoreVert, contentDescription = tr("Settings", "সেটিংস"), tint = LocalBlue.current)
            }
        }
    }
}

private fun fabDrawable(page: Page): Int = when (page) {
    Page.MEDICINE -> R.drawable.fab_medicine
    Page.NOTES -> R.drawable.fab_notes
    Page.VALIDITY -> R.drawable.fab_validity
    Page.EXPIRY -> R.drawable.fab_product
    else -> R.drawable.fab_notes
}

private fun fabColor(page: Page): Color = when (page) {
    Page.MEDICINE -> Color(0xFFB42318)
    Page.NOTES -> Color(0xFF2463A6)
    Page.VALIDITY -> Color(0xFF087A45)
    Page.EXPIRY -> Color(0xFF0F766E)
    else -> Color(0xFF087A45)
}

@Composable
private fun AboutDateMateScreen(onBack: () -> Unit) {
    var section by remember { mutableStateOf("home") }
    var reportDescription by remember { mutableStateOf("") }
    var reportNotice by remember { mutableStateOf(false) }

    val pageTitle = when (section) {
        "developer" -> tr("About Developer", "ডেভেলপার সম্পর্কে")
        "privacy" -> tr("Privacy Policy", "গোপনীয়তা নীতি")
        "terms" -> tr("Terms & Conditions", "শর্তাবলি")
        "thanks" -> tr("Acknowledgements", "কৃতজ্ঞতা")
        else -> tr("About DateMate", "DateMate সম্পর্কে")
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().background(Color(0xFFE7F1EC))
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
    onClick = {if (section == "home") onBack() else section = "home"
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"), tint = Color(0xFF527966))
                }
                Text(
                    pageTitle,
                    color = Color(0xFF385B4B),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (section) {
                "home" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3EE))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("DateMate", color = Color(0xFF527966), fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                tr("Make Every Moment Matter.", "প্রতিটি মুহূর্ত হোক অর্থবহ।"),
                                color = Color(0xFF527966),
                                fontSize = 13.sp
                            )
                            Text(
                                tr("Your personal life planner", "আপনার ব্যক্তিগত জীবন পরিকল্পক"),
                                color = LocalNavy.current.copy(alpha = .75f),
                                fontSize = 13.sp
                            )
                            Text(
                                tr(
                                    "A thoughtful space for your calendar, medicines, notes, important documents and everyday essentials — designed to help you stay organised, remember what matters and make every moment count.",
                                    "ক্যালেন্ডার, ওষুধ, নোট, গুরুত্বপূর্ণ ডকুমেন্ট ও প্রতিদিনের প্রয়োজনীয় বিষয় গুছিয়ে রাখার একটি সহজ জায়গা DateMate। প্রয়োজনীয় বিষয় মনে রাখতে, সময়কে সুন্দরভাবে সাজাতে এবং প্রতিটি মুহূর্তকে অর্থবহ করতে এটি আপনার পাশে থাকার জন্য তৈরি।"
                                ),
                                color = LocalNavy.current.copy(alpha = .82f),
                                fontSize = 13.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { section = "developer" },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.developer_photo),
                                contentDescription = tr("Developer photo", "ডেভেলপারের ছবি"),
                                modifier = Modifier.size(54.dp).clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                                Text(tr("About Developer", "ডেভেলপার সম্পর্কে"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                                Text("Md.Moniruzzaman", color = LocalNavy.current.copy(alpha = .7f), fontSize = 12.sp)
                            }
                            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF729B89))
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tr("App information", "অ্যাপের তথ্য"), color = LocalNavy.current, fontWeight = FontWeight.Bold)
                            Text(tr("Version: 1.6.0", "সংস্করণ: 1.6.0"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(
                                tr("Calendar, medicine, notes and personal trackers.", "ক্যালেন্ডার, ওষুধ, নোট ও ব্যক্তিগত ট্র্যাকার।"),
                                color = LocalNavy.current.copy(alpha = .75f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    val links = listOf(
                        Triple("privacy", tr("Privacy Policy", "গোপনীয়তা নীতি"), tr("Learn how app data is handled", "অ্যাপের তথ্য কীভাবে ব্যবহৃত হয়")),
                        Triple("terms", tr("Terms & Conditions", "শর্তাবলি"), tr("Guidance for using DateMate", "DateMate ব্যবহারের নির্দেশনা")),
                        Triple("thanks", tr("Acknowledgements", "কৃতজ্ঞতা"), tr("Credits and thanks", "কৃতিত্ব ও ধন্যবাদ")),
                        Triple("rate", tr("Rate DateMate", "DateMate রেট দিন"), tr("Your support helps us improve", "আপনার সমর্থন আমাদের আরও ভালো করতে সাহায্য করে")),
                        Triple("report", tr("Report a Problem", "সমস্যা জানান"), tr("Share an issue or suggestion", "সমস্যা বা পরামর্শ জানান"))
                    )
                    links.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { section = item.first },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, null, tint = Color(0xFF729B89))
                                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                    Text(item.second, color = LocalNavy.current, fontWeight = FontWeight.Medium)
                                    Text(item.third, color = LocalNavy.current.copy(alpha = .65f), fontSize = 12.sp)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF729B89))
                            }
                        }
                    }
                }

                "developer" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.developer_photo),
                                contentDescription = tr("Developer photo", "ডেভেলপারের ছবি"),
                                modifier = Modifier.size(112.dp).clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                            Text("Md.Moniruzzaman", color = LocalNavy.current, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(tr("Developer of DateMate", "DateMate-এর ডেভেলপার"), color = LocalNavy.current.copy(alpha = .7f))
                            Text(
                                tr("Thank you for using DateMate and being part of its journey.", "DateMate ব্যবহার করার জন্য এবং এর পথচলার অংশ হওয়ার জন্য ধন্যবাদ।"),
                                color = LocalNavy.current,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                "privacy" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(tr("Your data and privacy", "আপনার তথ্য ও গোপনীয়তা"), color = LocalNavy.current, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(tr("• Notes, reminders, medicine records, calendar entries and other app records are stored on your device.", "• নোট, রিমাইন্ডার, ওষুধের তথ্য, ক্যালেন্ডার এন্ট্রি ও অন্যান্য অ্যাপের তথ্য আপনার ডিভাইসে সংরক্ষিত থাকে।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("• DateMate does not require an account to use these features.", "• এসব ফিচার ব্যবহারে DateMate-এ অ্যাকাউন্ট প্রয়োজন হয় না।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("• Weather uses an approximate location inferred from your internet IP address through ipwho.is, then requests weather information from Open-Meteo. This does not use Android GPS or request device location permission.", "• আবহাওয়ার জন্য ipwho.is-এর মাধ্যমে আপনার ইন্টারনেট IP ঠিকানা থেকে আনুমানিক অবস্থান নির্ধারণ করা হয়, এরপর Open-Meteo থেকে আবহাওয়ার তথ্য নেওয়া হয়। এতে Android GPS বা ডিভাইসের Location permission ব্যবহার করা হয় না।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("• If you create a backup, you choose the destination. Backup files may contain personal app records and should be kept somewhere secure.", "• ব্যাকআপ তৈরি করলে কোথায় রাখবেন তা আপনি নির্বাচন করেন। ব্যাকআপ ফাইলে ব্যক্তিগত অ্যাপের তথ্য থাকতে পারে, তাই নিরাপদ স্থানে রাখুন।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("• Weather requests require an internet connection. Your network provider and the relevant weather/location services may process connection data as part of responding to those requests.", "• আবহাওয়ার তথ্য পেতে ইন্টারনেট প্রয়োজন। অনুরোধের জবাবে আপনার নেটওয়ার্ক প্রদানকারী এবং সংশ্লিষ্ট আবহাওয়া/অবস্থান সেবা সংযোগ-সংক্রান্ত তথ্য প্রক্রিয়া করতে পারে।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("This policy may be updated when app features or data practices change.", "অ্যাপের ফিচার বা তথ্য ব্যবহারের পদ্ধতি পরিবর্তিত হলে এই নীতি হালনাগাদ হতে পারে।"), color = LocalNavy.current.copy(alpha = .7f), fontSize = 12.sp)
                        }
                    }
                }

                "terms" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr("Using DateMate", "DateMate ব্যবহার"), color = LocalNavy.current, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                            Text(tr("DateMate is provided as a personal planning tool. You are responsible for reviewing important dates, reminders, medicine details and backup files.", "DateMate একটি ব্যক্তিগত পরিকল্পনার অ্যাপ। গুরুত্বপূর্ণ তারিখ, রিমাইন্ডার, ওষুধের তথ্য এবং ব্যাকআপ ফাইল যাচাই করার দায়িত্ব আপনার।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("Reminder delivery may depend on device settings, permissions, battery restrictions and operating system behavior. Do not rely on the app as the sole method for critical alerts or medical decisions.", "রিমাইন্ডার ডিভাইসের সেটিংস, অনুমতি, ব্যাটারি সীমাবদ্ধতা ও অপারেটিং সিস্টেমের আচরণের ওপর নির্ভর করতে পারে। জরুরি সতর্কতা বা চিকিৎসা-সংক্রান্ত সিদ্ধান্তের একমাত্র মাধ্যম হিসেবে অ্যাপের ওপর নির্ভর করবেন না।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text(tr("Keep independent copies of important information. You may stop using the app at any time.", "গুরুত্বপূর্ণ তথ্যের আলাদা কপি রাখুন। আপনি যেকোনো সময় অ্যাপ ব্যবহার বন্ধ করতে পারেন।"), color = LocalNavy.current, fontSize = 13.sp)
                        }
                    }
                }

                "rate" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3EE))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("⭐", fontSize = 48.sp)
                            Text(
                                tr("Rate DateMate", "DateMate রেট করুন"),
                                color = Color(0xFF285B49),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                tr("Your feedback means a lot to us.", "আপনার মতামত আমাদের কাছে অনেক মূল্যবান।"),
                                color = LocalNavy.current,
                                fontSize = 13.sp
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFD9EEDF))
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("🚀", fontSize = 42.sp)
                                    Text(
                                        tr("Coming Soon", "শীঘ্রই আসছে"),
                                        color = Color(0xFF247A4A),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        tr(
                                            "DateMate is not available on Google Play yet. You will be able to rate the app after its release.",
                                            "DateMate এখনো Google Play Store-এ প্রকাশিত হয়নি। প্রকাশের পর এখানে অ্যাপটিকে রেট দিতে পারবেন।"
                                        ),
                                        color = LocalNavy.current,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            Text(
                                tr("Why Rate?", "কেন রেট দেবেন?"),
                                color = Color(0xFF285B49),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            listOf(
                                tr("Help us make DateMate better", "DateMate-কে আরও ভালো করতে সাহায্য করুন"),
                                tr("Share your experience with us", "আপনার অভিজ্ঞতা আমাদের জানান"),
                                tr("Help other users discover the app", "অন্যদের অ্যাপটি খুঁজে পেতে সাহায্য করুন")
                            ).forEach {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF39966B))
                                    Text(it, Modifier.padding(start = 10.dp), color = LocalNavy.current, fontSize = 13.sp)
                                }
                            }
                            Text(
                                tr("♥ Thank you for supporting DateMate!", "♥ DateMate-এর পাশে থাকার জন্য ধন্যবাদ!"),
                                color = Color(0xFF285B49),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                "report" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3EE))
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("✉️", fontSize = 54.sp)
                            Text(
                                tr("Report a Problem", "সমস্যা জানান"),
                                color = Color(0xFF285B49),
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                tr(
                                    "If you face any issue, have a suggestion, or notice a bug, please let us know.",
                                    "কোনো সমস্যা, পরামর্শ বা বাগ পেলে আমাদের জানান।"
                                ),
                                color = LocalNavy.current,
                                fontSize = 13.sp
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFD9EEDF))
                            ) {
                                Row(
                                    Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("💡", fontSize = 28.sp)
                                    Column(Modifier.padding(start = 10.dp)) {
                                        Text(
                                            tr("Your Feedback Matters", "আপনার মতামত গুরুত্বপূর্ণ"),
                                            color = Color(0xFF285B49),
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            tr("Your feedback helps improve DateMate.", "আপনার মতামত DateMate-কে উন্নত করতে সাহায্য করে।"),
                                            color = LocalNavy.current,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            androidx.compose.material3.OutlinedTextField(
                                value = reportDescription,
                                onValueChange = { reportDescription = it },
                                modifier = Modifier.fillMaxWidth().height(140.dp),
                                placeholder = {
                                    Text(
                                        tr("Describe the issue or share your suggestion...", "সমস্যার বিবরণ দিন বা আপনার পরামর্শ লিখুন...")
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                minLines = 4
                            )
                            Button(
                                onClick = { reportNotice = true },
                                enabled = reportDescription.isNotBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF39966F)
                                )
                            ) {
                                Text(
                                    tr("Send Report", "পাঠান"),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                tr(
                                    "Report submission will be available in a future update.",
                                    "রিপোর্ট পাঠানোর সুবিধা ভবিষ্যৎ আপডেটে চালু হবে।"
                                ),
                                color = LocalNavy.current.copy(alpha = .75f),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                "thanks" -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3EE))
                    ) {
                        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(tr("With gratitude", "কৃতজ্ঞতার সঙ্গে"), color = Color(0xFF527966), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(tr("Thank you to everyone who supports DateMate, shares feedback, tests new features and helps make the app better.", "যাঁরা DateMate-কে সমর্থন করেন, মতামত দেন, নতুন ফিচার পরীক্ষা করেন এবং অ্যাপটিকে আরও ভালো করতে সাহায্য করেন—সবার প্রতি কৃতজ্ঞতা।"), color = LocalNavy.current, fontSize = 13.sp)
                            Text("Make Every Moment Matter.", color = Color(0xFF527966), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (reportNotice) {
        AlertDialog(
            onDismissRequest = { reportNotice = false },
            title = { Text(tr("Coming Soon", "শীঘ্রই আসছে")) },
            text = {
                Text(
                    tr(
                        "Report sending is not connected yet. This feature will be available in a future update.",
                        "রিপোর্ট পাঠানোর ব্যবস্থা এখনো যুক্ত হয়নি। ভবিষ্যৎ আপডেটে এই সুবিধা চালু হবে।"
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = { reportNotice = false }) {
                    Text(tr("OK", "ঠিক আছে"))
                }
            }
        )
    }
}

private data class CurrentWeather(
    val temperatureC: Int,
    val apparentTemperatureC: Int,
    val weatherCode: Int,
    val locationName: String,
    val countryCode: String,
    val sunrise: LocalTime?,
    val sunset: LocalTime?,
    val timezoneId: String? = null
)

private data class ApproximateLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val countryCode: String
)

private fun fetchApproximateLocation(): ApproximateLocation? {
    var connection: HttpURLConnection? = null
    return try {
        connection = (URL("https://ipwho.is/").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            useCaches = false
        }
        if (connection.responseCode !in 200..299) return null

        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        if (!json.optBoolean("success", false)) return null

        val latitude = json.optDouble("latitude", Double.NaN)
        val longitude = json.optDouble("longitude", Double.NaN)
        if (!latitude.isFinite() || !longitude.isFinite()) return null

        val city = json.optString("city").takeIf { it.isNotBlank() && it != "null" }
            ?: json.optString("region").takeIf { it.isNotBlank() && it != "null" }
            ?: json.optString("country").takeIf { it.isNotBlank() && it != "null" }
            ?: "Unknown location"

        val countryCode = json.optString("country_code")
            .takeIf { it.isNotBlank() && it != "null" }
            ?.uppercase()
            ?: ""

        ApproximateLocation(latitude, longitude, city, countryCode)
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}

private fun fetchPublicHolidays(countryCode: String, year: Int): List<HolidayEntity> {
    var connection: HttpURLConnection? = null
    return try {
        val url = URL("https://date.nager.at/api/v3/PublicHolidays/$year/$countryCode")
        connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            useCaches = false
        }
        if (connection.responseCode !in 200..299) return emptyList()

        val array = org.json.JSONArray(
            connection.inputStream.bufferedReader().use { it.readText() }
        )
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val date = item.optString("date").takeIf { it.isNotBlank() } ?: continue
                val name = item.optString("localName")
                    .takeIf { it.isNotBlank() }
                    ?: item.optString("name").takeIf { it.isNotBlank() }
                    ?: continue

                add(
                    HolidayEntity(
                        countryCode = countryCode,
                        name = name,
                        date = date,
                        description = item.optString("name"),
                        category = "public",
                        source = "Nager.Date"
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    } finally {
        connection?.disconnect()
    }
}

private fun fetchCurrentWeather(): CurrentWeather? {
    val location = fetchApproximateLocation() ?: return null
    var connection: HttpURLConnection? = null
    return try {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=${location.latitude}&longitude=${location.longitude}" +
                "&current=temperature_2m,apparent_temperature,weather_code" +
                "&daily=sunrise,sunset&forecast_days=1&timezone=auto"
        )
        connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            useCaches = false
        }
        if (connection.responseCode !in 200..299) return null

        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val current = json.getJSONObject("current")
        val temperature = current.getDouble("temperature_2m")
        val daily = json.optJSONObject("daily")
        val sunriseText = daily?.optJSONArray("sunrise")?.optString(0)
        val sunsetText = daily?.optJSONArray("sunset")?.optString(0)

        CurrentWeather(
            temperatureC = temperature.toInt(),
            apparentTemperatureC = current.optDouble("apparent_temperature", temperature).toInt(),
            weatherCode = current.optInt("weather_code", 0),
            locationName = location.city,
            countryCode = location.countryCode,
            sunrise = sunriseText?.substringAfter("T")?.let {
                runCatching { LocalTime.parse(it) }.getOrNull()
            },
            sunset = sunsetText?.substringAfter("T")?.let {
                runCatching { LocalTime.parse(it) }.getOrNull()
            },
            timezoneId = json.optString("timezone")
                .takeIf { it.isNotBlank() && it != "null" }
        )
    } catch (_: Exception) {
        null
    } finally {
        connection?.disconnect()
    }
}

private fun weatherDescription(code: Int, isBangla: Boolean): String = when (code) {
    0 -> if (isBangla) "পরিষ্কার আকাশ" else "Clear sky"
    1, 2 -> if (isBangla) "আংশিক মেঘলা" else "Partly cloudy"
    3 -> if (isBangla) "মেঘলা" else "Overcast"
    45, 48 -> if (isBangla) "কুয়াশা" else "Fog"
    51, 53, 55, 56, 57 -> if (isBangla) "গুঁড়ি গুঁড়ি বৃষ্টি" else "Drizzle"
    61, 63, 65, 66, 67, 80, 81, 82 -> if (isBangla) "বৃষ্টি" else "Rain"
    71, 73, 75, 77, 85, 86 -> if (isBangla) "তুষারপাত" else "Snow"
    95, 96, 99 -> if (isBangla) "বজ্রঝড়" else "Thunderstorm"
    else -> if (isBangla) "আবহাওয়ার আপডেট" else "Weather update"
}

private fun weatherIcon(code: Int): ImageVector = when (code) {
    0 -> Icons.Default.WbSunny
    95, 96, 99 -> Icons.Default.Thunderstorm
    61, 63, 65, 66, 67, 80, 81, 82 -> Icons.Default.Umbrella
    71, 73, 75, 77, 85, 86 -> Icons.Default.AcUnit
    else -> Icons.Default.Cloud
}

private data class HomeAgendaItem(
    val title: String,
    val category: String,
    val detail: String,
    val dateTime: LocalDateTime,
    val page: Page,
    val icon: ImageVector
)

private fun parseAgendaDate(value: String): LocalDate? =
    runCatching { LocalDate.parse(value.trim().take(10)) }.getOrNull()

private fun parseAgendaTime(value: String): LocalTime? =
    runCatching { LocalTime.parse(value.trim()) }.getOrNull()

private fun buildHomeAgenda(
    today: LocalDate,
    now: LocalDateTime,
    medicines: List<MedicineEntity>,
    notes: List<NoteEntity>,
    trackers: List<ValidityEntity>,
    reminders: List<ReminderEntity>,
    calendarEvents: List<CalendarEventEntity>
): Pair<List<HomeAgendaItem>, List<HomeAgendaItem>> {
    val all = mutableListOf<HomeAgendaItem>()
    val limit = today.plusDays(7)

    calendarEvents.filterNot { it.isCompleted }.forEach { event ->
        val start = parseAgendaDate(event.startDate) ?: return@forEach
        val end = parseAgendaDate(event.endDate) ?: start
        val eventDay = when {
            today in start..end -> today
            start > today && start <= limit -> start
            else -> return@forEach
        }
        val time = parseAgendaTime(event.startTime) ?: LocalTime.MIDNIGHT
        all += HomeAgendaItem(event.title, "Calendar", event.startTime.takeIf { it.isNotBlank() } ?: event.eventType,
            LocalDateTime.of(eventDay, time), Page.DATE, Icons.Default.CalendarMonth)
    }

    medicines.forEach { medicine ->
        val start = parseAgendaDate(medicine.startDate) ?: today
        val end = start.plusDays((medicine.durationDays.coerceAtLeast(1) - 1).toLong())
        if (today !in start..end) return@forEach
        val times = buildList {
            if (medicine.morningEnabled) parseAgendaTime(medicine.morningTime)?.let { add(it) }
            if (medicine.noonEnabled) parseAgendaTime(medicine.noonTime)?.let { add(it) }
            if (medicine.nightEnabled) parseAgendaTime(medicine.nightTime)?.let { add(it) }
            if (medicine.customEnabled) parseAgendaTime(medicine.customTime)?.let { add(it) }
        }.distinct().sorted()
        val next = times.firstOrNull { it >= now.toLocalTime() } ?: times.firstOrNull()
        val whenText = next?.format(DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH))
            ?: if (times.isEmpty()) "" else times.first().format(DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH))
        all += HomeAgendaItem(medicine.name, "Medicine", whenText.ifBlank { "Scheduled medicine" },
            LocalDateTime.of(today, next ?: LocalTime.MAX), Page.MEDICINE, Icons.Default.Medication)
    }

    notes.forEach { note ->
        val alarmTimes = buildList {
            note.alarmAtMillis?.let { add(it) }
            addAll(decodeAlarmTimes(note.extraAlarmTimes))
        }.distinct().filter { it >= now.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli() }
        val nextAlarm = alarmTimes.minOrNull() ?: return@forEach
        val at = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nextAlarm), java.time.ZoneId.systemDefault())
        if (at.toLocalDate() <= limit) {
            val title = note.title.ifBlank { note.body.lineSequence().firstOrNull().orEmpty() }.ifBlank { "Personal note" }
            all += HomeAgendaItem(title, "Notes", at.format(DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH)), at, Page.NOTES, Icons.Default.Notes)
        }
    }

    trackers.forEach { item ->
        val date = parseAgendaDate(item.endDate) ?: return@forEach
        if (date in today..limit) all += HomeAgendaItem(item.name, "Validity", item.documentType,
            LocalDateTime.of(date, LocalTime.MAX), Page.VALIDITY, Icons.Default.Description)
    }
    reminders.forEach { item ->
        val date = parseAgendaDate(item.endDate) ?: return@forEach
        if (date in today..limit) all += HomeAgendaItem(item.name, "Product", item.productCategory,
            LocalDateTime.of(date, LocalTime.MAX), Page.EXPIRY, Icons.Default.Inventory2)
    }

    val todayItems = all.filter { it.dateTime.toLocalDate() == today }.sortedBy { it.dateTime }
    val upcomingItems = all.filter { it.dateTime.toLocalDate() in (today.plusDays(1)..limit) }.sortedBy { it.dateTime }
    return todayItems to upcomingItems
}

@Composable
private fun HomeScreen(
    medicines: List<MedicineEntity>,
    notes: List<NoteEntity>,
    trackers: List<ValidityEntity>,
    reminders: List<ReminderEntity>,
    calendarEvents: List<CalendarEventEntity>,
    weather: CurrentWeather?,
    darkTheme: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpen: (Page) -> Unit
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var analogMode by remember { mutableStateOf(false) }
    var pullDistance by remember { mutableStateOf(0f) }
    var showManualRefresh by remember { mutableStateOf(false) }

    val pullRefreshConnection = remember(isRefreshing) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            override fun onPostScroll(
                consumed: androidx.compose.ui.geometry.Offset,
                available: androidx.compose.ui.geometry.Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): androidx.compose.ui.geometry.Offset {
                if (!isRefreshing && available.y > 0f) {
                    pullDistance = (pullDistance + available.y).coerceAtMost(180f)
                } else if (available.y < 0f) {
                    pullDistance = 0f
                }
                return androidx.compose.ui.geometry.Offset.Zero
            }

            override suspend fun onPreFling(
                available: androidx.compose.ui.unit.Velocity
            ): androidx.compose.ui.unit.Velocity {
                if (!isRefreshing && pullDistance >= 100f) {
                    showManualRefresh = true
                    onRefresh()
                }
                pullDistance = 0f
                return androidx.compose.ui.unit.Velocity.Zero
            }
        }
    }

    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            pullDistance = 0f
        } else {
            showManualRefresh = false
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            kotlinx.coroutines.delay(1000L)
        }
    }

    val isBangla = LocalLanguage.current == "bn"
    val locale = if (isBangla) java.util.Locale("bn", "BD") else java.util.Locale.ENGLISH
    val timeText = now.format(DateTimeFormatter.ofPattern("hh:mm:ss", locale))
    val periodText = now.format(DateTimeFormatter.ofPattern("a", locale))
    val weekdayText = now.format(DateTimeFormatter.ofPattern("EEEE", locale))
    val dateText = now.format(DateTimeFormatter.ofPattern("dd MMM yyyy", locale))
    val currentTime = now.toLocalTime()
    val sunrise = weather?.sunrise ?: LocalTime.of(6, 0)
    val sunset = weather?.sunset ?: LocalTime.of(18, 0)
    val isDaytime = currentTime >= sunrise && currentTime < sunset
    val greeting = when {
        currentTime < sunrise -> tr("Sweet Dreams", "জোছনামাখা স্বপ্নরাত")
        currentTime < LocalTime.of(12, 0) -> tr("Glow with the Morning", "সকালের আলোয় উজ্জ্বল হও")
        currentTime < LocalTime.of(17, 0) -> tr("Hello, Sunshine!", "রোদ্দুরে রাঙানো বেলা")
        currentTime < sunset -> tr("Beautiful Evening", "গোধূলির মায়াবী ক্ষণ")
        else -> tr("Sweet Dreams", "জোছনামাখা স্বপ্নরাত")
    }
    val (todayItems, upcomingItems) = remember(now, medicines, notes, trackers, reminders, calendarEvents) {
        buildHomeAgenda(now.toLocalDate(), now, medicines, notes, trackers, reminders, calendarEvents)
    }

    WeatherAudioEffects(weatherCode = weather?.weatherCode ?: -1)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(pullRefreshConnection)
    ) {
        HomeAtmosphereBackground(
            now = now,
            sunrise = sunrise,
            sunset = sunset,
            weatherCode = weather?.weatherCode ?: -1,
            darkTheme = darkTheme
        )
        if (showManualRefresh && (isRefreshing || pullDistance >= 100f)) {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 176.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp
                    )
                    Text(
                        tr("Refreshing weather...", "আবহাওয়া আপডেট হচ্ছে..."),
                        fontSize = 12.sp
                    )
                }
            }
        }
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
            // The clock remains fixed at the top; only the agenda beneath it scrolls.
            HomeClockCard(
                now = now,
                timeText = timeText.substringBeforeLast(":"),
                periodText = periodText,
                greeting = greeting,
                weekdayText = weekdayText,
                dateText = dateText,
                sunrise = sunrise,
                sunset = sunset,
                isDaytime = isDaytime,
                weatherCode = weather?.weatherCode ?: -1,
                analogMode = analogMode,
                onToggleClock = { analogMode = !analogMode },
                onOpen = onOpen
            )
            Spacer(Modifier.height(14.dp))
            val agendaHeadingColor =
                if (darkTheme) Color.White else Color(0xFF17221D)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                item {
                    Text(tr("TODAY", "আজকের"), color = agendaHeadingColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                }
                if (todayItems.isEmpty()) {
                    item { HomeAgendaEmptyRow(tr("Nothing scheduled for today", "আজ কোনো নির্ধারিত কাজ নেই"), darkTheme) }
                } else {
                    items(todayItems) { item -> HomeAgendaRow(item, today = true, onClick = { onOpen(item.page) }) }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(tr("UPCOMING", "সামনে আসছে"), color = agendaHeadingColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                }
                if (upcomingItems.isEmpty()) {
                    item { HomeAgendaEmptyRow(tr("No upcoming events", "কাছাকাছি কোনো ইভেন্ট নেই"), darkTheme) }
                } else {
                    items(upcomingItems) { item -> HomeAgendaRow(item, today = false, onClick = { onOpen(item.page) }) }
                }
                }
            }
        }
    }
}

@Composable
private fun HomeAgendaEmptyRow(message: String, darkTheme: Boolean) {
    Text(
        text = message,
        color = if (darkTheme) Color.White.copy(alpha = 0.72f)
        else Color(0xFF26352E).copy(alpha = 0.72f),
        fontSize = 12.sp,
        maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 5.dp)
    )
}

@Composable
private fun HomeAgendaRow(item: HomeAgendaItem, today: Boolean, onClick: () -> Unit) {
    val isBangla = LocalLanguage.current == "bn"
    val category = when (item.category) {
        "Calendar" -> tr("Calendar", "ক্যালেন্ডার")
        "Medicine" -> tr("Medicine", "ওষুধ")
        "Notes" -> tr("Notes", "নোট")
        "Validity" -> tr("Validity", "মেয়াদ")
        else -> tr("Product", "পণ্য")
    }
    val dateLabel = if (today) tr("Today", "আজ") else {
        val d = item.dateTime.toLocalDate()
        val locale = if (isBangla) java.util.Locale("bn", "BD") else java.util.Locale.ENGLISH
        d.format(DateTimeFormatter.ofPattern("dd MMM", locale))
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = LocalSurface.current.copy(alpha = 0.66f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LocalBlue.current.copy(alpha = 0.14f))
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).background(Color(0xFFDDF4E8), CircleShape), contentAlignment = Alignment.Center) {
                Icon(item.icon, null, tint = Color(0xFF087A45), modifier = Modifier.size(19.dp))
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(item.title, color = LocalNavy.current, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                Text("$category${item.detail.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""}",
                    color = LocalNavy.current.copy(alpha = 0.62f), fontSize = 10.sp, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text(dateLabel, color = LocalBlue.current, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.width(3.dp))
            Icon(Icons.Default.ChevronRight, null, tint = LocalBlue.current, modifier = Modifier.size(18.dp))
        }
    }
}


private fun isDateMateAudioAllowed(context: android.content.Context): Boolean {
    return runCatching {
        val audioManager = context.getSystemService(android.content.Context.AUDIO_SERVICE) as android.media.AudioManager
        val notificationManager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        audioManager.ringerMode == android.media.AudioManager.RINGER_MODE_NORMAL &&
            notificationManager.currentInterruptionFilter == android.app.NotificationManager.INTERRUPTION_FILTER_ALL
    }.getOrDefault(false)
}

@Composable
private fun WeatherAudioEffects(weatherCode: Int) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE) }
    DisposableEffect(weatherCode) {
        var player: android.media.MediaPlayer? = null
        val resource = when {
            weatherCode in 95..99 && prefs.getBoolean("thunder_enabled", false) -> R.raw.weather_thunder
            weatherCode in 51..67 || weatherCode in 80..82 -> if (prefs.getBoolean("rain_enabled", false)) R.raw.weather_rain else 0
            weatherCode !in 95..99 && weatherCode !in 51..67 && weatherCode !in 80..82 &&
                prefs.getBoolean("nature_enabled", false) -> R.raw.weather_nature
            else -> 0
        }
        if (resource != 0 && isDateMateAudioAllowed(context)) {
            runCatching {
                val volume = prefs.getFloat("media_volume", .45f).coerceIn(0f, 1f)
                player = android.media.MediaPlayer.create(context, resource)?.apply {
                    isLooping = resource != R.raw.weather_thunder
                    setVolume(volume, volume)
                    setOnCompletionListener { completed ->
                        if (resource == R.raw.weather_thunder) runCatching { completed.release() }
                    }
                    start()
                }
            }
        }
        onDispose {
            runCatching { player?.stop() }
            runCatching { player?.release() }
            player = null
        }
    }
}

@Composable
private fun HomeAtmosphereBackground(
    now: LocalDateTime,
    sunrise: LocalTime,
    sunset: LocalTime,
    weatherCode: Int,
    darkTheme: Boolean
) {
    val current = now.toLocalTime()
    val night = current < sunrise || current >= sunset
    val dawn = kotlin.math.abs(java.time.Duration.between(current, sunrise).toMinutes()) < 90
    val dusk = kotlin.math.abs(java.time.Duration.between(current, sunset).toMinutes()) < 90
    val storm = weatherCode in 95..99
    val rain = weatherCode in 51..67 || weatherCode in 80..82
    val fog = weatherCode == 45 || weatherCode == 48
    val snow = weatherCode in 71..77 || weatherCode in 85..86
    val cloudy = weatherCode in 1..3 || fog
    val firefliesVisible = night && weatherCode in 0..2 &&
        !rain && !storm && !fog && !snow
    val mediaPrefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE)
    val animationEnabled = mediaPrefs.getBoolean("weather_animation", true)
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "weather-atmosphere")
    val animatedDrift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(9000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Restart
        ), label = "cloud-drift"
    )
    val drift = if (animationEnabled) animatedDrift else 0f
    val top = when {
        night && storm -> Color(0xFF182A3B)
        night && rain -> Color(0xFF263D50)
        night && snow -> Color(0xFF293D52)
        night && cloudy -> Color(0xFF314A59)
        night -> Color(0xFF102D43)
        storm -> if (darkTheme) Color(0xFF647985) else Color(0xFF587A8A)
        rain -> if (darkTheme) Color(0xFF91AEBB) else Color(0xFF78A8BC)
        snow -> if (darkTheme) Color(0xFF9BAFC2) else Color(0xFFB9D2DF)
        cloudy -> if (darkTheme) Color(0xFFB5D0D0) else Color(0xFF9FC9C8)
        dawn -> if (darkTheme) Color(0xFFFFD2A0) else Color(0xFFFFBE7D)
        dusk -> if (darkTheme) Color(0xFFEBAA91) else Color(0xFFE88D78)
        else -> if (darkTheme) Color(0xFFBDE9DB) else Color(0xFF8FD8C2)
    }
    val bottom = when {
        night -> Color(0xFF173C37)
        storm -> if (darkTheme) Color(0xFF9BAEAE) else Color(0xFFB4C9CC)
        snow -> if (darkTheme) Color(0xFFD0DCE5) else Color(0xFFE5F0F2)
        rain -> if (darkTheme) Color(0xFFD1E1DF) else Color(0xFFC2DCE4)
        cloudy -> if (darkTheme) Color(0xFFE0ECE4) else Color(0xFFD1E8DE)
        dawn -> if (darkTheme) Color(0xFFFFEBD0) else Color(0xFFFFE0B5)
        dusk -> if (darkTheme) Color(0xFFFFD5B1) else Color(0xFFFFC39D)
        else -> if (darkTheme) Color(0xFFEAF8EF) else Color(0xFFD3F3E5)
    }
    val smoothTop by androidx.compose.animation.animateColorAsState(
        targetValue = top,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 2400),
        label = "sky-top-transition"
    )
    val smoothBottom by androidx.compose.animation.animateColorAsState(
        targetValue = bottom,
        animationSpec = androidx.compose.animation.core.tween(durationMillis = 2400),
        label = "sky-bottom-transition"
    )
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(smoothTop, smoothBottom)))) {
        Canvas(Modifier.fillMaxSize()) {
            if (night) {
                for (i in 0 until 48) {
                    val x = ((i * 73f + (i % 5) * 19f) % size.width)
                    val y = ((i * 47f + 18f) % (size.height * .66f))
                    val twinkle = if (animationEnabled) .22f + .35f * kotlin.math.abs(kotlin.math.sin((drift * 6.28f + i).toDouble())).toFloat() else .32f
                    drawCircle(Color.White.copy(alpha = twinkle), radius = if (i % 6 == 0) 1.8.dp.toPx() else 1.dp.toPx(), center = Offset(x, y))
                }
                drawCircle(Color(0xFFE8F2D7).copy(alpha = .72f), radius = 22.dp.toPx(), center = Offset(size.width * .82f, size.height * .14f))
                drawCircle(top, radius = 19.dp.toPx(), center = Offset(size.width * .85f, size.height * .125f))
            }
            // Soft sunlight on clear and partly cloudy daytime skies.
            if (!night && weatherCode in 0..2) {
                val sunCenter = Offset(size.width * .82f, size.height * .17f)
                drawCircle(
                    Color(0xFFFFE6A3).copy(alpha = if (darkTheme) .16f else .24f),
                    radius = 49.dp.toPx(),
                    center = sunCenter
                )
                drawCircle(
                    Color(0xFFFFE7A8).copy(alpha = .78f),
                    radius = 19.dp.toPx(),
                    center = sunCenter
                )
            }

            if (cloudy || rain || storm || snow) {
                val shift = drift * size.width * .18f
                val cloudAlpha = if (storm) { if (darkTheme) .20f else .30f } else if (night) .18f else if (darkTheme) .18f else .28f
                for (i in 0..2) {
                    val x = ((size.width * (i * .48f + .10f) + shift) % (size.width + 130f)) - 65f
                    val y = size.height * (.18f + i * .09f)
                    val c = Color(0xFF52766D).copy(alpha = cloudAlpha)
                    drawCircle(c, 34.dp.toPx(), Offset(x, y))
                    drawCircle(c, 26.dp.toPx(), Offset(x + 30.dp.toPx(), y - 9.dp.toPx()))
                    drawCircle(c, 29.dp.toPx(), Offset(x + 57.dp.toPx(), y + 2.dp.toPx()))
                    drawRect(c, topLeft = Offset(x - 2.dp.toPx(), y), size = androidx.compose.ui.geometry.Size(62.dp.toPx(), 28.dp.toPx()))
                }
            }
            // Soft drifting fog bands for foggy weather.
            if (fog) {
                for (i in 0..4) {
                    val y = size.height * (.30f + i * .105f) +
                        kotlin.math.sin((drift * 6.28f + i).toDouble()).toFloat() * 7.dp.toPx()
                    drawLine(
                        Color.White.copy(alpha = if (darkTheme) .10f else .19f),
                        Offset(0f, y),
                        Offset(size.width, y),
                        strokeWidth = 17.dp.toPx()
                    )
                }
            }

            if (storm && animationEnabled && drift > .88f) {
                val bolt = Path().apply {
                    moveTo(size.width * .72f, size.height * .16f)
                    lineTo(size.width * .69f, size.height * .22f)
                    lineTo(size.width * .73f, size.height * .22f)
                    lineTo(size.width * .68f, size.height * .31f)
                }
                drawPath(bolt, Color(0xFFFFE9A8).copy(alpha = if (darkTheme) .22f else .48f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
            }
            if (rain || storm) {
                for (i in 0 until 65) {
                    val x = ((i * 41f + drift * size.width * 1.6f) % size.width)
                    val y = ((i * 67f + drift * size.height * 1.8f) % size.height)
                    drawLine(Color(0xFF356F89).copy(alpha = if (storm) { if (darkTheme) .24f else .34f } else if (darkTheme) .16f else .25f), Offset(x, y), Offset(x - 5.dp.toPx(), y + 13.dp.toPx()), 1.2.dp.toPx())
                }
            }
            // Falling snow for snowy weather.
            if (snow) {
                for (i in 0 until 58) {
                    val x = (i * 47f + kotlin.math.sin((drift * 6.28f + i).toDouble()).toFloat() * 18.dp.toPx()) % size.width
                    val y = (i * 61f + drift * size.height * 1.35f) % size.height
                    drawCircle(
                        Color.White.copy(alpha = if (darkTheme) .72f else .82f),
                        radius = if (i % 5 == 0) 2.dp.toPx() else 1.2.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }

            // Fireflies appear only on clear or partly cloudy nights.
            if (firefliesVisible) {
                for (i in 0 until 13) {
                    val phase = drift * 6.283f + i * 1.73f
                    val pulse = .25f + .55f *
                        (0.5f + 0.5f * kotlin.math.sin(phase.toDouble()).toFloat())
                    val x = size.width * (((i * 37f + 13f) % 100f) / 100f) +
                        kotlin.math.sin((phase * .7f).toDouble()).toFloat() * 9.dp.toPx()
                    val y = size.height * (.35f + ((i * 23f) % 48f) / 100f) +
                        kotlin.math.sin((phase + 1.2f).toDouble()).toFloat() * 12.dp.toPx()
                    val center = Offset(x, y)

                    drawCircle(
                        Color(0xFFBDF58B).copy(alpha = pulse * .20f),
                        radius = 9.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        Color(0xFFD9FF9B).copy(alpha = pulse),
                        radius = 2.dp.toPx(),
                        center = center
                    )
                }
            }

            // Soft layered green landscape keeps the scene natural without reducing card contrast.
            val hill = Path().apply {
                moveTo(0f, size.height * .88f)
                quadraticTo(size.width * .25f, size.height * .78f, size.width * .48f, size.height * .88f)
                quadraticTo(size.width * .78f, size.height * .76f, size.width, size.height * .86f)
                lineTo(size.width, size.height); lineTo(0f, size.height); close()
            }
            drawPath(hill, Color(0xFF3B8061).copy(alpha = if (night) .16f else if (darkTheme) .10f else .18f))
        }
    }
}

@Composable
private fun SoundMediaSettingsScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE) }
    val silentModeMessage = tr("Silent or Do Not Disturb is enabled", "Silent বা Do Not Disturb চালু আছে")
    var anthemEnabled by remember { mutableStateOf(prefs.getBoolean("anthem_enabled", true)) }
    var weatherAnimation by remember { mutableStateOf(prefs.getBoolean("weather_animation", true)) }
    var rainEnabled by remember { mutableStateOf(prefs.getBoolean("rain_enabled", false)) }
    var thunderEnabled by remember { mutableStateOf(prefs.getBoolean("thunder_enabled", false)) }
    var natureEnabled by remember { mutableStateOf(prefs.getBoolean("nature_enabled", false)) }
    var volume by remember { mutableFloatStateOf(prefs.getFloat("media_volume", .45f)) }
    var previewPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    fun stopPreview() {
        runCatching { previewPlayer?.stop() }
        runCatching { previewPlayer?.release() }
        previewPlayer = null
    }
    fun preview(resource: Int) {
        stopPreview()
        if (!isDateMateAudioAllowed(context)) {
            android.widget.Toast.makeText(context, silentModeMessage, android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            previewPlayer = android.media.MediaPlayer.create(context, resource)?.apply {
                setVolume(volume, volume)
                setOnCompletionListener { done -> runCatching { done.release() }; previewPlayer = null }
                start()
            }
        }
    }
    DisposableEffect(Unit) { onDispose { stopPreview() } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { stopPreview(); onBack() }) { Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যাও"), tint = LocalNavy.current) }
            Text(tr("Sound & Media", "সাউন্ড ও মিডিয়া"), color = LocalNavy.current, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Bangladesh national anthem", "বাংলাদেশের জাতীয় সংগীত"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                    Text(tr("Tap the DateMate logo to play offline", "DateMate লোগোতে চাপ দিয়ে অফলাইনে চালাও"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }
                Switch(checked = anthemEnabled, onCheckedChange = { anthemEnabled = it; prefs.edit().putBoolean("anthem_enabled", it).apply() })
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Weather animations", "আবহাওয়ার অ্যানিমেশন"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                    Text(tr("Weather-based sky, clouds, rain, snow and fireflies", "আবহাওয়াভিত্তিক আকাশ, মেঘ, বৃষ্টি, তুষার ও জোনাকি"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }
                Switch(checked = weatherAnimation, onCheckedChange = { weatherAnimation = it; prefs.edit().putBoolean("weather_animation", it).apply() })
            }
        }
        Text(tr("Weather sounds", "আবহাওয়ার শব্দ"), color = LocalNavy.current, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Rain sound", "বৃষ্টির শব্দ"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                        Text(tr("Plays during rainy weather", "বৃষ্টি হলে বাজবে"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { preview(R.raw.weather_rain) }) { Icon(Icons.Default.PlayArrow, contentDescription = tr("Preview rain", "বৃষ্টি শুনুন"), tint = LocalBlue.current) }
                    Switch(checked = rainEnabled, onCheckedChange = { rainEnabled = it; prefs.edit().putBoolean("rain_enabled", it).apply() })
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Thunder sound", "বজ্রপাতের শব্দ"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                        Text(tr("Only during thunderstorms", "শুধু বজ্রঝড়ের সময় বাজবে"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { preview(R.raw.weather_thunder) }) { Icon(Icons.Default.PlayArrow, contentDescription = tr("Preview thunder", "বজ্রপাত শুনুন"), tint = LocalBlue.current) }
                    Switch(checked = thunderEnabled, onCheckedChange = { thunderEnabled = it; prefs.edit().putBoolean("thunder_enabled", it).apply() })
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Nature ambience", "প্রকৃতির শব্দ"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                        Text(tr("Soft birds and breeze in clear weather", "পরিষ্কার আবহাওয়ায় পাখি ও বাতাসের মৃদু শব্দ"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { preview(R.raw.weather_nature) }) { Icon(Icons.Default.PlayArrow, contentDescription = tr("Preview nature", "প্রকৃতির শব্দ শুনুন"), tint = LocalBlue.current) }
                    Switch(checked = natureEnabled, onCheckedChange = { natureEnabled = it; prefs.edit().putBoolean("nature_enabled", it).apply() })
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text(tr("Media volume", "মিডিয়ার শব্দের মাত্রা"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                Slider(value = volume, onValueChange = { volume = it; prefs.edit().putFloat("media_volume", it).apply() }, valueRange = 0f..1f)
                Text("${(volume * 100).toInt()}%", color = LocalBlue.current, fontSize = 12.sp)
            }
        }
        Text(
            tr("Weather sounds stop when you leave Home or close the app. All playback is blocked in Silent and Do Not Disturb modes.", "হোম থেকে বের হলে বা অ্যাপ বন্ধ করলে আবহাওয়ার শব্দ বন্ধ হবে। Silent ও Do Not Disturb মোডে কোনো শব্দ বাজবে না।"),
            color = LocalNavy.current.copy(alpha = .72f), fontSize = 12.sp
        )
    }
}


private data class WeekdayPlanet(
    val nameEn: String,
    val nameBn: String,
    val titleEn: String,
    val titleBn: String,
    val descEn: String,
    val descBn: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val darkShadowColor: Color,
    val hasRing: Boolean = false
)

@Composable
private fun HomeClockCard(
    now: LocalDateTime,
    timeText: String,
    periodText: String,
    greeting: String,
    weekdayText: String,
    dateText: String,
    sunrise: LocalTime,
    sunset: LocalTime,
    isDaytime: Boolean,
    weatherCode: Int,
    analogMode: Boolean,
    onToggleClock: () -> Unit,
    onOpen: (Page) -> Unit
) {
    val currentTime = now.toLocalTime()
    var showPlanetDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    val isBangla = remember(weekdayText, greeting, dateText) {
        (weekdayText + greeting + dateText).any { it in '\u0980'..'\u09FF' }
    }

    val isMorning = isDaytime && currentTime.isBefore(sunrise.plusHours(3))
    val isAfternoon = isDaytime && !isMorning && currentTime.isBefore(sunset.minusHours(2))
    val isEvening = isDaytime && !isMorning && !isAfternoon

    val bgTop by animateColorAsState(
        targetValue = when {
            weatherCode in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95) -> Color(0xFF14242E)
            isMorning -> Color(0xFF143532)
            isAfternoon -> Color(0xFF103836)
            isEvening -> Color(0xFF281C2E)
            else -> Color(0xFF12161E)
        },
        animationSpec = tween(1000), label = "bgTop"
    )
    val bgBottom by animateColorAsState(
        targetValue = when {
            isMorning -> Color(0xFF0A1A1C)
            isAfternoon -> Color(0xFF081D1E)
            isEvening -> Color(0xFF12131C)
            else -> Color(0xFF090C10)
        },
        animationSpec = tween(1000), label = "bgBottom"
    )

    val planet = remember(now.dayOfWeek) { getPlanetForDay(now.dayOfWeek) }
    val goldAccent = Color(0xFFFBBF24)
    val accentGlow by animateColorAsState(
        targetValue = planet.primaryColor,
        animationSpec = tween(800), label = "accentGlow"
    )

    var epochMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos {
                epochMillis = System.currentTimeMillis()
            }
        }
    }
    val smoothSeconds = (epochMillis % 60_000L) / 1000f
    val orbitAngleDeg = (smoothSeconds / 60f) * 360f - 90f

    val dateParts = dateText.trim().split(" ")
    val dayMonthText = if (dateParts.size >= 2) "${dateParts[0]} ${dateParts[1]}" else dateText
    val yearText = if (dateParts.size >= 3) dateParts[2] else now.year.toString()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = accentGlow.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(bgTop, bgBottom)))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures { tapOffset ->
                                    val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                    val orbitR = (size.width / 2f) - 12.dp.toPx()
                                    val currentSec = (System.currentTimeMillis() % 60_000L) / 1000f
                                    val currentAngle = (currentSec / 60f) * 360f - 90f
                                    val rad = Math.toRadians(currentAngle.toDouble())
                                    val planetPos = androidx.compose.ui.geometry.Offset(
                                        x = center.x + (orbitR * cos(rad)).toFloat(),
                                        y = center.y + (orbitR * sin(rad)).toFloat()
                                    )
                                    if (hypot(tapOffset.x - planetPos.x, tapOffset.y - planetPos.y) <= 28.dp.toPx()) {
                                        showPlanetDialog = true
                                    } else {
                                        onToggleClock()
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        GorgeousOrbitalDial(
                            now = now,
                            orbitAngleDeg = orbitAngleDeg,
                            planet = planet,
                            analogMode = analogMode
                        )

                        androidx.compose.animation.AnimatedVisibility(
                            visible = !analogMode,
                            enter = fadeIn() + scaleIn(initialScale = 0.85f),
                            exit = fadeOut() + scaleOut(targetScale = 0.85f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = timeText,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = periodText,
                                    color = goldAccent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .width(1.dp)
                        .height(106.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    goldAccent.copy(alpha = 0.45f),
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .weight(1.08f)
                        .fillMaxHeight()
                        .padding(start = 2.dp),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = greeting,
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(goldAccent.copy(alpha = 0.08f))
                            .border(1.dp, goldAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = weekdayText.uppercase(),
                            color = goldAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(7.dp))

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showHistoryDialog = true }
                            .padding(vertical = 2.dp, horizontal = 2.dp)
                    ) {
                        Text(
                            text = dayMonthText,
                            color = Color.White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(2.dp)
                                    .background(goldAccent, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = yearText,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HomeGlowingNavButton(
                label = if (isBangla) "বিশ্ব ঘড়ি" else "World Clock",
                icon = Icons.Default.Schedule,
                accentColor = accentGlow,
                isHighlighted = false,
                modifier = Modifier.weight(1f),
                onClick = { onOpen(Page.WORLD_CLOCK) }
            )
            HomeGlowingNavButton(
                label = if (isBangla) "চক্র" else "Cycle",
                icon = if (isDaytime) Icons.Default.WbSunny else Icons.Default.NightsStay,
                accentColor = accentGlow,
                isHighlighted = true,
                modifier = Modifier.weight(0.88f),
                onClick = { onOpen(Page.DAY_CYCLE) }
            )
            HomeGlowingNavButton(
                label = if (isBangla) "ক্যালেন্ডার" else "Calendar",
                icon = Icons.Default.CalendarMonth,
                accentColor = accentGlow,
                isHighlighted = false,
                modifier = Modifier.weight(1f),
                onClick = { onOpen(Page.DATE) }
            )
        }
    }

    if (showPlanetDialog) {
        PlanetDetailsDialog(
            planet = planet,
            isBangla = isBangla,
            onDismiss = { showPlanetDialog = false }
        )
    }

    if (showHistoryDialog) {
        HistoricalEventsDialog(
            date = now.toLocalDate(),
            dateText = dateText,
            accentColor = accentGlow,
            isBangla = isBangla,
            onDismiss = { showHistoryDialog = false }
        )
    }
}

@Composable
private fun GorgeousOrbitalDial(
    now: LocalDateTime,
    orbitAngleDeg: Float,
    planet: WeekdayPlanet,
    analogMode: Boolean
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val centerPt = androidx.compose.ui.geometry.Offset(cx, cy)
        val orbitR = size.minDimension / 2f - 12.dp.toPx()
        val innerR = orbitR - 9.dp.toPx()

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1A202C), Color(0xFF0B0E14)),
                center = centerPt,
                radius = innerR
            ),
            radius = innerR,
            center = centerPt
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = orbitR,
            center = centerPt,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFE2E8F0).copy(alpha = 0.65f),
            radius = orbitR,
            center = centerPt,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx())
        )

        drawArc(
            brush = Brush.sweepGradient(
                0.0f to Color.Transparent,
                0.65f to Color.White.copy(alpha = 0.35f),
                1.0f to Color.White,
                center = centerPt
            ),
            startAngle = orbitAngleDeg - 130f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(cx - orbitR, cy - orbitR),
            size = androidx.compose.ui.geometry.Size(orbitR * 2, orbitR * 2),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 3.2.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6.0) - 90.0)
            val isHour = i % 5 == 0
            val tickStart = innerR - (if (isHour) 6.5.dp.toPx() else 3.5.dp.toPx())
            val tickEnd = innerR - 1.dp.toPx()
            drawLine(
                color = if (isHour) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.18f),
                start = androidx.compose.ui.geometry.Offset(
                    cx + (tickStart * cos(angle)).toFloat(),
                    cy + (tickStart * sin(angle)).toFloat()
                ),
                end = androidx.compose.ui.geometry.Offset(
                    cx + (tickEnd * cos(angle)).toFloat(),
                    cy + (tickEnd * sin(angle)).toFloat()
                ),
                strokeWidth = if (isHour) 1.6.dp.toPx() else 0.9.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        if (analogMode) {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.WHITE
                textSize = 11.5.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
                isFakeBoldText = true
                isAntiAlias = true
            }
            val numR = innerR - 14.dp.toPx()
            val labels = listOf(12 to -90.0, 3 to 0.0, 6 to 90.0, 9 to 180.0)
            labels.forEach { (num, deg) ->
                val radNum = Math.toRadians(deg)
                val nx = cx + (numR * cos(radNum)).toFloat()
                val ny = cy + (numR * sin(radNum)).toFloat() + 4.dp.toPx()
                drawContext.canvas.nativeCanvas.drawText(num.toString(), nx, ny, textPaint)
            }

            val hourAngle = Math.toRadians(((now.hour % 12 + now.minute / 60f) * 30f) - 90.0)
            val minAngle = Math.toRadians(((now.minute + now.second / 60f) * 6f) - 90.0)

            drawLine(
                color = Color.White,
                start = centerPt,
                end = androidx.compose.ui.geometry.Offset(
                    cx + (innerR * 0.48f * cos(hourAngle)).toFloat(),
                    cy + (innerR * 0.48f * sin(hourAngle)).toFloat()
                ),
                strokeWidth = 3.2.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFBBF24),
                start = centerPt,
                end = androidx.compose.ui.geometry.Offset(
                    cx + (innerR * 0.70f * cos(minAngle)).toFloat(),
                    cy + (innerR * 0.70f * sin(minAngle)).toFloat()
                ),
                strokeWidth = 2.2.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            drawCircle(color = Color(0xFFFBBF24), radius = 3.8.dp.toPx(), center = centerPt)
            drawCircle(color = Color.White, radius = 1.6.dp.toPx(), center = centerPt)
        }

        val rad = Math.toRadians(orbitAngleDeg.toDouble())
        val planetCenter = androidx.compose.ui.geometry.Offset(
            x = cx + (orbitR * cos(rad)).toFloat(),
            y = cy + (orbitR * sin(rad)).toFloat()
        )
        drawRealisticPlanet(planetCenter, 9.5.dp.toPx(), planet)
    }
}

private fun DrawScope.drawRealisticPlanet(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    planet: WeekdayPlanet
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                planet.primaryColor.copy(alpha = 0.35f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 2.2f
        ),
        radius = radius * 2.2f,
        center = center
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                planet.secondaryColor,
                planet.primaryColor,
                planet.darkShadowColor
            ),
            center = androidx.compose.ui.geometry.Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
            radius = radius * 1.45f
        ),
        radius = radius,
        center = center
    )

    drawCircle(
        color = planet.darkShadowColor.copy(alpha = 0.4f),
        radius = radius * 0.28f,
        center = androidx.compose.ui.geometry.Offset(center.x + radius * 0.22f, center.y - radius * 0.12f)
    )
    drawCircle(
        color = planet.darkShadowColor.copy(alpha = 0.3f),
        radius = radius * 0.18f,
        center = androidx.compose.ui.geometry.Offset(center.x - radius * 0.25f, center.y + radius * 0.26f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.35f),
        radius = radius * 0.15f,
        center = androidx.compose.ui.geometry.Offset(center.x - radius * 0.3f, center.y - radius * 0.3f)
    )

    if (planet.hasRing) {
        drawOval(
            color = planet.secondaryColor.copy(alpha = 0.9f),
            topLeft = androidx.compose.ui.geometry.Offset(center.x - radius * 1.75f, center.y - radius * 0.42f),
            size = androidx.compose.ui.geometry.Size(radius * 3.5f, radius * 0.84f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8.dp.toPx())
        )
    }
}


@Composable
private fun PlanetDetailsDialog(
    planet: WeekdayPlanet,
    isBangla: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2329)),
            border = BorderStroke(1.dp, planet.primaryColor.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(planet.primaryColor.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, planet.primaryColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = planet.primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBangla) planet.nameBn else planet.nameEn,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBangla) planet.titleBn else planet.titleEn,
                                color = planet.primaryColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Text(
                    text = if (isBangla) planet.descBn else planet.descEn,
                    color = Color(0xFFE2E8F0),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = planet.primaryColor.copy(alpha = 0.2f),
                        contentColor = planet.primaryColor
                    ),
                    border = BorderStroke(1.dp, planet.primaryColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isBangla) "বন্ধ করুন" else "Close",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
private fun HistoricalEventsDialog(
    date: LocalDate,
    dateText: String,
    accentColor: Color,
    isBangla: Boolean,
    onDismiss: () -> Unit
) {
    var events by remember { mutableStateOf<List<String>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(date.monthValue, date.dayOfMonth, isBangla) {
        isLoading = true
        events = fetchWikipediaOnThisDay(date.monthValue, date.dayOfMonth, isBangla)
        isLoading = false
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2329)),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isBangla) "আজকের ঐতিহাসিক ঘটনা (উইকিপিডিয়া)" else "On This Day (Wikipedia)",
                            color = accentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = dateText,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                    }
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = accentColor, strokeWidth = 2.5.dp)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        events.forEach { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(6.dp)
                                        .background(accentColor, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = event,
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor.copy(alpha = 0.2f),
                        contentColor = accentColor
                    ),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isBangla) "বন্ধ করুন" else "Close",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun getPlanetForDay(dayOfWeek: DayOfWeek): WeekdayPlanet {
    return when (dayOfWeek) {
        DayOfWeek.SUNDAY -> WeekdayPlanet(
            nameEn = "The Sun (Sunday)", nameBn = "সূর্য (রবিবার)",
            titleEn = "Center of Vitality & Energy", titleBn = "প্রাণশক্তি ও তেজের উৎস",
            descEn = "Sunday is ruled by the Sun. It symbolizes leadership, clarity, self-expression, and new beginnings.",
            descBn = "রবিবার সূর্যের দিন। জ্যোতিষশাস্ত্র ও প্রাচীন ঐতিহ্যে সূর্য নেতৃত্ব, আত্মবিশ্বাস, স্পষ্টতা এবং নতুন শুরুর প্রতীক।",
            primaryColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFFEF08A), darkShadowColor = Color(0xFF92400E)
        )
        DayOfWeek.MONDAY -> WeekdayPlanet(
            nameEn = "The Moon (Monday)", nameBn = "চাঁদ (সোমবার)",
            titleEn = "Rhythm, Calm & Intuition", titleBn = "প্রশান্তি ও অনুভূতির প্রতীক",
            descEn = "Monday is governed by the Moon. It represents emotional balance, intuition, reflection, and peaceful flow.",
            descBn = "সোমবার চাঁদের দিন। এটি মানসিক প্রশান্তি, সৃজনশীলতা, গভীর চিন্তা এবং আবেগের ভারসাম্য প্রকাশ করে।",
            primaryColor = Color(0xFF93C5FD), secondaryColor = Color(0xFFF8FAFC), darkShadowColor = Color(0xFF1E3A8A)
        )
        DayOfWeek.TUESDAY -> WeekdayPlanet(
            nameEn = "Mars (Tuesday)", nameBn = "মঙ্গল গ্রহ (মঙ্গলবার)",
            titleEn = "The Red Planet of Action", titleBn = "সাহস ও কর্মশক্তির গ্রহ",
            descEn = "Tuesday is ruled by Mars. Named after the god of courage, it fuels determination, drive, and bold action.",
            descBn = "মঙ্গলবার মঙ্গল গ্রহের দিন। লাল গ্রহ মঙ্গল দৃঢ় সংকল্প, সাহস, উদ্যম এবং লক্ষ্য অর্জনের প্রবল শক্তির প্রতীক।",
            primaryColor = Color(0xFFEF4444), secondaryColor = Color(0xFFFCA5A5), darkShadowColor = Color(0xFF7F1D1D)
        )
        DayOfWeek.WEDNESDAY -> WeekdayPlanet(
            nameEn = "Mercury (Wednesday)", nameBn = "বুধ গ্রহ (বুধবার)",
            titleEn = "Planet of Intellect & Speed", titleBn = "বুদ্ধিমত্তা ও যোগাযোগের গ্রহ",
            descEn = "Wednesday belongs to Mercury, the fastest orbiting planet. It governs communication, wit, and adaptability.",
            descBn = "বুধবার সৌরজগতের দ্রুততম গ্রহ বুধের দিন। এটি তীক্ষ্ণ বুদ্ধি, জ্ঞানার্জন, যোগাযোগ এবং দ্রুত সিদ্ধান্ত গ্রহণের প্রতীক।",
            primaryColor = Color(0xFF10B981), secondaryColor = Color(0xFFA7F3D0), darkShadowColor = Color(0xFF064E3B)
        )
        DayOfWeek.THURSDAY -> WeekdayPlanet(
            nameEn = "Jupiter (Thursday)", nameBn = "বৃহস্পতি গ্রহ (বৃহস্পতিবার)",
            titleEn = "The Giant of Wisdom & Growth", titleBn = "জ্ঞান ও সমৃদ্ধির বৃহত্তম গ্রহ",
            descEn = "Thursday is ruled by Jupiter, the largest planet in our solar system. It signifies wisdom, expansion, and fortune.",
            descBn = "বৃহস্পতিবার সৌরজগতের বৃহত্তম গ্রহ বৃহস্পতির দিন। এটি প্রজ্ঞা, উদারতা, সমৃদ্ধি এবং বড় অর্জনের প্রতীক।",
            primaryColor = Color(0xFFD97706), secondaryColor = Color(0xFFFDE68A), darkShadowColor = Color(0xFF78350F)
        )
        DayOfWeek.FRIDAY -> WeekdayPlanet(
            nameEn = "Venus (Friday)", nameBn = "শুক্র গ্রহ (শুক্রবার)",
            titleEn = "Morning Star of Harmony", titleBn = "সৌন্দর্য ও সম্প্রীতির গ্রহ",
            descEn = "Friday is governed by Venus, the brightest planet in the night sky. It symbolizes harmony, art, and beauty.",
            descBn = "শুক্রবার রাতের আকাশের উজ্জ্বলতম গ্রহ শুক্রের দিন। এটি শিল্পকলা, সৌন্দর্য, ভালোবাসা এবং সম্প্রীতির প্রতীক।",
            primaryColor = Color(0xFFEC4899), secondaryColor = Color(0xFFFBCFE8), darkShadowColor = Color(0xFF831843)
        )
        DayOfWeek.SATURDAY -> WeekdayPlanet(
            nameEn = "Saturn (Saturday)", nameBn = "শনি গ্রহ (শনিবার)",
            titleEn = "Ringed Master of Time & Focus", titleBn = "শৃঙ্খলা ও সময়ের বলয়যুক্ত গ্রহ",
            descEn = "Saturday is ruled by Saturn, famous for its majestic rings. It represents discipline, patience, and mastery.",
            descBn = "শনিবার দৃষ্টিনন্দন বলয়যুক্ত শনি গ্রহের দিন। এটি সময়ানুবর্তিতা, ধৈর্য, শৃঙ্খলা এবং দীর্ঘমেয়াদী সাফল্যের প্রতীক।",
            primaryColor = Color(0xFF8B5CF6), secondaryColor = Color(0xFFDDD6FE), darkShadowColor = Color(0xFF4C1D95),
            hasRing = true
        )
    }
}

private suspend fun fetchWikipediaOnThisDay(month: Int, day: Int, isBangla: Boolean): List<String> =
    withContext(Dispatchers.IO) {
        try {
            val lang = if (isBangla) "bn" else "en"
            val mm = month.toString().padStart(2, '0')
            val dd = day.toString().padStart(2, '0')
            val url = URL("https://$lang.wikipedia.org/api/rest_v1/feed/onthisday/events/$mm/$dd")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DateMateApp/1.0 (Android)")
                connectTimeout = 7000
                readTimeout = 7000
            }
            if (conn.responseCode == 200) {
                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val jsonArray = JSONObject(response).optJSONArray("events")
                val result = mutableListOf<String>()
                if (jsonArray != null) {
                    val limit = minOf(jsonArray.length(), 6)
                    for (i in 0 until limit) {
                        val item = jsonArray.getJSONObject(i)
                        val year = item.optString("year", "")
                        val text = item.optString("text", "")
                        if (text.isNotEmpty()) {
                            result.add(if (year.isNotEmpty()) "$year: $text" else text)
                        }
                    }
                }
                if (result.isNotEmpty()) return@withContext result
            }
        } catch (_: Exception) {
        }
        getHistoricalEventsForDate(month, day, isBangla)
    }

private fun getHistoricalEventsForDate(month: Int, day: Int, isBangla: Boolean): List<String> {
    return when {
        month == 12 && day == 9 -> if (isBangla) listOf(
            "১৮৮০: বাঙালি নারী জাগরণের অগ্রদূত বেগম রোকেয়া সাখাওয়াত হোসেন জন্মগ্রহণ করেন।",
            "১৯৬১: তাঙ্গানিকা (বর্তমান তানজানিয়া) ব্রিটিশ শাসন থেকে স্বাধীনতা লাভ করে।"
        ) else listOf(
            "1880: Begum Rokeya Sakhawat Hossain, pioneer of women's liberation in Bengal, was born.",
            "1961: Tanganyika (now part of Tanzania) gained independence from Britain."
        )
        else -> if (isBangla) listOf(
            "এই দিনে বিশ্ব ইতিহাসে বিজ্ঞান, সাহিত্য ও সংস্কৃতির নানা গুরুত্বপূর্ণ মাইলফলক অর্জিত হয়েছে।"
        ) else listOf(
            "Significant milestones in world science, literature, and culture occurred on this date."
        )
    }
}


@Composable
private fun HomeGlowingNavButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = CircleShape,
        color = if (isHighlighted) accentColor.copy(alpha = 0.16f) else Color(0xFF0E2929),
        border = BorderStroke(
            width = 1.dp,
            color = if (isHighlighted) accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f)
        ),
        shadowElevation = if (isHighlighted) 6.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        color = if (isHighlighted) accentColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isHighlighted) accentColor else Color(0xFF94A3B8),
                    modifier = Modifier.size(13.dp)
                )
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                color = if (isHighlighted) Color.White else Color(0xFFCBD5E1),
                fontSize = 11.sp,
                fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}


@Composable
private fun OrbitalProgressRing(
    progress: Float,
    isDaytime: Boolean,
    weatherCode: Int,
    modifier: Modifier = Modifier
) {
    val icon = when (weatherCode) {
        0 -> if (isDaytime) "☀" else "☾"
        1 -> if (isDaytime) "🌤" else "☁"
        2, 3 -> "☁"
        45, 48 -> "🌫"
        in 51..67, in 80..82 -> "🌧"
        in 71..77, in 85..86 -> "🌨"
        in 95..99 -> "⛈"
        else -> if (isDaytime) "☀" else "☾"
    }

    val orbColor = if (isDaytime) Color(0xFFFBBF24) else Color(0xFF34D399)
    val safeProgress = progress.coerceIn(0f, 1f)
    val angle = Math.toRadians((-90f + 360f * safeProgress).toDouble())

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = modifier) {
        val radius = maxWidth / 2f - 4.dp
        val iconSize = 9.dp
        val iconX = maxWidth / 2f + radius * kotlin.math.cos(angle).toFloat() - iconSize
        val iconY = maxHeight / 2f + radius * kotlin.math.sin(angle).toFloat() - iconSize

        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 4.dp.toPx()
            val canvasRadius = size.minDimension / 2f - stroke
            val arcSize = androidx.compose.ui.geometry.Size(
                canvasRadius * 2f, canvasRadius * 2f
            )
            val topLeft = androidx.compose.ui.geometry.Offset(
                center.x - canvasRadius,
                center.y - canvasRadius
            )
            val style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = stroke,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            drawArc(
                Color(0xFFB5F3D5).copy(alpha = 0.17f),
                -90f, 360f, false, topLeft, arcSize, style = style
            )
            drawArc(
                orbColor,
                -90f, 360f * safeProgress,
                false, topLeft, arcSize, style = style
            )

            val point = androidx.compose.ui.geometry.Offset(
                center.x + kotlin.math.cos(angle).toFloat() * canvasRadius,
                center.y + kotlin.math.sin(angle).toFloat() * canvasRadius
            )
            drawCircle(orbColor.copy(alpha = 0.25f), 11.dp.toPx(), point)
            drawCircle(orbColor, 6.dp.toPx(), point)
        }

        Text(
            text = icon,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = iconX, y = iconY),
            fontSize = 15.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun FlipClockDisplay(
    timeText: String,
    periodText: String,
    modifier: Modifier = Modifier
) {
    val parts = timeText.split(":")
    val hours = parts.getOrNull(0) ?: "--"
    val minutes = parts.getOrNull(1) ?: "--"

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        FlipClockUnit(hours)
        Text(
            ":",
            color = Color(0xFFB5F3D5),
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        FlipClockUnit(minutes)

        Text(
            periodText,
            color = Color(0xFF9BE7C5),
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun FlipClockUnit(value: String) {
    var shownValue by remember { mutableStateOf(value) }
    val rotation = remember {
        androidx.compose.animation.core.Animatable(0f)
    }

    LaunchedEffect(value) {
        if (value != shownValue) {
            rotation.animateTo(
                targetValue = 90f,
                animationSpec = androidx.compose.animation.core.tween(210)
            )
            shownValue = value
            rotation.snapTo(-90f)
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = androidx.compose.animation.core.tween(210)
            )
        }
    }

    Box(
        modifier = Modifier
            .size(width = 43.dp, height = 64.dp)
            .graphicsLayer {
                rotationX = rotation.value
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(7.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF263B37), Color(0xFF102B27))
                )
            )
            .border(1.dp, Color(0xFF6BAE91), RoundedCornerShape(7.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            shownValue,
            color = Color.White,
            fontSize = 29.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .align(Alignment.Center)
                .background(Color(0xFF071C19))
        )
    }
}

@Composable
private fun AnalogClockCanvas(
    time: java.time.LocalTime,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val center = androidx.compose.ui.geometry.Offset(cx, cy)
        val radius = size.minDimension * 0.48f

        val bezelWidth = 3.dp.toPx()

        // Original dark radial-gradient dial
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1E2430),
                    Color(0xFF12151C)
                ),
                center = center,
                radius = radius
            ),
            radius = radius
        )

        // Original bezel
        drawCircle(
            color = Color(0xFF2E3748),
            radius = radius - bezelWidth / 2f,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = bezelWidth
            )
        )

        // 60 dial marks
        for (i in 0 until 60) {
            val angle = Math.toRadians(i * 6.0 - 90.0)
            val major = i % 5 == 0

            val outer = radius * 0.91f
            val inner = radius * if (major) 0.76f else 0.83f

            val start = androidx.compose.ui.geometry.Offset(
                cx + kotlin.math.cos(angle).toFloat() * inner,
                cy + kotlin.math.sin(angle).toFloat() * inner
            )
            val end = androidx.compose.ui.geometry.Offset(
                cx + kotlin.math.cos(angle).toFloat() * outer,
                cy + kotlin.math.sin(angle).toFloat() * outer
            )

            drawLine(
                color = if (major) Color(0xFFF0F4F8)
                        else Color(0xFF718096),
                start = start,
                end = end,
                strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        // Hour hand — original white, 6dp, 50% radius
        val hourAngle = Math.toRadians(
            ((time.hour % 12) * 30.0 + time.minute * 0.5) - 90.0
        )
        drawLine(
            color = Color.White,
            start = center,
            end = androidx.compose.ui.geometry.Offset(
                cx + kotlin.math.cos(hourAngle).toFloat() * radius * 0.50f,
                cy + kotlin.math.sin(hourAngle).toFloat() * radius * 0.50f
            ),
            strokeWidth = 6.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Minute hand — original light slate, 4dp, 72% radius
        val minuteAngle = Math.toRadians(time.minute * 6.0 - 90.0)
        drawLine(
            color = Color(0xFFCBD5E1),
            start = center,
            end = androidx.compose.ui.geometry.Offset(
                cx + kotlin.math.cos(minuteAngle).toFloat() * radius * 0.72f,
                cy + kotlin.math.sin(minuteAngle).toFloat() * radius * 0.72f
            ),
            strokeWidth = 4.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // No second hand

        // Original orange center pin
        drawCircle(
            color = Color(0xFFFF5A36),
            radius = 6.dp.toPx(),
            center = center
        )
        drawCircle(
            color = Color(0xFF12151C),
            radius = 2.5.dp.toPx(),
            center = center
        )
    }
}
@Composable
private fun WavingBangladeshFlag() {
    val transition = rememberInfiniteTransition(label = "bangladesh-flag")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing)
        ),
        label = "flag-wave"
    )

    Canvas(Modifier.width(220.dp).height(54.dp)) {
        val flagHeight = size.height * 0.94f
        val flagWidth = flagHeight * 5f / 3f
        val left = (size.width - flagWidth) / 2f
        val top = (size.height - flagHeight) / 2f
        val amplitude = 3.2.dp.toPx()
        val path = Path()
        val segments = 36

        fun waveY(x: Float): Float {
            val progress = x / flagWidth
            return amplitude * progress * kotlin.math.sin(progress * 2f * Math.PI.toFloat() * 1.15f + phase)
        }

        for (i in 0..segments) {
            val x = flagWidth * i / segments
            val y = top + waveY(x)
            if (i == 0) path.moveTo(left + x, y) else path.lineTo(left + x, y)
        }
        for (i in segments downTo 0) {
            val x = flagWidth * i / segments
            val y = top + flagHeight + waveY(x)
            path.lineTo(left + x, y)
        }
        path.close()
        drawPath(path, Color(0xFF006A4E))

        // Soft folds give the flag a cloth-like appearance.
        for (i in 1..5) {
            val x = left + flagWidth * i / 6f
            val fold = waveY(flagWidth * i / 6f)
            drawLine(
                Color.White.copy(alpha = if (i % 2 == 0) 0.13f else 0.06f),
                Offset(x, top + fold),
                Offset(x, top + flagHeight + fold),
                strokeWidth = 2.dp.toPx()
            )
        }

        val discX = left + flagWidth * 0.45f + waveY(flagWidth * 0.45f) * 0.45f
        val discY = top + flagHeight * 0.5f + waveY(flagWidth * 0.45f) * 0.35f
        drawCircle(
            Color(0xFFF42A41),
            radius = flagHeight * 0.20f,
            center = Offset(discX, discY)
        )
    }
}

private data class WorldClockCity(
    val name: String,
    val zone: String,
    val country: String,
    val countryEnglish: String = country
)

@Composable
private fun WorldClockScreen(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isBangla = LocalLanguage.current == "bn"
    val locale = if (isBangla) java.util.Locale("bn", "BD") else java.util.Locale.ENGLISH
    val prefs = remember {
        context.getSharedPreferences(
            "datemate_world_clock",
            android.content.Context.MODE_PRIVATE
        )
    }

    val defaults = listOf(
        "Asia/Dhaka", "Asia/Dubai", "Europe/London",
        "Asia/Tokyo", "America/New_York"
    )

    val zones = remember {
        androidx.compose.runtime.mutableStateListOf<String>().apply {
            repeat(5) { index ->
                add(prefs.getString("slot$index", defaults[index]) ?: defaults[index])
            }
        }
    }

    var active by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf(-1) }
    var search by remember { mutableStateOf("") }
    var continent by remember { mutableStateOf("All") }
    var instant by remember { mutableStateOf(java.time.Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            instant = java.time.Instant.now()
            kotlinx.coroutines.delay(1000L)
        }
    }

    val cities = remember(locale) {
        val map = LinkedHashMap<String, WorldClockCity>()

        java.util.Locale.getISOCountries().forEach { code ->
            val countryLocale = java.util.Locale("", code)
            val localizedCountry = countryLocale.getDisplayCountry(locale)
            val englishCountry = countryLocale.getDisplayCountry(java.util.Locale.ENGLISH)

            val countryZoneIds = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                android.icu.util.TimeZone.getAvailableIDs(code)
            } else {
                emptyArray<String>()
            }

            countryZoneIds.forEach { id ->
                val cityName = id.substringAfterLast('/').replace('_', ' ')
                map.putIfAbsent(
                    id,
                    WorldClockCity(
                        name = cityName,
                        zone = id,
                        country = localizedCountry,
                        countryEnglish = englishCountry
                    )
                )
            }
        }

        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.N) {
            java.util.TimeZone.getAvailableIDs().forEach { id ->
                map.putIfAbsent(
                    id,
                    WorldClockCity(
                        name = id.substringAfterLast('/').replace('_', ' '),
                        zone = id,
                        country = "",
                        countryEnglish = ""
                    )
                )
            }
        }

        val defaultCountries = mapOf(
            "Asia/Dhaka" to Pair("বাংলাদেশ", "Bangladesh"),
            "Asia/Dubai" to Pair("সংযুক্ত আরব আমিরাত", "United Arab Emirates"),
            "Europe/London" to Pair("যুক্তরাজ্য", "United Kingdom"),
            "Asia/Tokyo" to Pair("জাপান", "Japan"),
            "America/New_York" to Pair("যুক্তরাষ্ট্র", "United States")
        )

        defaults.forEach { id ->
            val names = defaultCountries[id]
            if (names != null) {
                map[id] = WorldClockCity(
                    id.substringAfterLast('/').replace('_', ' '),
                    id,
                    if (isBangla) names.first else names.second,
                    names.second
                )
            }
        }

        map.values.sortedWith(
            compareBy<WorldClockCity> { it.countryEnglish }
                .thenBy { it.name }
        )
    }

    fun cityFor(id: String): WorldClockCity =
        cities.firstOrNull { it.zone == id }
            ?: WorldClockCity(
                id.substringAfterLast('/').replace('_', ' '),
                id,
                "",
                ""
            )

    fun continentFor(zone: String): String = when {
        zone.startsWith("Asia/") -> "Asia"
        zone.startsWith("Europe/") -> "Europe"
        zone.startsWith("Africa/") -> "Africa"
        zone.startsWith("America/") -> "America"
        zone.startsWith("Australia/") || zone.startsWith("Pacific/") -> "Oceania"
        zone.startsWith("Atlantic/") -> "Atlantic"
        else -> "Other"
    }

    val dark = LocalSurface.current != Color.White
    val bgTop = if (dark) Color(0xFF0E141B) else Color(0xFFF3F6FA)
    val bgBottom = if (dark) Color(0xFF151E29) else Color(0xFFE5ECF4)
    val textPrimary = if (dark) Color(0xFFF4F7FB) else Color(0xFF121A24)
    val textSecondary = if (dark) Color(0xFF9AA8B8) else Color(0xFF5A6878)
    val pillBg = if (dark) Color(0xFF1E2834) else Color(0xFFDCE4EE)
    val pillActiveBg = if (dark) Color(0xFF344559) else Color(0xFF1E2834)
    val accentBlue = Color(0xFF64B5F6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onBack() },
                shape = CircleShape,
                color = pillBg
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Home,
                        contentDescription = tr("Home", "হোম"),
                        tint = textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Text(
                tr("World Clock", "বিশ্ব ঘড়ি"),
                color = textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = CircleShape,
                color = pillBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Language,
                        contentDescription = null,
                        tint = accentBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "5/5",
                        color = textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        OutlinedTextField(
            value = search,
            onValueChange = {
                search = it
                editing = active
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = textSecondary)
            },
            placeholder = {
                Text(
                    tr("Search country, city or time zone", "দেশ, শহর বা টাইমজোন খুঁজুন"),
                    color = textSecondary,
                    fontSize = 13.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = pillBg,
                unfocusedContainerColor = pillBg,
                focusedTextColor = textPrimary,
                unfocusedTextColor = textPrimary,
                focusedBorderColor = accentBlue,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = accentBlue
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr("Explore every time zone", "পৃথিবীর সময় অঞ্চল ঘুরে দেখুন"),
                    color = textSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
                Text("🌏 🌍 🌎", fontSize = 16.sp)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Asia", "Europe", "America", "Africa", "Oceania")
                    .forEach { item ->
                        val label = when (item) {
                            "All" -> tr("All", "সব")
                            "Asia" -> tr("Asia", "এশিয়া")
                            "Europe" -> tr("Europe", "ইউরোপ")
                            "America" -> tr("America", "আমেরিকা")
                            "Africa" -> tr("Africa", "আফ্রিকা")
                            else -> tr("Oceania", "ওশেনিয়া")
                        }
                        val isSelected = continent == item
                        Surface(
                            modifier = Modifier.clickable { continent = item },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) pillActiveBg else pillBg,
                            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, accentBlue.copy(alpha = 0.5f)) else null
                        ) {
                            Text(
                                label,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                color = if (isSelected) Color.White else textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                tr("YOUR WORLD CLOCKS", "আপনার বিশ্ব ঘড়ি"),
                color = textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.weight(1f)
            )

            Row(
                modifier = Modifier
                    .clickable {
                        editing = active
                        search = ""
                    }
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = null,
                    tint = textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    tr("Replace city", "শহর বদলান"),
                    color = textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        zones.forEachIndexed { index, zone ->
            val city = cityFor(zone)
            val cityTime = instant.atZone(java.time.ZoneId.of(zone))
            val localHour = cityTime.hour
            val minuteProgress = (localHour * 60 + cityTime.minute) / 1440f

            val cardGradient = when (localHour) {
                in 0..4 -> listOf(Color(0xFF14213D), Color(0xFF231942))
                in 5..6 -> listOf(Color(0xFF1D2D50), Color(0xFF6B4E71))
                in 7..11 -> listOf(Color(0xFF2B5876), Color(0xFF4E4376))
                in 12..16 -> listOf(Color(0xFFC89652), Color(0xFFD98A5B))
                in 17..19 -> listOf(Color(0xFF3E3B6E), Color(0xFF9E5A63))
                else -> listOf(Color(0xFF18314F), Color(0xFF284B63))
            }
            val isDay = localHour in 6..17
            val timeFormat = DateTimeFormatter.ofPattern("hh:mm:ss", locale)
            val amPmFormat = DateTimeFormatter.ofPattern("a", locale)
            val dateFormat = DateTimeFormatter.ofPattern("EEE, dd MMM", locale)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        active = index
                        editing = index
                        search = ""
                    },
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 4.dp,
                border = if (index == active) androidx.compose.foundation.BorderStroke(1.2.dp, Color.White.copy(alpha = 0.45f)) else null
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(cardGradient))
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    city.name.replace('_', ' '),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    city.country,
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        cityTime.format(timeFormat),
                                        color = Color.White,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        cityTime.format(amPmFormat),
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                                Text(
                                    cityTime.format(dateFormat),
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        androidx.compose.foundation.Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                        ) {
                            val barHeight = 4.dp.toPx()
                            val centerY = size.height / 2f
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.22f),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, centerY - barHeight / 2f),
                                size = androidx.compose.ui.geometry.Size(size.width, barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barHeight, barHeight)
                            )

                            val indicatorX = (size.width * minuteProgress).coerceIn(8.dp.toPx(), size.width - 8.dp.toPx())
                            if (isDay) {
                                drawCircle(
                                    color = Color(0xFFFFD54F).copy(alpha = 0.35f),
                                    radius = 9.dp.toPx(),
                                    center = androidx.compose.ui.geometry.Offset(indicatorX, centerY)
                                )
                                drawCircle(
                                    color = Color(0xFFFFF176),
                                    radius = 5.dp.toPx(),
                                    center = androidx.compose.ui.geometry.Offset(indicatorX, centerY)
                                )
                            } else {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.25f),
                                    radius = 8.dp.toPx(),
                                    center = androidx.compose.ui.geometry.Offset(indicatorX, centerY)
                                )
                                drawCircle(
                                    color = Color(0xFFE3F2FD),
                                    radius = 5.dp.toPx(),
                                    center = androidx.compose.ui.geometry.Offset(indicatorX, centerY)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Info,
                contentDescription = null,
                tint = textSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                tr(
                    "You can have up to 5 clocks. Tap a city to edit it.",
                    "সর্বোচ্চ ৫টি ঘড়ি রাখা যাবে। শহর বদলাতে কার্ডে ট্যাপ করুন।"
                ),
                color = textSecondary,
                fontSize = 11.sp
            )
        }
    }

    if (editing >= 0) {
        val filtered = remember(search, cities, continent) {
            cities.asSequence()
                .filter { city ->
                    continent == "All" || continentFor(city.zone) == continent
                }
                .filter { city ->
                    search.isBlank() ||
                        city.name.contains(search.trim(), ignoreCase = true) ||
                        city.country.contains(search.trim(), ignoreCase = true) ||
                        city.countryEnglish.contains(search.trim(), ignoreCase = true) ||
                        city.zone.contains(search.trim(), ignoreCase = true)
                }
                .take(500)
                .toList()
        }

        AlertDialog(
            onDismissRequest = { editing = -1 },
            title = {
                Text(tr("Choose a country or city", "দেশ বা শহর বেছে নিন"))
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        placeholder = {
                            Text(tr("Country, city or time zone", "দেশ, শহর বা টাইমজোন"))
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        tr("${filtered.size} results shown (maximum 500)", "সর্বোচ্চ ৫০০টি ফলাফল দেখানো হচ্ছে"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )

                    LazyColumn(modifier = Modifier.height(350.dp)) {
                        items(filtered) { city ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        zones[editing] = city.zone
                                        prefs.edit()
                                            .putString("slot$editing", city.zone)
                                            .apply()
                                        active = editing
                                        editing = -1
                                        search = ""
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text(
                                    city.name,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    city.country + " · " + city.countryEnglish + " · " + city.zone,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { editing = -1 }) {
                    Text(tr("Close", "বন্ধ করুন"))
                }
            }
        )
    }
}
@Composable
private fun AnalogClockFace(
    now: LocalDateTime,
    clockSize: androidx.compose.ui.unit.Dp = 184.dp,
    showSeconds: Boolean = true
) {
    val mint = Color(0xFF8FE0BD)
    val face = Color(0xFF0B5944)
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(clockSize)
    ) {
        val c = center
        val radius = size.minDimension / 2f - 5.dp.toPx()
        drawCircle(color = mint.copy(alpha = 0.12f), radius = radius + 5.dp.toPx(), center = c)
        drawCircle(color = face, radius = radius, center = c)
        drawCircle(color = mint.copy(alpha = 0.22f), radius = radius, center = c, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))

        for (i in 0 until 60) {
            val angle = Math.PI * i / 30.0 - Math.PI / 2.0
            val major = i % 5 == 0
            val outer = radius - 9.dp.toPx()
            val inner = outer - if (major) 10.dp.toPx() else 4.dp.toPx()
            val x1 = c.x + kotlin.math.cos(angle).toFloat() * inner
            val y1 = c.y + kotlin.math.sin(angle).toFloat() * inner
            val x2 = c.x + kotlin.math.cos(angle).toFloat() * outer
            val y2 = c.y + kotlin.math.sin(angle).toFloat() * outer
            drawLine(
                color = if (major) mint else mint.copy(alpha = 0.45f),
                start = androidx.compose.ui.geometry.Offset(x1, y1),
                end = androidx.compose.ui.geometry.Offset(x2, y2),
                strokeWidth = if (major) 2.5.dp.toPx() else 1.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        fun hand(value: Double, length: Float, width: Float, color: Color) {
            val angle = value * Math.PI / 180.0 - Math.PI / 2.0
            drawLine(
                color = color,
                start = c,
                end = androidx.compose.ui.geometry.Offset(
                    c.x + kotlin.math.cos(angle).toFloat() * length,
                    c.y + kotlin.math.sin(angle).toFloat() * length
                ),
                strokeWidth = width,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        val seconds = now.second + now.nano / 1_000_000_000.0
        val minutes = now.minute + seconds / 60.0
        val hours = (now.hour % 12) + minutes / 60.0
        hand(hours * 30.0, radius * 0.48f, 5.dp.toPx(), Color.White)
        hand(minutes * 6.0, radius * 0.70f, 3.5.dp.toPx(), mint)
        if (showSeconds) {
        hand(seconds * 6.0, radius * 0.78f, 1.5.dp.toPx(), Color(0xFFFFC978))
        }
        drawCircle(color = Color.White, radius = 5.dp.toPx(), center = c)
        drawCircle(color = mint, radius = 2.dp.toPx(), center = c)
    }
}

@Composable
private fun ClockScreen() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var mode by remember { mutableStateOf("Analog") }
    val clockBlue = LocalBlue.current
    val clockNavy = LocalNavy.current

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            kotlinx.coroutines.delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            tr("Clock", "ঘড়ি"),
            color = clockNavy,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(
                selected = mode == "Analog",
                onClick = { mode = "Analog" },
                label = { Text(tr("Analog", "অ্যানালগ")) }
            )
            FilterChip(
                selected = mode == "Digital",
                onClick = { mode = "Digital" },
                label = { Text(tr("Digital", "ডিজিটাল")) }
            )
        }

        if (mode == "Analog") {
            androidx.compose.foundation.Canvas(Modifier.size(280.dp)) {
                val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension * 0.46f

                drawCircle(Color(0xFFF1F7F3), radius, center)
                drawCircle(clockBlue, radius, center, style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))

                for (i in 0 until 60) {
                    val angle = Math.toRadians(i * 6.0)
                    val outer = radius * 0.91f
                    val inner = radius * if (i % 5 == 0) 0.78f else 0.86f
                    val start = androidx.compose.ui.geometry.Offset(
                        center.x + kotlin.math.cos(angle).toFloat() * inner,
                        center.y + kotlin.math.sin(angle).toFloat() * inner
                    )
                    val end = androidx.compose.ui.geometry.Offset(
                        center.x + kotlin.math.cos(angle).toFloat() * outer,
                        center.y + kotlin.math.sin(angle).toFloat() * outer
                    )
                    drawLine(clockNavy, start, end, if (i % 5 == 0) 3.dp.toPx() else 1.dp.toPx())
                }

                fun hand(angleDegrees: Double, length: Float, width: Float, color: Color) {
                    val angle = Math.toRadians(angleDegrees - 90.0)
                    val end = androidx.compose.ui.geometry.Offset(
                        center.x + kotlin.math.cos(angle).toFloat() * length,
                        center.y + kotlin.math.sin(angle).toFloat() * length
                    )
                    drawLine(color, center, end, width, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }

                hand((now.hour % 12) * 30.0 + now.minute * 0.5, radius * 0.52f, 6.dp.toPx(), clockNavy)
                hand(now.minute * 6.0 + now.second * 0.1, radius * 0.72f, 4.dp.toPx(), clockBlue)
                hand(now.second * 6.0, radius * 0.82f, 2.dp.toPx(), Color.Red)
                drawCircle(Color.Red, 5.dp.toPx(), center)
            }
        } else {
            Text(
                now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")),
                color = clockNavy,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            now.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")),
            color = clockNavy,
            fontSize = 16.sp
        )
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(Color(0xFFE9EEFF), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = LocalBlue.current) }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, color = LocalNavy.current, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(subtitle, color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = LocalNavy.current.copy(alpha = 0.68f))
        }
    }
}

@Composable
private fun GameTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = LocalBlue.current, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(8.dp)); Text(title, color = LocalNavy.current, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}


private data class CalendarSelectedItem(
    val label: String,
    val destination: Page? = null,
    val manageEvents: Boolean = false,
    val description: String = ""
)


private fun isWeekendForCountry(date: LocalDate, countryCode: String): Boolean {
    val day = date.dayOfWeek
    return when (countryCode.uppercase()) {
        "BD", "SA", "QA", "KW", "BH", "OM", "JO", "EG", "IL", "MV" ->
            day == java.time.DayOfWeek.FRIDAY ||
            day == java.time.DayOfWeek.SATURDAY
        "IR" -> day == java.time.DayOfWeek.FRIDAY
        "NP" -> day == java.time.DayOfWeek.SATURDAY
        else -> day == java.time.DayOfWeek.SATURDAY ||
                day == java.time.DayOfWeek.SUNDAY
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun DateScreen(
    notes: List<NoteEntity>,
    trackers: List<ValidityEntity>,
    reminders: List<ReminderEntity>,
    medicines: List<MedicineEntity>,
    calendarEvents: List<CalendarEventEntity>,
    calendarHolidays: List<HolidayEntity>,
    holidayCountryCode: String,
    onHome: () -> Unit,
    onManageEvents: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenPage: (Page) -> Unit,
    onCountrySelected: (String) -> Unit,
    onUseAutomaticCountry: () -> Unit
) {
    val today = LocalDate.now()
    var selected by remember { mutableStateOf(today) }
    var compareDate by remember { mutableStateOf(today) }
    var month by remember { mutableStateOf(java.time.YearMonth.from(today)) }
    val calendarContext = androidx.compose.ui.platform.LocalContext.current
    val calendarPrefs = remember {
        calendarContext.getSharedPreferences("datemate_settings", android.content.Context.MODE_PRIVATE)
    }
    var calendarView by remember { mutableStateOf("month") }
    var weekStart by remember {
        mutableStateOf(calendarPrefs.getInt("calendar_week_start", 0).coerceIn(0, 6))
    }
    val weekStartDay = when (weekStart) {
        0 -> 6 // Saturday
        1 -> 7 // Sunday
        else -> weekStart - 1 // Monday to Friday
    }
    val weekStartDate = selected.minusDays(
        ((selected.dayOfWeek.value - weekStartDay + 7) % 7).toLong()
    )
    val weekDays = (0..6).map { weekStartDate.plusDays(it.toLong()) }
    var pickCompare by remember { mutableStateOf(false) }
    var showCountryPicker by remember { mutableStateOf(false) }
    var showSelectedDateSheet by remember { mutableStateOf(false) }
    var countrySearch by remember { mutableStateOf("") }

    val countryLocale = if (LocalLanguage.current == "bn")
        java.util.Locale("bn", "BD") else java.util.Locale.getDefault()

    val countries = remember(countryLocale) {
        java.util.Locale.getISOCountries()
            .map { code ->
                code to java.util.Locale("", code).getDisplayCountry(countryLocale)
            }
            .filter { it.second.isNotBlank() }
            .sortedBy { it.second.lowercase(countryLocale) }
    }

    val filteredCountries = remember(countrySearch, countries) {
        countries.filter { (code, name) ->
            name.contains(countrySearch, ignoreCase = true) ||
                code.contains(countrySearch, ignoreCase = true)
        }
    }

    fun flagFor(code: String): String = code
        .filter { it in 'A'..'Z' }
        .map {
            String(Character.toChars(0x1F1E6 + it.code - 'A'.code))
        }
        .joinToString("")


    if (showCountryPicker) {
        AlertDialog(
            onDismissRequest = {
                showCountryPicker = false
                countrySearch = ""
            },
            title = {
                Text(tr("Choose holiday country", "ছুটির দেশ নির্বাচন"))
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                ) {
                    OutlinedTextField(
                        value = countrySearch,
                        onValueChange = { countrySearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = {
                            Text(tr("Search country", "দেশ খুঁজুন"))
                        }
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(
                                androidx.compose.foundation.rememberScrollState()
                            )
                    ) {
                        filteredCountries.forEach { (code, name) ->
                            Text(
                                text = "${flagFor(code)}  $name  ($code)",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCountrySelected(code)
                                        showCountryPicker = false
                                        countrySearch = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 12.dp),
                                color = LocalNavy.current
                            )
                        }

                        if (filteredCountries.isEmpty()) {
                            Text(
                                tr("No country found", "কোনো দেশ পাওয়া যায়নি"),
                                modifier = Modifier.padding(12.dp),
                                color = LocalNavy.current
                            )
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        onUseAutomaticCountry()
                        showCountryPicker = false
                        countrySearch = ""
                    }
                ) {
                    Text(tr("Use automatic country", "স্বয়ংক্রিয় দেশ"))
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        showCountryPicker = false
                        countrySearch = ""
                    }
                ) {
                    Text(tr("Close", "বন্ধ"))
                }
            }
        )
    }


    val firstDayOffset = (month.atDay(1).dayOfWeek.value - weekStartDay + 7) % 7
    val daysInMonth = month.lengthOfMonth()

    fun medicineActiveOn(item: MedicineEntity, date: LocalDate): Boolean {
        val start = runCatching { LocalDate.parse(item.startDate) }.getOrNull() ?: return false
        if (item.durationDays < 1) return false
        val end = start.plusDays(item.durationDays.toLong() - 1)
        return !date.isBefore(start) && !date.isAfter(end) &&
            (item.morningEnabled || item.noonEnabled || item.nightEnabled || item.customEnabled)
    }

    fun noteOn(date: LocalDate) = notes.any { note ->
        buildList {
            note.alarmAtMillis?.let { add(it) }
            addAll(decodeAlarmTimes(note.extraAlarmTimes))
        }.any { at ->
            java.time.Instant.ofEpochMilli(at)
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate() == date
        }
    }

    fun validityOn(date: LocalDate) = trackers.any { it.endDate == date.toString() }
    fun expiryOn(date: LocalDate) = reminders.any { it.endDate == date.toString() }
    fun medicineOn(date: LocalDate) = medicines.any { medicineActiveOn(it, date) }

    fun eventOn(date: LocalDate) = calendarEvents.any {
        it.startDate <= date.toString() && it.endDate >= date.toString()
    }

    val selectedEvents = buildList<CalendarSelectedItem> {
        notes.filter { note ->
            buildList {
                note.alarmAtMillis?.let { add(it) }
                addAll(decodeAlarmTimes(note.extraAlarmTimes))
            }.any { at ->
                java.time.Instant.ofEpochMilli(at)
                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate() == selected
            }
        }.forEach { item ->
            add(CalendarSelectedItem(
                "Note: ${item.title.ifBlank { "Note" }}",
                Page.NOTES,
                description = item.body
            ))
        }

        medicines.filter { medicineActiveOn(it, selected) }.forEach { item ->
            val slots = buildList {
                if (item.morningEnabled) add("Morning ${item.morningTime}")
                if (item.noonEnabled) add("Noon ${item.noonTime}")
                if (item.nightEnabled) add("Night ${item.nightTime}")
                if (item.customEnabled) add("Custom ${item.customTime}")
            }
            val details = buildList {
                if (slots.isNotEmpty()) add(slots.joinToString(", "))
                if (item.note.isNotBlank()) add(item.note)
            }.joinToString(" • ")

            add(CalendarSelectedItem(
                "Medicine: ${item.name}",
                Page.MEDICINE,
                description = details
            ))
        }

        trackers.filter { it.endDate == selected.toString() }.forEach { item ->
            val details = buildList {
                if (item.documentType.isNotBlank()) add(item.documentType)
                if (item.startDate.isNotBlank()) add("From: ${item.startDate}")
                add("Valid until: ${item.endDate}")
                if (item.note.isNotBlank()) add(item.note)
            }.joinToString(" • ")

            add(CalendarSelectedItem(
                "Validity: ${item.name}",
                Page.VALIDITY,
                description = details
            ))
        }

        reminders.filter { it.endDate == selected.toString() }.forEach { item ->
            val details = buildList {
                if (item.productCategory.isNotBlank()) add(item.productCategory)
                add("Quantity: ${item.quantity}")
                add("Expiry: ${item.endDate}")
                if (item.note.isNotBlank()) add(item.note)
            }.joinToString(" • ")

            add(CalendarSelectedItem(
                "Product: ${item.name}",
                Page.EXPIRY,
                description = details
            ))
        }

        calendarHolidays.filter {
            it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                it.date == selected.toString()
        }.forEach { item ->
            add(CalendarSelectedItem(
                "Holiday: ${item.name}",
                description = item.description
            ))
        }

        calendarEvents.filter {
            it.startDate <= selected.toString() &&
                it.endDate >= selected.toString()
        }.forEach { item ->
            val details = buildList {
                if (item.description.isNotBlank()) add(item.description)
                if (item.location.isNotBlank()) add("Location: ${item.location}")
                if (!item.allDay && item.startTime.isNotBlank()) {
                    add(if (item.endTime.isNotBlank()) {
                        "${item.startTime} - ${item.endTime}"
                    } else {
                        item.startTime
                    })
                } else if (item.allDay) {
                    add("All day")
                }
                if (item.startDate != item.endDate) {
                    add("${item.startDate} - ${item.endDate}")
                }
            }.joinToString(" • ")

            add(CalendarSelectedItem(
                "Event: ${item.title}",
                manageEvents = true,
                description = details
            ))
        }
    }

    var showCalendarViewDropdown by remember { mutableStateOf(false) }
    var showWeekStartDropdown by remember { mutableStateOf(false) }

        val countryName = holidayCountryCode
            .takeIf { it.matches(Regex("[A-Z]{2}")) }
            ?.let { java.util.Locale("", it).getDisplayCountry(countryLocale) }
            .orEmpty()
        val countryFlag = holidayCountryCode
            .filter { it in 'A'..'Z' }
            .map {
                String(Character.toChars(0x1F1E6 + it.code - 'A'.code))
            }
            .joinToString("")

    Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onHome,
                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                ) {
                    Icon(Icons.Default.Home, contentDescription = tr("Home", "হোম"), tint = LocalBlue.current)
                }
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(tr("DateMate", "ডেটমেট"), color = MaterialTheme.colorScheme.onSurface, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("Every Date, A New Story.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, maxLines = 1)
                    }
                }
                Surface(
                    onClick = { showCountryPicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        if (countryName.isNotBlank()) "$countryFlag $countryName  ▾" else tr("Country ▾", "দেশ ▾"),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    tr(tr("TODAY", "আজ"), "আজ"),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    today.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", countryLocale)),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

                if (calendarView == "week") {
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                LocalSurface.current,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                tr("Selected Day Agenda", "নির্বাচিত দিনের কার্যতালিকা"),
                                color = LocalNavy.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "${selectedEvents.count { !it.label.startsWith("Holiday:") }}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Text(
                            selected.format(
                                DateTimeFormatter.ofPattern(
                                    "EEEE, dd MMMM yyyy",
                                    if (LocalLanguage.current == "bn")
                                        java.util.Locale("bn", "BD")
                                    else java.util.Locale.getDefault()
                                )
                            ),
                            color = LocalNavy.current.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )

                        if (selectedEvents.none { !it.label.startsWith("Holiday:") }) {
                            Text(
                                tr(
                                    "No agenda items for this day",
                                    "এই দিনে কোনো কার্যক্রম নেই"
                                ),
                                color = LocalNavy.current.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        } else {
                            selectedEvents.filterNot { it.label.startsWith("Holiday:") }.forEach { event ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.secondaryContainer,
                                        RoundedCornerShape(12.dp)
                                        )
                                        .clickable(
                                            enabled = event.destination != null ||
                                                event.manageEvents
                                        ) {
                                            when {
                                                event.destination != null ->
                                                    onOpenPage(event.destination)
                                                event.manageEvents ->
                                                    onManageEvents()
                                            }
                                        }
                                        .padding(11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            event.label,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (event.description.isNotBlank()) {
                                            Text(
                                                event.description,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f),
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                    if (event.destination != null ||
                                        event.manageEvents
                                    ) {
                                        Icon(
                                            Icons.Default.ChevronRight,
                                            contentDescription = "Open",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (calendarView == "agenda") {
                    Text(
                        tr("Agenda", "এজেন্ডা") + " — " +
                            month.format(DateTimeFormatter.ofPattern("MMMM yyyy")),
                        color = LocalNavy.current,
                        fontWeight = FontWeight.Bold
                    )
                    (1..month.lengthOfMonth()).forEach { dayNumber ->
                        val agendaDate = month.atDay(dayNumber)
                        val agendaCount =
                            (if (noteOn(agendaDate)) 1 else 0) +
                            medicines.count { medicineActiveOn(it, agendaDate) } +
                            trackers.count { it.endDate == agendaDate.toString() } +
                            reminders.count { it.endDate == agendaDate.toString() } +
                            calendarEvents.count {
                                it.startDate <= agendaDate.toString() &&
                                    it.endDate >= agendaDate.toString()
                            }

                        val hasItems = agendaCount > 0

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    if (agendaDate == selected)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else LocalSurface.current,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    selected = agendaDate
                                    showSelectedDateSheet = true
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    agendaDate.format(
                                        DateTimeFormatter.ofPattern("EEE, dd MMM")
                                    ),
                                    color = LocalNavy.current,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!hasItems) {
                                    Text(
                                        tr("No scheduled items", "কোনো কার্যক্রম নেই"),
                                        color = LocalNavy.current.copy(alpha = 0.55f),
                                        fontSize = 11.sp
                                    )
                                } else {
                                    Text(
                                        tr(
                                            "$agendaCount scheduled items",
                                            "মোট $agendaCountি কার্যক্রম"
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (medicineOn(agendaDate)) Text("💊", fontSize = 15.sp)
                                if (noteOn(agendaDate)) Text("📝", fontSize = 15.sp)
                                if (validityOn(agendaDate)) Text("🛡️", fontSize = 15.sp)
                                if (expiryOn(agendaDate)) Text("📦", fontSize = 15.sp)
                                if (eventOn(agendaDate)) Text("📅", fontSize = 15.sp)
                            }
                            if (calendarHolidays.any {
                                it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                    it.date == agendaDate.toString()
                            }) {
                                Icon(
                                    Icons.Default.Celebration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                }

                        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF141B2D),
                            Color(0xFF0E1320)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calendar View Segmented Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("CALENDAR VIEW", "ক্যালেন্ডার ভিউ"),
                    color = Color(0xFF38BDF8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        "month" to tr("Month", "মাস"),
                        "week" to tr("Week", "সপ্তাহ"),
                        "day" to tr("Day", "দিন"),
                        "year" to tr("Year", "বছর"),
                        "agenda" to tr("Agenda", "এজেন্ডা")
                    ).forEach { (value, label) ->
                        val active = calendarView == value
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (active) Brush.horizontalGradient(
                                        listOf(Color(0xFF0284C7), Color(0xFF38BDF8))
                                    ) else Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                )
                                .clickable { calendarView = value }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.6f),
                                fontSize = 11.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Week Starts Compact Chip Pills
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("WEEK STARTS ON", "সপ্তাহ শুরু"),
                    color = Color(0xFF34D399),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                val shortDays = listOf(
                    tr("Sat", "শনি"),
                    tr("Sun", "রবি"),
                    tr("Mon", "সোম"),
                    tr("Tue", "মঙ্গল"),
                    tr("Wed", "বুধ"),
                    tr("Thu", "বৃহঃ"),
                    tr("Fri", "শুক্র")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    shortDays.forEachIndexed { index, dayLabel ->
                        val active = weekStart == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0xFF10B981).copy(alpha = 0.28f)
                                    else Color.White.copy(alpha = 0.04f)
                                )
                                .border(
                                    1.dp,
                                    if (active) Color(0xFF34D399) else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    weekStart = index
                                    calendarPrefs.edit()
                                        .putInt("calendar_week_start", index)
                                        .apply()
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = dayLabel,
                                color = if (active) Color(0xFF6EE7B7) else Color.White.copy(alpha = 0.55f),
                                fontSize = 10.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }


            Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            when (calendarView) {
                                "week" -> selected = selected.minusWeeks(1)
                                "day" -> selected = selected.minusDays(1)
                                "year" -> selected = selected.minusYears(1)
                                else -> month = month.minusMonths(1)
                            }
                            month = java.time.YearMonth.from(selected).let {
                                if (calendarView == "month" || calendarView == "agenda") month else it
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        when (calendarView) {
                            "week" -> "${weekStartDate} – ${weekStartDate.plusDays(6)}"
                            "day" -> selected.format(DateTimeFormatter.ofPattern(
                                "EEEE, d MMMM yyyy",
                                if (LocalLanguage.current == "bn") java.util.Locale("bn", "BD")
                                else java.util.Locale.getDefault()
                            ))
                            "year" -> selected.year.toString()
                            else -> month.format(DateTimeFormatter.ofPattern(
                                "MMMM yyyy",
                                if (LocalLanguage.current == "bn") java.util.Locale("bn", "BD")
                                else java.util.Locale.getDefault()
                            ))
                        },
                        Modifier.weight(1f),
                        color = LocalNavy.current,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            when (calendarView) {
                                "week" -> selected = selected.plusWeeks(1)
                                "day" -> selected = selected.plusDays(1)
                                "year" -> selected = selected.plusYears(1)
                                else -> month = month.plusMonths(1)
                            }
                            if (calendarView == "week" || calendarView == "day" || calendarView == "year") {
                                month = java.time.YearMonth.from(selected)
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next month",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (calendarView != "year" && calendarView != "day") {
                    Row(Modifier.fillMaxWidth()) {
                        (if (LocalLanguage.current == "bn")
                            listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")
                        else listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat")
                        ).let { days ->
                            val startIndex = (weekStart + 6) % 7
                            days.drop(startIndex) + days.take(startIndex)
                        }.forEach {
                            Text(it, Modifier.weight(1f), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }

                val cells: List<LocalDate?> = when (calendarView) {
                    "week" -> weekDays
                    "day" -> listOf(selected)
                    "year" -> (1..12).map { month.atDay(1).withMonth(it) }
                    "agenda" -> emptyList()
                    else -> (0 until firstDayOffset).map<Int, LocalDate?> { null } +
                        (1..daysInMonth).map { month.atDay(it) }
                }

                if (calendarView != "agenda") {
                cells.chunked(when (calendarView) { "year" -> 3; "day" -> 1; else -> 7 }).forEach { week ->
                    Row(Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            Box(
                                Modifier.weight(1f)
                                    .aspectRatio(
                                        when (calendarView) {
                                            "day" -> 3.5f
                                            "week" -> 0.55f
                                            "month" -> 1.0f
                                            else -> 1.08f
                                        }
                                    )
                                    .padding(
                                        if (calendarView == "week") 3.dp
                                        else if (calendarView == "month") 2.dp
                                        else 1.dp
                                    )
                                    .shadow(
                                        elevation = if (calendarView == "week") 3.dp else 0.dp,
                                        shape = RoundedCornerShape(
                                            if (calendarView == "week") 14.dp else 10.dp
                                        )
                                    )
                                    .background(
                                        when {
                                            day == selected -> MaterialTheme.colorScheme.primary
                                            day != null && calendarHolidays.any {
                                                it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                                    it.date == day.toString()
                                            } -> MaterialTheme.colorScheme.errorContainer
                                            day == today -> MaterialTheme.colorScheme.tertiaryContainer
                                            day != null && isWeekendForCountry(day, holidayCountryCode) ->
                                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                                            calendarView == "week" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
                                            else -> Color.Transparent
                                        },
                                        RoundedCornerShape(
                                            if (calendarView == "week") 14.dp else 10.dp
                                        )
                                    )
                                                                        .combinedClickable(
                                        enabled = day != null,
                                        onClick = {
                                            if (day != null) {
                                                if (calendarView == "year") {
                                                    month = java.time.YearMonth.from(day)
                                                    selected = month.atDay(
                                                        selected.dayOfMonth.coerceAtMost(month.lengthOfMonth())
                                                    )
                                                    calendarView = "month"
                                                } else {
                                                    selected = day
                                                    month = java.time.YearMonth.from(day)
                                                    showSelectedDateSheet = true
                                                }
                                            }
                                        },
                                        onLongClick = {
                                            if (day != null && calendarView != "year") {
                                                selected = day
                                                month = java.time.YearMonth.from(day)
                                                onManageEvents()
                                            }
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day != null) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center) {
                                        if (calendarView == "week") {
                                            Text(
                                                day.dayOfWeek.getDisplayName(
                                                    java.time.format.TextStyle.SHORT,
                                                    if (LocalLanguage.current == "bn")
                                                        java.util.Locale("bn", "BD")
                                                    else java.util.Locale.getDefault()
                                                ),
                                                color = when {
                                                    day == selected -> MaterialTheme.colorScheme.onPrimary
                                                    calendarHolidays.any {
                                                        it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                                            it.date == day.toString()
                                                    } -> MaterialTheme.colorScheme.onErrorContainer
                                                    isWeekendForCountry(day, holidayCountryCode) ->
                                                        MaterialTheme.colorScheme.onSecondaryContainer
                                                    else -> LocalNavy.current
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Text(
                                            if (calendarView == "year") {
                                                day.month.getDisplayName(
                                                    java.time.format.TextStyle.SHORT,
                                                    if (LocalLanguage.current == "bn")
                                                        java.util.Locale("bn", "BD")
                                                    else java.util.Locale.getDefault()
                                                )
                                            } else day.dayOfMonth.toString(),
                                            color = when {
                                                day == selected -> MaterialTheme.colorScheme.onPrimary
                                                calendarHolidays.any {
                                                    it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                                        it.date == day.toString()
                                                } -> MaterialTheme.colorScheme.onErrorContainer
                                                isWeekendForCountry(day, holidayCountryCode) ->
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                else -> LocalNavy.current
                                            },
                                            fontSize = if (calendarView == "week") 17.sp else 13.sp,
                                            fontWeight = if (day == today) FontWeight.Bold else FontWeight.Normal
                                        )
                                        if (day == today && calendarView == "month") {
                                            Text(
                                                "TODAY",
                                                color = when {
                                                    day == selected -> MaterialTheme.colorScheme.onPrimary
                                                    calendarHolidays.any {
                                                        it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                                            it.date == day.toString()
                                                    } -> MaterialTheme.colorScheme.onErrorContainer
                                                    else -> MaterialTheme.colorScheme.onPrimaryContainer
                                                },
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        if (calendarView == "week") {
                                            val dayAgendaCount =
                                                (if (noteOn(day)) 1 else 0) +
                                                medicines.count { medicineActiveOn(it, day) } +
                                                trackers.count { it.endDate == day.toString() } +
                                                reminders.count { it.endDate == day.toString() } +
                                                calendarEvents.count {
                                                    it.startDate <= day.toString() &&
                                                        it.endDate >= day.toString()
                                                }
                                            if (dayAgendaCount > 0) {
                                                Text(
                                                    "$dayAgendaCount",
                                                    color = if (day == selected) MaterialTheme.colorScheme.onPrimary
                                                    else MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        if (calendarView == "day") {
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                selected.format(
                                                    DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
                                                ),
                                                color = if (day == selected) MaterialTheme.colorScheme.onPrimary
                                                    else LocalNavy.current,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                if (selectedEvents.none { !it.label.startsWith("Holiday:") })
                                                    tr("No agenda items", "কোনো কার্যতালিকা নেই")
                                                else
                                                    tr(
                                                        "${selectedEvents.count { !it.label.startsWith("Holiday:") }} agenda items",
                                                        "মোট ${selectedEvents.count { !it.label.startsWith("Holiday:") }}টি কার্যক্রম"
                                                    ),
                                                color = if (day == selected) MaterialTheme.colorScheme.onPrimary else LocalNavy.current,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (medicineOn(day)) Text("💊", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                            if (noteOn(day)) Text("📝", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                            if (validityOn(day)) Text("🛡️", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                            if (expiryOn(day)) Text("📦", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                            if (eventOn(day)) Text("📅", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                            if (calendarHolidays.any {
                                                it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                                                    it.date == day.toString()
                                            }) Text("🎉", fontSize = if (calendarView == "week") 11.sp else 9.sp)
                                        }
                                        if (calendarView == "week" && day == selected) {
                                            Spacer(Modifier.height(3.dp))
                                            Text(
                                                "✓",
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        repeat((when (calendarView) { "year" -> 3; "day" -> 1; else -> 7 }) - week.size) {
                            Spacer(Modifier.weight(1f))
                        }
                        }
                    }
                }

                                Text(
                    text = tr("CALENDAR GUIDE & ICONS", "ক্যালেন্ডার নির্দেশিকা"),
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                )
                val legendItems = listOf(
                    Triple(Icons.Default.Medication, Color(0xFF10B981), tr("Medicine", "ওষুধ")),
                    Triple(Icons.Default.EditNote, Color(0xFF3B82F6), tr("Notes", "নোট")),
                    Triple(Icons.Default.VerifiedUser, Color(0xFF0EA5E9), tr("Validity", "ভ্যালিডিটি")),
                    Triple(Icons.Default.Inventory2, Color(0xFFF59E0B), tr("Expiry", "মেয়াদ শেষ")),
                    Triple(Icons.Default.Event, Color(0xFF8B5CF6), tr("Event", "ইভেন্ট")),
                    Triple(Icons.Default.Celebration, Color(0xFFEF4444), tr("Public Holiday", "সরকারি ছুটি")),
                    Triple(Icons.Default.Weekend, Color(0xFF6366F1), tr("Weekly Holiday", "সাপ্তাহিক ছুটি"))
                )

                legendItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { (iconVec, tintCol, labelText) ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tintCol.copy(alpha = 0.12f))
                                    .border(1.dp, tintCol.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 7.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = iconVec,
                                    contentDescription = labelText,
                                    tint = tintCol,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = labelText,
                                    color = Color.White.copy(alpha = 0.88f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }

                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                Text(
                    tr("Selected: ", "নির্বাচিত: ") +
                        selected.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")),
                    color = LocalBlue.current,
                    fontWeight = FontWeight.Bold
                )
                if (selectedEvents.any { !it.label.startsWith("Holiday:") }) {
                    selectedEvents.filterNot { it.label.startsWith("Holiday:") }.forEach { event ->
                        Text(
                            text = "• ${event.label}",
                            modifier = Modifier.fillMaxWidth().clickable {
                                val destination = event.destination
                                if (destination != null) onOpenPage(destination)
                                else if (event.manageEvents) onManageEvents()
                            },
                            color = if (event.destination != null || event.manageEvents)
                                LocalBlue.current else LocalNavy.current,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Text(tr("No saved events on this date.", "এই তারিখে কোনো সংরক্ষিত ইভেন্ট নেই।"),
                        color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onManageEvents,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.EventNote, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("My Events", "আমার ইভেন্ট"), maxLines = 1)
                    }
                    Button(
                        onClick = { onAddEvent(selected) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Add event", "ইভেন্ট যোগ"), maxLines = 1)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        selected = today
                        month = java.time.YearMonth.from(today)
                    }) { Text(tr("Today", "আজ")) }
                    OutlinedButton(onClick = {
                        selected = selected.minusDays(1)
                        month = java.time.YearMonth.from(selected)
                    }) { Text(tr("Previous day", "আগের দিন")) }
                    OutlinedButton(onClick = {
                        selected = selected.plusDays(1)
                        month = java.time.YearMonth.from(selected)
                    }) { Text(tr("Next day", "পরের দিন")) }
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = LocalSurface.current), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Date difference", "তারিখের পার্থক্য"),
                    color = LocalNavy.current, fontWeight = FontWeight.Bold)
                TextButton(onClick = { pickCompare = true }) {
                    Text(tr("Choose comparison date: ", "তুলনার তারিখ বেছে নাও: ") +
                        compareDate.format(DateTimeFormatter.ISO_LOCAL_DATE))
                }
                val period = java.time.Period.between(
                    if (selected <= compareDate) selected else compareDate,
                    if (selected <= compareDate) compareDate else selected
                )
                Text(
                    if (LocalLanguage.current == "bn")
                        "${period.years} বছর, ${period.months} মাস, ${period.days} দিন"
                    else "${period.years} years, ${period.months} months, ${period.days} days",
                    color = LocalBlue.current, fontWeight = FontWeight.Bold
                )
                Text("${kotlin.math.abs(ChronoUnit.DAYS.between(selected, compareDate))} " +
                    tr("total days", "মোট দিন"), color = LocalNavy.current.copy(alpha = 0.68f))
            }
        }

    if (showSelectedDateSheet) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showSelectedDateSheet = false },
            containerColor = LocalSurface.current
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    selected.format(
                        DateTimeFormatter.ofPattern(
                            "EEEE, dd MMMM yyyy",
                            if (LocalLanguage.current == "bn")
                                java.util.Locale("bn", "BD")
                            else java.util.Locale.getDefault()
                        )
                    ),
                    color = LocalNavy.current,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                val selectedHolidays = calendarHolidays.filter {
                    it.countryCode.equals(holidayCountryCode, ignoreCase = true) &&
                        it.date == selected.toString()
                }

                selectedHolidays.forEach { holiday ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Celebration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        holiday.name,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        tr("PUBLIC HOLIDAY", "সরকারি ছুটি") +
                                            " • " + holiday.date,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (holiday.description.isNotBlank() &&
                                holiday.description != holiday.name
                            ) {
                                Text(
                                    holiday.description,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                if (isWeekendForCountry(selected, holidayCountryCode)) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🛌", fontSize = 15.sp)
                            Spacer(Modifier.width(9.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    tr("WEEKLY HOLIDAY", "সাপ্তাহিক ছুটি"),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    tr(
                                        "Regular weekly day off in this country.",
                                        "এই দেশের নিয়মিত সাপ্তাহিক ছুটির দিন।"
                                    ),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    tr("Your Agenda For This Day", "এই দিনের কার্যতালিকা"),
                    color = LocalNavy.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )

                if (selectedEvents.none { !it.label.startsWith("Holiday:") }) {
                    Text(
                        tr(
                            "Nothing scheduled for this day.",
                            "এই দিনে কোনো কার্যক্রম নেই।"
                        ),
                        color = LocalNavy.current.copy(alpha = 0.65f),
                        fontSize = 13.sp
                    )
                } else {
                    selectedEvents.filterNot { it.label.startsWith("Holiday:") }.forEach { event ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    when {
                                        event.destination != null ->
                                            onOpenPage(event.destination)
                                        event.manageEvents ->
                                            onManageEvents()
                                    }
                                    if (event.destination != null || event.manageEvents) {
                                        showSelectedDateSheet = false
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = LocalNavy.current.copy(alpha = 0.045f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    when {
                                        event.label.startsWith("Medicine:") ->
                                            Icons.Default.Medication
                                        event.label.startsWith("Note:") ->
                                            Icons.Default.Notes
                                        event.label.startsWith("Validity:") ->
                                            Icons.Default.Verified
                                        event.label.startsWith("Product:") ->
                                            Icons.Default.Inventory2
                                        event.label.startsWith("Event:") ->
                                            Icons.Default.Event
                                        else -> Icons.Default.EventNote
                                    },
                                    contentDescription = null,
                                    tint = LocalBlue.current
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        event.label,
                                        color = LocalNavy.current,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (event.description.isNotBlank()) {
                                        Text(
                                            event.description,
                                            color = LocalNavy.current.copy(alpha = 0.65f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                if (event.destination != null || event.manageEvents) {
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = LocalNavy.current.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    tr("Quick actions", "দ্রুত কাজ"),
                    color = LocalNavy.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onAddEvent(selected)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text(tr("Add Event", "ইভেন্ট"))
                    }
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onManageEvents()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.EventNote, contentDescription = null)
                        Spacer(Modifier.width(5.dp))
                        Text(tr("My Events", "আমার ইভেন্ট"))
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onOpenPage(Page.MEDICINE)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Medication, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Medicine Reminder", "ওষুধের রিমাইন্ডার"))
                    }
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onOpenPage(Page.NOTES)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Notes, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Add Note", "নোট যোগ করুন"))
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onOpenPage(Page.VALIDITY)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Validity Tracker", "মেয়াদ ট্র্যাকার"))
                    }
                    OutlinedButton(
                        onClick = {
                            showSelectedDateSheet = false
                            onOpenPage(Page.EXPIRY)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Inventory2, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Product Tracker", "পণ্য ট্র্যাকার"))
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (pickCompare) {
        val context = androidx.compose.ui.platform.LocalContext.current
        androidx.compose.runtime.LaunchedEffect(Unit) {
            android.app.DatePickerDialog(context, { _, y, m, d ->
                compareDate = LocalDate.of(y, m + 1, d)
                pickCompare = false
            }, compareDate.year, compareDate.monthValue - 1, compareDate.dayOfMonth).apply {
                setOnCancelListener { pickCompare = false }
                show()
            }
        }
    }
}

@Composable
private fun CalendarEventsScreen(
    events: List<CalendarEventEntity>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (CalendarEventEntity) -> Unit,
    onDelete: (CalendarEventEntity) -> Unit
) {
    val green = Color(0xFF176B4A)
    Column(
        Modifier.fillMaxSize().background(LocalSurface.current).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"), tint = green)
            }
            Column(Modifier.weight(1f)) {
                Text(tr("My Events", "আমার ইভেন্ট"), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = green)
                Text(tr("Make Every Moment Matter", "প্রতিটি মুহূর্ত হোক স্মরণীয়"), color = LocalNavy.current, fontSize = 12.sp)
                Text(tr("Plan every beautiful moment", "পরিকল্পনায় সাজুক প্রতিটি সুন্দর মুহূর্ত"), color = LocalNavy.current, fontSize = 11.sp)
            }
        }
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = green),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(tr("Add New Event", "নতুন ইভেন্ট যোগ করুন"))
        }
        if (events.isEmpty()) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LocalPale.current),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.EventAvailable, null, tint = green, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(tr("No events yet", "এখনো কোনো ইভেন্ট নেই"), color = LocalBlue.current, fontWeight = FontWeight.Bold)
                    Text(tr("Add your special moments here", "আপনার বিশেষ মুহূর্তগুলো এখানে যোগ করুন"), color = LocalNavy.current.copy(alpha = .72f))
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(events, key = { it.id }) { event ->
                    val eventColor = runCatching { Color(android.graphics.Color.parseColor(event.color)) }
                        .getOrDefault(green)
                    Card(
                        Modifier.fillMaxWidth().clickable { onEdit(event) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.width(5.dp).height(62.dp)
                                    .background(eventColor, RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(event.title, color = LocalNavy.current, fontWeight = FontWeight.Bold)
                                Text("${event.startDate}  ${event.startTime}", color = LocalBlue.current, fontSize = 12.sp)
                                if (event.location.isNotBlank()) {
                                    Text(event.location, color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp)
                                }
                                Text(
                                    "${tr(event.eventType, when (event.eventType) { "Personal" -> "ব্যক্তিগত"; "Work" -> "কাজ"; "Health" -> "স্বাস্থ্য"; "Birthday" -> "জন্মদিন"; else -> event.eventType })} • ${tr(event.priority.replaceFirstChar { it.uppercase() }, when (event.priority) { "low" -> "কম"; "high" -> "উচ্চ"; else -> "সাধারণ" })}",
                                    color = LocalNavy.current.copy(alpha = .65f), fontSize = 11.sp
                                )
                                if (event.isCompleted) Text(tr("Completed", "সম্পন্ন"), color = green, fontSize = 11.sp)
                            }
                            IconButton(onClick = { onEdit(event) }) {
                                Icon(Icons.Default.Edit, "Edit", tint = green)
                            }
                            IconButton(onClick = { onDelete(event) }) {
                                Icon(Icons.Default.DeleteOutline, "Delete", tint = Color(0xFFE05252))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarEventFormScreen(
    event: CalendarEventEntity?,
    onBack: () -> Unit,
    onSave: (CalendarEventEntity) -> Unit
) {
    val green = Color(0xFF176B4A)
    var title by remember(event) { mutableStateOf(event?.title ?: "") }
    var description by remember(event) { mutableStateOf(event?.description ?: "") }
    var location by remember(event) { mutableStateOf(event?.location ?: "") }
    var eventType by remember(event) { mutableStateOf(event?.eventType ?: "Personal") }
    var startDate by remember(event) { mutableStateOf(event?.startDate ?: LocalDate.now().toString()) }
    var endDate by remember(event) { mutableStateOf(event?.endDate ?: LocalDate.now().toString()) }
    var dateOrderError by remember(event) { mutableStateOf(false) }
    var startTime by remember(event) { mutableStateOf(event?.startTime ?: "09:00") }
    var endTime by remember(event) { mutableStateOf(event?.endTime ?: "10:00") }
    var priority by remember(event) { mutableStateOf(event?.priority ?: "normal") }
    var color by remember(event) { mutableStateOf(event?.color ?: "#2E9D62") }
    var allDay by remember(event) { mutableStateOf(event?.allDay ?: false) }
    var completed by remember(event) { mutableStateOf(event?.isCompleted ?: false) }

    Column(
        Modifier.fillMaxSize().background(LocalSurface.current).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"), tint = green)
            }
            Column {
                Text(if (event == null || event.id == 0L) tr("Create Your Event", "নতুন ইভেন্ট তৈরি করুন") else tr("Edit Your Event", "ইভেন্ট সম্পাদনা করুন"),
                    fontSize = 23.sp, fontWeight = FontWeight.Bold, color = green)
                Text(tr("Every Great Moment Starts with a Plan", "প্রতিটি সুন্দর মুহূর্তের শুরু হোক পরিকল্পনায়"), color = LocalNavy.current, fontSize = 11.sp)
                Text(tr("Plan each beautiful moment", "প্রতিটি সুন্দর মুহূর্তের শুরু হোক পরিকল্পনায়"), color = LocalNavy.current, fontSize = 10.sp)
            }
        }
        @Composable
        fun fieldLabel(label: String, value: String, update: (String) -> Unit, singleLine: Boolean = true) {
            OutlinedTextField(
                value = value, onValueChange = update, label = { Text(label) },
                modifier = Modifier.fillMaxWidth(), singleLine = singleLine,
                shape = RoundedCornerShape(14.dp)
            )
        }
        fieldLabel(tr("Event title", "ইভেন্টের নাম"), title, { title = it })
        Text(tr("Date & Time", "তারিখ ও সময়"), color = green, fontWeight = FontWeight.Bold)
        fieldLabel(tr("Start date (YYYY-MM-DD)", "শুরুর তারিখ (YYYY-MM-DD)"), startDate, { startDate = it })
        fieldLabel(tr("End date (YYYY-MM-DD)", "শেষের তারিখ (YYYY-MM-DD)"), endDate, {
            endDate = it
            dateOrderError = false
        })
        if (dateOrderError) {
            Text(
                tr(
                    "End date cannot be before start date.",
                    "শেষের তারিখ শুরুর তারিখের আগের হতে পারবে না।"
                ),
                color = Color(0xFFE05252),
                fontSize = 12.sp
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { fieldLabel(tr("Start time", "শুরুর সময়"), startTime, { startTime = it }) }
            Box(Modifier.weight(1f)) { fieldLabel(tr("End time", "শেষের সময়"), endTime, { endTime = it }) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("All day", "সারাদিন"), Modifier.weight(1f), color = LocalNavy.current)
            Switch(checked = allDay, onCheckedChange = { allDay = it })
        }
        fieldLabel(tr("Location", "স্থান"), location, { location = it })
        fieldLabel(tr("Description", "বিবরণ"), description, { description = it }, false)
        Text(tr("Category", "ধরন"), color = green, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Personal", "Work", "Health", "Birthday").forEach { item ->
                FilterChip(selected = eventType == item, onClick = { eventType = item }, label = { Text(tr(item, when (item) { "Personal" -> "ব্যক্তিগত"; "Work" -> "কাজ"; "Health" -> "স্বাস্থ্য"; else -> "জন্মদিন" })) })
            }
        }
        Text(tr("Priority", "গুরুত্ব"), color = green, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("low", "normal", "high").forEach { item ->
                FilterChip(selected = priority == item, onClick = { priority = item }, label = { Text(tr(item.replaceFirstChar { it.uppercase() }, when (item) { "low" -> "কম"; "high" -> "উচ্চ"; else -> "সাধারণ" })) })
            }
        }
        Text(tr("Event color", "ইভেন্টের রং"), color = green, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            listOf("#2E9D62", "#2196F3", "#9C27B0", "#E05252", "#F0A52B").forEach { shade ->
                Box(
                    Modifier.size(34.dp).background(Color(android.graphics.Color.parseColor(shade)), CircleShape)
                        .border(if (color == shade) 3.dp else 0.dp, green, CircleShape)
                        .clickable { color = shade }
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Completed", "সম্পন্ন"), Modifier.weight(1f), color = LocalNavy.current)
            Switch(checked = completed, onCheckedChange = { completed = it })
        }
        Button(
            onClick = {
                val parsedDates = runCatching {
                    LocalDate.parse(startDate) to LocalDate.parse(endDate)
                }.getOrNull()
                dateOrderError = parsedDates != null &&
                    parsedDates.second.isBefore(parsedDates.first)

                if (title.isNotBlank() && parsedDates != null && !dateOrderError) {
                    onSave(
                        CalendarEventEntity(
                            id = event?.id ?: 0L,
                            title = title.trim(),
                            description = description.trim(),
                            location = location.trim(),
                            eventType = eventType,
                            startDate = startDate,
                            endDate = endDate,
                            startTime = if (allDay) "" else startTime,
                            endTime = if (allDay) "" else endTime,
                            allDay = allDay,
                            color = color,
                            priority = priority,
                            isCompleted = completed,
                            createdAt = event?.createdAt ?: System.currentTimeMillis(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = green),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text(tr("Save Event", "ইভেন্ট সংরক্ষণ করুন"))
        }
    }
}

@Composable
private fun NotesScreen(
    notes: List<NoteEntity>,
    categories: List<NoteCategoryEntity>,
    formVisible: MutableState<Boolean>,
    initialSelectedId: Long? = null,
    onSave: (String, String, String, Boolean, Long?, List<Long>) -> Unit,
    onUpdate: (NoteEntity, String, String, String, Boolean, Long?, List<Long>) -> Unit,
    onDelete: (NoteEntity) -> Unit,
    onCreateCategory: (String) -> Unit,
    onRenameCategory: (NoteCategoryEntity, String) -> Unit,
    onDeleteCategory: (NoteCategoryEntity) -> Unit,
    onHome: () -> Unit,
    onMenu: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dark = LocalSurface.current != Color.White
    val green = Color(0xFF087A45)
    val mint = if (dark) Color(0xFF244638) else Color(0xFFDDF4E8)
    val cardColor = if (dark) Color(0xFF1B2922) else Color.White

    val defaults = listOf("Personal", "Work", "Ideas", "Journal")
    val allCategories = defaults + categories.map { it.name }.filter { it !in defaults }

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Personal") }
    var pinned by remember { mutableStateOf(false) }
    var alarmEnabled by remember { mutableStateOf(false) }
    var alarmAt by remember { mutableStateOf(System.currentTimeMillis() + 3600000L) }
    var extraAlarms by remember { mutableStateOf(emptyList<Long>()) }

    var editing by remember { mutableStateOf<NoteEntity?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editBody by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("Personal") }
    var editPinned by remember { mutableStateOf(false) }
    var editAlarmEnabled by remember { mutableStateOf(false) }
    var editAlarmAt by remember { mutableStateOf(System.currentTimeMillis() + 3600000L) }
    var editExtraAlarms by remember { mutableStateOf(emptyList<Long>()) }
    var pendingDelete by remember { mutableStateOf<NoteEntity?>(null) }

    var categoryDialog by remember { mutableStateOf(false) }
    var categoryName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<NoteCategoryEntity?>(null) }
    var deleteCategoryTarget by remember { mutableStateOf<NoteCategoryEntity?>(null) }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val filtered = remember(notes, search, selectedCategory) {
        notes.filter {
            (selectedCategory == "All" || it.category == selectedCategory) &&
            (search.isBlank() || it.title.contains(search, true) || it.body.contains(search, true))
        }.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
    }

    LaunchedEffect(initialSelectedId, filtered) {
        val index = filtered.indexOfFirst { it.id == initialSelectedId }
        if (index >= 0) listState.animateScrollToItem(index)
    }

    fun chooseAlarm(setValue: (Long) -> Unit, initial: Long) {
        val c = java.util.Calendar.getInstance().apply { timeInMillis = initial }
        android.app.DatePickerDialog(context, { _, y, m, d ->
            android.app.TimePickerDialog(context, { _, h, min ->
                val value = java.util.Calendar.getInstance().apply {
                    set(y, m, d, h, min, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }.timeInMillis
                setValue(value)
            }, c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE), false).show()
        }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show()
    }

    fun alarmLabel(value: Long) = java.text.SimpleDateFormat(
        "dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()
    ).format(java.util.Date(value))

    @Composable
    fun categoryLabel(value: String): String = when (value) {
        "All" -> tr("All", "সব")
        "Personal" -> tr("Personal", "ব্যক্তিগত")
        "Work" -> tr("Work", "কাজ")
        "Ideas" -> tr("Ideas", "আইডিয়া")
        "Journal" -> tr("Journal", "ডায়েরি")
        else -> value
    }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!formVisible.value) {
            DateMateFeatureHeader(
                title = tr("Notes", "নোটস"),
                slogan = tr("Your thoughts, beautifully organized", "তোমার ভাবনা, সুন্দরভাবে সাজানো"),
                onHome = onHome,
                onSettings = onMenu
            )
        }

        if (formVisible.value) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            formVisible.value = false
                            title = ""
                            body = ""
                            alarmEnabled = false
                            extraAlarms = emptyList()
                        }) { Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"), tint = LocalNavy.current) }
                        Text(
                            tr("Create Note", "নতুন নোট"),
                            Modifier.weight(1f),
                            color = LocalNavy.current,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedTextField(
                        title, { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Title (required)", "শিরোনাম (আবশ্যক)")) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        body, { body = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("Write your note", "নোটের বিস্তারিত লিখো")) },
                        minLines = 4
                    )
                    Text(tr("Choose category", "বিভাগ বেছে নাও"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        allCategories.forEach { item ->
                            FilterChip(
                                selected = category == item,
                                onClick = { category = item },
                                label = { Text(categoryLabel(item)) }
                            )
                        }
                        AssistChip(
                            onClick = { categoryName = ""; categoryDialog = true },
                            label = { Text("+ ${tr("New", "নতুন")}") }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Pin this note", "নোটটি পিন করো"), Modifier.weight(1f), color = LocalNavy.current)
                        Switch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                    Divider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Reminder (optional)", "রিমাইন্ডার (ঐচ্ছিক)"), Modifier.weight(1f), color = LocalNavy.current)
                        Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                    }
                    if (alarmEnabled) {
                        TextButton(onClick = { chooseAlarm({ alarmAt = it }, alarmAt) }) {
                            Text(tr("Choose date & time: ", "তারিখ ও সময়: ") + alarmLabel(alarmAt))
                        }
                    }
                        TextButton(onClick = {
                            chooseAlarm({
                                if (it > System.currentTimeMillis()) extraAlarms = (extraAlarms + it).distinct().sorted()
                            }, System.currentTimeMillis() + 86400000L)
                        }) { Text(tr("+ Add another reminder", "+ আরেকটি রিমাইন্ডার")) }
                        extraAlarms.forEach { at ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(alarmLabel(at), Modifier.weight(1f), color = LocalBlue.current, fontSize = 12.sp)
                                TextButton(onClick = { extraAlarms = extraAlarms - at }) { Text(tr("Remove", "বাদ")) }
                            }
                        }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    title.trim(), body.trim(), category, pinned,
                                    if (alarmEnabled && alarmAt > System.currentTimeMillis()) alarmAt else null,
                                    extraAlarms
                                )
                                title = ""
                                body = ""
                                category = "Personal"
                                pinned = false
                                alarmEnabled = false
                                extraAlarms = emptyList()
                                formVisible.value = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = title.isNotBlank()
                    ) { Text(tr("Save Note", "নোট সংরক্ষণ")) }
                    TextButton(
                        onClick = { formVisible.value = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) { Text(tr("Cancel", "বাতিল")) }
                }
            }
        } else {
            OutlinedTextField(
                search, { search = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(tr("Search notes", "নোট খুঁজুন")) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (search.isNotEmpty()) IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Close, contentDescription = tr("Clear", "মুছুন"))
                    }
                }
            )

            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                (listOf("All") + allCategories).forEach { item ->
                    FilterChip(
                        selected = selectedCategory == item,
                        onClick = { selectedCategory = item },
                        label = { Text(categoryLabel(item)) }
                    )
                }
                IconButton(onClick = { categoryDialog = true }) {
                    Icon(Icons.Default.Settings, contentDescription = tr("Manage categories", "বিভাগ সাজান"), tint = green)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(tr("Recent Notes", "সাম্প্রতিক নোট"), Modifier.weight(1f), color = LocalNavy.current, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("${filtered.size} ${tr("notes", "টি নোট")}", color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 11.sp)
            }

            if (filtered.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.StickyNote2, null, tint = green, modifier = Modifier.size(58.dp))
                    Text(
                        if (search.isNotBlank()) tr("No matching notes", "মিল পাওয়া যায়নি")
                        else tr("No notes yet", "এখনো কোনো নোট নেই"),
                        color = LocalNavy.current,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(tr("Tap + to create your first note", "প্রথম নোট তৈরি করতে + চাপুন"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 18.dp)
                ) {
                    items(filtered, key = { it.id }) { note ->
                        Card(
                            modifier = Modifier.fillMaxWidth().then(
                                if (note.id == initialSelectedId) Modifier.border(2.dp, green, RoundedCornerShape(17.dp)) else Modifier
                            ),
                            shape = RoundedCornerShape(17.dp),
                            colors = CardDefaults.cardColors(containerColor = cardColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(13.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        note.title.ifBlank { tr("Untitled note", "শিরোনামহীন নোট") },
                                        Modifier.weight(1f),
                                        color = LocalNavy.current,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    if (note.isPinned) Icon(Icons.Default.PushPin, null, tint = green, modifier = Modifier.size(17.dp))
                                }
                                if (note.body.isNotBlank()) {
                                    Text(
                                        note.body,
                                        color = LocalNavy.current.copy(alpha = 0.78f),
                                        fontSize = 13.sp,
                                        maxLines = 3
                                    )
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(color = mint, shape = RoundedCornerShape(20.dp)) {
                                        Text(
                                            categoryLabel(note.category),
                                            Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                            color = green,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(java.util.Date(note.updatedAt)),
                                        color = LocalNavy.current.copy(alpha = 0.68f),
                                        fontSize = 10.sp
                                    )
                                    IconButton(onClick = {
                                        editing = note
                                        editTitle = note.title
                                        editBody = note.body
                                        editCategory = note.category
                                        editPinned = note.isPinned
                                        editAlarmEnabled = note.alarmAtMillis != null
                                        editAlarmAt = note.alarmAtMillis ?: System.currentTimeMillis() + 3600000L
                                        editExtraAlarms = decodeAlarmTimes(note.extraAlarmTimes)
                                    }) {
                                        Icon(Icons.Default.Edit, tr("Edit", "সম্পাদনা"), tint = green)
                                    }
                                    IconButton(onClick = { pendingDelete = note }) {
                                        Icon(Icons.Default.Delete, tr("Delete", "মুছুন"), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                note.alarmAtMillis?.let { at ->
                                    Text(
                                        tr("Reminder: ", "রিমাইন্ডার: ") + alarmLabel(at),
                                        color = if (at > System.currentTimeMillis()) green else LocalNavy.current.copy(alpha = 0.68f),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { note ->
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr("Edit Note", "নোট সম্পাদনা")) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    OutlinedTextField(editTitle, { editTitle = it }, label = { Text(tr("Title (required)", "শিরোনাম (আবশ্যক)")) }, singleLine = true)
                    OutlinedTextField(editBody, { editBody = it }, label = { Text(tr("Note body", "নোটের বিস্তারিত")) }, minLines = 3)
                    Text(tr("Category", "বিভাগ"))
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        allCategories.forEach { item ->
                            FilterChip(selected = editCategory == item, onClick = { editCategory = item }, label = { Text(categoryLabel(item)) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Pin note", "পিন করো"), Modifier.weight(1f))
                        Switch(editPinned, { editPinned = it })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(tr("Reminder", "রিমাইন্ডার"), Modifier.weight(1f))
                        Switch(editAlarmEnabled, { editAlarmEnabled = it })
                    }
                    if (editAlarmEnabled) TextButton(onClick = { chooseAlarm({ editAlarmAt = it }, editAlarmAt) }) {
                        Text(alarmLabel(editAlarmAt))
                    }
                    TextButton(onClick = {
                        chooseAlarm({ if (it > System.currentTimeMillis()) editExtraAlarms = (editExtraAlarms + it).distinct().sorted() }, System.currentTimeMillis() + 86400000L)
                    }) { Text(tr("+ Add another reminder", "+ আরেকটি রিমাইন্ডার")) }
                    editExtraAlarms.forEach { at ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(alarmLabel(at), Modifier.weight(1f), fontSize = 11.sp)
                            TextButton(onClick = { editExtraAlarms = editExtraAlarms - at }) { Text(tr("Remove", "বাদ")) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editTitle.isNotBlank(),
                    onClick = {
                        onUpdate(
                            note, editTitle.trim(), editBody.trim(), editCategory, editPinned,
                            if (editAlarmEnabled && editAlarmAt > System.currentTimeMillis()) editAlarmAt else null,
                            editExtraAlarms
                        )
                        editing = null
                    }
                ) { Text(tr("Save", "সংরক্ষণ")) }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }

    pendingDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(tr("Delete note?", "নোট মুছে ফেলবেন?")) },
            text = { Text(tr("This note and its reminders will be deleted.", "এই নোট ও রিমাইন্ডার মুছে যাবে।")) },
            confirmButton = {
                TextButton(onClick = { onDelete(note); pendingDelete = null }) {
                    Text(tr("Delete", "মুছুন"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }

    if (categoryDialog) {
        AlertDialog(
            onDismissRequest = { categoryDialog = false; categoryName = "" },
            title = { Text(tr("Manage categories", "বিভাগ পরিচালনা")) },
            text = {
                Column(
                    Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        categoryName,
                        { categoryName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(tr("New category name", "নতুন বিভাগের নাম")) },
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            val name = categoryName.trim()
                            if (name.isNotEmpty() && name !in allCategories) onCreateCategory(name)
                            categoryName = ""
                        },
                        enabled = categoryName.isNotBlank() && categoryName.trim() !in allCategories,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(tr("Add category", "বিভাগ যোগ করুন")) }
                    Divider()
                    categories.forEach { item ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.name, Modifier.weight(1f), color = LocalNavy.current)
                            IconButton(onClick = { renameTarget = item; categoryName = item.name }) {
                                Icon(Icons.Default.Edit, tr("Rename", "নাম বদলান"), tint = green)
                            }
                            IconButton(onClick = { deleteCategoryTarget = item }) {
                                Icon(Icons.Default.Delete, tr("Delete", "মুছুন"), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    if (categories.isEmpty()) Text(tr("Your custom categories will appear here.", "নিজের তৈরি বিভাগ এখানে দেখা যাবে।"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }
            },
            confirmButton = { TextButton(onClick = { categoryDialog = false }) { Text(tr("Done", "সম্পন্ন")) } }
        )
    }

    renameTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { renameTarget = null; categoryName = "" },
            title = { Text(tr("Rename category", "বিভাগের নাম বদলান")) },
            text = {
                OutlinedTextField(categoryName, { categoryName = it }, label = { Text(tr("Category name", "বিভাগের নাম")) }, singleLine = true)
            },
            confirmButton = {
                TextButton(
                    enabled = categoryName.isNotBlank() && categoryName.trim() !in defaults && categoryName.trim() !in categories.map { it.name },
                    onClick = {
                        val newName = categoryName.trim()
                        if (newName.isNotEmpty()) {
                            onRenameCategory(item, newName)
                            if (selectedCategory == item.name) selectedCategory = newName
                            if (category == item.name) category = newName
                            if (editCategory == item.name) editCategory = newName
                        }
                        renameTarget = null
                        categoryName = ""
                    }
                ) { Text(tr("Save", "সংরক্ষণ")) }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null; categoryName = "" }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }

    deleteCategoryTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteCategoryTarget = null },
            title = { Text(tr("Delete category?", "বিভাগ মুছবেন?")) },
            text = { Text(tr("Notes in this category will be moved to Personal. They will not be deleted.", "এই বিভাগের নোট Personal-এ যাবে। নোট মুছে যাবে না।")) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCategory(item)
                    if (selectedCategory == item.name) selectedCategory = "All"
                    if (category == item.name) category = "Personal"
                    deleteCategoryTarget = null
                }) { Text(tr("Delete", "মুছুন"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteCategoryTarget = null }) { Text(tr("Cancel", "বাতিল")) } }
        )
    }
}


private data class RecordUiItem(
    val id: Long, val name: String, val endDate: String, val note: String,
    val alarmAtMillis: Long?, val extraAlarmTimes: String = "",
    val documentType: String = "Other", val productCategory: String = "Others",
    val quantity: String = "1", val photoPath: String = "",
    val startDate: String = "", val subscriptionType: String = "",
    val notificationOffsets: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Composable
private fun RecordScreen(
    title: String,
    formVisible: MutableState<Boolean>,
    hint: String,
    fieldLabel: String,
    records: List<RecordUiItem>,
    isProductTracker: Boolean = false,
    initialSelectedId: Long? = null,
    onSave: (String, String, String, Long?, List<Long>, String, String, String, String, String, String, String) -> Unit,
    onUpdate: (RecordUiItem, String, String, String, Long?, List<Long>, String, String, String, String, String, String, String) -> Unit,
    onDelete: (Long) -> Unit,
    onHome: () -> Unit,
    onMenu: () -> Unit,
    onAddFabVisibilityChanged: (Boolean) -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    // Resolve localized strings during composition; callbacks must not invoke composable tr().
    val photoTooLargeMessage = tr("Photo must be smaller than 10 MB.", "ছবির আকার ১০ এমবির কম হতে হবে।")
    val photoLoadErrorMessage = tr("Could not load the selected photo.", "ছবিটি লোড করা যায়নি।")
    var name by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var durationDays by remember { mutableStateOf(30) }
    var customEndDate by remember { mutableStateOf(false) }
    var durationMenuExpanded by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf(LocalDate.now().plusDays(30).toString()) }
    var note by remember { mutableStateOf("") }
    var noteEnabled by remember { mutableStateOf(false) }
    var alarmEnabled by remember { mutableStateOf(true) }
    var alarmAt by remember { mutableStateOf(LocalDate.now().plusDays(30).atTime(9, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()) }
    var extraAlarms by remember { mutableStateOf(emptyList<Long>()) }
    var editing by remember { mutableStateOf<RecordUiItem?>(null) }
    var selectedRecordId by remember { mutableStateOf<Long?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedDocumentCategory by remember { mutableStateOf("All") }
    var categoryFilterMenuExpanded by remember { mutableStateOf(false) }
    var statusFilterMenuExpanded by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("Other") }
    var subscriptionType by remember { mutableStateOf("") }
    var subscriptionMenuExpanded by remember { mutableStateOf(false) }
    var notificationOffsets by remember { mutableStateOf("") }
    var customDurationEditable by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Others") }
    var selectedSubcategory by remember { mutableStateOf("") }
    var customProductCategory by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf("") }
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var subtypeMenuExpanded by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) runCatching {
            val directory = java.io.File(context.filesDir, "product_photos").apply { mkdirs() }
            val target = java.io.File(directory, "product_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
            if (target.isFile && target.length() in 1L..(10L * 1024L * 1024L)) photoPath = target.absolutePath
            else { target.delete(); error = photoTooLargeMessage }
        }.onFailure { error = photoLoadErrorMessage }
    }
    val recordListState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(initialSelectedId, records) {
        if (initialSelectedId != null) {
            selectedRecordId = initialSelectedId
        }
    }
    LaunchedEffect(formVisible.value, selectedRecordId) {
        onAddFabVisibilityChanged(!formVisible.value && selectedRecordId == null)
    }

    fun chooseAlarm() {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = alarmAt }
        android.app.DatePickerDialog(context, { _, y, m, d ->
            android.app.TimePickerDialog(context, { _, h, min ->
                alarmAt = java.util.Calendar.getInstance().apply {
                    set(y, m, d, h, min, 0); set(java.util.Calendar.MILLISECOND, 0)
                }.timeInMillis
            }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), false).show()
        }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show()
    }
    fun chooseExtraAlarm() {
        if (extraAlarms.size >= 2) return
        val initial = System.currentTimeMillis() + 24 * 60 * 60 * 1000L
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = initial }
        android.app.DatePickerDialog(context, { _, y, m, d ->
            android.app.TimePickerDialog(context, { _, h, min ->
                val chosen = java.util.Calendar.getInstance().apply { set(y, m, d, h, min, 0); set(java.util.Calendar.MILLISECOND, 0) }.timeInMillis
                if (chosen > System.currentTimeMillis()) extraAlarms = (extraAlarms + chosen).distinct().sorted()
            }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), false).show()
        }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show()
    }
    val reminderBeforeStartMessage = tr(
        "Reminder date cannot be before Valid From.",
        "রিমাইন্ডারের তারিখ Valid From-এর আগে হতে পারবে না।"
    )
    fun chooseOffsetAlarm(offset: Int) {
        val targetDate = runCatching { LocalDate.parse(date).minusDays(offset.toLong()) }.getOrDefault(LocalDate.now())
        val start = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())
        if (targetDate.isBefore(start)) {
            error = reminderBeforeStartMessage
            return
        }
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = alarmAt }
        android.app.TimePickerDialog(context, { _, h, min ->
            alarmAt = targetDate.atTime(h, min).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
            notificationOffsets = offset.toString()
            error = ""
        }, cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE), false).show()
    }
    fun formatAlarm(value: Long): String = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(value))
    fun clearForm() {
        editing = null; name = ""; note = ""; noteEnabled = false; startDate = LocalDate.now().toString(); durationDays = 30; customEndDate = false; customDurationEditable = false; date = LocalDate.now().plusDays(30).toString()
        alarmEnabled = true; alarmAt = LocalDate.now().plusDays(30).atTime(9, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli(); extraAlarms = emptyList(); selectedType = "Other"; subscriptionType = ""; subscriptionMenuExpanded = false; notificationOffsets = ""; customDurationEditable = false; selectedCategory = "Others"; selectedSubcategory = ""; customProductCategory = ""; quantity = ""; photoPath = ""; formVisible.value = false
    }

    fun pickDate(initial: LocalDate, onPicked: (LocalDate) -> Unit) {
        android.app.DatePickerDialog(context, { _, y, m, d -> onPicked(LocalDate.of(y, m + 1, d)) }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
    }

    fun openEdit(record: RecordUiItem) {
        selectedRecordId = null
        editing = record
        formVisible.value = true
        name = record.name
        date = record.endDate
        startDate = if (isProductTracker) {
            runCatching { java.time.Instant.ofEpochMilli(record.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toString() }.getOrDefault(LocalDate.now().toString())
        } else record.startDate.ifBlank { runCatching { LocalDate.parse(record.endDate).minusDays(30).toString() }.getOrDefault(record.endDate) }
        durationDays = runCatching { ChronoUnit.DAYS.between(LocalDate.parse(startDate), LocalDate.parse(record.endDate)).toInt().coerceAtLeast(0) }.getOrDefault(30)
        customEndDate = true
        customDurationEditable = false
        note = record.note
        noteEnabled = record.note.isNotBlank()
        alarmEnabled = record.alarmAtMillis != null
        alarmAt = record.alarmAtMillis ?: System.currentTimeMillis()
        extraAlarms = decodeAlarmTimes(record.extraAlarmTimes)
        selectedType = record.documentType; subscriptionType = record.subscriptionType; notificationOffsets = record.notificationOffsets.ifBlank { if (record.alarmAtMillis != null) "Custom" else "" }
        val productCategoryParts = record.productCategory.split("|", limit = 2)
        selectedCategory = productCategoryParts.firstOrNull().orEmpty().ifBlank { "Others" }
        selectedSubcategory = productCategoryParts.getOrNull(1).orEmpty()
        customProductCategory = if (selectedCategory == "Others") selectedSubcategory else ""
        quantity = record.quantity; photoPath = record.photoPath
        error = ""
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (formVisible.value) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { clearForm(); error = "" },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Back", "ফিরে যান"))
                }
                Text(
                    if (isProductTracker) tr("Product Tracker", "পণ্য ট্র্যাকার") else "LifeVault – Documents & Subscriptions",
                    color = LocalNavy.current,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
        } else if (selectedRecordId == null) {
            DateMateFeatureHeader(
                title = title,
                slogan = hint,
                onHome = onHome,
                onSettings = onMenu
            )
        }
        if (formVisible.value) {
        Column(Modifier.weight(1f).verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), label = {
                Text(if (isProductTracker) tr("Name", "নাম") else when (selectedType) {
                    "Passport" -> tr("Passport number / title", "পাসপোর্ট নম্বর / নাম")
                    "License" -> tr("License number / title", "লাইসেন্স নম্বর / নাম")
                    "Certificate" -> tr("Certificate name / number", "সনদের নাম / নম্বর")
                    "Insurance" -> tr("Insurance policy / number", "বীমা পলিসি / নম্বর")
                    "Subscription" -> tr("Subscription name", "সাবস্ক্রিপশনের নাম")
                    else -> tr("Custom name", "নিজের মতো নাম")
                })
            }, singleLine = true)
        if (isProductTracker) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Category, contentDescription = null, tint = LocalBlue.current, modifier = Modifier.size(18.dp))
                Text(tr("Product category", "পণ্যের ধরন"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                Box(Modifier.weight(1f)) {
                    OutlinedButton(onClick = { typeMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)) {
                        Text(when (selectedCategory) { "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); else -> tr("Other", "অন্যান্য") }, maxLines = 1)
                        Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                        listOf("Food", "Medicine", "Cosmetics", "Others").forEach { category ->
                            DropdownMenuItem(text = { Text(when (category) { "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); else -> tr("Other", "অন্যান্য") }) }, onClick = {
                                selectedCategory = category
                                selectedSubcategory = when (category) { "Food" -> "Solid"; "Medicine" -> "Tablet"; "Cosmetics" -> "Skincare"; else -> "" }
                                typeMenuExpanded = false
                            })
                        }
                    }
                }
                if (selectedCategory == "Others") {
                    OutlinedTextField(value = customProductCategory, onValueChange = { customProductCategory = it }, modifier = Modifier.weight(1f), label = { Text(tr("Your category", "নিজের ক্যাটাগরি")) }, singleLine = true)
                } else {
                    val subcategories = when (selectedCategory) {
                        "Food" -> listOf("Solid", "Liquid")
                        "Medicine" -> listOf("Tablet", "Syrup")
                        else -> listOf("Skincare", "Makeup", "Haircare", "Fragrance", "Body Care")
                    }
                    Box(Modifier.weight(1f)) {
                        OutlinedButton(onClick = { subtypeMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)) {
                            Text(selectedSubcategory.ifBlank { subcategories.first() }, maxLines = 1)
                            Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = subtypeMenuExpanded, onDismissRequest = { subtypeMenuExpanded = false }) {
                            subcategories.forEach { subtype -> DropdownMenuItem(text = { Text(subtype) }, onClick = { selectedSubcategory = subtype; subtypeMenuExpanded = false }) }
                        }
                    }
                }
            }
            OutlinedTextField(quantity, { quantity = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Quantity (optional)", "পরিমাণ (ঐচ্ছিক)")) }, singleLine = true)
            OutlinedButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null); Spacer(Modifier.width(8.dp)); Text(if (photoPath.isBlank()) tr("Add product photo (optional)", "পণ্যের ছবি যোগ করুন (ঐচ্ছিক)") else tr("Change product photo", "পণ্যের ছবি বদলান"))
            }
            if (photoPath.isNotBlank()) {
                val bitmap = remember(photoPath) { android.graphics.BitmapFactory.decodeFile(photoPath) }
                if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = tr("Product photo", "পণ্যের ছবি"), modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp).clip(RoundedCornerShape(14.dp)))
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.weight(0.8f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, contentDescription = null, tint = LocalBlue.current, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Document type", "ডকুমেন্টের ধরন"), color = LocalNavy.current, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                }
                Box(Modifier.weight(1.2f)) {
                OutlinedButton(onClick = { typeMenuExpanded = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
                    Text(when (selectedType) { "Passport" -> tr("Passport", "পাসপোর্ট"); "License" -> tr("License", "লাইসেন্স"); "Certificate" -> tr("Certificate", "সনদপত্র"); "Insurance" -> tr("Insurance", "বীমা"); "Subscription" -> tr("Subscription", "সাবস্ক্রিপশন"); else -> tr("Other", "অন্যান্য") }, maxLines = 1); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(expanded = typeMenuExpanded, onDismissRequest = { typeMenuExpanded = false }) {
                    listOf("Passport", "License", "Certificate", "Insurance", "Subscription", "Other").forEach { type ->
                        DropdownMenuItem(text = { Text(when (type) { "Passport" -> tr("Passport", "পাসপোর্ট"); "License" -> tr("License", "লাইসেন্স"); "Certificate" -> tr("Certificate", "সনদপত্র"); "Insurance" -> tr("Insurance", "বীমা"); "Subscription" -> tr("Subscription", "সাবস্ক্রিপশন"); else -> tr("Other", "অন্যান্য") }) }, onClick = { selectedType = type; typeMenuExpanded = false })
                    }
                }
                }
            }
        }
        if (isProductTracker) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = LocalPale.current), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("PRODUCT LIFECYCLE", "পণ্যের মেয়াদ"), color = LocalNavy.current, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(tr("Tracking from", "শুরু"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 11.sp)
                            OutlinedButton(onClick = {
                                pickDate(runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())) { picked ->
                                    startDate = picked.toString()
                                    durationDays = ChronoUnit.DAYS.between(picked, runCatching { LocalDate.parse(date) }.getOrDefault(picked)).toInt().coerceAtLeast(0)
                                }
                            }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 5.dp)) {
                                Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = LocalBlue.current, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp)); Text(startDate, color = LocalNavy.current, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(tr("Expires on", "মেয়াদ শেষ"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 11.sp)
                            OutlinedButton(onClick = { pickDate(runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now().plusDays(30))) {
                                date = it.toString()
                                durationDays = runCatching { ChronoUnit.DAYS.between(LocalDate.parse(startDate), it).toInt().coerceAtLeast(0) }.getOrDefault(0)
                                customEndDate = true
                                customDurationEditable = false
                            } }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp)) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(date, fontSize = 10.sp, maxLines = 1)
                            }
                        }
                    }
                    Divider(color = LocalNavy.current.copy(alpha = 0.12f))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.weight(1.15f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            listOf(1, 3, 5, 7).forEach { days ->
                                FilterChip(selected = !customDurationEditable && !customEndDate && durationDays == days, onClick = {
                                    durationDays = days; customEndDate = false; customDurationEditable = false
                                    date = runCatching { LocalDate.parse(startDate).plusDays(days.toLong()).toString() }.getOrDefault(date)
                                }, label = { Text("${days}d", fontSize = 10.sp) })
                            }
                            FilterChip(selected = customDurationEditable, onClick = { customEndDate = false; customDurationEditable = true }, label = { Text(tr("Custom", "নিজস্ব"), fontSize = 10.sp) })
                        }
                        Column(Modifier.weight(0.85f)) {
                            Text(tr("Duration", "মেয়াদ"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 10.sp)
                            if (customDurationEditable) {
                                OutlinedTextField(value = durationDays.toString(), onValueChange = { raw ->
                                    raw.toIntOrNull()?.takeIf { it >= 0 }?.let { days -> durationDays = days; date = runCatching { LocalDate.parse(startDate).plusDays(days.toLong()).toString() }.getOrDefault(date) }
                                }, modifier = Modifier.fillMaxWidth(), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp))
                            } else {
                                Text("${durationDays} ${tr("days", "দিন")}", color = LocalNavy.current, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            if (selectedType == "Subscription") {
                Text(tr("Subscription type", "সাবস্ক্রিপশনের ধরন"), color = LocalNavy.current, fontWeight = FontWeight.Medium)
                Box {
                    OutlinedButton(onClick = { subscriptionMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(when (subscriptionType) {
                            "Internet Packs" -> tr("Internet Packs", "ইন্টারনেট প্যাক")
                            "Minutes Pack" -> tr("Minutes Pack", "মিনিট প্যাক")
                            "Streaming Subscription" -> tr("Streaming Subscription", "স্ট্রিমিং সাবস্ক্রিপশন")
                            else -> tr("Choose subscription type", "সাবস্ক্রিপশনের ধরন বেছে নিন")
                        })
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(expanded = subscriptionMenuExpanded, onDismissRequest = { subscriptionMenuExpanded = false }) {
                        listOf("Internet Packs", "Minutes Pack", "Streaming Subscription").forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = { subscriptionType = item; subscriptionMenuExpanded = false })
                        }
                    }
                }
            }

            Text(tr("Validity dates", "মেয়াদের তারিখ"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Valid From", "শুরুর তারিখ"), color = LocalNavy.current, fontSize = 12.sp)
                    OutlinedButton(onClick = {
                        pickDate(runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())) {
                            startDate = it.toString()
                            if (!customEndDate) date = it.plusDays(durationDays.toLong()).toString()
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Text(startDate, fontSize = 11.sp)
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(tr("Valid Until", "শেষ তারিখ"), color = LocalNavy.current, fontSize = 12.sp)
                    OutlinedButton(onClick = {
                        pickDate(runCatching { LocalDate.parse(date) }.getOrDefault(LocalDate.now().plusDays(30))) {
                            date = it.toString()
                            durationDays = runCatching { ChronoUnit.DAYS.between(LocalDate.parse(startDate), it).toInt().coerceAtLeast(0) }.getOrDefault(0)
                            customEndDate = true
                            customDurationEditable = false
                        }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Text(date, fontSize = 11.sp)
                    }
                }
            }

            Text(tr("Duration", "মেয়াদ"), color = LocalNavy.current, fontWeight = FontWeight.Medium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(1, 3, 5, 7).forEach { days ->
                    OutlinedButton(onClick = {
                        durationDays = days
                        customEndDate = false
                        customDurationEditable = false
                        date = runCatching { LocalDate.parse(startDate).plusDays(days.toLong()).toString() }.getOrDefault(date)
                    }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) {
                        Text("${days}d", fontSize = 12.sp)
                    }
                }
                OutlinedButton(onClick = {
                    customEndDate = true
                    customDurationEditable = true
                }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp)) {
                    Text(tr("Custom", "নিজস্ব"), fontSize = 11.sp)
                }
            }
            if (customDurationEditable) {
                OutlinedTextField(
                    value = durationDays.toString(),
                    onValueChange = { value ->
                        value.toIntOrNull()?.takeIf { it >= 0 }?.let { days ->
                            durationDays = days
                            date = runCatching { LocalDate.parse(startDate).plusDays(days.toLong()).toString() }.getOrDefault(date)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Duration in days", "মোট দিন")) },
                    singleLine = true
                )
            } else if (customEndDate) {
                Text(tr("Duration: ", "মেয়াদ: ") + "$durationDays " + tr("days", "দিন"), color = LocalNavy.current, fontSize = 12.sp)
            }
        }

        Row(Modifier.fillMaxWidth().clickable { noteEnabled = !noteEnabled }, verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = noteEnabled, onCheckedChange = { noteEnabled = it })
            Icon(Icons.Default.StickyNote2, contentDescription = null, tint = LocalBlue.current)
            Spacer(Modifier.width(7.dp))
            Text(tr("Add a note (optional)", "নোট যোগ করুন (ঐচ্ছিক)"), color = LocalNavy.current, fontWeight = FontWeight.Medium)
        }
        if (noteEnabled) OutlinedTextField(note, { note = it }, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Your note", "আপনার নোট")) }, minLines = 2)
        if (isProductTracker) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = LocalBlue.current)
                Spacer(Modifier.width(8.dp))
                Text(tr("Expiry reminders", "মেয়াদের রিমাইন্ডার"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
            }
            if (alarmEnabled) {
                Text(tr("Remind me before expiry", "মেয়াদ শেষ হওয়ার আগে মনে করিয়ে দাও"), color = LocalNavy.current, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(1, 2, 3, 5, 7).forEach { days ->
                        FilterChip(selected = notificationOffsets == days.toString(), onClick = { chooseOffsetAlarm(days) }, label = { Text("${days}d", fontSize = 11.sp) })
                    }
                }
                TextButton(onClick = { chooseAlarm(); notificationOffsets = "Custom" }) {
                    Icon(Icons.Default.Schedule, contentDescription = null); Spacer(Modifier.width(5.dp)); Text(tr("Choose date & time", "তারিখ ও সময় বেছে নিন"))
                }
                Text(tr("Selected reminder: ", "নির্বাচিত রিমাইন্ডার: ") + formatAlarm(alarmAt), color = LocalNavy.current.copy(alpha = 0.72f), fontSize = 12.sp)
                TextButton(onClick = { chooseExtraAlarm() }, enabled = extraAlarms.size < 2) { Icon(Icons.Default.Add, contentDescription = null); Text(tr("Add another reminder", "আরেকটি রিমাইন্ডার যোগ করুন")) }
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = LocalNavy.current)
                Spacer(Modifier.width(8.dp))
                Text(tr("Notifications", "নোটিফিকেশন"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
            }
            if (alarmEnabled) {
                Text(tr("Remind me before", "আগে মনে করিয়ে দাও"), color = LocalNavy.current, fontWeight = FontWeight.Medium)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(1, 2, 3, 5, 7).forEach { days ->
                        FilterChip(
                            selected = notificationOffsets == days.toString(),
                            onClick = { if (notificationOffsets == days.toString()) notificationOffsets = "" else chooseOffsetAlarm(days) },
                            label = { Text("${days}d", fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        val start = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())
                        val end = runCatching { LocalDate.parse(date) }.getOrDefault(start)
                        var initial = runCatching { LocalDate.parse(date).minusDays(1) }.getOrDefault(start)
                        if (initial.isBefore(start)) initial = start
                        if (initial.isAfter(end)) initial = end

                        val zone = java.time.ZoneId.systemDefault()
                        val minMillis = start.atStartOfDay(zone).toInstant().toEpochMilli()
                        val maxMillis = end.atStartOfDay(zone).toInstant().toEpochMilli()
                        val dialog = android.app.DatePickerDialog(context, { _, y, m, d ->
                            val chosenDate = LocalDate.of(y, m + 1, d)
                            android.app.TimePickerDialog(context, { _, h, min ->
                                alarmAt = chosenDate.atTime(h, min).atZone(zone).toInstant().toEpochMilli()
                                notificationOffsets = "Custom"
                                error = ""
                            }, 9, 0, false).show()
                        }, initial.year, initial.monthValue - 1, initial.dayOfMonth)
                        dialog.datePicker.minDate = minMillis
                        dialog.datePicker.maxDate = maxMillis
                        dialog.show()
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = notificationOffsets == "Custom",
                        onCheckedChange = { checked ->
                            if (!checked && notificationOffsets == "Custom") notificationOffsets = ""
                            else if (checked) {
                                val start = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now())
                                val end = runCatching { LocalDate.parse(date) }.getOrDefault(start)
                                var initial = runCatching { LocalDate.parse(date).minusDays(1) }.getOrDefault(start)
                                if (initial.isBefore(start)) initial = start
                                if (initial.isAfter(end)) initial = end
                                val zone = java.time.ZoneId.systemDefault()
                                val dialog = android.app.DatePickerDialog(context, { _, y, m, d ->
                                    val chosenDate = LocalDate.of(y, m + 1, d)
                                    android.app.TimePickerDialog(context, { _, h, min ->
                                        alarmAt = chosenDate.atTime(h, min).atZone(zone).toInstant().toEpochMilli()
                                        notificationOffsets = "Custom"
                                        error = ""
                                    }, 9, 0, false).show()
                                }, initial.year, initial.monthValue - 1, initial.dayOfMonth)
                                dialog.datePicker.minDate = start.atStartOfDay(zone).toInstant().toEpochMilli()
                                dialog.datePicker.maxDate = end.atStartOfDay(zone).toInstant().toEpochMilli()
                                dialog.show()
                            }
                        }
                    )
                    Text(tr("Custom reminder date", "নিজের মতো রিমাইন্ডারের তারিখ"))
                }
                if (notificationOffsets.isNotBlank()) {
                    Text(
                        tr("Alarm: ", "অ্যালার্ম: ") + formatAlarm(alarmAt),
                        color = LocalNavy.current,
                        fontSize = 13.sp
                    )
                }
                TextButton(onClick = { chooseExtraAlarm() }, enabled = extraAlarms.size < 2) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (extraAlarms.size >= 2) tr("Maximum 3 reminders reached", "সর্বোচ্চ ৩টি রিমাইন্ডার হয়েছে") else tr("Add another alarm", "আরেকটি অ্যালার্ম যোগ করুন"))
                }
            }
        }
        extraAlarms.forEach { at ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatAlarm(at), modifier = Modifier.weight(1f), color = LocalBlue.current, fontSize = 12.sp)
                TextButton(onClick = { extraAlarms = extraAlarms - at }) { Text(tr("Remove", "বাদ দাও")) }
            }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFB42318), fontSize = 12.sp)
        val nameRequiredMessage = tr("Please enter a name.", "একটি নাম লিখো।")
        val dateFormatMessage = tr("Date format must be YYYY-MM-DD.", "তারিখ YYYY-MM-DD ফরম্যাটে লিখো।")
        val futureReminderMessage = tr("Choose a future reminder time.", "ভবিষ্যতের একটি রিমাইন্ডার সময় বেছে নাও।")
        val productCategoryRequiredMessage = tr("Enter your product category.", "নিজের পণ্যের ক্যাটাগরি লিখুন।")
        val startDateFormatMessage = tr("Start date must be YYYY-MM-DD.", "শুরুর তারিখ YYYY-MM-DD ফরম্যাটে হতে হবে।")
        val endDateBeforeStartMessage = tr("Valid Until cannot be before Valid From.", "শেষ তারিখ শুরুর তারিখের আগে হতে পারবে না।")
        val subscriptionTypeRequiredMessage = tr("Please choose a subscription type.", "সাবস্ক্রিপশনের ধরন বেছে নিন।")
        Button(onClick = {
            val parsed = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
            val parsedStart = if (isProductTracker) null else
                runCatching { LocalDate.parse(startDate.trim()) }.getOrNull()
            when {
                name.isBlank() -> error = nameRequiredMessage
                isProductTracker && selectedCategory == "Others" && customProductCategory.isBlank() -> error = productCategoryRequiredMessage
                // Product quantity and photo are optional; blank quantity is saved as unspecified.
                parsed == null -> error = dateFormatMessage
                !isProductTracker && parsedStart == null ->
                    error = startDateFormatMessage
                !isProductTracker && parsedStart != null && parsed != null && parsed.isBefore(parsedStart) ->
                    error = endDateBeforeStartMessage
                !isProductTracker && selectedType == "Subscription" && subscriptionType.isBlank() ->
                    error = subscriptionTypeRequiredMessage
                alarmEnabled && notificationOffsets.isNotBlank() && alarmAt <= System.currentTimeMillis() -> error = futureReminderMessage
                else -> {
                    val alarm = if (alarmEnabled && (isProductTracker || notificationOffsets.isNotBlank())) alarmAt else null
                    val savedExtraAlarms = if (alarmEnabled) extraAlarms else emptyList()
                    val current = editing
                    val savedProductCategory = if (isProductTracker) {
                        if (selectedCategory == "Others") "Others|${customProductCategory.trim()}" else "$selectedCategory|${selectedSubcategory.ifBlank { "${selectedCategory}" }}"
                    } else selectedCategory
                    if (current == null) onSave(name.trim(), parsed.toString(), if (noteEnabled) note.trim() else "", alarm, savedExtraAlarms, selectedType, savedProductCategory, quantity.trim(), photoPath, startDate, subscriptionType, notificationOffsets)
                    else onUpdate(current, name.trim(), parsed.toString(), if (noteEnabled) note.trim() else "", alarm, savedExtraAlarms, selectedType, savedProductCategory, quantity.trim(), photoPath, startDate, subscriptionType, notificationOffsets)
                    clearForm(); error = ""
                }
            }
        }, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) { Text(if (editing == null) tr("Save", "সংরক্ষণ") else tr("Update record", "রেকর্ড আপডেট")) }
        if (editing != null) TextButton(onClick = { clearForm(); error = "" }, modifier = Modifier.align(Alignment.End)) { Text(tr("Cancel edit", "সম্পাদনা বাতিল")) }
        TextButton(onClick = { clearForm(); error = "" }, modifier = Modifier.align(Alignment.End)) { Text(tr("Cancel", "বাতিল")) }
        }
    }

    if (!formVisible.value) {
        val today = LocalDate.now()
        val categorized = records.map { record ->
            val days = runCatching {
                ChronoUnit.DAYS.between(today, LocalDate.parse(record.endDate))
            }.getOrNull()
            val status = when {
                days == null -> "Unknown"
                days < 0 -> "Expired"
                days <= 7 -> "Soon"
                else -> "Fresh"
            }
            Triple(record, days, status)
        }
        val expired = categorized.filter { it.third == "Expired" }
        val soon = categorized.filter { it.third == "Soon" }
        val fresh = categorized.filter { it.third == "Fresh" || it.third == "Unknown" }
        val activeCount = categorized.count { it.third == "Fresh" }
        val categoryRecords = if (isProductTracker) {
            categorized.filter { selectedDocumentCategory == "All" || it.first.productCategory.substringBefore("|") == selectedDocumentCategory }
        } else {
            categorized.filter {
                selectedDocumentCategory == "All" || it.first.documentType == selectedDocumentCategory
            }
        }
        val categoryExpired = categoryRecords.filter { it.third == "Expired" }
        val categorySoon = categoryRecords.filter { it.third == "Soon" }
        val categoryFresh = categoryRecords.filter { it.third == "Fresh" || (!isProductTracker && it.third == "Unknown") }
        val categoryUnknown = categoryRecords.filter { it.third == "Unknown" }
        val selected = records.firstOrNull { it.id == selectedRecordId }
        val selectedInfo = categorized.firstOrNull { it.first.id == selectedRecordId }

        @Composable
        fun RecordCard(entry: Triple<RecordUiItem, Long?, String>) {
            val record = entry.first
            val status = entry.third
            val tint = when (status) {
                "Expired" -> Color(0xFFB42318)
                "Soon" -> Color(0xFFB54708)
                "Fresh" -> Color(0xFF087A45)
                else -> LocalNavy.current.copy(alpha = 0.58f)
            }
            Card(
                modifier = Modifier.fillMaxWidth().clickable {
                    selectedRecordId = record.id
                },
                colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val thumbnail = if (isProductTracker && record.photoPath.isNotBlank()) remember(record.photoPath) { android.graphics.BitmapFactory.decodeFile(record.photoPath) } else null
                    if (thumbnail != null) {
                        Image(thumbnail.asImageBitmap(), contentDescription = null, modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
                    } else {
                        Icon(
                            when (status) {
                                "Expired" -> Icons.Default.ErrorOutline
                                "Soon" -> Icons.Default.WarningAmber
                                else -> Icons.Default.CheckCircleOutline
                            },
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(record.name, color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
                        val categoryParts = record.productCategory.split("|", limit = 2)
                        val categoryName = when (categoryParts.firstOrNull()) { "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); else -> categoryParts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: tr("Other", "অন্যান্য") }
                        val productMeta = if (isProductTracker) buildList { add(categoryName); categoryParts.getOrNull(1)?.takeIf { it.isNotBlank() && categoryParts.firstOrNull() != "Others" }?.let { add(it) }; record.quantity.takeIf { it.isNotBlank() }?.let { add("${tr("Qty", "পরিমাণ")}: $it") } }.joinToString(" • ") + " • " + tr("Expiry: ", "মেয়াদ: ") + record.endDate else (when (record.documentType) { "Passport" -> tr("Passport", "পাসপোর্ট"); "License" -> tr("License", "লাইসেন্স"); "Certificate" -> tr("Certificate", "সনদপত্র"); "Insurance" -> tr("Insurance", "বীমা"); "Subscription" -> tr("Subscription", "সাবস্ক্রিপশন"); else -> tr("Other", "অন্যান্য") }) + " • " + tr("Valid until: ", "বৈধ থাকবে: ") + record.endDate
                        Text(productMeta, color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                        Text(
                            when {
                                entry.second == null -> tr("Date unavailable", "তারিখ পাওয়া যায়নি")
                                entry.second!! < 0 -> tr("${-entry.second!!} days overdue", "${-entry.second!!} দিন আগে শেষ")
                                entry.second == 0L -> tr("Ends today", "আজ শেষ")
                                else -> tr("${entry.second} days remaining", "${entry.second} দিন বাকি")
                            },
                            color = tint,
                            fontSize = 12.sp
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LocalNavy.current.copy(alpha = 0.68f))
                }
            }
        }

        if (selected != null) {
            val status = selectedInfo?.third ?: "Unknown"
            val days = selectedInfo?.second
            val tint = when (status) {
                "Expired" -> Color(0xFFB42318)
                "Soon" -> Color(0xFFB54708)
                "Fresh" -> Color(0xFF087A45)
                else -> LocalNavy.current.copy(alpha = 0.68f)
            }
            Column(
                Modifier.weight(1f).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isProductTracker) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = LocalPale.current
                        ),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { selectedRecordId = null }) {
                                Icon(
                                    Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = LocalNavy.current
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "LifeVault",
                                    color = LocalNavy.current,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    tr("Secure • Organize • Remember", "নিরাপদ • গোছানো • সংরক্ষিত"),
                                    color = LocalNavy.current.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selectedRecordId = null }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = tr("Back to Product Tracker", "Product Tracker-এ ফিরে যান"), tint = LocalNavy.current)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(tr("Product details", "পণ্যের বিবরণ"), color = LocalNavy.current, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(tr("Know what you have • Use it in time", "যা আছে জানুন • সময়মতো ব্যবহার করুন"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                    }
                }
                if (!isProductTracker) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LocalPale.current),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = androidx.compose.ui.res.painterResource(
                                        id = R.drawable.lifevault_vault
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.width(112.dp).height(112.dp),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                                Column(
                                    Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        selected.name,
                                        color = LocalNavy.current,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = tint.copy(alpha = 0.14f)
                                        ),
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            when (status) {
                                                "Expired" -> tr("EXPIRED", "মেয়াদ শেষ")
                                                "Soon" -> tr("EXPIRING SOON", "শিগগির মেয়াদ শেষ")
                                                "Fresh" -> if (isProductTracker) tr("FRESH", "তাজা") else tr("ACTIVE", "সক্রিয়")
                                                else -> tr("DATE UNAVAILABLE", "তারিখ পাওয়া যায়নি")
                                            },
                                            color = tint,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            Divider(color = LocalNavy.current.copy(alpha = 0.15f))
                            Text(
                                tr("VALIDITY COUNTDOWN", "মেয়াদের কাউন্টডাউন"),
                                color = LocalNavy.current.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                when {
                                    days == null -> tr("Date unavailable", "তারিখ পাওয়া যায়নি")
                                    days < 0 -> tr("${-days} days overdue", "${-days} দিন আগে মেয়াদ শেষ")
                                    days == 0L -> tr("Expires today", "আজ মেয়াদ শেষ")
                                    else -> tr("$days days remaining", "$days দিন বাকি")
                                },
                                color = tint,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    tr("Valid until", "বৈধ থাকবে"),
                                    color = LocalNavy.current.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                                Text(
                                    selected.endDate,
                                    color = LocalNavy.current,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Divider(color = LocalNavy.current.copy(alpha = 0.15f))
                            Text(
                                tr("DOCUMENT TIMELINE", "ডকুমেন্টের সময়রেখা"),
                                color = LocalNavy.current.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(tr("START DATE", "শুরুর তারিখ"), fontSize = 10.sp, color = LocalNavy.current.copy(alpha = 0.65f))
                                    Text(
                                        selected.startDate.ifBlank { "—" },
                                        color = LocalNavy.current,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(tr("END DATE", "শেষের তারিখ"), fontSize = 10.sp, color = LocalNavy.current.copy(alpha = 0.65f))
                                    Text(selected.endDate, color = LocalNavy.current, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                if (isProductTracker) {
                    val productPhoto = if (selected.photoPath.isNotBlank()) remember(selected.photoPath) { android.graphics.BitmapFactory.decodeFile(selected.photoPath) } else null
                    val trackingStart = runCatching { java.time.Instant.ofEpochMilli(selected.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate() }.getOrDefault(LocalDate.now())
                    val expiryDate = runCatching { LocalDate.parse(selected.endDate) }.getOrNull()
                    val trackingDays = expiryDate?.let { ChronoUnit.DAYS.between(trackingStart, it).coerceAtLeast(0) }
                    val categoryParts = selected.productCategory.split("|", limit = 2)
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = LocalPale.current), shape = RoundedCornerShape(24.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (productPhoto != null) Image(productPhoto.asImageBitmap(), contentDescription = selected.name, modifier = Modifier.size(104.dp).clip(RoundedCornerShape(18.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                else Image(painter = androidx.compose.ui.res.painterResource(R.drawable.product_tracker_hero), contentDescription = null, modifier = Modifier.size(104.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(selected.name, color = LocalNavy.current, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    val categoryLabel = when (categoryParts.firstOrNull()) { "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); else -> categoryParts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: tr("Other", "অন্যান্য") }
                                    Text(categoryLabel + categoryParts.getOrNull(1)?.takeIf { categoryParts.firstOrNull() != "Others" && it.isNotBlank() }?.let { " • $it" }.orEmpty(), color = LocalNavy.current.copy(alpha = 0.72f), fontSize = 12.sp)
                                    Surface(color = tint.copy(alpha = 0.14f), shape = RoundedCornerShape(50.dp)) {
                                        Text(when (status) { "Expired" -> tr("EXPIRED", "মেয়াদ শেষ"); "Soon" -> tr("EXPIRING SOON", "শিগগির শেষ"); "Fresh" -> tr("FRESH", "তাজা"); else -> tr("DATE UNKNOWN", "তারিখ অজানা") }, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                    }
                                }
                            }
                            Divider(color = LocalNavy.current.copy(alpha = 0.14f))
                            Text(tr("EXPIRY COUNTDOWN", "মেয়াদের কাউন্টডাউন"), color = LocalNavy.current.copy(alpha = 0.7f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(when { days == null -> tr("Date unavailable", "তারিখ পাওয়া যায়নি"); days < 0 -> tr("${-days} days overdue", "${-days} দিন আগে মেয়াদ শেষ"); days == 0L -> tr("Expires today", "আজ মেয়াদ শেষ"); else -> tr("$days days remaining", "$days দিন বাকি") }, color = tint, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Divider(color = LocalNavy.current.copy(alpha = 0.14f))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) { Text(tr("TRACKED FROM", "শুরুর তারিখ"), color = LocalNavy.current.copy(alpha = 0.65f), fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(trackingStart.toString(), color = LocalNavy.current, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) { Text(tr("EXPIRY DATE", "শেষের তারিখ"), color = LocalNavy.current.copy(alpha = 0.65f), fontSize = 9.sp, fontWeight = FontWeight.Bold); Text(selected.endDate, color = LocalNavy.current, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                            }
                            Text(tr("Total duration: ", "মোট মেয়াদ: ") + (trackingDays?.let { "$it ${tr("days", "দিন")}" } ?: "—"), color = LocalNavy.current.copy(alpha = 0.78f), fontSize = 12.sp)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LocalSurface.current)
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isProductTracker) {
                            Text(selected.name, color = LocalNavy.current, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(
                                when (status) {
                                    "Expired" -> tr("EXPIRED", "মেয়াদ শেষ")
                                    "Soon" -> tr("EXPIRING SOON", "শিগগির মেয়াদ শেষ")
                                    "Fresh" -> tr("ACTIVE", "সক্রিয়")
                                    else -> tr("DATE UNAVAILABLE", "তারিখ পাওয়া যায়নি")
                                }, color = tint, fontWeight = FontWeight.Bold
                            )
                            Text(tr("Valid until", "বৈধ থাকবে"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                            Text(selected.endDate, color = LocalNavy.current, fontSize = 18.sp)
                            Text(when { days == null -> tr("Check saved date format.", "তারিখের ফরম্যাট পরীক্ষা করো।"); days < 0 -> tr("${-days} days overdue", "${-days} দিন আগে মেয়াদ শেষ"); days == 0L -> tr("Ends today", "আজ শেষ"); else -> tr("$days days remaining", "$days দিন বাকি") }, color = tint)
                        } else {
                            val categoryParts = selected.productCategory.split("|", limit = 2)
                            val categoryLabel = when (categoryParts.firstOrNull()) { "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); else -> categoryParts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: tr("Other", "অন্যান্য") }
                            Text(tr("Category", "ক্যাটাগরি") + ": " + categoryLabel + categoryParts.getOrNull(1)?.takeIf { categoryParts.firstOrNull() != "Others" && it.isNotBlank() }?.let { " • $it" }.orEmpty(), color = LocalNavy.current)
                            selected.quantity.takeIf { it.isNotBlank() }?.let { Text(tr("Quantity", "পরিমাণ") + ": $it", color = LocalNavy.current) }
                        }
                        if (selected.note.isNotBlank()) {
                            Divider()
                            Text(tr("Note", "নোট"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                            Text(selected.note, color = LocalNavy.current)
                        }
                        Divider()
                        Text(tr("Reminder", "রিমাইন্ডার"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                        Text(selected.alarmAtMillis?.let { formatAlarm(it) } ?: tr("No alert set", "কোনো অ্যালার্ট নেই"))
                        decodeAlarmTimes(selected.extraAlarmTimes).forEach {
                            Text(formatAlarm(it), color = LocalBlue.current, fontSize = 12.sp)
                        }
                    }
                }
                Button(onClick = { openEdit(selected) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Edit details", "তথ্য সম্পাদনা"))
                }
                OutlinedButton(onClick = {
                    pickDate(runCatching { LocalDate.parse(selected.endDate) }.getOrDefault(today)) { picked ->
                        onUpdate(
                            selected, selected.name, picked.toString(), selected.note,
                            selected.alarmAtMillis, decodeAlarmTimes(selected.extraAlarmTimes),
                            selected.documentType, selected.productCategory, selected.quantity, selected.photoPath,
                            selected.startDate, selected.subscriptionType, selected.notificationOffsets
                        )
                        selectedRecordId = null
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Change end date", "মেয়াদ শেষের তারিখ বদলাও"))
                }
                OutlinedButton(
                    onClick = {
                        onDelete(selected.id)
                        selectedRecordId = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB42318))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Delete item", "আইটেম মুছে ফেলো"))
                }
            }
        } else {
            Column(Modifier.weight(1f)) {
                if (!isProductTracker) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LocalPale.current),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Image(painter = androidx.compose.ui.res.painterResource(R.drawable.lifevault_vault), contentDescription = null, modifier = Modifier.size(88.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(tr("Your important records, secured", "আপনার গুরুত্বপূর্ণ নথি থাকুক সুরক্ষিত"), color = LocalNavy.current, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(tr("Documents • Subscriptions • Peace of mind", "ডকুমেন্ট • সাবস্ক্রিপশন • নিশ্চিন্ত জীবন"), color = LocalNavy.current.copy(alpha = 0.72f), fontSize = 11.sp)
                        }
                    }
                }
                if (!isProductTracker) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = LocalPale.current),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            listOf(
                                tr("Total", "মোট") to records.size,
                                tr("Active", "সক্রিয়") to activeCount,
                                tr("Soon", "শিগগির") to soon.size,
                                tr("Expired", "শেষ") to expired.size
                            ).forEach { metric ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${metric.second}", color = LocalNavy.current, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(metric.first, color = LocalNavy.current.copy(alpha = 0.78f), fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                } else {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = LocalPale.current), shape = RoundedCornerShape(16.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            listOf(
                                Triple(tr("Total", "মোট"), records.size, LocalNavy.current),
                                Triple(tr("Fresh", "তাজা"), categoryRecords.count { it.third == "Fresh" }, Color(0xFF168653)),
                                Triple(tr("Soon", "শিগগির"), categorySoon.size, Color(0xFFB7791F)),
                                Triple(tr("Expired", "শেষ"), categoryExpired.size, Color(0xFFCB4B45))
                            ).forEach { item ->
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${item.second}", color = item.third, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(item.first, color = LocalNavy.current, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
                // Category filters: options open from the left-side overflow button.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { categoryFilterMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = tr("Category filters", "ক্যাটাগরি ফিল্টার"), tint = LocalNavy.current)
                        }
                        DropdownMenu(expanded = categoryFilterMenuExpanded, onDismissRequest = { categoryFilterMenuExpanded = false }) {
                            (if (isProductTracker) listOf("All", "Food", "Medicine", "Cosmetics", "Others") else listOf("All", "Passport", "License", "Certificate", "Insurance", "Subscription")).forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(when (category) {
                                        "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); "Others" -> tr("Other", "অন্যান্য")
                                        "Passport" -> tr("Passport", "পাসপোর্ট"); "License" -> tr("License", "লাইসেন্স"); "Certificate" -> tr("Certificate", "সনদপত্র"); "Insurance" -> tr("Insurance", "বীমা"); "Subscription" -> tr("Subscription", "সাবস্ক্রিপশন")
                                        else -> tr("All categories", "সব ক্যাটাগরি")
                                    }) },
                                    onClick = { selectedDocumentCategory = category; categoryFilterMenuExpanded = false }
                                )
                            }
                        }
                    }
                    Text(
                        (if (isProductTracker) tr("Category", "ক্যাটাগরি") else tr("Document type", "ডকুমেন্টের ধরন")) + " · " +
                            when (selectedDocumentCategory) {
                                "All" -> tr("All", "সব"); "Food" -> tr("Food", "খাবার"); "Medicine" -> tr("Medicine", "ওষুধ"); "Cosmetics" -> tr("Cosmetics", "প্রসাধনী"); "Others" -> tr("Other", "অন্যান্য")
                                else -> selectedDocumentCategory
                            },
                        color = LocalNavy.current.copy(alpha = 0.78f), fontSize = 11.sp
                    )
                }
                // Status filters: options open from the right-side overflow button.
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Text(
                        tr("Status", "অবস্থা") + " · " + when (selectedFilter) { "Soon" -> tr("Expiring soon", "শিগগির শেষ"); "Expired" -> tr("Expired", "মেয়াদ শেষ"); else -> tr("All", "সব") },
                        color = LocalNavy.current.copy(alpha = 0.78f), fontSize = 11.sp
                    )
                    Box {
                        IconButton(onClick = { statusFilterMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = tr("Status filters", "অবস্থা ফিল্টার"), tint = LocalNavy.current)
                        }
                        DropdownMenu(expanded = statusFilterMenuExpanded, onDismissRequest = { statusFilterMenuExpanded = false }) {
                            listOf("All", "Soon", "Expired").forEach { filter ->
                                DropdownMenuItem(text = { Text(when (filter) { "Soon" -> tr("Expiring soon", "শিগগির শেষ"); "Expired" -> tr("Expired", "মেয়াদ শেষ"); else -> tr("All statuses", "সব অবস্থা") }) }, onClick = { selectedFilter = filter; statusFilterMenuExpanded = false })
                            }
                        }
                    }
                }
                if (records.isEmpty()) {
                    if (isProductTracker) {
                        Card(Modifier.fillMaxWidth().weight(1f), colors = CardDefaults.cardColors(containerColor = LocalPale.current), shape = RoundedCornerShape(24.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Image(painter = androidx.compose.ui.res.painterResource(R.drawable.product_tracker_hero), contentDescription = null, modifier = Modifier.fillMaxWidth().height(190.dp), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                                Text(tr("Your essentials, always in check", "আপনার প্রয়োজনীয় জিনিস থাকুক হিসাবের মধ্যে"), color = LocalNavy.current, fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                Text(tr("Add food, medicine and cosmetics to track expiry dates and reminders.", "খাবার, ওষুধ ও প্রসাধনীর মেয়াদ এবং রিমাইন্ডার ট্র্যাক করতে যোগ করুন।"), color = LocalNavy.current.copy(alpha = 0.72f), fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    } else {
                        Text(tr("No saved items yet. Tap + to add one.", "এখনো কোনো আইটেম নেই। + চাপ দিয়ে যোগ করো।"), color = LocalNavy.current.copy(alpha = 0.68f), modifier = Modifier.padding(top = 24.dp))
                    }
                } else {
                        val groups = buildList {
                            add(Triple("Expired", tr("EXPIRED", "মেয়াদ শেষ"), if (selectedFilter == "All" || selectedFilter == "Expired") categoryExpired else emptyList()))
                            add(Triple("Soon", tr("EXPIRING SOON", "শিগগির মেয়াদ শেষ"), if (selectedFilter == "All" || selectedFilter == "Soon") categorySoon else emptyList()))
                            add(Triple("Fresh", if (isProductTracker) tr("FRESH", "তাজা") else tr("ACTIVE", "সক্রিয়"), if (selectedFilter == "All") categoryFresh else emptyList()))
                            if (isProductTracker) add(Triple("Unknown", tr("DATE UNKNOWN", "তারিখ নেই"), if (selectedFilter == "All") categoryUnknown else emptyList()))
                        }
                    LazyColumn(
                        Modifier.weight(1f).padding(top = 8.dp),
                        state = recordListState,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        groups.forEach { group ->
                            if (group.third.isNotEmpty()) {
                                item(key = "header_${group.first}") {
                                    Text(
                                        group.second,
                                        color = when (group.first) {
                                            "Expired" -> Color(0xFFB42318)
                                            "Soon" -> Color(0xFFB54708)
                                            else -> Color(0xFF087A45)
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(top = 8.dp)
                                    )
                                }
                                items(group.third, key = { "${group.first}_${it.first.id}" }) {
                                    RecordCard(it)
                                }
                            }
                        }
                        if (groups.all { it.third.isEmpty() }) {
                            item { Text(tr("No items in this section.", "এই বিভাগে কোনো আইটেম নেই।"), color = LocalNavy.current.copy(alpha = 0.68f)) }
                        }
                    }
                }
            }
}
}
}
}

}

@Composable
private fun SettingsIcon(imageVector: androidx.compose.ui.graphics.vector.ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = Color(0xFF477763),
        modifier = Modifier.size(22.dp)
    )
}

@Composable
private fun SettingsScreen(database: DateMateDatabase, themeChoice: String, onThemeChange: (String) -> Unit, languageChoice: String, onLanguageChange: (String) -> Unit, onBack: () -> Unit, onOpenAbout: () -> Unit, onOpenMedia: () -> Unit, onRestoreCalendarPrefs: (String, Boolean, Int) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val alarmToneSavedMessage = tr("Alarm tone saved", "অ্যালার্ম টোন সংরক্ষিত হয়েছে")
    val chooseAlarmToneTitle = tr("Choose alarm tone", "অ্যালার্ম টোন বেছে নাও")
    var privacyOpen by remember { mutableStateOf(false) }
    val settingsPrefs = remember { context.getSharedPreferences("datemate_settings", android.content.Context.MODE_PRIVATE) }
    val mediaPrefs = remember { context.getSharedPreferences("datemate_media", android.content.Context.MODE_PRIVATE) }
    val ludoSoundPrefs = remember {
        context.getSharedPreferences("datemate_ludo_sound", android.content.Context.MODE_PRIVATE)
    }
    var ludoSoundEnabled by remember {
        mutableStateOf(ludoSoundPrefs.getBoolean("enabled", true))
    }
    val ringtonePicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            settingsPrefs.edit().putString("alarm_tone", uri?.toString()).apply()
            android.widget.Toast.makeText(context, alarmToneSavedMessage, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    var exactAlarmAccess by remember {
        mutableStateOf(AlarmScheduler.hasExactAlarmAccess(context))
    }
    val exactAlarmLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        exactAlarmAccess = AlarmScheduler.hasExactAlarmAccess(context)
        if (exactAlarmAccess) {
            kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                val now = System.currentTimeMillis()
                database.noteDao().getAlarmNotes().forEach { item ->
                    item.alarmAtMillis?.takeIf { it > now }?.let {
                        AlarmScheduler.scheduleNote(context, item.id, "DateMate Note", item.body, it)
                    }
                    decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                        AlarmScheduler.scheduleExtra(context, "notes", item.id, "DateMate Note", item.body, it)
                    }
                }
                database.validityDao().getAlarmItems().forEach { item ->
                    item.alarmAtMillis?.takeIf { it > now }?.let {
                        AlarmScheduler.scheduleValidity(context, item.id, item.name, item.note, it)
                    }
                    decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                        AlarmScheduler.scheduleExtra(context, "validity", item.id, item.name, item.note, it)
                    }
                }
                database.reminderDao().getAll().forEach { item ->
                    item.alarmAtMillis?.takeIf { it > now }?.let {
                        AlarmScheduler.scheduleReminder(context, item.id, item.name, item.note, it)
                    }
                    decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach {
                        AlarmScheduler.scheduleExtra(context, "reminder", item.id, item.name, item.note, it)
                    }
                }
            }
        }
    }
        val scope = rememberCoroutineScope()

        var pendingZipRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

        val backupFolderPicker = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocumentTree()
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                    settingsPrefs.edit().putString("backup_tree_uri", uri.toString()).apply()
                }.onSuccess {
                    android.widget.Toast.makeText(
                        context,
                        (if (languageChoice == "bn") "ফোল্ডার নির্বাচন হয়েছে। ZIP ব্যাকআপ তৈরিতে আবার চাপ দাও।" else "Folder selected. Tap Create ZIP backup again."),
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                }.onFailure {
                    android.widget.Toast.makeText(context, "Folder access failed: ${it.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }

        val zipRestorePicker = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            pendingZipRestoreUri = uri
        }

        fun createZipBackup() {
            val savedTree = settingsPrefs.getString("backup_tree_uri", null)
            val treeUri = savedTree?.let { runCatching { android.net.Uri.parse(it) }.getOrNull() }
            if (treeUri == null) {
                backupFolderPicker.launch(null)
                return
            }
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        val settings = org.json.JSONObject()
                            .put("theme", themeChoice)
                            .put("language", languageChoice)
                            .put("holiday_country_code", settingsPrefs.getString("holiday_country_code", "") ?: "")
                            .put("holiday_country_manual", settingsPrefs.getBoolean("holiday_country_manual", false))
                            .put("calendar_week_start", settingsPrefs.getInt("calendar_week_start", 0))
                            .put("anthem_enabled", mediaPrefs.getBoolean("anthem_enabled", true))
                            .put("weather_animation", mediaPrefs.getBoolean("weather_animation", true))
                            .put("rain_enabled", mediaPrefs.getBoolean("rain_enabled", false))
                            .put("thunder_enabled", mediaPrefs.getBoolean("thunder_enabled", false))
                            .put("nature_enabled", mediaPrefs.getBoolean("nature_enabled", false))
                            .put("media_volume", mediaPrefs.getFloat("media_volume", .45f).toDouble())
                        val archive = DateMateZipBackup.exportZip(context, database, settings)
                        DateMateZipBackupStorage.saveZip(context, treeUri, archive)
                    }
                }.onSuccess {
                    android.widget.Toast.makeText(context, (if (languageChoice == "bn") "ZIP ব্যাকআপ সংরক্ষিত হয়েছে।" else "ZIP backup saved."), android.widget.Toast.LENGTH_LONG).show()
                }.onFailure {
                    android.widget.Toast.makeText(context, (if (languageChoice == "bn") "ব্যাকআপ ব্যর্থ: ${it.message}" else "Backup failed: ${it.message}"), android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }

        fun restoreZipBackup(uri: android.net.Uri) {
            scope.launch {
                var dataRestored = false
                runCatching {
                    val oldAlarmData = withContext(Dispatchers.IO) {
                        val notes = database.noteDao().getAlarmNotes()
                        val validity = database.validityDao().getAlarmItems()
                        val reminders = database.reminderDao().getAll().filter {
                            it.alarmAtMillis != null || it.extraAlarmTimes.isNotBlank()
                        }
                        val medicines = database.medicineDao().getAll()
                        val archive = DateMateZipBackupStorage.readZip(context, uri)
                        val settings = DateMateZipBackup.restoreZip(context, database, archive)
                        listOf(notes, validity, reminders, medicines, settings)
                    }
                    dataRestored = true

                    @Suppress("UNCHECKED_CAST")
                    (oldAlarmData[0] as List<NoteEntity>).forEach {
                        AlarmScheduler.cancelNote(context, it.id)
                        AlarmScheduler.cancelExtras(context, "notes", it.id, it.extraAlarmTimes)
                    }
                    @Suppress("UNCHECKED_CAST")
                    (oldAlarmData[1] as List<ValidityEntity>).forEach {
                        AlarmScheduler.cancelValidity(context, it.id)
                        AlarmScheduler.cancelExtras(context, "validity", it.id, it.extraAlarmTimes)
                    }
                    @Suppress("UNCHECKED_CAST")
                    (oldAlarmData[2] as List<ReminderEntity>).forEach {
                        AlarmScheduler.cancelReminder(context, it.id)
                        AlarmScheduler.cancelExtras(context, "reminder", it.id, it.extraAlarmTimes)
                    }
                    @Suppress("UNCHECKED_CAST")
                    (oldAlarmData[3] as List<MedicineEntity>).forEach {
                        MedicineAlarmScheduler.cancel(context, it.id)
                    }

                    val restoredSettings = oldAlarmData[4] as org.json.JSONObject
                    restoredSettings.optString("theme").takeIf {
                        it in setOf("system", "light", "dark")
                    }?.let(onThemeChange)
                    restoredSettings.optString("language").takeIf {
                        it in setOf("en", "bn")
                    }?.let(onLanguageChange)

                    val restoredCountry = restoredSettings.optString("holiday_country_code", "")
                        .takeIf { it.matches(Regex("[A-Z]{2}")) }
                    val restoredManualCountry = restoredSettings.optBoolean("holiday_country_manual", false)
                    val restoredWeekStart = restoredSettings.optInt("calendar_week_start", 0).coerceIn(0, 6)
                    settingsPrefs.edit()
                        .putString("holiday_country_code", restoredCountry ?: "")
                        .putBoolean("holiday_country_manual", restoredManualCountry)
                        .putInt("calendar_week_start", restoredWeekStart)
                        .apply()
                    onRestoreCalendarPrefs(restoredCountry ?: "", restoredManualCountry, restoredWeekStart)
                    mediaPrefs.edit()
                        .putBoolean("anthem_enabled", restoredSettings.optBoolean("anthem_enabled", true))
                        .putBoolean("weather_animation", restoredSettings.optBoolean("weather_animation", true))
                        .putBoolean("rain_enabled", restoredSettings.optBoolean("rain_enabled", false))
                        .putBoolean("thunder_enabled", restoredSettings.optBoolean("thunder_enabled", false))
                        .putBoolean("nature_enabled", restoredSettings.optBoolean("nature_enabled", false))
                        .putFloat("media_volume", restoredSettings.optDouble("media_volume", .45).toFloat().coerceIn(0f, 1f))
                        .apply()

                    rescheduleAllAlarms(context, database)
                    android.widget.Toast.makeText(context, (if (languageChoice == "bn") "ZIP ব্যাকআপ পুনরুদ্ধার হয়েছে।" else "ZIP backup restored."), android.widget.Toast.LENGTH_LONG).show()
                }.onFailure {
                    val message = if (dataRestored) {
                        (if (languageChoice == "bn") "ডেটা পুনরুদ্ধার হয়েছে, কিন্তু অ্যালার্ম সেট করতে সমস্যা হয়েছে: ${it.message}" else "Data restored, but alarm setup failed: ${it.message}")
                    } else {
                        "Restore failed: ${it.message}"
                    }
                    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }


    Column(Modifier.fillMaxSize().background(LocalSurface.current)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = LocalSurface.current,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = tr("Back", "ফিরে যান"), tint = LocalBlue.current)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = LocalBlue.current, modifier = Modifier.size(14.dp))
                        Text("DateMate", color = LocalBlue.current, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(tr("Settings", "সেটিংস"), color = LocalNavy.current, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(tr("Make DateMate work your way", "আপনার পছন্দমতো DateMate সাজান"), color = LocalNavy.current.copy(alpha = .68f), fontSize = 10.sp)
                }
                Spacer(Modifier.width(48.dp))
            }
        }

        Column(
            Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
        Text(tr("Sound & Experience", "সাউন্ড ও অভিজ্ঞতা"), color = Color(0xFF477763), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable { onOpenMedia() }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.GraphicEq)
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(tr("Sound & Media", "সাউন্ড ও মিডিয়া"), color = LocalNavy.current)
                    Text(tr("Anthem and home weather effects", "জাতীয় সংগীত ও হোম স্ক্রিনের আবহাওয়া"), color = LocalNavy.current.copy(alpha = 0.68f), fontSize = 12.sp)
                }
                SettingsIcon(Icons.Default.ChevronRight)
            }
        }
        Card(
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = LocalSurface.current),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(Icons.Default.SportsEsports)
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(tr("Ludo Game Sound", "লুডু গেমের সাউন্ড"), color = LocalNavy.current)
                    Text(
                        tr("Dice and game sound effects", "পাশা ও খেলার সাউন্ড ইফেক্ট"),
                        color = LocalNavy.current.copy(alpha = 0.68f),
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = ludoSoundEnabled,
                    onCheckedChange = {
                        ludoSoundEnabled = it
                        ludoSoundPrefs.edit().putBoolean("enabled", it).apply()
                    }
                )
            }
        }

        Text(tr("Notifications & Alarms", "নোটিফিকেশন ও অ্যালার্ম"), color = Color(0xFF477763), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable {
            val intent = android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            runCatching { context.startActivity(intent) }
        }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Notifications)
                Text(tr("Notification settings", "নোটিফিকেশন সেটিংস"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            Card(
                colors = CardDefaults.cardColors(containerColor = LocalSurface.current),
                modifier = Modifier.fillMaxWidth().clickable {
                    if (!exactAlarmAccess) {
                        val intent = android.content.Intent(
                            android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                        ).setData(android.net.Uri.parse("package:" + context.packageName))
                        runCatching { exactAlarmLauncher.launch(intent) }
                    }
                }
            ) {
                Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIcon(Icons.Default.Alarm)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            tr("Exact alarm access", "নির্দিষ্ট সময়ে অ্যালার্ম"),
                            color = LocalNavy.current
                        )
                        Text(
                            if (exactAlarmAccess)
                                tr("Enabled", "চালু আছে")
                            else
                                tr("Tap to allow precise reminders", "নির্ভুল অ্যালার্ম চালু করতে চাপ দাও"),
                            color = LocalNavy.current.copy(alpha = 0.68f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable {
            val picker = android.content.Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALARM)
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, chooseAlarmToneTitle)
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                val saved = settingsPrefs.getString("alarm_tone", null)
                if (saved != null) putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, android.net.Uri.parse(saved))
            }
            ringtonePicker.launch(picker)
        }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Alarm)
                Text(tr("Alarm tone", "অ্যালার্ম টোন"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable {
            val send = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "text/plain"; putExtra(android.content.Intent.EXTRA_TEXT, "Try DateMate — Calendar, Notes and Reminders.")
            }
            context.startActivity(android.content.Intent.createChooser(send, "Share DateMate"))
        }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Share)
                Text(tr("Share DateMate", "DateMate শেয়ার"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable { privacyOpen = true }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Policy)
                Text(tr("Privacy information", "গোপনীয়তা তথ্য"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            colors = CardDefaults.cardColors(containerColor = LocalSurface.current),
            modifier = Modifier.fillMaxWidth().clickable { onOpenAbout() }
        ) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsIcon(Icons.Default.Info)
                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(tr("About DateMate", "DateMate সম্পর্কে"), color = LocalNavy.current)
                    Text(
                        tr("App information and developer", "অ্যাপ ও ডেভেলপার পরিচিতি"),
                        color = LocalNavy.current.copy(alpha = 0.68f),
                        fontSize = 12.sp
                    )
                }
                SettingsIcon(Icons.Default.ChevronRight)
            }
        }

        Text(tr("Backup & Restore", "ব্যাকআপ ও রিস্টোর"), color = Color(0xFF477763), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        Text(tr("Basic JSON backup (older format)", "সাধারণ JSON ব্যাকআপ (পুরোনো ফরম্যাট)"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        val backupSuccessMessage = tr("Backup saved successfully", "ব্যাকআপ সফলভাবে সংরক্ষিত হয়েছে")
        val restoreSuccessMessage = tr("Backup restored successfully", "ব্যাকআপ সফলভাবে পুনরুদ্ধার হয়েছে")
        val createBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        val json = DateMateBackup.export(database)
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(json) }
                            ?: error("Could not open the selected backup file.")
                    }
                }.onSuccess { android.widget.Toast.makeText(context, backupSuccessMessage, android.widget.Toast.LENGTH_LONG).show() }
                 .onFailure { android.widget.Toast.makeText(context, (if (languageChoice == "bn") "ব্যাকআপ ব্যর্থ: ${it.message}" else "Backup failed: ${it.message}"), android.widget.Toast.LENGTH_LONG).show() }
            }
        }
        val restoreBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) scope.launch {
                runCatching {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                            ?: error("Could not read the selected backup file.")
                    }
                    withContext(Dispatchers.IO) {
                        // Keep the old alarms intact unless the backup validates and restores.
                        val oldNotes = database.noteDao().getAlarmNotes()
                        val oldValidity = database.validityDao().getAlarmItems()
                        val oldReminders = database.reminderDao().getAll().filter { it.alarmAtMillis != null || it.extraAlarmTimes.isNotBlank() }
                        DateMateBackup.restore(database, json)
                        oldNotes.forEach { AlarmScheduler.cancelNote(context, it.id); AlarmScheduler.cancelExtras(context, "notes", it.id, it.extraAlarmTimes) }
                        oldValidity.forEach { AlarmScheduler.cancelValidity(context, it.id); AlarmScheduler.cancelExtras(context, "validity", it.id, it.extraAlarmTimes) }
                        oldReminders.forEach { AlarmScheduler.cancelReminder(context, it.id); AlarmScheduler.cancelExtras(context, "reminder", it.id, it.extraAlarmTimes) }
                        val now = System.currentTimeMillis()
                        database.noteDao().getAlarmNotes().forEach { item ->
                            item.alarmAtMillis?.takeIf { it > now }?.let { AlarmScheduler.scheduleNote(context, item.id, "DateMate Note", item.body, it) }
                            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { AlarmScheduler.scheduleExtra(context, "notes", item.id, "DateMate Note", item.body, it) }
                        }
                        database.validityDao().getAlarmItems().forEach { item ->
                            item.alarmAtMillis?.takeIf { it > now }?.let { AlarmScheduler.scheduleValidity(context, item.id, item.name, item.note, it) }
                            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { AlarmScheduler.scheduleExtra(context, "validity", item.id, item.name, item.note, it) }
                        }
                        database.reminderDao().getAll().forEach { item ->
                            item.alarmAtMillis?.takeIf { it > now }?.let { AlarmScheduler.scheduleReminder(context, item.id, item.name, item.note, it) }
                            decodeAlarmTimes(item.extraAlarmTimes).filter { it > now }.forEach { AlarmScheduler.scheduleExtra(context, "reminder", item.id, item.name, item.note, it) }
                        }
                    }
                }.onSuccess { android.widget.Toast.makeText(context, restoreSuccessMessage, android.widget.Toast.LENGTH_LONG).show() }
                 .onFailure { android.widget.Toast.makeText(context, (if (languageChoice == "bn") "রিস্টোর ব্যর্থ: ${it.message}" else "Restore failed: ${it.message}"), android.widget.Toast.LENGTH_LONG).show() }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable {
            createBackup.launch("DateMate-backup-${java.time.LocalDate.now()}.json")
        }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Backup)
                Text(tr("Create local backup", "লোকাল ব্যাকআপ তৈরি"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Card(shape = RoundedCornerShape(22.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = LocalSurface.current), modifier = Modifier.fillMaxWidth().clickable {
            restoreBackup.launch(arrayOf("application/json", "text/json", "*/*"))
        }) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Restore)
                Text(tr("Restore from backup", "ব্যাকআপ পুনরুদ্ধার"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }

        Text(tr("Full ZIP backup", "সম্পূর্ণ ZIP ব্যাকআপ"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Text(tr("Includes all app records, calendar data and attached photos.", "অ্যাপের সব তথ্য, ক্যালেন্ডার ও সংযুক্ত ছবি এতে থাকবে।"), color = LocalNavy.current.copy(alpha = .7f), fontSize = 11.sp)
        Card(
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = LocalSurface.current),
            modifier = Modifier.fillMaxWidth().clickable { createZipBackup() }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Backup)
                Text(tr("Create full ZIP backup", "সম্পূর্ণ ZIP ব্যাকআপ তৈরি করুন"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Card(
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = LocalSurface.current),
            modifier = Modifier.fillMaxWidth().clickable {
                zipRestorePicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
            }
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                SettingsIcon(Icons.Default.Restore)
                Text(tr("Restore full ZIP backup", "সম্পূর্ণ ZIP ব্যাকআপ রিস্টোর করুন"), color = LocalNavy.current, modifier = Modifier.padding(start = 12.dp))
            }
        }

        Text(tr("Appearance & Language", "থিম ও ভাষা"), color = Color(0xFF477763), fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp))
        Text(tr("Appearance", "অ্যাপের থিম"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = { onThemeChange("system") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (themeChoice == "system") Color(0xFF477763) else Color(0xFFE3F2EA),
                    contentColor = if (themeChoice == "system") Color.White else Color(0xFF477763)
                )
            ) { Text(tr("System", "সিস্টেম")) }

            Button(
                onClick = { onThemeChange("light") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (themeChoice == "light") Color(0xFF477763) else Color(0xFFE3F2EA),
                    contentColor = if (themeChoice == "light") Color.White else Color(0xFF477763)
                )
            ) { Text(tr("Light", "লাইট")) }
            Button(
                onClick = { onThemeChange("dark") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (themeChoice == "dark") Color(0xFF477763) else Color(0xFFE3F2EA),
                    contentColor = if (themeChoice == "dark") Color.White else Color(0xFF477763)
                )
            ) { Text(tr("Dark", "ডার্ক")) }
        }
        Text(tr("Language", "ভাষা"), color = LocalNavy.current, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onLanguageChange("en") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (languageChoice == "en") Color(0xFF477763) else Color(0xFFE3F2EA),
                    contentColor = if (languageChoice == "en") Color.White else Color(0xFF477763)
                )
            ) { Text("English") }
            Button(
                onClick = { onLanguageChange("bn") },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (languageChoice == "bn") Color(0xFF477763) else Color(0xFFE3F2EA),
                    contentColor = if (languageChoice == "bn") Color.White else Color(0xFF477763)
                )
            ) { Text("বাংলা") }
        }
        }
    }

    if (pendingZipRestoreUri != null) {
        AlertDialog(
            onDismissRequest = { pendingZipRestoreUri = null },
            title = { Text(tr("Replace current data?", "বর্তমান তথ্য প্রতিস্থাপন করবে?")) },
            text = {
                Text(tr(
                    "This replaces all current Medicine, Notes, Validity, Product Tracker, Calendar events, holidays, recurring events and attached photos. Theme and language may also change. Your current device alarm tone will be kept. This cannot be undone. Continue?",
                    "এতে Medicine, Notes, Validity, Product Tracker, Calendar ইভেন্ট, ছুটি, পুনরাবৃত্ত ইভেন্ট ও সংযুক্ত ছবিসহ বর্তমান তথ্য প্রতিস্থাপিত হবে। থিম ও ভাষা বদলাতে পারে। এই ডিভাইসের অ্যালার্ম টোন অপরিবর্তিত থাকবে। এটি ফিরিয়ে নেওয়া যাবে না। এগোবে?"
                ))
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingZipRestoreUri
                    pendingZipRestoreUri = null
                    if (uri != null) restoreZipBackup(uri)
                }) { Text(tr("Restore", "পুনরুদ্ধার")) }
            },
            dismissButton = {
                TextButton(onClick = { pendingZipRestoreUri = null }) { Text(tr("Cancel", "বাতিল")) }
            }
        )
    }

    if (privacyOpen) AlertDialog(
        onDismissRequest = { privacyOpen = false },
        title = { Text(tr("Privacy information", "গোপনীয়তা তথ্য")) },
        text = { Text(tr("Your saved notes, validity records and reminders are stored locally on this device. This development build does not require an account. If backup or cloud features are added later, their data handling will be described separately.", "তোমার নোট, মেয়াদের তথ্য ও রিমাইন্ডার এই ডিভাইসেই সংরক্ষিত থাকে। এই সংস্করণে কোনো অ্যাকাউন্ট লাগে না। ব্যাকআপ ফাইল তুমি নিজে যেখানে রাখবে, তার নিরাপত্তার দায়িত্বও তোমার।")) },
        confirmButton = { TextButton(onClick = { privacyOpen = false }) { Text(tr("Close", "বন্ধ")) } }
    )
}


private enum class Move2048 { LEFT, RIGHT, UP, DOWN }

private fun merge2048Line(values: List<Int>): Pair<List<Int>, Int> {
    val compact = values.filter { it != 0 }.toMutableList()
    val result = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < compact.size) {
        if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
            val merged = compact[i] * 2
            result.add(merged); gained += merged; i += 2
        } else {
            result.add(compact[i]); i++
        }
    }
    while (result.size < 4) result.add(0)
    return result to gained
}

private fun move2048(board: List<Int>, direction: Move2048): Pair<List<Int>, Int> {
    val out = MutableList(16) { 0 }
    var score = 0
    for (line in 0..3) {
        val indexes = when (direction) {
            Move2048.LEFT -> (0..3).map { line * 4 + it }
            Move2048.RIGHT -> (3 downTo 0).map { line * 4 + it }
            Move2048.UP -> (0..3).map { it * 4 + line }
            Move2048.DOWN -> (3 downTo 0).map { it * 4 + line }
        }
        val merged = merge2048Line(indexes.map { board[it] })
        score += merged.second
        indexes.forEachIndexed { i, index -> out[index] = merged.first[i] }
    }
    return out to score
}

private fun add2048Tile(board: List<Int>): List<Int> {
    val empty = board.indices.filter { board[it] == 0 }
    if (empty.isEmpty()) return board
    val index = empty.random()
    return board.toMutableList().also { it[index] = if ((0..9).random() == 0) 4 else 2 }
}

private data class VibrantGameItem(
    val id: String, val titleEn: String, val titleBn: String,
    val tagEn: String, val tagBn: String, val badgeText: String,
    val gradientColors: List<Color>, val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val isFeatured: Boolean = false
)

@Composable
private fun GamesScreen(onBack: () -> Unit, onMenu: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("datemate_games", android.content.Context.MODE_PRIVATE) }
    var game by remember { mutableStateOf("Tic Tac Toe") }
    var selectedGame by remember { mutableStateOf<String?>(null) }
        
    var showLudoSetup by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedGame != null && !showLudoSetup) {
        selectedGame = null
    }
    var selectedLudoMode by remember { mutableStateOf<String?>(null) }
    var computerMode by remember { mutableStateOf(true) }
    var cells by remember { mutableStateOf(List(9) { "" }) }
    var status by remember { mutableStateOf("Your turn: X") }
    var xWins by remember { mutableIntStateOf(prefs.getInt("xWins", 0)) }
    var oWins by remember { mutableIntStateOf(prefs.getInt("oWins", 0)) }
    var draws by remember { mutableIntStateOf(prefs.getInt("draws", 0)) }
    var board by remember { mutableStateOf(add2048Tile(add2048Tile(List(16) { 0 }))) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(prefs.getInt("best2048", 0)) }
    val wins = listOf(listOf(0,1,2), listOf(3,4,5), listOf(6,7,8), listOf(0,3,6), listOf(1,4,7), listOf(2,5,8), listOf(0,4,8), listOf(2,4,6))

    fun winnerOf(state: List<String>): String? = listOf("X", "O").firstOrNull { mark -> wins.any { line -> line.all { state[it] == mark } } }
    fun finishTicTacToe(state: List<String>) {
        val winner = winnerOf(state)
        when {
            winner != null -> {
                status = "$winner wins!"
                if (winner == "X") { xWins++; prefs.edit().putInt("xWins", xWins).apply() }
                else { oWins++; prefs.edit().putInt("oWins", oWins).apply() }
            }
            state.all { it.isNotEmpty() } -> { status = "Draw!"; draws++; prefs.edit().putInt("draws", draws).apply() }
            else -> status = "Your turn: X"
        }
    }
    fun computerMove(state: List<String>): List<String> {
        val empty = state.indices.filter { state[it].isEmpty() }
        if (empty.isEmpty()) return state
        fun winningMove(mark: String): Int? = empty.firstOrNull { index ->
            val test = state.toMutableList().also { it[index] = mark }
            wins.any { line -> line.all { test[it] == mark } }
        }
        val choice = winningMove("O") ?: winningMove("X") ?: if (state[4].isEmpty()) 4 else
            listOf(0,2,6,8).firstOrNull { state[it].isEmpty() } ?: empty.first()
        return state.toMutableList().also { it[choice] = "O" }
    }
    fun reset2048() { board = add2048Tile(add2048Tile(List(16) { 0 })); score = 0 }
    fun play2048(direction: Move2048) {
        val moved = move2048(board, direction)
        if (moved.first != board) {
            board = add2048Tile(moved.first)
            score += moved.second
            if (score > best) { best = score; prefs.edit().putInt("best2048", best).apply() }
        }
    }

    val statusLabel = when (status) {
        "Your turn: X" -> tr("Your turn: X", "তোমার চাল: X")
        "Your turn: O" -> tr("Your turn: O", "তোমার চাল: O")
        "X wins!" -> tr("X wins!", "X জিতেছে!")
        "O wins!" -> tr("O wins!", "O জিতেছে!")
        "Draw!" -> tr("Draw!", "ড্র!")
        else -> status
    }
    Column(
        Modifier.fillMaxSize().padding(if (selectedGame == "Ludo") 4.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (selectedGame == null) {
            val arcadeGames = listOf(
                    VibrantGameItem("Ludo", "Ludo Royale", "লুডু রয়্যাল", "2-4 Players • Board", "২-৪ প্লেয়ার • বোর্ড", tr("HOT", "জনপ্রিয়"), listOf(Color(0xFF2563EB), Color(0xFF06B6D4)), Icons.Default.Casino, true),
                    VibrantGameItem("Tic Tac Toe", "Tic Tac Toe", "টিক ট্যাক টো", "1v1 Fast Duel", "১ বনাম ১ চ্যালেঞ্জ", tr("Wins: $xWins", "জয়: $xWins"), listOf(Color(0xFFDB2777), Color(0xFF9333EA)), Icons.Default.GridOn),
                    VibrantGameItem("Call Bridge", "Call Bridge", "কল ব্রীজ", "VIP Cards • 4P QR", "ভিআইপি কার্ড • ৪ প্লেয়ার", tr("NEW", "নতুন"), listOf(Color(0xFF059669), Color(0xFF064E3B)), Icons.Default.Style),
                    VibrantGameItem("Chess", "Royal Chess", "রয়্যাল দাবা", "2D Pro • 2P QR", "২ডি প্রো • ২ প্লেয়ার", tr("PRO", "প্রো"), listOf(Color(0xFF10B981), Color(0xFF047857)), Icons.Default.EmojiEvents),
                    VibrantGameItem("2048", "2048 Blaze", "২০৪৮ ব্লেজ", "Number Puzzle", "নাম্বার পাজল", tr("Best: $best", "সেরা: $best"), listOf(Color(0xFFEA580C), Color(0xFFF59E0B)), Icons.Default.Extension)
                )
            val featuredGame = arcadeGames.firstOrNull { it.isFeatured } ?: arcadeGames.first()
            val gridGames = arcadeGames.filter { it.id != featuredGame.id }
            Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF9333EA), Color(0xFFEC4899)))).padding(horizontal = 12.dp, vertical = 14.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.width(84.dp)) { TextButton(onClick = onBack) { Text(if (LocalLanguage.current == "bn") "⌂ হোম" else "⌂ Home", color = Color.White, fontWeight = FontWeight.Bold) } }
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.SportsEsports, contentDescription = null, tint = Color(0xFFFDE047), modifier = Modifier.size(15.dp))
                                        Text("DateMate", color = Color(0xFFFDE047), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Text("ARCADE ZONE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                }
                                Box(Modifier.width(84.dp), contentAlignment = Alignment.CenterEnd) { IconButton(onClick = onMenu) { Icon(Icons.Default.MoreVert, contentDescription = tr("More options", "আরও অপশন"), tint = Color.White) } }
                            }
                            Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, start = 6.dp, end = 6.dp).background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(text = tr("🏆 Wins: $xWins", "🏆 মোট জয়: $xWins"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = tr("🔥 Best 2048: $best", "🔥 সেরা ২০৪৮: $best"), color = Color(0xFFFDE047), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                Card(onClick = { selectedGame = featuredGame.id }, modifier = Modifier.fillMaxWidth().height(170.dp), shape = RoundedCornerShape(26.dp), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                    Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(featuredGame.gradientColors)).padding(20.dp)) {
                        Icon(imageVector = featuredGame.icon, contentDescription = null, tint = Color.White.copy(alpha = 0.18f), modifier = Modifier.size(135.dp).align(Alignment.CenterEnd))
                        Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) { Text(text = "★ " + featuredGame.badgeText, color = Color(0xFF1E1B4B), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)) }
                            Column {
                                Text(text = tr(featuredGame.titleEn, featuredGame.titleBn), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                                Text(text = tr(featuredGame.tagEn, featuredGame.tagBn), color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Button(onClick = { selectedGame = featuredGame.id }, colors = ButtonDefaults.buttonColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp)) {
                                Text(text = tr("PLAY NOW ▶", "এখনই খেলুন ▶"), color = featuredGame.gradientColors.first(), fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp, start = 4.dp, end = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = tr("🎮 Choose Your Game", "🎮 গেম বেছে নিন"), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = LocalNavy.current)
                    Surface(color = LocalBlue.current.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) { Text(text = tr("${arcadeGames.size} Games", "${arcadeGames.size}টি গেম"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LocalBlue.current, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) }
                }
                gridGames.chunked(2).forEach { rowGames ->
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowGames.forEach { item ->
                            Card(onClick = { selectedGame = item.id }, modifier = Modifier.weight(1f).height(160.dp), shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)) {
                                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(item.gradientColors)).padding(16.dp)) {
                                    Surface(color = Color.Black.copy(alpha = 0.25f), shape = RoundedCornerShape(50), modifier = Modifier.align(Alignment.TopEnd)) { Text(text = item.badgeText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)) }
                                    Box(modifier = Modifier.size(46.dp).background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(15.dp)).align(Alignment.TopStart), contentAlignment = Alignment.Center) { Icon(imageVector = item.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) }
                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(text = tr(item.titleEn, item.titleBn), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                        Text(text = tr(item.tagEn, item.tagBn), color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                        if (rowGames.size == 1) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        } else {
            val gameTitle = when (selectedGame) {
                "Tic Tac Toe" -> tr("Tic Tac Toe", "টিক ট্যাক টো")
                "2048" -> "2048"
                else -> tr("DateMate Ludu", "DateMate লুডু")
            }
            if (selectedGame != "Tic Tac Toe") {
Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.width(88.dp)) {
                    TextButton(
                            onClick = {
                                if (selectedGame == "Ludo" && showLudoSetup) {
                                    showLudoSetup = false
                                } else {
                                    selectedGame = null
                                }
                            }
                        ) {
                        Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back")
                    }
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(gameTitle, color = LocalNavy.current, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.width(88.dp))
            }
                }
                if (selectedGame == "Tic Tac Toe") {
            var gridSize by remember { mutableIntStateOf(3) }
            var tttCells by remember(gridSize) { mutableStateOf(List(gridSize * gridSize) { "" }) }
            var tttTurn by remember(gridSize) { mutableStateOf("X") }
            var tttResult by remember(gridSize) { mutableStateOf<String?>(null) }
            var winLine by remember(gridSize) { mutableStateOf<List<Int>>(emptyList()) }

            fun checkTttWinner(boardState: List<String>, size: Int): Pair<String, List<Int>>? {
                val target = if (size == 5) 4 else size
                val lines = mutableListOf<List<Int>>()
                for (r in 0 until size) {
                    for (c in 0..(size - target)) lines.add((0 until target).map { r * size + c + it })
                }
                for (c in 0 until size) {
                    for (r in 0..(size - target)) lines.add((0 until target).map { (r + it) * size + c })
                }
                for (r in 0..(size - target)) {
                    for (c in 0..(size - target)) {
                        lines.add((0 until target).map { (r + it) * size + (c + it) })
                        lines.add((0 until target).map { (r + it) * size + (c + target - 1 - it) })
                    }
                }
                for (line in lines) {
                    val first = boardState[line[0]]
                    if (first.isNotEmpty() && line.all { boardState[it] == first }) return first to line
                }
                return null
            }

            fun aiPickMove(boardState: List<String>, size: Int): Int {
                val empty = boardState.indices.filter { boardState[it].isEmpty() }
                if (empty.isEmpty()) return -1
                for (idx in empty) {
                    val test = boardState.toMutableList().also { it[idx] = "O" }
                    if (checkTttWinner(test, size)?.first == "O") return idx
                }
                for (idx in empty) {
                    val test = boardState.toMutableList().also { it[idx] = "X" }
                    if (checkTttWinner(test, size)?.first == "X") return idx
                }
                val center = (size * size) / 2
                if (boardState[center].isEmpty()) return center
                return empty.random()
            }

            fun resetTtt() {
                tttCells = List(gridSize * gridSize) { "" }
                tttTurn = "X"
                tttResult = null
                winLine = emptyList()
            }

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        .background(Color(0xFF1E3A8A), RoundedCornerShape(24.dp))
                        .padding(bottom = 5.dp)
                        .background(Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF2563EB))), RoundedCornerShape(24.dp))
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(82.dp)) {
                            TextButton(onClick = { selectedGame = null }) {
                                Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) {
                                Text("DateMate", color = Color(0xFF1E3A8A), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                            Text("TIC TAC TOE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 2.dp))
                            Text(tr("Play • Challenge • Enjoy", "খেলো • চ্যালেঞ্জ নাও • আনন্দ করো"), color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                        Box(Modifier.width(82.dp), contentAlignment = Alignment.CenterEnd) {
                            IconButton(onClick = { resetTtt() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("X", tr("YOU (X): $xWins", "তুমি (X): $xWins"), Color(0xFFEF4444) to Color(0xFF991B1B)),
                        Triple("O", if (computerMode) tr("BOT (O): $oWins", "বট (O): $oWins") else tr("P2 (O): $oWins", "প্লেয়ার ২: $oWins"), Color(0xFF06B6D4) to Color(0xFF155E75))
                    ).forEach { (mark, label, colors) ->
                        val active = tttTurn == mark && tttResult == null
                        Box(
                            modifier = Modifier.weight(1f)
                                .background(if (active) colors.second else Color(0xFFCBD5E1), RoundedCornerShape(16.dp))
                                .padding(bottom = 4.dp)
                                .background(if (active) colors.first else Color.White, RoundedCornerShape(16.dp))
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = if (active) Color.White else Color(0xFF334155), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3, 4, 5).forEach { sz ->
                            val sel = gridSize == sz
                            Box(
                                modifier = Modifier.clickable { gridSize = sz }
                                    .background(if (sel) Color(0xFFB45309) else Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                                    .padding(bottom = 3.dp)
                                    .background(if (sel) Color(0xFFF59E0B) else Color.White, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("${sz}x${sz}", color = if (sel) Color.White else Color(0xFF334155), fontWeight = FontWeight.Black, fontSize = 12.sp)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.clickable { computerMode = !computerMode; resetTtt() }
                            .background(Color(0xFF4338CA), RoundedCornerShape(12.dp))
                            .padding(bottom = 3.dp)
                            .background(Color(0xFF6366F1), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(if (computerMode) tr("🤖 VS Bot", "🤖 বট মোড") else tr("👥 2 Players", "👥 ২ প্লেয়ার"), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(26.dp))
                        .padding(bottom = 6.dp)
                        .background(Color(0xFF334155), RoundedCornerShape(26.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val cellSize = when (gridSize) { 3 -> 86.dp; 4 -> 64.dp; else -> 50.dp }
                    val markFont = when (gridSize) { 3 -> 34.sp; 4 -> 26.sp; else -> 20.sp }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        for (r in 0 until gridSize) {
                            Row {
                                for (c in 0 until gridSize) {
                                    val idx = r * gridSize + c
                                    val cellVal = tttCells[idx]
                                    val isWinCell = idx in winLine
                                    val baseShadow = when {
                                        isWinCell -> Color(0xFFB45309)
                                        cellVal == "X" -> Color(0xFFB91C1C)
                                        cellVal == "O" -> Color(0xFF0E7490)
                                        else -> Color(0xFF94A3B8)
                                    }
                                    val topColor = when {
                                        isWinCell -> Color(0xFFFDE047)
                                        cellVal == "X" -> Color(0xFFEF4444)
                                        cellVal == "O" -> Color(0xFF06B6D4)
                                        else -> Color.White
                                    }
                                    Box(
                                        modifier = Modifier.padding(4.dp).size(cellSize)
                                            .clickable(enabled = cellVal.isEmpty() && tttResult == null) {
                                                val next = tttCells.toMutableList().also { it[idx] = tttTurn }
                                                tttCells = next
                                                val win = checkTttWinner(next, gridSize)
                                                if (win != null) {
                                                    tttResult = win.first; winLine = win.second
                                                    if (win.first == "X") { xWins++; prefs.edit().putInt("xWins", xWins).apply() }
                                                    else { oWins++; prefs.edit().putInt("oWins", oWins).apply() }
                                                } else if (next.all { it.isNotEmpty() }) {
                                                    tttResult = "DRAW"; draws++; prefs.edit().putInt("draws", draws).apply()
                                                } else if (computerMode && tttTurn == "X") {
                                                    val aiIdx = aiPickMove(next, gridSize)
                                                    if (aiIdx != -1) {
                                                        val afterAi = next.toMutableList().also { it[aiIdx] = "O" }
                                                        tttCells = afterAi
                                                        val aiWin = checkTttWinner(afterAi, gridSize)
                                                        if (aiWin != null) {
                                                            tttResult = "O"; winLine = aiWin.second
                                                            oWins++; prefs.edit().putInt("oWins", oWins).apply()
                                                        } else if (afterAi.all { it.isNotEmpty() }) {
                                                            tttResult = "DRAW"; draws++; prefs.edit().putInt("draws", draws).apply()
                                                        }
                                                    }
                                                } else {
                                                    tttTurn = if (tttTurn == "X") "O" else "X"
                                                }
                                            }
                                            .background(baseShadow, RoundedCornerShape(16.dp))
                                            .padding(bottom = 5.dp)
                                            .background(topColor, RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cellVal,
                                            fontSize = markFont,
                                            fontWeight = FontWeight.Black,
                                            color = if (isWinCell) Color(0xFF1E1B4B) else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (tttResult != null) {
                        val isVictory = tttResult == "X" || (!computerMode && tttResult == "O")
                        val titleText = when {
                            tttResult == "DRAW" -> tr("🤝 IT'S A DRAW!", "🤝 খেলা ড্র হয়েছে!")
                            computerMode && tttResult == "X" -> tr("🏆 VICTORY!", "🏆 তুমি জিতেছ!")
                            computerMode && tttResult == "O" -> tr("😢 YOU LOST!", "😢 বট জিতে গেছে!")
                            else -> tr("🏆 PLAYER $tttResult WINS!", "🏆 প্লেয়ার $tttResult জিতেছে!")
                        }
                        val cardBg = when {
                            tttResult == "DRAW" -> listOf(Color(0xFF475569), Color(0xFF1E293B))
                            isVictory -> listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                            else -> listOf(Color(0xFFEF4444), Color(0xFF991B1B))
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                                .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                                .padding(bottom = 5.dp)
                                .background(Brush.verticalGradient(cardBg), RoundedCornerShape(24.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isVictory) "👑" else if (tttResult == "DRAW") "⚖️" else "💔", fontSize = 40.sp)
                                Text(titleText, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(top = 6.dp))
                                Text(tr("Draws: $draws", "মোট ড্র: $draws"), color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                                Button(
                                    onClick = { resetTtt() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(tr("PLAY AGAIN ▶", "আবার খেলুন ▶"), color = Color(0xFF1E1B4B), fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

                        } else if (selectedGame == "2048") {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            Column(modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color(0xFF9A3412), RoundedCornerShape(24.dp)).padding(bottom = 5.dp).background(Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))), RoundedCornerShape(24.dp)).padding(horizontal = 10.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(82.dp)) { TextButton(onClick = { selectedGame = null }) { Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) { Text("DateMate", color = Color(0xFF9A3412), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                            Text("2048 BLAZE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.width(82.dp), contentAlignment = Alignment.CenterEnd) { IconButton(onClick = { reset2048() }) { Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White) } }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Triple(tr("SCORE", "স্কোর"), score.toString(), Color(0xFF3B82F6) to Color(0xFF1D4ED8)), Triple(tr("BEST", "সেরা স্কোর"), best.toString(), Color(0xFFF59E0B) to Color(0xFFB45309))).forEach { (title, valStr, colors) ->
                        Box(modifier = Modifier.weight(1f).background(colors.second, RoundedCornerShape(16.dp)).padding(bottom = 4.dp).background(colors.first, RoundedCornerShape(16.dp)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(title, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(valStr, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.background(Color(0xFF431407), RoundedCornerShape(24.dp)).padding(bottom = 6.dp).background(Color(0xFF7C2D12), RoundedCornerShape(24.dp)).padding(10.dp).pointerInput(board) {
                    detectDragGestures(onDragStart = { dragX = 0f; dragY = 0f }, onDrag = { change, dragAmount -> change.consume(); dragX += dragAmount.x; dragY += dragAmount.y }, onDragEnd = {
                        if (kotlin.math.abs(dragX) > kotlin.math.abs(dragY)) { if (dragX > 30f) play2048(Move2048.RIGHT) else if (dragX < -30f) play2048(Move2048.LEFT) }
                        else { if (dragY > 30f) play2048(Move2048.DOWN) else if (dragY < -30f) play2048(Move2048.UP) }
                    })
                }, contentAlignment = Alignment.Center) {
                    Column {
                        for (r in 0..3) Row {
                            for (c in 0..3) {
                                val v = board[r * 4 + c]
                                val (topCol, botCol, txtCol) = when (v) {
                                    0 -> Triple(Color(0xFF9A3412), Color(0xFF7C2D12), Color.Transparent); 2 -> Triple(Color(0xFFFFFBEB), Color(0xFFCBD5E1), Color(0xFF1E293B)); 4 -> Triple(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF78350F)); 8 -> Triple(Color(0xFFFB923C), Color(0xFFC2410C), Color.White); 16 -> Triple(Color(0xFFF97316), Color(0xFF9A3412), Color.White); 32 -> Triple(Color(0xFFEF4444), Color(0xFF991B1B), Color.White); 64 -> Triple(Color(0xFFEC4899), Color(0xFF9D174D), Color.White); 128, 256, 512 -> Triple(Color(0xFFEAB308), Color(0xFFA16207), Color.White); else -> Triple(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color.White)
                                }
                                Box(modifier = Modifier.padding(4.dp).size(66.dp).background(botCol, RoundedCornerShape(14.dp)).padding(bottom = if (v == 0) 0.dp else 4.dp).background(topCol, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    if (v > 0) Text(v.toString(), color = txtCol, fontSize = if (v >= 1024) 16.sp else if (v >= 128) 19.sp else 22.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    listOf("←" to Move2048.LEFT, "↑" to Move2048.UP, "↓" to Move2048.DOWN, "→" to Move2048.RIGHT).forEach { (arrow, dir) ->
                        Box(modifier = Modifier.size(52.dp).clickable { play2048(dir) }.background(Color(0xFF1E3A8A), RoundedCornerShape(14.dp)).padding(bottom = 4.dp).background(Color(0xFF3B82F6), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Text(arrow, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black) }
                    }
                }
            }

        } else if (selectedGame == "Chess") {
            ChessHubFlow(onBack = { selectedGame = null }) { _ ->

            ChessScreen(onBack = { selectedGame = null }, isBn = LocalLanguage.current == "bn")
        
            }
        } else         if (selectedGame == "Ludo") {
            LudoHubFlow(onExitToArcade = { selectedGame = null })
} else if (selectedGame == "2048") {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            val noMovesLeft = board.none { it == 0 } && listOf(Move2048.LEFT, Move2048.RIGHT, Move2048.UP, Move2048.DOWN).all { move2048(board, it).first == board }
            Column(modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color(0xFF9A3412), RoundedCornerShape(24.dp)).padding(bottom = 5.dp).background(Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))), RoundedCornerShape(24.dp)).padding(horizontal = 10.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(82.dp)) { TextButton(onClick = { selectedGame = null }) { Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) { Text("DateMate", color = Color(0xFF9A3412), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                            Text("2048 BLAZE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.width(82.dp), contentAlignment = Alignment.CenterEnd) { IconButton(onClick = { reset2048() }) { Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White) } }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Triple(tr("SCORE", "স্কোর"), score.toString(), Color(0xFF3B82F6) to Color(0xFF1D4ED8)), Triple(tr("BEST", "সেরা স্কোর"), best.toString(), Color(0xFFF59E0B) to Color(0xFFB45309))).forEach { (title, valStr, colors) ->
                        Box(modifier = Modifier.weight(1f).background(colors.second, RoundedCornerShape(16.dp)).padding(bottom = 4.dp).background(colors.first, RoundedCornerShape(16.dp)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(title, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(valStr, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.background(Color(0xFF431407), RoundedCornerShape(24.dp)).padding(bottom = 6.dp).background(Color(0xFF7C2D12), RoundedCornerShape(24.dp)).padding(10.dp).pointerInput(board) {
                    detectDragGestures(onDragStart = { dragX = 0f; dragY = 0f }, onDrag = { change, dragAmount -> change.consume(); dragX += dragAmount.x; dragY += dragAmount.y }, onDragEnd = {
                        if (kotlin.math.abs(dragX) > kotlin.math.abs(dragY)) { if (dragX > 30f) play2048(Move2048.RIGHT) else if (dragX < -30f) play2048(Move2048.LEFT) }
                        else { if (dragY > 30f) play2048(Move2048.DOWN) else if (dragY < -30f) play2048(Move2048.UP) }
                    })
                }, contentAlignment = Alignment.Center) {
                    Column {
                        for (r in 0..3) Row {
                            for (c in 0..3) {
                                val v = board[r * 4 + c]
                                val (topCol, botCol, txtCol) = when (v) {
                                    0 -> Triple(Color(0xFF9A3412), Color(0xFF7C2D12), Color.Transparent); 2 -> Triple(Color(0xFFFFFBEB), Color(0xFFCBD5E1), Color(0xFF1E293B)); 4 -> Triple(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF78350F)); 8 -> Triple(Color(0xFFFB923C), Color(0xFFC2410C), Color.White); 16 -> Triple(Color(0xFFF97316), Color(0xFF9A3412), Color.White); 32 -> Triple(Color(0xFFEF4444), Color(0xFF991B1B), Color.White); 64 -> Triple(Color(0xFFEC4899), Color(0xFF9D174D), Color.White); 128, 256, 512 -> Triple(Color(0xFFEAB308), Color(0xFFA16207), Color.White); else -> Triple(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color.White)
                                }
                                Box(modifier = Modifier.padding(4.dp).size(66.dp).background(botCol, RoundedCornerShape(14.dp)).padding(bottom = if (v == 0) 0.dp else 4.dp).background(topCol, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    if (v > 0) Text(v.toString(), color = txtCol, fontSize = if (v >= 1024) 16.sp else if (v >= 128) 19.sp else 22.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    listOf("←" to Move2048.LEFT, "↑" to Move2048.UP, "↓" to Move2048.DOWN, "→" to Move2048.RIGHT).forEach { (arrow, dir) ->
                        Box(modifier = Modifier.size(52.dp).clickable { play2048(dir) }.background(Color(0xFF1E3A8A), RoundedCornerShape(14.dp)).padding(bottom = 4.dp).background(Color(0xFF3B82F6), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Text(arrow, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black) }
                    }
                }
            }

        } else if (selectedGame == "Chess") {
            ChessScreen(onBack = { selectedGame = null }, isBn = LocalLanguage.current == "bn")
        } else         if (selectedGame == "Ludo") {
            LudoHubFlow(onExitToArcade = { selectedGame = null })
} else if (selectedGame == "2048") {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            Column(modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color(0xFF9A3412), RoundedCornerShape(24.dp)).padding(bottom = 5.dp).background(Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))), RoundedCornerShape(24.dp)).padding(horizontal = 10.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(82.dp)) { TextButton(onClick = { selectedGame = null }) { Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) { Text("DateMate", color = Color(0xFF9A3412), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                            Text("2048 BLAZE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.width(82.dp), contentAlignment = Alignment.CenterEnd) { IconButton(onClick = { reset2048() }) { Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White) } }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Triple(tr("SCORE", "স্কোর"), score.toString(), Color(0xFF3B82F6) to Color(0xFF1D4ED8)), Triple(tr("BEST", "সেরা স্কোর"), best.toString(), Color(0xFFF59E0B) to Color(0xFFB45309))).forEach { (title, valStr, colors) ->
                        Box(modifier = Modifier.weight(1f).background(colors.second, RoundedCornerShape(16.dp)).padding(bottom = 4.dp).background(colors.first, RoundedCornerShape(16.dp)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(title, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(valStr, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.background(Color(0xFF431407), RoundedCornerShape(24.dp)).padding(bottom = 6.dp).background(Color(0xFF7C2D12), RoundedCornerShape(24.dp)).padding(10.dp).pointerInput(board) {
                    detectDragGestures(onDragStart = { dragX = 0f; dragY = 0f }, onDrag = { change, dragAmount -> change.consume(); dragX += dragAmount.x; dragY += dragAmount.y }, onDragEnd = {
                        if (kotlin.math.abs(dragX) > kotlin.math.abs(dragY)) { if (dragX > 30f) play2048(Move2048.RIGHT) else if (dragX < -30f) play2048(Move2048.LEFT) }
                        else { if (dragY > 30f) play2048(Move2048.DOWN) else if (dragY < -30f) play2048(Move2048.UP) }
                    })
                }, contentAlignment = Alignment.Center) {
                    Column {
                        for (r in 0..3) Row {
                            for (c in 0..3) {
                                val v = board[r * 4 + c]
                                val (topCol, botCol, txtCol) = when (v) {
                                    0 -> Triple(Color(0xFF9A3412), Color(0xFF7C2D12), Color.Transparent); 2 -> Triple(Color(0xFFFFFBEB), Color(0xFFCBD5E1), Color(0xFF1E293B)); 4 -> Triple(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF78350F)); 8 -> Triple(Color(0xFFFB923C), Color(0xFFC2410C), Color.White); 16 -> Triple(Color(0xFFF97316), Color(0xFF9A3412), Color.White); 32 -> Triple(Color(0xFFEF4444), Color(0xFF991B1B), Color.White); 64 -> Triple(Color(0xFFEC4899), Color(0xFF9D174D), Color.White); 128, 256, 512 -> Triple(Color(0xFFEAB308), Color(0xFFA16207), Color.White); else -> Triple(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color.White)
                                }
                                Box(modifier = Modifier.padding(4.dp).size(66.dp).background(botCol, RoundedCornerShape(14.dp)).padding(bottom = if (v == 0) 0.dp else 4.dp).background(topCol, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    if (v > 0) Text(v.toString(), color = txtCol, fontSize = if (v >= 1024) 16.sp else if (v >= 128) 19.sp else 22.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    listOf("←" to Move2048.LEFT, "↑" to Move2048.UP, "↓" to Move2048.DOWN, "→" to Move2048.RIGHT).forEach { (arrow, dir) ->
                        Box(modifier = Modifier.size(52.dp).clickable { play2048(dir) }.background(Color(0xFF1E3A8A), RoundedCornerShape(14.dp)).padding(bottom = 4.dp).background(Color(0xFF3B82F6), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Text(arrow, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black) }
                    }
                }
            }

        } else if (selectedGame == "Chess") {
            ChessScreen(onBack = { selectedGame = null }, isBn = LocalLanguage.current == "bn")
        } else         if (selectedGame == "Ludo") {
            LudoHubFlow(onExitToArcade = { selectedGame = null })
} else if (selectedGame == "2048") {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }
            val noMovesLeft = board.none { it == 0 } && listOf(Move2048.LEFT, Move2048.RIGHT, Move2048.UP, Move2048.DOWN).all { move2048(board, it).first == board }
            Column(modifier = Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).background(Color(0xFF9A3412), RoundedCornerShape(24.dp)).padding(bottom = 5.dp).background(Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))), RoundedCornerShape(24.dp)).padding(horizontal = 10.dp, vertical = 12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(82.dp)) { TextButton(onClick = { selectedGame = null }) { Text(if (LocalLanguage.current == "bn") "← ফিরে যাও" else "← Back", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) } }
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(color = Color(0xFFFDE047), shape = RoundedCornerShape(50)) { Text("DateMate", color = Color(0xFF9A3412), fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                            Text("2048 BLAZE", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.width(82.dp), contentAlignment = Alignment.CenterEnd) { IconButton(onClick = { reset2048() }) { Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White) } }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Triple(tr("SCORE", "স্কোর"), score.toString(), Color(0xFF3B82F6) to Color(0xFF1D4ED8)), Triple(tr("BEST", "সেরা স্কোর"), best.toString(), Color(0xFFF59E0B) to Color(0xFFB45309))).forEach { (title, valStr, colors) ->
                        Box(modifier = Modifier.weight(1f).background(colors.second, RoundedCornerShape(16.dp)).padding(bottom = 4.dp).background(colors.first, RoundedCornerShape(16.dp)).padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(title, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(valStr, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
                Box(modifier = Modifier.background(Color(0xFF431407), RoundedCornerShape(24.dp)).padding(bottom = 6.dp).background(Color(0xFF7C2D12), RoundedCornerShape(24.dp)).padding(10.dp).pointerInput(board) {
                    detectDragGestures(onDragStart = { dragX = 0f; dragY = 0f }, onDrag = { change, dragAmount -> change.consume(); dragX += dragAmount.x; dragY += dragAmount.y }, onDragEnd = {
                        if (kotlin.math.abs(dragX) > kotlin.math.abs(dragY)) { if (dragX > 30f) play2048(Move2048.RIGHT) else if (dragX < -30f) play2048(Move2048.LEFT) }
                        else { if (dragY > 30f) play2048(Move2048.DOWN) else if (dragY < -30f) play2048(Move2048.UP) }
                    })
                }, contentAlignment = Alignment.Center) {
                    Column {
                        for (r in 0..3) Row {
                            for (c in 0..3) {
                                val v = board[r * 4 + c]
                                val (topCol, botCol, txtCol) = when (v) {
                                    0 -> Triple(Color(0xFF9A3412), Color(0xFF7C2D12), Color.Transparent); 2 -> Triple(Color(0xFFFFFBEB), Color(0xFFCBD5E1), Color(0xFF1E293B)); 4 -> Triple(Color(0xFFFEF3C7), Color(0xFFFCD34D), Color(0xFF78350F)); 8 -> Triple(Color(0xFFFB923C), Color(0xFFC2410C), Color.White); 16 -> Triple(Color(0xFFF97316), Color(0xFF9A3412), Color.White); 32 -> Triple(Color(0xFFEF4444), Color(0xFF991B1B), Color.White); 64 -> Triple(Color(0xFFEC4899), Color(0xFF9D174D), Color.White); 128, 256, 512 -> Triple(Color(0xFFEAB308), Color(0xFFA16207), Color.White); else -> Triple(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color.White)
                                }
                                Box(modifier = Modifier.padding(4.dp).size(66.dp).background(botCol, RoundedCornerShape(14.dp)).padding(bottom = if (v == 0) 0.dp else 4.dp).background(topCol, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                                    if (v > 0) Text(v.toString(), color = txtCol, fontSize = if (v >= 1024) 16.sp else if (v >= 128) 19.sp else 22.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    listOf("←" to Move2048.LEFT, "↑" to Move2048.UP, "↓" to Move2048.DOWN, "→" to Move2048.RIGHT).forEach { (arrow, dir) ->
                        Box(modifier = Modifier.size(52.dp).clickable { play2048(dir) }.background(Color(0xFF1E3A8A), RoundedCornerShape(14.dp)).padding(bottom = 4.dp).background(Color(0xFF3B82F6), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Text(arrow, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black) }
                    }
                }
            }

        } else if (selectedGame == "Chess") {
            ChessScreen(onBack = { selectedGame = null }, isBn = LocalLanguage.current == "bn")
        } else         if (selectedGame == "Ludo") {
            LudoHubFlow(onExitToArcade = { selectedGame = null })
} else if (false) {
            LudoHubFlow(onExitToArcade = { selectedGame = null })
}
    }
}




}
@Composable
private fun DayCycleScreen(
    weather: CurrentWeather?,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var timeOffsetHours by remember { mutableFloatStateOf(0f) }

    var realNow by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            realNow = LocalDateTime.now()
            kotlinx.coroutines.delay(1000)
        }
    }

    val now = remember(realNow, timeOffsetHours) {
        realNow.plusMinutes((timeOffsetHours * 60).toLong())
    }

    val sunrise = weather?.sunrise ?: LocalTime.of(6, 0)
    val sunset = weather?.sunset ?: LocalTime.of(18, 0)
    val currentTime = now.toLocalTime()
    val isDay = !currentTime.isBefore(sunrise) && currentTime.isBefore(sunset)

    val targetGlowColor = when (selectedTab) {
        0 -> if (isDay) Color(0xFFF59E0B) else Color(0xFF4F46E5)
        1 -> Color(0xFF06B6D4)
        else -> Color(0xFF10B981)
    }
    val animatedGlow by androidx.compose.animation.animateColorAsState(
        targetValue = targetGlowColor,
        animationSpec = androidx.compose.animation.core.tween(700),
        label = "glowColor"
    )
    val bgTop = Color(0xFF070B14)
    val bgBottom = Color(0xFF0D1424)
    val cycleStart: LocalDateTime
    val cycleEnd: LocalDateTime
    val cycleHeading: String

    if (isDay) {
        cycleStart = LocalDateTime.of(now.toLocalDate(), sunrise)
        cycleEnd = LocalDateTime.of(now.toLocalDate(), sunset)
        cycleHeading = tr("The Day Cycle", "দিনের চক্র")
    } else if (!currentTime.isBefore(sunset)) {
        cycleStart = LocalDateTime.of(now.toLocalDate(), sunset)
        cycleEnd = LocalDateTime.of(now.toLocalDate().plusDays(1), sunrise)
        cycleHeading = tr("The Night Cycle", "রাতের চক্র")
        } else {
        cycleStart = LocalDateTime.of(now.toLocalDate().minusDays(1), sunset)
        cycleEnd = LocalDateTime.of(now.toLocalDate(), sunrise)
        cycleHeading = tr("The Night Cycle", "রাতের চক্র")
    }

    fun progress(start: LocalDateTime, end: LocalDateTime): Float {
        val total = ChronoUnit.SECONDS.between(start, end).coerceAtLeast(1)
        val elapsed = ChronoUnit.SECONDS.between(start, now).coerceIn(0, total)
        return elapsed.toFloat() / total.toFloat()
    }

    val cycleProgress = progress(cycleStart, cycleEnd)
    val elapsedPercent = (cycleProgress * 100).toInt()
    val remainingPercent = 100 - elapsedPercent
    val remainingMinutes = ChronoUnit.MINUTES.between(now, cycleEnd).coerceAtLeast(0)

    val moonEpoch = LocalDateTime.of(2000, 1, 6, 18, 14)
    val moonDays = ChronoUnit.SECONDS.between(moonEpoch, now).toDouble() / 86400.0
    val synodicMonth = 29.530588853
    val moonPhase = ((moonDays / synodicMonth) % 1.0 + 1.0) % 1.0
    val illumination = ((1.0 - kotlin.math.cos(2.0 * Math.PI * moonPhase)) / 2.0 * 100).toInt()
    val daysToFullMoon = if (moonPhase <= 0.5) ((0.5 - moonPhase) * synodicMonth).toInt() else ((1.5 - moonPhase) * synodicMonth).toInt()

    val moonName = when {
        moonPhase < 0.03 || moonPhase >= 0.97 -> tr("New Moon", "অমাবস্যা")
        moonPhase < 0.22 -> tr("Waxing Crescent", "শুক্লপক্ষের বাঁকা চাঁদ")
        moonPhase < 0.28 -> tr("First Quarter", "প্রথম অর্ধচন্দ্র")
        moonPhase < 0.47 -> tr("Waxing Gibbous", "শুক্লপক্ষের প্রায় পূর্ণ চাঁদ")
        moonPhase < 0.53 -> tr("Full Moon", "পূর্ণিমা")
        moonPhase < 0.72 -> tr("Waning Gibbous", "কৃষ্ণপক্ষের প্রায় পূর্ণ চাঁদ")
        moonPhase < 0.78 -> tr("Last Quarter", "শেষ অর্ধচন্দ্র")
        else -> tr("Waning Crescent", "কৃষ্ণপক্ষের বাঁকা চাঁদ")
    }
    val weekStart = now.toLocalDate().with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).atStartOfDay()
    val weekProgress = progress(weekStart, weekStart.plusWeeks(1))
    val monthStart = now.toLocalDate().withDayOfMonth(1).atStartOfDay()
    val monthProgress = progress(monthStart, monthStart.plusMonths(1))
    val yearStart = LocalDate.of(now.year, 1, 1).atStartOfDay()
    val yearProgress = progress(yearStart, yearStart.plusYears(1))

    val season = when (now.monthValue) {
        12, 1 -> tr("Winter", "শীতকাল")
        2, 3 -> tr("Spring", "বসন্তকাল")
        4, 5 -> tr("Summer", "গ্রীষ্মকাল")
        6, 7 -> tr("Monsoon", "বর্ষাকাল")
        8, 9 -> tr("Autumn", "শরৎকাল")
        else -> tr("Late Autumn", "হেমন্তকাল")
    }
    val seasonDesc = when (now.monthValue) {
        12, 1 -> tr("Cool, crisp air with golden morning mist", "হিমেল হাওয়া ও সোনালি ভোরের কুয়াশা")
        2, 3 -> tr("Pleasant breeze and blooming nature", "ফুরফুরে বাতাস ও প্রকৃতিতে নতুন সাজ")
        4, 5 -> tr("Warm sunshine and tropical afternoons", "উজ্জ্বল রোদ ও উষ্ণ দুপুর")
        6, 7 -> tr("Refreshing rain clouds and lush greenery", "স্নিগ্ধ বৃষ্টির ছোঁয়া ও সবুজ প্রকৃতি")
        8, 9 -> tr("Clear blue skies with floating white clouds", "নীল আকাশে সাদা মেঘের ভেলা")
        else -> tr("Mild dew drops and calm golden evenings", "হালকা শিশির ও শান্ত সোনালি সন্ধ্যা")
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    var rawHeading by remember { mutableFloatStateOf(154f) }
    var compassAvailable by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val manager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as android.hardware.SensorManager
        val sensor = manager.getDefaultSensor(android.hardware.Sensor.TYPE_ROTATION_VECTOR)
        compassAvailable = sensor != null

        val listener = object : android.hardware.SensorEventListener {
            override fun onSensorChanged(event: android.hardware.SensorEvent) {
                val matrix = FloatArray(9)
                val orientation = FloatArray(3)
                android.hardware.SensorManager.getRotationMatrixFromVector(matrix, event.values)
                android.hardware.SensorManager.getOrientation(matrix, orientation)
                rawHeading = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: android.hardware.Sensor?, accuracy: Int) {}
        }

        if (sensor != null) manager.registerListener(listener, sensor, android.hardware.SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }

    val smoothHeading by androidx.compose.animation.core.animateFloatAsState(
        targetValue = rawHeading,
        animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.75f, stiffness = 120f),
        label = "compassHeading"
    )

    val directionLabel = when {
        smoothHeading >= 337.5f || smoothHeading < 22.5f -> tr("N", "উত্তর")
        smoothHeading < 67.5f -> tr("NE", "উত্তর-পূর্ব")
        smoothHeading < 112.5f -> tr("E", "পূর্ব")
        smoothHeading < 157.5f -> tr("SE", "দক্ষিণ-পূর্ব")
        smoothHeading < 202.5f -> tr("S", "দক্ষিণ")
        smoothHeading < 247.5f -> tr("SW", "দক্ষিণ-পশ্চিম")
        smoothHeading < 292.5f -> tr("W", "পশ্চিম")
        else -> tr("NW", "উত্তর-পশ্চিম")
    }
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "stars")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(androidx.compose.animation.core.tween(2400), androidx.compose.animation.core.RepeatMode.Reverse),
        label = "starPulse"
    )
    val stars = remember { List(45) { Triple(kotlin.random.Random.nextFloat(), kotlin.random.Random.nextFloat() * 0.65f, kotlin.random.Random.nextFloat() * 2.2f + 0.8f) } }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a") }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy") }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(bgTop, bgBottom)))) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(listOf(animatedGlow.copy(alpha = 0.24f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.14f), radius = size.width * 0.95f),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.14f), radius = size.width * 0.95f
            )
            stars.forEachIndexed { idx, (xRatio, yRatio, radius) ->
                val alpha = if (idx % 2 == 0) starPulse else (1.3f - starPulse).coerceIn(0.2f, 1f)
                drawCircle(color = Color.White.copy(alpha = alpha * 0.55f), radius = radius, center = androidx.compose.ui.geometry.Offset(size.width * xRatio, size.height * yRatio))
            }
        }

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape).clickable { onBack() }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Text("← " + tr("Home", "হোম"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("DateMate", color = Color.White.copy(alpha = 0.9f), fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Box(modifier = Modifier.clip(CircleShape).background(animatedGlow.copy(alpha = 0.2f)).border(1.dp, animatedGlow.copy(alpha = 0.45f), CircleShape).padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(if (timeOffsetHours == 0f) tr("LIVE", "লাইভ") else now.format(timeFormatter), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Day & Night Cycle", "দিন ও রাতের চক্র"), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(now.format(dateFormatter), color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
            }

            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.06f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val tabs = listOf(tr("Cycle", "চক্র"), tr("Sky & Moon", "আকাশ ও চাঁদ"), tr("Time & Compass", "সময় ও কম্পাস"))
                tabs.forEachIndexed { index, title ->
                    val selected = selectedTab == index
                    Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (selected) animatedGlow.copy(alpha = 0.35f) else Color.Transparent).clickable { selectedTab = index }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(title, color = if (selected) Color.White else Color.White.copy(alpha = 0.55f), fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
            if (selectedTab == 0) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(cycleHeading.uppercase(), color = animatedGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$remainingMinutes", color = Color.White, fontSize = 54.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 54.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(tr("min left", "মিনিট বাকি"), color = Color.White.copy(alpha = 0.65f), fontSize = 16.sp, modifier = Modifier.padding(bottom = 10.dp))
                    }
                    Text(tr("$elapsedPercent% elapsed • $remainingPercent% remaining", "$elapsedPercent% অতিবাহিত • $remainingPercent% অবশিষ্ট"), color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    HorizonWaveCanvas(progress = cycleProgress, isDay = isDay, accentColor = animatedGlow)

                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.05f)).border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(18.dp)).padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tr("Time Travel Preview", "সময় পরিবর্তন প্রিভিউ"), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            if (timeOffsetHours != 0f) {
                                Text(tr("Reset", "রিসেট"), color = animatedGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { timeOffsetHours = 0f })
                            } else {
                                Text(now.format(timeFormatter), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                            }
                        }
                        Slider(value = timeOffsetHours, onValueChange = { timeOffsetHours = it }, valueRange = -12f..12f, colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = animatedGlow, inactiveTrackColor = Color.White.copy(alpha = 0.15f)))
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        EditorialStatItem(tr("Sunrise", "সূর্যোদয়"), sunrise.format(timeFormatter), Color(0xFFFBBF24))
                        Box(Modifier.width(1.dp).height(42.dp).background(Color.White.copy(alpha = 0.12f)))
                        EditorialStatItem(tr("Sunset", "সূর্যাস্ত"), sunset.format(timeFormatter), Color(0xFF818CF8))
                    }

                    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.7f), animatedGlow.copy(alpha = 0.15f)))).border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(tr("SEASON IN BANGLADESH", "বাংলাদেশের বর্তমান ঋতু"), color = animatedGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(season, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(seasonDesc, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }

                    Text(
                        text = if (isDay) tr("✦ Peak natural daylight supports focus and vitamin D synthesis.", "✦ দিনের প্রাকৃতিক আলো মনোযোগ ও কর্মশক্তি বাড়াতে সাহায্য করে।") else tr("✦ Night cycle active — ideal window for deep rest and recovery.", "✦ রাতের চক্র চলছে — শরীরের বিশ্রাম ও গভীর ঘুমের উপযুক্ত সময়।"),
                        color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
            if (selectedTab == 1) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    MoonPhaseVisual(phase = moonPhase.toFloat(), glowColor = animatedGlow)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(moonName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text(tr("$illumination% Illumination • Full Moon in $daysToFullMoon days", "$illumination% আলোকিত • পরবর্তী পূর্ণিমা $daysToFullMoon দিন পর"), color = animatedGlow, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    val morningGoldenEnd = sunrise.plusMinutes(47)
                    val eveningGoldenStart = sunset.minusMinutes(40)
                    val civilTwilightEnd = sunset.plusMinutes(34)

                    SkyMomentRow(tr("Morning Golden Hour", "সকালের গোল্ডেন আওয়ার"), "${sunrise.format(timeFormatter)} – ${morningGoldenEnd.format(timeFormatter)}", tr("Soft Warm Light", "কোমল সোনালি আলো"), Color(0xFFFBBF24))
                    SkyMomentRow(tr("Evening Golden Hour", "বিকেলের গোল্ডেন আওয়ার"), "${eveningGoldenStart.format(timeFormatter)} – ${sunset.format(timeFormatter)}", tr("Best for Photos", "ছবি তোলার সেরা সময়"), Color(0xFFF97316))
                    SkyMomentRow(tr("Civil Twilight (Approx.)", "সন্ধ্যা গোধূলি (আনুমানিক)"), "${sunset.format(timeFormatter)} – ${civilTwilightEnd.format(timeFormatter)}", tr("Blue Hour Horizon", "নীলাভ দিগন্তরেখা"), Color(0xFF38BDF8))

                    Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(animatedGlow.copy(alpha = 0.12f)).border(1.dp, animatedGlow.copy(alpha = 0.3f), RoundedCornerShape(16.dp)).padding(14.dp)) {
                        Text(tr("Pro Tip: During Golden Hour, low-angle sunlight creates soft shadows and warm skin tones without harsh glare.", "টিপস: গোল্ডেন আওয়ারে সূর্যের তির্যক আলোয় কোনো তীব্র ছায়া ছাড়াই চমৎকার উষ্ণ ও প্রাকৃতিক ছবি পাওয়া যায়।"), color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }
            if (selectedTab == 2) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(tr("TIME HORIZON", "সময়ের অগ্রগতি"), color = animatedGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        CircularTimeRing(tr("This Week", "এই সপ্তাহ"), weekProgress, Color(0xFF34D399))
                        CircularTimeRing(tr("This Month", "এই মাস"), monthProgress, Color(0xFF38BDF8))
                        CircularTimeRing(tr("This Year", "এই বছর"), yearProgress, Color(0xFFA78BFA))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Text(tr("ASTRO & SOLAR COMPASS", "অ্যাস্ট্রো ও সোলার কম্পাস"), color = animatedGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    UniqueAstroCompass(heading = smoothHeading, directionText = directionLabel, accentColor = animatedGlow)
                    Text(
                        text = if (compassAvailable) tr("Hold your phone flat • Gold dot indicates Qibla / West-Southwest (~277°)", "ফোনটি সমতলভাবে ধরুন • সোনালি বিন্দুটি কিবলার দিক (~২৭৭°) নির্দেশ করে") else tr("Compass sensor unavailable on this device (Showing preview angle)", "এই ডিভাইসে কম্পাস সেন্সর নেই (প্রিভিউ কোণ দেখানো হচ্ছে)"),
                        color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
@Composable
private fun EditorialStatItem(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(2.dp))
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun HorizonWaveCanvas(progress: Float, isDay: Boolean, accentColor: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxWidth().height(110.dp).padding(horizontal = 8.dp)) {
        val w = size.width; val h = size.height; val horizonY = h * 0.55f
        drawLine(color = Color.White.copy(alpha = 0.18f), start = androidx.compose.ui.geometry.Offset(0f, horizonY), end = androidx.compose.ui.geometry.Offset(w, horizonY), strokeWidth = 2f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
        val wavePath = androidx.compose.ui.graphics.Path()
        for (i in 0..100) {
            val t = i.toFloat() / 100f; val x = t * w
            val yOffset = kotlin.math.sin(t * Math.PI).toFloat() * (h * 0.4f)
            val y = if (isDay) horizonY - yOffset else horizonY + yOffset * 0.85f
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(path = wavePath, brush = Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.2f), accentColor, accentColor.copy(alpha = 0.2f))), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        val orbX = progress.coerceIn(0f, 1f) * w
        val orbOffset = kotlin.math.sin(progress.coerceIn(0f, 1f) * Math.PI).toFloat() * (h * 0.4f)
        val orbY = if (isDay) horizonY - orbOffset else horizonY + orbOffset * 0.85f
        drawCircle(color = accentColor.copy(alpha = 0.35f), radius = 18.dp.toPx(), center = androidx.compose.ui.geometry.Offset(orbX, orbY))
        drawCircle(color = if (isDay) Color(0xFFFDE047) else Color(0xFFE0E7FF), radius = 8.dp.toPx(), center = androidx.compose.ui.geometry.Offset(orbX, orbY))
    }
}

@Composable
private fun MoonPhaseVisual(phase: Float, glowColor: Color) {
    androidx.compose.foundation.Canvas(modifier = Modifier.size(110.dp)) {
        val radius = size.minDimension / 2.4f; val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        drawCircle(brush = Brush.radialGradient(listOf(glowColor.copy(alpha = 0.35f), Color.Transparent), center = center, radius = radius * 1.45f), center = center, radius = radius * 1.45f)
        drawCircle(color = Color(0xFF1E293B), radius = radius, center = center)
        drawArc(color = Color(0xFFFEF08A), startAngle = -90f, sweepAngle = if (phase <= 0.5f) 180f else -180f, useCenter = true, topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius), size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2))
        val innerScale = kotlin.math.abs(kotlin.math.cos(phase * 2.0 * Math.PI)).toFloat()
        drawOval(color = if (phase in 0.25f..0.75f) Color(0xFFFEF08A) else Color(0xFF1E293B), topLeft = androidx.compose.ui.geometry.Offset(center.x - radius * innerScale, center.y - radius), size = androidx.compose.ui.geometry.Size(radius * 2 * innerScale, radius * 2))
    }
}

@Composable
private fun SkyMomentRow(title: String, timeRange: String, tag: String, accent: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(timeRange, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
            }
        }
        Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
            Text(tag, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun CircularTimeRing(label: String, progress: Float, ringColor: Color) {
    val percent = (progress * 100).toInt()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 7.dp.toPx()
                drawArc(color = Color.White.copy(alpha = 0.1f), startAngle = 0f, sweepAngle = 360f, useCenter = false, style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                drawArc(color = ringColor, startAngle = -90f, sweepAngle = 360f * progress.coerceIn(0f, 1f), useCenter = false, style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            }
            Text("$percent%", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
@Composable
private fun UniqueAstroCompass(heading: Float, directionText: String, accentColor: Color) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(230.dp)) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2.15f; val innerRadius = outerRadius * 0.74f

            drawCircle(color = accentColor.copy(alpha = 0.18f), radius = outerRadius, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
            drawCircle(color = Color.White.copy(alpha = 0.08f), radius = innerRadius, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()))

            val pointerPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(center.x, center.y - outerRadius - 8.dp.toPx())
                lineTo(center.x - 6.dp.toPx(), center.y - outerRadius + 2.dp.toPx())
                lineTo(center.x + 6.dp.toPx(), center.y - outerRadius + 2.dp.toPx())
                close()
            }
            drawPath(pointerPath, color = Color.White)

            rotate(degrees = -heading, pivot = center) {
                for (deg in 0 until 360 step 5) {
                    val isMajor = deg % 30 == 0; val isCardinal = deg % 90 == 0
                    val tickLength = when { isCardinal -> 14.dp.toPx(); isMajor -> 9.dp.toPx(); else -> 4.dp.toPx() }
                    val tickColor = when { deg == 0 -> Color(0xFFEF4444); isMajor -> Color.White.copy(alpha = 0.75f); else -> Color.White.copy(alpha = 0.25f) }
                    val rad = Math.toRadians((deg - 90).toDouble())
                    val start = androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(rad).toFloat() * (outerRadius - tickLength), center.y + kotlin.math.sin(rad).toFloat() * (outerRadius - tickLength))
                    val end = androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(rad).toFloat() * outerRadius, center.y + kotlin.math.sin(rad).toFloat() * outerRadius)
                    drawLine(color = tickColor, start = start, end = end, strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
                val northNeedle = androidx.compose.ui.graphics.Path().apply { moveTo(center.x, center.y - innerRadius + 6.dp.toPx()); lineTo(center.x - 7.dp.toPx(), center.y); lineTo(center.x + 7.dp.toPx(), center.y); close() }
                drawPath(northNeedle, color = Color(0xFFEF4444))
                val southNeedle = androidx.compose.ui.graphics.Path().apply { moveTo(center.x, center.y + innerRadius - 6.dp.toPx()); lineTo(center.x - 7.dp.toPx(), center.y); lineTo(center.x + 7.dp.toPx(), center.y); close() }
                drawPath(southNeedle, color = Color.White.copy(alpha = 0.35f))
                val qiblaRad = Math.toRadians((277.0 - 90.0))
                val qiblaPos = androidx.compose.ui.geometry.Offset(center.x + kotlin.math.cos(qiblaRad).toFloat() * (outerRadius - 18.dp.toPx()), center.y + kotlin.math.sin(qiblaRad).toFloat() * (outerRadius - 18.dp.toPx()))
                drawCircle(color = Color(0xFFFBBF24), radius = 5.dp.toPx(), center = qiblaPos)
            }
            drawCircle(color = Color(0xFF0F172A), radius = 28.dp.toPx(), center = center)
            drawCircle(color = accentColor.copy(alpha = 0.5f), radius = 28.dp.toPx(), center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${heading.toInt()}°", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text(directionText, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}























