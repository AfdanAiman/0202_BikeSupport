package com.example.bikesupport.ui.auth

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.bikesupport.R
import com.example.bikesupport.ui.common.BadgeType
import com.example.bikesupport.ui.common.BikeInfoBanner
import com.example.bikesupport.ui.common.BikeLabeledTextField
import com.example.bikesupport.ui.common.BikePrimaryButton
import com.example.bikesupport.ui.theme.BikePlaceholderLight
import com.example.bikesupport.ui.theme.BikeSurfaceLight
import com.example.bikesupport.util.UiState

/**
 * Menampung hasil validasi formulir Daftar agar error dapat ditampilkan langsung
 * di bawah kolom yang bermasalah atau sebagai banner umum.
 */
private data class RegisterValidationResult(
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null &&
                emailError == null &&
                passwordError == null &&
                confirmPasswordError == null &&
                generalError == null
}

/**
 * Layar Daftar Akun Pelanggan baru (memenuhi REQ-AUTH-02).
 *
 * Cara kerja & alur MVVM:
 * - Seluruh akun yang mendaftar melalui layar ini otomatis berperan sebagai Customer di sisi server.
 * - Menggunakan ulang komponen `AuthHeroHeader`, `PasswordVisibilityToggle`, `AuthFooterLinkRow`,
 *   dan fungsi `sanitizeEmailInput` dari `LoginScreen.kt`.
 * - Setelah `registerState` berubah menjadi `UiState.Success`, menampilkan Toast lalu kembali ke Login.
 */
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val registerState by authViewModel.registerState.collectAsState()

    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    // State pesan validasi lokal dipisah per kolom agar tampilan selaras dengan gaya Figma.
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmPasswordError by rememberSaveable { mutableStateOf<String?>(null) }
    var generalError by rememberSaveable { mutableStateOf<String?>(null) }

    val errEmptyFields = stringResource(R.string.empty_fields)
    val errInvalidEmail = stringResource(R.string.invalid_email)
    val errPasswordShort = stringResource(R.string.password_short)
    val errPasswordMismatch = stringResource(R.string.password_mismatch)

    // Menampilkan umpan balik sukses dari server lalu mengarahkan pengguna kembali ke halaman Login.
    LaunchedEffect(registerState) {
        val currentState = registerState
        if (currentState is UiState.Success) {
            Toast.makeText(context, currentState.data, Toast.LENGTH_LONG).show()
            authViewModel.resetRegisterState()
            onNavigateToLogin()
        }
    }

    val isLoading = registerState is UiState.Loading
    val serverError = (registerState as? UiState.Error)?.message
    val bannerError = generalError ?: serverError

    // Membersihkan pesan error server bila sebelumnya registrasi ditolak (mis. email duplikat).
    val clearServerErrorIfNeeded = {
        generalError = null
        if (registerState is UiState.Error) authViewModel.resetRegisterState()
    }

    // Lambda submit tunggal untuk tombol "Daftar" dan aksi keyboard Done.
    val submitRegister: () -> Unit = {
        keyboardController?.hide()
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val result = validateRegisterInput(
            name = trimmedName,
            email = trimmedEmail,
            password = password,
            confirmPassword = confirmPassword,
            errEmptyFields = errEmptyFields,
            errInvalidEmail = errInvalidEmail,
            errPasswordShort = errPasswordShort,
            errPasswordMismatch = errPasswordMismatch
        )
        nameError = result.nameError
        emailError = result.emailError
        passwordError = result.passwordError
        confirmPasswordError = result.confirmPasswordError
        generalError = result.generalError

        if (result.isValid) {
            authViewModel.register(trimmedName, trimmedEmail, password)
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
            // Memakai ulang header navy dengan pola lingkaran konsentris agar konsisten dengan LoginScreen.
            AuthHeroHeader(
                title = stringResource(R.string.register_title),
                subtitle = stringResource(R.string.register_subtitle)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                BikeLabeledTextField(
                    value = name,
                    onValueChange = { input ->
                        name = input
                        nameError = null
                        clearServerErrorIfNeeded()
                    },
                    label = stringResource(R.string.name),
                    placeholder = "Masukkan nama lengkap",
                    errorText = nameError,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = BikePlaceholderLight,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    enabled = !isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                BikeLabeledTextField(
                    value = email,
                    onValueChange = { input ->
                        email = sanitizeEmailInput(input)
                        emailError = null
                        // Perbaikan bug: sebelumnya keliru memanggil resetLoginState().
                        clearServerErrorIfNeeded()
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

                Spacer(modifier = Modifier.height(14.dp))

                BikeLabeledTextField(
                    value = password,
                    onValueChange = { input ->
                        password = input
                        passwordError = null
                        confirmPasswordError = null
                        clearServerErrorIfNeeded()
                    },
                    label = stringResource(R.string.password),
                    placeholder = "Masukkan kata sandi",
                    helperText = "Minimal 6 karakter.",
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
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                BikeLabeledTextField(
                    value = confirmPassword,
                    onValueChange = { input ->
                        confirmPassword = input
                        confirmPasswordError = null
                        clearServerErrorIfNeeded()
                    },
                    label = stringResource(R.string.confirm_password),
                    placeholder = "Masukkan ulang kata sandi",
                    errorText = confirmPasswordError,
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
                            visible = confirmPasswordVisible,
                            onToggle = { confirmPasswordVisible = !confirmPasswordVisible }
                        )
                    },
                    visualTransformation = if (confirmPasswordVisible) {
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
                        onDone = { submitRegister() }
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
                    text = stringResource(R.string.btn_register),
                    onClick = submitRegister,
                    isLoading = isLoading,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthFooterLinkRow(
                    promptText = stringResource(R.string.register_has_account),
                    actionText = stringResource(R.string.register_login_link),
                    enabled = !isLoading,
                    onActionClick = {
                        authViewModel.resetRegisterState()
                        onNavigateToLogin()
                    }
                )
            }
        }
    }
}

/**
 * Fungsi validasi murni untuk formulir pendaftaran pelanggan baru.
 * Mengikuti aturan SRS: seluruh kolom wajib diisi, format email valid, sandi minimal 6 karakter,
 * serta konfirmasi sandi harus cocok dengan sandi utama.
 */
private fun validateRegisterInput(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    errEmptyFields: String,
    errInvalidEmail: String,
    errPasswordShort: String,
    errPasswordMismatch: String
): RegisterValidationResult {
    return when {
        name.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> {
            RegisterValidationResult(generalError = errEmptyFields)
        }
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
            RegisterValidationResult(emailError = errInvalidEmail)
        }
        password.length < 6 -> {
            RegisterValidationResult(passwordError = errPasswordShort)
        }
        password != confirmPassword -> {
            RegisterValidationResult(confirmPasswordError = errPasswordMismatch)
        }
        else -> RegisterValidationResult()
    }
}