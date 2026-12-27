package com.mlritm.anvaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.mlritm.anvaya.data.CalendarDayCell
import com.mlritm.anvaya.data.DailyCategory
import com.mlritm.anvaya.data.DailyLearningPage
import com.mlritm.anvaya.ui.components.BrandedGradientHeader
import com.mlritm.anvaya.ui.components.EmptyStateCard
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.state.AnvayaUiState
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrBorder
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrMuted
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyLearningScreen(
    state: AnvayaUiState,
    onSelectCategory: (DailyCategory) -> Unit,
    onNavigateUrl: (DailyCategory, String?) -> Unit,
    onOpenFullscreenImage: (url: String, title: String) -> Unit
) {
    val activeCategory = state.selectedDailyCategory
    val page = state.dailyPages[activeCategory]
    val accentColor = Color(activeCategory.accentHex)
    val softColor = Color(activeCategory.softHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = "Daily Learning",
            subtitle = "Live from anvaya.pg.mlritm.ac.in",
            trailing = {
                IconButton(onClick = { onNavigateUrl(activeCategory, null) }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        )

        // Category Segmented Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DailyCategory.entries.forEach { cat ->
                val selected = cat == activeCategory
                val catAccent = Color(cat.accentHex)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) catAccent else Color(cat.softHex),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectCategory(cat) }
                ) {
                    Text(
                        text = cat.shortTitle,
                        color = if (selected) Color.White else catAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 9.dp)
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = state.dailyLoading,
            onRefresh = { onNavigateUrl(activeCategory, null) },
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!state.dailyError.isNullOrBlank()) {
                    item {
                        StatusBanner(
                            message = state.dailyError,
                            isError = true,
                            onRetry = { onNavigateUrl(activeCategory, null) }
                        )
                    }
                }

                if (page == null && state.dailyLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = accentColor)
                        }
                    }
                } else if (page != null) {
                    // Intro Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, accentColor.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(softColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = when (activeCategory) {
                                                DailyCategory.WORD -> "Aa"
                                                DailyCategory.QUESTION -> "?"
                                                DailyCategory.HABIT -> "☀"
                                            },
                                            color = accentColor,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (page.eyebrow.isNotBlank()) {
                                            Text(
                                                text = page.eyebrow,
                                                color = accentColor,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                        Text(
                                            text = page.title,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MlrInk
                                        )
                                    }
                                }
                                if (page.subtitle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = page.subtitle,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MlrInk
                                    )
                                }
                                if (page.description.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = page.description,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    // Calendar Card (Live Monthly Activity Dots)
                    if (page.calendarDays.isNotEmpty()) {
                        item {
                            LiveCalendarCard(
                                page = page,
                                accentColor = accentColor,
                                softColor = softColor,
                                onNavigateUrl = { url -> onNavigateUrl(activeCategory, url) }
                            )
                        }
                    }

                    // Selected Date Activity Cards
                    item {
                        SelectedDateActivitiesSection(
                            page = page,
                            accentColor = accentColor,
                            softColor = softColor,
                            onOpenImage = onOpenFullscreenImage
                        )
                    }

                    // TRY THIS TODAY tips parsed directly from live HTML
                    if (page.trySteps.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "TRY THIS TODAY",
                                        color = accentColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    )
                                    page.trySteps.forEachIndexed { index, step ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(softColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${index + 1}",
                                                    color = accentColor,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = step,
                                                fontSize = 13.5.sp,
                                                color = MlrInk,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        EmptyStateCard(
                            title = "Could not load ${activeCategory.title}",
                            description = "Check your internet connection and tap below to retry fetching live content.",
                            actionLabel = "Retry",
                            onAction = { onNavigateUrl(activeCategory, null) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCalendarCard(
    page: DailyLearningPage,
    accentColor: Color,
    softColor: Color,
    onNavigateUrl: (String) -> Unit
) {
    val leadingBlanks = computeMondayFirstOffset(page.calendarDays.firstOrNull()?.isoDate)
    val weekdays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MlrBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = page.monthLabel.ifBlank { "Learning Calendar" },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    color = MlrInk
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (page.todayUrl != null) {
                        TextButton(onClick = { onNavigateUrl(page.todayUrl) }) {
                            Text("Today", color = accentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    IconButton(
                        onClick = { page.previousMonthUrl?.let(onNavigateUrl) },
                        enabled = page.previousMonthUrl != null,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ChevronLeft,
                            contentDescription = "Previous month",
                            tint = if (page.previousMonthUrl != null) MlrInk else MlrMuted.copy(alpha = 0.35f)
                        )
                    }
                    IconButton(
                        onClick = { page.nextMonthUrl?.let(onNavigateUrl) },
                        enabled = page.nextMonthUrl != null,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "Next month",
                            tint = if (page.nextMonthUrl != null) MlrInk else MlrMuted.copy(alpha = 0.35f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { dayName ->
                    Text(
                        text = dayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MlrMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val cells: List<CalendarDayCell?> = List(leadingBlanks) { null } + page.calendarDays
            val rows = cells.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                rows.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cell = week.getOrNull(col)
                            if (cell == null) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            } else {
                                CalendarDayItem(
                                    cell = cell,
                                    accentColor = accentColor,
                                    softColor = softColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = { cell.hrefUrl?.let(onNavigateUrl) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Dot indicates a published activity — tap any date to load live.",
                    fontSize = 11.sp,
                    color = MlrMuted
                )
            }
        }
    }
}

@Composable
private fun CalendarDayItem(
    cell: CalendarDayCell,
    accentColor: Color,
    softColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        cell.isSelected -> accentColor
        cell.hasActivity -> softColor
        else -> Color.Transparent
    }
    val textColor = when {
        cell.isSelected -> Color.White
        cell.hasActivity -> accentColor
        else -> MlrInk
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(enabled = cell.hrefUrl != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${cell.dayNumber}",
                color = textColor,
                fontSize = 12.5.sp,
                fontWeight = if (cell.isSelected || cell.hasActivity) FontWeight.Bold else FontWeight.Medium
            )
            if (cell.hasActivity) {
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(if (cell.isSelected) Color.White else accentColor)
                )
            }
        }
    }
}

@Composable
private fun SelectedDateActivitiesSection(
    page: DailyLearningPage,
    accentColor: Color,
    softColor: Color,
    onOpenImage: (String, String) -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MlrBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "SELECTED DATE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MlrMuted,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = page.selectedDateHeading.ifBlank { "Latest Date" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MlrInk
                    )
                }
                Surface(shape = RoundedCornerShape(999.dp), color = softColor) {
                    Text(
                        text = page.activityCountLabel,
                        color = accentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (page.activities.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFE))
                        .padding(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No activity published for this date. Tap a dotted date on the calendar above to view a posted card.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                page.activities.forEach { item ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = item.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MlrInk
                        )
                        if (!item.imageUrl.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.dp, MlrBorder, RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF8FAFE))
                                    .clickable { onOpenImage(item.imageUrl, item.title) }
                            ) {
                                SubcomposeAsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(item.imageUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier.fillMaxWidth(),
                                    loading = {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(180.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(color = accentColor, modifier = Modifier.size(28.dp))
                                        }
                                    }
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ZoomIn, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tap to zoom", color = Color.White, fontSize = 10.5.sp)
                                    }
                                }
                            }
                        }
                        if (item.notes.isNotBlank() && !item.notes.equals(item.title, ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = item.notes, style = MaterialTheme.typography.bodyMedium, color = MlrInk)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

private fun computeMondayFirstOffset(firstIsoDate: String?): Int {
    if (firstIsoDate.isNullOrBlank()) return 0
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(firstIsoDate) ?: return 0
        val cal = Calendar.getInstance().apply { time = date }
        // Calendar.MONDAY=2 .. Calendar.SATURDAY=7, Calendar.SUNDAY=1 -> map Mon=0 .. Sun=6
        (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
    } catch (_: Exception) {
        0
    }
}
