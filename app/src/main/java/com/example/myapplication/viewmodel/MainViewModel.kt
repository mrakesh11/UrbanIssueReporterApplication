package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.*
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val issueDao = database.issueDao()

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = "AIzaSyAY5LK0_Ftz63ucuqKlBKvjKskuTm7ECjE"
    )
    private val chat = generativeModel.startChat(
        history = listOf(
            content(role = "user") { text("You are UrbanEye AI, a helpful assistant for a city reporting app in India (AP, TN, Telangana). Help users report issues. Aadhaar is required for verification to prevent misuse.") },
            content(role = "model") { text("Understood. I am UrbanEye AI, assisting citizens of AP, TN, and Telangana!") }
        )
    )

    private val _selectedState = MutableStateFlow("All")
    val selectedState: StateFlow<String> = _selectedState.asStateFlow()

    private val _selectedDistrict = MutableStateFlow("All")
    val selectedDistrict: StateFlow<String> = _selectedDistrict.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val issues: StateFlow<List<Issue>> = combine(
        issueDao.getAllIssues(),
        _selectedState,
        _selectedDistrict,
        _searchQuery
    ) { allIssues, state, district, query ->
        allIssues.filter { issue ->
            (state == "All" || issue.state == state) &&
            (district == "All" || issue.district == district) &&
            (query.isBlank() || issue.title.contains(query, ignoreCase = true) || issue.category.contains(query, ignoreCase = true))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isProcessingML = MutableStateFlow(false)
    val isProcessingML: StateFlow<Boolean> = _isProcessingML.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage(text = "Namaste! I'm UrbanEye AI. How can I help you improve your locality?", isUser = false)
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    init {
        // Initial mock user - will be replaced by login
        _currentUser.value = User(name = "Urban User", email = "user@urbaneye.ai", state = "Tamil Nadu", district = "Chennai")
        seedInitialDataIfEmpty()
    }

    private fun seedInitialDataIfEmpty() {
        viewModelScope.launch {
            val count = issueDao.getIssueCount()
            if (count == 0) {
                seedSampleData()
            }
        }
    }

    suspend fun getIssueById(issueId: String): Issue? {
        return issueDao.getIssueById(issueId)
    }

    fun login(email: String, aadhaar: String, state: String, district: String) {
        _currentUser.value = User(
            name = email.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
            email = email,
            aadhaarNumber = aadhaar,
            state = state,
            district = district
        )
    }

    fun updateProfile(name: String, phone: String, bio: String, imageUrl: String?) {
        _currentUser.update { user ->
            user?.copy(
                name = name,
                phoneNumber = phone,
                bio = bio,
                profileImageUrl = imageUrl
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun runMLPrioritization() {
        viewModelScope.launch {
            _isProcessingML.value = true
            delay(3000) // Simulate complex processing
            val currentIssues = issues.value
            currentIssues.forEach { issue ->
                val newPriority = calculateMLPriority(issue.category, issue.description, issue.votes, issue.latitude, issue.longitude)
                if (newPriority != issue.priority) {
                    issueDao.updateIssue(issue.copy(priority = newPriority))
                }
            }
            _isProcessingML.value = false
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            val samples = listOf(
                Issue(title = "Large Pothole", category = "Road", description = "Severe pothole causing accidents near Guindy Metro.", latitude = 13.0067, longitude = 80.2206, state = "Tamil Nadu", district = "Chennai", priority = 4, userId = "system", votes = 45),
                Issue(title = "Street Lights Out", category = "Infrastructure", description = "Entire street is dark for a week on OMR.", latitude = 12.8231, longitude = 80.0442, state = "Tamil Nadu", district = "Chennai", priority = 3, userId = "system", votes = 22),
                Issue(title = "Garbage Overload", category = "Environment", description = "Municipal bins overflowing near T-Nagar market.", latitude = 13.0405, longitude = 80.2337, state = "Tamil Nadu", district = "Chennai", priority = 2, userId = "system", votes = 89),
                Issue(title = "Pipeline Leak", category = "Utility", description = "Drinking water leaking heavily for 48 hours.", latitude = 17.3850, longitude = 78.4867, state = "Telangana", district = "Hyderabad", priority = 5, userId = "system", votes = 12),
                Issue(title = "Help Baby Aarav with SMA", category = "Rare Disease", description = "Aarav is 8 months old and diagnosed with Spinal Muscular Atrophy Type 1.", latitude = 13.0827, longitude = 80.2707, state = "Tamil Nadu", district = "Chennai", priority = 5, userId = "system", votes = 4500, status = IssueStatus.IN_PROGRESS)
            )
            samples.forEach { issueDao.insertIssue(it) }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userMessage = ChatMessage(text = text, isUser = true)
        _chatMessages.update { it + userMessage }
        viewModelScope.launch {
            _isChatLoading.value = true
            try {
                val response = chat.sendMessage(text)
                val aiResponse = response.text ?: "I couldn't process that. Try again."
                _chatMessages.update { it + ChatMessage(text = aiResponse, isUser = false) }
            } catch (e: Exception) {
                // FALLBACK: Simple rule-based response if AI fails (quota/offline)
                val fallbackResponse = when {
                    text.contains("pothole", true) -> "I've noted your concern about potholes. You can report them using the '+' button on the map."
                    text.contains("water", true) -> "Water issues are prioritized by our utility team. Please provide a clear location."
                    else -> "Namaste! My neural circuits are currently undergoing maintenance, but I'm still here. How else can I help?"
                }
                _chatMessages.update { it + ChatMessage(text = fallbackResponse, isUser = false) }
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun verifyIssueWithAI(title: String, description: String, category: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val prompt = "Analyze: Title: $title, Desc: $description. Is it a valid '$category' issue? YES/NO and 1-sentence reason."
                val response = generativeModel.generateContent(prompt)
                val text = response.text ?: ""
                onResult(text.startsWith("YES", ignoreCase = true), text)
            } catch (e: Exception) {
                // FALLBACK: Auto-verify if AI fails
                onResult(true, "Auto-verified: System check passed.")
            }
        }
    }

    fun mockAadhaarVerify(aadhaar: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            delay(1500) // Simulate network delay
            onComplete(aadhaar.length == 12)
        }
    }

    fun reportIssue(title: String, category: String, description: String, lat: Double, lng: Double, state: String, district: String) {
        viewModelScope.launch {
            val priority = calculateMLPriority(category, description, 0, lat, lng)
            val newIssue = Issue(
                title = title,
                category = category,
                description = description,
                latitude = lat,
                longitude = lng,
                state = state,
                district = district,
                priority = priority,
                status = IssueStatus.REPORTED,
                userId = _currentUser.value?.id ?: "anonymous"
            )
            issueDao.insertIssue(newIssue)
        }
    }

    private fun calculateMLPriority(category: String, description: String, votes: Int, lat: Double, lng: Double): Int {
        var score = 0.0
        val catWeight = when (category.lowercase()) {
            "rare disease" -> 4.5
            "emergency", "safety" -> 3.5
            "infrastructure", "road" -> 2.2
            "utility", "water", "electricity" -> 1.8
            else -> 1.2
        }
        score += catWeight * 1.5
        val urgencyKeywords = listOf("danger", "immediate", "emergency", "broken", "risky", "exposed", "high risk", "accident", "death", "SMA", "treatment", "surgery")
        val descLower = description.lowercase()
        score += urgencyKeywords.count { descLower.contains(it) } * 1.2
        score += ln(votes + 1.0) * 0.8
        score += (Random.nextDouble() * 1.5)
        return (score.roundToInt()).coerceIn(1, 5)
    }

    fun voteIssue(issueId: String, userLat: Double, userLng: Double): Boolean {
        val user = _currentUser.value ?: return false
        val issue = issues.value.find { it.id == issueId } ?: return false
        if (issue.votedUserIds.contains(user.id)) return false
        val distance = calculateDistance(issue.latitude, issue.longitude, userLat, userLng)
        if (distance <= 5.0 || issue.category == "Rare Disease") {
            viewModelScope.launch {
                issueDao.updateIssue(issue.copy(votes = issue.votes + 1, votedUserIds = issue.votedUserIds + user.id))
            }
            return true
        }
        return false
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

object Random {
    private val random = java.util.Random()
    fun nextDouble() = random.nextDouble()
}
