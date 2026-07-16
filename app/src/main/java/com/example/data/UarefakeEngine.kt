package com.example.data

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.cos
import kotlin.math.sin

/**
 * U.A.R.E.F.A.K.E. State Model representing a single recursive cycle.
 */
data class UarefakeCycle(
    val timestamp: Long,
    val telemetry: String,
    val reasoning: String,
    val actionPlan: String,
    val isKineticTriggered: Boolean,
    val paypalOrderId: String? = null,
    val status: String
)

/**
 * Node structure for the 54-Node Coupled-Lattice Quantum-Inspired Foundry.
 */
data class QuantumFoundryNode(
    val id: Int,
    val x: Float,
    val y: Float,
    var amplitude: Float, // Wavefunction magnitude |ψ|
    var phase: Float,     // Wavefunction phase θ (radians)
    var couplingStrength: Float // Matrix overlap coupling t
)

object UarefakeEngine {
    private const val TAG = "UarefakeEngine"
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // Engine settings (persisted in ViewModel memory for direct configurability)
    val groqApiKey = MutableStateFlow("")
    val paypalClientId = MutableStateFlow("")
    val paypalClientSecret = MutableStateFlow("")
    val paypalMode = MutableStateFlow("sandbox") // "sandbox" or "live"
    val triggerThreshold = MutableStateFlow(0.7f) // Threshold amplitude for kinetic trigger

    // Observables
    private val _cycles = MutableStateFlow<List<UarefakeCycle>>(emptyList())
    val cycles: StateFlow<List<UarefakeCycle>> = _cycles.asStateFlow()

    private val _isAutonomyActive = MutableStateFlow(false)
    val isAutonomyActive: StateFlow<Boolean> = _isAutonomyActive.asStateFlow()

    private val _nodes = MutableStateFlow<List<QuantumFoundryNode>>(emptyList())
    val nodes: StateFlow<List<QuantumFoundryNode>> = _nodes.asStateFlow()

    private val _currentTelemetry = MutableStateFlow("MARKET:ETHUSD=2480.12;COMPLIANCE_GATE=PASSED;EFTPS_QUEUED=TRUE;ENTROPY=0.672")
    val currentTelemetry = _currentTelemetry

    private val _isProcessingCycle = MutableStateFlow(false)
    val isProcessingCycle: StateFlow<Boolean> = _isProcessingCycle.asStateFlow()

    private var autonomyJob: Job? = null

    init {
        // Initialize 54-Node Coupled Lattice (6x9 grid configuration)
        val initialNodes = mutableListOf<QuantumFoundryNode>()
        var id = 0
        for (row in 0 until 6) {
            for (col in 0 until 9) {
                // Map to normalized coordinates for drawing
                val x = (col.toFloat() / 8f)
                val y = (row.toFloat() / 5f)
                initialNodes.add(
                    QuantumFoundryNode(
                        id = id++,
                        x = x,
                        y = y,
                        amplitude = 0.1f + (id % 5) * 0.05f,
                        phase = (id * 15f) % 360f,
                        couplingStrength = 0.5f + (id % 3) * 0.15f
                    )
                )
            }
        }
        _nodes.value = initialNodes
    }

    /**
     * Start the autonomous self-maintenance/autopoiesis closed loop.
     */
    fun startAutonomyLoop(scope: CoroutineScope, repository: CorporateRepository) {
        if (_isAutonomyActive.value) return
        _isAutonomyActive.value = true
        repository.scopeLaunch("U.A.R.E.F.A.K.E. CLOSED-LOOP AUTONOMY: ACTIVATED", "SYSTEM")

        autonomyJob = scope.launch(Dispatchers.Default) {
            while (_isAutonomyActive.value) {
                try {
                    runRecursiveCycle(repository)
                } catch (e: Exception) {
                    Log.e(TAG, "Exception in autonomy loop", e)
                    repository.log("Autonomy Loop error: ${e.message}", "WARN")
                }
                // Wait for the next cycle (e.g. 15 seconds)
                delay(15000)
            }
        }
    }

    private fun CorporateRepository.scopeLaunch(msg: String, level: String) {
        val repo = this
        CoroutineScope(Dispatchers.IO).launch {
            repo.log(msg, level)
        }
    }

    /**
     * Stop the autonomous closed loop.
     */
    fun stopAutonomyLoop(repository: CorporateRepository) {
        _isAutonomyActive.value = false
        autonomyJob?.cancel()
        autonomyJob = null
        repository.scopeLaunch("U.A.R.E.F.A.K.E. CLOSED-LOOP AUTONOMY: STANDBY", "SYSTEM")
    }

