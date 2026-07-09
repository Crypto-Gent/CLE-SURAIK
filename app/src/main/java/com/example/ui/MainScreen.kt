package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Handout
import com.example.data.Question
import com.example.data.StudyPlanItem
import kotlinx.coroutines.launch

// Color Scheme Constants
val NavyPrimary = Color(0xFF1B365D)
val GoldAccent = Color(0xFFC5A059)
val SlateBackground = Color(0xFFF4F6F9)
val CardBorderColor = Color(0xFFE2E8F0)
val SoftGreen = Color(0xFF2E7D32)
val SoftRed = Color(0xFFC62828)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CLEViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Observe State Flows from ViewModel
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val handouts by viewModel.filteredHandouts.collectAsStateWithLifecycle()
    val totalHandoutsCount by viewModel.handouts.collectAsStateWithLifecycle()
    val questions by viewModel.filteredQuestions.collectAsStateWithLifecycle()
    val totalQuestionsCount by viewModel.questions.collectAsStateWithLifecycle()
    val quizStats by viewModel.quizStats.collectAsStateWithLifecycle()
    val forumPosts by viewModel.filteredForumPosts.collectAsStateWithLifecycle()

    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val answerSubmitted by viewModel.answerSubmitted.collectAsStateWithLifecycle()
    val shouldShuffle by viewModel.shouldShuffle.collectAsStateWithLifecycle()

    val uploading by viewModel.uploading.collectAsStateWithLifecycle()
    val uploadError by viewModel.uploadError.collectAsStateWithLifecycle()
    val uploadSuccess by viewModel.uploadSuccess.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    // UI Tab / Mode selector
    var activePanelMode by remember { mutableStateOf("STUDY") } // "STUDY" or "QUIZ"
    var showTeacherConsole by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cle_prep_logo),
                            contentDescription = "App Logo",
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Column {
                            Text(
                                text = "CLE PREP",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Simulator & Reviewer",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = { showTeacherConsole = true },
                        modifier = Modifier.testTag("teacher_console_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Upload Materials",
                            tint = GoldAccent
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Interactive Onboarding & Scoring Dashboard Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NavyPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Decorative ambient gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(NavyPrimary, Color(0xFF0F1E38))
                                )
                            )
                    )

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Pilipinas Criminology Exam Tracker",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Your License Awaits",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Prepared by Lead Reviewer Jayhad Inog Suraik",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Scoring and items statistics
                        val stats = quizStats ?: com.example.data.QuizStats()
                        val percentage = if (stats.totalAnswered > 0) {
                            (stats.correctCount.toFloat() / stats.totalAnswered * 100).toInt()
                        } else 0

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Accuracy Box
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0x1AFFFFFF)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "Overall Score", color = Color.LightGray, fontSize = 11.sp)
                                    Text(
                                        text = "${stats.correctCount} / ${stats.totalAnswered}",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$percentage% Accuracy",
                                        color = if (percentage >= 75) Color.Green else GoldAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Database totals Box
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = Color(0x1AFFFFFF)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = "Review Bank", color = Color.LightGray, fontSize = 11.sp)
                                    Text(
                                        text = "${totalQuestionsCount.size} Quiz Items",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${totalHandoutsCount.size} Study Handouts",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Light
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Score action buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { viewModel.toggleShuffle(!shouldShuffle) }
                            ) {
                                Checkbox(
                                    checked = shouldShuffle,
                                    onCheckedChange = { viewModel.toggleShuffle(it) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = GoldAccent,
                                        uncheckedColor = Color.White,
                                        checkmarkColor = NavyPrimary
                                    )
                                )
                                Text("Shuffle Questions", color = Color.White, fontSize = 12.sp)
                            }

                            TextButton(
                                onClick = { viewModel.resetStats() },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reset Stats",
                                    modifier = Modifier.size(16.dp),
                                    tint = GoldAccent
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset Score", color = GoldAccent, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 1.5 Search Input Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    viewModel.setSearchQuery(it)
                    if (it.isNotEmpty() && activePanelMode != "SEARCH") {
                        activePanelMode = "SEARCH"
                    }
                },
                placeholder = { 
                    Text(
                        text = "Search topics, laws, or keywords (e.g. RA 9165)...",
                        fontSize = 13.sp,
                        color = Color.Gray
                    ) 
                },
                leadingIcon = { 
                    Icon(
                        imageVector = Icons.Default.Search, 
                        contentDescription = "Search icon",
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    ) 
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Close, 
                                contentDescription = "Clear search query",
                                tint = Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("search_input"),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = GoldAccent,
                    unfocusedBorderColor = CardBorderColor
                )
            )

            // 2. Horizontal Scrolling Tab Row for the 6 Board Exam Areas
            Text(
                text = "BOARD EXAM SUBJECTS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            ScrollableTabRow(
                selectedTabIndex = viewModel.subjectAreas.indexOf(selectedSubject).coerceAtLeast(0),
                containerColor = Color.Transparent,
                contentColor = NavyPrimary,
                edgePadding = 16.dp,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[viewModel.subjectAreas.indexOf(selectedSubject).coerceAtLeast(0)]),
                        color = GoldAccent,
                        height = 3.dp
                    )
                }
            ) {
                viewModel.subjectAreas.forEach { area ->
                    val isSelected = area == selectedSubject
                    Tab(
                        selected = isSelected,
                        onClick = { viewModel.setSubject(area) },
                        text = {
                            Text(
                                text = area,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) NavyPrimary else Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Official 37 Subjects Syllabus Coverage Component
            SyllabusCoverageView(selectedArea = selectedSubject)

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Selection panel to switch between Handouts, Quiz, Forum, and Search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { activePanelMode = "STUDY" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("study_tab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activePanelMode == "STUDY") NavyPrimary else Color.White,
                        contentColor = if (activePanelMode == "STUDY") Color.White else NavyPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = if (activePanelMode != "STUDY") BorderStroke(1.dp, CardBorderColor) else null,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = "Handouts",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Study", fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                }

                Button(
                    onClick = { activePanelMode = "QUIZ" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("quiz_tab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activePanelMode == "QUIZ") NavyPrimary else Color.White,
                        contentColor = if (activePanelMode == "QUIZ") Color.White else NavyPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = if (activePanelMode != "QUIZ") BorderStroke(1.dp, CardBorderColor) else null,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "Quiz",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Quiz", fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                }

                Button(
                    onClick = { activePanelMode = "FORUM" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("forum_tab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activePanelMode == "FORUM") NavyPrimary else Color.White,
                        contentColor = if (activePanelMode == "FORUM") Color.White else NavyPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = if (activePanelMode != "FORUM") BorderStroke(1.dp, CardBorderColor) else null,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Forum",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Forum", fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                }

                Button(
                    onClick = { activePanelMode = "SEARCH" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("search_tab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activePanelMode == "SEARCH") NavyPrimary else Color.White,
                        contentColor = if (activePanelMode == "SEARCH") Color.White else NavyPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = if (activePanelMode != "SEARCH") BorderStroke(1.dp, CardBorderColor) else null,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Tab",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Search", fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                }

                Button(
                    onClick = { activePanelMode = "PLAN" },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("plan_tab_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activePanelMode == "PLAN") NavyPrimary else Color.White,
                        contentColor = if (activePanelMode == "PLAN") Color.White else NavyPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    border = if (activePanelMode != "PLAN") BorderStroke(1.dp, CardBorderColor) else null,
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EventNote,
                        contentDescription = "Study Plan Tab",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Plan", fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Content Display Panel
            AnimatedContent(
                targetState = activePanelMode,
                transitionSpec = {
                    fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
                },
                label = "PanelModeTransition"
            ) { mode ->
                when (mode) {
                    "STUDY" -> {
                        StudyHandoutsView(
                            handouts = handouts,
                            selectedSubject = selectedSubject,
                            onAddNotesClick = { showTeacherConsole = true }
                        )
                    }
                    "QUIZ" -> {
                        QuizEngineView(
                            questions = questions,
                            selectedSubject = selectedSubject,
                            currentQuestionIndex = currentQuestionIndex,
                            selectedOption = selectedOption,
                            answerSubmitted = answerSubmitted,
                            onOptionSelected = { viewModel.selectOption(it) },
                            onSubmitAnswer = { viewModel.submitAnswer(it) },
                            onNextQuestion = { viewModel.nextQuestion(questions.size) },
                            onPreviousQuestion = { viewModel.previousQuestion() },
                            onRestartQuiz = { viewModel.resetQuizState() },
                            onAddQuestionsClick = { showTeacherConsole = true }
                        )
                    }
                    "SEARCH" -> {
                        val globalHandouts by viewModel.globalSearchHandouts.collectAsStateWithLifecycle()
                        val globalQuestions by viewModel.globalSearchQuestions.collectAsStateWithLifecycle()
                        UnifiedSearchView(
                            searchQuery = searchQuery,
                            onQueryChange = { viewModel.setSearchQuery(it) },
                            handouts = handouts,
                            questions = questions,
                            globalHandouts = globalHandouts,
                            globalQuestions = globalQuestions,
                            selectedSubject = selectedSubject,
                            onAnswerQuestion = { q, choice ->
                                viewModel.submitAnswer(q)
                            },
                            viewModel = viewModel
                        )
                    }
                    "FORUM" -> {
                        StudyForumView(
                            forumPosts = forumPosts,
                            selectedSubject = selectedSubject,
                            onSendPost = { viewModel.sendForumPost(selectedSubject, it) },
                            onSendQuestion = { q, a, b, c, d, correct, expl ->
                                viewModel.sendForumQuestion(selectedSubject, q, a, b, c, d, correct, expl)
                            },
                            onAnswerQuestion = { post, choice ->
                                viewModel.answerForumQuestion(post, choice)
                            },
                            onClearForum = { viewModel.clearAllForumPosts() }
                        )
                    }
                    "PLAN" -> {
                        val studyPlanItems by viewModel.studyPlanItems.collectAsStateWithLifecycle()
                        StudyPlanView(
                            studyPlanItems = studyPlanItems,
                            selectedSubject = selectedSubject,
                            viewModel = viewModel
                        )
                    }
                    else -> {
                        StudyForumView(
                            forumPosts = forumPosts,
                            selectedSubject = selectedSubject,
                            onSendPost = { viewModel.sendForumPost(selectedSubject, it) },
                            onSendQuestion = { q, a, b, c, d, correct, expl ->
                                viewModel.sendForumQuestion(selectedSubject, q, a, b, c, d, correct, expl)
                            },
                            onAnswerQuestion = { post, choice ->
                                viewModel.answerForumQuestion(post, choice)
                            },
                            onClearForum = { viewModel.clearAllForumPosts() }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp)) // Leave space for scrolling
        }
    }

    // Interactive Teacher / Reviewer Upload Console
    if (showTeacherConsole) {
        TeacherConsoleDialog(
            viewModel = viewModel,
            uploading = uploading,
            uploadError = uploadError,
            uploadSuccess = uploadSuccess,
            defaultSubject = selectedSubject,
            onDismiss = {
                viewModel.dismissUploadStatus()
                showTeacherConsole = false
            }
        )
    }
}

// ==================== SUB-COMPOSABLES ====================

@Composable
fun StudyHandoutsView(
    handouts: List<Handout>,
    selectedSubject: String,
    onAddNotesClick: () -> Unit
) {
    if (handouts.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "No Materials",
                tint = Color.LightGray,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No Handouts Found",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.DarkGray
            )
            Text(
                text = "No review notes loaded for $selectedSubject. You can load PDF materials directly using the upload button.",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddNotesClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Upload Notes")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Upload Notes PDF", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val groupedHandouts = handouts.groupBy { it.subTopic }

            groupedHandouts.forEach { (subTopic, topicHandouts) ->
                // Subtopic Section Header Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyPrimary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Subtopic Folder",
                            tint = NavyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = subTopic.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NavyPrimary,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                topicHandouts.forEach { handout ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, CardBorderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            // Handout Header Info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Subject: ${handout.subjectArea}",
                                    color = GoldAccent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateBackground),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = handout.source,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        color = Color.Gray,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = handout.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = NavyPrimary
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = CardBorderColor)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Handout Content with formatting preservation
                            Text(
                                text = handout.content,
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Justify
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizEngineView(
    questions: List<Question>,
    selectedSubject: String,
    currentQuestionIndex: Int,
    selectedOption: String?,
    answerSubmitted: Boolean,
    onOptionSelected: (String) -> Unit,
    onSubmitAnswer: (Question) -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    onAddQuestionsClick: () -> Unit
) {
    if (questions.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Quiz,
                contentDescription = "No Questions",
                tint = Color.LightGray,
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No Questions Available",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.DarkGray
            )
            Text(
                text = "There are no practice questions loaded in the database for $selectedSubject. You can upload a board review PDF questionnaire to populate this area.",
                fontSize = 13.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddQuestionsClick,
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Upload Quiz")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Upload Questionnaire PDF", fontWeight = FontWeight.Bold)
            }
        }
    } else if (currentQuestionIndex >= questions.size) {
        // Quiz completed screen for this block
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, CardBorderColor)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Completed",
                    tint = GoldAccent,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Subject Review Complete!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = NavyPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You have answered all loaded questions under $selectedSubject.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRestartQuiz,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Text("Restart Subject", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        val question = questions[currentQuestionIndex]

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Progress Bar & Question Tracker
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Item ${currentQuestionIndex + 1} of ${questions.size}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = selectedSubject,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
            }

            // Simple responsive progress line
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = GoldAccent,
                trackColor = CardBorderColor
            )

            // Question text container
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = question.questionText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary,
                        lineHeight = 24.sp
                    )
                }
            }

            // Interactive Multiple Choice Buttons
            val choices = listOf(
                "A" to question.optionA,
                "B" to question.optionB,
                "C" to question.optionC,
                "D" to question.optionD
            )

            choices.forEach { (optionCode, optionText) ->
                if (optionText.isNotBlank()) {
                    val isSelected = selectedOption == optionCode
                    val isCorrect = optionCode == question.correctOption
                    val isWrong = isSelected && !isCorrect

                    val borderBrush = when {
                        answerSubmitted && isCorrect -> BorderStroke(2.dp, SoftGreen)
                        answerSubmitted && isWrong -> BorderStroke(2.dp, SoftRed)
                        isSelected -> BorderStroke(2.dp, GoldAccent)
                        else -> BorderStroke(1.dp, CardBorderColor)
                    }

                    val containerColor = when {
                        answerSubmitted && isCorrect -> Color(0xFFE8F5E9)
                        answerSubmitted && isWrong -> Color(0xFFFFEBEE)
                        isSelected -> Color(0x1AC5A059)
                        else -> Color.White
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !answerSubmitted) { onOptionSelected(optionCode) }
                            .testTag("option_${optionCode.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = borderBrush
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular Indicator Option Code (A, B, C, D)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        when {
                                            answerSubmitted && isCorrect -> SoftGreen
                                            answerSubmitted && isWrong -> SoftRed
                                            isSelected -> GoldAccent
                                            else -> Color(0xFFE2E8F0)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                              ) {
                                  Text(
                                      text = optionCode,
                                      fontWeight = FontWeight.Bold,
                                      color = if (isSelected || answerSubmitted) Color.White else NavyPrimary,
                                      fontSize = 14.sp
                                  )
                              }

                              Spacer(modifier = Modifier.width(12.dp))

                              Text(
                                  text = optionText,
                                  fontSize = 14.sp,
                                  color = Color.DarkGray,
                                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                  modifier = Modifier.weight(1f)
                              )
                        }
                    }
                }
            }

            // Explanation Section Revealed After Submit
            if (answerSubmitted) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    border = BorderStroke(1.dp, CardBorderColor)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Explanation",
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "EXPLANATION & ANALYSIS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = question.explanation,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Reference Source: ${question.source}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Light,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Quiz action navigation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviousQuestion,
                    enabled = currentQuestionIndex > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("previous_question_button")
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev Item", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(12.dp))

                if (!answerSubmitted) {
                    Button(
                        onClick = { onSubmitAnswer(question) },
                        enabled = selectedOption != null,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("check_answer_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Check")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Check Answer", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp)
                            .testTag("next_question_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Text(
                            text = if (currentQuestionIndex == questions.size - 1) "Finish Review" else "Next Item",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherConsoleDialog(
    viewModel: CLEViewModel,
    uploading: Boolean,
    uploadError: String?,
    uploadSuccess: Boolean,
    defaultSubject: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var uploadMode by remember { mutableStateOf("HANDOUT") } // "HANDOUT" or "QUESTION"
    var inputType by remember { mutableStateOf("FILE") } // "FILE" or "TEXT"
    
    var manualTextContent by remember { mutableStateOf("") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }

    val subjects = listOf(
        "Detect Automatically (AI)",
        "Criminal Law",
        "Law Enforcement",
        "Crime Investigation",
        "Forensic Science",
        "Corrections",
        "Criminology"
    )

    var targetSubject by remember { mutableStateOf(if (subjects.contains(defaultSubject)) defaultSubject else "Detect Automatically (AI)") }
    var targetSubTopic by remember { mutableStateOf("") }

    // Launcher for pick document file
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            // Resolve file name
            selectedFileName = resolveFileName(context, it)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!uploading) onDismiss() },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("teacher_console_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "Teacher", tint = GoldAccent)
                Text(text = "CLE Reviewer Console", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Configure and load custom review materials dynamically. Gemini AI will analyze your inputs and index them for offline study.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                // Mode Selector
                Column {
                    Text("1. Target Content Mode", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = uploadMode == "HANDOUT",
                            onClick = { uploadMode = "HANDOUT" },
                            label = { Text("Extract Handout Notes") },
                            leadingIcon = { if (uploadMode == "HANDOUT") Icon(Icons.Default.Check, "Selected") }
                        )
                        FilterChip(
                            selected = uploadMode == "QUESTION",
                            onClick = { uploadMode = "QUESTION" },
                            label = { Text("Extract Exam Q&A") },
                            leadingIcon = { if (uploadMode == "QUESTION") Icon(Icons.Default.Check, "Selected") }
                        )
                    }
                }

                // Input Type Selector
                Column {
                    Text("2. Import Method", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChip(
                            selected = inputType == "FILE",
                            onClick = { inputType = "FILE" },
                            label = { Text("Upload File (PDF/TXT)") }
                        )
                        FilterChip(
                            selected = inputType == "TEXT",
                            onClick = { inputType = "TEXT" },
                            label = { Text("Paste Text Manually") }
                        )
                    }
                }

                // File Upload Section
                if (inputType == "FILE") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.UploadFile, contentDescription = "File", tint = Color.Gray, modifier = Modifier.size(36.dp))
                        
                        if (selectedFileName.isNotBlank()) {
                            Text(
                                text = "Selected: $selectedFileName",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = NavyPrimary,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "Choose standard PDF or TXT material",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Button(
                            onClick = { filePickerLauncher.launch("*/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Text(if (selectedFileName.isNotBlank()) "Change File" else "Browse Device Files")
                        }
                    }
                } else {
                    // Manual Text Field
                    OutlinedTextField(
                        value = manualTextContent,
                        onValueChange = { manualTextContent = it },
                        label = { Text("Enter Review Content / Questions") },
                        placeholder = { Text("Paste text here. You can paste paragraphs of notes, or sequential questions with options (e.g. bolded correct answer).") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .testTag("manual_text_input"),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )
                }

                // Classification Settings (Subject & Sub Topic)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                        .border(1.dp, GoldAccent.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Classification Settings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = NavyPrimary
                    )

                    // Subject Dropdown Selector
                    Column {
                        Text("Target Subject Area", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        var dropdownExpanded by remember { mutableStateOf(false) }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { dropdownExpanded = true }
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .border(1.dp, CardBorderColor, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = targetSubject,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (targetSubject == "Detect Automatically (AI)") Color.Gray else NavyPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown icon",
                                    tint = Color.Gray
                                )
                            }
                            
                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                subjects.forEach { subject ->
                                    DropdownMenuItem(
                                        text = { Text(subject, fontSize = 13.sp, color = NavyPrimary) },
                                        onClick = {
                                            targetSubject = subject
                                            targetSubTopic = "" // reset subtopic selection on subject change
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Standard Subtopic Chip Selector
                    val subTopicsMap = mapOf(
                        "Criminal Law" to listOf(
                            "CLJ 1: Intro to PCJS",
                            "CLJ 2: Human Rights Education",
                            "CLJ 3: Criminal Law Book 1",
                            "CLJ 4: Criminal Law Book 2",
                            "CLJ 5: Evidence",
                            "CLJ 6: Criminal Procedure"
                        ),
                        "Law Enforcement" to listOf(
                            "LEA 1: Organization & Admin",
                            "LEA 2: Comparative Policing",
                            "LEA 3: Industrial Security",
                            "LEA 4: Patrol Operations",
                            "LEA 5: Police Intelligence",
                            "LEA 6: Personnel & Records"
                        ),
                        "Crime Investigation" to listOf(
                            "CDI 1: Fundamentals of Investigation",
                            "CDI 2: Specialized Crime Investigation",
                            "CDI 3: Traffic Management",
                            "CDI 4: Arson Investigation",
                            "CDI 5: Vice & Drug Control",
                            "CDI 6: Investigative Report Writing",
                            "CDI 7: Cybercrime & Environmental Laws"
                        ),
                        "Forensic Science" to listOf(
                            "FORENSIC 1: Forensic Chemistry",
                            "FORENSIC 2: Personal Identification",
                            "FORENSIC 3: Forensic Photography",
                            "FORENSIC 4: Questioned Documents",
                            "FORENSIC 5: Lie Detection (Polygraphy)",
                            "FORENSIC 6: Forensic Ballistics"
                        ),
                        "Corrections" to listOf(
                            "CA 1: Institutional Corrections",
                            "CA 2: Non-Institutional Corrections",
                            "CA 3: Therapeutic Community"
                        ),
                        "Criminology" to listOf(
                            "CRIM 1: Intro to Criminology",
                            "CRIM 2: Theories of Crime Causation",
                            "CRIM 3: Human Behavior & Victimology",
                            "CRIM 4: Ethics & Human Relations",
                            "CRIM 5: Juvenile Delinquency",
                            "CRIM 6: Dispute Resolution"
                        )
                    )

                    val availableSubtopics = subTopicsMap[targetSubject] ?: emptyList()
                    if (availableSubtopics.isNotEmpty()) {
                        Column {
                            Text(
                                text = "Choose Standard Subject Code", 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 11.sp, 
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                availableSubtopics.forEach { subtopic ->
                                    val isSelected = targetSubTopic == subtopic
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            targetSubTopic = if (isSelected) "" else subtopic
                                        },
                                        label = {
                                            Text(
                                                text = subtopic,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        },
                                        leadingIcon = {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Sub Topic Input
                    Column {
                        Text("Specific Sub Topic (Custom / Manual)", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = targetSubTopic,
                            onValueChange = { targetSubTopic = it },
                            placeholder = { Text("e.g. CLJ 3: Criminal Law Book 1, RA 9165", fontSize = 12.sp, color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("target_subtopic_input"),
                            textStyle = TextStyle(fontSize = 13.sp),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = CardBorderColor
                            )
                        )
                    }
                }

                // Processing / Upload status displays
                if (uploading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = GoldAccent)
                        Text(
                            text = "Gemini AI is parsing and indexing. Please wait...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                if (uploadError != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Error, contentDescription = "Error", tint = SoftRed)
                            Text(text = uploadError, color = SoftRed, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }

                if (uploadSuccess) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = SoftGreen)
                            Text(text = "Materials parsed and loaded successfully into offline study database!", color = SoftGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!uploading) {
                Button(
                    onClick = {
                        val finalSubject = if (targetSubject == "Detect Automatically (AI)") null else targetSubject
                        val finalSubTopic = if (targetSubTopic.isBlank()) null else targetSubTopic
                        if (uploadMode == "HANDOUT") {
                            viewModel.uploadHandoutFile(
                                context = context,
                                uri = selectedFileUri,
                                plainText = if (inputType == "TEXT") manualTextContent else null,
                                overrideSubject = finalSubject,
                                overrideSubTopic = finalSubTopic
                            )
                        } else {
                            viewModel.uploadQuestionsFile(
                                context = context,
                                uri = selectedFileUri,
                                plainTextContent = if (inputType == "TEXT") manualTextContent else null,
                                overrideSubject = finalSubject,
                                overrideSubTopic = finalSubTopic
                            )
                        }
                    },
                    enabled = (inputType == "FILE" && selectedFileUri != null) || (inputType == "TEXT" && manualTextContent.isNotBlank()),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                    modifier = Modifier.testTag("dialog_submit_button")
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Process")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Extract & Load", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (!uploading) {
                TextButton(onClick = onDismiss) {
                    Text("Close", color = NavyPrimary)
                }
            }
        }
    )
}

// Helper to resolve the filename from Uri
private fun resolveFileName(context: Context, uri: Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    result = cursor.getString(nameIndex)
                }
            }
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result ?: "Uploaded Document"
}

@Composable
fun StudyForumView(
    forumPosts: List<com.example.data.ForumPost>,
    selectedSubject: String,
    onSendPost: (String) -> Unit,
    onSendQuestion: (String, String, String, String, String, String, String) -> Unit,
    onAnswerQuestion: (com.example.data.ForumPost, String) -> Unit,
    onClearForum: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    var showCreateQuestionDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "Forum",
                            tint = NavyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CLE Discussion & Q&A Board",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = NavyPrimary
                        )
                    }
                    Text(
                        text = "Active Channel: #$selectedSubject & General",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Clear/Reset Forum button
                IconButton(onClick = onClearForum) {
                    Icon(
                        imageVector = Icons.Default.DeleteSweep,
                        contentDescription = "Clear Chat",
                        tint = Color.Gray.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active Peer Section with a dynamic "Post Practice Question" Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ONLINE PEERS IN STUDY GROUP",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )

                TextButton(
                    onClick = { showCreateQuestionDialog = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldAccent),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = "Post Quiz Question",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "+ Post Board Q",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
            }

            // Peers Horizontal List
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val buddies = listOf(
                    Triple("Jayhad (You)", 0xFF1B365D, true),
                    Triple("Enzo_Crim", 0xFF2196F3, true),
                    Triple("Sgt_Cardo", 0xFF4CAF50, true),
                    Triple("Dalisay_Reviewer", 0xFF9C27B0, true),
                    Triple("Future_Patrolman", 0xFFFF9800, true),
                    Triple("Ma'am_Reyes", 0xFFE91E63, false)
                )
                buddies.forEach { (name, colorVal, isOnline) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isOnline) Color(0xFF10B981) else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Discussion Thread Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                if (forumPosts.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Empty forum",
                            tint = Color.LightGray,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No study messages here yet.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Ask a question below or post a Board Q to review with classmates!",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    val scrollState = rememberScrollState()
                    LaunchedEffect(forumPosts.size) {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        forumPosts.forEach { post ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalAlignment = if (post.isUser) Alignment.End else Alignment.Start
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (post.isUser) Arrangement.End else Arrangement.Start,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (!post.isUser) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(post.avatarColor)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = post.username.take(1).uppercase(),
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = post.username,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (post.isUser) GoldAccent else NavyPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "in #${post.subjectArea}",
                                        fontSize = 9.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Light
                                    )
                                }

                                if (post.isQuestion) {
                                    // Render custom interactive multiple choice question card
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.5.dp, GoldAccent),
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Quiz,
                                                        contentDescription = "Board Practice",
                                                        tint = GoldAccent,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "BOARD PRACTICE CHALLENGE",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.sp,
                                                        color = GoldAccent
                                                    )
                                                }
                                                if (post.selectedOptionByUser != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                if (post.selectedOptionByUser == post.correctOption) SoftGreen else SoftRed,
                                                                RoundedCornerShape(4.dp)
                                                            )
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (post.selectedOptionByUser == post.correctOption) "CORRECT" else "INCORRECT",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 8.sp
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(6.dp))

                                            Text(
                                                text = post.messageText,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NavyPrimary,
                                                lineHeight = 17.sp
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            val options = listOf(
                                                "A" to post.optionA,
                                                "B" to post.optionB,
                                                "C" to post.optionC,
                                                "D" to post.optionD
                                            )

                                            options.forEach { (letter, optText) ->
                                                if (!optText.isNullOrBlank()) {
                                                    val isSelected = post.selectedOptionByUser == letter
                                                    val isCorrect = post.correctOption == letter
                                                    val hasAnswered = post.selectedOptionByUser != null

                                                    val backgroundColor = when {
                                                        isSelected && isCorrect -> Color(0xFFE8F5E9)
                                                        isSelected && !isCorrect -> Color(0xFFFFEBEE)
                                                        hasAnswered && isCorrect -> Color(0xFFE8F5E9)
                                                        else -> Color(0xFFF8FAFC)
                                                    }

                                                    val borderColor = when {
                                                        isSelected && isCorrect -> SoftGreen
                                                        isSelected && !isCorrect -> SoftRed
                                                        hasAnswered && isCorrect -> SoftGreen
                                                        else -> Color(0xFFE2E8F0)
                                                    }

                                                    val textColor = when {
                                                        isSelected && isCorrect -> SoftGreen
                                                        isSelected && !isCorrect -> SoftRed
                                                        hasAnswered && isCorrect -> SoftGreen
                                                        else -> Color.Black
                                                    }

                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 3.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(backgroundColor)
                                                            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
                                                            .clickable(enabled = !hasAnswered) {
                                                                onAnswerQuestion(post, letter)
                                                            }
                                                            .padding(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(22.dp)
                                                                .clip(RoundedCornerShape(11.dp))
                                                                .background(
                                                                    if (isSelected || (hasAnswered && isCorrect)) {
                                                                        if (isCorrect) SoftGreen else SoftRed
                                                                    } else {
                                                                        NavyPrimary.copy(alpha = 0.1f)
                                                                    }
                                                                ),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = letter,
                                                                color = if (isSelected || (hasAnswered && isCorrect)) Color.White else NavyPrimary,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 11.sp
                                                            )
                                                        }

                                                        Spacer(modifier = Modifier.width(8.dp))

                                                        Text(
                                                            text = optText,
                                                            fontSize = 11.5.sp,
                                                            color = textColor,
                                                            fontWeight = if (isSelected || (hasAnswered && isCorrect)) FontWeight.Bold else FontWeight.Normal,
                                                            modifier = Modifier.weight(1f)
                                                        )

                                                        if (hasAnswered) {
                                                            if (isCorrect) {
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = "Correct",
                                                                    tint = SoftGreen,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            } else if (isSelected) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Cancel,
                                                                    contentDescription = "Incorrect",
                                                                    tint = SoftRed,
                                                                    modifier = Modifier.size(15.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            // Show Explanation & Feedback
                                            if (post.selectedOptionByUser != null && !post.explanation.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color(0xFFFEF3C7), RoundedCornerShape(6.dp))
                                                        .padding(8.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.Lightbulb,
                                                            contentDescription = "Explanation",
                                                            tint = Color(0xFFD97706),
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "EXPLANATION & ANALYSIS:",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFD97706)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = post.explanation,
                                                        fontSize = 10.5.sp,
                                                        color = Color.Black,
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    // Regular text chat bubble
                                    Card(
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (post.isUser) 12.dp else 0.dp,
                                            bottomEnd = if (post.isUser) 0.dp else 12.dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (post.isUser) NavyPrimary else Color.White
                                        ),
                                        border = if (!post.isUser) BorderStroke(1.dp, Color(0xFFE2E8F0)) else null,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .widthIn(max = 240.dp)
                                    ) {
                                        Text(
                                            text = post.messageText,
                                            fontSize = 12.sp,
                                            color = if (post.isUser) Color.White else Color.Black,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Message Typings and Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ask a review question or share a tip...", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("forum_input_field"),
                    textStyle = TextStyle(fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    maxLines = 2,
                    shape = RoundedCornerShape(8.dp)
                )

                Button(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onSendPost(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("forum_send_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    enabled = textInput.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

    // Question Creation Dialog
    if (showCreateQuestionDialog) {
        var questionText by remember { mutableStateOf("") }
        var optA by remember { mutableStateOf("") }
        var optB by remember { mutableStateOf("") }
        var optC by remember { mutableStateOf("") }
        var optD by remember { mutableStateOf("") }
        var correctChoice by remember { mutableStateOf("A") }
        var explanationText by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateQuestionDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = "Create Board Question",
                        tint = GoldAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Post Q&A Board Question",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Create a multiple-choice question on #$selectedSubject for classmates to answer. Study group peers will immediately try to solve it!",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Question Text (e.g., What is...)") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    OutlinedTextField(
                        value = optA,
                        onValueChange = { optA = it },
                        label = { Text("Option A") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    OutlinedTextField(
                        value = optB,
                        onValueChange = { optB = it },
                        label = { Text("Option B") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    OutlinedTextField(
                        value = optC,
                        onValueChange = { optC = it },
                        label = { Text("Option C") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    OutlinedTextField(
                        value = optD,
                        onValueChange = { optD = it },
                        label = { Text("Option D") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp)
                    )

                    // Correct Option Selection Row
                    Column {
                        Text(
                            text = "Correct Option:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("A", "B", "C", "D").forEach { choice ->
                                val isSelected = correctChoice == choice
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { correctChoice = choice },
                                    label = { Text(choice) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = explanationText,
                        onValueChange = { explanationText = it },
                        label = { Text("Explanation / Legal Basis (Optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = TextStyle(fontSize = 13.sp),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (questionText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                            onSendQuestion(
                                questionText,
                                optA,
                                optB,
                                optC,
                                optD,
                                correctChoice,
                                explanationText
                            )
                            showCreateQuestionDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    enabled = questionText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()
                ) {
                    Text("Publish Question", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateQuestionDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

data class SyllabusSubject(
    val code: String,
    val title: String,
    val focusTip: String,
    val keyConcepts: List<String>
)

val syllabusData = mapOf(
    "Criminal Law" to listOf(
        SyllabusSubject("CLJ 1", "Introduction to Philippine Criminal Justice System", "Focus on the 5 Pillars: Law Enforcement, Prosecution, Judiciary, Penology, and Community.", listOf("5 Pillars of PCJS", "Inter-agency relationship", "Inquest and Preliminary investigation")),
        SyllabusSubject("CLJ 2", "Human Rights Education", "Focus on human rights principles, Bill of Rights (Art. III), and key international human rights declarations.", listOf("Article III (Bill of Rights)", "CHR mandate", "Universal Declaration of Human Rights")),
        SyllabusSubject("CLJ 3", "Criminal Law Book 1", "Focus on Revised Penal Code Book 1: Felonies, criminal liability, stages of execution, and circumstances.", listOf("Article 11 (Justifying)", "Article 12 (Exempting)", "Dolo vs Culpa", "Aberratio ictus, Error in personae")),
        SyllabusSubject("CLJ 4", "Criminal Law Book 2", "Focus on Revised Penal Code Book 2: Crimes against National Security, Public Interest, Persons, and Property.", listOf("Treason and Espionage", "Murder and Homicide", "Theft and Robbery", "Forgeries")),
        SyllabusSubject("CLJ 5", "Evidence", "Focus on Rules of Court Rule 128-133: Admissibility, hearsay, best evidence rule, and burden of proof.", listOf("Admissibility vs Weight", "Best Evidence Rule", "Hearsay Exceptions", "Proof beyond reasonable doubt")),
        SyllabusSubject("CLJ 6", "Criminal Procedure and Court testimony", "Focus on prosecution steps, warrantless arrests, bail, arraignment, and testifying protocols.", listOf("Rules on Warrantless Arrest", "Rights of the Accused", "Bail and Arraignment", "Direct and Cross examination"))
    ),
    "Law Enforcement" to listOf(
        SyllabusSubject("LEA 1", "Law Enforcement Administration (Inter-Agency Approach)", "Focus on PNP Organization (RA 6975, RA 8551, RA 9708) and NAPOLCOM supervision.", listOf("RA 6975 & RA 8551", "NAPOLCOM powers", "PNP Rank Classification")),
        SyllabusSubject("LEA 2", "Comparative Models in Policing", "Focus on policing systems worldwide (such as US, UK, Japan Koban, Singapore NPP).", listOf("International policing systems", "Interpol structure", "Transnational crimes")),
        SyllabusSubject("LEA 3", "Introduction to Industrial Security Concepts", "Focus on proprietary security, physical barriers, document security, and risk assessment.", listOf("Physical security barriers", "Types of security guards", "RA 5487 (Private Security Agency Law)")),
        SyllabusSubject("LEA 4", "Law Enforcement Operation and Planning with Crime Mapping", "Focus on police plans, patrol tactics, and geographical crime analysis.", listOf("Operational Planning models", "Patrol tactics", "Geographical Information Systems (GIS)")),
        SyllabusSubject("LEA 5", "Character Formation 1 (Nationalism and Patriotism)", "Focus on Filipino values, nationalism, patriotism, and ethics for law enforcers.", listOf("Filipino core values", "Code of Conduct of Public Officials (RA 6713)", "Nationalism history")),
        SyllabusSubject("LEA 6", "Character Formation 2 (Leadership, Decision Making, Management and Administration)", "Focus on leadership styles, administrative decision-making, and organizational management.", listOf("Leadership theories", "Police administration", "Crisis leadership models"))
    ),
    "Crime Investigation" to listOf(
        SyllabusSubject("CDI 1", "Fundamentals of Criminal Investigation and Intelligence", "Focus on 5W1H cardinal questions, 3 I's of investigation, and intelligence cycles.", listOf("Three I's (Information, Interview, Instrumentation)", "Cardinal points of investigation", "Intelligence gathering cycle")),
        SyllabusSubject("CDI 2", "Special Crime Investigation 1 with Legal Medicine", "Focus on murder, homicide, sexual assaults, and forensic pathology/autopsies.", listOf("Homicide investigation", "Autopsy protocols", "Legal Medicine concepts")),
        SyllabusSubject("CDI 3", "Special Crime Investigation 2 with Simulation on Interview and Interrogation", "Focus on interviewing witnesses, Reid interrogation, and securing voluntary confessions.", listOf("Interrogation methods", "Reid Technique", "Confession admissibility")),
        SyllabusSubject("CDI 4", "Traffic Management and Accident Investigation with Driving", "Focus on traffic enforcement, skidmark analysis, accident reconstruction, and driving laws.", listOf("Skidmark calculations", "Traffic laws (RA 4136)", "Accident report writing")),
        SyllabusSubject("CDI 5", "Technical English 1 (Investigative Report Writing and Presentation)", "Focus on writing clear police reports, blotters, and presenting investigative data.", listOf("Blotter entry format", "Investigation report writing", "Grammar and clarity rules")),
        SyllabusSubject("CDI 6", "Fire Protection and Arson Investigation", "Focus on fire behavior, fire tetrahedron, arson investigation, and accelerant detection.", listOf("Fire Tetrahedron", "Arson indicators", "RA 9514 (Fire Code)")),
        SyllabusSubject("CDI 7", "Vice and Drug Education and Control", "Focus on RA 9165 (Comprehensive Dangerous Drugs Act), chain of custody, and vice syndicates.", listOf("RA 9165 (Section 21 Chain of Custody)", "Drug classifications", "Vice prevention programs")),
        SyllabusSubject("CDI 8", "Technical English 2 (Legal)", "Focus on legal terminologies, affidavits, criminal complaints, and judicial pleadings.", listOf("Affidavit of arrest", "Legal pleadings terminology", "Complaint drafting")),
        SyllabusSubject("CDI 9", "Introduction to Cybercrime and Environmental Laws and Protection", "Focus on RA 10175 (Cybercrime Prevention Act), computer forensics, and forestry laws.", listOf("Cybercrime types (phishing, hacking)", "RA 10175", "PD 705 (Forestry Reform Code)"))
    ),
    "Forensic Science" to listOf(
        SyllabusSubject("FORENSIC 1", "Forensic Photography", "Focus on camera parts, exposure triangle, crime scene lighting, and photographic evidence.", listOf("Exposure Triangle (ISO, Aperture, Shutter)", "Crime scene mapping", "Chemical processing of photos")),
        SyllabusSubject("FORENSIC 2", "Personal Identification Techniques", "Focus on fingerprint science, DNA profiling, and facial recognition.", listOf("Henry Classification System", "Galton ridge details", "DNA extraction")),
        SyllabusSubject("FORENSIC 3", "Forensic Chemistry and Toxicology", "Focus on chemical testing of poisons, body fluids, blood pattern analysis, and gunpowder residue.", listOf("Paraffin test", "Toxicology screens", "Luminol blood testing")),
        SyllabusSubject("FORENSIC 4", "Questioned Documents Examination", "Focus on handwriting comparison, detecting signature forgery, and ink/paper analysis.", listOf("Handwriting analysis", "Types of forgery", "Ink chromatography")),
        SyllabusSubject("FORENSIC 5", "Lie Detection Techniques", "Focus on polygraph components, physiological response readings, and examiner protocols.", listOf("Cardiosphygmograph, Galvanograph, Pneumograph", "Pre-test and Post-test interviews", "Chart interpretation")),
        SyllabusSubject("FORENSIC 6", "Forensic Ballistics", "Focus on firearms classifications, rifling marks, cartridge casing indentations, and trajectory.", listOf("Class vs Individual characteristics", "Striation marks", "Bullet trajectory"))
    ),
    "Corrections" to listOf(
        SyllabusSubject("CA 1", "Institutional Corrections", "Focus on BuCor prisons (e.g. New Bilibid), BJMP city/municipal jails, and provincial detention.", listOf("BuCor (DOJ) vs BJMP (DILG)", "Prisons and Jails classification", "Inmate rehabilitation models")),
        SyllabusSubject("CA 2", "Non-institutional Corrections", "Focus on Probation (PD 968), Parole, and Executive Clemency (pardon, amnesty).", listOf("Probation Law (PD 968)", "Board of Pardons and Parole", "Executive Clemency")),
        SyllabusSubject("CA 3", "Therapeutic Modalities", "Focus on therapeutic community models, behavioral modification, and restorative justice.", listOf("Therapeutic Community (TC) Phase System", "Restorative Justice concepts", "Counseling programs"))
    ),
    "Criminology" to listOf(
        SyllabusSubject("CRIM 1", "Introduction to Criminology", "Focus on criminology scope, nature of crimes, and criminological study in the Philippines.", listOf("Dynamic, social, nationalistic, and applied nature", "Crime classifications", "Criminologist professional oath")),
        SyllabusSubject("CRIM 2", "Theories of Crime Causation", "Focus on biological, psychological, and sociological explanations (Classical vs Positivist).", listOf("Cesare Lombroso (Atavism)", "Differential Association", "Strain Theory", "Social Bond Theory")),
        SyllabusSubject("CRIM 3", "Human Behavior and Victimology", "Focus on developmental psychology, abnormal behavior, victim precipitation, and rights.", listOf("Personality disorders", "Victim-precipitated crime", "Crisis intervention")),
        SyllabusSubject("CRIM 4", "Professional Conduct and Ethical Standards", "Focus on RA 6713 (Code of Conduct), Law Enforcement Code of Ethics, and police integrity.", listOf("RA 6713 (8 Norms of Conduct)", "Police Code of Ethics", "Internal Affairs Service (IAS)")),
        SyllabusSubject("CRIM 5", "Juvenile Delinquency and Juvenile Justice System", "Focus on RA 9344 (Juvenile Justice and Welfare Act), diversion, and age of discernment.", listOf("RA 9344 as amended", "Discernment determination", "Diversion programs")),
        SyllabusSubject("CRIM 6", "Dispute Resolution and Crisis/Incident Management", "Focus on barangay justice (Katarungang Pambarangay), mediation, and hostage response.", listOf("Katarungang Pambarangay (PD 1508)", "Hostage Negotiation phases", "ICS (Incident Command System)")),
        SyllabusSubject("CRIM 7", "Criminological Research 1 and 2", "Focus on research design, statistics, data gathering, hypothesis formulation, and formatting.", listOf("Qualitative vs Quantitative research", "Sampling methods", "Statistical tools (Chi-square, T-test)"))
    )
)

@Composable
fun SyllabusCoverageView(
    selectedArea: String
) {
    val areaWeight = when (selectedArea) {
        "Criminal Law" -> "Criminal Law & Jurisprudence (20% of exam)"
        "Law Enforcement" -> "Law Enforcement Administration (15% of exam)"
        "Crime Investigation" -> "Crime Detection & Investigation (20% of exam)"
        "Forensic Science" -> "Forensic Science (15% of exam)"
        "Corrections" -> "Correctional Administration (10% of exam)"
        "Criminology" -> "Criminology (20% of exam)"
        else -> selectedArea
    }

    val subjects = remember(selectedArea) {
        syllabusData[selectedArea] ?: emptyList()
    }

    var selectedSubjectDetails by remember { mutableStateOf<SyllabusSubject?>(null) }
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header row with toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Syllabus Guide",
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Official Board Syllabus Guide",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = NavyPrimary
                        )
                        Text(
                            text = areaWeight,
                            fontSize = 11.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isExpanded) "Hide subjects" else "Show ${subjects.size} subjects",
                        fontSize = 11.sp,
                        color = NavyPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle Syllabus",
                        tint = NavyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Animated expansion
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "The CLE curriculum defines these specific subjects under this area. Tap any subject card to view high-yield board concepts and review strategies:",
                        fontSize = 11.5.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Subjects Grid/Column
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { subj ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedSubjectDetails = subj },
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Code badge
                                    Box(
                                        modifier = Modifier
                                            .background(NavyPrimary, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = subj.code,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subj.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = subj.focusTip,
                                            fontSize = 10.sp,
                                            color = Color.Gray,
                                            maxLines = 1,
                                            modifier = Modifier.padding(top = 1.dp)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Details",
                                        tint = GoldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Dialog when a subject is clicked
    selectedSubjectDetails?.let { subj ->
        AlertDialog(
            onDismissRequest = { selectedSubjectDetails = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(GoldAccent, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = subj.code,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = "Subject Review Guide",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Course Title",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = subj.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    }

                    Column {
                        Text(
                            text = "High-Yield Board Focus & Strategy",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = subj.focusTip,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Must-Know Exam Concepts",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        subj.keyConcepts.forEach { concept ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .background(GoldAccent, RoundedCornerShape(2.5.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = concept,
                                    fontSize = 11.5.sp,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedSubjectDetails = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = NavyPrimary)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun UnifiedSearchView(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    handouts: List<Handout>,
    questions: List<Question>,
    globalHandouts: List<Handout>,
    globalQuestions: List<Question>,
    selectedSubject: String,
    onAnswerQuestion: (Question, String) -> Unit,
    viewModel: CLEViewModel
) {
    var searchGlobally by remember { mutableStateOf(false) }

    val displayedHandouts = if (searchGlobally) globalHandouts else handouts
    val displayedQuestions = if (searchGlobally) globalQuestions else questions

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Toggle for Global Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(10.dp))
                .border(1.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = "Global Search",
                    tint = NavyPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Global Syllabus Search",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    Text(
                        text = if (searchGlobally) "Searching across all 37 subjects" else "Searching within $selectedSubject",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }
            Switch(
                checked = searchGlobally,
                onCheckedChange = { searchGlobally = it },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GoldAccent,
                    checkedTrackColor = NavyPrimary,
                    uncheckedThumbColor = Color.Gray,
                    uncheckedTrackColor = SlateBackground
                )
            )
        }

        if (searchQuery.isBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Everything",
                        tint = Color.LightGray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Search Simulator & Reviewer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Type in the search box above to scan all review handouts, practice questions, and specific provisions in #$selectedSubject or globally.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Text(
                text = "SEARCH RESULTS FOR \"${searchQuery.uppercase()}\"",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray
            )

            if (displayedHandouts.isEmpty() && displayedQuestions.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CardBorderColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No Results",
                            tint = Color.LightGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Matches Found",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "We couldn't find any handouts or quiz items matching \"$searchQuery\". Try different keywords.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                if (displayedHandouts.isNotEmpty()) {
                    Text(
                        text = "MATCHING STUDY HANDOUTS (${displayedHandouts.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )

                    displayedHandouts.forEach { handout ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, CardBorderColor)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${handout.subjectArea} • ${handout.subTopic}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = handout.source,
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = handout.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Divider(color = CardBorderColor.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = handout.content,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 18.sp,
                                    maxLines = 5,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (displayedQuestions.isNotEmpty()) {
                    Text(
                        text = "MATCHING QUIZ QUESTIONS (${displayedQuestions.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )

                    displayedQuestions.forEach { question ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "QUESTION IN ${question.subjectArea.uppercase()}",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                    Text(
                                        text = question.source,
                                        fontSize = 9.sp,
                                        color = Color.Gray
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = question.questionText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                var hasAnsweredLocally by remember { mutableStateOf(false) }
                                var selectedChoiceLocally by remember { mutableStateOf<String?>(null) }

                                val options = listOf(
                                    "A" to question.optionA,
                                    "B" to question.optionB,
                                    "C" to question.optionC,
                                    "D" to question.optionD
                                )

                                options.forEach { (letter, optText) ->
                                    if (optText.isNotBlank()) {
                                        val isSelected = selectedChoiceLocally == letter
                                        val isCorrect = question.correctOption == letter

                                        val bgColor = when {
                                            hasAnsweredLocally && isCorrect -> Color(0xFFE8F5E9)
                                            hasAnsweredLocally && isSelected && !isCorrect -> Color(0xFFFFEBEE)
                                            else -> Color(0xFFF8FAFC)
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(bgColor)
                                                .clickable(enabled = !hasAnsweredLocally) {
                                                    selectedChoiceLocally = letter
                                                    hasAnsweredLocally = true
                                                    onAnswerQuestion(question, letter)
                                                }
                                                .padding(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "[$letter] $optText",
                                                fontSize = 11.5.sp,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }

                                if (hasAnsweredLocally) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Explanation: ${question.explanation}",
                                        fontSize = 11.sp,
                                        color = Color(0xFFD97706),
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .background(Color(0xFFFEF3C7), RoundedCornerShape(4.dp))
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudyPlanView(
    studyPlanItems: List<StudyPlanItem>,
    selectedSubject: String,
    viewModel: CLEViewModel
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilterSubject by remember { mutableStateOf("All") }

    // Synchronize subject with global selection if the user changes tabs
    LaunchedEffect(selectedSubject) {
        selectedFilterSubject = selectedSubject
    }

    val filteredItems = remember(studyPlanItems, selectedFilterSubject) {
        if (selectedFilterSubject == "All") {
            studyPlanItems
        } else {
            studyPlanItems.filter { it.subjectArea.equals(selectedFilterSubject, ignoreCase = true) }
        }
    }

    val totalCount = studyPlanItems.size
    val completedCount = studyPlanItems.count { it.isCompleted }
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val progressPercentage = (progressFraction * 100).toInt()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PROGRESS CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLE REVIEW TRACKER",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your Study Progress",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { viewModel.resetStudyPlan() },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Progress",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$progressPercentage% Completed",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$completedCount of $totalCount Milestones",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GoldAccent,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Complete your daily syllabus targets to ensure 100% coverage of the 6 board exam areas.",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        // CONTROL BUTTONS ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SYLLABUS CHECKLIST",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Goal",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Custom Goal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // HORIZONTAL FILTER CHIPS ROW
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val filterOptions = listOf("All") + viewModel.subjectAreas
            filterOptions.forEach { option ->
                val isSelected = selectedFilterSubject == option
                val chipBg = if (isSelected) NavyPrimary else Color.White
                val chipContentColor = if (isSelected) Color.White else NavyPrimary
                val chipBorderColor = if (isSelected) NavyPrimary else CardBorderColor

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .border(1.dp, chipBorderColor, RoundedCornerShape(12.dp))
                        .clickable { selectedFilterSubject = option }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = option,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = chipContentColor
                    )
                }
            }
        }

        // SYLLABUS TASKS LIST
        if (filteredItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Empty Filter",
                        tint = Color.LightGray,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No study tasks found",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Text(
                        text = "Try clearing your subject filter or add a custom task.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            filteredItems.forEach { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("study_plan_item_${item.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isCompleted) Color(0xFFF1F5F9) else Color.White
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (item.isCompleted) CardBorderColor.copy(alpha = 0.5f) else CardBorderColor
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // CUSTOM CHECKBOX / TOGGLE WITH RIPPLE
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (item.isCompleted) GoldAccent.copy(alpha = 0.2f) else SlateBackground
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (item.isCompleted) GoldAccent else Color.Gray.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    viewModel.toggleStudyPlanItem(item.id, !item.isCompleted)
                                }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Checked",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // ITEM DETAILS
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Day Name badge
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (item.isCustom) Color(0xFFEFF6FF) else GoldAccent.copy(alpha = 0.15f),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.dayName.uppercase(),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isCustom) Color(0xFF1D4ED8) else GoldAccent
                                    )
                                }

                                // Subject Area indicator
                                Text(
                                    text = item.subjectArea,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary.copy(alpha = 0.7f)
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.topicTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.isCompleted) Color.Gray else NavyPrimary,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = item.taskDescription,
                                fontSize = 12.sp,
                                color = if (item.isCompleted) Color.Gray.copy(alpha = 0.8f) else Color.DarkGray,
                                lineHeight = 16.sp
                            )
                        }

                        // ACTION BUTTON FOR CUSTOM TASK (DELETE)
                        if (item.isCustom) {
                            IconButton(
                                onClick = { viewModel.deleteStudyPlanItem(item.id) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Item",
                                    tint = SoftRed.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ADD CUSTOM DIALOG
    if (showAddDialog) {
        var customTitle by remember { mutableStateOf("") }
        var customDescription by remember { mutableStateOf("") }
        var customSubject by remember { mutableStateOf(viewModel.subjectAreas.first()) }
        var subjectDropdownExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    "Add Custom Study Goal",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Schedule a customized milestone or task to keep track of your own review targets.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    // Target Subject Area selector
                    Column {
                        Text(
                            "Focus Subject Area",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box {
                            OutlinedButton(
                                onClick = { subjectDropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary),
                                border = BorderStroke(1.dp, CardBorderColor)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(customSubject, fontSize = 13.sp)
                                    Icon(Icons.Default.ArrowDropDown, "Select Subject")
                                }
                            }
                            DropdownMenu(
                                expanded = subjectDropdownExpanded,
                                onDismissRequest = { subjectDropdownExpanded = false }
                            ) {
                                viewModel.subjectAreas.forEach { area ->
                                    DropdownMenuItem(
                                        text = { Text(area) },
                                        onClick = {
                                            customSubject = area
                                            subjectDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Goal Title Field
                    Column {
                        Text(
                            "Goal / Topic Title",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = customTitle,
                            onValueChange = { customTitle = it },
                            placeholder = { Text("E.g. Mock Exam / Final Review") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(fontSize = 13.sp),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = CardBorderColor
                            )
                        )
                    }

                    // Goal Description Field
                    Column {
                        Text(
                            "Task Details",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = customDescription,
                            onValueChange = { customDescription = it },
                            placeholder = { Text("Describe what materials to read or items to study...") },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(fontSize = 13.sp),
                            shape = RoundedCornerShape(8.dp),
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = CardBorderColor
                            )
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customTitle.isNotBlank()) {
                            viewModel.addCustomStudyPlanItem(
                                subject = customSubject,
                                title = customTitle,
                                description = customDescription.ifBlank { "Study and review custom topic targets." }
                            )
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent, contentColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    enabled = customTitle.isNotBlank()
                ) {
                    Text("Add Goal", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = NavyPrimary)
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

