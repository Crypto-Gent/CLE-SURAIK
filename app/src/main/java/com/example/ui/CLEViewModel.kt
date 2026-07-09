package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CLEViewModel(private val repository: CLERepository) : ViewModel() {
    private val TAG = "CLEViewModel"

    // Subject Areas Constants
    val subjectAreas = listOf(
        "Criminal Law",
        "Law Enforcement",
        "Crime Investigation",
        "Forensic Science",
        "Corrections",
        "Criminology"
    )

    // Current Selected Subject Area for filtering
    private val _selectedSubject = MutableStateFlow("Criminal Law")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    // Handouts & Questions from DB
    val handouts: StateFlow<List<Handout>> = repository.allHandouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val questions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizStats: StateFlow<QuizStats?> = repository.quizStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuizStats())

    // Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    val forumPosts: StateFlow<List<ForumPost>> = repository.allForumPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredForumPosts: StateFlow<List<ForumPost>> = combine(forumPosts, _selectedSubject, _searchQuery) { list, subject, query ->
        list.filter { 
            (it.subjectArea.equals("General", ignoreCase = true) || it.subjectArea.equals(subject, ignoreCase = true)) &&
            (query.isBlank() || 
             it.messageText.contains(query, ignoreCase = true) || 
             it.username.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered lists based on selected subject AND search query
    val filteredHandouts: StateFlow<List<Handout>> = combine(handouts, _selectedSubject, _searchQuery) { list, subject, query ->
        list.filter { 
            it.subjectArea.equals(subject, ignoreCase = true) &&
            (query.isBlank() || 
             it.title.contains(query, ignoreCase = true) || 
             it.content.contains(query, ignoreCase = true) ||
             it.subTopic.contains(query, ignoreCase = true))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredQuestions: StateFlow<List<Question>> = combine(questions, _selectedSubject, _searchQuery) { list, subject, query ->
        val filtered = list.filter { 
            it.subjectArea.equals(subject, ignoreCase = true) &&
            (query.isBlank() || 
             it.questionText.contains(query, ignoreCase = true) || 
             it.explanation.contains(query, ignoreCase = true) ||
             it.optionA.contains(query, ignoreCase = true) ||
             it.optionB.contains(query, ignoreCase = true) ||
             it.optionC.contains(query, ignoreCase = true) ||
             it.optionD.contains(query, ignoreCase = true))
        }
        if (shouldShuffle.value) filtered.shuffled() else filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Global Search flows across all topics
    val globalSearchHandouts: StateFlow<List<Handout>> = combine(handouts, _searchQuery) { list, query ->
        if (query.isBlank()) emptyList()
        else list.filter {
            it.title.contains(query, ignoreCase = true) || 
            it.content.contains(query, ignoreCase = true) ||
            it.subTopic.contains(query, ignoreCase = true) ||
            it.subjectArea.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalSearchQuestions: StateFlow<List<Question>> = combine(questions, _searchQuery) { list, query ->
        if (query.isBlank()) emptyList()
        else list.filter {
            it.questionText.contains(query, ignoreCase = true) || 
            it.explanation.contains(query, ignoreCase = true) ||
            it.optionA.contains(query, ignoreCase = true) ||
            it.optionB.contains(query, ignoreCase = true) ||
            it.optionC.contains(query, ignoreCase = true) ||
            it.optionD.contains(query, ignoreCase = true) ||
            it.subjectArea.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Study Plan Items Flow
    val studyPlanItems: StateFlow<List<StudyPlanItem>> = repository.allStudyPlanItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Toggle a study plan item's completion status
    fun toggleStudyPlanItem(id: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.updateStudyPlanCompletion(id, completed)
        }
    }

    // Add a custom study plan item
    fun addCustomStudyPlanItem(subject: String, title: String, description: String) {
        viewModelScope.launch {
            repository.insertStudyPlanItem(
                StudyPlanItem(
                    dayName = "Custom Task",
                    subjectArea = subject,
                    topicTitle = title,
                    taskDescription = description,
                    isCompleted = false,
                    isCustom = true
                )
            )
        }
    }

    // Delete a study plan item (mostly for custom ones, but can be any)
    fun deleteStudyPlanItem(id: Int) {
        viewModelScope.launch {
            repository.deleteStudyPlanItem(id)
        }
    }

    // Reset study plan completion for all standard tasks and delete custom tasks
    fun resetStudyPlan() {
        viewModelScope.launch {
            studyPlanItems.value.forEach { item ->
                if (item.isCustom) {
                    repository.deleteStudyPlanItem(item.id)
                } else if (item.isCompleted) {
                    repository.updateStudyPlanCompletion(item.id, false)
                }
            }
        }
    }

    // Quiz Navigation & Interaction State
    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<String?>(null)
    val selectedOption: StateFlow<String?> = _selectedOption.asStateFlow()

    private val _answerSubmitted = MutableStateFlow(false)
    val answerSubmitted: StateFlow<Boolean> = _answerSubmitted.asStateFlow()

    val shouldShuffle = MutableStateFlow(false)

    // File Uploading & Gemini Extraction States
    private val _uploading = MutableStateFlow(false)
    val uploading: StateFlow<Boolean> = _uploading.asStateFlow()

    private val _uploadError = MutableStateFlow<String?>(null)
    val uploadError: StateFlow<String?> = _uploadError.asStateFlow()

    private val _uploadSuccess = MutableStateFlow(false)
    val uploadSuccess: StateFlow<Boolean> = _uploadSuccess.asStateFlow()

    // Set selected subject tab
    fun setSubject(subject: String) {
        _selectedSubject.value = subject
        resetQuizState()
    }

    // Shuffle questions
    fun toggleShuffle(shuffle: Boolean) {
        shouldShuffle.value = shuffle
        resetQuizState()
    }

    // Selected option during quiz
    fun selectOption(option: String) {
        if (!_answerSubmitted.value) {
            _selectedOption.value = option
        }
    }

    // Submit answer and update statistics
    fun submitAnswer(question: Question) {
        if (_answerSubmitted.value || _selectedOption.value == null) return

        _answerSubmitted.value = true
        val isCorrect = _selectedOption.value == question.correctOption

        viewModelScope.launch {
            val currentStats = quizStats.value ?: QuizStats()
            val newStats = QuizStats(
                id = 1,
                correctCount = currentStats.correctCount + (if (isCorrect) 1 else 0),
                totalAnswered = currentStats.totalAnswered + 1
            )
            repository.updateQuizStats(newStats)
        }
    }

    // Move to next quiz question
    fun nextQuestion(maxQuestions: Int) {
        if (_currentQuestionIndex.value < maxQuestions - 1) {
            _currentQuestionIndex.value += 1
            _selectedOption.value = null
            _answerSubmitted.value = false
        }
    }

    // Previous question
    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
            _selectedOption.value = null
            _answerSubmitted.value = false
        }
    }

    // Reset current quiz progress
    fun resetQuizState() {
        _currentQuestionIndex.value = 0
        _selectedOption.value = null
        _answerSubmitted.value = false
    }

    // Reset scoring stats in database
    fun resetStats() {
        viewModelScope.launch {
            repository.resetQuizStats()
            resetQuizState()
        }
    }

    // Clear all questions from DB (allows custom content loading)
    fun clearAllQuestions() {
        viewModelScope.launch {
            repository.clearAllQuestions()
            resetQuizState()
        }
    }

    // Clear all handouts from DB
    fun clearAllHandouts() {
        viewModelScope.launch {
            repository.clearAllHandouts()
        }
    }

    // Handle uploaded file (PDF / text) for handouts extraction
    fun uploadHandoutFile(
        context: Context,
        uri: Uri?,
        plainText: String? = null,
        overrideSubject: String? = null,
        overrideSubTopic: String? = null
    ) {
        viewModelScope.launch {
            _uploading.value = true
            _uploadError.value = null
            _uploadSuccess.value = false
            try {
                val extracted = GeminiClient.extractHandouts(
                    context = context,
                    fileUri = uri,
                    plainTextContent = plainText,
                    overrideSubject = overrideSubject,
                    overrideSubTopic = overrideSubTopic
                )
                if (extracted.isNotEmpty()) {
                    repository.insertHandouts(extracted)
                    _uploadSuccess.value = true
                } else {
                    _uploadError.value = "No handouts could be extracted from the document."
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to extract handouts: ${e.message}", e)
                _uploadError.value = e.localizedMessage ?: "Failed to parse document. Ensure the API key is active."
            } finally {
                _uploading.value = false
            }
        }
    }

    // Handle uploaded file (PDF / text) for questions extraction
    fun uploadQuestionsFile(
        context: Context,
        uri: Uri?,
        plainTextContent: String? = null,
        overrideSubject: String? = null,
        overrideSubTopic: String? = null
    ) {
        viewModelScope.launch {
            _uploading.value = true
            _uploadError.value = null
            _uploadSuccess.value = false
            try {
                val extracted = GeminiClient.extractQuestions(
                    context = context,
                    fileUri = uri,
                    plainTextContent = plainTextContent,
                    overrideSubject = overrideSubject,
                    overrideSubTopic = overrideSubTopic
                )
                if (extracted.isNotEmpty()) {
                    repository.insertQuestions(extracted)
                    _uploadSuccess.value = true
                    resetQuizState()
                } else {
                    _uploadError.value = "No questions could be extracted from the document."
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to extract questions: ${e.message}", e)
                _uploadError.value = e.localizedMessage ?: "Failed to parse questions. Check file structure and API key."
            } finally {
                _uploading.value = false
            }
        }
    }

    fun dismissUploadStatus() {
        _uploadError.value = null
        _uploadSuccess.value = false
    }

    // Post a message to our local study forum
    fun sendForumPost(subjectArea: String, messageText: String) {
        if (messageText.isBlank()) return
        viewModelScope.launch {
            // 1. Insert user's post
            val userPost = ForumPost(
                subjectArea = subjectArea,
                username = "Jayhad Inog Suraik (You)",
                avatarColor = 0xFF1B365D.toInt(), // NavyBlue
                messageText = messageText.trim(),
                isUser = true
            )
            repository.insertForumPost(userPost)

            // 2. Schedule a simulated peer reply after a short delay
            kotlinx.coroutines.delay(1200)

            // List of realistic study buddies
            val peers = listOf(
                Pair("Enzo_Crim", "Criminology student from Manila"),
                Pair("Sgt_Cardo", "Active patrolman reviewing for promotional exams"),
                Pair("Dalisay_Reviewer", "Top-performing criminology student"),
                Pair("Future_Patrolman", "Passionate Board Reviewer"),
                Pair("Ma'am_Reyes", "Criminology Instructor & licensed forensic specialist")
            )
            val colors = listOf(
                0xFF2196F3.toInt(), // Light Blue
                0xFF4CAF50.toInt(), // Green
                0xFF9C27B0.toInt(), // Purple
                0xFFFF9800.toInt(), // Orange
                0xFFE91E63.toInt()  // Pink
            )

            val randomIndex = (peers.indices).random()
            val (peerName, peerRole) = peers[randomIndex]
            val peerColor = colors[randomIndex]

            // Call Gemini to get reply, or fallback to offline templates
            val replyText = GeminiClient.getPeerReply(
                subjectArea = subjectArea,
                userMessage = messageText,
                peerName = peerName,
                peerRole = peerRole
            )

            val peerPost = ForumPost(
                subjectArea = subjectArea,
                username = peerName,
                avatarColor = peerColor,
                messageText = replyText,
                isUser = false
            )
            repository.insertForumPost(peerPost)
        }
    }

    // Post a custom board question to the community forum
    fun sendForumQuestion(
        subjectArea: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: String,
        explanation: String
    ) {
        if (questionText.isBlank()) return
        viewModelScope.launch {
            val userQuestion = ForumPost(
                subjectArea = subjectArea,
                username = "Jayhad Inog Suraik (You)",
                avatarColor = 0xFF1B365D.toInt(), // NavyBlue
                messageText = questionText.trim(),
                isUser = true,
                isQuestion = true,
                optionA = optionA.trim(),
                optionB = optionB.trim(),
                optionC = optionC.trim(),
                optionD = optionD.trim(),
                correctOption = correctOption,
                explanation = explanation.trim()
            )
            repository.insertForumPost(userQuestion)

            // Simulate a classmate attempting to answer after 2 seconds
            kotlinx.coroutines.delay(2000)

            val peers = listOf(
                Pair("Enzo_Crim", "Criminology student from Manila"),
                Pair("Sgt_Cardo", "Active patrolman reviewing for promotional exams"),
                Pair("Dalisay_Reviewer", "Top-performing criminology student"),
                Pair("Future_Patrolman", "Passionate Board Reviewer"),
                Pair("Ma'am_Reyes", "Criminology Instructor & licensed forensic specialist")
            )
            val colors = listOf(
                0xFF2196F3.toInt(), // Light Blue
                0xFF4CAF50.toInt(), // Green
                0xFF9C27B0.toInt(), // Purple
                0xFFFF9800.toInt(), // Orange
                0xFFE91E63.toInt()  // Pink
            )

            val randomIndex = (peers.indices).random()
            val (peerName, peerRole) = peers[randomIndex]
            val peerColor = colors[randomIndex]

            // 70% chance they get it right, 30% they make a guess
            val isCorrectGuess = Math.random() < 0.70
            val peerChoice = if (isCorrectGuess) correctOption else listOf("A", "B", "C", "D").filter { it != correctOption }.random()
            val optionContent = when (peerChoice) {
                "A" -> optionA
                "B" -> optionB
                "C" -> optionC
                else -> optionD
            }

            val replyText = if (isCorrectGuess) {
                "Wow, excellent practice question, Sir Jayhad! I choose Option $peerChoice: '$optionContent'. Under our $subjectArea syllabus, this is a very high-yield board concept!"
            } else {
                "Ah! Is it Option $peerChoice: '$optionContent'? I might be wrong but that's my guess. Thanks for posting this!"
            }

            val peerPost = ForumPost(
                subjectArea = subjectArea,
                username = peerName,
                avatarColor = peerColor,
                messageText = replyText,
                isUser = false
            )
            repository.insertForumPost(peerPost)
        }
    }

    // Answer a question posted in the study forum
    fun answerForumQuestion(post: ForumPost, selectedOption: String) {
        viewModelScope.launch {
            val updatedPost = post.copy(selectedOptionByUser = selectedOption)
            repository.insertForumPost(updatedPost)
        }
    }

    // Clean up or reset the forum
    fun clearAllForumPosts() {
        viewModelScope.launch {
            repository.clearAllForumPosts()
        }
    }
}

// ViewModel factory to support Repository constructor injection
class CLEViewModelFactory(private val repository: CLERepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CLEViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CLEViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
