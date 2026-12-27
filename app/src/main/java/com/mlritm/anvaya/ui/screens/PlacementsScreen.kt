package com.mlritm.anvaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.data.PlacementCompany
import com.mlritm.anvaya.ui.components.BrandedGradientHeader
import com.mlritm.anvaya.ui.components.EmptyStateCard
import com.mlritm.anvaya.ui.components.SectionHeader
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.components.formatSyncedTime
import com.mlritm.anvaya.ui.components.openExternalUrl
import com.mlritm.anvaya.ui.state.AnvayaUiState
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrBorder
import com.mlritm.anvaya.ui.theme.MlrGreen
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrInputBg
import com.mlritm.anvaya.ui.theme.MlrInputBorder
import com.mlritm.anvaya.ui.theme.MlrMuted
import com.mlritm.anvaya.ui.theme.MlrPrimary
import com.mlritm.anvaya.ui.theme.MlrPrimaryDark
import com.mlritm.anvaya.ui.theme.MlrSky

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlacementsScreen(
    state: AnvayaUiState,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val data = state.publicData
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(data, searchQuery) {
        val list = data?.placements.orEmpty()
        if (searchQuery.isBlank()) list
        else list.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }
    val maxOffers = (data?.topRecruiter?.offers ?: 1).coerceAtLeast(1)
    val totalOffers = (data?.totalOffers ?: 0).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = data?.tickerHeading ?: "Campus Placements 2026",
            subtitle = data?.let { formatSyncedTime(it.fetchedAtMillis) } ?: "Live from ANVAYA ticker",
            trailing = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = state.publicLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!state.publicError.isNullOrBlank()) {
                    item {
                        StatusBanner(
                            message = state.publicError,
                            isError = true,
                            onRetry = onRefresh
                        )
                    }
                }

                // KPI Summary Cards
                if (data != null && data.placements.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlacementKpiCard(
                                label = "Total Offers",
                                value = "${data.totalOffers}",
                                icon = Icons.Rounded.WorkOutline,
                                accent = MlrPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            PlacementKpiCard(
                                label = "Companies",
                                value = "${data.companyCount}",
                                icon = Icons.Rounded.Business,
                                accent = MlrGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    data.topRecruiter?.let { top ->
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(listOf(MlrPrimary, MlrPrimaryDark)),
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = Color(0xFFF5B301),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TOP RECRUITER",
                                            color = Color.White.copy(alpha = 0.78f),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp
                                        )
                                        Text(
                                            text = top.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Text(
                                        text = "${top.offers} offers",
                                        color = Color(0xFFF5B301),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search recruiters…") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MlrPrimary) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = MlrInputBg,
                                focusedBorderColor = MlrPrimary,
                                unfocusedBorderColor = MlrInputBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        SectionHeader(title = "Recruiters (${filtered.size})")
                    }

                    itemsIndexed(filtered) { index, company ->
                        PlacementRowCard(
                            rank = index + 1,
                            company = company,
                            maxOffers = maxOffers,
                            totalOffers = totalOffers
                        )
                    }
                } else if (!state.publicLoading) {
                    item {
                        EmptyStateCard(
                            title = "No Live Placement Data Loaded",
                            description = "Tap refresh to fetch the latest Campus Placements ticker from anvaya.pg.mlritm.ac.in.",
                            actionLabel = "Load Live Placements",
                            onAction = onRefresh
                        )
                    }
                }

                // Official Social & Campus Links
                item {
                    SectionHeader(title = "Connect with MLRITM")
                }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val links = listOf(
                            "LinkedIn" to AnvayaConstants.SOCIAL_LINKEDIN,
                            "YouTube" to AnvayaConstants.SOCIAL_YOUTUBE,
                            "Instagram" to AnvayaConstants.SOCIAL_INSTAGRAM,
                            "X" to AnvayaConstants.SOCIAL_X,
                            "Facebook" to AnvayaConstants.SOCIAL_FACEBOOK
                        )
                        links.forEach { (label, url) ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White,
                                modifier = Modifier
                                    .border(1.dp, MlrBorder, RoundedCornerShape(999.dp))
                                    .clickable { openExternalUrl(context, url) }
                            ) {
                                Text(
                                    text = label,
                                    color = MlrPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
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
private fun PlacementKpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = modifier.border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 21.sp, color = MlrInk)
                Text(label, fontSize = 11.5.sp, color = MlrMuted)
            }
        }
    }
}

@Composable
private fun PlacementRowCard(
    rank: Int,
    company: PlacementCompany,
    maxOffers: Int,
    totalOffers: Int
) {
    val barFraction = (company.offers.toFloat() / maxOffers.toFloat()).coerceIn(0.04f, 1f)
    val sharePct = ((company.offers * 100.0) / totalOffers).let { String.format("%.1f%%", it) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MlrBorder, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MlrSky),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$rank",
                        color = MlrPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = company.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MlrInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${company.offers}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = MlrPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "($sharePct)",
                    fontSize = 11.sp,
                    color = MlrMuted
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFFEEF3FA))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(listOf(MlrPrimary, Color(0xFF0D6EFD)))
                        )
                )
            }
        }
    }
}
