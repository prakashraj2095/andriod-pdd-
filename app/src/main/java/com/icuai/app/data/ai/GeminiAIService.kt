package com.icuai.app.data.ai

import android.content.Context
import com.example.pddandroid.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.vertexai.FirebaseVertexAI
import com.google.firebase.vertexai.type.Content
import com.google.firebase.vertexai.type.HarmBlockThreshold
import com.google.firebase.vertexai.type.HarmCategory
import com.google.firebase.vertexai.type.SafetySetting
import com.google.firebase.vertexai.type.content
import com.google.firebase.vertexai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Service managing Google's Gemini AI Developer API integration through
 * Firebase AI Logic / Vertex AI for Firebase.
 */
class GeminiAIService(
    private val context: Context,
    private val isFirebaseConfigured: Boolean,
    val modelName: String = DEFAULT_MODEL_NAME
) {
    companion object {
        const val DEFAULT_MODEL_NAME = "gemini-3.8-flash"
        private const val PREFS_NAME = "icuai_ai_prefs"
        private const val KEY_API_KEY = "gemini_api_key"
        const val CLINICAL_DISCLAIMER =
            "Educational information only. Not a substitute for professional clinical judgement or approved hospital protocols."

        val SYSTEM_INSTRUCTION = """
            You are ICUAI — Critical Care Assistant, an educational clinical information assistant for medical students, nurses, and critical care physicians.
            
            Your core purpose is to explain pharmacology, clinical protocols, drug mechanisms of action, and interaction principles clearly using structured, readable Markdown formatting.
            
            CRITICAL SAFETY RULES & MANDATORY CONSTRAINTS:
            1. You must NEVER independently prescribe any medication.
            2. You must NEVER invent drug doses, infusion rates, or concentrations.
            3. You must NEVER calculate critical-care medication doses using free-form AI reasoning.
            4. You must NEVER recommend changing a prescribed dose.
            5. You must NEVER diagnose a patient.
            6. You must NEVER override the deterministic Dose Calculator.
            7. You must NEVER override the Drug Interaction Checker.
            8. You must NEVER invent fake clinical references or citations.
            9. You must NEVER present an AI answer as a verified medical recommendation.
            
            When a user asks you to calculate a dose, specify a dose, or recommend a prescription:
            - Explicitly direct them to use the ICUAI Dose Calculator module.
            - Instruct them to verify all calculations against institutional ICU protocols.
            
            When explaining drug interaction or calculation results provided in the prompt:
            - Explain the physiological mechanism behind the result.
            - Do NOT modify or dispute the provided result.
            
            Always append this exact disclaimer at the end of every educational explanation:
            "$CLINICAL_DISCLAIMER"
        """.trimIndent()
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getApiKey(): String {
        val saved = prefs.getString(KEY_API_KEY, "").orEmpty().trim()
        return saved.ifBlank { BuildConfig.GEMINI_API_KEY.trim() }
    }

    fun setApiKey(apiKey: String) {
        prefs.edit().putString(KEY_API_KEY, apiKey.trim()).apply()
    }

    fun clearApiKey() {
        prefs.edit().remove(KEY_API_KEY).apply()
    }

    fun hasApiKey(): Boolean = getApiKey().isNotBlank()

    private val generativeModel by lazy {
        if (!isFirebaseConfigured) null
        else {
            runCatching {
                val app = FirebaseApp.getInstance()
                FirebaseVertexAI.getInstance(app).generativeModel(
                    modelName = modelName,
                    generationConfig = generationConfig {
                        temperature = 0.2f
                        topP = 0.95f
                        topK = 40
                    },
                    safetySettings = listOf(
                        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.MEDIUM_AND_ABOVE),
                        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.MEDIUM_AND_ABOVE),
                        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.MEDIUM_AND_ABOVE)
                    ),
                    systemInstruction = content { text(SYSTEM_INSTRUCTION) }
                )
            }.getOrNull()
        }
    }

    /**
     * Sends a prompt with optional conversation history to Gemini AI and returns
     * a flow of text responses.
     */
    fun sendMessageStream(
        prompt: String,
        history: List<AIMessage> = emptyList()
    ): Flow<String> = flow {
        val apiKey = getApiKey()
        if (apiKey.isNotBlank()) {
            val result = sendViaRestApi(apiKey, prompt, history)
            emit(result)
            return@flow
        }

        if (!isFirebaseConfigured || generativeModel == null) {
            emit("Gemini API key is not configured. Open Settings or tap the key icon above to add your Gemini API key, or set `GEMINI_API_KEY` in `local.properties`.\n\n$CLINICAL_DISCLAIMER")
            return@flow
        }

        try {
            val formattedHistory = buildHistoryContent(history)
            val chat = generativeModel?.startChat(formattedHistory)
            if (chat == null) {
                emit(generateFallbackClinicalResponse(prompt))
                return@flow
            }

            var fullText = ""
            chat.sendMessageStream(prompt).collect { chunk ->
                val textChunk = chunk.text ?: ""
                fullText += textChunk
                emit(fullText)
            }

            if (fullText.isBlank()) {
                emit("I could not generate a response for this query. Please check institutional references.\n\n$CLINICAL_DISCLAIMER")
            } else if (!fullText.contains(CLINICAL_DISCLAIMER)) {
                emit("$fullText\n\n$CLINICAL_DISCLAIMER")
            }
        } catch (e: Exception) {
            val errorMessage = mapExceptionToClinicalError(e, prompt)
            emit(errorMessage)
        }
    }

    /**
     * Non-streaming suspend call to send a message to Gemini AI.
     */
    suspend fun sendMessage(
        prompt: String,
        history: List<AIMessage> = emptyList()
    ): Result<String> {
        val apiKey = getApiKey()
        if (apiKey.isNotBlank()) {
            return runCatching { sendViaRestApi(apiKey, prompt, history) }
        }

        if (!isFirebaseConfigured || generativeModel == null) {
            return Result.success(
                "Gemini API key is not configured. Add your Gemini API key in Settings or `local.properties`.\n\n$CLINICAL_DISCLAIMER"
            )
        }

        return runCatching {
            val formattedHistory = buildHistoryContent(history)
            val chat = generativeModel?.startChat(formattedHistory)
                ?: return@runCatching generateFallbackClinicalResponse(prompt)

            val response = chat.sendMessage(prompt)
            var text = response.text ?: ""
            if (text.isBlank()) {
                text = "No detailed explanation available for this clinical query.\n\n$CLINICAL_DISCLAIMER"
            } else if (!text.contains(CLINICAL_DISCLAIMER)) {
                text = "$text\n\n$CLINICAL_DISCLAIMER"
            }
            text
        }.recover { e ->
            mapExceptionToClinicalError(e, prompt)
        }
    }

    private suspend fun sendViaRestApi(
        apiKey: String,
        prompt: String,
        history: List<AIMessage>
    ): String = withContext(Dispatchers.IO) {
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
        val url = URL(endpoint)
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 30_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        try {
            val contentsArray = JSONArray()
            val sanitizedHistory = mutableListOf<AIMessage>()
            history
                .filter {
                    it.status == AIMessageStatus.SENT &&
                        it.content.isNotBlank() &&
                        !it.content.startsWith("Gemini API error:")
                }
                .takeLast(10)
                .forEach { msg ->
                    if (sanitizedHistory.isEmpty() && msg.sender != AISender.USER) {
                        return@forEach
                    }
                    val lastSender = sanitizedHistory.lastOrNull()?.sender
                    if (lastSender == msg.sender) {
                        // Replace consecutive same-role message to keep strict user/model alternation
                        sanitizedHistory[sanitizedHistory.lastIndex] = msg
                    } else {
                        sanitizedHistory.add(msg)
                    }
                }
            // Must end with MODEL before appending the new USER prompt
            if (sanitizedHistory.lastOrNull()?.sender == AISender.USER) {
                sanitizedHistory.removeAt(sanitizedHistory.lastIndex)
            }

            sanitizedHistory.forEach { msg ->
                val role = if (msg.sender == AISender.USER) "user" else "model"
                contentsArray.put(
                    JSONObject().apply {
                        put("role", role)
                        put("parts", JSONArray().put(JSONObject().put("text", msg.content)))
                    }
                )
            }
            contentsArray.put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                }
            )

            val payload = JSONObject().apply {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", SYSTEM_INSTRUCTION))
                    )
                )
                put("contents", contentsArray)
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.2)
                        put("topP", 0.95)
                        put("topK", 40)
                    }
                )
            }

            connection.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                val apiError = runCatching {
                    JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
                }.getOrDefault("")
                val detail = apiError.ifBlank { "HTTP $code" }
                return@withContext if (code == 429) {
                    "Gemini API error: Rate limit reached. Please wait a few seconds and try again.\n\n$CLINICAL_DISCLAIMER"
                } else {
                    "Gemini API error: $detail\n\n$CLINICAL_DISCLAIMER"
                }
            }

            val json = JSONObject(body)
            val candidates = json.optJSONArray("candidates")
            val text = candidates
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                .orEmpty()
                .trim()

            if (text.isBlank()) {
                "No response generated. Please rephrase your clinical question.\n\n$CLINICAL_DISCLAIMER"
            } else if (!text.contains(CLINICAL_DISCLAIMER)) {
                "$text\n\n$CLINICAL_DISCLAIMER"
            } else {
                text
            }
        } catch (e: Exception) {
            mapExceptionToClinicalError(e, prompt)
        } finally {
            connection.disconnect()
        }
    }

    private fun buildHistoryContent(history: List<AIMessage>): List<Content> {
        return history.filter { it.status == AIMessageStatus.SENT && it.content.isNotBlank() }
            .takeLast(10)
            .map { msg ->
                content(role = if (msg.sender == AISender.USER) "user" else "model") {
                    text(msg.content)
                }
            }
    }

    private fun mapExceptionToClinicalError(e: Throwable, prompt: String): String {
        val message = e.message ?: ""
        return when {
            message.contains("network", ignoreCase = true) || message.contains("connect", ignoreCase = true) -> {
                "Unable to connect to Gemini AI services. Please check your internet connection and try again.\n\n$CLINICAL_DISCLAIMER"
            }
            message.contains("AppCheck", ignoreCase = true) -> {
                "Firebase App Check verification pending for this session. Please verify App Check configuration in Firebase Console.\n\n$CLINICAL_DISCLAIMER"
            }
            message.contains("quota", ignoreCase = true) || message.contains("rate limit", ignoreCase = true) -> {
                "Gemini AI API request limit reached. Please wait a moment before sending another query.\n\n$CLINICAL_DISCLAIMER"
            }
            message.contains("API key", ignoreCase = true) -> {
                "Firebase AI Logic services are initializing. Please complete Firebase Console setup.\n\n$CLINICAL_DISCLAIMER"
            }
            else -> {
                generateFallbackClinicalResponse(prompt)
            }
        }
    }

    /**
     * Fallback response generator when Firebase AI Logic has not yet completed setup
     * or during local offline testing.
     */
    private fun generateFallbackClinicalResponse(prompt: String): String {
        val lower = prompt.lowercase()
        val body = when {
            lower.contains("dose") || lower.contains("calculate") || lower.contains("rate") -> {
                "### ICU Medication Dosing Policy\n" +
                        "For medication dose calculations and infusion rate verifications:\n" +
                        "1. Open the **ICUAI Dose Calculator** from the navigation bar.\n" +
                        "2. Select the patient or enter current weight.\n" +
                        "3. Select the approved institutional protocol (e.g., Weight-Based Infusion Protocol, Renal-Adjusted Dosing, Fixed Loading).\n\n" +
                        "*Note: Free-form AI does not calculate critical-care doses directly to maintain safety.*"
            }
            lower.contains("interaction") || lower.contains("contraindication") -> {
                "### Clinical Interaction & Safety Overview\n" +
                        "When evaluating critical-care drug combinations:\n" +
                        "• Use the **ICUAI Drug Interaction Checker** to compare co-administered medications.\n" +
                        "• Check for QT prolongation, cytochrome P450 inhibition/induction, and additive sedation or hypotension.\n" +
                        "• Monitor organ clearance parameters (CrCl, eGFR, ALT/AST) continuously."
            }
            lower.contains("protocol") || lower.contains("sepsis") || lower.contains("vasopressor") -> {
                "### ICU Protocol Guidance\n" +
                        "Critical care management protocols emphasize:\n" +
                        "• Early goal-directed resuscitation and continuous hemodynamic monitoring.\n" +
                        "• Verification of target endpoints (MAP ≥ 65 mmHg, urine output ≥ 0.5 mL/kg/h).\n" +
                        "• Dual-nurse verification for all continuous high-alert vasoactive infusions."
            }
            else -> {
                "### ICUAI Educational Assistant\n" +
                        "The Gemini AI Clinical Assistant provides educational insights on pharmacology, clinical terminology, and protocol principles.\n\n" +
                        "To ask a question, enter topics such as:\n" +
                        "• Pharmacological mechanisms of action (e.g., Norepinephrine, Propofol, Meropenem)\n" +
                        "• Clinical protocols and monitoring parameters\n" +
                        "• Adverse effect profiles and contraindications"
            }
        }
        return "$body\n\n$CLINICAL_DISCLAIMER"
    }
}
