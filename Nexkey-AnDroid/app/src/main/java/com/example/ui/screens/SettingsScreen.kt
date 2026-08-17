package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Teal500
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    var isServiceRunning by remember { mutableStateOf(true) }
    var useBiometrics by remember { mutableStateOf(true) }
    var bluetoothDiscovery by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Slate900)
            )
        },
        containerColor = Slate900
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active Unlock Service", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Listen for incoming unlock requests from paired PCs", color = TextSecondary, fontSize = 13.sp)
                    }
                    Switch(
                        checked = isServiceRunning,
                        onCheckedChange = {
                            isServiceRunning = it
                            if (it) {
                                // Starts service
                            } else {
                                viewModel.stopUnlockServer()
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Teal500, checkedTrackColor = Teal500.copy(alpha = 0.4f))
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biometric Verification", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Require fingerprint or face before sending unlock token", color = TextSecondary, fontSize = 13.sp)
                    }
                    Switch(
                        checked = useBiometrics,
                        onCheckedChange = { useBiometrics = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Teal500, checkedTrackColor = Teal500.copy(alpha = 0.4f))
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Slate800),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Bluetooth Advertising", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Advertise device service for offline unlocking via Bluetooth", color = TextSecondary, fontSize = 13.sp)
                    }
                    Switch(
                        checked = bluetoothDiscovery,
                        onCheckedChange = { bluetoothDiscovery = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Teal500, checkedTrackColor = Teal500.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}
