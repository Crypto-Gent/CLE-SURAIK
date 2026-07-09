package com.example.data

import kotlinx.coroutines.flow.Flow

class CLERepository(
    private val handoutDao: HandoutDao,
    private val questionDao: QuestionDao,
    private val quizStatsDao: QuizStatsDao,
    private val forumDao: ForumDao,
    private val studyPlanDao: StudyPlanDao
) {
    val allHandouts: Flow<List<Handout>> = handoutDao.getAllHandouts()
    val allQuestions: Flow<List<Question>> = questionDao.getAllQuestions()
    val quizStats: Flow<QuizStats?> = quizStatsDao.getQuizStats()
    val allForumPosts: Flow<List<ForumPost>> = forumDao.getAllForumPosts()
    val allStudyPlanItems: Flow<List<StudyPlanItem>> = studyPlanDao.getAllStudyPlanItems()

    suspend fun insertStudyPlanItem(item: StudyPlanItem) {
        studyPlanDao.insertStudyPlanItem(item)
    }

    suspend fun insertStudyPlanItems(items: List<StudyPlanItem>) {
        studyPlanDao.insertStudyPlanItems(items)
    }

    suspend fun updateStudyPlanCompletion(id: Int, completed: Boolean) {
        studyPlanDao.updateCompletion(id, completed)
    }

    suspend fun deleteStudyPlanItem(id: Int) {
        studyPlanDao.deleteStudyPlanItem(id)
    }

    suspend fun clearAllStudyPlan() {
        studyPlanDao.clearAll()
    }

    fun getForumPostsBySubject(subject: String): Flow<List<ForumPost>> {
        return forumDao.getForumPostsBySubject(subject)
    }

    suspend fun insertForumPost(post: ForumPost) {
        forumDao.insertForumPost(post)
    }

    suspend fun clearAllForumPosts() {
        forumDao.clearAll()
    }

    fun getHandoutsBySubject(subject: String): Flow<List<Handout>> {
        return handoutDao.getHandoutsBySubject(subject)
    }

    fun getQuestionsBySubject(subject: String): Flow<List<Question>> {
        return questionDao.getQuestionsBySubject(subject)
    }

    suspend fun insertHandout(handout: Handout) {
        handoutDao.insertHandout(handout)
    }

    suspend fun insertHandouts(handouts: List<Handout>) {
        handoutDao.insertHandouts(handouts)
    }

    suspend fun deleteHandout(id: Int) {
        handoutDao.deleteHandout(id)
    }

    suspend fun clearAllHandouts() {
        handoutDao.clearAll()
    }

    suspend fun insertQuestion(question: Question) {
        questionDao.insertQuestion(question)
    }

    suspend fun insertQuestions(questions: List<Question>) {
        questionDao.insertQuestions(questions)
    }

    suspend fun deleteQuestion(id: Int) {
        questionDao.deleteQuestion(id)
    }

    suspend fun clearAllQuestions() {
        questionDao.clearAll()
    }

    suspend fun updateQuizStats(stats: QuizStats) {
        quizStatsDao.insertQuizStats(stats)
    }

    suspend fun resetQuizStats() {
        quizStatsDao.clearAll()
        quizStatsDao.insertQuizStats(QuizStats(id = 1, correctCount = 0, totalAnswered = 0))
    }
}
