package com.mlritm.anvaya.ui.state

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.AnvayaRepository
import com.mlritm.anvaya.data.AttendanceData
import com.mlritm.anvaya.data.BiometricData
import com.mlritm.anvaya.data.DailyCategory
import com.mlritm.anvaya.data.DailyLearningPage
import com.mlritm.anvaya.data.InternalMarksData
import com.mlritm.anvaya.data.LoginResult
import com.mlritm.anvaya.data.NotificationsData
import com.mlritm.anvaya.data.PublicPortalData
import com.mlritm.anvaya.data.SessionExpiredException
import com.mlritm.anvaya.data.StudentDashboardData
import com.mlritm.anvaya.data.SubjectsData
import com.mlritm.anvaya.data.TimetableData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    HOME("Home"),
    ATTEND("Attend"),
    CLASSES("Classes"),
    NOTICES("Notices"),
    PORTAL("Portal"),
    DAILY("Daily"),
    PLACEMENTS("Placements")
}

data class AnvayaUiState(
    val checkingSession: Boolean = true,
    val isAuthenticated: Boolean = false,
    val inGuestMode: Boolean = false,
    val activeTab: MainTab = MainTab.HOME,
    val savedUserId: String = "",
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    val forgotPasswordLoading: Boolean = false,
    val forgotPasswordFeedback: Pair<Boolean, String>? = null,

    val dashboardLoading: Boolean = false,
    val dashboard: StudentDashboardData? = null,
    val dashboardError: String? = null,

    val attendanceLoading: Boolean = false,
    val attendance: AttendanceData? = null,
    val attendanceError: String? = null,

    val biometricLoading: Boolean = false,
    val biometric: BiometricData? = null,
    val biometricError: String? = null,

    val timetableLoading: Boolean = false,
    val timetable: TimetableData? = null,
    val timetableError: String? = null,

    val marksLoading: Boolean = false,
    val internalMarks: InternalMarksData? = null,
    val marksError: String? = null,

    val subjectsLoading: Boolean = false,
    val subjects: SubjectsData? = null,
    val subjectsError: String? = null,

    val notificationsLoading: Boolean = false,
    val notifications: NotificationsData? = null,
    val notificationsError: String? = null,

    val portalTargetUrl: String = AnvayaConstants.DASHBOARD_URL,

    val publicLoading: Boolean = false,
    val publicData: PublicPortalData? = null,
    val publicError: String? = null,

    val selectedDailyCategory: DailyCategory = DailyCategory.WORD,
    val dailyLoading: Boolean = false,
    val dailyPages: Map<DailyCategory, DailyLearningPage> = emptyMap(),
    val dailyError: String? = null,

    val fullscreenImageUrl: String? = null,
    val fullscreenImageTitle: String = ""
) {
    val unreadNoticeCount: Int
        get() = notifications?.items?.count { it.isUnread } ?: 0
}

class AnvayaViewModel(application: Application) : AndroidViewModel(application) {

    val repository = AnvayaRepository()
    private val prefs = application.getSharedPreferences(AnvayaConstants.PREFS_NAME, Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        AnvayaUiState(
            savedUserId = prefs.getString(AnvayaConstants.KEY_SAVED_USER_ID, "").orEmpty()
        )
    )
    val uiState: StateFlow<AnvayaUiState> = _uiState.asStateFlow()

