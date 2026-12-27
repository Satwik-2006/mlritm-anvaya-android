package com.mlritm.anvaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.NotificationItem
import com.mlritm.anvaya.ui.components.BrandedGradientHeader
import com.mlritm.anvaya.ui.components.EmptyStateCard
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.components.formatSyncedTime
import com.mlritm.anvaya.ui.state.AnvayaUiState
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrBorder
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrMuted
import com.mlritm.anvaya.ui.theme.MlrPrimary
import com.mlritm.anvaya.ui.theme.MlrRed
import com.mlritm.anvaya.ui.theme.MlrSky

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    state: AnvayaUiState,
    onRefresh: () -> Unit,
    onOpenInPortal: () -> Unit
) {
    val data = state.notifications

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
    ) {
        BrandedGradientHeader(
            title = "Campus Bulletin",
            subtitle = data?.let {
                val unread = it.items.count { n -> n.isUnread }
                "${it.items.size} circulars • $unread unread • ${formatSyncedTime(it.fetchedAtMillis)}"
            } ?: "Live notices & circulars",
            trailing = {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = state.notificationsLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!state.notificationsError.isNullOrBlank()) {
                    item { StatusBanner(state.notificationsError, onRetry = onRefresh) }
                }

                if (data == null && state.notificationsLoading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MlrPrimary)
                        }
                    }
                } else if (data != null && data.items.isNotEmpty()) {
                    items(data.items, key = { it.id }) { item ->
                        NotificationCardView(item)
                    }
                } else {
                    item {
                        EmptyStateCard(
                            title = "No Circulars Posted",
                            description = "Your Campus Bulletin inbox is currently empty.",
                            actionLabel = "Open Bulletin in Portal",
                            onAction = onOpenInPortal
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCardView(item: NotificationItem) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (item.isUnread) 1.5.dp else 1.dp,
                color = if (item.isUnread) MlrPrimary.copy(alpha = 0.45f) else MlrBorder,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(MlrSky),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Campaign, null, tint = MlrPrimary, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(item.category, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MlrPrimary)
                    if (item.kindLabel.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(6.dp), color = MlrSky) {
                            Text(
                                text = item.kindLabel,
                                color = MlrPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                if (item.isUnread) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(MlrRed))
                        Spacer(Modifier.width(4.dp))
                        Text("Unread", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = MlrRed)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = MlrInk)
            if (item.message.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(item.message, style = MaterialTheme.typography.bodyMedium, color = MlrInk)
            }
            if (item.timestampLabel.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(item.timestampLabel, fontSize = 11.sp, color = MlrMuted)
            }
        }
    }
}
