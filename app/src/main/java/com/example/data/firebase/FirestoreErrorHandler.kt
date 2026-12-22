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

    if (BuildConfig.DEBUG) {
        val codeLabel = (rootError as? FirebaseFirestoreException)?.code?.name ?: rootError::class.java.simpleName
        Log.e("FirestoreError", "Firestore ${operationType.value} failed ($codeLabel) on ${path ?: "<unknown>"}")
    }
    return "Request could not be completed. Please check your permissions and connection."
}
