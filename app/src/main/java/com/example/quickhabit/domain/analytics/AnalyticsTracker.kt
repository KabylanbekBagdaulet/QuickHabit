package com.example.quickhabit.domain.analytics

interface AnalyticsTracker {
    fun habitCreated(nameLength: Int)
    fun habitCompleted(habitId: String)
    fun screenView(screenName: String)
}
