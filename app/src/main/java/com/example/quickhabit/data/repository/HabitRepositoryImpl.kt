package com.example.quickhabit.data.repository

import com.example.quickhabit.domain.model.Habit
import com.example.quickhabit.domain.repository.HabitRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

// R4
// D
class HabitRepositoryImpl(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) : HabitRepository {

    private fun habitsOf(uid: String) = db.collection("users")
        .document(uid)
        .collection("habits")

    private fun requireUid(): String = checkNotNull(auth.currentUser?.uid) { "Not signed in" }

    private fun currentUid(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeHabits(): Flow<List<Habit>> = currentUid().flatMapLatest { uid ->
        if (uid == null) {
            flowOf(emptyList())
        } else {
            habitsOf(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(Habit::class.java) }
        }
    }

    override suspend fun add(name: String) {
        habitsOf(requireUid()).add(Habit(name = name, description = "My own habit")).await()
    }

    override suspend fun setDone(id: String, done: Boolean) {
        habitsOf(requireUid()).document(id).update("doneToday", done).await()
    }

    override suspend fun delete(id: String) {
        habitsOf(requireUid()).document(id).delete().await()
    }
}
