package com.mlritm.anvaya

import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.DailyCategory
import com.mlritm.anvaya.data.parsers.AttendanceParser
import com.mlritm.anvaya.data.parsers.DailyLearningParser
import com.mlritm.anvaya.data.parsers.DashboardParser
import com.mlritm.anvaya.data.parsers.InternalMarksParser
import com.mlritm.anvaya.data.parsers.NotificationsParser
import com.mlritm.anvaya.data.parsers.PublicPageParser
import com.mlritm.anvaya.data.parsers.SubjectsParser
import com.mlritm.anvaya.data.parsers.TimetableParser
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ParsersUnitTest {

    @Test
    fun parsesPlacementTickerWithoutDuplicatingLoop() {
        val sampleHtml = """
            <div class="news-bar">
              <div class="news-label"><span>Campus Placements 2026</span></div>
              <div class="marquee-content">COGNIZANT (72) &nbsp;•&nbsp; TCS (53) &nbsp;•&nbsp; INFOSYS (27)</div>
              <div class="marquee-content">COGNIZANT (72) &nbsp;•&nbsp; TCS (53) &nbsp;•&nbsp; INFOSYS (27)</div>
            </div>
        """.trimIndent()
        val result = PublicPageParser.parsePublicPortal(sampleHtml)
        assertEquals(3, result.companyCount)
        assertEquals(152, result.totalOffers)
        assertEquals("Cognizant", result.topRecruiter?.name)
    }

    @Test
    fun detectsLoginPageAndAlertMessage() {
        val html = """
            <div class="login-card">
              <div class="login-alert">Invalid User ID or password.</div>
              <form method="post"><input name="user_id"><input name="password" type="password"></form>
            </div>
        """.trimIndent()
        val doc = Jsoup.parse(html)
        assertTrue(PublicPageParser.isLoginPage(doc, AnvayaConstants.LOGIN_URL))
        assertEquals("Invalid User ID or password.", PublicPageParser.extractLoginError(doc))
    }

    @Test
    fun parsesDailyLearningCalendarAndActivityCard() {
        val html = """
            <div class="dlf-wrapper">
              <div class="eyebrow">MAKE TIME TO THINK</div>
              <h1>Question of the Day</h1>
              <div class="tips"><div class="tip"><span>1</span>Read carefully.</div></div>
              <div class="monthbar"><strong>December 2026</strong></div>
              <div class="grid">
                <a class="day selected" href="?month=2026-12&date=2026-12-01&open=1" data-preview-count="1" aria-current="date">1<span class="dot"></span></a>
                <a class="day" href="?month=2026-12&date=2026-12-02&open=1">2</a>
              </div>
              <div class="results">
                <div class="selectedbar"><h3>01 December 2026</h3><span class="count">1 activity</span></div>
                <article class="post"><h4>Question of the Day</h4><img src="frontend_image.php?id=87"></article>
              </div>
            </div>
        """.trimIndent()
        val page = DailyLearningParser.parse(DailyCategory.QUESTION, html, "${AnvayaConstants.QUESTION_OF_DAY_URL}?month=2026-12")
        assertEquals(2, page.calendarDays.size)
        assertTrue(page.calendarDays[0].hasActivity)
        assertEquals("https://anvaya.pg.mlritm.ac.in/daily_learning/frontend_image.php?id=87", page.activities.first().imageUrl)
    }

    @Test
    fun parsesRealDashboardShellStructureAndRemapsDeadLinks() {
        val html = """
            <main><div class="dashboard-shell">
              <section class="hero">
                <h1>Welcome back, Sample Student!</h1>
                <div class="hero-meta"><span>20XX1A0001</span><span>B.Tech. · IT</span><span>2026-27</span></div>
                <div class="hero-status">Studying</div>
              </section>
              <div class="activity">
                <h3>Course Registration</h3><span class="badge">No pending items</span>
                <p>Closes: 2027-04-03 IST</p>
                <a href="/student/course_registration.php?report=1">Course Registration Report</a>
              </div>
              <div class="detail"><div class="detail-label">Roll Number / User ID</div><div class="detail-value">20XX1A0001</div></div>
              <a class="access" href="/student/fees.php"><strong>Fee Details</strong><small>Payment details</small></a>
              <a href="/student/hall_ticket.php">Hall Ticket</a>
              <a href="/student/internal_marks.php">Internal Marks</a>
              <a href="/student/results.php">Results</a>
              <div class="notice">Access your academic details above.</div>
            </div></main>
        """.trimIndent()

        val d = DashboardParser.parse(html, AnvayaConstants.DASHBOARD_URL)
        assertEquals("Sample Student", d.studentName)
        assertEquals("20XX1A0001", d.studentId)
        assertEquals("Studying", d.studentStatus)
        assertEquals(1, d.activities.size)
        assertEquals(AnvayaConstants.FEE_PAYMENTS_URL, d.quickAccess.first().url)
        assertTrue(d.menuItems.any { it.url == AnvayaConstants.EXAM_HALL_TICKET_URL })
        assertTrue(d.menuItems.none { it.url.endsWith("/results.php") || it.url.endsWith("/fees.php") || it.url.endsWith("/hall_ticket.php") })
    }

    @Test
    fun parsesAttendanceCourseCardsHistoryAndPdfMaterials() {
        val html = """
            <section class="attendance-hero">
              <div class="hero-soft">20XX1A0001 • B.Tech. • IT</div>
              <div class="display-5">78.50%</div>
              <span class="badge">Good Standing</span>
            </section>
            <a class="course-link" href="/student/attendance.php?course_id=1">
              <div class="card course-card">
                <div class="course-code">2280558</div>
                <h6>Cloud Computing</h6>
                <strong>80.00%</strong>
                <span><strong>8</strong> Present</span><span><strong>2</strong> Absent</span><span><strong>10</strong> Total</span>
              </div>
            </a>
            <table><tbody>
              <tr>
                <td><strong>24 Dec 2026</strong><div class="small">Thursday</div></td>
                <td><strong>2280558</strong><div class="small">Cloud Computing</div></td>
                <td>Period 2<div class="small">10:35 AM</div></td>
                <td>Virtualization<div class="small text-primary">CO1</div></td>
                <td><span class="badge">Present</span></td>
                <td><div class="material-links"><a href="/uploads/notes.pdf" title="Lecture 1.pdf">PDF</a></div></td>
                <td>-</td>
              </tr>
            </tbody></table>
        """.trimIndent()

        val att = AttendanceParser.parse(html)
        assertEquals("78.50%", att.overallPercentText)
        assertEquals(1, att.courses.size)
        assertEquals(8, att.courses[0].presentCount)
        assertEquals(1, att.history.size)
        assertTrue(att.history[0].isPresent)
        assertEquals("https://anvaya.pg.mlritm.ac.in/uploads/notes.pdf", att.history[0].materials.first().url)
    }

    @Test
    fun parsesTimetableInternalMarksSubjectsAndNotifications() {
        val ttHtml = """
            <div class="today-card">No Classes Today</div>
            <table>
              <thead><tr><th>Day</th><th><div class="slot-head">P1</div><div class="slot-time">09:40 AM - 10:35 AM</div></th><th class="break-cell"><div class="slot-head">Lunch</div><div class="slot-time">12:25 PM - 01:15 PM</div></th></tr></thead>
              <tbody><tr><th>Monday</th><td><div class="class-box"><div class="course-code">2280596</div><div class="course-name">PS-II</div><div class="faculty-name">FACULTY A</div><div class="room-text">MV-208A</div></div></td><td class="break-cell">Lunch</td></tr></tbody>
            </table>
            <table><tbody><tr><td>01 Feb 2027</td><td>CIE-I Exams</td></tr></tbody></table>
            <table><tbody><tr><td>25 Dec 2026</td><td>Christmas</td></tr></tbody></table>
        """.trimIndent()
        val tt = TimetableParser.parse(ttHtml)
        assertEquals("No Classes Today", tt.todayNotice)
        assertEquals(1, tt.days.size)
        assertEquals("MV-208A", tt.days[0].slots[0].room)
        assertTrue(tt.days[0].slots[1].isBreak)
        assertEquals(1, tt.academicCalendar.size)
        assertEquals(1, tt.holidays.size)

        val imHtml = """
            <div class="sm"><table><tbody><tr>
              <td><strong>2280558</strong><br>Cloud Computing<small>Program Elective</small></td>
              <td>26</td><td>4</td><td>5</td><td>35</td><td>24</td><td>5</td><td>4</td><td>33</td><td>34</td>
            </tr></tbody></table></div>
        """.trimIndent()
        val im = InternalMarksParser.parse(imHtml)
        assertEquals(1, im.rows.size)
        assertEquals("34", im.rows[0].finalAverage)

        val subjHtml = """
            <div class="subject-card"><div class="course-code">2280558</div><h5>Cloud Computing</h5><div class="small text-muted">CC</div><div class="info-line">Faculty Name</div><div class="info-line">Regulation: R22</div></div>
        """.trimIndent()
        val subj = SubjectsParser.parse(subjHtml)
        assertEquals(1, subj.subjects.size)
        assertEquals("Regulation: R22", subj.subjects[0].regulation)

        val notifHtml = """
            <div class="an-card" data-category="placements" data-unread="yes">
              <div class="an-meta"><span class="an-chip">Latest News</span><time>07 Dec 2026</time></div>
              <h3>Campus Drive Alert</h3>
              <p class="an-message">Report at Lab MG010.</p>
            </div>
        """.trimIndent()
        val notif = NotificationsParser.parse(notifHtml)
        assertEquals(1, notif.items.size)
        assertTrue(notif.items[0].isUnread)
        assertFalse(notif.items[0].title.isBlank())
    }
}
