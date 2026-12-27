package com.mlritm.anvaya.data.parsers

import com.mlritm.anvaya.data.AcademicDetail
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.DashboardActivityItem
import com.mlritm.anvaya.data.PortalMenuItem
import com.mlritm.anvaya.data.PortalMetric
import com.mlritm.anvaya.data.QuickAccessTile
import com.mlritm.anvaya.data.StudentDashboardData
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Exact live parser for ANVAYA ERP `.dashboard-shell` student dashboard (`/student/dashboard.php`).
 * Automatically maps dead HTTP-404 portal links to live HTTP-200 equivalents where available.
 */
object DashboardParser {

    fun parse(html: String, pageUrl: String): StudentDashboardData {
        val doc = Jsoup.parse(html, pageUrl)
        val pageTitle = doc.title().trim().ifEmpty { "Student Dashboard" }

        val hero = doc.selectFirst(".dashboard-shell .hero, section.hero")
        val rawGreeting = hero?.selectFirst("h1")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
        val studentName = rawGreeting
            .replace(Regex("^Welcome\\s+(back,?|[,\\s]+)", RegexOption.IGNORE_CASE), "")
            .trim('!', '.', ' ', ',')
            .takeIf { it.length in 2..64 }

        val greeting = if (rawGreeting.isNotBlank()) rawGreeting else "Student Dashboard"
        val programMeta = hero?.select(".hero-meta span")
            ?.map { it.text().replace(Regex("\\s+"), " ").trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()
        val studentStatus = hero?.selectFirst(".hero-status")
            ?.text()?.replace(Regex("\\s+"), " ")?.trim()

        val details = doc.select(".detail").mapNotNull { el ->
            val label = el.selectFirst(".detail-label")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
            val value = el.selectFirst(".detail-value")?.text()?.replace(Regex("\\s+"), " ")?.trim().orEmpty()
            if (label.isNotEmpty() && value.isNotEmpty()) AcademicDetail(label, value) else null
        }

        val studentId = details.firstOrNull { it.label.contains("Roll Number", true) || it.label.contains("User ID", true) }?.value
            ?: programMeta.firstOrNull { it.matches(Regex("[0-9A-Za-z]{8,14}")) }

        val activities = doc.select(".activity").mapNotNull { act ->
            val title = act.selectFirst("h3")?.text()?.trim().orEmpty()
            if (title.isEmpty()) return@mapNotNull null
            val badge = act.selectFirst(".badge")?.text()?.trim().orEmpty()
            val closingInfo = act.select("p")
                .map { it.text().replace(Regex("\\s+"), " ").trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" • ")
            val link = act.selectFirst("a[href]")
            val actionLabel = link?.text()?.trim().orEmpty().ifEmpty { "Open" }
            val actionUrl = link?.let { normalizeLiveUrl(it) }
            DashboardActivityItem(
                title = title,
                statusBadge = badge,
                closingInfo = closingInfo,
                actionLabel = actionLabel,
                actionUrl = actionUrl
            )
        }

        val metrics = doc.select(".stat").mapNotNull { stat ->
            val label = stat.selectFirst(".stat-label")?.text()?.trim().orEmpty()
            val value = stat.selectFirst(".stat-value, strong, h3, h4")?.text()?.trim()
                ?: stat.text().replace(label, "").replace(Regex("\\s+"), " ").trim().take(24)
            if (label.isEmpty() || value.isEmpty()) return@mapNotNull null
            val href = if (stat.tagName() == "a") normalizeLiveUrl(stat) else null
            PortalMetric(label = label, value = value, hrefUrl = href)
        }

        val quickAccess = doc.select("a.access").mapNotNull { a ->
            val title = a.selectFirst("strong")?.text()?.trim().orEmpty()
            val subtitle = a.selectFirst("small")?.text()?.trim().orEmpty()
            val url = normalizeLiveUrl(a) ?: return@mapNotNull null
            if (title.isEmpty()) return@mapNotNull null
            QuickAccessTile(title = title, subtitle = subtitle, url = url)
        }

        val notices = doc.select(".notice").mapNotNull { el ->
            el.text().replace(Regex("\\s+"), " ").trim().takeIf { it.length >= 10 }
        }.distinct()

        val menuItems = extractMenuItems(doc)

        return StudentDashboardData(
            pageUrl = pageUrl,
            pageTitle = pageTitle,
            studentName = studentName,
            studentId = studentId,
            programMeta = programMeta,
            studentStatus = studentStatus,
            greeting = greeting,
            avatarUrl = extractAvatarUrl(doc),
            activities = activities,
            details = details,
            quickAccess = quickAccess,
            metrics = metrics,
            menuItems = menuItems,
            notices = notices
        )
    }

    private fun extractAvatarUrl(doc: Document): String? {
        val img = doc.selectFirst(".profile-avatar img, .user-avatar, .user-area img") ?: return null
        return img.absUrl("src").takeIf { it.startsWith("https://${AnvayaConstants.HOST}") }
    }

    private fun extractMenuItems(doc: Document): List<PortalMenuItem> {
        val links = doc.select("a[href]")
        val seenUrls = mutableSetOf<String>()
        val items = mutableListOf<PortalMenuItem>()
        val ignoredLabels = setOf("logout", "dashboard", "my profile", "home", "")

        for (a in links) {
            val href = a.attr("href").trim()
            if (!href.startsWith("/student/")) continue
            val url = normalizeLiveUrl(a) ?: continue
            if (url.contains("logout", true)) continue
            val label = a.text().replace(Regex("\\s+"), " ").trim()
            if (label.length !in 2..40 || label.lowercase() in ignoredLabels) continue
            val baseKey = url.substringBefore("#")
            if (!seenUrls.add(baseKey)) continue

            val group = when {
                label.contains("attend", true) || label.contains("time", true) || label.contains("subject", true) || label.contains("course", true) -> "Academics"
                label.contains("exam", true) || label.contains("mark", true) || label.contains("hall", true) || label.contains("cie", true) -> "Examinations"
                label.contains("fee", true) || label.contains("pay", true) || label.contains("see", true) -> "Finance & Reg."
                label.contains("doc", true) || label.contains("cert", true) || label.contains("lor", true) -> "Documents"
                else -> "Services"
            }
            items.add(PortalMenuItem(title = label, url = baseKey, group = group))
        }
        return items
    }

    private fun normalizeLiveUrl(el: Element): String? {
        val raw = el.attr("href").trim()
        if (raw.isEmpty() || raw.startsWith("#") || raw.startsWith("javascript:", true)) return null
        val abs = el.absUrl("href").trim().ifEmpty {
            if (raw.startsWith("/")) "${AnvayaConstants.BASE_URL}$raw" else return null
        }
        if (!abs.startsWith("https://${AnvayaConstants.HOST}")) return null

        val pathOnly = abs.removePrefix(AnvayaConstants.BASE_URL).substringBefore("?").substringBefore("#")
        return when (pathOnly) {
            "/student/fees.php", "/student/fee_receipts.php" -> AnvayaConstants.FEE_PAYMENTS_URL
            "/student/hall_ticket.php" -> AnvayaConstants.EXAM_HALL_TICKET_URL
            "/student/results.php" -> AnvayaConstants.INTERNAL_MARKS_URL
            else -> if (pathOnly in AnvayaConstants.DEAD_PORTAL_PATHS) null else abs
        }
    }
}