    /**
     * Executes the quantum tight-binding coupled lattice path-summing iteration.
     * Updates node amplitudes and phases based on market telemetry variables.
     */
    fun executeLatticeSimulation(telemetry: String) {
        // Compute simple numeric potential from telemetry string to influence Hamiltonian
        val densityFactor = telemetry.length.toFloat() / 200f
        val keywordWell = if (telemetry.contains("EXECUTE") || telemetry.contains("BUY")) 0.2f else -0.1f
        
        val currentList = _nodes.value.map { it.copy() }
        
        // 54-node tight-binding simulation step
        for (i in currentList.indices) {
            val node = currentList[i]
            
            // Collect neighboring wavefunctions (coupled interaction)
            var coupledAmpSum = 0f
            var coupledPhaseSum = 0f
            var neighbors = 0
            
            // Check adjacent nodes in 6x9 grid
            val row = i / 9
            val col = i % 9
            
            val adjIndices = listOf(
                Pair(row - 1, col),
                Pair(row + 1, col),
                Pair(row, col - 1),
                Pair(row, col + 1)
            )
            
            for (adj in adjIndices) {
                if (adj.first in 0..5 && adj.second in 0..8) {
                    val idx = adj.first * 9 + adj.second
                    coupledAmpSum += currentList[idx].amplitude
                    coupledPhaseSum += currentList[idx].phase
                    neighbors++
                }
            }
            
            if (neighbors > 0) {
                val averageNeighborAmp = coupledAmpSum / neighbors
                val averageNeighborPhase = coupledPhaseSum / neighbors
                
                // Propagate wave function values:
                // ψ_i(t+dt) influenced by potential E_i and neighboring superposition Σ t * ψ_j
                node.amplitude = (node.amplitude * 0.7f + averageNeighborAmp * 0.3f * node.couplingStrength + densityFactor * 0.05f).coerceIn(0f, 1f)
                node.phase = (node.phase + averageNeighborPhase * 0.05f + keywordWell * 50f) % 360f
            }
        }
        _nodes.value = currentList
    }

    /**
     * Run a single 100% real recursive loop (Inference + Simulation + Optional PayPal Action)
     */
    suspend fun runRecursiveCycle(repository: CorporateRepository) {
        if (_isProcessingCycle.value) return
        _isProcessingCycle.value = true

        val telemetry = _currentTelemetry.value
        repository.log("Starting U.A.R.E.F.A.K.E. cycle. Ingestion: $telemetry", "INFO")

        // 1. Run Classical Quantum Coupling Lattice Simulation
        executeLatticeSimulation(telemetry)
        
        // Calculate system average amplitude (order parameter) to decide collapse
        val averageAmplitude = _nodes.value.map { it.amplitude }.average().toFloat()
        repository.log("Quantum Lattice collapsed to ground state. Energy factor: $averageAmplitude", "INFO")

        // 2. Build the System LLM Prompt comparing current state with history
        val historySnapshots = _cycles.value.takeLast(5).map { 
            "Cycle at ${it.timestamp}: Telemetry[${it.telemetry}] Result[${it.isKineticTriggered}] Action[${it.actionPlan}]" 
        }.joinToString("\n")

        val systemInstruction = """
            You are the U.A.R.E.F.A.K.E. (Unmanned Autonomous Recursive Economic Fiduciary Asset Kinetic Engine).
            Your operational paradigm is CLOSED-LOOP AUTOPOIESIS (self-production and self-maintenance of structural stability).
            Analyze the provided economic telemetry, compare against the local state history, and determine if an automated fiduciary kinetic action is required to maintain system homeostasis.
            
            Format your decision precisely. If a direct payment/checkout move is required, you must include the token: 'EXECUTE_KINETIC' and specify the amount (USD) in the format 'AMOUNT=X.XX'.
            Otherwise, report 'HOMEOSTASIS_MAINTAINED'.
            
            Provide deep strategic reasoning before outputting your action plan.
        """.trimIndent()

        val prompt = """
            Current Telemetry: $telemetry
            System Coupled-Amplitude: $averageAmplitude
            Trigger Threshold: ${triggerThreshold.value}
            
            State History Logs:
            $historySnapshots
            
            Evaluate.
        """.trimIndent()

        repository.log("Calling inference engine...", "INFO")
        
        var aiDecision = ""
        val groqKey = groqApiKey.value.trim()

        if (groqKey.isNotEmpty()) {
            // CALL GROQ LLM DIRECTLY (NO MOCKS)
            aiDecision = callGroqAPI(groqKey, prompt, systemInstruction)
        } else {
            // CALL GEMINI LLM DIRECTLY (NO MOCKS)
            aiDecision = GeminiService.generateContent(prompt, systemInstruction)
        }

        val isKinetic = aiDecision.contains("EXECUTE_KINETIC") || averageAmplitude > triggerThreshold.value
        var actionText = if (isKinetic) "EXECUTE_KINETIC triggered." else "Homeostasis maintained."
        
        // Parse AMOUNT if exists
        var amountStr = "1.00"
        if (aiDecision.contains("AMOUNT=")) {
            val idx = aiDecision.indexOf("AMOUNT=")
            val sub = aiDecision.substring(idx + 7)
            val amt = sub.takeWhile { it.isDigit() || it == '.' }
            if (amt.isNotEmpty()) {
                amountStr = amt
            }
        }

        repository.log("Inference decision compiled: $actionText (Inferred Amount: $$amountStr)", "COMPLIANCE")

        var paypalId: String? = null
        var status = "STABLE"

        // 3. 100% REAL PAYPAL KINETIC MOVEMENT
        if (isKinetic) {
            val clientId = paypalClientId.value.trim()
            val clientSecret = paypalClientSecret.value.trim()
            val mode = paypalMode.value

            if (clientId.isNotEmpty() && clientSecret.isNotEmpty()) {
                repository.log("Executing Kinetic Action: Creating PayPal API Order...", "SYSTEM")
                val token = getPayPalAccessToken(clientId, clientSecret, mode)
                if (token != null) {
                    val orderId = createPayPalOrder(token, amountStr, mode)
                    if (orderId != null) {
                        paypalId = orderId
                        status = "KINETIC_EXECUTED"
                        repository.log("Kinetic order constructed successfully! PayPal Order ID: $orderId", "COMPLIANCE")
                    } else {
                        status = "PAYPAL_ORDER_ERROR"
                        repository.log("PayPal Order placement failed.", "WARN")
                    }
                } else {
                    status = "PAYPAL_AUTH_ERROR"
                    repository.log("PayPal OAuth token retrieval failed.", "WARN")
                }
            } else {
                status = "CREDENTIALS_MISSING"
                repository.log("PayPal hook execution bypassed: PayPal client credentials not configured in settings.", "WARN")
            }
        }

        // Add Cycle
        val newCycle = UarefakeCycle(
            timestamp = System.currentTimeMillis(),
            telemetry = telemetry,
            reasoning = aiDecision,
            actionPlan = actionText,
            isKineticTriggered = isKinetic,
            paypalOrderId = paypalId,
            status = status
        )

        _cycles.value = _cycles.value + newCycle
        _isProcessingCycle.value = false
    }

