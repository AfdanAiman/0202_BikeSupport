package com.example.bikesupport.ui.auth

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.bikesupport.R
import com.example.bikesupport.ui.common.NavyConcentricHero
import com.example.bikesupport.ui.theme.BikeBluePrimary
import com.example.bikesupport.ui.theme.BikeNavyIconBox
import com.example.bikesupport.util.Constants
import com.example.bikesupport.util.UiState

/**
 * Layar Splash BikeSupport (memenuhi REQ-AUTH-01).
 *
 * Cara kerja & alur MVVM:
 * 1. Mengamati `authViewModel.sessionState` menggunakan `collectAsState()`.
 * 2. Memicu pengecekan token tersimpan di DataStore sekali saat layar dibuka melalui `LaunchedEffect(Unit)`.
 * 3. Bereaksi terhadap perubahan `sessionState`:
 *    - Jika `data == null`, arahkan ke Login.
 *    - Jika `role == Admin`, arahkan ke grafik navigasi Admin.
 *    - Selain itu, arahkan ke grafik navigasi Customer.
 */
@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToAdminHome: () -> Unit,
    onNavigateToCustomerHome: () -> Unit
) {
    // Mengubah StateFlow dari ViewModel menjadi State Compose agar UI otomatis recomposition saat nilai berubah.
    val sessionState by authViewModel.sessionState.collectAsState()

    // Key `Unit` membuat blok ini hanya dijalankan satu kali ketika SplashScreen pertama masuk komposisi.
    LaunchedEffect(Unit) {
        authViewModel.checkSession()
    }

    // Dijalankan ulang setiap kali `sessionState` berubah, sehingga navigasi dilakukan aman sebagai side-effect.
    LaunchedEffect(sessionState) {
        val currentState = sessionState
        if (currentState is UiState.Success) {
            val user = currentState.data
            when {
                user == null -> onNavigateToLogin()
                user.role == Constants.ROLE_ADMIN -> onNavigateToAdminHome()
                else -> onNavigateToCustomerHome()
            }
        }
    }

    // Memakai NavyConcentricHero penuh layar dengan aksen lingkaran konsentris kanan-atas dan kiri-bawah.
    NavyConcentricHero(
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        ringCenterXFraction = 0.78f,
        ringCenterYFraction = 0.24f,
        showBottomLeftRings = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Kotak ikon sepeda biru membulat sesuai identitas brand di Figma.
            SplashBrandMark()

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC5D4E8),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Bagian status di bawah tagline berganti antara indikator memuat dan tombol coba lagi saat error.
            SplashSessionStatusSection(
                sessionState = sessionState,
                onRetry = { authViewModel.checkSession() }
            )
        }
    }
}

/**
 * Menampilkan kotak logo sepeda BikeSupport pada layar Splash.
 * Dipisahkan menjadi composable kecil agar tata letak utama tetap ringkas dan mudah dibaca.
 */
@Composable
private fun SplashBrandMark() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(BikeNavyIconBox),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.DirectionsBike,
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(38.dp),
            tint = Color.White
        )
    }
}

/**
 * Merender umpan balik status pengecekan sesi berdasarkan state `UiState`:
 * - Saat `UiState.Error`: menampilkan pesan gagal beserta tombol muat ulang.
 * - Selain itu (`Idle`, `Loading`, `Success` transisi): menampilkan spinner kecil dan teks "Memeriksa sesi...".
 */
@Composable
private fun SplashSessionStatusSection(
    sessionState: UiState<*>,
    onRetry: () -> Unit
) {
    when (sessionState) {
        is UiState.Error -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = sessionState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFCA5A5),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BikeBluePrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.btn_retry),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
        else -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFFC5D4E8),
                    trackColor = Color.White.copy(alpha = 0.16f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.splash_checking_session),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC5D4E8)
                )
            }
        }
    }
}