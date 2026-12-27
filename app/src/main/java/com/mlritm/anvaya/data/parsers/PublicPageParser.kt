package com.mlritm.anvaya.data.parsers

import com.mlritm.anvaya.data.PlacementCompany
import com.mlritm.anvaya.data.PublicPortalData
import org.jsoup.Jsoup
import org.jsoup.nodes.Document

object PublicPageParser {

    private val companyRegex = Regex("""^(.+?)\s*\((\d+)\)\s*$""")

    fun parsePublicPortal(html: String): PublicPortalData {
        val doc = Jsoup.parse(html)
        val heading = doc.selectFirst(".news-bar .news-label span")
            ?.text()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "Campus Placements 2026"

        // Only read the FIRST .marquee-content element because the second is a CSS loop duplicate.
        val rawTicker = doc.selectFirst(".news-bar .marquee-content")
            ?.text()
            ?.replace('\u00A0', ' ')
            ?.trim()
            .orEmpty()

        val placements = parseTickerText(rawTicker)

        val badges = doc.select(".accreditation-item, .badge-card, .hero-badge")
            .mapNotNull { el ->
                val text = el.text().replace(Regex("\\s+"), " ").trim()
                text.takeIf { it.length in 3..48 }
            }
            .distinct()
            .ifEmpty {
                listOf("NAAC Accredited", "NBA Programs", "17 Years Excellence")
            }

        return PublicPortalData(
            tickerHeading = heading,
            placements = placements,
            accreditationBadges = badges
        )
    }

    fun parseTickerText(rawText: String): List<PlacementCompany> {
        if (rawText.isBlank()) return emptyList()
        val seen = linkedMapOf<String, PlacementCompany>()
        rawText.split("•", "|", "\n")
            .map { it.replace(Regex("\\s+"), " ").trim() }
            .filter { it.isNotEmpty() }
            .forEach { token ->
                val match = companyRegex.matchEntire(token)
                if (match != null) {
                    val name = match.groupValues[1].trim()
                    val offers = match.groupValues[2].toIntOrNull() ?: 0
                    val key = name.uppercase()
                    if (name.isNotEmpty() && !seen.containsKey(key)) {
                        seen[key] = PlacementCompany(
                            name = formatCompanyName(name),
                            offers = offers,
                            rawLabel = token
                        )
                    }
                }
            }
        return seen.values.sortedByDescending { it.offers }
    }

    fun isLoginPage(doc: Document, finalUrl: String): Boolean {
        val hasPasswordInput = doc.selectFirst("input[type=password][name=password], input[type=password]") != null
        val hasUserIdInput = doc.selectFirst("input[name=user_id], input#user_id") != null
        val isIndexUrl = finalUrl.contains("/index.php") ||
            finalUrl.trimEnd('/').endsWith("anvaya.pg.mlritm.ac.in")
        return hasPasswordInput && (hasUserIdInput || isIndexUrl)
    }

    fun extractLoginError(doc: Document): String? {
        val alert = doc.selectFirst(".login-alert, .alert-danger, .alert.alert-warning, .error-message")
            ?.text()
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
        return alert?.takeIf { it.isNotEmpty() }
    }

    fun extractForgotPasswordMessage(doc: Document): Pair<Boolean, String> {
        val successEl = doc.selectFirst(".alert-success, .login-success, .success-message")
        if (successEl != null) {
            val text = successEl.text().trim()
            if (text.isNotEmpty()) return true to text
        }
        val errorEl = doc.selectFirst(".login-alert, .alert-danger, .alert-warning, .error-message")
        if (errorEl != null) {
            val text = errorEl.text().trim()
            if (text.isNotEmpty()) return false to text
        }
        val fallbackAlert = doc.selectFirst(".alert, .card-body p, .login-card p")
            ?.text()
            ?.trim()
        val looksPositive = fallbackAlert?.contains("sent", ignoreCase = true) == true ||
            fallbackAlert?.contains("temporary password", ignoreCase = true) == true
        return looksPositive to (fallbackAlert ?: "Request submitted. Please check your registered email.")
    }

    private fun formatCompanyName(upperOrMixed: String): String {
        val trimmed = upperOrMixed.trim()
        // Keep short acronyms uppercase (e.g., TCS, HCL, IBM, ITC)
        return trimmed.split(Regex("\\s+")).joinToString(" ") { word ->
            when {
                word.length <= 3 && word.all { it.isLetter() } -> word.uppercase()
                word.any { it.isLowerCase() } -> word
                else -> word.lowercase().replaceFirstChar { it.titlecase() }
            }
        }
    }
}
