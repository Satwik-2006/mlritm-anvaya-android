package com.mlritm.anvaya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mlritm.anvaya.data.AnvayaConstants
import com.mlritm.anvaya.ui.components.MlritmLogo
import com.mlritm.anvaya.ui.components.PrimaryGradientButton
import com.mlritm.anvaya.ui.components.StatusBanner
import com.mlritm.anvaya.ui.state.AnvayaUiState
import com.mlritm.anvaya.ui.theme.MlrBg
import com.mlritm.anvaya.ui.theme.MlrBlue
import com.mlritm.anvaya.ui.theme.MlrBorder
import com.mlritm.anvaya.ui.theme.MlrGreen
import com.mlritm.anvaya.ui.theme.MlrInk
import com.mlritm.anvaya.ui.theme.MlrInputBg
import com.mlritm.anvaya.ui.theme.MlrInputBorder
import com.mlritm.anvaya.ui.theme.MlrMuted
import com.mlritm.anvaya.ui.theme.MlrPrimary
import com.mlritm.anvaya.ui.theme.MlrPrimaryDark
import com.mlritm.anvaya.ui.theme.MlrPrimaryDeep
import com.mlritm.anvaya.ui.theme.MlrRed
import com.mlritm.anvaya.ui.theme.MlrSky

@Composable
fun LoginScreen(
    state: AnvayaUiState,
    onSignIn: (userId: String, password: String, rememberUserId: Boolean) -> Unit,
    onOpenWebViewLogin: () -> Unit,
    onExplorePublic: () -> Unit,
    onRequestPasswordReset: (userId: String) -> Unit,
    onClearForgotFeedback: () -> Unit,
    onClearLoginError: () -> Unit
) {
    var userId by rememberSaveable(state.savedUserId) { mutableStateOf(state.savedUserId) }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var rememberUserId by rememberSaveable { mutableStateOf(true) }
    var showForgotDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MlrBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Institution top ribbon (matching anvaya.pg.mlritm.ac.in header bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(MlrPrimaryDeep, MlrPrimary, MlrPrimaryDark)
                    )
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Dundigal, Hyderabad",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White
            ) {
                Text(
                    text = AnvayaConstants.EAPCET_CODE,
                    color = MlrPrimaryDeep,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // College Header Card
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MlritmLogo(size = 52.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AnvayaConstants.COLLEGE_TOP_TITLE,
                            color = MlrRed,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = 0.3.sp
                        )
                        Text(
                            text = AnvayaConstants.COLLEGE_SUBTITLE,
                            color = MlrInk,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.2.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccreditationPill("NAAC", "Accredited", MlrRed, modifier = Modifier.weight(1f))
                    AccreditationPill("NBA", "Programs", MlrPrimary, modifier = Modifier.weight(1f))
                    AccreditationPill("17 Years", "Excellence", MlrGreen, modifier = Modifier.weight(1f))
                }
            }
        }

        // Live Campus Placements 2026 Strip
        val tickerItems = state.publicData?.placements.orEmpty()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF064D9C), Color(0xFF0968D4), Color(0xFF08478F))
                    )
                )
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkOutline,
                contentDescription = null,
                tint = Color(0xFFF5B301),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = state.publicData?.tickerHeading ?: "Campus Placements 2026",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            if (tickerItems.isNotEmpty()) {
                Spacer(modifier = Modifier.width(10.dp))
                tickerItems.take(10).forEach { company ->
                    Text(
                        text = "•  ${company.name} (${company.offers})  ",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Main Sign-In Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, Color(0xFFDCE8F4), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MlrSky),
                    contentAlignment = Alignment.Center
                ) {
                    MlritmLogo(size = 44.dp)
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Welcome to ANVAYA ERP",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = MlrInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sign in to access MLRITM's live academic and student services.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                if (!state.loginError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    StatusBanner(
                        message = state.loginError,
                        isError = true
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // User ID / Email
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "User ID / Email",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MlrInk
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = userId,
                        onValueChange = {
                            userId = it
                            if (state.loginError != null) onClearLoginError()
                        },
                        placeholder = { Text("Enter your User ID or email", color = Color(0xFF536B81)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = MlrPrimary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MlrInputBg,
                            unfocusedContainerColor = MlrInputBg,
                            focusedBorderColor = MlrPrimary,
                            unfocusedBorderColor = MlrInputBorder
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Password
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Password",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MlrInk
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            if (state.loginError != null) onClearLoginError()
                        },
                        placeholder = { Text("Enter your password", color = Color(0xFF536B81)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MlrPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = MlrPrimary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MlrInputBg,
                            unfocusedContainerColor = MlrInputBg,
                            focusedBorderColor = MlrPrimary,
                            unfocusedBorderColor = MlrInputBorder
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!state.isLoggingIn) onSignIn(userId, password, rememberUserId)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = rememberUserId,
                            onCheckedChange = { rememberUserId = it },
                            colors = CheckboxDefaults.colors(checkedColor = MlrPrimary)
                        )
                        Text(text = "Remember ID", fontSize = 12.5.sp, color = MlrMuted)
                    }
                    Text(
                        text = "Forgot password?",
                        color = MlrPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onClearForgotFeedback()
                                showForgotDialog = true
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (state.isLoggingIn) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MlrPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.4.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Signing in securely…", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    PrimaryGradientButton(
                        text = "Sign in",
                        onClick = { onSignIn(userId, password, rememberUserId) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onOpenWebViewLogin,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign in via Live Web Portal", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Direct HTTPS only • Credentials go straight to anvaya.pg.mlritm.ac.in",
                    fontSize = 11.sp,
                    color = MlrMuted,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Public Access Card (Daily Learning + Placements)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .border(1.dp, MlrBorder, RoundedCornerShape(16.dp))
                .clickable(onClick = onExplorePublic),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MlrSky),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = MlrPrimary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore Public Campus Feed",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = MlrInk
                    )
                    Text(
                        text = "Daily Learning (Word, Question, Habit) & Live 2026 Placements — no login required.",
                        fontSize = 12.sp,
                        color = MlrMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Service chips mirroring portal welcome panel
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ServicePill(Icons.Rounded.CalendarMonth, "Courses & timetables", Modifier.weight(1f))
                ServicePill(Icons.AutoMirrored.Rounded.FactCheck, "Attendance & records", Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ServicePill(Icons.Rounded.School, "Exams & results", Modifier.weight(1f))
                ServicePill(Icons.Rounded.Groups, "Faculty & admin", Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF212529))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Admissions • Academics • Finance • Examinations • Placements",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 10.5.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "© 2026 M/S Marri Educational Society. All Rights Reserved.",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialUserId = userId,
            loading = state.forgotPasswordLoading,
            feedback = state.forgotPasswordFeedback,
            onSubmit = onRequestPasswordReset,
            onDismiss = {
                showForgotDialog = false
                onClearForgotFeedback()
            }
        )
    }
}

@Composable
private fun AccreditationPill(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFE),
        modifier = modifier.border(1.dp, MlrBorder, RoundedCornerShape(10.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MlrInk, maxLines = 1)
                Text(subtitle, fontSize = 9.5.sp, color = MlrMuted, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ServicePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = Color.White,
        modifier = modifier.border(1.dp, Color(0xFFDCE8F4), RoundedCornerShape(999.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MlrBlue, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MlrInk, maxLines = 1)
        }
    }
}

@Composable
private fun ForgotPasswordDialog(
    initialUserId: String,
    loading: Boolean,
    feedback: Pair<Boolean, String>?,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var resetId by remember { mutableStateOf(initialUserId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Forgot Password", fontWeight = FontWeight.Bold, color = MlrInk)
        },
        text = {
            Column {
                Text(
                    text = "Enter your User ID to request a temporary password from anvaya.pg.mlritm.ac.in.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = resetId,
                    onValueChange = { resetId = it },
                    placeholder = { Text("Enter your User ID") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (feedback != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusBanner(message = feedback.second, isError = !feedback.first)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(resetId) },
                enabled = !loading
            ) {
                Text(if (loading) "Sending…" else "Send Temporary Password", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
