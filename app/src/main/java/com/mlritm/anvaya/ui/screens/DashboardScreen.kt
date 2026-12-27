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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.DailyCategory
import com.mlritm.anvaya.data.DashboardActivityItem
import com.mlritm.anvaya.data.PortalMenuItem
import com.mlritm.anvaya.data.QuickAccessTile
import com.mlritm.anvaya.ui.components.BrandedGradientHeader
import com.mlritm.anvaya.ui.components.PrimaryGradientButton
import com.mlritm.anvaya.ui.components.SectionHeader
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.components.formatSyncedTime
import com.mlritm.anvaya.ui.components.openExternalUrl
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
fun DashboardScreen(
    state: AnvayaUiState,
    onRefresh: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenPortalUrl: (String) -> Unit,
    onOpenDailyCategory: (DailyCategory) -> Unit,
    onOpenPlacements: () -> Unit,
    onReturnToLogin: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val isRefreshing = if (state.isAuthenticated) state.dashboardLoading else state.publicLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = if (state.isAuthenticated) {
                state.dashboard?.studentName?.let { "Hi, $it" } ?: "Student Dashboard"
            } else {
                "MLRITM Anvaya"
            },
            subtitle = if (state.isAuthenticated) {
                state.dashboard?.let {
                    listOfNotNull(it.studentId, formatSyncedTime(it.fetchedAtMillis)).joinToString(" • ")
                } ?: "Connected to live ERP"
            } else {
                "Public Campus Feed • ${AnvayaConstants.EAPCET_CODE}"
            },
            trailing = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
                if (state.isAuthenticated) {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = Color.White)
                    }
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (state.isAuthenticated) {
                    val dashboard = state.dashboard

                    if (!state.dashboardError.isNullOrBlank()) {
                        item {
                            StatusBanner(message = state.dashboardError, isError = true, onRetry = onRefresh)
                        }
                    }

                    // Live .hero card from /student/dashboard.php
                    if (dashboard != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(listOf(MlrPrimaryDark, MlrPrimary)),
                                        RoundedCornerShape(20.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "MLRITM • STUDENT PORTAL",
                                            color = Color.White.copy(alpha = 0.78f),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp
                                        )
                                        dashboard.studentStatus?.takeIf { it.isNotBlank() }?.let { status ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFF0F9D68)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(12.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(status, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = dashboard.greeting,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    if (dashboard.programMeta.isNotEmpty()) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = dashboard.programMeta.joinToString(" • "),
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Attendance & Marks/Bulletin Spotlight Row
                    item {
                        val att = state.attendance
                        val attAccent = when {
                            att == null -> MlrPrimary
                            att.overallPercentValue >= 75f -> MlrGreen
                            att.overallPercentValue >= 65f -> Color(0xFFD97706)
                            else -> MlrRed
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .weight(1.25f)
                                    .border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                                    .clickable(onClick = onOpenAttendance)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("LIVE ATTENDANCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MlrMuted)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = att?.overallPercentText ?: if (state.attendanceLoading) "…" else "Tap",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = attAccent
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    if (att != null) {
                                        LinearProgressIndicator(
                                            progress = { (att.overallPercentValue / 100f).coerceIn(0f, 1f) },
                                            color = attAccent,
                                            trackColor = Color(0xFFEEF3FA),
                                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp))
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Text("${att.statusBadge} • ${att.courses.size} courses", fontSize = 11.sp, color = MlrMuted)
                                    } else {
                                        Text("Tap to open records", fontSize = 11.sp, color = MlrMuted)
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MiniDashTile(
                                    title = "Unread Notices",
                                    value = if (state.notifications != null) "${state.unreadNoticeCount}" else "—",
                                    accent = if (state.unreadNoticeCount > 0) MlrRed else MlrPrimary,
                                    onClick = onOpenNotices
                                )
                                MiniDashTile(
                                    title = "Courses / TT",
                                    value = state.subjects?.subjects?.size?.toString()
                                        ?: state.attendance?.courses?.size?.toString()
                                        ?: "—",
                                    accent = MlrGreen,
                                    onClick = onOpenClasses
                                )
                            }
                        }
                    }

                    // Active Windows (.activity cards: Course Registration, Course Feedback)
                    if (dashboard != null && dashboard.activities.isNotEmpty()) {
                        item { SectionHeader(title = "Active Academic Windows") }
                        dashboard.activities.forEach { act ->
                            item {
                                ActivityWindowCard(act, onClick = {
                                    act.actionUrl?.let(onOpenPortalUrl)
                                })
                            }
                        }
                    }

                    // Quick Access tiles from dashboard
                    if (dashboard != null && dashboard.quickAccess.isNotEmpty()) {
                        item { SectionHeader(title = "Quick Access") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                dashboard.quickAccess.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { tile ->
                                            QuickAccessCard(tile, Modifier.weight(1f)) { onOpenPortalUrl(tile.url) }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Academic Snapshot (.detail items)
                    if (dashboard != null && dashboard.details.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "My Academic Snapshot",
                                actionLabel = "My Profile",
                                onAction = { onOpenPortalUrl(AnvayaConstants.PROFILE_URL) }
                            )
                        }
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    dashboard.details.forEachIndexed { idx, detail ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(detail.label, fontSize = 12.sp, color = MlrMuted, modifier = Modifier.weight(0.95f))
                                            Text(
                                                text = detail.value,
                                                fontSize = 12.5.sp,
                                                color = MlrInk,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1.25f)
                                            )
                                        }
                                        if (idx < dashboard.details.lastIndex) {
                                            Box(Modifier.fillMaxWidth().height(1.dp).background(MlrBorder))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // All Verified Student Portal Modules (dead 404 paths removed/remapped)
                    if (dashboard != null && dashboard.menuItems.isNotEmpty()) {
                        item { SectionHeader(title = "All Student Services") }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                dashboard.menuItems.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { menu ->
                                            ModuleTile(menu, Modifier.weight(1f)) { onOpenPortalUrl(menu.url) }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    if (dashboard != null && dashboard.notices.isNotEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MlrSky,
                                modifier = Modifier.fillMaxWidth().border(1.dp, MlrPrimary.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Rounded.Info, null, tint = MlrPrimary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(dashboard.notices.first(), fontSize = 12.sp, color = MlrInk)
                                }
                            }
                        }
                    }
                } else {
                    // Guest Mode prompt
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFDCE8F4), RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text("View Your Live Student Records", style = MaterialTheme.typography.titleLarge, color = MlrInk)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Sign in with your ANVAYA ERP User ID to access live attendance, timetable, internal marks, subjects, and campus bulletin circulars.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(Modifier.height(14.dp))
                                PrimaryGradientButton(text = "Sign in to Student Portal", onClick = onReturnToLogin)
                            }
                        }
                    }
                }

                // Live Placement Snapshot
                val placements = state.publicData
                item {
                    SectionHeader(
                        title = placements?.tickerHeading ?: "Campus Placements 2026",
                        actionLabel = "View All",
                        onAction = onOpenPlacements
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryStatChip("Total Offers", placements?.takeIf { it.totalOffers > 0 }?.totalOffers?.toString() ?: "—", MlrPrimary, Modifier.weight(1f), onOpenPlacements)
                        SummaryStatChip("Recruiters", placements?.takeIf { it.companyCount > 0 }?.companyCount?.toString() ?: "—", MlrGreen, Modifier.weight(1f), onOpenPlacements)
                        SummaryStatChip("Top Offer", placements?.topRecruiter?.offers?.toString() ?: "—", MlrRed, Modifier.weight(1f), onOpenPlacements)
                    }
                }

                // Daily Learning Shortcuts
                item { SectionHeader(title = "Daily Learning (Live)") }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DailyCategory.entries.forEach { cat ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(cat.softHex),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, Color(cat.accentHex).copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                    .clickable { onOpenDailyCategory(cat) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Color(cat.accentHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = when (cat) {
                                                DailyCategory.WORD -> "Aa"
                                                DailyCategory.QUESTION -> "?"
                                                DailyCategory.HABIT -> "☀"
                                            },
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(cat.shortTitle, color = MlrInk, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                                    Text("of the Day", color = MlrMuted, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Campus Info Footer Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(AnvayaConstants.COLLEGE_FULL_NAME, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MlrInk)
                            Spacer(Modifier.height(3.dp))
                            Text("${AnvayaConstants.COLLEGE_ADDRESS} • ${AnvayaConstants.EAPCET_CODE}", fontSize = 11.5.sp, color = MlrMuted)
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MlrSky,
                                    modifier = Modifier.clickable { openExternalUrl(context, "mailto:${AnvayaConstants.COLLEGE_EMAIL}") }
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.MailOutline, null, tint = MlrPrimary, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(AnvayaConstants.COLLEGE_EMAIL, color = MlrPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MlrSky,
                                    modifier = Modifier.clickable { onOpenPortalUrl(AnvayaConstants.DASHBOARD_URL) }
                                ) {
                                    Row(Modifier.padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Language, null, tint = MlrPrimary, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Web Portal", color = MlrPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
private fun MiniDashTile(title: String, value: String, accent: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(14.dp)).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 11.5.sp, color = MlrMuted, fontWeight = FontWeight.Medium)
            Text(value, fontSize = 16.sp, color = accent, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ActivityWindowCard(item: DashboardActivityItem, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, MlrBorder, RoundedCornerShape(16.dp)).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = MlrInk, modifier = Modifier.weight(1f))
                if (item.statusBadge.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(999.dp), color = Color(0xFFEAF7F2)) {
                        Text(
                            text = item.statusBadge,
                            color = MlrGreen,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (item.closingInfo.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(item.closingInfo, fontSize = 12.sp, color = MlrMuted)
            }
            if (item.actionUrl != null) {
                Spacer(Modifier.height(8.dp))
                Text("${item.actionLabel} →", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MlrPrimary)
            }
        }
    }
}

@Composable
private fun QuickAccessCard(tile: QuickAccessTile, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = modifier.border(1.dp, MlrBorder, RoundedCornerShape(14.dp)).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(tile.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MlrInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (tile.subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(tile.subtitle, fontSize = 11.sp, color = MlrMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun ModuleTile(item: PortalMenuItem, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val icon: ImageVector = when {
        item.title.contains("attend", true) -> Icons.AutoMirrored.Rounded.FactCheck
        item.title.contains("time", true) || item.title.contains("sched", true) -> Icons.Rounded.CalendarMonth
        item.title.contains("exam", true) || item.title.contains("mark", true) || item.title.contains("cie", true) || item.title.contains("hall", true) -> Icons.Rounded.School
        item.title.contains("fee", true) || item.title.contains("pay", true) -> Icons.Rounded.AccountBalanceWallet
        item.title.contains("subject", true) || item.title.contains("course", true) -> Icons.Rounded.AutoStories
        item.title.contains("notif", true) -> Icons.Rounded.Campaign
        item.title.contains("profile", true) -> Icons.Rounded.Person
        item.title.contains("lor", true) -> Icons.Rounded.WorkOutline
        else -> Icons.AutoMirrored.Rounded.Assignment
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = modifier.border(1.dp, MlrBorder, RoundedCornerShape(14.dp)).clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(MlrSky),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MlrPrimary, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = item.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MlrInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.ChevronRight, null, tint = MlrMuted, modifier = Modifier.size(15.dp))
        }
    }
}

@Composable
private fun SummaryStatChip(title: String, value: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = modifier.border(1.dp, MlrBorder, RoundedCornerShape(14.dp)).clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(accent))
                Spacer(Modifier.width(5.dp))
                Text(title, fontSize = 10.5.sp, color = MlrMuted, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, color = MlrInk, maxLines = 1)
        }
    }
}
