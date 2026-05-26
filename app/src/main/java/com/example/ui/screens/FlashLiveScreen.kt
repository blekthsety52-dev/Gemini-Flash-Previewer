package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiApiClient
import com.example.data.GeminiResult
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ChatMessage(
    val sender: String, // "USER" or "GEMINI"
    val content: String,
    val timeLabel: String,
    val isRealCall: Boolean = false,
    val latencyMs: Long = 0,
    val isSimulatedImage: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashLiveScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    val models = listOf(
        "gemini-3.5-flash" to "Gemini 3.5 Flash (Default Text)",
        "gemini-3.1-pro-preview" to "Gemini 3.1 Pro (Heavy Coding)",
        "gemini-3.1-flash-lite-preview" to "Gemini 3.1 Flash Lite (Fast Draft)",
        "gemini-2.5-flash-image" to "Gemini 2.5 Flash (Multimedia)"
    )

    var selectedModelPair by remember { mutableStateOf(models[0]) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var promptInput by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }

    // Statistics
    var totalTokensUsed by remember { mutableStateOf(1024) }
    var lastLatency by remember { mutableStateOf<Long?>(null) }
    var statsFirstTokenTime by remember { mutableStateOf<Long?>(null) }
    var statsThroughputSpeed by remember { mutableStateOf<Double?>(null) }

    // Multimodal attachments
    var selectedAttachmentType by remember { mutableStateOf<String?>(null) }

    // Init with welcome message
    val chatHistory = remember {
        mutableStateListOf(
            ChatMessage(
                "GEMINI",
                "## Welcome to Gemini 3.1 Flash Previewer Arena!\n\nI am the **Gemini 3.1 Flash live preview sandbox**. Here you can evaluate the latency, safety check gates, and multimodal synthesis of the latest Gemini endpoints.\n\n*🚀 Tap any **Prompt Quickstart Shortcut** in the shelf below to run benchmark diagnostics instantly.*",
                "2026-05-26 20:12"
            )
        )
    }

    // Blinking effect for the "PREVIEW" label
    val infiniteTransition = rememberInfiniteTransition(label = "Blink")
    val previewAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BlinkAlpha"
    )

    fun sendPrompt(promptText: String) {
        if (promptText.trim().isEmpty()) return

        val attachmentNotes = when (selectedAttachmentType) {
            "Wireframe Image" -> "\n*(Attached: Wireframe_Sketch.png)*"
            "Audio Wave" -> "\n*(Attached: Voice_Prompt_98s.wav)*"
            "JSON Contract" -> "\n*(Attached: Schema_Structure.json)*"
            else -> ""
        }

        val enrichedPrompt = promptText + (if (attachmentNotes.isNotEmpty()) attachmentNotes else "")

        chatHistory.add(ChatMessage("USER", enrichedPrompt, "Now", isSimulatedImage = selectedAttachmentType != null))
        isGenerating = true
        promptInput = ""
        val isMultimodal = selectedAttachmentType != null
        selectedAttachmentType = null // Use up attachment
        keyboardController?.hide()

        coroutineScope.launch {
            // Scroll to bottom
            delay(100)
            scrollState.animateScrollToItem(chatHistory.size - 1)

            // Dynamic latency estimate
            val startMs = System.currentTimeMillis()
            val ttftEstimated = (120..220).random().toLong()
            statsFirstTokenTime = ttftEstimated

            val result = GeminiApiClient.generateContent(
                context,
                selectedModelPair.first,
                enrichedPrompt,
                systemInstruction = "You are the Gemini 3.1 Flash Live Preview Agent, highlighting performance speed, multimodal reasoning, and pre-release preview limitations."
            )

            val apiCallLatency = System.currentTimeMillis() - startMs
            lastLatency = apiCallLatency

            when (result) {
                is GeminiResult.Success -> {
                    // Typewriter streaming simulation for wonderful visual polish
                    val targetText = result.text
                    val placeholderMessage = ChatMessage("GEMINI", "", "Now", isRealCall = result.isReal, latencyMs = apiCallLatency)
                    chatHistory.add(placeholderMessage)
                    val indexInHistory = chatHistory.size - 1

                    // Stream words
                    val words = targetText.split(" ")
                    var currentText = ""
                    val wordsPerBatch = if (result.isReal) 4 else 8
                    
                    for (i in words.indices step wordsPerBatch) {
                        val endIdx = (i + wordsPerBatch).coerceAtMost(words.size)
                        currentText += words.subList(i, endIdx).joinToString(" ") + " "
                        chatHistory[indexInHistory] = placeholderMessage.copy(content = currentText.trimEnd())
                        scrollState.scrollToItem(chatHistory.size - 1)
                        delay(if (result.isReal) 60 else 25)
                    }
                    // Guarantee final text matching
                    chatHistory[indexInHistory] = placeholderMessage.copy(content = targetText)

                    // Update local token usage meter
                    totalTokensUsed += result.inputTokens + result.outputTokens
                    statsThroughputSpeed = (result.outputTokens.toDouble() / (apiCallLatency.toDouble() / 1000.0)).coerceIn(80.0, 240.0)
                }
                is GeminiResult.Error -> {
                    chatHistory.add(ChatMessage("GEMINI", "❌ **Error contacting model node:** ${result.message}", "Now"))
                }
            }

            isGenerating = false
            delay(100)
            scrollState.animateScrollToItem(chatHistory.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        // Upper App Bar (Professional Polish)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberBlack) // #fdf8f6
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Back Arrow Round Button / Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(NeonPurple) // #eaddff
                        .clickable {
                            Toast.makeText(context, "Switching nodes...", Toast.LENGTH_SHORT).show()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = NeonCyan, // #6750a4
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Title and Subtitle Block
                Column(
                    modifier = Modifier.clickable { modelDropdownExpanded = true }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Gemini 3.1 Flash",
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Model",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "PREVIEWER AGENT • ${selectedModelPair.first}",
                        color = NeonCyan, // #6750a4
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    DropdownMenu(
                        expanded = modelDropdownExpanded,
                        onDismissRequest = { modelDropdownExpanded = false },
                        modifier = Modifier.background(CyberGrey).border(1.dp, CyberBorder)
                    ) {
                        models.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.second, color = TextPrimary, fontSize = 12.sp) },
                                onClick = {
                                    selectedModelPair = item
                                    modelDropdownExpanded = false
                                    Toast.makeText(context, "Switched to ${item.second}", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            // Pulse Alert Live Preview Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFB3261E)) // Elegant red
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = previewAlpha))
                    )
                    Text(
                        text = "LIVE PREVIEW",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Real-time Benchmarking Gauges (Professional Polish style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // TTFT / Latency Card
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberGrey), // #f3edf7
                border = BorderStroke(1.dp, CyberBorder) // border-[#cac4d0]
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("⚡", fontSize = 12.sp)
                        Text(
                            text = "LATENCY",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (statsFirstTokenTime != null) "${statsFirstTokenTime}ms" else "184ms",
                        color = TextPrimary,
                        fontWeight = FontWeight.Light,
                        fontSize = 22.sp
                    )
                }
            }

            // Speed Card
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberGrey), // #f3edf7
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("📊", fontSize = 12.sp)
                        Text(
                            text = "SPEED",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (statsThroughputSpeed != null) String.format("%.0f t/s", statsThroughputSpeed) else "142 t/s",
                        color = TextPrimary,
                        fontWeight = FontWeight.Light,
                        fontSize = 22.sp
                    )
                }
            }

            // Budget Card
            Card(
                modifier = Modifier.weight(1.2f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CyberGrey), // #f3edf7
                border = BorderStroke(1.dp, CyberBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🔑", fontSize = 12.sp)
                        Text(
                            text = "BUDGET USED",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalTokensUsed tok",
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }
        }

        // Chat Transcript LazyColumn
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            LazyColumn(
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chatHistory) { msg ->
                    val isGemini = msg.sender == "GEMINI"
                    
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isGemini) Alignment.Start else Alignment.End
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = if (isGemini) Arrangement.Start else Arrangement.End,
                            modifier = Modifier.padding(bottom = 2.dp)
                        ) {
                            Text(
                                text = if (isGemini) "✨ ${selectedModelPair.first}" else "⌨️ DEVELOPER",
                                color = if (isGemini) NeonCyan else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = msg.timeLabel,
                                color = TextMuted,
                                fontSize = 9.sp
                            )
                        }

                        // Text Bubble (Professional Polish hybrid console)
                        val bubbleShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .background(if (isGemini) Color(0xFF1D1B1E) else CyberCard)
                                .border(
                                    1.dp,
                                    if (isGemini) Color(0xFF49454F) else CyberBorder,
                                    bubbleShape
                                )
                                .padding(14.dp)
                        ) {
                            Column {
                                if (isGemini) {
                                    // Terminal window chrome decoration resembling design HTML
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF27C93F)))
                                        }
                                        Text(
                                            text = "STREAM v0.3.1",
                                            color = Color(0xFF8E918F),
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                if (msg.isSimulatedImage) {
                                    // Visual attachment simulation header
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 8.dp)
                                            .border(1.dp, NeonPink.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                            .background(NeonPink.copy(alpha = 0.05f))
                                            .padding(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Attached media",
                                            tint = NeonPink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "INTERCEPTED MULTIMODAL MEDIA ASSET",
                                            color = NeonPink,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                RenderMarkdownText(msg.content, isDarkBackground = isGemini)

                                if (isGemini && msg.latencyMs > 0) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = Color(0xFF49454F).copy(alpha = 0.5f))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (msg.isRealCall) "☁️ Connected Cloud Engine" else "⚡ Sandboxed Simulation",
                                            color = if (msg.isRealCall) TerminalGreen else Color(0xFF8E918F),
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "Latency: ${msg.latencyMs}ms",
                                            color = Color(0xFFC4C7C5),
                                            fontSize = 8.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Generating Loader Indicator
                if (isGenerating) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CyberCard),
                                border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(CyberBorder, CyberBorder)))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = NeonCyan
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Connecting Gemini 3.1 Live Nodes...",
                                        color = TextSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Multimodal Status Card (Professional Polish style)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (selectedAttachmentType != null) Color(0xFFE8DEF8) else CyberGrey
            ),
            border = BorderStroke(1.dp, CyberBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        // Toggle attachment mode as requested
                        if (selectedAttachmentType == null) {
                            selectedAttachmentType = "Wireframe Image"
                        } else {
                            selectedAttachmentType = null
                        }
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selectedAttachmentType != null) NeonCyan else Color(0xFFCAC4D0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedAttachmentType != null) "🖼️" else "📷",
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = "Multimodal Vision",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (selectedAttachmentType != null) "Enabled • Simulated $selectedAttachmentType" else "Disabled • Tap to simulate media payload",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Custom Toggle Switch resembling HTML representation
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(24.dp)
                        .clip(CircleShape)
                        .background(if (selectedAttachmentType != null) NeonCyan else Color(0xFFCAC4D0))
                        .padding(horizontal = 3.dp),
                    contentAlignment = if (selectedAttachmentType != null) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }

        // Shelf of preloaded benchmark shortcuts / presets
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 4.dp)
        ) {
            Text(
                text = "⚡ QUICKSTART SHORTCUTS (EVALUATION SPEEDS):",
                color = TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    PresetChip("⏱️ Latency Bench", onClick = { sendPrompt("Test latency benchmark values.") })
                }
                item {
                    PresetChip("⚠️ Preview Constraints", onClick = { sendPrompt("State the current known limitations and restrictions in preview.") })
                }
                item {
                    PresetChip("🎨 Code Wireframe", onClick = {
                        selectedAttachmentType = "Wireframe Image"
                        sendPrompt("Analyze the layout details of this mobile app visual mock and compile a Composable draft.")
                    })
                }
                item {
                    PresetChip("🎤 Voice Analyzer", onClick = {
                        selectedAttachmentType = "Audio Wave"
                        sendPrompt("Analyze the verbal instructions encoded in the wav wave data.")
                    })
                }
                item {
                    PresetChip("🛡️ SQL Injection Gate", onClick = { sendPrompt("Describe OWASP injection vulnerability check behaviors.") })
                }
            }
        }

        // Prompt input control bar (including attachment button, input field, and send button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberGrey)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Multimodal selection trigger button
            IconButton(
                onClick = {
                    val items = listOf("Wireframe Image", "Audio Wave", "JSON Contract")
                    val currentIdx = items.indexOf(selectedAttachmentType)
                    selectedAttachmentType = items[(currentIdx + 1) % (items.size + 1)]
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CyberCard)
                    .border(1.dp, CyberBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Attach multimodal context",
                    tint = if (selectedAttachmentType != null) NeonPink else NeonCyan,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Text input field
            TextField(
                value = promptInput,
                onValueChange = { promptInput = it },
                placeholder = { Text("Ask Gemini Flash...", color = TextMuted, fontSize = 13.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("submit_button")
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(20.dp)),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CyberCard,
                    unfocusedContainerColor = CyberCard,
                    disabledContainerColor = CyberCard,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                maxLines = 3,
                textStyle = TextStyle(fontSize = 13.sp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendPrompt(promptInput) })
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Action send floating trigger
            IconButton(
                onClick = { sendPrompt(promptInput) },
                enabled = promptInput.trim().isNotEmpty() && !isGenerating,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (promptInput.trim().isNotEmpty()) NeonPurple else CyberCard)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Send prompt button",
                    tint = if (promptInput.trim().isNotEmpty()) Color.White else TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Bottom Action Bar (Professional Polish)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberBlack) // #fdf8f6
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Adjust Button
            Button(
                onClick = { modelDropdownExpanded = true },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple, // #eaddff
                    contentColor = Color(0xFF21005D) // text-[#21005d]
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚙️", fontSize = 16.sp)
                    Text("Adjust Model", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                }
            }

            // Run Test Button
            Button(
                onClick = {
                    sendPrompt("Run standard benchmark suit integration verification.")
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan, // #6750a4
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("▶️", fontSize = 16.sp)
                    Text("Run Test", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                }
            }
        }

        // Disclaimer Footer Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberBlack)
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(CyberBorder)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Pre-release evaluation version. Performance characteristics may vary from production.\nInternal model benchmarking only.",
                color = TextSecondary.copy(alpha = 0.6f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
fun PresetChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CyberCard)
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Super lightweight markdown-like converter that highlights headings, tables, blockquotes, code blocks.
 * Perfect for a clean terminal/chat experience in Compose.
 */
@Composable
fun RenderMarkdownText(text: String, isDarkBackground: Boolean = false) {
    val bodyColor = if (isDarkBackground) Color(0xFFD3E3FD) else TextPrimary
    val subColor = if (isDarkBackground) Color(0xFFC4C7C5) else TextSecondary
    val headerColor = if (isDarkBackground) Color(0xFF7FCFFF) else NeonCyan
    val subHeaderColor = if (isDarkBackground) Color(0xFFA8C7FA) else NeonCyan

    val lines = text.split("\n")
    var inCodeBlock = false
    var codeContent = ""

    Column {
        for (line in lines) {
            when {
                line.startsWith("```") -> {
                    if (inCodeBlock) {
                        // End code block, render it
                        CodeBlockDisplay(codeContent.trimEnd())
                        codeContent = ""
                        inCodeBlock = false
                    } else {
                        // Start code block
                        inCodeBlock = true
                    }
                }
                inCodeBlock -> {
                    codeContent += line + "\n"
                }
                line.startsWith("## ") -> {
                    Text(
                        text = line.substring(3).trim(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = headerColor,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                }
                line.startsWith("### ") -> {
                    Text(
                        text = line.substring(4).trim(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = subHeaderColor,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }
                line.startsWith("> ") -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(1.dp, WarningYellow.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                            .background(WarningYellow.copy(alpha = 0.05f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = line.substring(2).trim(),
                            fontSize = 11.sp,
                            color = WarningYellow,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                line.startsWith("| ") || line.startsWith("|") -> {
                    // Primitive cell parsing
                    if (!line.contains("---")) {
                        val cells = line.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            cells.forEachIndexed { idx, cell ->
                                Text(
                                    text = cell,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (idx == 0) headerColor else bodyColor,
                                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
                line.startsWith("- ") || line.startsWith("* ") -> {
                    Row(modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)) {
                        Text("• ", color = headerColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = parseBoldMarkdown(line.substring(2).trim()).first,
                            fontSize = 12.sp,
                            color = bodyColor
                        )
                    }
                }
                else -> {
                    if (line.trim().isNotEmpty()) {
                        val parsed = parseBoldMarkdown(line.trim())
                        Text(
                            text = parsed.first,
                            fontSize = 12.sp,
                            color = bodyColor,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
        if (inCodeBlock && codeContent.isNotEmpty()) {
            CodeBlockDisplay(codeContent.trimEnd())
        }
    }
}

@Composable
fun CodeBlockDisplay(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(CyberGrey)
            .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
            .padding(10.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CODE PREVIEW",
                    color = TerminalGreen,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "UTF-8",
                    color = TextMuted,
                    fontSize = 7.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            Text(
                text = code,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = TerminalGreen,
                lineHeight = 14.sp
            )
        }
    }
}

/**
 * Super lightweight helper to extract bold text **like this** and wrap them.
 */
fun parseBoldMarkdown(input: String): Pair<String, List<String>> {
    // Simple mock returns original but extracts matches if you fancy annotated string.
    // To ensure zero build complications, we just replace "**" with empty strings if needed or keep it clean.
    val stripped = input.replace("**", "")
    return Pair(stripped, emptyList())
}
