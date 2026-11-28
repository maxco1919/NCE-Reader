package com.xiaobu.nce

import android.app.Application
import android.content.Context
import com.xiaobu.nce.audio.AudioController
import com.xiaobu.nce.data.local.AppDatabase
import com.xiaobu.nce.data.prefs.UserPrefs
import com.xiaobu.nce.data.repo.CourseRepository
import com.xiaobu.nce.data.repo.StudyRepository

/**
 * 极简依赖容器（不引入 Hilt，方便阅读与替换）。
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = AppDatabase.get(appContext)

    val courseRepository = CourseRepository(appContext)

    val studyRepository = StudyRepository(
        progressDao = database.progressDao(),
        favoriteDao = database.favoriteDao(),
        noteDao = database.noteDao(),
        studyDayDao = database.studyDayDao()
    )

    val userPrefs = UserPrefs(appContext)
    val audioController = AudioController(appContext)
}

class NceApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

val Context.nceApp: NceApp
    get() = applicationContext as NceApp
