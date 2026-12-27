package com.mlritm.anvaya.data.parsers

import com.mlritm.anvaya.data.CalendarDayCell
import com.mlritm.anvaya.data.DailyActivityItem
import com.mlritm.anvaya.data.DailyCategory
import com.mlritm.anvaya.data.DailyLearningPage
import org.jsoup.Jsoup
import org.jsoup.nodes.Element

object DailyLearningParser {

    private val dateParamRegex = Regex("""[?&]date=(\d{4}-\d{2}-\d{2})""")
    private val monthParamRegex = Regex("""[?&]month=(\d{4}-\d{2})""")

    fun parse(category: DailyCategory, html: String, baseUrl: String): DailyLearningPage {
        val doc = Jsoup.parse(html, baseUrl)

        val eyebrow = doc.selectFirst(".dlf-wrapper .eyebrow, main .eyebrow")
            ?.text()?.trim().orEmpty()
        val title = doc.selectFirst(".dlf-wrapper h1, h1")
            ?.text()?.trim()?.takeIf { it.isNotEmpty() } ?: category.title
        val subtitle = doc.selectFirst(".dlf-wrapper .lead, .lead")
            ?.text()?.trim().orEmpty()

        val description = doc.select(".dlf-wrapper p")
            .firstOrNull { p ->
                val text = p.text().trim()
                text.isNotEmpty() && !p.hasClass("lead") && text != subtitle
            }
            ?.text()?.trim().orEmpty()

        val tips = doc.select(".tips .tip").mapNotNull { tip ->
            val clone = tip.clone()
            clone.select("span").firstOrNull()?.remove()
            clone.text().replace(Regex("\\s+"), " ").trim().takeIf { it.isNotEmpty() }
        }

        val monthLabel = doc.selectFirst(".monthbar strong")
            ?.text()?.trim().orEmpty()

        val prevLink = doc.selectFirst(".monthbar a.arrow[aria-label*=Previous i]")
            ?.absUrl("href")?.takeIf { it.isNotBlank() }
        val nextLink = doc.selectFirst(".monthbar a.arrow[aria-label*=Next i]")
            ?.absUrl("href")?.takeIf { it.isNotBlank() }
        val todayLink = doc.select("a")
            .firstOrNull { it.text().trim().equals("Today", ignoreCase = true) }
            ?.absUrl("href")?.takeIf { it.isNotBlank() }

        val days = doc.select(".grid a.day, .grid .day").mapNotNull { el ->
            parseDayCell(el)
        }

        val monthParam = days.firstOrNull { it.isoDate.length >= 7 }?.isoDate?.substring(0, 7)
            ?: monthParamRegex.find(baseUrl)?.groupValues?.getOrNull(1)
            ?: prevLink?.let { monthParamRegex.find(it)?.groupValues?.getOrNull(1) }
            ?: ""

        val selectedDateHeading = doc.selectFirst(".results .selectedbar h3, .selectedbar h3")
            ?.text()?.trim().orEmpty()
        val activityCountLabel = doc.selectFirst(".results .selectedbar .count, .selectedbar .count")
            ?.text()?.trim().orEmpty()

        val selectedDateIso = days.firstOrNull { it.isSelected }?.isoDate
            ?: dateParamRegex.find(baseUrl)?.groupValues?.getOrNull(1)

        val activities = doc.select(".results article.post").map { post ->
            val itemTitle = post.selectFirst("h4")?.text()?.trim().orEmpty().ifEmpty { category.title }
            val imgUrl = post.selectFirst("img")?.let { resolveImageUrl(it) }
                ?: post.selectFirst("a[href*=frontend_image.php]")?.absUrl("href")?.takeIf { it.isNotBlank() }
            val notes = post.selectFirst(".notes")?.text()?.trim().orEmpty()
            DailyActivityItem(
                title = itemTitle,
                imageUrl = imgUrl,
                notes = notes,
                dateLabel = selectedDateHeading
            )
        }

        return DailyLearningPage(
            category = category,
            eyebrow = eyebrow,
            title = title,
            subtitle = subtitle,
            description = description,
            trySteps = tips,
            monthLabel = monthLabel,
            monthParam = monthParam,
            previousMonthUrl = prevLink,
            nextMonthUrl = nextLink,
            todayUrl = todayLink,
            selectedDateIso = selectedDateIso,
            selectedDateHeading = selectedDateHeading,
            activityCountLabel = activityCountLabel.ifEmpty {
                if (activities.isEmpty()) "0 activities" else "${activities.size} ${if (activities.size == 1) "activity" else "activities"}"
            },
            calendarDays = days,
            activities = activities
        )
    }

    private fun parseDayCell(el: Element): CalendarDayCell? {
        val textDigits = el.ownText().trim().ifEmpty {
            el.text().replace(Regex("[^0-9]"), "").trim()
        }
        val dayNum = textDigits.toIntOrNull() ?: return null
        val href = el.absUrl("href").takeIf { it.isNotBlank() }
        val rawHref = el.attr("href")
        val isoDate = dateParamRegex.find(rawHref)?.groupValues?.getOrNull(1) ?: ""
        val previewCount = el.attr("data-preview-count").toIntOrNull() ?: 0
        val hasDot = el.selectFirst(".dot") != null
        val isSelected = el.hasClass("selected") || el.attr("aria-current") == "date"
        val isToday = el.hasClass("today")
        val isMuted = el.hasClass("muted") || el.hasClass("other-month") || el.hasClass("outside")

        return CalendarDayCell(
            dayNumber = dayNum,
            isoDate = isoDate,
            hasActivity = hasDot || previewCount > 0 || el.hasAttr("data-preview-image"),
            isSelected = isSelected,
            isToday = isToday,
            isCurrentMonth = !isMuted,
            hrefUrl = href
        )
    }

    private fun resolveImageUrl(img: Element): String? {
        val abs = img.absUrl("src")
        if (abs.isNotBlank()) return abs
        return img.attr("src").trim().takeIf { it.isNotEmpty() }
    }
}
