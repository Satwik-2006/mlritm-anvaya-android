package com.mlritm.anvaya.data

enum class DailyCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val endpointUrl: String,
    val accentHex: Long,
    val softHex: Long
) {
    WORD(
        id = "word",
        title = "Word of the Day",
        shortTitle = "Word",
        endpointUrl = AnvayaConstants.WORD_OF_DAY_URL,
        accentHex = 0xFF345BCA,
        softHex = 0xFFEDF2FF
    ),
    QUESTION(
        id = "question",
        title = "Question of the Day",
        shortTitle = "Question",
        endpointUrl = AnvayaConstants.QUESTION_OF_DAY_URL,
        accentHex = 0xFF7550BD,
        softHex = 0xFFF3EDFF
    ),
    HABIT(
        id = "habit",
        title = "Happy Habit of the Day",
        shortTitle = "Habit",
        endpointUrl = AnvayaConstants.HAPPY_HABIT_URL,
        accentHex = 0xFF16826A,
        softHex = 0xFFEAF7F2
    )
}

data class PlacementCompany(
    val name: String,
    val offers: Int,
    val rawLabel: String = "$name ($offers)"
)

data class PublicPortalData(
    val tickerHeading: String = "Campus Placements 2026",
    val placements: List<PlacementCompany> = emptyList(),
    val accreditationBadges: List<String> = listOf("NAAC Accredited", "NBA Programs", "17 Years"),
    val fetchedAtMillis: Long = System.currentTimeMillis()
) {
    val totalOffers: Int get() = placements.sumOf { it.offers }
    val companyCount: Int get() = placements.size
    val topRecruiter: PlacementCompany? get() = placements.maxByOrNull { it.offers }
}

data class CalendarDayCell(
    val dayNumber: Int,
    val isoDate: String,
    val hasActivity: Boolean,
    val isSelected: Boolean,
    val isToday: Boolean,
    val isCurrentMonth: Boolean,
    val hrefUrl: String?
)

data class DailyActivityItem(
    val title: String,
    val imageUrl: String?,
    val notes: String,
    val dateLabel: String
)

data class DailyLearningPage(
    val category: DailyCategory,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val trySteps: List<String>,
    val monthLabel: String,
    val monthParam: String,
    val previousMonthUrl: String?,
    val nextMonthUrl: String?,
    val todayUrl: String?,
    val selectedDateIso: String?,
    val selectedDateHeading: String,
    val activityCountLabel: String,
    val calendarDays: List<CalendarDayCell>,
    val activities: List<DailyActivityItem>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class PortalMetric(
    val label: String,
    val value: String,
    val detail: String = "",
    val hrefUrl: String? = null
)

data class PortalMenuItem(
    val title: String,
    val url: String,
    val group: String = "Portal"
)

data class DashboardActivityItem(
    val title: String,
    val statusBadge: String,
    val closingInfo: String,
    val actionLabel: String,
    val actionUrl: String?
)

data class AcademicDetail(
    val label: String,
    val value: String
)

data class QuickAccessTile(
    val title: String,
    val subtitle: String,
    val url: String
)

data class StudentDashboardData(
    val pageUrl: String,
    val pageTitle: String,
    val studentName: String?,
    val studentId: String?,
    val programMeta: List<String>,
    val studentStatus: String?,
    val greeting: String,
    val avatarUrl: String?,
    val activities: List<DashboardActivityItem>,
    val details: List<AcademicDetail>,
    val quickAccess: List<QuickAccessTile>,
    val metrics: List<PortalMetric>,
    val menuItems: List<PortalMenuItem>,
    val notices: List<String>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class CourseAttendance(
    val courseCode: String,
    val courseName: String,
    val percentageText: String,
    val percentageValue: Float,
    val presentCount: Int,
    val absentCount: Int,
    val totalCount: Int,
    val historyUrl: String?
)

data class AttendanceMaterial(
    val title: String,
    val url: String
)

data class AttendanceRecord(
    val date: String,
    val weekday: String,
    val courseCode: String,
    val courseName: String,
    val period: String,
    val time: String,
    val topic: String,
    val coTag: String,
    val status: String,
    val isPresent: Boolean,
    val remarks: String,
    val materials: List<AttendanceMaterial>
)

data class AttendanceData(
    val overallPercentText: String,
    val overallPercentValue: Float,
    val statusBadge: String,
    val academicMeta: String,
    val courses: List<CourseAttendance>,
    val history: List<AttendanceRecord>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class BiometricRecord(
    val date: String,
    val inTime: String,
    val outTime: String,
    val duration: String,
    val status: String
)

data class BiometricData(
    val summaryItems: List<String>,
    val records: List<BiometricRecord>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class TimetableSlot(
    val slotLabel: String,
    val timeRange: String,
    val isBreak: Boolean,
    val courseCode: String,
    val courseName: String,
    val faculty: String,
    val room: String
)

data class TimetableDay(
    val dayName: String,
    val slots: List<TimetableSlot>
)

data class CalendarEventItem(
    val dates: String,
    val title: String,
    val detail: String
)

data class TimetableData(
    val heading: String,
    val contextInfo: List<AcademicDetail>,
    val todayNotice: String,
    val days: List<TimetableDay>,
    val academicCalendar: List<CalendarEventItem>,
    val holidays: List<CalendarEventItem>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class InternalMarkRow(
    val courseCode: String,
    val courseName: String,
    val courseType: String,
    val cie1Written: String,
    val cie1Quiz: String,
    val cie1Cat: String,
    val cie1Total: String,
    val cie2Written: String,
    val cie2Quiz: String,
    val cie2Cat: String,
    val cie2Total: String,
    val finalAverage: String
)

data class InternalMarksData(
    val heading: String,
    val rows: List<InternalMarkRow>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class SubjectItem(
    val courseCode: String,
    val courseName: String,
    val shortCode: String,
    val facultyName: String,
    val regulation: String
)

data class SubjectsData(
    val heading: String,
    val subjects: List<SubjectItem>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class NotificationItem(
    val id: String,
    val category: String,
    val kindLabel: String,
    val timestampLabel: String,
    val isUnread: Boolean,
    val title: String,
    val message: String
)

data class NotificationsData(
    val items: List<NotificationItem>,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

sealed interface LoginResult {
    data class Success(val dashboard: StudentDashboardData) : LoginResult
    data class InvalidCredentials(val message: String) : LoginResult
    data class FallbackToWebView(val reason: String) : LoginResult
    data class NetworkError(val message: String) : LoginResult
}

data class PasswordResetResult(
    val success: Boolean,
    val message: String
)
