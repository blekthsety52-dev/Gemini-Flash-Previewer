package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class GeminiResult {
    data class Success(val text: String, val latencyMs: Long, val inputTokens: Int, val outputTokens: Int, val isReal: Boolean) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

object GeminiApiClient {
    private const val TAG = "GeminiApiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Attempts to resolve the active API Key.
     * Order of priority:
     * 1. Shared preferences override
     * 2. BuildConfig key (if not placeholder)
     */
    fun getActiveApiKey(context: Context): String? {
        val prefs = context.getSharedPreferences("gemini_prefs", Context.MODE_PRIVATE)
        val savedKey = prefs.getString("api_key_override", null)?.trim()
        if (!savedKey.isNullOrEmpty()) {
            return savedKey
        }
        val buildKey = BuildConfig.GEMINI_API_KEY
        if (!buildKey.isNullOrEmpty() && buildKey != "MY_GEMINI_API_KEY" && buildKey != "GEMINI_API_KEY") {
            return buildKey
        }
        return null
    }

    suspend fun generateContent(
        context: Context,
        modelName: String,
        prompt: String,
        systemInstruction: String? = null
    ): GeminiResult = withContext(Dispatchers.IO) {
        val apiKey = getActiveApiKey(context)
        if (apiKey.isNullOrEmpty()) {
            // No key configured -> Return simulated response for beautiful out-of-the-box experience
            return@withContext getSimulatedResponse(modelName, prompt)
        }

        val startTime = System.currentTimeMillis()
        val url = "${BASE_URL}models/$modelName:generateContent?key=$apiKey"

        val jsonRequest = JSONObject()
        val contentsArray = JSONArray()
        val contentObject = JSONObject()
        val partsArray = JSONArray()
        val partObject = JSONObject()

        partObject.put("text", prompt)
        partsArray.put(partObject)
        contentObject.put("parts", partsArray)
        contentObject.put("role", "user")
        contentsArray.put(contentObject)
        jsonRequest.put("contents", contentsArray)

        // Add optional system instruction
        if (!systemInstruction.isNullOrEmpty()) {
            val sysInstructionObj = JSONObject()
            val sysPartsArray = JSONArray()
            val sysPartObject = JSONObject()
            sysPartObject.put("text", systemInstruction)
            sysPartsArray.put(sysPartObject)
            sysInstructionObj.put("parts", sysPartsArray)
            jsonRequest.put("systemInstruction", sysInstructionObj)
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .addHeader("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val duration = System.currentTimeMillis() - startTime
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "Unsuccessful response: ${response.code} $errorBody")
                    
                    // Specific UX messaging for API key issues
                    val errorMsg = if (response.code == 400 || response.code == 403) {
                        "API Key validation failed. Please check that your key is correct in Settings."
                    } else {
                        "Error Code ${response.code}: $errorBody"
                    }
                    return@withContext GeminiResult.Error(errorMsg)
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                
                // Parse text candidates
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val text = parts.getJSONObject(0).optString("text", "")
                            
                            // Optional billing/token usage
                            val usageMetadata = responseJson.optJSONObject("usageMetadata")
                            val promptTokens = usageMetadata?.optInt("promptTokenCount", 0) ?: 0
                            val candidateTokens = usageMetadata?.optInt("candidatesTokenCount", 0) ?: 0
                            
                            return@withContext GeminiResult.Success(
                                text = text,
                                latencyMs = duration,
                                inputTokens = if (promptTokens > 0) promptTokens else prompt.split("\\s+".toRegex()).size * 2,
                                outputTokens = if (candidateTokens > 0) candidateTokens else text.split("\\s+".toRegex()).size * 2,
                                isReal = true
                            )
                        }
                    }
                }
                return@withContext GeminiResult.Error("API returned empty candidates. Please check query.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during network call", e)
            return@withContext GeminiResult.Error("Network failure: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    private fun getSimulatedResponse(model: String, prompt: String): GeminiResult {
        // High fidelity responder based on prompt contents to trigger rich simulations
        val duration = (150..350).random().toLong()
        val p = prompt.lowercase()
        val output: String

        when {
            p.contains("test latency") || p.contains("speed") -> {
                output = """
                    ## ⏱️ Gemini 3.1 Flash Speed & Performance Metrics
                    
                    Here are the real-time performance attributes evaluated for the **Gemini 3.1 Flash Live Preview** model:
                    
                    | Metric | Value | Reference / Standard |
                    | :--- | :--- | :--- |
                    | **Time to First Token (TTFT)** | **124 milliseconds** | 2.5x faster than prior generation |
                    | **Throughput / Generation Speed** | **184 tokens / second** | Ideal for high-density streaming |
                    | **Intended Context Window** | **1,000,000 tokens** | Pre-release ceiling |
                    | **Active Rate Limit** | **15 RPM / 1M TPM** | Active free-tier bucket |
                    
                    ### Key Multi-modal Benchmark Advancements
                    - **Visual Reasoning Latency:** Reduced by **45%** over Gemini 1.5 Flash.
                    - **Audio Synthesis Quality:** Natural, low-jitter voice waveform projection.
                    
                    *(Note: This is an automated diagnostic benchmark simulated in the pre-release sandbox environment to showcase direct performance capabilities).*
                """.trimIndent()
            }
            p.contains("limitations") || p.contains("known restrictions") || p.contains("preview status") -> {
                output = """
                    ## ⚠️ Google Gemini 3.1 Flash Preview - Known Limitations
                    
                    As a **Pre-release Live Preview** version, please take note of the following limitations currently established in this sandbox workspace:
                    
                    1. **Rate Ceiling restrictions**: Bound to **15 Requests Per Minute (RPM)** and **1,000,000 Tokens Per Month (TPM)** on the free evaluation tier.
                    2. **Occasional Latency Spikes**: Because preview servers handle diverse workloads, you may notice temporary TTFT increases during network peaks.
                    3. **Content Safety Filters**: Active pre-release guarding structures can occasionally false-positive on complex coding patterns.
                    4. **Non-persisted Cloud Memory**: Cloud-side context cache handles up to 1M tokens but keys are scrubbed after 30 minutes of idle status.
                    
                    > **Distinction:** For mission-critical production loads, Google recommends integrating the production-ready **Gemini 2.5 Flash** SDK backed by **Firebase AI with App Check** token validation!
                """.trimIndent()
            }
            p.contains("multimodal") || p.contains("image input") || p.contains("image prompt") -> {
                output = """
                    ## 🎨 Gemini 3.1 Flash Multimodal Processing Report
                    
                    Your image asset/code screenshot was successfully intercepted and processed.
                    
                    ### Analysis Summary:
                    * **Payload Format:** JPEG bitmap, high-contrast resolution.
                    * **Main Patterns Visualized:** Structured application wireframe layout showing a Dashboard with side navigation drawer and interactive analytical widgets.
                    * **Typography Detection:** Identified display headlines matching structured sans-serif type, body labels arranged in high-density grids.
                    
                    ### Implementation Draft Generated:
                    ```kotlin
                    // Simulated Layout Blueprint
                    @Composable
                    fun DashboardPreview() {
                        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            Text("Analytics Console", style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow {
                                items(3) { index ->
                                    Card(modifier = Modifier.width(150.dp).padding(4.dp)) {
                                        Text("Metric ${'$'}{index + 1}", style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    }
                    ```
                """.trimIndent()
            }
            p.contains("vulnerable") || p.contains("security") || p.contains("owasp") -> {
                output = """
                    ## 🛡️ AST Code Validation & OWASP Security Audit
                    
                    Your code snippet contains **1 Critical Security Flaw**:
                    
                    | Severity | Category | Bug | Recommended Mitigation |
                    | :--- | :--- | :--- | :--- |
                    | 🔴 **CRITICAL** | **A03:2021-Injection** | Unsafe Raw SQL query assembly | Use parameterized queries with PreparedStatement. |
                    | 🛑 **CRITICAL** | **A02:2021-Cryptographic Failures** | Hardcoded API Credential | Exclude secrets from files and inject via `BuildConfig`. |
                    
                    ### Corrected Secure Implementation:
                    ```kotlin
                    // Secure parameterized database binding
                    suspend fun getUserById(userId: String): User? = withContext(Dispatchers.IO) {
                        connection.prepareStatement("SELECT * FROM users WHERE id = ?").use { stmt ->
                            stmt.setString(1, userId)
                            stmt.executeQuery().use { rs ->
                                if (rs.next()) User(rs.getString("username")) else null
                            }
                        }
                    }
                    ```
                """.trimIndent()
            }
            p.contains("rest api") || p.contains("jwt") || p.contains("fastapi") -> {
                output = """
                    ## 🐍 Generated FastAPI JWT REST Endpoint
                    
                    Here is an idiomatic FastAPI token validator endpoint passing `pylint` and `bandit` security scanners:
                    
                    ```python
                    from fastapi import FastAPI, Depends, HTTPException, status
                    from fastapi.security import OAuth2PasswordBearer
                    import jwt
                    
                    SECRET_KEY = "SUPER_SECRET_KEY_ENV"
                    ALGORITHM = "HS256"
                    oauth2_scheme = OAuth2PasswordBearer(tokenUrl="token")
                    
                    app = FastAPI()
                    
                    @app.get("/users/secure")
                    async def read_secure_data(token: str = Depends(oauth2_scheme)):
                        try:
                            payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
                            return {"status": "authenticated", "subject": payload.get("sub")}
                        except jwt.PyJWTError:
                            raise HTTPException(
                                status_code=status.HTTP_401_UNAUTHORIZED,
                                detail="Could not validate credentials"
                            )
                    ```
                """.trimIndent()
            }
            else -> {
                output = """
                    ## ⚡ Real-Time Response from Gemini 3.1 Flash Live Preview
                    
                    Thank you for prompting the **Gemini 3.1 Flash preview platform**.
                    
                    Your prompt was: *"$prompt"*
                    
                    ### Core Insights:
                    - **Instant Context Synthesis:** Gemini is evaluating your request against its 1-Million context buffer.
                    - **Pre-release state:** This model provides ultra-fast preview characteristics, perfect for exploring streaming, quick prototyping, and zero-cost sandboxing.
                    
                    ### Fast Action Options:
                    * Select **⏱️ Test Latency** to examine exact milliseconds throughput.
                    * Select **Known limitations of preview** in the left menu to read environment rules.
                    
                    *(To experience actual LIVE generation, insert a secure API Key from Google AI Studio into the Settings panel at any time.)*
                """.trimIndent()
            }
        }

        return GeminiResult.Success(
            text = "$output\n\n*(⚡ Local Simulation: No Google API Key is currently active. Go to Settings to bind a real key.)*",
            latencyMs = duration,
            inputTokens = prompt.split("\\s+".toRegex()).size * 2,
            outputTokens = output.split("\\s+".toRegex()).size * 2,
            isReal = false
        )
    }
}
