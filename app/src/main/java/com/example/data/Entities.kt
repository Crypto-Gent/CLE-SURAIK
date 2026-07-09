package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "handouts")
data class Handout(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectArea: String, // e.g. "Criminal Law", "Law Enforcement", etc.
    val title: String,
    val content: String,
    val source: String = "Official CLE Syllabus",
    val timestamp: Long = System.currentTimeMillis(),
    val subTopic: String = "General Review" // Added field to separate subtopics
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectArea: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String, // "A", "B", "C", or "D"
    val explanation: String,
    val source: String = "Jayhad Inog Suraik",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quiz_stats")
data class QuizStats(
    @PrimaryKey val id: Int = 1,
    val correctCount: Int = 0,
    val totalAnswered: Int = 0
)

@Entity(tableName = "study_plan")
data class StudyPlanItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayName: String, // "Day 1", "Day 2", etc. or "Custom Task"
    val subjectArea: String, // "Criminal Law", etc.
    val topicTitle: String,
    val taskDescription: String,
    val isCompleted: Boolean = false,
    val isCustom: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "forum_posts")
data class ForumPost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectArea: String, // "General", "Criminal Law", etc.
    val username: String,
    val avatarColor: Int, // Packed ARGB color representation for peer avatars
    val messageText: String,
    val isUser: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    
    // Interactive Multiple-Choice Question attributes
    val isQuestion: Boolean = false,
    val optionA: String? = null,
    val optionB: String? = null,
    val optionC: String? = null,
    val optionD: String? = null,
    val correctOption: String? = null, // "A", "B", "C", "D"
    val explanation: String? = null,
    val selectedOptionByUser: String? = null // Persisted choice when the user votes on a peer's question
)

