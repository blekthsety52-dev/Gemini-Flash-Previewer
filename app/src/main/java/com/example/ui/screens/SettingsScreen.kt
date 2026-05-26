package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.GeminiApiClient
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gemini_prefs", Context.MODE_PRIVATE) }
    
    var apiKeyInput by remember { mutableStateOf(prefs.getString("api_key_override", "") ?: "") }
    var showApiKey by remember { mutableStateOf(false) }
    
    // Status metrics
    val activeKey = GeminiApiClient.getActiveApiKey(context)
    val usingBuildKey = activeKey != null && prefs.getString("api_key_override", null).isNullOrEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header brief block
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CyberCard),
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "GEMINI PREVIEW CONFIGURATION",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Configure custom secrets locally and manage background sandboxes.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Credentials Section
        Column {
            Text(
                "🔑 SECURE INTEGRATION CREDENTIALS",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberCard),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "To bypass simulated offline responses and connect to Google cloud endpoints directly, bind your free Google AI Studio API Key:",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    // Text Field for API Key Input with hide toggling options
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        label = { Text("Google AI API Key", color = TextSecondary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = CyberBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = CyberGrey,
                            unfocusedContainerColor = CyberGrey
                        ),
                        trailingIcon = {
                            val visibilityIcon = if (showApiKey) Icons.Default.Info else Icons.Default.Lock
                            IconButton(onClick = { showApiKey = !showApiKey }) {
                                Icon(imageVector = visibilityIcon, contentDescription = "Toggle Visibility", tint = TextSecondary)
                            }
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White),
                            onClick = {
                                prefs.edit().putString("api_key_override", apiKeyInput.trim()).apply()
                                Toast.makeText(context, "API Key Saved Successfully!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Save Key override", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGrey, contentColor = TextPrimary),
                            onClick = {
                                apiKeyInput = ""
                                prefs.edit().remove("api_key_override").apply()
                                Toast.makeText(context, "Cleared Key overrides. Reverting to Sandbox simulator.", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Clear override", fontSize = 12.sp)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberGrey)
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                text = "🔒 LOCAL SECTOR SECURITY STATUS:",
                                color = TextMuted,
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val statusText = if (activeKey != null) {
                                if (usingBuildKey) "Connected via internal application BuildConfig (.env key)"
                                else "Connected via Secure Memory Keychain (SharedPrefs override)"
                            } else {
                                "Inactive. Reverting to local sandboxed simulation responses."
                            }
                            Text(
                                text = statusText,
                                color = if (activeKey != null) TerminalGreen else WarningYellow,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Project Information Brief
        Column {
            Text(
                "📈 PREVIEW ATTRIBUTES & SYSTEM SPECS",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CyberCard),
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Target Model Nodes" to "Gemini 3.5 Flash, 3.1 Pro (Preview), 2.5 Flash Native Audio",
                        "Sandbox API Rate" to "15 requests / minute throttled",
                        "Audit Coverage" to "PEP8 compliance, OWASP AST security, encryption leaks",
                        "Platform runtime" to "Android SDK, Jetpack Compose UI with modern Retrofit REST support"
                    ).forEach { spec ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(spec.first, color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text(spec.second, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Divider(color = CyberBorder.copy(alpha = 0.5f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Trigger to launch browser for acquiring fresh key
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .clickable {
                    val urlIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/app/apikey"))
                    context.startActivity(urlIntent)
                }
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "link", tint = NeonCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "ACQUIRE GOOGLE AI API KEY (FOR FREE)",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }
    }
}
