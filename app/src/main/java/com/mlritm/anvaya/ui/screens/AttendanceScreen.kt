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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.AttendanceRecord
import com.mlritm.anvaya.data.CourseAttendance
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
import com.mlritm.anvaya.ui.theme.MlrPrimaryDark
import com.mlritm.anvaya.ui.theme.MlrRed
import com.mlritm.anvaya.ui.theme.MlrSky

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    state: AnvayaUiState,
    onRefreshClass: () -> Unit,
    onRefreshBiometric: () -> Unit,
    onOpenMaterial: (String) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Class, 1 = Biometric
    var statusFilter by remember { mutableStateOf("All") } // All, Present, Absent
    var selectedCourseCode by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(mode) {
        if (mode == 1 && state.biometric == null && !state.biometricLoading) {
            onRefreshBiometric()
        }
    }

    val isRefreshing = if (mode == 0) state.attendanceLoading else state.biometricLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = "Attendance",
            subtitle = state.attendance?.let { formatSyncedTime(it.fetchedAtMillis) } ?: "Live ERP Records",
            trailing = {
                IconButton(onClick = { if (mode == 0) onRefreshClass() else onRefreshBiometric() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SegmentPill("Class Attendance", mode == 0, Modifier.weight(1f)) { mode = 0 }
            SegmentPill("Biometric Logs", mode == 1, Modifier.weight(1f)) { mode = 1 }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { if (mode == 0) onRefreshClass() else onRefreshBiometric() },
            modifier = Modifier.fillMaxSize()
        ) {
            if (mode == 0) {
                val data = state.attendance
                val filteredHistory = remember(data, statusFilter, selectedCourseCode) {
                    data?.history.orEmpty().filter { rec ->
                        val matchStatus = when (statusFilter) {
                            "Present" -> rec.isPresent
                            "Absent" -> !rec.isPresent
                            else -> true
                        }
                        val matchCourse = selectedCourseCode == null || rec.courseCode == selectedCourseCode
                        matchStatus && matchCourse
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.attendanceError.isNullOrBlank()) {
                        item { StatusBanner(state.attendanceError, onRetry = onRefreshClass) }
                    }

                    if (data == null && state.attendanceLoading) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MlrPrimary)
                            }
                        }
                    } else if (data != null) {
                        // Overall Hero Card
                        item {
                            val badgeColor = when {
                                data.overallPercentValue >= 75f -> MlrGreen
                                data.overallPercentValue >= 65f -> Color(0xFFD97706)
                                else -> MlrRed
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(listOf(MlrPrimaryDark, MlrPrimary)),
                                        RoundedCornerShape(20.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "OVERALL ATTENDANCE",
                                                color = Color.White.copy(alpha = 0.78f),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.6.sp
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = data.overallPercentText,
                                                color = Color.White,
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            if (data.academicMeta.isNotBlank()) {
                                                Text(
                                                    text = data.academicMeta,
                                                    color = Color.White.copy(alpha = 0.8f),
                                                    fontSize = 11.5.sp,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = badgeColor
                                        ) {
                                            Text(
                                                text = data.statusBadge,
                                                color = Color.White,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { (data.overallPercentValue / 100f).coerceIn(0f, 1f) },
                                        color = if (data.overallPercentValue >= 75f) Color(0xFF4ADE80) else Color(0xFFFCA5A5),
                                        trackColor = Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    val presentTotal = data.history.count { it.isPresent }
                                    val absentTotal = data.history.count { !it.isPresent }
                                    Text(
                                        text = "${data.courses.size} courses • $presentTotal present • $absentTotal absent (${data.history.size} logged periods)",
                                        color = Color.White.copy(alpha = 0.88f),
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        // Course-wise Performance
                        if (data.courses.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Course-wise Performance",
                                    actionLabel = if (selectedCourseCode != null) "Clear filter" else null,
                                    onAction = if (selectedCourseCode != null) { { selectedCourseCode = null } } else null
                                )
                            }
                            items(data.courses) { course ->
                                CourseAttendanceCard(
                                    course = course,
                                    selected = selectedCourseCode == course.courseCode,
                                    onClick = {
                                        selectedCourseCode = if (selectedCourseCode == course.courseCode) null else course.courseCode
                                    }
                                )
                            }
                        }

                        // History Filter Row
                        item {
                            SectionHeader(title = "Attendance History (${filteredHistory.size})")
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("All", "Present", "Absent").forEach { label ->
                                    FilterChip(
                                        selected = statusFilter == label,
                                        onClick = { statusFilter = label },
                                        label = { Text(label, fontSize = 12.sp) }
                                    )
                                }
                            }
                        }

                        items(filteredHistory) { record ->
                            AttendanceHistoryRowCard(record = record, onOpenMaterial = onOpenMaterial)
                        }
                    } else {
                        item {
                            EmptyStateCard(
                                title = "Attendance Not Loaded",
                                description = "Pull down or tap below to load your live attendance records.",
                                actionLabel = "Load Attendance",
                                onAction = onRefreshClass
                            )
                        }
                    }
                }
            } else {
                // Biometric Logs Tab
                val bio = state.biometric
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.biometricError.isNullOrBlank()) {
                        item { StatusBanner(state.biometricError, onRetry = onRefreshBiometric) }
                    }
                    if (bio == null && state.biometricLoading) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MlrPrimary)
                            }
                        }
                    } else if (bio != null) {
                        if (bio.summaryItems.isNotEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Fingerprint, null, tint = MlrPrimary, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Biometric Overview", fontWeight = FontWeight.Bold, color = MlrInk)
                                        }
                                        bio.summaryItems.forEach { line ->
                                            Text(line, fontSize = 12.5.sp, color = MlrMuted)
                                        }
                                    }
                                }
                            }
                        }
                        if (bio.records.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "No Biometric Records Found",
                                    description = "No biometric punch entries are currently listed for the active date range."
                                )
                            }
                        } else {
                            items(bio.records) { rec ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(14.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(rec.date, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MlrInk)
                                            Text("IN: ${rec.inTime}  •  OUT: ${rec.outTime}", fontSize = 12.sp, color = MlrMuted)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(rec.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MlrPrimary)
                                            Text(rec.duration, fontSize = 11.sp, color = MlrMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseAttendanceCard(
    course: CourseAttendance,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = when {
        course.percentageValue >= 75f -> MlrGreen
        course.percentageValue >= 65f -> Color(0xFFD97706)
        else -> MlrRed
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MlrSky else Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(if (selected) 2.dp else 1.dp, if (selected) MlrPrimary else MlrBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(6.dp), color = MlrSky) {
                    Text(
                        text = course.courseCode,
                        color = MlrPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = course.percentageText,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = course.courseName,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MlrInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (course.percentageValue / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color(0xFFEEF3FA),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
            if (course.totalCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${course.presentCount} Present", fontSize = 11.5.sp, color = MlrGreen, fontWeight = FontWeight.SemiBold)
                    Text("${course.absentCount} Absent", fontSize = 11.5.sp, color = MlrRed, fontWeight = FontWeight.SemiBold)
                    Text("${course.totalCount} Total", fontSize = 11.5.sp, color = MlrMuted)
                }
            }
        }
    }
}

@Composable
private fun AttendanceHistoryRowCard(
    record: AttendanceRecord,
    onOpenMaterial: (String) -> Unit
) {
    val badgeBg = if (record.isPresent) Color(0xFFEAF7F2) else Color(0xFFFFF1F0)
    val badgeFg = if (record.isPresent) MlrGreen else MlrRed

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MlrBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(badgeFg)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${record.date} • ${record.period}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MlrInk
                    )
                }
                Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
                    Text(
                        text = record.status,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "${record.courseCode} — ${record.courseName}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MlrPrimary,
                maxLines = 2
            )
            if (record.topic.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = record.topic + (if (record.coTag.isNotBlank()) " (${record.coTag})" else ""),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MlrInk
                )
            }
            if (record.time.isNotBlank() || record.weekday.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = listOf(record.weekday, record.time).filter { it.isNotBlank() }.joinToString(" • "),
                    fontSize = 11.sp,
                    color = MlrMuted
                )
            }
            if (record.materials.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    record.materials.forEach { mat ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFF1F0),
                            modifier = Modifier.clickable { onOpenMaterial(mat.url) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, null, tint = MlrRed, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = mat.title,
                                    color = MlrRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (selected) MlrPrimary else MlrSky,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MlrPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
        )
    }
}
