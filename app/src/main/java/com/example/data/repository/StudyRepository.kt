package com.example.data.repository

import com.example.data.local.StudyMaterial
import com.example.data.local.StudyMaterialDao
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

data class LiveClass(
    val id: String,
    val title: String,
    val subject: String,
    val tutor: String,
    val designation: String,
    val classLevel: String, // "Class 10th", "Class 12th", etc.
    val isLive: Boolean,
    val scheduledTime: String,
    val thumbnailGradientIndex: Int
)

class StudyRepository(private val dao: StudyMaterialDao) {

    val allMaterials: Flow<List<StudyMaterial>> = dao.getAllMaterials()
    val savedMaterials: Flow<List<StudyMaterial>> = dao.getSavedMaterials()

    suspend fun checkInits() {
        if (dao.getCount() == 0) {
            val initialList = createSeedData()
            dao.insertMaterials(initialList)
        }
    }

    suspend fun toggleSaved(id: String, isSaved: Boolean) {
        dao.updateSavedState(id, isSaved)
    }

    // Coroutine ticker that simulates downloading, saving it locally when hitting 100%
    suspend fun simulateDownload(id: String, onProgress: (Float) -> Unit) {
        dao.updateDownloadState(id, 0.05f, false)
        for (i in 1..10) {
            delay(250)
            val progress = i * 0.10f
            onProgress(progress)
            dao.updateDownloadState(id, progress, progress >= 1.0f)
        }
    }

    suspend fun deleteDownload(id: String) {
        dao.updateDownloadState(id, 0.0f, false)
    }

    fun getLiveClasses(): List<LiveClass> {
        return listOf(
            LiveClass(
                id = "live-1",
                title = "Electrostatics & Gauss Law: Visual Masterclass",
                subject = "Physics",
                tutor = "Dr. Vikram Aditya",
                designation = "Ex-IIT Professor, 15+ Yrs Exp",
                classLevel = "Class 12th",
                isLive = true,
                scheduledTime = "Now Live",
                thumbnailGradientIndex = 0
            ),
            LiveClass(
                id = "live-2",
                title = "Trigonometric Identities & Complex Equations",
                subject = "Mathematics",
                tutor = "Rajesh Verma (M.Tech)",
                designation = "Math Guru, Author of Math-King",
                classLevel = "Class 11th",
                isLive = true,
                scheduledTime = "Now Live",
                thumbnailGradientIndex = 1
            ),
            LiveClass(
                id = "live-3",
                title = "Carbon and its Compounds: Complete Organic Basics",
                subject = "Chemistry",
                tutor = "Sneha Aggarwal",
                designation = "Organic Chemistry Gold Medalist",
                classLevel = "Class 10th",
                isLive = false,
                scheduledTime = "Today, 5:00 PM (IST)",
                thumbnailGradientIndex = 2
            ),
            LiveClass(
                id = "live-4",
                title = "Linear Equations in Two Variables - Conceptual Prep",
                subject = "Mathematics",
                tutor = "Anand Dev",
                designation = "Board Prep Expert, Class 8-10 Mentor",
                classLevel = "Class 9th",
                isLive = false,
                scheduledTime = "Tomorrow, 11:00 AM (IST)",
                thumbnailGradientIndex = 3
            ),
            LiveClass(
                id = "live-5",
                title = "Photosynthesis & Respiration: Interactive Retentive Runthru",
                subject = "Biology",
                tutor = "Dr. Shalini Roy",
                designation = "PhD in Botany, Harvard Fellow",
                classLevel = "Class 10th",
                isLive = false,
                scheduledTime = "Tomorrow, 3:30 PM (IST)",
                thumbnailGradientIndex = 4
            )
        )
    }

