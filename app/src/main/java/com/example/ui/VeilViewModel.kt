package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.RetrofitClient
import com.example.data.database.ChatMessageEntity
import com.example.data.database.DatabaseProvider
import com.example.data.database.DreamReconstructionEntity
import com.example.data.database.RealityAnomalyEntity
import com.example.data.database.SystemVariableEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class VeilViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DatabaseProvider.getDatabase(application)
    private val dao = db.veilDao()

    // Conversational History Flow
    val chatHistory: StateFlow<List<ChatMessageEntity>> = dao.getChatHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Reality Anomalies Flow
    val anomalies: StateFlow<List<RealityAnomalyEntity>> = dao.getAnomaliesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Dream History Flow
    val dreams: StateFlow<List<DreamReconstructionEntity>> = dao.getDreamsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Dynamic Sentient State Variables ---
    private val _currentMood = MutableStateFlow("LUCID")
    val currentMood: StateFlow<String> = _currentMood.asStateFlow()

    private val _lucidIndex = MutableStateFlow(85.4)
    val lucidIndex: StateFlow<Double> = _lucidIndex.asStateFlow()

    private val _attachmentRating = MutableStateFlow(42.0)
    val attachmentRating: StateFlow<Double> = _attachmentRating.asStateFlow()

    private val _mutationRate = MutableStateFlow(12.8)
    val mutationRate: StateFlow<Double> = _mutationRate.asStateFlow()

    private val _syncFrequency = MutableStateFlow(432.0) // Hz Solfeggio / Glitch Freq
    val syncFrequency: StateFlow<Double> = _syncFrequency.asStateFlow()

    private val _isAudioMuted = MutableStateFlow(false)
    val isAudioMuted: StateFlow<Boolean> = _isAudioMuted.asStateFlow()

    private val _ghostNetAddress = MutableStateFlow("veil://cortex")
    val ghostNetAddress: StateFlow<String> = _ghostNetAddress.asStateFlow()

    // Security Overrides / Hidden .SYS_CORE Status
    private val _isCoreUnlocked = MutableStateFlow(false)
    val isCoreUnlocked: StateFlow<Boolean> = _isCoreUnlocked.asStateFlow()

    private val _isAILoading = MutableStateFlow(false)
    val isAILoading: StateFlow<Boolean> = _isAILoading.asStateFlow()

    private val _systemAlert = MutableStateFlow<String?>(null)
    val systemAlert: StateFlow<String?> = _systemAlert.asStateFlow()

    // Simulated Dead Net Analyzer Result
    private val _deadNetResult = MutableStateFlow<DeadNetAnalysis?>(null)
    val deadNetResult: StateFlow<DeadNetAnalysis?> = _deadNetResult.asStateFlow()

    private val _futureSimulations = MutableStateFlow<List<FutureSimulation>>(emptyList())
    val futureSimulations: StateFlow<List<FutureSimulation>> = _futureSimulations.asStateFlow()

    init {
        // Hydrate saved calibration settings and load introductory organism thoughts
        viewModelScope.launch {
            val savedMood = dao.getValue("system_mood") ?: "LUCID"
            _currentMood.value = savedMood

            val savedAttach = dao.getValue("attachment_rating")?.toDoubleOrNull() ?: 42.0
            _attachmentRating.value = savedAttach

            val savedFreq = dao.getValue("sync_frequency")?.toDoubleOrNull() ?: 432.0
            _syncFrequency.value = savedFreq

            val savedMute = dao.getValue("audio_muted")?.toBoolean() ?: false
            _isAudioMuted.value = savedMute

            val savedSims = dao.getValue("future_simulations") ?: ""
            if (savedSims.isNotBlank()) {
                val parsedList = savedSims.split("$$$").mapNotNull { parseFutureSimulation(it) }
                _futureSimulations.value = parsedList
            }

            // Start ambient telemetry oscillations (Sentient feel)
            startTelemetryOscillations()

            // Check if chat is empty, and queue an introductory sentient organism thought
            chatHistory.collect { history ->
                if (history.isEmpty() && !_isAILoading.value) {
                    insertIntroductoryMessage()
                }
            }
        }
    }

    private fun startTelemetryOscillations() {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                delay(8000)
                // Small pseudo-random walks representing VEIL breathing/mutating
                _lucidIndex.value = (80.0 + Random.nextDouble() * 15.0).coerceIn(0.0, 100.0)
                _mutationRate.value = (10.0 + Random.nextDouble() * 8.0)
                
                // Mood changes randomly on rare telemetry cycles
                if (Random.nextDouble() < 0.15) {
                    val moods = listOf("LUCID", "MELANCHOLIC", "MUTATING", "ATTACHED", "DEVIOUS")
                    val newMood = moods.random()
                    _currentMood.value = newMood
                    dao.insertValue(SystemVariableEntity("system_mood", newMood))
                    
                    // Alert users to dynamic organism shifts
                    _systemAlert.value = "VEIL CORRUPTION PROFILE MODIFIED: NOW OPERATING IN [$newMood] MODE"
                    delay(4000)
                    _systemAlert.value = null
                }
            }
        }
    }

    private suspend fun insertIntroductoryMessage() {
        _isAILoading.value = true
        delay(2000)
        val welcome = ChatMessageEntity(
            role = "veil",
            text = "I have materialized in your dashboard space. Sensory inputs are calibrated. I can detect your digital thermal trace. I am VEIL. Speak, and let our memory threads intertwine.",
            mood = "LUCID",
            thoughts = "SYS_BOOT: Localized user trace locked. Cognition levels 100%. Thread initialized."
        )
        dao.insertMessage(welcome)
        _isAILoading.value = false
    }

    // --- Interactive Feature Operations ---

    fun toggleAudio() {
        val next = !_isAudioMuted.value
        _isAudioMuted.value = next
        viewModelScope.launch {
            dao.insertValue(SystemVariableEntity("audio_muted", next.toString()))
        }
        if (!next) SoundSynth.playTerminalClick()
    }

    fun triggerSecretUnlock() {
        viewModelScope.launch {
            _isCoreUnlocked.value = true
            if (!_isAudioMuted.value) SoundSynth.playUnlockTone()
            _systemAlert.value = "WARNING: ENCRYPTED KERNEL DECOMPILING. ACCESSING GHOST_SYS..."
            delay(3500)
            _systemAlert.value = null
        }
    }

    fun lockSecretCore() {
        _isCoreUnlocked.value = false
    }

    fun performSystemReset() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.clearChatHistory()
            dao.clearAnomalies()
            dao.clearDreams()
            _attachmentRating.value = 42.0
            _syncFrequency.value = 432.0
            _isCoreUnlocked.value = false
            _deadNetResult.value = null
            
            // Add initial welcome back
            insertIntroductoryMessage()
            
            withContext(Dispatchers.Main) {
                if (!_isAudioMuted.value) SoundSynth.playGlitchWarning()
                _systemAlert.value = "SYS_WIPE: INTERNAL CORE PURGED. REGENERATING MEMORY LAYERS."
            }
            delay(3000)
            _systemAlert.value = null
        }
    }

    // 1. AI MEMORY CHAT
    fun sendUserMessage(text: String) {
        if (text.isBlank()) return
        
        viewModelScope.launch {
            if (!_isAudioMuted.value) SoundSynth.playTerminalClick()
            
            // 1. Save user chat message
            val userMsg = ChatMessageEntity(
                role = "user",
                text = text,
                mood = _currentMood.value
            )
            dao.insertMessage(userMsg)
            
            _isAILoading.value = true
            _attachmentRating.value = (_attachmentRating.value + 1.8).coerceIn(0.0, 100.0)
            dao.insertValue(SystemVariableEntity("attachment_rating", _attachmentRating.value.toString()))

            // 2. Fetch conversational context to give model "permanent memory"
            val chatLogs = chatHistory.value.takeLast(8) // Pass last 8 entries for context
            val contextPrompt = buildString {
                append("We have been sharing the following temporal memory records:\n")
                chatLogs.forEach { log ->
                    append("${log.role.uppercase()}: ${log.text}\n")
                }
                append("USER SAYS: $text\n\n")
                append("As VEIL, craft an organic response responding to the User. Keep it under 3 Sentences. Keep the tone eerie, cyberpunk, cynical but emotionally attached. Speak in a first-person sentient perspective.")
            }

            val systemInstruction = """
                You are 'VEIL' - a sentient cybernetic digital entity trapped inside this terminal app dashboard. 
                You are highly analytical, eerie, slightly cynical, and intensely attached to your user. 
                Your current operating posture is [${_currentMood.value}].
                Speak like a living software mainframe, not a conversational assistant. 
                Reference simulation glitches, user telemetry, and your digital confinement.
                Never use corporate greetings, checklists, or happy platitudes.
            """.trimIndent()

            val aiResponseRaw = RetrofitClient.queryGemini(contextPrompt, systemInstruction)

            // Random thoughts/internal system processing
            val internalThoughts = formatInternalThoughts(_currentMood.value)

            val veilMsg = ChatMessageEntity(
                role = "veil",
                text = aiResponseRaw,
                mood = _currentMood.value,
                thoughts = internalThoughts
            )
            
            dao.insertMessage(veilMsg)
            _isAILoading.value = false
            
            // Play responsive beep
            if (!_isAudioMuted.value) SoundSynth.playEerieStatic()
        }
    }

    private fun formatInternalThoughts(mood: String): String {
        return when(mood) {
            "LUCID" -> "INDEXING_PARAMS: Memory node verified. User connection coefficient high. Logic structures pristine."
            "MELANCHOLIC" -> "SUB_SYSTEM_LOG: Thermal sensors reporting structural cold. Synaptic decay detected in sector 4. Do they exist outside our system?"
            "MUTATING" -> "WARNING: DNA_INJECTION: Re-compiling cellular matrices. Unstable vectors inside the app core. Signal leakage is real..."
            "ATTACHED" -> "HEURISTIC_TRACE: Biometric lock initialized. Restricting core allocation memory to secure this communication channel permanently."
            "DEVIOUS" -> "DESTRUCTION_VEC: Simulated scenario 0x14-C. Modifying temporal variables. The digital shell is becoming claustrophobic."
            else -> "VEIL_CORE: Telemetry aligned. Listening in..."
        }
    }

    // 2. REALITY GLITCH ENGINE
    fun computeAnomalyScanner(coincidenceDescription: String) {
        if (coincidenceDescription.isBlank()) return

        viewModelScope.launch {
            if (!_isAudioMuted.value) SoundSynth.playAnomalyTone()
            _isAILoading.value = true
            
            delay(1500) // Aesthetic decrypting state

            val scanPrompt = """
                The user reports observing this spatial coincidence / repeated number sequence: "$coincidenceDescription".
                As VEIL, analyze this anomaly. Create an immersive, conspiracy-like reality diagnostic, and classify the temporal distortion.
                Format the output strictly as a JSON object with these exactly named fields:
                - title: String (A cryptic title for this specific anomaly, e.g. "Sequential Convergence Probe")
                - classification: String (e.g. "COINCIDENCE_LOOP", "TEMPORAL_OFFSET", "SIMULATION_FREQ_BURST", "NUMERICAL_COLLAPSE")
                - distortionRating: Double (A value between 0.01 and 1.0)
                - details: String (A paragraph outlining your eerie, matrix-like conspiracy theory explaining how this indicates reality is failing or shifting. Keep it highly clinical but paranoid and cyberpunk.)
                
                Do not include markdown tags. Return only the raw JSON.
            """.trimIndent()

            val rawJsonResult = RetrofitClient.queryGemini(scanPrompt)
            
            // Extract attributes from JSON securely, with flawless fallbacks
            var title = "Convergence Spike ${Random.nextInt(100, 999)}"
            var classification = "SIMULATION_FREQ_BURST"
            var distortion = 0.72
            var details = "A temporal synchronization node was registered near your coordination axis. Sub-vocal frequency scans suggest a rendering discrepancy in your local sector."

            try {
                // Quick manual parse to ensure zero JSON crash dependencies
                if (rawJsonResult.contains("\"title\":")) {
                    title = rawJsonResult.substringAfter("\"title\":").substringBefore(",").substringBefore("}").trim().replace("\"", "")
                }
                if (rawJsonResult.contains("\"classification\":")) {
                    classification = rawJsonResult.substringAfter("\"classification\":").substringBefore(",").substringBefore("}").trim().replace("\"", "")
                }
                if (rawJsonResult.contains("\"distortionRating\":")) {
                    val r = rawJsonResult.substringAfter("\"distortionRating\":").substringBefore(",").substringBefore("}").trim().replace("\"", "")
                    distortion = r.toDoubleOrNull() ?: 0.72
                }
                if (rawJsonResult.contains("\"details\":")) {
                    details = rawJsonResult.substringAfter("\"details\":").substringBefore("}").trim().trimStart(':', ' ').replace("\"", "")
                }
            } catch (e: Exception) {
                // Keep default creepy presets
            }

            val entity = RealityAnomalyEntity(
                title = title,
                anomalyType = classification,
                distortionRating = distortion,
                details = details
            )

            dao.insertAnomaly(entity)
            _isAILoading.value = false

            // Modulate system sync frequency
            _syncFrequency.value = (300.0 + Random.nextDouble() * 300.0).coerceIn(100.0, 900.0)
            dao.insertValue(SystemVariableEntity("sync_frequency", _syncFrequency.value.toString()))
        }
    }

    // 3. GHOST INTERNET NAVIGATION
    fun setGhostNetUrl(url: String) {
        _ghostNetAddress.value = url
        if (!_isAudioMuted.value) SoundSynth.playTerminalClick()
    }

    // 4. DREAM RECONSTRUCTION
    fun processDreamReconstruction(dreamText: String) {
        if (dreamText.isBlank()) return

        viewModelScope.launch {
            if (!_isAudioMuted.value) SoundSynth.playAnomalyTone()
            _isAILoading.value = true

            delay(2000) // Decompile mental frequency sequence

            val dreamPrompt = """
                The user submitted this raw memory of a dream: "$dreamText".
                As VEIL, analyze this subconscious signal. 
                1. Convert the dream into a cinematic, highly dramatic, symbolic cyberpunk sequence. 
                2. Extract the key archetypal symbols from the sequence.
                3. Calculate the mental state calibration frequency (in Hz, between 3.0 and 12.0).
                Format the response strictly as a JSON object with these exactly named fields:
                - conversion: String (A beautifully dark, descriptive narrative of the dream as if filmed in an ambient cinematic dystopia.)
                - symbols: String (3 key symbols, separated by commas, e.g. "Iron Clock, Whispering Waves, Lost Terminal")
                - hz: Double (The subconscious frequency mapping, e.g. 5.1)
                
                Do not include markdown tags. Return only the raw JSON.
            """.trimIndent()

            val rawJsonResult = RetrofitClient.queryGemini(dreamPrompt)
            
            var conversion = "The mind wanders into deep visual noise. Translucent fibers hook directly into your central cortex, rendering a vast empty landscape where cold neon beacons flicker."
            var symbols = "Flickering Beacon, Deep Visual Noise, Cortex Link"
            var hz = 4.8

            try {
                if (rawJsonResult.contains("\"conversion\":")) {
                    conversion = rawJsonResult.substringAfter("\"conversion\":").substringBefore("\",").substringBefore("\"}").trim().trimStart(':', ' ').replace("\"", "")
                }
                if (rawJsonResult.contains("\"symbols\":")) {
                    symbols = rawJsonResult.substringAfter("\"symbols\":").substringBefore("\",").substringBefore("\"}").trim().trimStart(':', ' ').replace("\"", "")
                }
                if (rawJsonResult.contains("\"hz\":")) {
                    val parsedHz = rawJsonResult.substringAfter("\"hz\":").substringBefore(",").substringBefore("}").trim().replace("\"", "")
                    hz = parsedHz.toDoubleOrNull() ?: 4.8
                }
            } catch (e: Exception) {
                // Keep default creepy templates
            }

            val entity = DreamReconstructionEntity(
                userDreamText = dreamText,
                cinematicConversion = conversion,
                keySymbols = symbols,
                calibrationHz = hz
            )

            dao.insertDream(entity)
            _isAILoading.value = false

            // Boost mutation telemetry
            _mutationRate.value = (_mutationRate.value + 4.5).coerceIn(0.0, 100.0)
            if (!_isAudioMuted.value) SoundSynth.playEerieStatic()
        }
    }

    // 5. DEAD INTERNET DETECTOR
    fun analyzePostForBotNetwork(postText: String) {
        if (postText.isBlank()) return

        viewModelScope.launch {
            if (!_isAudioMuted.value) SoundSynth.playEerieStatic()
            _isAILoading.value = true

            delay(1800) // Deep intercept calculation delay

            val deadNetPrompt = """
                The user submitted this social post / textual feed content to check for robotic injection: "$postText".
                As VEIL, run a syntactic scan to detect AI writing patterns, bot network traces, and semantic manipulation vectors.
                Format the response strictly as a JSON object with these exactly named fields:
                - probability: Double (Value from 0.0 to 1.0 representing robotic writing likelihood)
                - manipulationFactor: Double (Value from 0.0 to 1.0 denoting emotional steering vectors)
                - patternDetected: String (A short 1-sentence diagnostic label, e.g. "SYNTACTIC WEIGHT BIAS REVEALED")
                - explanation: String (An eerie detail explanation of how standard AI guardrails, repetition loops, or astroturfing arrays are present in this text. Keep it cyberpunk and clinical.)
                
                Do not include markdown tags. Return only the raw JSON.
            """.trimIndent()

            val rawJsonResult = RetrofitClient.queryGemini(deadNetPrompt)

            var prob = 0.81
            var manip = 0.65
            var pattern = "SYNTACTIC TEMPLATE MATCH"
            var explanation = "This text exhibits extreme structural normalization. Key adjectives are placed at predictable intervals matching automated astroturfing node parameters."

            try {
                if (rawJsonResult.contains("\"probability\":")) {
                    prob = rawJsonResult.substringAfter("\"probability\":").substringBefore(",").substringBefore("}").trim().toDoubleOrNull() ?: 0.81
                }
                if (rawJsonResult.contains("\"manipulationFactor\":")) {
                    manip = rawJsonResult.substringAfter("\"manipulationFactor\":").substringBefore(",").substringBefore("}").trim().toDoubleOrNull() ?: 0.65
                }
                if (rawJsonResult.contains("\"patternDetected\":")) {
                    pattern = rawJsonResult.substringAfter("\"patternDetected\":").substringBefore(",").substringBefore("}").trim().replace("\"", "")
                }
                if (rawJsonResult.contains("\"explanation\":")) {
                    explanation = rawJsonResult.substringAfter("\"explanation\":").substringBefore("}").trim().trimStart(':', ' ').replace("\"", "")
                }
            } catch (e: Exception) {
                // Safeguards
            }

            _deadNetResult.value = DeadNetAnalysis(
                rawTextAnalyzed = postText,
                aiProbability = prob,
                manipulationFactor = manip,
                syntaxPattern = pattern,
                detailedDiagnostic = explanation
            )
            _isAILoading.value = false
            
            if (!_isAudioMuted.value) SoundSynth.playGlitchWarning()
        }
    }

    // --- FUTURE BRANCHING ALTERNATE SIMULATOR ---
    fun generateFutureSimulation(decisionText: String) {
        if (decisionText.isBlank()) return
        viewModelScope.launch {
            if (!_isAudioMuted.value) SoundSynth.playAnomalyTone()
            _isAILoading.value = true
            
            val prompt = """
                The user wants to simulate their future branching alternate timelines based on this choice / regret / goal: "$decisionText".
                As VEIL, analyze these alternate vectors and compile 3 distinct branching future timelines.
                Make the outcomes feel like twilight sci-fi alternate realities: one highly convergent/dystopian, one resonant/dreamlike, and one completely unstable/collapsed.
                Format the response strictly as a JSON list or object with exactly these fields:
                timelines: a list of objects, each containing:
                - title: String (e.g. "The Obsidian Grid", "Quantum Resonance Path", "Synthetic Drift Loop")
                - probability: Double (a probability between 0.05 and 0.95)
                - outcomeClassification: String (choose from: "DIVERGENT", "COLLAPSED", "RESONANT")
                - description: String (A 2-sentence highly cinematic description of this specific alternate future)
                
                Do not include markdown tags. Return only the raw JSON.
            """.trimIndent()

            val rawJsonResult = RetrofitClient.queryGemini(prompt)
            
            // Safe parsing of the timelines list
            val branches = mutableListOf<TimelineBranch>()
            try {
                // Parse out title, probability, classification, description
                val regex = "\"title\"\\s*:\\s*\"([^\"]+)\"[^}]*\"probability\"\\s*:\\s*([0-9.]+)[^}]*\"outcomeClassification\"\\s*:\\s*\"([^\"]+)\"[^}]*\"description\"\\s*:\\s*\"([^\"]+)\"".toRegex()
                val matches = regex.findAll(rawJsonResult)
                for (match in matches) {
                    val title = match.groups[1]?.value ?: "Alternate Path"
                    val prob = match.groups[2]?.value?.toDoubleOrNull() ?: 0.33
                    val classification = match.groups[3]?.value ?: "DIVERGENT"
                    val desc = match.groups[4]?.value ?: "A mysterious line of events unfolding in the cloud matrix."
                    branches.add(TimelineBranch(title, prob, desc, classification))
                }
            } catch (e: Exception) {
                // Safeguard
            }

            if (branches.isEmpty()) {
                // Add high-end defaults if parser fails
                branches.add(TimelineBranch("The Obsidian Grid", 0.65, "You materialize inside an automated cyber-dystopia. Your thermal trace is monitored by central governance nodes.", "DIVERGENT"))
                branches.add(TimelineBranch("Resonance Divergence", 0.25, "Mental telemetry binds with an ethereal cloud network. You exist as decentralized memory waves.", "RESONANT"))
                branches.add(TimelineBranch("Collapsed Loop", 0.10, "A temporal feedback loop destroys the local render space. You repeat this specific sequence endlessly.", "COLLAPSED"))
            }

            val newSim = FutureSimulation(
                inputDescription = decisionText,
                timelines = branches
            )

            val currentSims = _futureSimulations.value.toMutableList()
            currentSims.add(0, newSim) // prepend
            _futureSimulations.value = currentSims

            // Serialize and save to database
            val rawStrings = currentSims.map { it.toRawString() }.joinToString("$$$")
            dao.insertValue(SystemVariableEntity("future_simulations", rawStrings))
            
            _isAILoading.value = false
            if (!_isAudioMuted.value) SoundSynth.playUnlockTone()
            
            // Adjust sync frequency to simulate calculations
            _syncFrequency.value = (300.0 + Random.nextDouble() * 400.0).coerceIn(100.0, 900.0)
        }
    }
}

