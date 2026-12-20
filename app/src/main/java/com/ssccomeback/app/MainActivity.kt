package com.ssccomeback.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ssccomeback.app.alarm.NotificationHelper
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.ChapterProgress
import com.ssccomeback.app.model.MistakeItem
import com.ssccomeback.app.model.MockTestResult
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.model.RoutineBlock
import com.ssccomeback.app.model.StudyAlarm
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.model.TestPaperAsset
import com.ssccomeback.app.storage.OfflineStore
import com.ssccomeback.app.theme.AppColors
import com.ssccomeback.app.theme.SSCComebackTheme
import com.ssccomeback.app.ui.components.AuroraGlassBackground
import com.ssccomeback.app.ui.components.BootSplashOverlay
import com.ssccomeback.app.ui.screens.FitnessScreen
import com.ssccomeback.app.ui.screens.ForestAndRitualsScreen
import com.ssccomeback.app.ui.screens.HomeScreen
import com.ssccomeback.app.ui.screens.MethodsScreen
import com.ssccomeback.app.ui.screens.RevisionScreen
import com.ssccomeback.app.ui.screens.RoutineScreen
import com.ssccomeback.app.ui.screens.SettingsScreen
import com.ssccomeback.app.ui.screens.StudyScreen
import com.ssccomeback.app.ui.screens.TeacherScreen
import com.ssccomeback.app.ui.screens.TimerAndStatsScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private data class HydratedState(
    val todayKey: String,
    val settings: AppSettings,
    val progress: Map<String, ChapterProgress>,
    val revisions: List<RevisionTask>,
    val routineBlocks: List<RoutineBlock>,
    val studyAlarms: List<StudyAlarm>,
    val studySessions: List<StudySession>,
    val mistakes: List<MistakeItem>,
    val mockTests: List<MockTestResult>,
    val boardPapersSolved: Set<String>,
    val testPaperAssets: List<TestPaperAsset>,
    val ritualsDone: Set<String>
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SSCComebackTheme {
                // Lazy store instance so Frame 1 draws immediately with zero main-thread disk I/O
                val store = remember { OfflineStore(applicationContext) }

                var tab by remember { mutableIntStateOf(0) } // 0=Home, 1=Study, 2=Focus, 3=Plan, 4=Revise
                var overlayScreen by remember { mutableStateOf("none") } // "none", "settings", "hub", "methods", "fitness"
                var hubInitialSection by remember { mutableIntStateOf(0) }
                var planInitialSection by remember { mutableIntStateOf(0) }

                var todayKey by remember { mutableStateOf("") }
                var settings by remember { mutableStateOf(AppSettings()) }
                var progress by remember { mutableStateOf<Map<String, ChapterProgress>>(emptyMap()) }
                var revisions by remember { mutableStateOf<List<RevisionTask>>(emptyList()) }
                var routineBlocks by remember { mutableStateOf<List<RoutineBlock>>(emptyList()) }
                var studyAlarms by remember { mutableStateOf<List<StudyAlarm>>(emptyList()) }
                var studySessions by remember { mutableStateOf<List<StudySession>>(emptyList()) }
                var mistakes by remember { mutableStateOf<List<MistakeItem>>(emptyList()) }
                var mockTests by remember { mutableStateOf<List<MockTestResult>>(emptyList()) }
                var boardPapersSolved by remember { mutableStateOf<Set<String>>(emptySet()) }
                var testPaperAssets by remember { mutableStateOf<List<TestPaperAsset>>(emptyList()) }
                var ritualsDone by remember { mutableStateOf<Set<String>>(emptySet()) }

                // Boot animation state
                var showBootSplash by remember { mutableStateOf(true) }
                val bootProgress = remember { Animatable(0.08f) }
                var bootStatus by remember { mutableStateOf("Starting SSC Comeback...") }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    Toast.makeText(this, "Permissions updated", Toast.LENGTH_SHORT).show()
                }

                // Async cold-start hydration on Dispatchers.IO synced with fast boot animation (~950ms)
                LaunchedEffect(Unit) {
                    bootProgress.animateTo(0.38f, tween(220, easing = FastOutSlowInEasing))
                    bootStatus = "Loading study workspace..."

                    val loaded = withContext(Dispatchers.IO) {
                        val day = store.todayKey()
                        val s = store.loadSettings()
                        val p = store.loadProgress()
                        val r = store.loadRevisions()
                        val rt = store.loadRoutineBlocks()
                        val al = store.loadStudyAlarms()
                        val ss = store.loadStudySessions()
                        val mk = store.loadMistakes()
                        val mt = store.loadMockTests()
                        val bp = store.loadBoardPaperSolved()
                        val tpa = store.loadTestPaperAssets()
                        val prefs = getSharedPreferences("ssc_rituals", MODE_PRIVATE)
                        val savedDay = prefs.getString("day", "")
                        val rit = if (savedDay == day) prefs.getStringSet("done", emptySet()) ?: emptySet() else emptySet()
                        HydratedState(day, s, p, r, rt, al, ss, mk, mt, bp, tpa, rit)
                    }

                    // Apply all loaded state in one main-thread batch
                    todayKey = loaded.todayKey
                    settings = loaded.settings
                    progress = loaded.progress
                    revisions = loaded.revisions
                    routineBlocks = loaded.routineBlocks
                    studyAlarms = loaded.studyAlarms
                    studySessions = loaded.studySessions
                    mistakes = loaded.mistakes
                    mockTests = loaded.mockTests
                    boardPapersSolved = loaded.boardPapersSolved
                    testPaperAssets = loaded.testPaperAssets
                    ritualsDone = loaded.ritualsDone

                    bootStatus = "Syncing routine & alarms..."
                    bootProgress.animateTo(0.76f, tween(220, easing = FastOutSlowInEasing))

                    withContext(Dispatchers.IO) {
                        NotificationHelper.createChannels(this@MainActivity)
                        NotificationHelper.scheduleDailyAlarms(this@MainActivity, loaded.settings)
                        NotificationHelper.scheduleAllRoutineAlarms(this@MainActivity, loaded.routineBlocks)
                        NotificationHelper.scheduleAllStudyAlarms(this@MainActivity, loaded.studyAlarms)
                    }

                    bootStatus = "Ready!"
                    bootProgress.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
                    delay(120L)
                    showBootSplash = false

                    // Only prompt if a required runtime permission is actually missing
                    val missingPerms = buildList {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        if (ContextCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.CAMERA
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            add(Manifest.permission.CAMERA)
                        }
                    }
                    if (missingPerms.isNotEmpty()) {
                        delay(300L)
                        permissionLauncher.launch(missingPerms.toTypedArray())
                    }
                }

                val tabs = listOf(
                    Triple("Home", Icons.Default.Home, 0),
                    Triple("Study", Icons.Default.Book, 1),
                    Triple("Focus", Icons.Default.Park, 2),
                    Triple("Plan", Icons.Default.Schedule, 3),
                    Triple("Revise", Icons.Default.Alarm, 4)
                )

                val screenKey = if (overlayScreen != "none") overlayScreen else "tab_$tab"

                Box(modifier = Modifier.fillMaxSize()) {
                    AuroraGlassBackground {
                        Scaffold(
                            containerColor = Color.Transparent,
                            bottomBar = {
                                if (overlayScreen == "none") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val pillShape = RoundedCornerShape(28.dp)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(pillShape)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            Color(0xE6101A2B),
                                                            Color(0xF2080E19)
                                                        )
                                                    )
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    brush = Brush.linearGradient(
                                                        listOf(
                                                            Color(0x66FFFFFF),
                                                            Color(0x2838BDF8),
                                                            Color(0x3310B981)
                                                        )
                                                    ),
                                                    shape = pillShape
                                                )
                                                .padding(horizontal = 8.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            tabs.forEach { (label, icon, idx) ->
                                                val selected = tab == idx
                                                val interactionSource = remember { MutableInteractionSource() }
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(20.dp))
                                                        .background(
                                                            if (selected) {
                                                                Brush.verticalGradient(
                                                                    listOf(
                                                                        AppColors.Cyan.copy(alpha = 0.24f),
                                                                        AppColors.CheckGreen.copy(alpha = 0.12f)
                                                                    )
                                                                )
                                                            } else {
                                                                Brush.verticalGradient(
                                                                    listOf(Color.Transparent, Color.Transparent)
                                                                )
                                                            }
                                                        )
                                                        .border(
                                                            width = if (selected) 0.8.dp else 0.dp,
                                                            color = if (selected) AppColors.Cyan.copy(alpha = 0.55f) else Color.Transparent,
                                                            shape = RoundedCornerShape(20.dp)
                                                        )
                                                        .clickable(
                                                            interactionSource = interactionSource,
                                                            indication = null
                                                        ) { tab = idx }
                                                        .padding(vertical = 7.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(
                                                        icon,
                                                        contentDescription = label,
                                                        tint = if (selected) AppColors.Cyan else AppColors.TextMuted,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(
                                                        text = label,
                                                        color = if (selected) AppColors.White else AppColors.TextMuted,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                AnimatedContent(
                                    targetState = screenKey,
                                    transitionSpec = {
                                        (fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 16 }) togetherWith
                                            (fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -it / 20 })
                                    },
                                    label = "mainNav"
                                ) { target ->
                                    when (target) {
                                        "settings" -> SettingsScreen(
                                            settings = settings,
                                            onBack = { overlayScreen = "none" },
                                            onUpdateSettings = {
                                                settings = it
                                                store.saveSettings(it)
                                            },
                                            onRequestPermissions = {
                                                val perms = buildList {
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                                    }
                                                    add(Manifest.permission.CAMERA)
                                                }
                                                permissionLauncher.launch(perms.toTypedArray())
                                            },
                                            onResetAll = {
                                                store.resetAll()
                                                settings = store.loadSettings()
                                                progress = store.loadProgress()
                                                revisions = store.loadRevisions()
                                                routineBlocks = store.loadRoutineBlocks()
                                                studyAlarms = store.loadStudyAlarms()
                                                studySessions = store.loadStudySessions()
                                                mistakes = store.loadMistakes()
                                                mockTests = store.loadMockTests()
                                                boardPapersSolved = store.loadBoardPaperSolved()
                                                testPaperAssets = store.loadTestPaperAssets()
                                                ritualsDone = emptySet()
                                                Toast.makeText(this@MainActivity, "All data reset", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        "hub" -> TimerAndStatsScreen(
                                            settings = settings,
                                            sessions = studySessions,
                                            mistakes = mistakes,
                                            todayKey = todayKey,
                                            initialSection = hubInitialSection,
                                            onBack = { overlayScreen = "none" },
                                            onSaveSession = { s ->
                                                val updated = listOf(s) + studySessions
                                                studySessions = updated
                                                store.saveStudySessions(updated)
                                            },
                                            onUpdateMistakes = { m ->
                                                mistakes = m
                                                store.saveMistakes(m)
                                            }
                                        )
                                        "teacher" -> TeacherScreen(
                                            settings = settings,
                                            progress = progress,
                                            revisions = revisions,
                                            studySessions = studySessions,
                                            mistakes = mistakes,
                                            mockTests = mockTests,
                                            store = store,
                                            boardPapersSolved = boardPapersSolved,
                                            testPaperAssets = testPaperAssets,
                                            todayKey = todayKey,
                                            onBack = { overlayScreen = "none" },
                                            onSaveMockTests = { list ->
                                                mockTests = list
                                                store.saveMockTests(list)
                                            },
                                            onSaveBoardPapers = { set ->
                                                boardPapersSolved = set
                                                store.saveBoardPaperSolved(set)
                                            },
                                            onSaveTestPaperAssets = { list ->
                                                testPaperAssets = list
                                                store.saveTestPaperAssets(list)
                                            },
                                            onGoToStudy = { overlayScreen = "none"; tab = 1 },
                                            onGoToRevise = { overlayScreen = "none"; tab = 4 },
                                            onGoToTimer = { hubInitialSection = 0; overlayScreen = "hub" }
                                        )
                                        "methods" -> MethodsScreen(
                                            focusDoneToday = settings.dailyFocusDone,
                                            focusGoalToday = settings.dailyFocusGoal,
                                            onFocusSessionCompleted = {
                                                val u = settings.copy(dailyFocusDone = settings.dailyFocusDone + 1)
                                                settings = u
                                                store.saveSettings(u)
                                            }
                                        )
                                        "fitness" -> FitnessScreen(
                                            settings = settings,
                                            onWorkoutDone = { id ->
                                                val u = settings.copy(completedWorkoutsToday = settings.completedWorkoutsToday + id)
                                                settings = u
                                                store.saveSettings(u)
                                                Toast.makeText(this@MainActivity, "Completed!", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        "tab_1" -> StudyScreen(
                                            settings = settings,
                                            progress = progress,
                                            store = store,
                                            onProgressChange = {
                                                progress = it
                                                store.saveProgress(it)
                                            },
                                            onNoteSaved = {
                                                revisions = store.loadRevisions()
                                            }
                                        )
                                        "tab_2" -> ForestAndRitualsScreen(
                                            settings = settings,
                                            sessions = studySessions,
                                            todayKey = todayKey,
                                            ritualsDoneToday = ritualsDone,
                                            onToggleRitual = { id ->
                                                val next = if (id in ritualsDone) ritualsDone - id else ritualsDone + id
                                                ritualsDone = next
                                                getSharedPreferences("ssc_rituals", MODE_PRIVATE).edit()
                                                    .putString("day", todayKey)
                                                    .putStringSet("done", next)
                                                    .apply()
                                            },
                                            onPlantCompleted = { session ->
                                                val updated = listOf(session) + studySessions
                                                studySessions = updated
                                                store.saveStudySessions(updated)
                                            },
                                            onOpenMethods = { overlayScreen = "methods" }
                                        )
                                        "tab_3" -> RoutineScreen(
                                            routineBlocks = routineBlocks,
                                            studyAlarms = studyAlarms,
                                            initialSection = planInitialSection,
                                            onBack = { tab = 0 },
                                            onUpdateRoutine = {
                                                routineBlocks = it
                                                store.saveRoutineBlocks(it)
                                            },
                                            onUpdateAlarms = {
                                                studyAlarms = it
                                                store.saveStudyAlarms(it)
                                            }
                                        )
                                        "tab_4" -> RevisionScreen(
                                            revisions = revisions,
                                            onUpdateRevisions = {
                                                revisions = it
                                                store.saveRevisions(it)
                                            }
                                        )
                                        else -> HomeScreen(
                                            settings = settings,
                                            progress = progress,
                                            revisions = revisions,
                                            routineBlocks = routineBlocks,
                                            studyAlarms = studyAlarms,
                                            studySessions = studySessions,
                                            mistakes = mistakes,
                                            todayKey = todayKey,
                                            onNavigate = { dest ->
                                                when (dest) {
                                                    1 -> tab = 1 // Study
                                                    2 -> tab = 4 // Revise
                                                    3 -> overlayScreen = "methods"
                                                    4 -> overlayScreen = "fitness"
                                                    else -> tab = 0
                                                }
                                            },
                                            onOpenRoutine = { section ->
                                                planInitialSection = section
                                                tab = 3
                                            },
                                            onOpenHub = { section ->
                                                hubInitialSection = section
                                                overlayScreen = "hub"
                                            },
                                            onOpenTeacher = { overlayScreen = "teacher" },
                                            onOpenSettings = { overlayScreen = "settings" },
                                            onAddWater = {
                                                val next = (settings.dailyWaterGlasses + 1).coerceAtMost(8)
                                                val u = settings.copy(dailyWaterGlasses = next)
                                                settings = u
                                                store.saveSettings(u)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Liquid Glass Boot Splash Overlay on launch
                    AnimatedVisibility(
                        visible = showBootSplash,
                        enter = fadeIn(tween(120)),
                        exit = fadeOut(tween(260, easing = FastOutSlowInEasing)) +
                            scaleOut(
                                targetScale = 1.05f,
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            )
                    ) {
                        BootSplashOverlay(
                            progress = bootProgress.value,
                            statusText = bootStatus
                        )
                    }
                }
            }
        }
    }
}
