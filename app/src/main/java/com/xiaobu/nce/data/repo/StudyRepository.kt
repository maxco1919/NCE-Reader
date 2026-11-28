package com.xiaobu.nce.data.repo

import com.xiaobu.nce.data.local.Favorite
import com.xiaobu.nce.data.local.FavoriteDao
import com.xiaobu.nce.data.local.LessonProgress
import com.xiaobu.nce.data.local.Note
import com.xiaobu.nce.data.local.NoteDao
import com.xiaobu.nce.data.local.ProgressDao
import com.xiaobu.nce.data.local.StudyDay
import com.xiaobu.nce.data.local.StudyDayDao
import com.xiaobu.nce.util.Dates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * 学习行为仓库：进度、收藏、笔记、每日打卡。
 */
class StudyRepository(
    private val progressDao: ProgressDao,
    private val favoriteDao: FavoriteDao,
    private val noteDao: NoteDao,
    private val studyDayDao: StudyDayDao
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val progress: Flow<List<LessonProgress>> = progressDao.observeAll()
    val favorites: Flow<List<Favorite>> = favoriteDao.observeAll()
    val notes: Flow<List<Note>> = noteDao.observeAll()
    val studyDays: Flow<List<StudyDay>> = studyDayDao.observeAll()

    fun progressOf(lessonId: String): Flow<LessonProgress?> = progressDao.observeOne(lessonId)

    // ---------- 进度 ----------

    suspend fun openLesson(lessonId: String, bookId: String) {
        val existing = progressDao.get(lessonId)
        if (existing == null) {
            progressDao.upsert(
                LessonProgress(
                    lessonId = lessonId,
                    bookId = bookId,
                    status = 1,
                    updatedAt = System.currentTimeMillis()
                )
            )
        } else if (existing.status == 0) {
            progressDao.upsert(
                existing.copy(status = 1, updatedAt = System.currentTimeMillis())
            )
        }
    }

    suspend fun saveLine(lessonId: String, bookId: String, lineIndex: Int, totalLines: Int) {
        val existing = progressDao.get(lessonId) ?: LessonProgress(lessonId, bookId, status = 1)
        val percent = if (totalLines <= 0) 0 else ((lineIndex + 1) * 100 / totalLines).coerceIn(0, 100)
        progressDao.upsert(
            existing.copy(
                lineIndex = lineIndex,
                percent = maxOf(existing.percent, percent),
                status = if (existing.status == 0) 1 else existing.status,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeLesson(lessonId: String, bookId: String) {
        val existing = progressDao.get(lessonId) ?: LessonProgress(lessonId, bookId)
        val now = System.currentTimeMillis()
        progressDao.upsert(
            existing.copy(
                status = 2,
                percent = 100,
                updatedAt = now,
                completedAt = existing.completedAt ?: now
            )
        )
        val today = Dates.todayKey()
        val affected = studyDayDao.bump(today, 0, 1)
        if (affected == 0) studyDayDao.upsert(StudyDay(today, 0, 1))
    }

    /** 页面销毁时结算本次学习时长（不阻塞 UI，独立作用域） */
    fun recordStudyTime(lessonId: String, bookId: String, seconds: Long) {
        if (seconds <= 0) return
        scope.launch {
            val existing = progressDao.get(lessonId) ?: LessonProgress(lessonId, bookId, status = 1)
            progressDao.upsert(
                existing.copy(
                    studySeconds = existing.studySeconds + seconds,
                    updatedAt = System.currentTimeMillis()
                )
            )
            val today = Dates.todayKey()
            val affected = studyDayDao.bump(today, seconds, 0)
            if (affected == 0) studyDayDao.upsert(StudyDay(today, seconds, 0))
        }
    }

    suspend fun clearProgress() {
        progressDao.clear()
        studyDayDao.clear()
    }

    // ---------- 收藏 ----------

    suspend fun isFavorite(refType: String, refId: String): Boolean =
        favoriteDao.exists(refType, refId) > 0

    /** 返回操作后是否处于收藏状态 */
    suspend fun toggleFavorite(favorite: Favorite): Boolean {
        val exists = favoriteDao.exists(favorite.refType, favorite.refId) > 0
        return if (exists) {
            favoriteDao.remove(favorite.refType, favorite.refId)
            false
        } else {
            favoriteDao.insert(favorite)
            true
        }
    }

    suspend fun removeFavorite(id: Long) = favoriteDao.removeById(id)

    // ---------- 笔记 ----------

    suspend fun saveNote(
        noteId: Long,
        lessonId: String,
        bookId: String,
        lessonTitle: String,
        content: String
    ): Long {
        val now = System.currentTimeMillis()
        return noteDao.upsert(
            Note(
                id = noteId,
                lessonId = lessonId,
                bookId = bookId,
                lessonTitle = lessonTitle,
                content = content,
                createdAt = if (noteId == 0L) now else now,
                updatedAt = now
            )
        )
    }

    suspend fun deleteNote(id: Long) = noteDao.remove(id)
}
