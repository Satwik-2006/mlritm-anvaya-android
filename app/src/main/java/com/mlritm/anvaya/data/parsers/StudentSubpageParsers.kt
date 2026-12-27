package com.mlritm.anvaya.data.parsers

import com.mlritm.anvaya.data.AcademicDetail
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.AttendanceData
import com.mlritm.anvaya.data.AttendanceMaterial
import com.mlritm.anvaya.data.AttendanceRecord
import com.mlritm.anvaya.data.BiometricData
import com.mlritm.anvaya.data.BiometricRecord
import com.mlritm.anvaya.data.CalendarEventItem
import com.mlritm.anvaya.data.CourseAttendance
import com.mlritm.anvaya.data.InternalMarkRow
import com.mlritm.anvaya.data.InternalMarksData
import com.mlritm.anvaya.data.NotificationItem
import com.mlritm.anvaya.data.NotificationsData
import com.mlritm.anvaya.data.SubjectItem
import com.mlritm.anvaya.data.SubjectsData
import com.mlritm.anvaya.data.TimetableData
import com.mlritm.anvaya.data.TimetableDay
import com.mlritm.anvaya.data.TimetableSlot
import org.jsoup.Jsoup

object AttendanceParser {

    private val percentRegex = Regex("""(\d+(?:\.\d+)?)\s*%""")
    private val countRegex = Regex("""(\d+)\s*(Present|Absent|Total|Classes|Conducted)""", RegexOption.IGNORE_CASE)

    fun parse(html: String, baseUrl: String = AnvayaConstants.ATTENDANCE_URL): AttendanceData {
        val doc = Jsoup.parse(html, baseUrl)
        val hero = doc.selectFirst(".attendance-hero")

        val overallText = hero?.selectFirst(".display-5, .display-4, .display-6")?.text()?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: percentRegex.find(hero?.text().orEmpty())?.value
            ?: "0%"

        val overallVal = percentRegex.find(overallText)?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 0f
        val statusBadge = hero?.selectFirst(".badge")?.text()?.trim().orEmpty()
            .ifEmpty { if (overallVal >= 75f) "Good Standing" else "Below 75%" }
        val academicMeta = hero?.select(".hero-soft, span")
            ?.map { it.text().replace(Regex("\\s+"), " ").trim() }
            ?.firstOrNull { it.contains("•") || it.contains("B.Tech", true) }
            .orEmpty()

        val courses = doc.select(".course-link").mapNotNull { link ->
            val card = link.selectFirst(".course-card") ?: return@mapNotNull null
            val code = card.selectFirst(".course-code")?.text()?.trim().orEmpty()
            val name = card.selectFirst("h6, h5")?.text()?.trim().orEmpty()
            if (name.isEmpty() && code.isEmpty()) return@mapNotNull null

            val cardText = card.text().replace(Regex("\\s+"), " ")
            val pctText = percentRegex.find(cardText)?.value ?: "0%"
            val pctVal = percentRegex.find(pctText)?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: 0f

            var present = 0
            var absent = 0
            var total = 0
            countRegex.findAll(cardText).forEach { m ->
                val num = m.groupValues[1].toIntOrNull() ?: 0
                when (m.groupValues[2].lowercase()) {
                    "present" -> present = num
                    "absent" -> absent = num
                    "total", "classes", "conducted" -> total = num
                }
            }
            if (total == 0 && (present > 0 || absent > 0)) total = present + absent

            CourseAttendance(
                courseCode = code,
                courseName = name,
                percentageText = pctText,
                percentageValue = pctVal,
                presentCount = present,
                absentCount = absent,
                totalCount = total,
                historyUrl = link.absUrl("href").takeIf { it.startsWith("https://${AnvayaConstants.HOST}") }
            )
        }

        val history = doc.select("table tbody tr").mapNotNull { tr ->
            val tds = tr.select("td")
            if (tds.size < 5) return@mapNotNull null

            val date = tds[0].selectFirst("strong")?.text()?.trim() ?: tds[0].text().trim()
            val weekday = tds[0].selectFirst(".small, .text-muted")?.text()?.trim().orEmpty()

            val courseCode = tds[1].selectFirst("strong")?.text()?.trim().orEmpty()
            val courseName = tds[1].selectFirst(".small, .text-muted")?.text()?.trim()
                ?: tds[1].text().replace(courseCode, "").trim()

            val periodRaw = tds[2].ownText().trim().ifEmpty { tds[2].text().trim() }
            val time = tds[2].selectFirst(".small, .text-muted")?.text()?.trim().orEmpty()
            val period = periodRaw.replace(time, "").trim()

            val coTag = tds[3].selectFirst(".text-primary, .small")?.text()?.trim().orEmpty()
            val topic = tds[3].ownText().trim().ifEmpty { tds[3].text().replace(coTag, "").trim() }

            val statusText = tds[4].text().replace(Regex("\\s+"), " ").trim()
            val isPresent = statusText.contains("present", ignoreCase = true)

            val materials = if (tds.size > 5) {
                tds[5].select("a[href]").mapNotNull { a ->
                    val href = a.absUrl("href").takeIf { it.startsWith("https://${AnvayaConstants.HOST}") }
                        ?: return@mapNotNull null
                    val title = a.attr("title").trim()
                        .ifEmpty { a.attr("aria-label").trim() }
                        .ifEmpty { "Class Material" }
                    AttendanceMaterial(title = title, url = href)
                }
            } else emptyList()

            val remarks = if (tds.size > 6) tds[6].text().replace(Regex("\\s+"), " ").trim() else ""

            AttendanceRecord(
                date = date,
                weekday = weekday,
                courseCode = courseCode,
                courseName = courseName,
                period = period,
                time = time,
                topic = topic,
                coTag = coTag,
                status = statusText,
                isPresent = isPresent,
                remarks = remarks,
                materials = materials
            )
        }

        return AttendanceData(
            overallPercentText = overallText,
            overallPercentValue = overallVal,
            statusBadge = statusBadge,
            academicMeta = academicMeta,
            courses = courses,
            history = history
        )
    }
}

