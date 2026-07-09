package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HandoutDao {
    @Query("SELECT * FROM handouts ORDER BY timestamp DESC")
    fun getAllHandouts(): Flow<List<Handout>>

    @Query("SELECT * FROM handouts WHERE subjectArea = :subjectArea ORDER BY timestamp DESC")
    fun getHandoutsBySubject(subjectArea: String): Flow<List<Handout>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandout(handout: Handout)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHandouts(handouts: List<Handout>)

    @Query("DELETE FROM handouts WHERE id = :id")
    suspend fun deleteHandout(id: Int)

    @Query("DELETE FROM handouts")
    suspend fun clearAll()
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY timestamp DESC")
    fun getAllQuestions(): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE subjectArea = :subjectArea ORDER BY timestamp DESC")
    fun getQuestionsBySubject(subjectArea: String): Flow<List<Question>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteQuestion(id: Int)

    @Query("DELETE FROM questions")
    suspend fun clearAll()
}

@Dao
interface QuizStatsDao {
    @Query("SELECT * FROM quiz_stats WHERE id = 1")
    fun getQuizStats(): Flow<QuizStats?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizStats(stats: QuizStats)

    @Query("DELETE FROM quiz_stats")
    suspend fun clearAll()
}

@Dao
interface ForumDao {
    @Query("SELECT * FROM forum_posts ORDER BY timestamp ASC")
    fun getAllForumPosts(): Flow<List<ForumPost>>

    @Query("SELECT * FROM forum_posts WHERE subjectArea = :subjectArea ORDER BY timestamp ASC")
    fun getForumPostsBySubject(subjectArea: String): Flow<List<ForumPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumPost(post: ForumPost)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertForumPosts(posts: List<ForumPost>)

    @Query("DELETE FROM forum_posts")
    suspend fun clearAll()
}

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM study_plan ORDER BY id ASC")
    fun getAllStudyPlanItems(): Flow<List<StudyPlanItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlanItem(item: StudyPlanItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyPlanItems(items: List<StudyPlanItem>)

    @Query("UPDATE study_plan SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompletion(id: Int, completed: Boolean)

    @Query("DELETE FROM study_plan WHERE id = :id")
    suspend fun deleteStudyPlanItem(id: Int)

    @Query("DELETE FROM study_plan")
    suspend fun clearAll()
}