    private fun createSeedData(): List<StudyMaterial> {
        return listOf(
            // Question Papers (Last 10 Years)
            StudyMaterial(
                id = "qp-12-math-2025",
                title = "CBSE Class 12 Board Mathematics Solved Paper 2025",
                type = "QUESTION_PAPER",
                classLevel = 12,
                subject = "Mathematics",
                year = 2025,
                fileSize = "4.2 MB"
            ),
            StudyMaterial(
                id = "qp-12-phys-2024",
                title = "CBSE Class 12 Board Physics Solved Paper 2024",
                type = "QUESTION_PAPER",
                classLevel = 12,
                subject = "Physics",
                year = 2024,
                fileSize = "5.1 MB"
            ),
            StudyMaterial(
                id = "qp-12-chem-2023",
                title = "CBSE Class 12 Chemistry Solved Paper 2023",
                type = "QUESTION_PAPER",
                classLevel = 12,
                subject = "Chemistry",
                year = 2023,
                fileSize = "3.8 MB"
            ),
            StudyMaterial(
                id = "qp-10-sci-2025",
                title = "ICSE Class 10 General Science Original Paper 2025",
                type = "QUESTION_PAPER",
                classLevel = 10,
                subject = "Physics",
                year = 2025,
                fileSize = "3.1 MB"
            ),
            StudyMaterial(
                id = "qp-10-math-2024",
                title = "CBSE Class 10 Board Mathematics Solved Paper 2024",
                type = "QUESTION_PAPER",
                classLevel = 10,
                subject = "Mathematics",
                year = 2024,
                fileSize = "4.0 MB"
            ),
            StudyMaterial(
                id = "qp-8-math-2023",
                title = "Class 8 DAV School Final Mathematics Paper 2023",
                type = "QUESTION_PAPER",
                classLevel = 8,
                subject = "Mathematics",
                year = 2023,
                fileSize = "1.8 MB"
            ),
            StudyMaterial(
                id = "qp-6-sci-2024",
                title = "Class 6 KVS Term End Science Paper 2024",
                type = "QUESTION_PAPER",
                classLevel = 6,
                subject = "Science",
                year = 2024,
                fileSize = "2.1 MB"
            ),

            // Sample Papers
            StudyMaterial(
                id = "sp-12-math-2026",
                title = "Official Class 12 Mathematics Model Sample Paper 2026",
                type = "SAMPLE_PAPER",
                classLevel = 12,
                subject = "Mathematics",
                year = 2026,
                fileSize = "4.5 MB"
            ),
            StudyMaterial(
                id = "sp-12-phys-2026",
                title = "Class 12 Physics Concept-Booster Specimen Paper 2026",
                type = "SAMPLE_PAPER",
                classLevel = 12,
                subject = "Physics",
                year = 2026,
                fileSize = "5.5 MB"
            ),
            StudyMaterial(
                id = "sp-10-math-2026",
                title = "Class 10 Mathematics Standard Official Sample Paper 2026",
                type = "SAMPLE_PAPER",
                classLevel = 10,
                subject = "Mathematics",
                year = 2026,
                fileSize = "3.2 MB"
            ),
            StudyMaterial(
                id = "sp-9-sci-2026",
                title = "Class 9 Science Term-2 Model Sample Paper 2026",
                type = "SAMPLE_PAPER",
                classLevel = 9,
                subject = "Science",
                year = 2026,
                fileSize = "2.9 MB"
            ),
            StudyMaterial(
                id = "sp-7-math-2026",
                title = "Class 7 Mathematics Algebra & Geometry Sample Paper",
                type = "SAMPLE_PAPER",
                classLevel = 7,
                subject = "Mathematics",
                year = 2026,
                fileSize = "1.5 MB"
            ),

            // Important Questions
            StudyMaterial(
                id = "iq-12-math-calc",
                title = "Class 12 Core Calculus High-Yield Board Questions (L5Y)",
                type = "IMPORTANT_QUESTION",
                classLevel = 12,
                subject = "Mathematics",
                fileSize = "1.2 MB"
            ),
            StudyMaterial(
                id = "iq-12-phys-derive",
                title = "Class 12 Physics: Compulsory Lecture Derivations Cheat Sheet",
                type = "IMPORTANT_QUESTION",
                classLevel = 12,
                subject = "Physics",
                fileSize = "2.7 MB"
            ),
            StudyMaterial(
                id = "iq-12-chem-org",
                title = "Class 12 Chemistry Organic Reactions & Conversions Flashcards",
                type = "IMPORTANT_QUESTION",
                classLevel = 12,
                subject = "Chemistry",
                fileSize = "3.1 MB"
            ),
            StudyMaterial(
                id = "iq-10-sci-acid",
                title = "Class 10 Chemistry: Acids, Bases & Salts Core Practical Questions",
                type = "IMPORTANT_QUESTION",
                classLevel = 10,
                subject = "Science",
                fileSize = "1.6 MB"
            ),
            StudyMaterial(
                id = "iq-10-bio-diagrams",
                title = "Class 10 Biology Interactive Diagram Drawing Guides (Board Hot-Pick)",
                type = "IMPORTANT_QUESTION",
                classLevel = 10,
                subject = "Biology",
                fileSize = "4.2 MB"
            ),
            StudyMaterial(
                id = "iq-8-sci-force",
                title = "Class 8 Force and Friction Concept Questions",
                type = "IMPORTANT_QUESTION",
                classLevel = 8,
                subject = "Science",
                fileSize = "1.0 MB"
            ),

            // Video Tutorials (Chapter-wise for better concept retention)
            StudyMaterial(
                id = "vid-12-phys-optics",
                title = "Chapter 9: Wave Optics - Double Slit Interference Visualized",
                type = "VIDEO_TUTORIAL",
                classLevel = 12,
                subject = "Physics",
                videoDuration = "12:45",
                videoUrl = "https://mock-youtube.com/optics-diffraction"
            ),
            StudyMaterial(
                id = "vid-12-math-matrix",
                title = "Chapter 3: Matrices & Linear Space Transformations",
                type = "VIDEO_TUTORIAL",
                classLevel = 12,
                subject = "Mathematics",
                videoDuration = "18:22",
                videoUrl = "https://mock-youtube.com/matrices"
            ),
            StudyMaterial(
                id = "vid-10-phys-light",
                title = "Chapter 10: Light Reflection & Spherical Mirrors Simulation",
                type = "VIDEO_TUTORIAL",
                classLevel = 10,
                subject = "Physics",
                videoDuration = "15:40",
                videoUrl = "https://mock-youtube.com/light-reflection"
            ),
            StudyMaterial(
                id = "vid-10-bio-heart",
                title = "Chapter 6: Human Circulatory System & Heart Chambers 3D Layout",
                type = "VIDEO_TUTORIAL",
                classLevel = 10,
                subject = "Biology",
                videoDuration = "21:05",
                videoUrl = "https://mock-youtube.com/heart-circulatory"
            ),
            StudyMaterial(
                id = "vid-9-math-poly",
                title = "Chapter 2: Polynomials - Factoring Made Extremely Simple",
                type = "VIDEO_TUTORIAL",
                classLevel = 9,
                subject = "Mathematics",
                videoDuration = "14:15",
                videoUrl = "https://mock-youtube.com/polynomials"
            ),
            StudyMaterial(
                id = "vid-8-sci-cell",
                title = "Chapter 8: Cell Structure & Functions - Plant vs Animal Bio Organelles",
                type = "VIDEO_TUTORIAL",
                classLevel = 8,
                subject = "Science",
                videoDuration = "09:55",
                videoUrl = "https://mock-youtube.com/cell-structure"
            )
        )
    }
}
