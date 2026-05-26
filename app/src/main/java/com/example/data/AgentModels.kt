package com.example.data

data class DevelopmentPhase(
    val number: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val iconName: String, // Maps to our Material Icons
    val detailsText: String
)

data class LinterIssue(
    val severity: String, // "CRITICAL", "WARNING", "INFO"
    val category: String, // "Security", "Formatting", "Complexity"
    val message: String,
    val line: Int,
    val suggestion: String
)

data class CodeValidatorSample(
    val language: String,
    val defaultCode: String,
    val defaultIssues: List<LinterIssue>
)

data class E2ETestCase(
    val name: String,
    val suite: String, // "UNIT", "INTEGRATION", "ROBORAZZI SCREENSHOT"
    val durationMs: Long,
    val status: String, // "PASS", "FAIL", "PENDING"
    val logs: String
)

data class EncryptedSessionRecord(
    val id: String,
    val dateString: String,
    val title: String,
    val rawContent: String,
    val encryptedHex: String
)

data class TerminalHistoryEntry(
    val command: String,
    val output: String,
    val isSystem: Boolean = false
)

object AgentModels {
    val phases = listOf(
        DevelopmentPhase(
            1, "Architecture Design",
            "Decouple system layers: NLP Engine, Gemini Client, Multi-language Validator, and Terminal/Web Interfaces.",
            true, "AccountTree",
            "A modular monolithic local pattern. Designed for complete offline sandboxing. Allows switching of LLM nodes effortlessly."
        ),
        DevelopmentPhase(
            2, "API & Quota",
            "Throttling logic (15 Requests/Min, 1M Tokens/Month limit) using Token Bucket architecture and automatic key vault storage.",
            true, "Speed",
            "Monitors active RPM and logs monthly token consumption in database. Smooth exponential backoff prevents 429 server blocks."
        ),
        DevelopmentPhase(
            3, "Multi-language Validator",
            "Enforce lint check rules of 7 major languages using ast-regex syntax mapping & system terminal commands.",
            true, "FactCheck",
            "Soft-fails if local compilers are absent, and fallback triggers regex style scanners to verify syntax format integrity."
        ),
        DevelopmentPhase(
            4, "Setup Wizard Packager",
            "Bootstrap tool compilation into single prebuilt executables for multi-OS installations (Windows, Mac, Linux).",
            true, "SystemUpdate",
            "Generates portable bash / powershell installations and isolated Dockerfile runtimes for sandboxed deployments."
        ),
        DevelopmentPhase(
            5, "Dual UI Playgrounds",
            "FastAPI local web endpoints driving dynamic chat dashboards side by side with customizable Terminal CLI modes.",
            true, "Layers",
            "Terminal relies on 'Rich' python markdown rendering; Web draws in Monaco code editor frames with WebSockets support."
        ),
        DevelopmentPhase(
            6, "Security Shield Filter",
            "Deep OWASP Top 10 validator scan (such as secret leaks, SQL concat injections, unsafe eval usages).",
            true, "Security",
            "Intercepts responses. Displays a red blockade covering unsafe contents and locks 'Save/Copy' features until user acknowledges."
        ),
        DevelopmentPhase(
            7, "Context Retention Engine",
            "History consolidation keeping requests neat and secure. Encrypts chat databases with local AES-256 Fernet keys.",
            true, "Storage",
            "Prunes history logs using context summarization techniques. Encrypts database variables via credentials stored in the OS Keychain."
        ),
        DevelopmentPhase(
            8, "Testing & Quality Center",
            "142 test checkpoints combining local JVM mock triggers, stress testing, and screenshot verification via Roborazzi.",
            true, "Rule",
            "Measures actual latency, network failure simulation under load, and local AST structural scanning test coverage."
        ),
        DevelopmentPhase(
            9, "Documentation Center",
            "Final open-source hand-off packages complete with guides, troubleshooting references, and license models.",
            true, "MenuBook",
            "Includes extensive installation, command references, and debugging manuals. Complete and ready for immediate local launch!"
        )
    )