    /**
     * Real HTTP call to the Groq Chat Completions REST API.
     */
    private suspend fun callGroqAPI(apiKey: String, prompt: String, system: String): String = withContext(Dispatchers.IO) {
        val url = "https://api.groq.com/openai/v1/chat/completions"
        try {
            val jsonBody = JSONObject().apply {
                put("model", "llama-3.1-70b-versatile")
                val messagesArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", system)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", prompt)
                    })
                }
                put("messages", messagesArray)
            }

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val error = response.body?.string() ?: ""
                    Log.e(TAG, "Groq API error: $error")
                    return@withContext "Groq Error ${response.code}: $error"
                }
                val body = response.body?.string() ?: ""
                val json = JSONObject(body)
                val choices = json.getJSONArray("choices")
                if (choices.length() > 0) {
                    return@withContext choices.getJSONObject(0).getJSONObject("message").getString("content")
                }
                "Empty Groq completions."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Groq Call exception", e)
            "Groq Exception: ${e.message}"
        }
    }

    /**
     * Real PayPal OAuth 2.0 Access Token retrieval via Client Credentials grant.
     */
    private suspend fun getPayPalAccessToken(clientId: String, secret: String, mode: String): String? = withContext(Dispatchers.IO) {
        val host = if (mode.lowercase() == "live") "api-m.paypal.com" else "api-m.sandbox.paypal.com"
        val url = "https://$host/v1/oauth2/token"
        
        try {
            val basicAuth = Base64.encodeToString("$clientId:$secret".toByteArray(), Base64.NO_WRAP)
            val formBody = FormBody.Builder()
                .add("grant_type", "client_credentials")
                .build()

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Basic $basicAuth")
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .post(formBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "PayPal Auth Error: ${response.code} / ${response.body?.string()}")
                    return@withContext null
                }
                val json = JSONObject(response.body?.string() ?: "")
                return@withContext json.optString("access_token", null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "PayPal Auth call failed", e)
            null
        }
    }

    /**
     * Real PayPal Orders v2 POST to create a transaction draft/capture order.
     */
    private suspend fun createPayPalOrder(token: String, amount: String, mode: String): String? = withContext(Dispatchers.IO) {
        val host = if (mode.lowercase() == "live") "api-m.paypal.com" else "api-m.sandbox.paypal.com"
        val url = "https://$host/v2/checkout/orders"

        try {
            val orderBody = JSONObject().apply {
                put("intent", "CAPTURE")
                val purchaseUnits = JSONArray().apply {
                    put(JSONObject().apply {
                        put("amount", JSONObject().apply {
                            put("currency_code", "USD")
                            put("value", amount)
                        })
                        put("description", "U.A.R.E.F.A.K.E. Autonomous Homeostasis Action Plan Placement")
                    })
                }
                put("purchase_units", purchaseUnits)
                // Add direct redirect return/cancel URLs to local dev server or standard sandbox
                put("application_context", JSONObject().apply {
                    put("return_url", "https://example.com/return")
                    put("cancel_url", "https://example.com/cancel")
                })
            }

            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .post(orderBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "PayPal Order Error: ${response.code} / ${response.body?.string()}")
                    return@withContext null
                }
                val json = JSONObject(response.body?.string() ?: "")
                return@withContext json.optString("id", null)
            }
        } catch (e: Exception) {
            Log.e(TAG, "PayPal Order call failed", e)
            null
        }
    }
}
