package com.example.quickhabit.data.push

import com.example.quickhabit.domain.notification.Notifier
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

// Сервис создаёт Android, поэтому зависимости берём через inject()
class PushService : FirebaseMessagingService() {

    private val tokens: PushTokenRepository by inject()
    private val notifier: Notifier by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        scope.launch { tokens.save(token) }
    }

    // Приложение открыто: показываем уведомление сами. В фоне его показывает система
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "QuickHabit"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        notifier.showPush(title, body)
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
