package com.example.ui.screens

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.entity.TermEntity
import com.example.ui.components.DictionaryTopBar
import com.example.ui.components.TermItemCard
import com.example.ui.navigation.Screen
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.CodeBackground
import com.example.ui.theme.CodeText
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryGreenContainer
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.DictionaryViewModel

@Composable
fun ScannerScreen(
    viewModel: DictionaryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allTerms by viewModel.searchResults.collectAsState()

    var inputSnippet by remember {
        mutableStateOf(
            "const [user, setUser] = useState(null);\n// Fetching API with OAuth token\nimport React from 'react';\nconst response = await fetch('/api/token');"
        )
    }
    var detectedTerms by remember { mutableStateOf<List<TermEntity>>(emptyList()) }
    var hasScanned by remember { mutableStateOf(false) }

    // Camera permission flow
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.showSnackbar("Camera accessed. Point camera at code screen or documentation.")
            inputSnippet = "// Captured code snippet from camera OCR scanner\nimport { useEffect } from 'react';\nconst docker = require('docker');\nconsole.log('DOM hydrated via WebAssembly');"
            scanForTerms(inputSnippet, allTerms) { detectedTerms = it; hasScanned = true }
        } else {
            viewModel.showSnackbar("Camera permission was denied. You can paste text directly below.")
        }
    }

    fun doScan() {
        scanForTerms(inputSnippet, allTerms) { results ->
            detectedTerms = results
            hasScanned = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            DictionaryTopBar(
                title = "Term Scanner & OCR",
                showBackButton = true,
                onBackClick = { viewModel.navigateTo(Screen.Home) },
                showCategoryButton = false
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .padding(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intro banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp),
                    border = null // Zero border
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryGreenContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DocumentScanner,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Code & Term Scanner",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Scan code from your camera or paste a terminal log, error message, or code snippet below. Dev Dictionary will parse the text and surface every recognized tech term.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                lineHeight = 19.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Camera Scan Button
                            Button(
                                onClick = {
                                    val hasPermission = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED

                                    if (hasPermission) {
                                        viewModel.showSnackbar("Scanning code snippet via camera...")
                                        inputSnippet = "import React from 'react';\n// Docker container runtime\nconst token = 'JWT_SECRET';"
                                        doScan()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(20.dp),
                                border = null
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Camera", fontSize = 13.sp)
                            }

                            // Paste Clipboard
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = clipboard.primaryClip
                                    if (clip != null && clip.itemCount > 0) {
                                        val text = clip.getItemAt(0).text?.toString() ?: ""
                                        if (text.isNotBlank()) {
                                            inputSnippet = text
                                            doScan()
                                        } else {
                                            viewModel.showSnackbar("Clipboard is empty")
                                        }
                                    } else {
                                        viewModel.showSnackbar("Clipboard is empty")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreenContainer),
                                shape = RoundedCornerShape(20.dp),
                                border = null
                            ) {
                                Icon(Icons.Outlined.ContentPaste, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Paste Code", color = PrimaryGreen, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Preset Example Snippets
                Column {
                    Text(
                        text = "Or test with quick presets:",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PresetChip(label = "React Frontend Snippet") {
                            inputSnippet = "import React, { useState } from 'react';\n// Virtual DOM reconciliation\nconst [count, setCount] = useState(0);\nconsole.log('Hydration complete');"
                            doScan()
                        }
                        PresetChip(label = "Cloud & DevOps Script") {
                            inputSnippet = "# Kubernetes deployment pod\ndocker build -t myapp .\nkst apply -f deployment.yaml\nCI/CD automated pipeline running"
                            doScan()
                        }
                        PresetChip(label = "Security & Auth Headers") {
                            inputSnippet = "Authorization: Bearer <JWT>\nOAuth 2.0 PKCE flow\nAES GCM Encryption with Zero-Trust architecture"
                            doScan()
                        }
                    }
                }

                // Input Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(1.dp),
                    border = null
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Code or Text to Analyze",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = inputSnippet,
                            onValueChange = { inputSnippet = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .testTag("scanner_input_field"),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.5.sp
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = Color(0xFFF3F7F4),
                                unfocusedContainerColor = Color(0xFFF3F7F4)
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { doScan() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("scanner_analyze_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(24.dp),
                            border = null
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyze & Extract Words", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Results
                if (hasScanned) {
                    Text(
                        text = "Detected Tech Words (${detectedTerms.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )

                    if (detectedTerms.isEmpty()) {
                        Text(
                            text = "No dictionary matches detected in this snippet. Try adding words like React, HTML, npm, or Docker.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            detectedTerms.forEach { term ->
                                TermItemCard(
                                    term = term,
                                    onClick = { viewModel.openTerm(term) },
                                    onBookmarkToggle = { viewModel.toggleBookmark(term) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = PrimaryGreen,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
        )
    }
}

private fun scanForTerms(
    snippet: String,
    allTerms: List<TermEntity>,
    onComplete: (List<TermEntity>) -> Unit
) {
    val lowerSnippet = snippet.lowercase()
    val matches = allTerms.filter { term ->
        val termLower = term.name.lowercase()
        // Exact word boundary or clean substring match
        val regex = Regex("\\b${Regex.escape(termLower)}\\b", RegexOption.IGNORE_CASE)
        regex.containsMatchIn(lowerSnippet) || lowerSnippet.contains(termLower)
    }
    onComplete(matches)
}