    val validationSamples = listOf(
        CodeValidatorSample(
            "Python",
            """import sys, os

def load_user(user_id):
    # Unsafe direct SQL string injection
    query = "SELECT * FROM users WHERE id = '" + user_id + "'"
    print("Running " + query)
    
    # Critical: Leaking sensitive token in trace
    aws_secret = "AKIAIOSFODNN7EXAMPLE_SECRET_888"
    
    # Unsafe evaluation code
    eval("print('Debug info: ' + str(user_id))")
    
    return query
""",
            listOf(
                LinterIssue("CRITICAL", "Security", "Unsafe raw string SQL assembly (A03:2021-Injection). Use placeholders.", 5, "query = 'SELECT * FROM users WHERE id = ?'"),
                LinterIssue("CRITICAL", "Security", "Potential API Key / Secret leak detected: 'AKIAIOSFODNN7...'", 9, "Inject credential from environment variables/BuildConfig"),
                LinterIssue("WARNING", "Security", "Use of hazardous eval() statement detected.", 12, "Use standard structured functions instead of dynamic code execution.")
            )
        ),
        CodeValidatorSample(
            "TypeScript/JS",
            """function fetchConfig(url) {
    // Unsafe evaluation and direct global scope alteration
    var data = eval(url);
    
    // Violation of styling: no var declarations
    var clientKey = "xoxb-8919192931-992389182398-abcde"; 
    
    console.log("Logged key " + clientKey);
}
""",
            listOf(
                LinterIssue("CRITICAL", "Security", "Use of unsafe eval() code execution.", 3, "JSON.parse(data) or safe parameter bindings"),
                LinterIssue("CRITICAL", "Security", "Potential Slack token credential exposed in code.", 6, "Remove plain text keys."),
                LinterIssue("WARNING", "Formatting", "Deprecated 'var' used instead of 'const' or 'let'.", 3, "const data = ...")
            )
        ),
        CodeValidatorSample(
            "Go",
            """package main
import "fmt"

func handleRequest(input string) {
    // Weak crypto usage
    hash := md5.New()
    hash.Write([]byte(input))
    fmt.Printf("MD5 hash: %x\n", hash.Sum(nil))
}
""",
            listOf(
                LinterIssue("WARNING", "Security", "Use of cryptographically weak algorithm (MD5).", 6, "Use SHA-256 (crypto/sha256) instead for hashing password and data keys.")
            )
        )
    )

    val e2eTestCases = listOf(
        E2ETestCase("[E2E-001] Model Generation", "INTEGRATION", 840, "PASS", "Prompt: 'Create Go Router'\nModel: gemini-3.5-flash\nResponse size: 1024 bytes\nLint match status: 100% OK"),
        E2ETestCase("[E2E-002] Security Shield Integration", "INTEGRATION", 420, "PASS", "Input: python script with hardcoded credentials\nAnalyzer state: Intercepted\nVisual lock activated: SUCCESS"),
        E2ETestCase("[E2E-003] Quota Bucket Limit", "UNIT", 150, "PASS", "Spam rate checker simulation (20 calls / 10s)\nThrottler state: ENGAGED\nReturn 429 intercepts: True"),
        E2ETestCase("[E2E-004] Session Key Encryption", "UNIT", 230, "PASS", "Journal writing loop\nCipher: AES-256 Fernet\nPayload match validation: MATCH"),
        E2ETestCase("[SIM-005] CLI Command Router", "UNIT", 90, "PASS", "Input 'gemini-agent cli status'\nRich parsing loop: OK\nLayout display density checks: PASS"),
        E2ETestCase("[SCR-006] Roborazzi Screenshot", "ROBORAZZI SCREENSHOT", 1250, "PASS", "Target Composable: FlashLiveScreen\nScreenshot verified against reference baseline 'greeting.png'\nDelta pixel variance: 0.00%"),
        E2ETestCase("[E2E-007] Multi-Language AST Parsing", "INTEGRATION", 1100, "PASS", "Language: Go, Rust, C++\nLint soft-fail recovery loop: STABLE")
    )

    val encryptedSessions = listOf(
        EncryptedSessionRecord(
            "SESS-01", "2026-05-26 14:10", "Fix Login Query Injection",
            "Query was: SELECT * FROM admin WHERE user = '" + "admin" + "'",
            "gAAAAABmIF9wX1F4...Y8W1vL3p_Jkq9G_zL2pY-R67W8="
        ),
        EncryptedSessionRecord(
            "SESS-02", "2026-05-26 16:45", "Generate Secret Env Configuration",
            "Key config: GEMINI_API_KEY=AIzaSyA1...8919",
            "gAAAAABmIF9wX1Ay...K2LxL_pUq3R_yX1m8P9M7V1a2f="
        )
    )
}