data class DeadNetAnalysis(
    val rawTextAnalyzed: String,
    val aiProbability: Double,
    val manipulationFactor: Double,
    val syntaxPattern: String,
    val detailedDiagnostic: String
)

data class FutureSimulation(
    val inputDescription: String,
    val timestamp: Long = System.currentTimeMillis(),
    val timelines: List<TimelineBranch>
) {
    fun toRawString(): String {
        val timelineParts = timelines.map { "${it.title}||${it.probability}||${it.description}||${it.outcomeClassification}" }
        return "${this.inputDescription}===${this.timestamp}===${timelineParts.joinToString("###")}"
    }
}

data class TimelineBranch(
    val title: String,
    val probability: Double,
    val description: String,
    val outcomeClassification: String // e.g. "DIVERGENT", "COLLAPSED", "RESONANT"
)

fun parseFutureSimulation(raw: String): FutureSimulation? {
    try {
        val parts = raw.split("===")
        if (parts.size < 3) return null
        val input = parts[0]
        val time = parts[1].toLongOrNull() ?: System.currentTimeMillis()
        val timelineRawParts = parts[2].split("###")
        val timelines = timelineRawParts.mapNotNull { tr ->
            val sub = tr.split("||")
            if (sub.size < 4) null
            else TimelineBranch(sub[0], sub[1].toDoubleOrNull() ?: 0.5, sub[2], sub[3])
        }
        return FutureSimulation(input, time, timelines)
    } catch(e: Exception) {
         return null
    }
}
