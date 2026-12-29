package com.example.bikesupport.ui.auth

import android.util.Patterns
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.bikesupport.R
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeNavyIconBox
import com.example.bikesupport.ui.theme.BikeOnSurfaceVariantLight
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.util.Constants
import com.example.bikesupport.util.UiState

/**
 * Menampung hasil validasi formulir Login agar error bisa diarahkan tepat ke kolom terkait
 * maupun sebagai banner umum (misalnya ketika kedua kolom dibiarkan kosong).
 */
private data class LoginValidationResult(
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null
) {
    val isValid: Boolean
        get() = emailError == null && passwordError == null && generalError == null
}

/**
 * Layar Masuk / Login BikeSupport (memenuhi REQ-AUTH-03 & REQ-AUTH-05).
 *
 * Cara kerja & alur state:
 * - State input memakai `rememberSaveable` agar teks tetap aman saat rotasi layar.
 * - Validasi dilakukan lokal terlebih dahulu sebelum memanggil `authViewModel.login()`.
 * - Saat login sukses, `LaunchedEffect(loginState)` mereset state lalu mengarahkan pengguna
 *   sesuai peran (`Admin` ke Dashboard Admin, `Customer` ke Katalog Customer).
 */
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToAdminHome: () -> Unit,
    onNavigateToCustomerHome: () -> Unit
) {
    val loginState by authViewModel.loginState.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // Memisahkan pesan error per-kolom (border merah sesuai Figma) dan error umum.
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var generalError by rememberSaveable { mutableStateOf<String?>(null) }

    // String resource diambil di scope Composable karena fungsi validasi murni tidak punya akses context UI.
    val errEmptyFields = stringResource(R.string.empty_fields)
    val errInvalidEmail = stringResource(R.string.invalid_email)
    val errPasswordShort = stringResource(R.string.password_short)

    // Memantau hasil login dari server lalu melakukan navigasi berbasis peran.
    LaunchedEffect(loginState) {
        val currentState = loginState
        if (currentState is UiState.Success) {
            val user = currentState.data
            authViewModel.resetLoginState()
            if (user.role == Constants.ROLE_ADMIN) {
                onNavigateToAdminHome()
            } else {
                onNavigateToCustomerHome()
            }
        }
    }

    val isLoading = loginState is UiState.Loading
    val serverError = (loginState as? UiState.Error)?.message
    val bannerError = generalError ?: serverError

    // Lambda bersama agar tombol "Masuk" dan tombol Done di keyboard menjalankan validasi yang identik.
    val submitLogin: () -> Unit = {
        keyboardController?.hide()
        val trimmedEmail = email.trim()
        val result = validateLoginInput(
            email = trimmedEmail,
            password = password,
            errEmptyFields = errEmptyFields,
            errInvalidEmail = errInvalidEmail,
            errPasswordShort = errPasswordShort
        )
        emailError = result.emailError
        passwordError = result.passwordError
        generalError = result.generalError

        if (result.isValid) {
            authViewModel.login(trimmedEmail, password)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BikeSurfaceLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Header navy atas dengan dekorasi lingkaran konsentris dan badge logo BikeSupport.
            AuthHeroHeader(
                title = stringResource(R.string.login_title),
                subtitle = stringResource(R.string.login_subtitle)
            )

            // Area formulir utama dengan label tegas di atas setiap kolom input.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                BikeLabeledTextField(
                    value = email,
                    onValueChange = { input ->
                        // Menghapus spasi/tab/non-breaking space agar hasil salin-tempel email tidak gagal validasi.
                        email = sanitizeEmailInput(input)
                        emailError = null
                        generalError = null
                        if (loginState is UiState.Error) authViewModel.resetLoginState()
                    },
                    label = stringResource(R.string.email),
                    placeholder = "nama@email.com",
                    errorText = emailError,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = BikePlaceholderLight,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                BikeLabeledTextField(
                    value = password,
                    onValueChange = { input ->
                        password = input
                        passwordError = null
                        generalError = null
                        if (loginState is UiState.Error) authViewModel.resetLoginState()
                    },
                    label = stringResource(R.string.password),
                    placeholder = "Masukkan kata sandi",
                    errorText = passwordError,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = BikePlaceholderLight,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        PasswordVisibilityToggle(
                            visible = passwordVisible,
                            onToggle = { passwordVisible = !passwordVisible }
                        )
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submitLogin() }
                    )
                )

                if (!bannerError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    BikeInfoBanner(
                        text = bannerError,
                        type = BadgeType.ERROR
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                BikePrimaryButton(
                    text = stringResource(R.string.btn_login),
                    onClick = submitLogin,
                    isLoading = isLoading,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthFooterLinkRow(
                    promptText = stringResource(R.string.login_no_account),
                    actionText = stringResource(R.string.register),
                    enabled = !isLoading,
                    onActionClick = {
                        authViewModel.resetLoginState()
                        onNavigateToRegister()
                    }
                )
            }
        }
    }
}

