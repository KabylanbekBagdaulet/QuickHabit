package com.example.quickhabit.push

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class PushTokenSaver(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) {

    suspend fun saveCurrentToken() {
        try {
            val token = messaging.token.await()
            save(token)
        } catch (e: Exception) {
            Log.e("PushTokenSaver", "could not get token", e)
        }
    }

    suspend fun save(token: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("users")
                .document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.e("PushTokenSaver", "could not save token", e)
        }
    }
}
