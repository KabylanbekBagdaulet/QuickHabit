package com.example.quickhabit.data.analytics

import android.os.Bundle
import com.example.quickhabit.domain.analytics.AnalyticsTracker
import com.google.firebase.analytics.FirebaseAnalytics

// Личные данные (название привычки, email) не отправляем
class FirebaseAnalyticsTracker(private val analytics: FirebaseAnalytics) : AnalyticsTracker {

    override fun habitCreated(nameLength: Int) {
        analytics.logEvent("habit_created", Bundle().apply { putInt("name_length", nameLength) })
    }

    override fun habitCompleted(habitId: String) {
        analytics.logEvent("habit_completed", Bundle().apply { putString("habit_id", habitId) })
    }

    override fun screenView(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        })
    }
}
