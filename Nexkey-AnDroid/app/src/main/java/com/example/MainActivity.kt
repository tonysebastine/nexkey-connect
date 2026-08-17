package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth.BiometricAuthHelper
import com.example.ui.navigation.Screen
import com.example.ui.screens.AddPcScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.startUnlockServer { pcName, username, onAuthResult ->
            if (BiometricAuthHelper.isBiometricAvailable(this)) {
                BiometricAuthHelper.showBiometricPrompt(
                    this,
                    "Unlock $pcName",
                    "Authenticate to unlock user $username",
                    onSuccess = { onAuthResult(true) },
                    onError = { err ->
                        Toast.makeText(this, "Biometric error: $err", Toast.LENGTH_SHORT).show()
                        onAuthResult(false)
                    }
                )
            } else {
                onAuthResult(true)
            }
        }

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Screen.Home.route) {
                    composable(Screen.Home.route) {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToAddPc = { navController.navigate(Screen.AddPc.route) },
                            onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                        )
                    }
                    composable(Screen.AddPc.route) {
                        AddPcScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.stopUnlockServer()
    }
}