/**
 * Fungsi validasi murni untuk formulir Login.
 * Memisahkan logika validasi dari UI membuat kode lebih mudah dibaca dan diuji.
 */
private fun validateLoginInput(
    email: String,
    password: String,
    errEmptyFields: String,
    errInvalidEmail: String,
    errPasswordShort: String
): LoginValidationResult {
    return when {
        email.isBlank() && password.isBlank() -> LoginValidationResult(generalError = errEmptyFields)
        email.isBlank() -> LoginValidationResult(emailError = errEmptyFields)
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> LoginValidationResult(emailError = errInvalidEmail)
        password.isBlank() -> LoginValidationResult(passwordError = errEmptyFields)
        password.length < 6 -> LoginValidationResult(passwordError = errPasswordShort)
        else -> LoginValidationResult()
    }
}

/**
 * Membersihkan seluruh karakter whitespace (termasuk spasi biasa, tab, dan non-breaking space)
 * dari kolom email. Dipakai ulang oleh RegisterScreen agar perilaku input seragam.
 */
internal fun sanitizeEmailInput(rawInput: String): String {
    return rawInput.replace(Regex("[\\s\\u00A0]+"), "")
}

/**
 * Header Dark Navy bersama untuk layar Masuk dan Daftar sesuai desain Figma.
 * Menggunakan `internal` agar bisa dipakai langsung oleh RegisterScreen dalam package/modul yang sama.
 */
@Composable
internal fun AuthHeroHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    NavyConcentricHero(
        modifier = modifier.fillMaxWidth(),
        shape = RectangleShape,
        ringCenterXFraction = 0.90f,
        ringCenterYFraction = 0.22f
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(BikeNavyIconBox),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = stringResource(R.string.app_name),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC5D4E8)
            )
        }
    }
}

/**
 * Tombol ikon mata untuk menampilkan atau menyembunyikan isi kolom kata sandi.
 * Dipakai ulang pada LoginScreen dan kedua kolom kata sandi di RegisterScreen.
 */
@Composable
internal fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit
) {
    val icon = if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
    val description = if (visible) {
        stringResource(R.string.hide_password)
    } else {
        stringResource(R.string.show_password)
    }
    IconButton(onClick = onToggle) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = BikePlaceholderLight,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Baris tautan bawah pada layar autentikasi (contoh: "Belum punya akun? Daftar di sini").
 * Memberi jarak eksplisit `Spacer(4.dp)` dan `trim()` agar teks tidak pernah menempel.
 */
@Composable
internal fun AuthFooterLinkRow(
    promptText: String,
    actionText: String,
    enabled: Boolean,
    onActionClick: () -> Unit
) {
    val cleanPrompt = remember(promptText) { promptText.trim() }
    val cleanAction = remember(actionText) { actionText.trim() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = cleanPrompt,
            style = MaterialTheme.typography.bodyMedium,
            color = BikeOnSurfaceVariantLight
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = cleanAction,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (enabled) BikeBluePrimary else BikePlaceholderLight,
            modifier = Modifier.clickable(enabled = enabled, onClick = onActionClick)
        )
    }
}