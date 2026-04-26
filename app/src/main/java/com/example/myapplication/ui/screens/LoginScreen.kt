package com.example.myapplication.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Patterns
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: MainViewModel, onLoginSuccess: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var verificationStatus by remember { mutableStateOf<String?>(null) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.verticalGradient(colors = listOf(TechBackground, TechSurface)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(24.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(TechSurface)
                .padding(32.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "UrbanEye Command", style = MaterialTheme.typography.headlineMedium, color = TechCyan, fontWeight = FontWeight.Bold)
            Text(text = "Verified Citizen Access", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = TechCyan) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = TechCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = TechCyan,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = aadhaar,
                onValueChange = { if (it.length <= 12 && it.all { char -> char.isDigit() }) aadhaar = it },
                label = { Text("Aadhaar Number (12-digit)") },
                leadingIcon = { Icon(Icons.Default.Fingerprint, contentDescription = null, tint = TechCyan) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("0000 0000 0000") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = TechCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = TechCyan,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isVerifying) {
                CircularProgressIndicator(color = TechCyan)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Authenticating with CIDAI...", color = TechCyan, fontSize = 12.sp)
            } else {
                Button(
                    onClick = {
                        if (aadhaar.length == 12 && Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            isVerifying = true
                            viewModel.mockAadhaarVerify(aadhaar) { success ->
                                isVerifying = false
                                if (success) {
                                    viewModel.login(email, aadhaar, "Tamil Nadu", "Chennai")
                                    onLoginSuccess()
                                } else {
                                    verificationStatus = "Invalid Aadhaar Format"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechBlue),
                    enabled = aadhaar.length == 12 && email.isNotEmpty()
                ) {
                    Text("Verify & Access", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            verificationStatus?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = TechError, fontSize = 12.sp)
            }
        }
    }
}
