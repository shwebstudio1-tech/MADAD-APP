package com.example.data.firebase

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val code = (rootError as? FirebaseFirestoreException)?.code
    if (BuildConfig.DEBUG) {
        val codeLabel = code?.name ?: rootError::class.java.simpleName
        Log.e("FirestoreError", "Firestore ${operationType.value} failed ($codeLabel) on ${path ?: "<unknown>"}")
    }
    return when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
            "Please sign in with a verified account to perform this action."
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
            "Connection issue. Please check your internet and try again."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "The requested record could not be found."
        FirebaseFirestoreException.Code.ALREADY_EXISTS ->
            "This request has already been submitted."
        FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
            "Action could not be completed. Please refresh and try again."
        else ->
            "Request could not be completed. Please check your connection and try again."
    }
}
