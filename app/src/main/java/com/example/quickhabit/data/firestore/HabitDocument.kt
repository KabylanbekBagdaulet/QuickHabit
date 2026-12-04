package com.example.quickhabit.data.firestore

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

// Как привычка хранится в Firestore. Аннотации Firebase живут только здесь, в data
data class HabitDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val streak: Int = 0,
    val reminderTime: String = "09:00",
    val doneToday: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)
