package com.mlritm.anvaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.CalendarEventItem
import com.mlritm.anvaya.data.InternalMarkRow
import com.mlritm.anvaya.data.SubjectItem
import com.mlritm.anvaya.data.TimetableSlot
import com.mlritm.anvaya.ui.components.BrandedGradientHeader
import com.mlritm.anvaya.ui.components.EmptyStateCard
import com.mlritm.anvaya.ui.components.SectionHeader
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.components.formatSyncedTime
import com.mlritm.anvaya.ui.state.AnvayaUiState
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrBorder
import com.mlritm.anvaya.ui.theme.MlrGreen
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrMuted
import com.mlritm.anvaya.ui.theme.MlrPrimary
import com.mlritm.anvaya.ui.theme.MlrSky
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    state: AnvayaUiState,
    onRefreshAll: () -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0=Schedule, 1=Marks & Subjects, 2=Calendar
    val todayName = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> "Monday"
        }
    }
    var selectedDay by remember(state.timetable) {
        mutableStateOf(
            state.timetable?.days?.firstOrNull { it.dayName.equals(todayName, ignoreCase = true) }?.dayName
                ?: state.timetable?.days?.firstOrNull()?.dayName
                ?: todayName
        )
    }

    val isRefreshing = state.timetableLoading || state.marksLoading || state.subjectsLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = "Classes & Academics",
            subtitle = state.timetable?.let { formatSyncedTime(it.fetchedAtMillis) } ?: "Timetable, Marks & Calendar",
            trailing = {
                IconButton(onClick = onRefreshAll) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SegmentPill("Schedule", subTab == 0, Modifier.weight(1f)) { subTab = 0 }
            SegmentPill("Marks", subTab == 1, Modifier.weight(1f)) { subTab = 1 }
            SegmentPill("Calendar", subTab == 2, Modifier.weight(1f)) { subTab = 2 }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefreshAll,
            modifier = Modifier.fillMaxSize()
        ) {
            when (subTab) {
                0 -> ScheduleContent(state, selectedDay, onSelectDay = { selectedDay = it }, onRefresh = onRefreshAll)
                1 -> MarksAndSubjectsContent(state, onRefresh = onRefreshAll)
                else -> CalendarContent(state, onRefresh = onRefreshAll)
            }
        }
    }
}

@Composable
private fun ScheduleContent(
    state: AnvayaUiState,
    selectedDay: String,
    onSelectDay: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val tt = state.timetable
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!state.timetableError.isNullOrBlank()) {
            item { StatusBanner(state.timetableError, onRetry = onRefresh) }
        }
        if (tt == null && state.timetableLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MlrPrimary)
                }
            }
        } else if (tt != null) {
            if (tt.todayNotice.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFEAF7F2),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFA7DFC9), RoundedCornerShape(14.dp))
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, null, tint = MlrGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tt.todayNotice, fontSize = 12.5.sp, color = Color(0xFF0D5F43), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            if (tt.days.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tt.days.forEach { day ->
                            val isSelected = day.dayName == selectedDay
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MlrPrimary else Color.White,
                                modifier = Modifier
                                    .border(1.dp, if (isSelected) MlrPrimary else MlrBorder, RoundedCornerShape(12.dp))
                                    .clickable { onSelectDay(day.dayName) }
                            ) {
                                Text(
                                    text = day.dayName.take(3),
                                    color = if (isSelected) Color.White else MlrInk,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                }

                val daySlots = tt.days.firstOrNull { it.dayName == selectedDay }?.slots.orEmpty()
                item {
                    SectionHeader(title = "$selectedDay Periods (${daySlots.count { !it.isBreak }})")
                }
                items(daySlots) { slot ->
                    TimetableSlotCard(slot)
                }
            }
        } else {
            item {
                EmptyStateCard(
                    title = "Timetable Unavailable",
                    description = "Pull down or tap below to fetch your live class timetable.",
                    actionLabel = "Load Timetable",
                    onAction = onRefresh
                )
            }
        }
    }
}

