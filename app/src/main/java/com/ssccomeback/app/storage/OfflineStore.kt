package com.ssccomeback.app.storage

import android.content.Context
import android.net.Uri
import com.ssccomeback.app.model.AppSettings
import com.ssccomeback.app.model.ChapterProgress
import com.ssccomeback.app.model.MistakeItem
import com.ssccomeback.app.model.MockTestResult
import com.ssccomeback.app.model.RevisionTask
import com.ssccomeback.app.model.RoutineBlock
import com.ssccomeback.app.model.StudyAlarm
import com.ssccomeback.app.model.StudyNote
import com.ssccomeback.app.model.StudySession
import com.ssccomeback.app.model.TestPaperAsset
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OfflineStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("ssc_comeback_v2", Context.MODE_PRIVATE)

    fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun defaultRoutineBlocks(): List<RoutineBlock> = listOf(
        RoutineBlock("rt_1", "Morning Deep Study (Formula ও Concept)", "Physics", 5, 30, 7, 0, setOf(1, 2, 3, 4, 5, 6, 7), true, false),
        RoutineBlock("rt_2", "General / Higher Math Practice", "Math", 7, 15, 8, 30, setOf(1, 2, 3, 4, 5, 6, 7), true, false),
        RoutineBlock("rt_3", "School / Coaching Class", "Core", 9, 0, 14, 0, setOf(1, 2, 3, 4, 5, 7), false, false),
        RoutineBlock("rt_4", "Home Workout, Yoga ও Jawline", "Fitness", 17, 0, 17, 30, setOf(1, 2, 3, 4, 5, 6, 7), true, false),
        RoutineBlock("rt_5", "Chemistry / Biology Short + CQ", "Science", 18, 30, 20, 30, setOf(1, 2, 3, 4, 5, 6, 7), true, false),
        RoutineBlock("rt_6", "Active Recall, Blurting ও Revision", "Revision", 21, 0, 22, 15, setOf(1, 2, 3, 4, 5, 6, 7), true, false)
    )

    private fun defaultStudyAlarms(): List<StudyAlarm> = listOf(
        StudyAlarm("al_1", "Morning Deep Study শুরু করো", 5, 30, setOf(1, 2, 3, 4, 5, 6, 7), true, true, 45),
        StudyAlarm("al_2", "Night Active Recall & Revision", 21, 0, setOf(1, 2, 3, 4, 5, 6, 7), true, true, 30)
    )

    fun loadSettings(): AppSettings {
        val raw = prefs.getString("settings", null)
        val today = todayKey()
        val s = if (raw.isNullOrBlank()) {
            AppSettings(lastActiveDay = today, todayKey = today)
        } else {
            runCatching {
                val o = JSONObject(raw)
                val wArr = o.optJSONArray("completedWorkoutsToday") ?: JSONArray()
                val workouts = mutableSetOf<String>()
                for (i in 0 until wArr.length()) workouts.add(wArr.getString(i))
                AppSettings(
                    examTitle = o.optString("examTitle", "SSC Exam"),
                    examTargetMs = o.optLong("examTargetMs", System.currentTimeMillis() + 90L * 86_400_000L),
                    totalCountdownDays = o.optInt("totalCountdownDays", 90),
                    quickRevisionMinutes = o.optInt("quickRevisionMinutes", 15),
                    dailyStudyGoalMinutes = o.optInt("dailyStudyGoalMinutes", 180),
                    dailyFocusGoal = o.optInt("dailyFocusGoal", 4),
                    dailyFocusDone = o.optInt("dailyFocusDone", 0),
                    dailyWaterGlasses = o.optInt("dailyWaterGlasses", 0),
                    dailyStudyAlarmEnabled = o.optBoolean("dailyStudyAlarmEnabled", true),
                    dailyStudyAlarmHour = o.optInt("dailyStudyAlarmHour", 6),
                    dailyStudyAlarmMinute = o.optInt("dailyStudyAlarmMinute", 30),
                    dailyWorkoutAlarmEnabled = o.optBoolean("dailyWorkoutAlarmEnabled", true),
                    dailyWorkoutAlarmHour = o.optInt("dailyWorkoutAlarmHour", 17),
                    dailyWorkoutAlarmMinute = o.optInt("dailyWorkoutAlarmMinute", 0),
                    studyStreak = o.optInt("studyStreak", 1),
                    lastActiveDay = o.optString("lastActiveDay", today),
                    completedWorkoutsToday = workouts,
                    todayKey = o.optString("todayKey", today)
                )
            }.getOrElse { AppSettings(lastActiveDay = today, todayKey = today) }
        }

        val dayChanged = s.todayKey != today
        val resetDaily = if (dayChanged) {
            val resetBlocks = loadRoutineBlocksRaw().map { it.copy(completedToday = false) }
            saveRoutineBlocks(resetBlocks)
            s.copy(
                todayKey = today,
                dailyFocusDone = 0,
                dailyWaterGlasses = 0,
                completedWorkoutsToday = emptySet()
            )
        } else s

        val updated = if (resetDaily.lastActiveDay != today) {
            resetDaily.copy(studyStreak = resetDaily.studyStreak + 1, lastActiveDay = today)
        } else resetDaily

        saveSettings(updated)
        return updated
    }

    fun saveSettings(s: AppSettings) {
        val o = JSONObject().apply {
            put("examTitle", s.examTitle)
            put("examTargetMs", s.examTargetMs)
            put("totalCountdownDays", s.totalCountdownDays)
            put("quickRevisionMinutes", s.quickRevisionMinutes)
            put("dailyStudyGoalMinutes", s.dailyStudyGoalMinutes)
            put("dailyFocusGoal", s.dailyFocusGoal)
            put("dailyFocusDone", s.dailyFocusDone)
            put("dailyWaterGlasses", s.dailyWaterGlasses)
            put("dailyStudyAlarmEnabled", s.dailyStudyAlarmEnabled)
            put("dailyStudyAlarmHour", s.dailyStudyAlarmHour)
            put("dailyStudyAlarmMinute", s.dailyStudyAlarmMinute)
            put("dailyWorkoutAlarmEnabled", s.dailyWorkoutAlarmEnabled)
            put("dailyWorkoutAlarmHour", s.dailyWorkoutAlarmHour)
            put("dailyWorkoutAlarmMinute", s.dailyWorkoutAlarmMinute)
            put("studyStreak", s.studyStreak)
            put("lastActiveDay", s.lastActiveDay)
            put("todayKey", s.todayKey)
            put("completedWorkoutsToday", JSONArray(s.completedWorkoutsToday.toList()))
        }
        prefs.edit().putString("settings", o.toString()).apply()
    }

    fun loadProgress(): Map<String, ChapterProgress> {
        val raw = prefs.getString("progress", null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            val map = mutableMapOf<String, ChapterProgress>()
            o.keys().forEach { key ->
                val c = o.getJSONObject(key)
                map[key] = ChapterProgress(
                    basic = c.optBoolean("basic", false),
                    shortKq = c.optBoolean("shortKq", false),
                    concept = c.optBoolean("concept", false),
                    creativeGd = c.optBoolean("creativeGd", false)
                )
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun saveProgress(map: Map<String, ChapterProgress>) {
        val o = JSONObject()
        map.forEach { (k, v) ->
            o.put(
                k,
                JSONObject().apply {
                    put("basic", v.basic)
                    put("shortKq", v.shortKq)
                    put("concept", v.concept)
                    put("creativeGd", v.creativeGd)
                }
            )
        }
        prefs.edit().putString("progress", o.toString()).apply()
    }

    fun loadNotes(): List<StudyNote> {
        val raw = prefs.getString("notes", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                StudyNote(
                    id = o.getString("id"),
                    subjectName = o.getString("subjectName"),
                    chapterTitle = o.getString("chapterTitle"),
                    partLabel = o.optString("partLabel", "Part 1"),
                    blurtingSummary = o.optString("blurtingSummary", ""),
                    missedPoints = o.optString("missedPoints", ""),
                    imagePath = o.optString("imagePath").ifBlank { null },
                    imagePaths = run {
                        val pArr = o.optJSONArray("imagePaths")
                        val list = mutableListOf<String>()
                        if (pArr != null) {
                            for (j in 0 until pArr.length()) {
                                val s = pArr.optString(j)
                                if (s.isNotBlank()) list.add(s)
                            }
                        }
                        if (list.isEmpty()) {
                            val single = o.optString("imagePath")
                            if (single.isNotBlank()) list.add(single)
                        }
                        list
                    },
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveNotes(notes: List<StudyNote>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("subjectName", n.subjectName)
                    put("chapterTitle", n.chapterTitle)
                    put("partLabel", n.partLabel)
                    put("blurtingSummary", n.blurtingSummary)
                    put("missedPoints", n.missedPoints)
                    put("imagePath", n.imagePath ?: n.imagePaths.firstOrNull() ?: "")
                    put("imagePaths", JSONArray(n.imagePaths))
                    put("createdAtMs", n.createdAtMs)
                }
            )
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    fun loadRevisions(): List<RevisionTask> {
        val raw = prefs.getString("revisions", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                RevisionTask(
                    id = o.getString("id"),
                    noteId = o.getString("noteId"),
                    subjectName = o.getString("subjectName"),
                    chapterTitle = o.getString("chapterTitle"),
                    partLabel = o.optString("partLabel", "Part 1"),
                    intervalLabel = o.optString("intervalLabel", "15m"),
                    dueAtMs = o.getLong("dueAtMs"),
                    completed = o.optBoolean("completed", false),
                    imagePath = o.optString("imagePath").ifBlank { null },
                    imagePaths = run {
                        val pArr = o.optJSONArray("imagePaths")
                        val list = mutableListOf<String>()
                        if (pArr != null) {
                            for (j in 0 until pArr.length()) {
                                val s = pArr.optString(j)
                                if (s.isNotBlank()) list.add(s)
                            }
                        }
                        if (list.isEmpty()) {
                            val single = o.optString("imagePath")
                            if (single.isNotBlank()) list.add(single)
                        }
                        list
                    },
                    blurtingSummary = o.optString("blurtingSummary", ""),
                    missedPoints = o.optString("missedPoints", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveRevisions(list: List<RevisionTask>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("noteId", t.noteId)
                    put("subjectName", t.subjectName)
                    put("chapterTitle", t.chapterTitle)
                    put("partLabel", t.partLabel)
                    put("intervalLabel", t.intervalLabel)
                    put("dueAtMs", t.dueAtMs)
                    put("completed", t.completed)
                    put("imagePath", t.imagePath ?: t.imagePaths.firstOrNull() ?: "")
                    put("imagePaths", JSONArray(t.imagePaths))
                    put("blurtingSummary", t.blurtingSummary)
                    put("missedPoints", t.missedPoints)
                }
            )
        }
        prefs.edit().putString("revisions", arr.toString()).apply()
    }

    private fun loadRoutineBlocksRaw(): List<RoutineBlock> {
        val raw = prefs.getString("routine_blocks", null) ?: return defaultRoutineBlocks()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                val dArr = o.optJSONArray("daysMask") ?: JSONArray()
                val days = mutableSetOf<Int>()
                for (j in 0 until dArr.length()) days.add(dArr.getInt(j))
                RoutineBlock(
                    id = o.getString("id"),
                    title = o.optString("title", "Study Block"),
                    subjectTag = o.optString("subjectTag", "Core"),
                    startHour = o.optInt("startHour", 6),
                    startMinute = o.optInt("startMinute", 0),
                    endHour = o.optInt("endHour", 7),
                    endMinute = o.optInt("endMinute", 0),
                    daysMask = if (days.isEmpty()) setOf(1, 2, 3, 4, 5, 6, 7) else days,
                    alarmEnabled = o.optBoolean("alarmEnabled", true),
                    completedToday = o.optBoolean("completedToday", false)
                )
            }
        }.getOrElse { defaultRoutineBlocks() }
    }

    fun loadRoutineBlocks(): List<RoutineBlock> {
        val list = loadRoutineBlocksRaw()
        if (!prefs.contains("routine_blocks")) saveRoutineBlocks(list)
        return list.sortedBy { it.startHour * 60 + it.startMinute }
    }

    fun saveRoutineBlocks(blocks: List<RoutineBlock>) {
        val arr = JSONArray()
        blocks.sortedBy { it.startHour * 60 + it.startMinute }.forEach { b ->
            arr.put(
                JSONObject().apply {
                    put("id", b.id)
                    put("title", b.title)
                    put("subjectTag", b.subjectTag)
                    put("startHour", b.startHour)
                    put("startMinute", b.startMinute)
                    put("endHour", b.endHour)
                    put("endMinute", b.endMinute)
                    put("daysMask", JSONArray(b.daysMask.sorted()))
                    put("alarmEnabled", b.alarmEnabled)
                    put("completedToday", b.completedToday)
                }
            )
        }
        prefs.edit().putString("routine_blocks", arr.toString()).apply()
    }

    fun loadStudyAlarms(): List<StudyAlarm> {
        val raw = prefs.getString("study_alarms", null)
        val list = if (raw == null) {
            val defaults = defaultStudyAlarms()
            saveStudyAlarms(defaults)
            defaults
        } else {
            runCatching {
                val arr = JSONArray(raw)
                List(arr.length()) { i ->
                    val o = arr.getJSONObject(i)
                    val rArr = o.optJSONArray("repeatDays") ?: JSONArray()
                    val days = mutableSetOf<Int>()
                    for (j in 0 until rArr.length()) days.add(rArr.getInt(j))
                    StudyAlarm(
                        id = o.getString("id"),
                        label = o.optString("label", "Study Alarm"),
                        hour = o.optInt("hour", 6),
                        minute = o.optInt("minute", 0),
                        repeatDays = days,
                        enabled = o.optBoolean("enabled", true),
                        vibrate = o.optBoolean("vibrate", true),
                        focusMinutes = o.optInt("focusMinutes", 25)
                    )
                }
            }.getOrElse { defaultStudyAlarms() }
        }
        return list.sortedBy { it.hour * 60 + it.minute }
    }

    fun saveStudyAlarms(alarms: List<StudyAlarm>) {
        val arr = JSONArray()
        alarms.sortedBy { it.hour * 60 + it.minute }.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("label", a.label)
                    put("hour", a.hour)
                    put("minute", a.minute)
                    put("repeatDays", JSONArray(a.repeatDays.sorted()))
                    put("enabled", a.enabled)
                    put("vibrate", a.vibrate)
                    put("focusMinutes", a.focusMinutes)
                }
            )
        }
        prefs.edit().putString("study_alarms", arr.toString()).apply()
    }

    fun loadStudySessions(): List<StudySession> {
        val raw = prefs.getString("study_sessions", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                StudySession(
                    id = o.getString("id"),
                    subjectId = o.optString("subjectId", ""),
                    subjectName = o.optString("subjectName", "Study"),
                    durationSec = o.optLong("durationSec", 0L),
                    dateKey = o.optString("dateKey", todayKey()),
                    timestampMs = o.optLong("timestampMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveStudySessions(list: List<StudySession>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("subjectId", s.subjectId)
                    put("subjectName", s.subjectName)
                    put("durationSec", s.durationSec)
                    put("dateKey", s.dateKey)
                    put("timestampMs", s.timestampMs)
                }
            )
        }
        prefs.edit().putString("study_sessions", arr.toString()).apply()
    }

    fun loadMistakes(): List<MistakeItem> {
        val raw = prefs.getString("mistakes", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                MistakeItem(
                    id = o.getString("id"),
                    subjectName = o.optString("subjectName", "Core"),
                    topic = o.optString("topic", ""),
                    note = o.optString("note", ""),
                    resolved = o.optBoolean("resolved", false),
                    createdAtMs = o.optLong("createdAtMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveMistakes(list: List<MistakeItem>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("subjectName", m.subjectName)
                    put("topic", m.topic)
                    put("note", m.note)
                    put("resolved", m.resolved)
                    put("createdAtMs", m.createdAtMs)
                }
            )
        }
        prefs.edit().putString("mistakes", arr.toString()).apply()
    }

    fun loadMockTests(): List<MockTestResult> {
        val raw = prefs.getString("mock_tests", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                MockTestResult(
                    id = o.getString("id"),
                    subjectName = o.optString("subjectName", "Physics"),
                    testTitle = o.optString("testTitle", "Model Test"),
                    score = o.optInt("score", 0),
                    total = o.optInt("total", 100).coerceAtLeast(1),
                    mcqScore = o.optInt("mcqScore", 0),
                    cqScore = o.optInt("cqScore", 0),
                    dateKey = o.optString("dateKey", todayKey()),
                    timestampMs = o.optLong("timestampMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveMockTests(list: List<MockTestResult>) {
        val arr = JSONArray()
        list.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("subjectName", t.subjectName)
                    put("testTitle", t.testTitle)
                    put("score", t.score)
                    put("total", t.total)
                    put("mcqScore", t.mcqScore)
                    put("cqScore", t.cqScore)
                    put("dateKey", t.dateKey)
                    put("timestampMs", t.timestampMs)
                }
            )
        }
        prefs.edit().putString("mock_tests", arr.toString()).apply()
    }

    fun loadBoardPaperSolved(): Set<String> {
        return prefs.getStringSet("board_papers_solved", emptySet())?.toSet() ?: emptySet()
    }

    fun saveBoardPaperSolved(set: Set<String>) {
        prefs.edit().putStringSet("board_papers_solved", set.toSet()).apply()
    }

    fun loadTestPaperAssets(): List<TestPaperAsset> {
        val raw = prefs.getString("test_paper_assets", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                TestPaperAsset(
                    id = o.getString("id"),
                    subjectName = o.optString("subjectName", "Physics"),
                    label = o.optString("label", "Test Paper"),
                    filePath = o.optString("filePath", ""),
                    isPdf = o.optBoolean("isPdf", true),
                    addedAtMs = o.optLong("addedAtMs", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveTestPaperAssets(list: List<TestPaperAsset>) {
        val arr = JSONArray()
        list.forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("subjectName", a.subjectName)
                    put("label", a.label)
                    put("filePath", a.filePath)
                    put("isPdf", a.isPdf)
                    put("addedAtMs", a.addedAtMs)
                }
            )
        }
        prefs.edit().putString("test_paper_assets", arr.toString()).apply()
    }

    fun copyUriToOfflineTestPapers(uri: Uri, isPdf: Boolean): String? {
        return runCatching {
            val dir = File(context.filesDir, "test_papers").apply { if (!exists()) mkdirs() }
            val ext = if (isPdf) "pdf" else "jpg"
            val dest = File(dir, "paper_${System.currentTimeMillis()}_${(100..999).random()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        }.getOrNull()
    }

    fun copyUriToOfflineNotes(uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "notes").apply { if (!exists()) mkdirs() }
            val dest = File(dir, "note_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest.absolutePath
        }.getOrNull()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }
}