    init {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            launch { loadPublicPortal() }
            launch { loadDailyCategory(DailyCategory.WORD) }

            val sessionResult = repository.checkExistingSession()
            val dashboard = sessionResult.getOrNull()
            if (dashboard != null) {
                _uiState.update {
                    it.copy(
                        checkingSession = false,
                        isAuthenticated = true,
                        dashboard = dashboard,
                        dashboardError = null
                    )
                }
                preloadStudentModules()
            } else {
                _uiState.update {
                    it.copy(
                        checkingSession = false,
                        isAuthenticated = false
                    )
                }
            }
        }
    }

    private fun preloadStudentModules() {
        loadAttendance()
        loadTimetable()
        loadInternalMarks()
        loadSubjects()
        loadNotifications()
    }

    fun loadPublicPortal() {
        viewModelScope.launch {
            _uiState.update { it.copy(publicLoading = true, publicError = null) }
            repository.fetchPublicPortal()
                .onSuccess { data ->
                    _uiState.update { it.copy(publicLoading = false, publicData = data, publicError = null) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            publicLoading = false,
                            publicError = err.localizedMessage ?: "Unable to load live placement updates."
                        )
                    }
                }
        }
    }

    fun loadDailyCategory(category: DailyCategory, targetUrl: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(selectedDailyCategory = category, dailyLoading = true, dailyError = null)
            }
            repository.fetchDailyLearning(category, targetUrl)
                .onSuccess { page ->
                    _uiState.update { state ->
                        state.copy(
                            dailyLoading = false,
                            dailyPages = state.dailyPages + (category to page),
                            dailyError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            dailyLoading = false,
                            dailyError = err.localizedMessage ?: "Unable to load ${category.title}."
                        )
                    }
                }
        }
    }

    fun selectDailyCategory(category: DailyCategory) {
        val existing = _uiState.value.dailyPages[category]
        if (existing != null) {
            _uiState.update { it.copy(selectedDailyCategory = category, dailyError = null) }
        } else {
            loadDailyCategory(category)
        }
    }

    fun signIn(userId: String, password: String, rememberUserId: Boolean) {
        val trimmedId = userId.trim()
        if (trimmedId.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(loginError = "Please enter both User ID / Email and password.") }
            return
        }

        if (rememberUserId) {
            prefs.edit().putString(AnvayaConstants.KEY_SAVED_USER_ID, trimmedId).apply()
        } else {
            prefs.edit().remove(AnvayaConstants.KEY_SAVED_USER_ID).apply()
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoggingIn = true,
                    loginError = null,
                    savedUserId = if (rememberUserId) trimmedId else ""
                )
            }
            when (val result = repository.login(trimmedId, password)) {
                is LoginResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            isAuthenticated = true,
                            inGuestMode = false,
                            activeTab = MainTab.HOME,
                            dashboard = result.dashboard,
                            dashboardError = null,
                            portalTargetUrl = result.dashboard.pageUrl.ifBlank { AnvayaConstants.DASHBOARD_URL },
                            loginError = null
                        )
                    }
                    preloadStudentModules()
                }
                is LoginResult.InvalidCredentials -> {
                    _uiState.update { it.copy(isLoggingIn = false, loginError = result.message) }
                }
                is LoginResult.FallbackToWebView -> {
                    _uiState.update {
                        it.copy(
                            isLoggingIn = false,
                            inGuestMode = true,
                            activeTab = MainTab.PORTAL,
                            portalTargetUrl = AnvayaConstants.LOGIN_URL,
                            loginError = null
                        )
                    }
                }
                is LoginResult.NetworkError -> {
                    _uiState.update { it.copy(isLoggingIn = false, loginError = result.message) }
                }
            }
        }
    }

    fun openWebViewLogin() {
        _uiState.update {
            it.copy(
                inGuestMode = true,
                activeTab = MainTab.PORTAL,
                portalTargetUrl = AnvayaConstants.LOGIN_URL,
                loginError = null
            )
        }
    }

    fun continueAsGuest() {
        _uiState.update {
            it.copy(
                inGuestMode = true,
                activeTab = MainTab.HOME,
                loginError = null
            )
        }
        if (_uiState.value.publicData == null) loadPublicPortal()
        if (_uiState.value.dailyPages[DailyCategory.WORD] == null) loadDailyCategory(DailyCategory.WORD)
    }

    fun returnToLogin() {
        _uiState.update { it.copy(inGuestMode = false, loginError = null) }
    }

    fun clearLoginError() {
        _uiState.update { it.copy(loginError = null) }
    }

    fun requestPasswordReset(userId: String) {
        if (userId.isBlank()) {
            _uiState.update { it.copy(forgotPasswordFeedback = false to "Please enter your User ID.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(forgotPasswordLoading = true, forgotPasswordFeedback = null) }
            repository.requestPasswordReset(userId)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(forgotPasswordLoading = false, forgotPasswordFeedback = res.success to res.message)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            forgotPasswordLoading = false,
                            forgotPasswordFeedback = false to (err.localizedMessage ?: "Request failed. Try again.")
                        )
                    }
                }
        }
    }

    fun clearForgotPasswordFeedback() {
        _uiState.update { it.copy(forgotPasswordFeedback = null) }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(dashboardLoading = true, dashboardError = null) }
            repository.fetchDashboard()
                .onSuccess { data ->
                    if (data == null) {
                        handleSessionExpired()
                    } else {
                        _uiState.update {
                            it.copy(
                                dashboardLoading = false,
                                isAuthenticated = true,
                                dashboard = data,
                                dashboardError = null
                            )
                        }
                        preloadStudentModules()
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            dashboardLoading = false,
                            dashboardError = err.localizedMessage ?: "Unable to sync dashboard."
                        )
                    }
                }
        }
    }

    fun loadAttendance(courseHistoryUrl: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(attendanceLoading = true, attendanceError = null) }
            repository.fetchAttendance(courseHistoryUrl)
                .onSuccess { data ->
                    _uiState.update { it.copy(attendanceLoading = false, attendance = data, attendanceError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(attendanceLoading = false, attendanceError = err.localizedMessage ?: "Unable to load attendance.")
                    }
                }
        }
    }

    fun loadBiometric() {
        viewModelScope.launch {
            _uiState.update { it.copy(biometricLoading = true, biometricError = null) }
            repository.fetchBiometric()
                .onSuccess { data ->
                    _uiState.update { it.copy(biometricLoading = false, biometric = data, biometricError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(biometricLoading = false, biometricError = err.localizedMessage ?: "Unable to load biometric logs.")
                    }
                }
        }
    }

    fun loadTimetable() {
        viewModelScope.launch {
            _uiState.update { it.copy(timetableLoading = true, timetableError = null) }
            repository.fetchTimetable()
                .onSuccess { data ->
                    _uiState.update { it.copy(timetableLoading = false, timetable = data, timetableError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(timetableLoading = false, timetableError = err.localizedMessage ?: "Unable to load timetable.")
                    }
                }
        }
    }

    fun loadInternalMarks() {
        viewModelScope.launch {
            _uiState.update { it.copy(marksLoading = true, marksError = null) }
            repository.fetchInternalMarks()
                .onSuccess { data ->
                    _uiState.update { it.copy(marksLoading = false, internalMarks = data, marksError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(marksLoading = false, marksError = err.localizedMessage ?: "Unable to load internal marks.")
                    }
                }
        }
    }

    fun loadSubjects() {
        viewModelScope.launch {
            _uiState.update { it.copy(subjectsLoading = true, subjectsError = null) }
            repository.fetchSubjects()
                .onSuccess { data ->
                    _uiState.update { it.copy(subjectsLoading = false, subjects = data, subjectsError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(subjectsLoading = false, subjectsError = err.localizedMessage ?: "Unable to load subjects.")
                    }
                }
        }
    }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.update { it.copy(notificationsLoading = true, notificationsError = null) }
            repository.fetchNotifications()
                .onSuccess { data ->
                    _uiState.update { it.copy(notificationsLoading = false, notifications = data, notificationsError = null) }
                }
                .onFailure { err ->
                    if (err is SessionExpiredException) handleSessionExpired()
                    else _uiState.update {
                        it.copy(notificationsLoading = false, notificationsError = err.localizedMessage ?: "Unable to load notifications.")
                    }
                }
        }
    }

    fun onWebViewPageAuthenticated(url: String) {
        if (url.contains("/student/", ignoreCase = true) && !_uiState.value.isAuthenticated) {
            _uiState.update {
                it.copy(isAuthenticated = true, inGuestMode = false, portalTargetUrl = url)
            }
            refreshDashboard()
        }
    }

    fun onWebViewSessionExpired() {
        if (_uiState.value.isAuthenticated) handleSessionExpired()
    }

    private fun handleSessionExpired() {
        repository.signOut()
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                dashboard = null,
                attendance = null,
                biometric = null,
                timetable = null,
                internalMarks = null,
                subjects = null,
                notifications = null,
                loginError = "Your session expired. Please sign in again."
            )
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
        when (tab) {
            MainTab.ATTEND -> if (_uiState.value.attendance == null && !_uiState.value.attendanceLoading) loadAttendance()
            MainTab.CLASSES -> {
                if (_uiState.value.timetable == null && !_uiState.value.timetableLoading) loadTimetable()
                if (_uiState.value.internalMarks == null && !_uiState.value.marksLoading) loadInternalMarks()
                if (_uiState.value.subjects == null && !_uiState.value.subjectsLoading) loadSubjects()
            }
            MainTab.NOTICES -> if (_uiState.value.notifications == null && !_uiState.value.notificationsLoading) loadNotifications()
            MainTab.PLACEMENTS -> if (_uiState.value.publicData == null && !_uiState.value.publicLoading) loadPublicPortal()
            MainTab.DAILY -> if (_uiState.value.dailyPages[_uiState.value.selectedDailyCategory] == null && !_uiState.value.dailyLoading) loadDailyCategory(_uiState.value.selectedDailyCategory)
            else -> Unit
        }
    }

    fun openPortalUrl(url: String) {
        // Intercept native-supported modules for a fast, rich native experience
        when {
            url.endsWith("/student/attendance.php") -> selectTab(MainTab.ATTEND)
            url.endsWith("/student/student_timetable.php") -> selectTab(MainTab.CLASSES)
            url.endsWith("/student/notifications.php") -> selectTab(MainTab.NOTICES)
            else -> _uiState.update { it.copy(portalTargetUrl = url, activeTab = MainTab.PORTAL) }
        }
    }

    fun openFullscreenImage(url: String, title: String) {
        _uiState.update { it.copy(fullscreenImageUrl = url, fullscreenImageTitle = title) }
    }

    fun closeFullscreenImage() {
        _uiState.update { it.copy(fullscreenImageUrl = null, fullscreenImageTitle = "") }
    }

    fun signOut() {
        repository.signOut()
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                inGuestMode = false,
                activeTab = MainTab.HOME,
                dashboard = null,
                attendance = null,
                biometric = null,
                timetable = null,
                internalMarks = null,
                subjects = null,
                notifications = null,
                portalTargetUrl = AnvayaConstants.DASHBOARD_URL,
                loginError = null
            )
        }
    }
}