object BiometricParser {
    fun parse(html: String, baseUrl: String = AnvayaConstants.BIOMETRIC_URL): BiometricData {
        val doc = Jsoup.parse(html, baseUrl)
        val summary = doc.select("ul.list-unstyled li, .card .small")
            .map { it.text().replace(Regex("\\s+"), " ").trim() }
            .filter { it.length in 5..80 }
            .distinct()
            .take(6)

        val records = doc.select("table tbody tr").mapNotNull { tr ->
            val tds = tr.select("td")
            if (tds.size < 5) return@mapNotNull null
            BiometricRecord(
                date = tds[0].text().trim(),
                inTime = tds[1].text().trim(),
                outTime = tds[2].text().trim(),
                duration = tds[3].text().trim(),
                status = tds[4].text().trim()
            )
        }
        return BiometricData(summaryItems = summary, records = records)
    }
}

object TimetableParser {
    fun parse(html: String, baseUrl: String = AnvayaConstants.TIMETABLE_URL): TimetableData {
        val doc = Jsoup.parse(html, baseUrl)
        val heading = doc.selectFirst(".student-hero h1, .student-hero h2, h1")
            ?.text()?.trim().orEmpty().ifEmpty { "My Timetable" }

        val contextInfo = doc.select(".context-item").mapNotNull { el ->
            val label = el.selectFirst(".context-label")?.text()?.trim().orEmpty()
            val value = el.selectFirst(".context-value")?.text()?.trim().orEmpty()
            if (label.isNotEmpty() && value.isNotEmpty()) AcademicDetail(label, value) else null
        }

        val todayNotice = doc.selectFirst(".today-card")
            ?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()

        val tables = doc.select("table")
        val days = mutableListOf<TimetableDay>()
        if (tables.isNotEmpty()) {
            val ttTable = tables[0]
            val headerCells = ttTable.select("thead th, tr:first-child th").drop(1)
            val slotMeta = headerCells.map { th ->
                val label = th.selectFirst(".slot-head")?.text()?.trim() ?: th.ownText().trim()
                val time = th.selectFirst(".slot-time")?.text()?.trim().orEmpty()
                val isBreak = th.hasClass("break-cell") || label.contains("lunch", true) || label.contains("break", true)
                Triple(label, time, isBreak)
            }

            ttTable.select("tbody tr").forEach { tr ->
                val dayName = tr.selectFirst("th")?.text()?.trim().orEmpty()
                if (dayName.isEmpty()) return@forEach
                val tds = tr.select("td")
                val slots = mutableListOf<TimetableSlot>()
                var colIdx = 0
                for (td in tds) {
                    val span = td.attr("colspan").toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val meta = slotMeta.getOrNull(colIdx) ?: Triple("P${colIdx + 1}", "", false)
                    val classBox = td.selectFirst(".class-box")
                    val isBreak = meta.third || td.hasClass("break-cell") || td.text().trim().equals("Lunch", true)
                    if (isBreak) {
                        slots.add(TimetableSlot(meta.first, meta.second, true, "", "Lunch Break", "", ""))
                    } else if (classBox != null) {
                        slots.add(
                            TimetableSlot(
                                slotLabel = meta.first,
                                timeRange = meta.second,
                                isBreak = false,
                                courseCode = classBox.selectFirst(".course-code")?.text()?.trim().orEmpty(),
                                courseName = classBox.selectFirst(".course-name")?.text()?.trim().orEmpty(),
                                faculty = classBox.selectFirst(".faculty-name")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty(),
                                room = classBox.selectFirst(".room-text")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
                            )
                        )
                    } else {
                        val txt = td.text().replace(Regex("\\s+"), " ").trim()
                        if (txt.isNotEmpty() && txt != "-" && txt != "—") {
                            slots.add(TimetableSlot(meta.first, meta.second, false, "", txt, "", ""))
                        }
                    }
                    colIdx += span
                }
                days.add(TimetableDay(dayName = dayName, slots = slots))
            }
        }

        val academicCalendar = tables.getOrNull(1)?.let { parseEventTable(it) }.orEmpty()
        val holidays = tables.getOrNull(2)?.let { parseEventTable(it) }.orEmpty()

        return TimetableData(
            heading = heading,
            contextInfo = contextInfo,
            todayNotice = todayNotice,
            days = days,
            academicCalendar = academicCalendar,
            holidays = holidays
        )
    }

