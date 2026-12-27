package com.mlritm.anvaya.data

import com.mlritm.anvaya.data.parsers.AttendanceParser
import com.mlritm.anvaya.data.parsers.BiometricParser
import com.mlritm.anvaya.data.parsers.DailyLearningParser
import com.mlritm.anvaya.data.parsers.DashboardParser
import com.mlritm.anvaya.data.parsers.InternalMarksParser
import com.mlritm.anvaya.data.parsers.NotificationsParser
import com.mlritm.anvaya.data.parsers.PublicPageParser
import com.mlritm.anvaya.data.parsers.SubjectsParser
import com.mlritm.anvaya.data.parsers.TimetableParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException
import java.util.concurrent.TimeUnit

class AnvayaRepository(
    val cookieJar: WebViewCookieJar = WebViewCookieJar()
) {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .cookieJar(cookieJar)
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(AnvayaConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(AnvayaConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(AnvayaConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", AnvayaConstants.USER_AGENT)
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .header("Accept-Language", "en-IN,en-US;q=0.9,en;q=0.8")
                .build()
            chain.proceed(request)
        }
        .build()

    // Cookieless client so public pages (like index.php's placements ticker) don't redirect to dashboard when signed in.
    private val publicClient: OkHttpClient = client.newBuilder()
        .cookieJar(okhttp3.CookieJar.NO_COOKIES)
        .build()

    suspend fun fetchPublicPortal(): Result<PublicPortalData> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(AnvayaConstants.LOGIN_URL)
                .get()
                .build()
            publicClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Server returned HTTP ${response.code}")
                }
                val html = response.body?.string().orEmpty()
                PublicPageParser.parsePublicPortal(html)
            }
        }
    }

    suspend fun fetchDailyLearning(
        category: DailyCategory,
        targetUrl: String? = null
    ): Result<DailyLearningPage> = withContext(Dispatchers.IO) {
        runCatching {
            val safeUrl = sanitizePortalUrl(targetUrl) ?: category.endpointUrl
            val (html, finalUrl) = executeGet(safeUrl)
            DailyLearningParser.parse(category, html, finalUrl)
        }
    }

    suspend fun checkExistingSession(): Result<StudentDashboardData?> = withContext(Dispatchers.IO) {
        runCatching {
            if (!cookieJar.hasSessionCookie()) return@runCatching null
            fetchDashboardInternal()
        }
    }

    suspend fun fetchDashboard(): Result<StudentDashboardData?> = withContext(Dispatchers.IO) {
        runCatching { fetchDashboardInternal() }
    }

    suspend fun fetchAttendance(courseHistoryUrl: String? = null): Result<AttendanceData> = withContext(Dispatchers.IO) {
        runCatching {
            val url = sanitizePortalUrl(courseHistoryUrl) ?: AnvayaConstants.ATTENDANCE_URL
            val (html, finalUrl) = executeGet(url)
            ensureAuthenticated(html, finalUrl)
            AttendanceParser.parse(html, finalUrl)
        }
    }

    suspend fun fetchBiometric(): Result<BiometricData> = withContext(Dispatchers.IO) {
        runCatching {
            val (html, finalUrl) = executeGet(AnvayaConstants.BIOMETRIC_URL)
            ensureAuthenticated(html, finalUrl)
            BiometricParser.parse(html, finalUrl)
        }
    }

    suspend fun fetchTimetable(): Result<TimetableData> = withContext(Dispatchers.IO) {
        runCatching {
            val (html, finalUrl) = executeGet(AnvayaConstants.TIMETABLE_URL)
            ensureAuthenticated(html, finalUrl)
            TimetableParser.parse(html, finalUrl)
        }
    }

    suspend fun fetchInternalMarks(): Result<InternalMarksData> = withContext(Dispatchers.IO) {
        runCatching {
            val (html, finalUrl) = executeGet(AnvayaConstants.INTERNAL_MARKS_URL)
            ensureAuthenticated(html, finalUrl)
            InternalMarksParser.parse(html, finalUrl)
        }
    }

    suspend fun fetchSubjects(): Result<SubjectsData> = withContext(Dispatchers.IO) {
        runCatching {
            val (html, finalUrl) = executeGet(AnvayaConstants.SUBJECTS_URL)
            ensureAuthenticated(html, finalUrl)
            SubjectsParser.parse(html, finalUrl)
        }
    }

    suspend fun fetchNotifications(): Result<NotificationsData> = withContext(Dispatchers.IO) {
        runCatching {
            val (html, finalUrl) = executeGet(AnvayaConstants.NOTIFICATIONS_URL)
            ensureAuthenticated(html, finalUrl)
            NotificationsParser.parse(html, finalUrl)
        }
    }

    private fun fetchDashboardInternal(): StudentDashboardData? {
        val (html, finalUrl) = executeGet(AnvayaConstants.DASHBOARD_URL)
        val doc = Jsoup.parse(html, finalUrl)
        return if (PublicPageParser.isLoginPage(doc, finalUrl)) null else DashboardParser.parse(html, finalUrl)
    }

    private fun ensureAuthenticated(html: String, finalUrl: String) {
        val doc = Jsoup.parse(html, finalUrl)
        if (PublicPageParser.isLoginPage(doc, finalUrl)) {
            throw SessionExpiredException()
        }
    }

    suspend fun login(userId: String, password: String): LoginResult = withContext(Dispatchers.IO) {
        try {
            val (loginPageHtml, loginPageUrl) = executeGet(AnvayaConstants.LOGIN_URL)
            val loginDoc = Jsoup.parse(loginPageHtml, loginPageUrl)
            val hasCaptcha = loginDoc.selectFirst(".g-recaptcha, .h-captcha, .cf-turnstile, iframe[src*=captcha i]") != null
            if (hasCaptcha) {
                return@withContext LoginResult.FallbackToWebView(
                    "Security verification detected. Please complete sign-in in the portal view."
                )
            }

            val formBuilder = FormBody.Builder()
                .add("user_id", userId.trim())
                .add("password", password)
                .add("login", "")

            val form = loginDoc.selectFirst("form[method=post], form")
            form?.select("input[type=hidden]")?.forEach { hidden ->
                val name = hidden.attr("name")
                if (name.isNotBlank() && name != "user_id" && name != "password" && name != "login") {
                    formBuilder.add(name, hidden.attr("value"))
                }
            }

            val postActionUrl = form?.absUrl("action")
                ?.takeIf { it.isNotBlank() && it.startsWith("https://${AnvayaConstants.HOST}") }
                ?: AnvayaConstants.LOGIN_URL

            val request = Request.Builder()
                .url(postActionUrl)
                .header("Referer", AnvayaConstants.LOGIN_URL)
                .header("Origin", AnvayaConstants.BASE_URL)
                .post(formBuilder.build())
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val finalUrl = response.request.url.toString()
                val doc = Jsoup.parse(body, finalUrl)

                if (!response.isSuccessful && response.code !in 300..399) {
                    return@withContext LoginResult.NetworkError(
                        "Portal returned HTTP ${response.code}. Please try again."
                    )
                }

                if (PublicPageParser.isLoginPage(doc, finalUrl)) {
                    val errorMsg = PublicPageParser.extractLoginError(doc)
                        ?: "Invalid User ID or password. Please check your credentials."
                    return@withContext LoginResult.InvalidCredentials(errorMsg)
                }

                val dashboardHtml: String
                val dashboardUrl: String
                if (finalUrl.contains("/student/dashboard.php", ignoreCase = true)) {
                    dashboardHtml = body
                    dashboardUrl = finalUrl
                } else {
                    val (dashBody, dashFinal) = executeGet(AnvayaConstants.DASHBOARD_URL)
                    val dashDoc = Jsoup.parse(dashBody, dashFinal)
                    if (!PublicPageParser.isLoginPage(dashDoc, dashFinal)) {
                        dashboardHtml = dashBody
                        dashboardUrl = dashFinal
                    } else {
                        dashboardHtml = body
                        dashboardUrl = finalUrl
                    }
                }

                LoginResult.Success(DashboardParser.parse(dashboardHtml, dashboardUrl))
            }
        } catch (e: IOException) {
            LoginResult.NetworkError(
                e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Could not reach anvaya.pg.mlritm.ac.in. Check your internet connection."
            )
        } catch (e: Exception) {
            LoginResult.NetworkError(e.localizedMessage ?: "Sign-in failed unexpectedly.")
        }
    }

    suspend fun requestPasswordReset(userId: String): Result<PasswordResetResult> = withContext(Dispatchers.IO) {
        runCatching {
            val formBody = FormBody.Builder()
                .add("user_id", userId.trim())
                .build()
            val request = Request.Builder()
                .url(AnvayaConstants.FORGOT_PASSWORD_URL)
                .header("Referer", AnvayaConstants.FORGOT_PASSWORD_URL)
                .header("Origin", AnvayaConstants.BASE_URL)
                .post(formBody)
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val doc = Jsoup.parse(body, response.request.url.toString())
                val (ok, message) = PublicPageParser.extractForgotPasswordMessage(doc)
                PasswordResetResult(success = ok, message = message)
            }
        }
    }

    fun signOut() {
        cookieJar.clearAll()
    }

    private fun executeGet(url: String): Pair<String, String> {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Server returned HTTP ${response.code} for $url")
            }
            val body = response.body?.string().orEmpty()
            val finalUrl = response.request.url.toString()
            return body to finalUrl
        }
    }

    private fun sanitizePortalUrl(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return if (raw.startsWith("https://${AnvayaConstants.HOST}")) raw else null
    }
}

class SessionExpiredException : IOException("Your session has expired. Please sign in again.")