@Composable
private fun TimetableSlotCard(slot: TimetableSlot) {
    if (slot.isBreak) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFFF8E1),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Restaurant, null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${slot.slotLabel}  •  ${slot.timeRange}",
                    color = Color(0xFF92400E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MlrSky)
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(slot.slotLabel, color = MlrPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                Text(
                    text = slot.timeRange.substringBefore("-").trim(),
                    color = MlrMuted,
                    fontSize = 10.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (slot.courseCode.isNotBlank()) {
                    Text(slot.courseCode, color = MlrPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
                Text(slot.courseName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MlrInk)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (slot.faculty.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Person, null, tint = MlrMuted, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(slot.faculty, fontSize = 11.5.sp, color = MlrMuted)
                        }
                    }
                    if (slot.room.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LocationOn, null, tint = MlrGreen, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(slot.room, fontSize = 11.5.sp, color = MlrInk, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarksAndSubjectsContent(
    state: AnvayaUiState,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.internalMarks?.let { marks ->
            item { SectionHeader(title = marks.heading) }
            items(marks.rows) { row -> InternalMarkCard(row) }
        }
        state.subjects?.let { subj ->
            item { SectionHeader(title = subj.heading) }
            items(subj.subjects) { item -> SubjectCardView(item) }
        }
        if (state.internalMarks == null && state.subjects == null && !state.marksLoading && !state.subjectsLoading) {
            item {
                EmptyStateCard(
                    title = "No Marks or Subjects Loaded",
                    description = "Tap refresh to sync live internal marks and enrolled subjects.",
                    actionLabel = "Retry",
                    onAction = onRefresh
                )
            }
        }
    }
}

@Composable
private fun InternalMarkCard(row: InternalMarkRow) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(row.courseCode, color = MlrPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(row.courseName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MlrInk)
                    if (row.courseType.isNotBlank()) {
                        Text(row.courseType, fontSize = 11.sp, color = MlrMuted)
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = MlrSky) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("AVG/40", fontSize = 9.sp, color = MlrMuted, fontWeight = FontWeight.Bold)
                        Text(row.finalAverage, fontSize = 13.sp, color = MlrPrimary, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CieMiniBox("CIE-I Total", row.cie1Total, "W:${row.cie1Written} Q:${row.cie1Quiz} C:${row.cie1Cat}", Modifier.weight(1f))
                CieMiniBox("CIE-II Total", row.cie2Total, "W:${row.cie2Written} Q:${row.cie2Quiz} C:${row.cie2Cat}", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CieMiniBox(title: String, total: String, breakdown: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF6FAFF))
            .border(1.dp, MlrBorder, RoundedCornerShape(10.dp))
            .padding(9.dp)
    ) {
        Text(title, fontSize = 10.5.sp, color = MlrMuted, fontWeight = FontWeight.SemiBold)
        Text(total, fontSize = 14.sp, color = MlrInk, fontWeight = FontWeight.Bold)
        Text(breakdown, fontSize = 10.sp, color = MlrMuted, maxLines = 1)
    }
}

@Composable
private fun SubjectCardView(subject: SubjectItem) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(14.dp))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(MlrSky),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.AutoStories, null, tint = MlrPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = listOf(subject.courseCode, subject.shortCode).filter { it.isNotBlank() }.joinToString(" • "),
                    fontSize = 11.sp,
                    color = MlrPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(subject.courseName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MlrInk)
                if (subject.facultyName.isNotBlank()) {
                    Text(subject.facultyName, fontSize = 12.sp, color = MlrMuted)
                }
                if (subject.regulation.isNotBlank()) {
                    Text(subject.regulation, fontSize = 11.sp, color = MlrGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CalendarContent(state: AnvayaUiState, onRefresh: () -> Unit) {
    val tt = state.timetable
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (tt != null && tt.academicCalendar.isNotEmpty()) {
            item { SectionHeader(title = "Academic Calendar (${tt.academicCalendar.size})") }
            items(tt.academicCalendar) { ev -> EventRowCard(ev, MlrPrimary) }
        }
        if (tt != null && tt.holidays.isNotEmpty()) {
            item { SectionHeader(title = "Holidays (${tt.holidays.size})") }
            items(tt.holidays) { h -> EventRowCard(h, MlrGreen) }
        }
        if (tt == null || (tt.academicCalendar.isEmpty() && tt.holidays.isEmpty())) {
            item {
                EmptyStateCard(
                    title = "Calendar Not Loaded",
                    description = "Tap below to fetch the live academic calendar and holiday list.",
                    actionLabel = "Refresh",
                    onAction = onRefresh
                )
            }
        }
    }
}

@Composable
private fun EventRowCard(event: CalendarEventItem, accent: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(14.dp))
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Event, null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MlrInk)
                Text(event.dates, fontSize = 12.sp, color = accent, fontWeight = FontWeight.SemiBold)
                if (event.detail.isNotBlank()) {
                    Text(event.detail, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
