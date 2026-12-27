package com.mlritm.anvaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.ui.components.FullscreenImageViewerDialog
import com.mlritm.anvaya.ui.components.MlritmLogo
import com.mlritm.anvaya.ui.screens.AttendanceScreen
import com.mlritm.anvaya.ui.screens.DailyLearningScreen
import com.mlritm.anvaya.ui.screens.DashboardScreen
import com.mlritm.anvaya.ui.screens.LoginScreen
import com.mlritm.anvaya.ui.screens.NotificationsScreen
import com.mlritm.anvaya.ui.screens.PlacementsScreen
import com.mlritm.anvaya.ui.screens.PortalWebViewScreen
import com.mlritm.anvaya.ui.screens.TimetableScreen
import com.mlritm.anvaya.ui.state.AnvayaViewModel
import com.mlritm.anvaya.ui.state.MainTab
import com.mlritm.anvaya.ui.theme.AnvayaTheme
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrMuted
import com.mlritm.anvaya.ui.theme.MlrPrimary
import com.mlritm.anvaya.ui.theme.MlrRed
import com.mlritm.anvaya.ui.theme.MlrSky

class MainActivity : ComponentActivity() {

    private val viewModel: AnvayaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AnvayaTheme {
                AnvayaRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun AnvayaRoot(viewModel: AnvayaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    when {
        state.checkingSession -> {
            Box(
                modifier = Modifier.fillMaxSize().background(MlrBg),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MlritmLogo(size = 84.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("ANVAYA ERP", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = MlrInk)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Connecting to MLRITM live portal…", color = MlrMuted, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = MlrPrimary)
                }
            }
        }

        !state.isAuthenticated && !state.inGuestMode -> {
            LoginScreen(
                state = state,
                onSignIn = viewModel::signIn,
                onOpenWebViewLogin = viewModel::openWebViewLogin,
                onExplorePublic = viewModel::continueAsGuest,
                onRequestPasswordReset = viewModel::requestPasswordReset,
                onClearForgotFeedback = viewModel::clearForgotPasswordFeedback,
                onClearLoginError = viewModel::clearLoginError
            )
        }

        else -> {
            val navTabs = if (state.isAuthenticated) {
                listOf(MainTab.HOME, MainTab.ATTEND, MainTab.CLASSES, MainTab.NOTICES, MainTab.PORTAL)
            } else {
                listOf(MainTab.HOME, MainTab.DAILY, MainTab.PLACEMENTS, MainTab.PORTAL)
            }

            // Allow hardware back from secondary tabs (Daily/Placements while signed in) back to Home
            BackHandler(
                enabled = state.isAuthenticated && (state.activeTab == MainTab.DAILY || state.activeTab == MainTab.PLACEMENTS)
            ) {
                viewModel.selectTab(MainTab.HOME)
            }

            Scaffold(
                containerColor = MlrBg,
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                        navTabs.forEach { tab ->
                            val icon = when (tab) {
                                MainTab.HOME -> Icons.Rounded.Home
                                MainTab.ATTEND -> Icons.AutoMirrored.Rounded.FactCheck
                                MainTab.CLASSES -> Icons.Rounded.CalendarMonth
                                MainTab.NOTICES -> Icons.Rounded.Campaign
                                MainTab.PORTAL -> Icons.Rounded.Language
                                MainTab.DAILY -> Icons.Rounded.AutoStories
                                MainTab.PLACEMENTS -> Icons.Rounded.WorkOutline
                            }
                            NavigationBarItem(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    if (tab == MainTab.NOTICES && state.unreadNoticeCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge(containerColor = MlrRed, contentColor = Color.White) {
                                                    Text("${state.unreadNoticeCount}")
                                                }
                                            }
                                        ) {
                                            Icon(icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MlrPrimary,
                                    selectedTextColor = MlrPrimary,
                                    indicatorColor = MlrSky,
                                    unselectedIconColor = MlrMuted,
                                    unselectedTextColor = MlrMuted
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (state.activeTab) {
                        MainTab.HOME -> DashboardScreen(
                            state = state,
                            onRefresh = {
                                if (state.isAuthenticated) viewModel.refreshDashboard()
                                else viewModel.loadPublicPortal()
                            },
                            onOpenAttendance = { viewModel.selectTab(MainTab.ATTEND) },
                            onOpenClasses = { viewModel.selectTab(MainTab.CLASSES) },
                            onOpenNotices = { viewModel.selectTab(MainTab.NOTICES) },
                            onOpenPortalUrl = viewModel::openPortalUrl,
                            onOpenDailyCategory = { cat ->
                                viewModel.selectDailyCategory(cat)
                                viewModel.selectTab(MainTab.DAILY)
                            },
                            onOpenPlacements = { viewModel.selectTab(MainTab.PLACEMENTS) },
                            onReturnToLogin = viewModel::returnToLogin,
                            onSignOut = viewModel::signOut
                        )

                        MainTab.ATTEND -> AttendanceScreen(
                            state = state,
                            onRefreshClass = { viewModel.loadAttendance() },
                            onRefreshBiometric = viewModel::loadBiometric,
                            onOpenMaterial = viewModel::openPortalUrl
                        )

                        MainTab.CLASSES -> TimetableScreen(
                            state = state,
                            onRefreshAll = {
                                viewModel.loadTimetable()
                                viewModel.loadInternalMarks()
                                viewModel.loadSubjects()
                            }
                        )

                        MainTab.NOTICES -> NotificationsScreen(
                            state = state,
                            onRefresh = viewModel::loadNotifications,
                            onOpenInPortal = { viewModel.openPortalUrl(AnvayaConstants.NOTIFICATIONS_URL) }
                        )

                        MainTab.PORTAL -> PortalWebViewScreen(
                            targetUrl = state.portalTargetUrl,
                            onAuthenticatedUrl = viewModel::onWebViewPageAuthenticated,
                            onSessionExpired = viewModel::onWebViewSessionExpired
                        )

                        MainTab.DAILY -> DailyLearningScreen(
                            state = state,
                            onSelectCategory = viewModel::selectDailyCategory,
                            onNavigateUrl = viewModel::loadDailyCategory,
                            onOpenFullscreenImage = viewModel::openFullscreenImage
                        )

                        MainTab.PLACEMENTS -> PlacementsScreen(
                            state = state,
                            onRefresh = viewModel::loadPublicPortal
                        )
                    }
                }
            }
        }
    }

    state.fullscreenImageUrl?.takeIf { it.isNotBlank() }?.let { url ->
        FullscreenImageViewerDialog(
            imageUrl = url,
            title = state.fullscreenImageTitle,
            onDismiss = viewModel::closeFullscreenImage
        )
    }
}
