package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_materials")
data class StudyMaterial(
    @PrimaryKey
    val id: String,
    val title: String,
    val type: String, // "QUESTION_PAPER", "SAMPLE_PAPER", "IMPORTANT_QUESTION", "VIDEO_TUTORIAL"
    val classLevel: Int, // 6 to 12
    val subject: String, // "Mathematics", "Physics", "Chemistry", "Biology", "Science", "English"
    val year: Int? = null,
    val fileSize: String = "2.4 MB",
    val videoDuration: String? = null,
    val videoUrl: String? = null,
    val isSaved: Boolean = false,
    val downloadProgress: Float = 0.0f // 0f means not downloaded, 1f means fully saved/downloaded offline
)
