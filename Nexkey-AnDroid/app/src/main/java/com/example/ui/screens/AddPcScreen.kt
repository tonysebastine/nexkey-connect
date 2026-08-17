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
fun AddPcScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    var qrText by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf("") }
    var isPairing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pair New PC", color = TextPrimary, fontWeight = FontWeight.Bold) },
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Pair via QR Code Data",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                "Paste the JSON string from the desktop QR Code or manual pairing details below to establish connection.",
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = qrText,
                onValueChange = { qrText = it },
                label = { Text("Pairing QR Data (JSON)", color = TextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Teal500,
                    unfocusedBorderColor = Slate800,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    containerColor = Slate800
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                maxLines = 10
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isPairing) {
                CircularProgressIndicator(color = Teal500)
            } else {
                Button(
                    onClick = {
                        if (qrText.isNotEmpty()) {
                            isPairing = true
                            statusText = "Attempting to pair..."
                            viewModel.pairDevice(
                                qrText,
                                onSuccess = { pcName ->
                                    isPairing = false
                                    statusText = "Successfully paired with $pcName!"
                                    qrText = ""
                                },
                                onError = { error ->
                                    isPairing = false
                                    statusText = "Error: $error"
                                }
                            )
                        } else {
                            statusText = "Please enter QR data first"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Teal500),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Pair Device", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            if (statusText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    statusText,
                    color = if (statusText.startsWith("Success")) Color.Green else Color.Red,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