    private fun parseEventTable(table: org.jsoup.nodes.Element): List<CalendarEventItem> {
        return table.select("tbody tr").mapNotNull { tr ->
            val tds = tr.select("td")
            if (tds.size < 2) return@mapNotNull null
            val dates = tds[0].text().replace(Regex("\\s+"), " ").trim()
            val primary = tds[1].ownText().trim()
                .ifEmpty { tds[1].selectFirst("strong, .fw-semibold, div")?.text()?.trim().orEmpty() }
                .ifEmpty { tds[1].text().replace(Regex("\\s+"), " ").trim() }
            val detail = tds[1].text().replace(Regex("\\s+"), " ").trim()
                .removePrefix(primary).trim(' ', '-', '·', '|')
            if (dates.isEmpty() && primary.isEmpty()) null else CalendarEventItem(dates, primary, detail)
        }
    }
}

object InternalMarksParser {
    fun parse(html: String, baseUrl: String = AnvayaConstants.INTERNAL_MARKS_URL): InternalMarksData {
        val doc = Jsoup.parse(html, baseUrl)
        val heading = doc.selectFirst("main .sm-report h2, main .sm-report h3, .sm-report h2, main h2, main h1")
            ?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty().ifEmpty { "Internal Marks" }

        val rows = doc.select(".sm table tbody tr, table tbody tr").mapNotNull { tr ->
            val tds = tr.select("td")
            if (tds.size < 10) return@mapNotNull null
            val courseCell = tds[0]
            val code = courseCell.selectFirst("strong")?.text()?.trim().orEmpty()
            val type = courseCell.selectFirst("small")?.text()?.trim().orEmpty()
            val name = courseCell.text()
                .replace(code, "")
                .replace(type, "")
                .replace(Regex("\\s+"), " ")
                .trim()

            InternalMarkRow(
                courseCode = code,
                courseName = name.ifEmpty { code },
                courseType = type,
                cie1Written = tds[1].text().trim(),
                cie1Quiz = tds[2].text().trim(),
                cie1Cat = tds[3].text().trim(),
                cie1Total = tds[4].text().trim(),
                cie2Written = tds[5].text().trim(),
                cie2Quiz = tds[6].text().trim(),
                cie2Cat = tds[7].text().trim(),
                cie2Total = tds[8].text().trim(),
                finalAverage = tds[9].text().trim()
            )
        }

        return InternalMarksData(heading = heading, rows = rows)
    }
}

