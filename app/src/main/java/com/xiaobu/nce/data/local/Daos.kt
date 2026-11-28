package com.xiaobu.nce.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM lesson_progress")
    fun observeAll(): Flow<List<LessonProgress>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    fun observeOne(lessonId: String): Flow<LessonProgress?>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun get(lessonId: String): LessonProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: LessonProgress)

    @Query("DELETE FROM lesson_progress")
    suspend fun clear()
}

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorite ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Favorite>>

    @Query("SELECT COUNT(*) FROM favorite WHERE refType = :type AND refId = :refId")
    suspend fun exists(type: String, refId: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: Favorite): Long

    @Query("DELETE FROM favorite WHERE refType = :type AND refId = :refId")
    suspend fun remove(type: String, refId: String)

    @Query("DELETE FROM favorite WHERE id = :id")
    suspend fun removeById(id: Long)

    @Query("DELETE FROM favorite")
    suspend fun clear()
}

@Dao
interface NoteDao {

    @Query("SELECT * FROM note ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<Note>>

    @Query("SELECT * FROM note WHERE lessonId = :lessonId ORDER BY updatedAt DESC")
    fun observeByLesson(lessonId: String): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: Note): Long

    @Query("DELETE FROM note WHERE id = :id")
    suspend fun remove(id: Long)

    @Query("DELETE FROM note")
    suspend fun clear()
}

@Dao
interface StudyDayDao {

    @Query("SELECT * FROM study_day ORDER BY dayKey DESC")
    fun observeAll(): Flow<List<StudyDay>>

    @Query("UPDATE study_day SET seconds = seconds + :seconds, lessons = lessons + :lessons WHERE dayKey = :dayKey")
    suspend fun bump(dayKey: String, seconds: Long, lessons: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(day: StudyDay)

    @Query("DELETE FROM study_day")
    suspend fun clear()
}
