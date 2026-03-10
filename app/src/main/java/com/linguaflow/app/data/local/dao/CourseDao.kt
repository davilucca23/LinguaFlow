package com.linguaflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.linguaflow.app.data.local.entity.CourseEntity
import com.linguaflow.app.data.local.entity.UnitEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Course operations.
 */
@Dao
interface CourseDao {

    @Query("SELECT * FROM courses WHERE languageCode = :languageCode AND fromLanguageCode = :fromLanguageCode")
    fun getCourses(languageCode: String, fromLanguageCode: String): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :courseId")
    fun getCourseById(courseId: String): Flow<CourseEntity?>

    @Query("SELECT * FROM courses WHERE languageCode = :languageCode ORDER BY difficulty ASC LIMIT 1")
    fun getRecommendedCourse(languageCode: String): Flow<CourseEntity?>

    @Query("SELECT * FROM courses WHERE isDownloaded = 1")
    fun getDownloadedCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<CourseEntity>)

    @Query("UPDATE courses SET isDownloaded = :isDownloaded WHERE id = :courseId")
    suspend fun updateDownloadStatus(courseId: String, isDownloaded: Boolean)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourse(courseId: String)

    // Units
    @Query("SELECT * FROM units WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun getUnitsForCourse(courseId: String): Flow<List<UnitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity>)

    @Query("DELETE FROM units WHERE courseId = :courseId")
    suspend fun deleteUnitsForCourse(courseId: String)

    @Transaction
    suspend fun insertCourseWithUnits(course: CourseEntity, units: List<UnitEntity>) {
        insertCourse(course)
        insertUnits(units)
    }
}