object SubjectsParser {
    fun parse(html: String, baseUrl: String = AnvayaConstants.SUBJECTS_URL): SubjectsData {
        val doc = Jsoup.parse(html, baseUrl)
        val heading = doc.selectFirst("main h3, main h4, .tab-pane.active h4, .tab-pane.show h4")
            ?.text()?.trim().orEmpty().ifEmpty { "My Subjects" }

        val cards = doc.select(".tab-pane.active .subject-card, .subject-card").mapNotNull { card ->
            val code = card.selectFirst(".course-code")?.text()?.trim().orEmpty()
            val name = card.selectFirst("h5, h6")?.text()?.trim().orEmpty()
            if (code.isEmpty() && name.isEmpty()) return@mapNotNull null
            val shortCode = card.selectFirst(".small.text-muted")?.text()?.trim().orEmpty()
            val infoLines = card.select(".info-line").map { it.text().replace(Regex("\\s+"), " ").trim() }
            val faculty = infoLines.firstOrNull { !it.contains("Regulation", true) }.orEmpty()
            val regulation = infoLines.firstOrNull { it.contains("Regulation", true) }.orEmpty()

            SubjectItem(
                courseCode = code,
                courseName = name,
                shortCode = shortCode,
                facultyName = faculty,
                regulation = regulation
            )
        }.distinctBy { it.courseCode + it.courseName }

        return SubjectsData(heading = heading, subjects = cards)
    }
}

object NotificationsParser {
    fun parse(html: String, baseUrl: String = AnvayaConstants.NOTIFICATIONS_URL): NotificationsData {
        val doc = Jsoup.parse(html, baseUrl)
        val items = doc.select(".an-card").mapIndexedNotNull { idx, card ->
            val title = card.selectFirst("h3, h4")?.text()?.trim().orEmpty()
            val message = card.selectFirst(".an-message, p")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
            if (title.isEmpty() && message.isEmpty()) return@mapIndexedNotNull null

            val category = card.attr("data-category").replaceFirstChar { it.titlecase() }.ifEmpty { "Campus" }
            val kindChip = card.selectFirst(".an-meta .an-chip")?.text()?.trim().orEmpty()
            val timeLabel = card.selectFirst(".an-meta time")?.text()?.trim().orEmpty()
            val isUnread = card.attr("data-unread").equals("yes", true)

            NotificationItem(
                id = "${idx}_${title.hashCode()}",
                category = category,
                kindLabel = kindChip,
                timestampLabel = timeLabel,
                isUnread = isUnread,
                title = title,
                message = message
            )
        }
        return NotificationsData(items = items)
    }
}
