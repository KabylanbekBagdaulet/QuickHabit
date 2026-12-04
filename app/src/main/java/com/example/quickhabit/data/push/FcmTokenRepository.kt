package com.example.quickhabit.data.push

import android.util.Log
import com.example.quickhabit.domain.repository.PushTokenRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

// Хранит FCM-токен устройства в users/{uid}.fcmToken
class FcmTokenRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : PushTokenRepository {

    override suspend fun saveCurrentToken() {
        try {
            save(messaging.token.await())
        } catch (e: Exception) {
            Log.e("FcmTokenRepository", "could not get token", e)
        }
    }

    override suspend fun save(token: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.e("FcmTokenRepository", "could not save token", e)
        }
    }

    // При выходе убираем токен, чтобы пуши этого аккаунта не шли на чужой телефон
    override suspend fun clear() {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("users").document(uid)
                .update("fcmToken", FieldValue.delete())
                .await()
        } catch (e: Exception) {
            Log.e("FcmTokenRepository", "could not clear token", e)
        }
    }
}
