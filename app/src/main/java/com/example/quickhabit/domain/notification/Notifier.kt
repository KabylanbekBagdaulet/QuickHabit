package com.example.quickhabit.domain.notification

interface Notifier {
    fun showTimerFinished(habitName: String): Boolean
    fun showPush(title: String, body: String): Boolean
}
