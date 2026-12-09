package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.PendingStaffRegistration
import com.example.auth.StaffRegistrationStore
import com.example.model.StaffAccessRole
import com.example.ui.components.EktaBrandMark
import com.example.ui.components.ErrorBanner
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.RoyalBlueAccent
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TopBarTurquoise
import com.example.ui.theme.TurquoiseSoft
import com.example.ui.theme.TurquoiseText
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private enum class AuthMode(val labelRes: Int, val icon: ImageVector) {
    LOGIN(R.string.auth_tab_login, Icons.AutoMirrored.Rounded.Login),
    REGISTER(R.string.auth_tab_register, Icons.Rounded.PersonAdd)
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var selectedLoginRole by remember {
        mutableStateOf(StaffRegistrationStore.getSelectedLoginRole(context))
    }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }
    var isResettingPassword by remember { mutableStateOf(false) }
    var showEmailVerificationDialog by remember { mutableStateOf(false) }
    var unverifiedEmailAddress by remember { mutableStateOf("") }
    var isResendingVerification by remember { mutableStateOf(false) }

    // Login state
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }
    var loginEmailError by remember { mutableStateOf<String?>(null) }
    var loginPasswordError by remember { mutableStateOf<String?>(null) }

    // Registration state
    var regFullName by remember { mutableStateOf("") }
    var regRole by remember { mutableStateOf(StaffAccessRole.STAFF) }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regPasswordVisible by remember { mutableStateOf(false) }
    var regFacilityName by remember { mutableStateOf("EKTA 47 GYM & FITNESS CENTRE") }
    var regPhone by remember { mutableStateOf("") }
    var regPin by remember { mutableStateOf("") }
    var regPinVisible by remember { mutableStateOf(false) }
    var regAgreedToTerms by remember { mutableStateOf(false) }

    // Validation error highlights
    var regNameError by remember { mutableStateOf<String?>(null) }
    var regEmailError by remember { mutableStateOf<String?>(null) }
    var regPasswordError by remember { mutableStateOf<String?>(null) }
    var regPhoneError by remember { mutableStateOf<String?>(null) }
    var regPinError by remember { mutableStateOf<String?>(null) }
    var regTermsError by remember { mutableStateOf<String?>(null) }

    // Email/Password login handler
    val handleEmailPasswordLogin: () -> Unit = {
        focusManager.clearFocus()
        errorMessage = null
        loginEmailError = null
        loginPasswordError = null

        val cleanEmail = loginEmail.trim()
        val cleanPass = loginPassword

        var hasError = false
        if (cleanEmail.isBlank()) {
            loginEmailError = "Please enter your staff email"
            hasError = true
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            loginEmailError = "Please enter a valid email address"
            hasError = true
        }

        if (cleanPass.isBlank()) {
            loginPasswordError = "Please enter your password"
            hasError = true
        } else if (cleanPass.length < 6) {
            loginPasswordError = "Password must be at least 6 characters"
            hasError = true
        }

        if (!hasError) {
            isLoading = true
            scope.launch {
                try {
                    val authResult = Firebase.auth.signInWithEmailAndPassword(cleanEmail, cleanPass).await()
                    val user = authResult.user
                    isLoading = false
                    val isRootAdmin = cleanEmail.equals("bravoankur2005@gmail.com", ignoreCase = true)
                    if (user != null && !user.isEmailVerified && !isRootAdmin) {
                        unverifiedEmailAddress = cleanEmail
                        showEmailVerificationDialog = true
                    } else {
                        onAuthSuccess()
                    }
                } catch (e: Exception) {
                    isLoading = false
                    errorMessage = e.localizedMessage ?: "Invalid credentials or account not found"
                }
            }
        }
    }

    // Registration handler
    val handleRegister: () -> Unit = {
        focusManager.clearFocus()
        errorMessage = null
        regNameError = null
        regEmailError = null
        regPasswordError = null
        regPhoneError = null
        regPinError = null
        regTermsError = null

        var hasError = false
        if (regFullName.trim().length < 2) {
            regNameError = "Please enter staff member's full name"
            hasError = true
        }
        val cleanEmail = regEmail.trim()
        if (cleanEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            regEmailError = "Please enter a valid email address"
            hasError = true
        }
        if (regPassword.length < 6) {
            regPasswordError = "Password must be at least 6 characters"
            hasError = true
        }
        if (regPhone.trim().length < 7) {
            regPhoneError = "Please enter staff contact phone number"
            hasError = true
        }
        val cleanPin = regPin.trim().uppercase()
        if (cleanPin.length < 4) {
            regPinError = "Authorization PIN must be at least 4 characters"
            hasError = true
        } else if (cleanPin != "EKTA47" && cleanPin != "4747" && cleanPin != "1986") {
            regPinError = "Invalid gym PIN. Use authorization code (e.g. EKTA47 / 4747)"
            hasError = true
        }
        if (!regAgreedToTerms) {
            regTermsError = "Please accept the staff privacy and security protocols"
            hasError = true
        }

        if (!hasError) {
            isLoading = true
            val pending = PendingStaffRegistration(
                staffName = regFullName.trim(),
                role = regRole,
                facilityName = regFacilityName.trim().ifBlank { "EKTA 47 GYM & FITNESS CENTRE" },
                phone = regPhone.trim()
            )
            StaffRegistrationStore.savePendingRegistration(context, pending)

            scope.launch {
                try {
                    val authResult = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, regPassword).await()
                    val user = authResult.user
                    if (user != null) {
                        if (regFullName.isNotBlank()) {
                            val profileUpdates = userProfileChangeRequest {
                                displayName = regFullName.trim()
                            }
                            user.updateProfile(profileUpdates).await()
                        }
                        try {
                            user.sendEmailVerification().await()
                        } catch (e: Exception) {
                            android.util.Log.w("AuthScreen", "Email verification note: ${e.message}")
                        }
                    }
                    isLoading = false
                    val isRootAdmin = cleanEmail.equals("bravoankur2005@gmail.com", ignoreCase = true)
                    if (user != null && !user.isEmailVerified && !isRootAdmin) {
                        unverifiedEmailAddress = cleanEmail
                        showEmailVerificationDialog = true
                    } else {
                        onAuthSuccess()
                    }
                } catch (e: Exception) {
                    isLoading = false
                    errorMessage = e.localizedMessage ?: "Registration failed. Try signing in or retry."
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // EKTA 47 Brand Header - Clean & focused on logo and name
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TopBarTurquoise)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .align(Alignment.Center)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        EktaBrandMark(
                            size = 60.dp,
                            useWhiteSurface = true
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.brand_full_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.brand_established),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }

                    IconButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                            .testTag("auth_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HelpOutline,
                            contentDescription = "Staff Access Help",
                            tint = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mode Toggle Tabs: Staff Login vs Staff Registration
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = SurfaceCard,
                        contentColor = RoyalBlueAccent,
                        indicator = { tabPositions ->
                            if (selectedTabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                    color = RoyalBlueAccent,
                                    height = 3.dp
                                )
                            }
                        },
                        divider = {
                            HorizontalDivider(color = BorderSubtle)
                        }
                    ) {
                        AuthMode.entries.forEachIndexed { index, mode ->
                            val selected = selectedTabIndex == index
                            Tab(
                                selected = selected,
                                onClick = {
                                    selectedTabIndex = index
                                    errorMessage = null
                                },
                                text = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = mode.icon,
                                            contentDescription = null,
                                            tint = if (selected) RoyalBlueAccent else TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(mode.labelRes),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) RoyalBlueAccent else TextMuted
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .testTag("auth_tab_${mode.name.lowercase()}")
                            )
                        }
                    }
                }

                errorMessage?.let { msg ->
                    ErrorBanner(message = msg)
                }

                if (selectedTabIndex == 0) {
                    // STAFF LOGIN MODE
                    StaffLoginCard(
                        selectedRole = selectedLoginRole,
                        onRoleSelect = { role ->
                            selectedLoginRole = role
                            StaffRegistrationStore.saveSelectedLoginRole(context, role)
                        },
                        email = loginEmail,
                        onEmailChange = {
                            loginEmail = it
                            loginEmailError = null
                        },
                        emailError = loginEmailError,
                        password = loginPassword,
                        onPasswordChange = {
                            loginPassword = it
                            loginPasswordError = null
                        },
                        passwordError = loginPasswordError,
                        passwordVisible = loginPasswordVisible,
                        onTogglePasswordVisibility = { loginPasswordVisible = !loginPasswordVisible },
                        onForgotPasswordClick = {
                            forgotPasswordEmail = loginEmail.trim()
                            showForgotPasswordDialog = true
                        },
                        isLoading = isLoading,
                        onLoginClick = handleEmailPasswordLogin,
                        onSwitchToRegister = {
                            selectedTabIndex = 1
                            errorMessage = null
                        }
                    )
                } else {
                    // STAFF REGISTRATION MODE
                    StaffRegistrationCard(
                        fullName = regFullName,
                        onFullNameChange = {
                            regFullName = it
                            regNameError = null
                        },
                        fullNameError = regNameError,
                        role = regRole,
                        onRoleChange = { regRole = it },
                        email = regEmail,
                        onEmailChange = {
                            regEmail = it
                            regEmailError = null
                        },
                        emailError = regEmailError,
                        password = regPassword,
                        onPasswordChange = {
                            regPassword = it
                            regPasswordError = null
                        },
                        passwordError = regPasswordError,
                        passwordVisible = regPasswordVisible,
                        onTogglePasswordVisibility = { regPasswordVisible = !regPasswordVisible },
                        facilityName = regFacilityName,
                        onFacilityNameChange = { regFacilityName = it },
                        phone = regPhone,
                        onPhoneChange = {
                            regPhone = it
                            regPhoneError = null
                        },
                        phoneError = regPhoneError,
                        pin = regPin,
                        onPinChange = {
                            regPin = it
                            regPinError = null
                        },
                        pinError = regPinError,
                        pinVisible = regPinVisible,
                        onTogglePinVisibility = { regPinVisible = !regPinVisible },
                        agreedToTerms = regAgreedToTerms,
                        onAgreedChange = {
                            regAgreedToTerms = it
                            regTermsError = null
                        },
                        termsError = regTermsError,
                        isLoading = isLoading,
                        onRegisterClick = handleRegister,
                        onSwitchToLogin = {
                            selectedTabIndex = 0
                            errorMessage = null
                        }
                    )
                }
            }
        }
    }

    // Forgot Password Dialog
    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isResettingPassword) showForgotPasswordDialog = false
            },
            title = {
                Text(
                    text = "Forgot Password",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter your registered staff email address to receive a secure password reset link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = forgotPasswordEmail,
                        onValueChange = { forgotPasswordEmail = it },
                        label = { Text("Staff Email") },
                        placeholder = { Text("e.g. staff@ekta47gym.com") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Outlined.Email, contentDescription = null, tint = TextMuted)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(8.dp),
                        colors = outlinedColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forgot_password_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val emailToSend = forgotPasswordEmail.trim()
                        if (emailToSend.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(emailToSend).matches()) {
                            Toast.makeText(context, "Please enter a valid email address", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        isResettingPassword = true
                        scope.launch {
                            try {
                                Firebase.auth.sendPasswordResetEmail(emailToSend).await()
                                isResettingPassword = false
                                showForgotPasswordDialog = false
                                Toast.makeText(context, "Password reset email sent to $emailToSend", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                isResettingPassword = false
                                Toast.makeText(context, e.localizedMessage ?: "Failed to send reset email", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    enabled = !isResettingPassword,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueAccent)
                ) {
                    if (isResettingPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("Send Reset Link")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showForgotPasswordDialog = false },
                    enabled = !isResettingPassword
                ) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    if (showEmailVerificationDialog) {
        AlertDialog(
            onDismissRequest = { showEmailVerificationDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = RoyalBlueAccent
                    )
                    Text(
                        text = "Verify Your Email",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "A verification email was sent to:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = unverifiedEmailAddress,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlueAccent
                    )
                    Text(
                        text = "Please verify your email address to access EKTA 47 GYM. You can tap resend below if you need a new link.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val user = Firebase.auth.currentUser
                        if (user != null) {
                            isResendingVerification = true
                            scope.launch {
                                try {
                                    user.sendEmailVerification().await()
                                    isResendingVerification = false
                                    Toast.makeText(context, "Verification email resent to $unverifiedEmailAddress", Toast.LENGTH_SHORT).show()
                                } catch (e: Exception) {
                                    isResendingVerification = false
                                    Toast.makeText(context, e.localizedMessage ?: "Failed to resend", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    enabled = !isResendingVerification,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueAccent)
                ) {
                    if (isResendingVerification) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text("Resend Verification Email")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailVerificationDialog = false }) {
                    Text("Close", color = TextMuted)
                }
            }
        )
    }

    if (showHelpDialog) {
        StaffAuthHelpDialog(onDismiss = { showHelpDialog = false })
    }
}

@Composable
private fun StaffLoginCard(
    selectedRole: StaffAccessRole,
    onRoleSelect: (StaffAccessRole) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    passwordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    isLoading: Boolean,
    onLoginClick: () -> Unit,
    onSwitchToRegister: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Admin and Trainer/Staff role selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleSelectionPill(
                    role = StaffAccessRole.ADMIN,
                    selected = selectedRole == StaffAccessRole.ADMIN,
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Admin",
                    subtitle = "Administrator",
                    onClick = { onRoleSelect(StaffAccessRole.ADMIN) },
                    modifier = Modifier.weight(1f)
                )

                RoleSelectionPill(
                    role = StaffAccessRole.STAFF,
                    selected = selectedRole == StaffAccessRole.STAFF,
                    icon = Icons.Rounded.Badge,
                    title = "Trainer / Staff",
                    subtitle = "Operations",
                    onClick = { onRoleSelect(StaffAccessRole.STAFF) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Email Field
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Staff Email") },
                placeholder = { Text("e.g. staff@ekta47gym.com") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Email, contentDescription = null, tint = TextMuted)
                },
                isError = emailError != null,
                supportingText = emailError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_email_input")
            )

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Lock, contentDescription = null, tint = TextMuted)
                },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisibility) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = TextMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordError != null,
                supportingText = passwordError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_password_input")
            )

            // Forgot Password Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onForgotPasswordClick,
                    modifier = Modifier.testTag("forgot_password_button")
                ) {
                    Text(
                        text = "Forgot Password?",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = RoyalBlueAccent
                    )
                }
            }

            // Primary Login Button
            Button(
                onClick = onLoginClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlueAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("login_submit_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.signing_in),
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Login,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Login",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(color = BorderSubtle)

            // Existing Registration Option
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New staff member?",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                TextButton(
                    onClick = onSwitchToRegister,
                    modifier = Modifier.testTag("switch_to_register_button")
                ) {
                    Text(
                        text = "Register Staff Profile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun StaffRegistrationCard(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    fullNameError: String?,
    role: StaffAccessRole,
    onRoleChange: (StaffAccessRole) -> Unit,
    email: String,
    onEmailChange: (String) -> Unit,
    emailError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordError: String?,
    passwordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    facilityName: String,
    onFacilityNameChange: (String) -> Unit,
    phone: String,
    onPhoneChange: (String) -> Unit,
    phoneError: String?,
    pin: String,
    onPinChange: (String) -> Unit,
    pinError: String?,
    pinVisible: Boolean,
    onTogglePinVisibility: () -> Unit,
    agreedToTerms: Boolean,
    onAgreedChange: (Boolean) -> Unit,
    termsError: String?,
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Role selection for registration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleSelectionPill(
                    role = StaffAccessRole.ADMIN,
                    selected = role == StaffAccessRole.ADMIN,
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Admin",
                    subtitle = "Administrator",
                    onClick = { onRoleChange(StaffAccessRole.ADMIN) },
                    modifier = Modifier.weight(1f)
                )

                RoleSelectionPill(
                    role = StaffAccessRole.STAFF,
                    selected = role == StaffAccessRole.STAFF,
                    icon = Icons.Rounded.Badge,
                    title = "Trainer / Staff",
                    subtitle = "Operations",
                    onClick = { onRoleChange(StaffAccessRole.STAFF) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Staff Full Name
            OutlinedTextField(
                value = fullName,
                onValueChange = onFullNameChange,
                label = { Text(stringResource(R.string.auth_staff_name)) },
                placeholder = { Text("e.g. Rohan Sharma") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Person, contentDescription = null, tint = TextMuted)
                },
                isError = fullNameError != null,
                supportingText = fullNameError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_staff_name")
            )

            // Staff Email
            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Staff Email") },
                placeholder = { Text("e.g. staff@ekta47gym.com") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Email, contentDescription = null, tint = TextMuted)
                },
                isError = emailError != null,
                supportingText = emailError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_staff_email")
            )

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Lock, contentDescription = null, tint = TextMuted)
                },
                trailingIcon = {
                    IconButton(onClick = onTogglePasswordVisibility) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = TextMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordError != null,
                supportingText = passwordError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_staff_password")
            )

            // Facility / Branch Name
            OutlinedTextField(
                value = facilityName,
                onValueChange = onFacilityNameChange,
                label = { Text(stringResource(R.string.auth_facility_name)) },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Business, contentDescription = null, tint = TextMuted)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_facility_name")
            )

            // Staff Contact Phone
            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = { Text(stringResource(R.string.auth_staff_phone)) },
                placeholder = { Text("e.g. +91 98765 43210") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Phone, contentDescription = null, tint = TextMuted)
                },
                isError = phoneError != null,
                supportingText = phoneError?.let { { Text(text = it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_staff_phone")
            )

            // Gym Security Authorization PIN
            OutlinedTextField(
                value = pin,
                onValueChange = onPinChange,
                label = { Text(stringResource(R.string.auth_auth_code)) },
                placeholder = { Text("e.g. EKTA47 or 4747") },
                leadingIcon = {
                    Icon(imageVector = Icons.Outlined.Lock, contentDescription = null, tint = TextMuted)
                },
                trailingIcon = {
                    IconButton(onClick = onTogglePinVisibility) {
                        Icon(
                            imageVector = if (pinVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (pinVisible) "Hide PIN" else "Show PIN",
                            tint = TextMuted
                        )
                    }
                },
                visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = pinError != null,
                supportingText = {
                    Text(
                        text = pinError ?: stringResource(R.string.auth_auth_code_hint),
                        color = if (pinError != null) MaterialTheme.colorScheme.error else TextMuted
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(8.dp),
                colors = outlinedColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reg_auth_pin")
            )

            // Terms & Code of Conduct Checkbox
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAgreedChange(!agreedToTerms) }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = agreedToTerms,
                    onCheckedChange = onAgreedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = RoyalBlueAccent,
                        uncheckedColor = TextMuted
                    ),
                    modifier = Modifier.testTag("reg_terms_checkbox")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = stringResource(R.string.auth_terms_agreement),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (termsError != null) MaterialTheme.colorScheme.error else TextPrimary
                    )
                    if (termsError != null) {
                        Text(
                            text = termsError,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderSubtle)

            // Complete Registration Button
            Button(
                onClick = onRegisterClick,
                enabled = !isLoading,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoyalBlueAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("register_staff_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Registering & Authenticating…",
                        style = MaterialTheme.typography.labelLarge
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.auth_btn_register),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have staff access?",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                TextButton(
                    onClick = onSwitchToLogin,
                    modifier = Modifier.testTag("switch_to_login_button")
                ) {
                    Text(
                        text = "Sign In Instead",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlueAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleSelectionPill(
    role: StaffAccessRole,
    selected: Boolean,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) RoyalBlueAccent.copy(alpha = 0.08f) else SurfaceCanvas
        ),
        border = BorderStroke(
            1.5.dp,
            if (selected) RoyalBlueAccent else BorderSubtle
        ),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag("role_select_${role.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) RoyalBlueAccent else TextMuted,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) RoyalBlueAccent else TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = RoyalBlueAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun StaffAuthHelpDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Security,
                    contentDescription = null,
                    tint = RoyalBlueAccent
                )
                Text(
                    text = stringResource(R.string.auth_help_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "EKTA 47 GYM & FITNESS CENTRE (Since 1986)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TurquoiseText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Access is restricted to authorized gym administrators and staff members.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )

                HorizontalDivider(color = BorderSubtle)

                Text(
                    text = "Staff Duty Clearances:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "• Admin: Full clearance for gym records, plans, financials and telemetry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "• Trainer / Staff: Operational turnstile check-ins, attendance, and member lookup.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                HorizontalDivider(color = BorderSubtle)

                Text(
                    text = "Staff Onboarding PIN:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "New staff members must enter the facility authorization key (default: EKTA47 or 4747). Contact the General Manager if you need assistance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlueAccent)
            ) {
                Text("Got It")
            }
        }
    )
}

@Composable
private fun outlinedColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RoyalBlueAccent,
    unfocusedBorderColor = BorderSubtle,
    focusedLabelColor = RoyalBlueAccent,
    unfocusedLabelColor = TextMuted,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)
