package com.example.quickhabit.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

class AnalyticsTracker(private val analytics: FirebaseAnalytics) {

    fun habitCreated(nameLength: Int) {
        analytics.logEvent("habit_created", Bundle().apply {
            putInt("name_length", nameLength)
        })
    }

    fun habitCompleted(habitId: String) {
        analytics.logEvent("habit_completed", Bundle().apply {
            putString("habit_id", habitId)
        })
    }

    fun screenView(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        })
    }
}
