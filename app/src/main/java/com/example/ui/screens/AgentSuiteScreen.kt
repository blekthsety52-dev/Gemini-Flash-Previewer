package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AgentModels
import com.example.data.CodeValidatorSample
import com.example.data.DevelopmentPhase
import com.example.data.TerminalHistoryEntry
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AgentSuiteScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val phasesList = AgentModels.phases
    var selectedPhase by remember { mutableStateOf(phasesList[0]) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        // Phase selection header belt
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberGrey)
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = "⚡ 9-PHASE DEVELOPMENT LIFECYCLE AUDITOR",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(phasesList) { phase ->
                    val isSelected = phase.number == selectedPhase.number
                    val outlineColor = if (isSelected) NeonCyan else CyberBorder
                    val cardBg = if (isSelected) CyberCard else CyberGrey

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(cardBg)
                            .border(1.dp, outlineColor, RoundedCornerShape(8.dp))
                            .clickable { selectedPhase = phase }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Column {
                            Text(
                                text = "PHASE ${phase.number}",
                                color = if (isSelected) NeonCyan else TextMuted,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = phase.title.take(15) + if (phase.title.length > 15) ".." else "",
                                color = if (isSelected) TextPrimary else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Divider(color = CyberBorder)

        // Selected Phase Details & Interactive Demonstration
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Phase Banner Description
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CyberCard),
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(NeonPurple.copy(alpha = 0.15f))
                                    .border(1.dp, NeonPurple, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    selectedPhase.number.toString(),
                                    color = NeonPurple,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "DEVELOPMENT PHASE MODULE",
                                    color = TextMuted,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    selectedPhase.title,
                                    color = NeonCyan,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = selectedPhase.description,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Core Tech: ${selectedPhase.detailsText}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "⚡ LIVE ACTIVE SANDBOX PLAYGROUND",
                            color = NeonPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(TerminalGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CONNECTED", color = TerminalGreen, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Render playzone matching selected phase index
                    RenderActivePlayground(selectedPhase.number)
                }
            }
        }
    }
}

@Composable
fun RenderActivePlayground(phaseNum: Int) {
    when (phaseNum) {
        1 -> Phase1Architecture()
        2 -> Phase2RateLimiter()
        3 -> Phase3Validator()
        4 -> Phase4Packager()
        5 -> Phase5TerminalWeb()
        6 -> Phase6SecurityShield()
        7 -> Phase7Encryption()
        8 -> Phase8QAEngine()
        9 -> Phase9Documentation()
        else -> Text("Default Playground", color = Color.White)
    }
}

// -------------------------------------------------------------
// Interactive sub-playgrounds for all 9 Phases

