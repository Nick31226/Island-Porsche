package com.dynamicisland.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.dynamicisland.app.data.IslandStateHolder
import com.dynamicisland.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application создаётся при старте любого компонента процесса (сервис, слушатель уведомлений,
 * ресивер). Поэтому настройки попадают в общее состояние ещё до того, как что-либо нарисовано.
 */
class IslandApp : Application() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        createChannel()
        val repo = SettingsRepository(this)
        scope.launch {
            repo.flow.collect { IslandStateHolder.settings.value = it }
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.channel_desc)
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "island_fgs"
    }
}
