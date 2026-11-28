package com.example.medication.core.push

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/** Token de Firebase de este teléfono (null si no hay Google Play Services o no hay internet). */
@Singleton
class FcmTokenProvider @Inject constructor() {

    suspend fun currentToken(): String? = try {
        suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (continuation.isActive) continuation.resume(task.result.takeIf { task.isSuccessful })
            }
        }
    } catch (e: Exception) {
        null
    }
}