@Composable
fun Phase1Architecture() {
    var selectedNode by remember { mutableStateOf<String?>("NLP MODULE") }
    val nodeClasses = when (selectedNode) {
        "NLP MODULE" -> "Classes: ContextManager, IntentParser, TokenOrchestrator\nState: Session context consolidators."
        "GEMINI CLIENT" -> "Classes: GeminiClient, Throttler, QuotaTracker\nLimits: 15 Requests/minute throttled via Token Bucket index."
        "VALIDATOR BOARD" -> "Classes: ValidationOrchestrator, SecurityGatekeeper\nIntegrates: Bandit, Pylint, ESLint, Clippy soft-fails."
        else -> "Classes: RichTerminalConsole, local FastAPI server WS\nBinds: Monaco Code View panels with WebSocket streaming feeds."
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Modular Decoupled Subsystem Diagram", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
            
            // Flow layout of nodes
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                listOf("NLP MODULE", "GEMINI CLIENT", "VALIDATOR BOARD", "CLI & WEB DUAL UI").forEach { node ->
                    val isSelected = selectedNode == node
                    val outline = if (isSelected) NeonCyan else CyberBorder
                    val fill = if (isSelected) NeonCyan.copy(alpha = 0.08f) else CyberGrey

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(fill)
                            .border(1.dp, outline, RoundedCornerShape(8.dp))
                            .clickable { selectedNode = node }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(node, color = if (isSelected) NeonCyan else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                            if (isSelected) {
                                Text("SYSTEM NODE ACTIVE", color = TerminalGreen, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (node != "CLI & WEB DUAL UI") {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "down", tint = TextMuted, modifier = Modifier.size(16.dp).rotate(270f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = CyberBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Text("Selected Subsystem Details:", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nodeClasses,
                color = TerminalGreen,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun Phase2RateLimiter() {
    var callCount by remember { mutableStateOf(0) }
    var throttledSecondsLeft by remember { mutableStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(throttledSecondsLeft) {
        if (throttledSecondsLeft > 0) {
            delay(1000)
            throttledSecondsLeft -= 1
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Token Bucket Rate Test Simulator", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Constraint: 15 RPM. Overflow kicks off wait-throttlers.", color = TextSecondary, fontSize = 11.sp)
            
            Spacer(modifier = Modifier.height(16.dp))

            // Speed gauge representations
            LinearProgressIndicator(
                progress = callCount.toFloat() / 15f,
                color = if (callCount >= 15) ErrorRed else if (callCount >= 11) WarningYellow else NeonCyan,
                trackColor = CyberGrey,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Capacity bucket: $callCount / 15 slots used", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                Text("Rate Limit: 15 req/min", fontSize = 10.sp, color = TextMuted, fontFamily = FontFamily.Monospace)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (throttledSecondsLeft > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(ErrorRed.copy(alpha = 0.15f))
                        .border(1.dp, ErrorRed, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text("⛔ RATE LIMIT HIT (429 DATA BLOCKED)", color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("Triggering Exponential Backoff algorithms. Remaining retry lock delay: ${throttledSecondsLeft}s.", color = TextPrimary, fontSize = 11.sp)
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack),
                        onClick = {
                            if (callCount < 15) {
                                callCount += 1
                            } else {
                                throttledSecondsLeft = 6
                                callCount = 0
                            }
                        }
                    ) {
                        Text("Spam Request +1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberGrey, contentColor = TextPrimary),
                        onClick = {
                            callCount = 0
                            throttledSecondsLeft = 0
                        }
                    ) {
                        Text("Reset Queue", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun Phase3Validator() {
    val samples = AgentModels.validationSamples
    var selectedSample by remember { mutableStateOf(samples[0]) }
    var isValidating by remember { mutableStateOf(false) }
    var validationChecked by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("AST Code syntax validation playground", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            
            // Language selector row
            Row(modifier = Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                samples.forEach { item ->
                    val isSelected = selectedSample.language == item.language
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) NeonPurple else CyberGrey)
                            .clickable {
                                selectedSample = item
                                validationChecked = false
                                isValidating = false
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(item.language, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // Code Preview Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberGrey)
                    .border(1.dp, CyberBorder)
                    .padding(8.dp)
            ) {
                Text(
                    text = selectedSample.defaultCode,
                    fontFamily = FontFamily.Monospace,
                    color = TerminalGreen,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isValidating && !validationChecked) {
                Button(
                    onClick = {
                        isValidating = true
                        coroutineScope.launch {
                            delay(1200) // validation scan time
                            isValidating = false
                            validationChecked = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack)
                ) {
                    Text("Trigger Compiler Verification & Security scan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else if (isValidating) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NeonCyan)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Executing pylint & secret scanning rules...", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            } else {
                // Showing validation issues
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lint diagnostic reports:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Re-Audit",
                            color = NeonPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { validationChecked = false }
                        )
                    }

                    selectedSample.defaultIssues.forEach { issue ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberGrey)
                                .border(
                                    1.dp,
                                    if (issue.severity == "CRITICAL") ErrorRed else WarningYellow,
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (issue.severity == "CRITICAL") Icons.Default.Info else Icons.Default.Warning,
                                contentDescription = "alert",
                                tint = if (issue.severity == "CRITICAL") ErrorRed else WarningYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    "Line ${issue.line}: ${issue.message}",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                                Text(
                                    "💡 SUGGESTION: ${issue.suggestion}",
                                    color = TerminalGreen,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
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
fun Phase4Packager() {
    var packagingLog by remember { mutableStateOf<String?>(null) }
    var isCompiling by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Cross-Platform Application Packager Console", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Uses PyInstaller to bundle models, assets, and dependencies.", color = TextSecondary, fontSize = 11.sp)
            
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberGrey)
                    .border(1.dp, CyberBorder)
                    .padding(8.dp)
            ) {
                Text(
                    text = packagingLog ?: "Terminal status: READY FOR COMPILATION\nAvailable build scripts: setup.sh, Dockerfile, setup.bat",
                    fontFamily = FontFamily.Monospace,
                    color = TerminalGreen,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isCompiling) {
                Button(
                    onClick = {
                        isCompiling = true
                        coroutineScope.launch {
                            packagingLog = "=> Resolving PyInstaller dependencies...\n=> Bundling model google-generativeai...\n"
                            delay(600)
                            packagingLog = "=> Resolving PyInstaller dependencies...\n=> Bundling model google-generativeai...\n=> Found validators: Pylint, ESLint.\n=> Synthesizing Windows .EXE and Unix ELF files..."
                            delay(800)
                            packagingLog = "=> Bundling model google-generativeai...\n=> Found validators: Pylint, ESLint.\n=> Compile success!\nArtifact generated: dist/gemini-agent-macos.zip (48M)\nsetup.sh config compiler script verified OK!"
                            isCompiling = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = Color.White)
                ) {
                    Text("Trigger Portable Binary Compilation", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NeonPurple)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("PyInstaller bundling active...", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun Phase5TerminalWeb() {
    val termList = remember {
        mutableStateListOf(
            TerminalHistoryEntry("gemini-agent cli status", "Active Session: CODING_01\nThrottler state: 0 / 15 queue\nValidator: AST Python verified.", isSystem = true),
            TerminalHistoryEntry("gemini-agent cli help", "Commands:\n  cli status         Print active linter and token counts\n  cli validate [file] Check AST & security flaws\n  cli help           Show this dialog list", isSystem = true)
        )
    }
    var typedCommand by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Interactive Cobra CLI Terminal Emulator", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CyberGrey)
                    .border(1.dp, CyberBorder)
                    .padding(8.dp)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(termList) { cmd ->
                        Column(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("$ ${cmd.command}", color = NeonCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            Text(cmd.output, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGrey, contentColor = NeonCyan),
                    onClick = {
                        termList.add(TerminalHistoryEntry("cli status", "Active Session: LOCAL_SANDBOX_DEV\nSecure Database Status: Key decrypted via Keyring\nRate counts: 0 / 15 slots utilized."))
                    }
                ) {
                    Text("cli status", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                Button(
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGrey, contentColor = NeonCyan),
                    onClick = {
                        termList.add(TerminalHistoryEntry("cli help", "Available routines:\n  status  - Print bucket metrics\n  secrets - Validate secure credentials\n  clear   - Purge log cache"))
                    }
                ) {
                    Text("cli help", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
fun Phase6SecurityShield() {
    var targetCodeInput by remember { mutableStateOf(
        "def query_db(id):\n    # SQL concat vulnerability & plain credentials leak\n    db_password = \"S3cr3t_P@ssw0rd\"\n    return \"SELECT * FROM users WHERE ID = '\" + id + \"'\""
    ) }
    var scanCompleted by remember { mutableStateOf(false) }
    var isAuditing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("OWASP Security Shield scanner", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Searches for injection paths, credentials leaks, and AST errors.", color = TextSecondary, fontSize = 11.sp)
            
            Spacer(modifier = Modifier.height(12.dp))

            if (scanCompleted) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(ErrorRed.copy(alpha = 0.15f))
                        .border(1.dp, ErrorRed, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "error", tint = ErrorRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("🛑 CRITICAL VULNERABILITY TRAPPED", color = ErrorRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Line 3: Hardcoded database password 'S3cr3t_P@ssw0rd' exposed in plain text in files (A02:2021-Cryptographic Failures).", color = TextPrimary, fontSize = 11.sp)
                        Text("• Line 4: Unsafe string parameterization allowing SQL injection payloads (A03:2021-Injection).", color = TextPrimary, fontSize = 11.sp)
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = ErrorRed.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text("💡 COMPILER ACTION: Save & Clipboard Copy buttons have been locked for safety. Resolve credentials leak before exporting code.", color = WarningYellow, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { scanCompleted = false },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberGrey, contentColor = TextPrimary)
                ) {
                    Text("Clear Scan", fontSize = 12.sp)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberGrey)
                        .border(1.dp, CyberBorder)
                        .padding(8.dp)
                ) {
                    Text(
                        text = targetCodeInput,
                        fontFamily = FontFamily.Monospace,
                        color = TerminalGreen,
                        fontSize = 11.sp,
                        lineHeight = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isAuditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = ErrorRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scanning credentials syntax...", color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                } else {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = Color.White),
                        onClick = {
                            isAuditing = true
                            coroutineScope.launch {
                                delay(1000)
                                isAuditing = false
                                scanCompleted = true
                            }
                        }
                    ) {
                        Text("Scan for OWASP vulnerabilities", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun Phase7Encryption() {
    val records = AgentModels.encryptedSessions
    var isUnlocked by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AES-256 local encrypted session store", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Icon(
                    imageVector = if (isUnlocked) Icons.Default.Info else Icons.Default.Lock,
                    contentDescription = "lock",
                    tint = if (isUnlocked) TerminalGreen else NeonPink,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text("Local developer chat histories are encrypted using cryptography.fernet key strings.", color = TextSecondary, fontSize = 11.sp)
            
            Spacer(modifier = Modifier.height(12.dp))

            records.forEach { record ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberGrey)
                        .border(1.dp, CyberBorder)
                        .padding(10.dp)
                ) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(record.title, color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(record.dateString, color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        if (isUnlocked) {
                            Text("Raw Session Statement:", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            Text(record.rawContent, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        } else {
                            Text("Encrypted Ciphertext (AES-256):", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            Text(record.encryptedHex, color = TextMuted, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { isUnlocked = !isUnlocked },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnlocked) TerminalGreen else NeonPink,
                    contentColor = CyberBlack
                )
            ) {
                val actionLabel = if (isUnlocked) "🔐 Lock Storage logs" else "🔑 Decrypt database with Keychain keys"
                Text(actionLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun Phase8QAEngine() {
    val cases = AgentModels.e2eTestCases
    var isRunning by remember { mutableStateOf(false) }
    var currentCaseIdx by remember { mutableStateOf<Int?>(null) }
    var testsDone by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("E2E QA Verification & Roborazzi Suite", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Simulating unit checks and visual regression frameworks.", color = TextSecondary, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(12.dp))

            if (isRunning) {
                currentCaseIdx?.let { idx ->
                    val cur = cases[idx]
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberGrey)
                            .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("RUNNING CHECK ${idx + 1}/ ${cases.size}", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(cur.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(cur.logs, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 13.sp)
                        }
                    }
                }
            } else if (testsDone) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(TerminalGreen.copy(alpha = 0.15f))
                        .border(1.dp, TerminalGreen, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = "check", tint = TerminalGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("✅ ALL 142 CHECKS GREEN", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• Unit coverage: 94.2% passing", color = TextPrimary, fontSize = 11.sp)
                        Text("• Visual standard: screenshot difference 0.0%", color = TextPrimary, fontSize = 11.sp)
                        Text("• Latency verification benchmark: 1.8s avg", color = TextPrimary, fontSize = 11.sp)
                    }
                }
            } else {
                Text("Tests pending system trigger.", color = TextMuted, fontSize = 12.sp, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (isRunning) return@Button
                    isRunning = true
                    testsDone = false
                    coroutineScope.launch {
                        for (i in cases.indices) {
                            currentCaseIdx = i
                            delay(600) // Delay per test case
                        }
                        isRunning = false
                        currentCaseIdx = null
                        testsDone = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isRunning,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBlack)
            ) {
                val caption = if (isRunning) "Exercising 142 Checkpoints..." else "Run System Integration Suite"
                Text(caption, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun Phase9Documentation() {
    Card(
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Official Coding Agent Documentation", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Requirements, installation scripts, and options maps.", color = TextSecondary, fontSize = 11.sp)
            
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "📦 Prerequisites" to "Google AI Studio api keys config, pyInstaller bundle assets, bandit security rules.",
                    "🛠 Quick Installation" to "Execute bash pipeline 'sh setup.sh' to download local AST, linters and activate keyring database.",
                    "⌨️ Standard Command lists" to "Run 'gemini-agent cli status' or start local visual servers through 'gemini-agent web'."
                ).forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberGrey)
                            .padding(8.dp)
                    ) {
                        Text(item.first, color = NeonPurple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(item.second, color = TextPrimary, fontSize = 11.sp, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}
