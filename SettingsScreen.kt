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
fun DateMateSettingsScreen(database: DateMateDatabase, themeChoice: String, onThemeChange: (String) -> Unit, languageChoice: String, onLanguageChange: (String) -> Unit, onBack: () -> Unit, onOpenAbout: () -> Unit, onOpenMedia: () -> Unit, onRestoreCalendarPrefs: (String, Boolean, Int) -> Unit) {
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
