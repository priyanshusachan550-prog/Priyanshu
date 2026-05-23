package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KingdomDatabase
import com.example.data.local.StudyMaterial
import com.example.data.repository.LiveClass
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIdx: Int,
    val explanation: String
)

data class LiveChatMessage(
    val id: String,
    val sender: String,
    val message: String,
    val role: String, // "STUDENT" | "MODERATOR" | "TEACHER"
    val timestamp: String
)

class KingdomViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudyRepository
    private val _selectedClass = MutableStateFlow(10) // Default to Class 10
    val selectedClass: StateFlow<Int> = _selectedClass.asStateFlow()

    private val _selectedSubject = MutableStateFlow("All")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    fun toggleOfflineMode() {
        _isOfflineMode.value = !_isOfflineMode.value
    }

    // Download state trackers
    private val _downloadsInProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadsInProgress: StateFlow<Map<String, Float>> = _downloadsInProgress.asStateFlow()

    // Live chat active stream
    private val _liveChatFlow = MutableStateFlow<List<LiveChatMessage>>(emptyList())
    val liveChatFlow: StateFlow<List<LiveChatMessage>> = _liveChatFlow.asStateFlow()

    // Active screen navigation overlay states
    private val _activeVideo = MutableStateFlow<StudyMaterial?>(null)
    val activeVideo: StateFlow<StudyMaterial?> = _activeVideo.asStateFlow()

    private val _videoPlaybackTime = MutableStateFlow(0f)
    val videoPlaybackTime: StateFlow<Float> = _videoPlaybackTime.asStateFlow()

    private val _quizTriggered = MutableStateFlow<QuizQuestion?>(null)
    val quizTriggered: StateFlow<QuizQuestion?> = _quizTriggered.asStateFlow()

    private val _quizSuccess = MutableStateFlow<Boolean?>(null) // null = unanswered, true = correct, false = incorrect
    val quizSuccess: StateFlow<Boolean?> = _quizSuccess.asStateFlow()

    private val _conceptCoins = MutableStateFlow(120) // gamified gamification count
    val conceptCoins: StateFlow<Int> = _conceptCoins.asStateFlow()

    private val _activeLiveClass = MutableStateFlow<LiveClass?>(null)
    val activeLiveClass: StateFlow<LiveClass?> = _activeLiveClass.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isMockQuizActive = MutableStateFlow(false)

    init {
        val database = KingdomDatabase.getDatabase(application)
        repository = StudyRepository(database.studyMaterialDao())
        
        viewModelScope.launch {
            repository.checkInits()
        }
    }

    val materials: StateFlow<List<StudyMaterial>> = repository.allMaterials
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val savedMaterials: StateFlow<List<StudyMaterial>> = repository.savedMaterials
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val liveClasses: List<LiveClass> = repository.getLiveClasses()

    fun selectClass(classLevel: Int) {
        _selectedClass.value = classLevel
    }

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSavedState(materialId: String, isAlreadySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaved(materialId, !isAlreadySaved)
        }
    }

    private val activeDownloadJobs = mutableMapOf<String, Job>()

    fun startDownload(materialId: String) {
        if (activeDownloadJobs.containsKey(materialId)) return

        val job = viewModelScope.launch {
            repository.simulateDownload(materialId) { progress ->
                _downloadsInProgress.update { current ->
                    current + (materialId to progress)
                }
            }
            // Once complete, remove progress indicator tracker
            _downloadsInProgress.update { current ->
                current - materialId
            }
            activeDownloadJobs.remove(materialId)
        }
        activeDownloadJobs[materialId] = job
    }

    fun removeDownload(materialId: String) {
        viewModelScope.launch {
            repository.deleteDownload(materialId)
            _downloadsInProgress.update { current ->
                current - materialId
            }
        }
    }

    fun setActiveVideo(video: StudyMaterial?) {
        _activeVideo.value = video
        _videoPlaybackTime.value = 0f
        _quizTriggered.value = null
        _quizSuccess.value = null
        _isMockQuizActive.value = false
    }

    fun advancePlayback(progressSec: Float) {
        _videoPlaybackTime.value = progressSec
        
        // At specific visual seconds, trigger interactive quizzes
        if (progressSec >= 5.0f && !_isMockQuizActive.value && _quizTriggered.value == null) {
            _isMockQuizActive.value = true
            val quiz = getQuizForVideo(_activeVideo.value?.id ?: "")
            _quizTriggered.value = quiz
        }
    }

    fun submitQuizAnswer(selectedIdx: Int) {
        val quiz = _quizTriggered.value ?: return
        if (selectedIdx == quiz.correctIdx) {
            _quizSuccess.value = true
            _conceptCoins.update { count -> count + 50 } // Reward 50 coins for conceptual retention!
        } else {
            _quizSuccess.value = false
        }
    }

    fun resetQuiz() {
        _quizTriggered.value = null
        _quizSuccess.value = null
        _isMockQuizActive.value = false
    }

    // Live Classes operations
    fun startLiveClassSession(liveClass: LiveClass) {
        _activeLiveClass.value = liveClass
        _liveChatFlow.value = listOf(
            LiveChatMessage("c-1", "System", "Welcome to Concept KingDom Live Masterclass Room! Please ask doubts constructively.", "MODERATOR", "11:00 AM"),
            LiveChatMessage("c-2", liveClass.tutor, "Hello students! Welcome to today's topic. We starting in 1 min. Grab your notebooks!", "TEACHER", "11:01 AM")
        )
        // Launch a coroutine to mock user comments arriving periodically
        startLiveCommentsSim()
    }

    fun sendLiveComment(text: String, senderEmail: String) {
        val userNick = senderEmail.substringBefore("@")
        val newMsg = LiveChatMessage(
            id = "user-${System.currentTimeMillis()}",
            sender = userNick,
            message = text,
            role = "STUDENT",
            timestamp = "Just Now"
        )
        _liveChatFlow.update { list -> list + newMsg }
    }

    fun exitLiveClass() {
        _activeLiveClass.value = null
        _liveChatFlow.value = emptyList()
        liveCommentJob?.cancel()
    }

    fun toggleMute() {
        _isMuted.update { !it }
    }

    private var liveCommentJob: Job? = null
    private fun startLiveCommentsSim() {
        liveCommentJob?.cancel()
        liveCommentJob = viewModelScope.launch {
            val templates = listOf(
                Pair("Rahul Sharma", "Sir, can you please repeat why we use Gauss Law instead of Coulomb law here?"),
                Pair("Ananya Gupta", "Wow, that 3D diagram makes electric flux so simple to retain!"),
                Pair("Priya S.", "This is extremely helpful for my Class 12 Boards. Thanks sir!"),
                Pair("Amit Patel", "Does the fringe width change if the whole setup is put under clean water?"),
                Pair("Rohan Deshmukh", "Ah! Because of refractive index decreasing the wavelength, correct?"),
                Pair("Sneha Rao", "Got it! Double distance means 4x less intensity."),
                Pair("Teacher Assistant", "Keep posting your doubts. I am compile-answering them in the doubts tab.")
            )
            var index = 0
            while (true) {
                delay(4000)
                val pair = templates[index % templates.size]
                val item = LiveChatMessage(
                    id = "sim-${System.currentTimeMillis()}",
                    sender = pair.first,
                    message = pair.second,
                    role = if (pair.first == "Teacher Assistant") "MODERATOR" else "STUDENT",
                    timestamp = "11:02 AM"
                )
                _liveChatFlow.update { list -> list + item }
                index++
            }
        }
    }

    private fun getQuizForVideo(videoId: String): QuizQuestion {
        return when {
            videoId.contains("optics") -> QuizQuestion(
                id = "quiz-optics",
                question = "In wave optics, if light travels from air into a medium of higher refractive index, what happens to its wavelength and frequency?",
                options = listOf(
                    "Wavelength decreases, screen frequency stays same",
                    "Wavelength increases, frequency increases",
                    "Wavelength stays same, frequency decreases",
                    "Both wavelength and frequency double"
                ),
                correctIdx = 0,
                explanation = "Since frequency is determined of the light source, it never changes when transitioning medium. However, velocity decreases so wavelength must decrease proportionally in denser media."
            )
            videoId.contains("matrix") -> QuizQuestion(
                id = "quiz-matrix",
                question = "If Matrix A is of order 2x3 and Matrix B is of order 3x4, what is the dimension of product AB?",
                options = listOf(
                    "3x3 Matrix",
                    "2x4 Matrix",
                    "Product AB cannot be computed",
                    "2x3 Matrix"
                ),
                correctIdx = 1,
                explanation = "For Matrix product AB to exist, the columns of A must equal the rows of B (both 3). The resultant matrix shape inherits outer bounds: rows of A (2) x columns of B (4)."
            )
            videoId.contains("heart") -> QuizQuestion(
                id = "quiz-heart",
                question = "Which valves prevent the backward flow of blood from arteries back into ventricles in the human heart?",
                options = listOf(
                    "Bicuspid valves",
                    "Tricuspid valves",
                    "Semilunar valves",
                    "Mitral Valves"
                ),
                correctIdx = 2,
                explanation = "Semilunar valves are located at the baselines of the pulmonary artery and aorta. They prevent venous backwash into ventricles during cardiac diastole."
            )
            else -> QuizQuestion(
                id = "quiz-general",
                question = "Learning retention is highest when you apply learned concepts to practice immediately. Are you enjoying Concept KingDom?",
                options = listOf(
                    "Yes, it makes study papers & videos extremely fun!",
                    "Absolutely, the live interactive whiteboard is super!",
                    "Yes, saving materials offline helps study anywhere!"
                ),
                correctIdx = 0,
                explanation = "We're glad to accompany you in your study kingdom!"
            )
        }
    }
}
