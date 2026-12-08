package com.chikara.jetpackcomposeseries.feature.auth.data.remote

import com.chikara.jetpackcomposeseries.feature.auth.domain.model.AuthUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseAuthRemoteDataSource(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun getCurrentUser(): AuthUser? = firebaseAuth.currentUser?.toDomain()

    suspend fun signIn(email: String, password: String): AuthUser =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser?.toDomain()
                        if (user != null) {
                            continuation.resume(user)
                        } else {
                            continuation.resumeWithException(IllegalStateException("Signed-in user is null"))
                        }
                    } else {
                        continuation.resumeWithException(
                            task.exception ?: IllegalStateException("Authentication failed")
                        )
                    }
                }
        }

    suspend fun signUp(email: String, password: String): AuthUser =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (!continuation.isActive) return@addOnCompleteListener
                    if (task.isSuccessful) {
                        val user = firebaseAuth.currentUser?.toDomain()
                        if (user != null) {
                            continuation.resume(user)
                        } else {
                            continuation.resumeWithException(IllegalStateException("Created user is null"))
                        }
                    } else {
                        continuation.resumeWithException(
                            task.exception ?: IllegalStateException("Registration failed")
                        )
                    }
                }
        }

    fun signOut() {
        firebaseAuth.signOut()
    }

    private fun FirebaseUser.toDomain(): AuthUser = AuthUser(
        uid = uid,
        email = email
    )
}
