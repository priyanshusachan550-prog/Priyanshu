package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyMaterialDao {
    @Query("SELECT * FROM study_materials")
    fun getAllMaterials(): Flow<List<StudyMaterial>>

    @Query("SELECT * FROM study_materials WHERE isSaved = 1 OR downloadProgress = 1.0")
    fun getSavedMaterials(): Flow<List<StudyMaterial>>

    @Query("SELECT * FROM study_materials WHERE classLevel = :classLevel AND type = :type")
    fun getMaterialsByFilter(classLevel: Int, type: String): Flow<List<StudyMaterial>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaterials(materials: List<StudyMaterial>)

    @Update
    suspend fun updateMaterial(material: StudyMaterial)

    @Query("UPDATE study_materials SET downloadProgress = :progress, isSaved = :isSaved WHERE id = :id")
    suspend fun updateDownloadState(id: String, progress: Float, isSaved: Boolean)

    @Query("UPDATE study_materials SET isSaved = :isSaved WHERE id = :id")
    suspend fun updateSavedState(id: String, isSaved: Boolean)

    @Query("SELECT COUNT(*) FROM study_materials")
    suspend fun getCount(): Int
}
