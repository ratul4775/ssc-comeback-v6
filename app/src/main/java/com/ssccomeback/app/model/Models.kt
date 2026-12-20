package com.ssccomeback.app.model

enum class StageKey(val shortLabel: String, val fullLabel: String) {
    BASIC("Basic ধারণা", "Basic ধারণা ও সূত্র"),
    SHORT_KQ("Short (ক, খ)", "সংক্ষিপ্ত প্রশ্ন (ক, খ)"),
    CONCEPT("অনুধাবন", "অনুধাবনমূলক ব্যাখ্যা"),
    CREATIVE_GD("Creative (গ, ঘ)", "সৃজনশীল (গ, ঘ)")
}

data class ChapterProgress(
    val basic: Boolean = false,
    val shortKq: Boolean = false,
    val concept: Boolean = false,
    val creativeGd: Boolean = false
) {
    fun completedCount(): Int =
        (if (basic) 1 else 0) +
            (if (shortKq) 1 else 0) +
            (if (concept) 1 else 0) +
            (if (creativeGd) 1 else 0)
}

data class Chapter(
    val id: String,
    val number: String,
    val title: String,
    val estMinutes: Int,
    val tip: String
)

data class Subject(
    val id: String,
    val name: String,
    val shortName: String,
    val group: String, // "Core", "Science", "Optional"
    val chapters: List<Chapter>
)

data class StudyNote(
    val id: String,
    val subjectName: String,
    val chapterTitle: String,
    val partLabel: String,
    val blurtingSummary: String,
    val missedPoints: String,
    val imagePath: String? = null,
    val imagePaths: List<String> = emptyList(),
    val createdAtMs: Long = System.currentTimeMillis()
)

data class RevisionTask(
    val id: String,
    val noteId: String,
    val subjectName: String,
    val chapterTitle: String,
    val partLabel: String,
    val intervalLabel: String, // "15m", "1d", "3d", "7d", "14d", "30d"
    val dueAtMs: Long,
    val completed: Boolean = false,
    val imagePath: String? = null,
    val imagePaths: List<String> = emptyList(),
    val blurtingSummary: String = "",
    val missedPoints: String = ""
)

data class RoutineBlock(
    val id: String,
    val title: String,
    val subjectTag: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysMask: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon .. 7=Sun
    val alarmEnabled: Boolean = true,
    val completedToday: Boolean = false
)

data class StudyAlarm(
    val id: String,
    val label: String,
    val hour: Int,
    val minute: Int,
    val repeatDays: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon .. 7=Sun; empty = Once
    val enabled: Boolean = true,
    val vibrate: Boolean = true,
    val focusMinutes: Int = 25
)

data class StudySession(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val durationSec: Long,
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class MistakeItem(
    val id: String,
    val subjectName: String,
    val topic: String,
    val note: String,
    val resolved: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

data class DuaItem(
    val id: String,
    val title: String,
    val arabic: String,
    val pronunciation: String,
    val meaning: String,
    val reference: String,
    val whenToRead: String
)

data class StudyMethod(
    val id: String,
    val name: String,
    val origin: String, // "Japanese", "Chinese", "Global"
    val tagline: String,
    val bestFor: String,
    val animKey: String,
    val durationHint: String,
    val steps: List<String>,
    val sscTip: String
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val category: String, // "Workout", "Yoga", "Jawline"
    val animKey: String,
    val durationSec: Int,
    val repsText: String,
    val benefit: String,
    val steps: List<String>,
    val note: String
)

data class AppSettings(
    val examTitle: String = "SSC Exam",
    val examTargetMs: Long = System.currentTimeMillis() + 90L * 86_400_000L,
    val totalCountdownDays: Int = 90,
    val quickRevisionMinutes: Int = 15,
    val dailyStudyGoalMinutes: Int = 180,
    val dailyFocusGoal: Int = 4,
    val dailyFocusDone: Int = 0,
    val dailyWaterGlasses: Int = 0,
    val dailyStudyAlarmEnabled: Boolean = true,
    val dailyStudyAlarmHour: Int = 6,
    val dailyStudyAlarmMinute: Int = 30,
    val dailyWorkoutAlarmEnabled: Boolean = true,
    val dailyWorkoutAlarmHour: Int = 17,
    val dailyWorkoutAlarmMinute: Int = 0,
    val studyStreak: Int = 1,
    val lastActiveDay: String = "",
    val completedWorkoutsToday: Set<String> = emptySet(),
    val todayKey: String = ""
)

data class MockTestResult(
    val id: String,
    val subjectName: String,
    val testTitle: String,
    val score: Int,
    val total: Int,
    val mcqScore: Int = 0,
    val cqScore: Int = 0,
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class TestPaperAsset(
    val id: String,
    val subjectName: String,
    val label: String,
    val filePath: String,
    val isPdf: Boolean,
    val addedAtMs: Long = System.currentTimeMillis()
)
