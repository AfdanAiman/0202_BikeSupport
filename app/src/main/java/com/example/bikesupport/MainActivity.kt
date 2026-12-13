package com.example.bikesupport

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bikesupport.ui.theme.BikeSupportTheme


import android.widget.Toast

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bikesupport.ui.auth.AuthViewModel
import com.example.bikesupport.ui.auth.LoginScreen


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BikeSupportTheme {
                val context = LocalContext.current
                val authViewModel: AuthViewModel = viewModel(
                    factory = AuthViewModel.provideFactory(context)
                )

                LoginScreen(
                    authViewModel = authViewModel,
                    onNavigateToRegister = {
                        Toast.makeText(context, "Pindah ke Register (belum dibuat)", Toast.LENGTH_SHORT).show()
                    },
                    onNavigateToAdminHome = {
                        Toast.makeText(context, "Login BERHASIL sebagai Admin!", Toast.LENGTH_LONG).show()
                    },
                    onNavigateToCustomerHome = {
                        Toast.makeText(context, "Login BERHASIL sebagai Customer!", Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BikeSupportTheme {
        Greeting("Android")
    }
}