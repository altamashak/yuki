package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val wireName: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun buildStructuredLog(
        error: Throwable,
        operationType: OperationType,
        path: String?
    ): String {
        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val providerData = JSONArray()
        currentUser?.providerData?.forEach { info ->
            providerData.put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("displayName", info.displayName ?: JSONObject.NULL)
                    put("email", info.email ?: JSONObject.NULL)
                    put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
                }
            )
        }

        val authInfo = JSONObject().apply {
            put("userId", currentUser?.uid ?: JSONObject.NULL)
            put("email", currentUser?.email ?: JSONObject.NULL)
            put("emailVerified", currentUser?.isEmailVerified ?: false)
            put("isAnonymous", currentUser?.isAnonymous ?: false)
            put("tenantId", currentUser?.tenantId ?: JSONObject.NULL)
            put("providerInfo", providerData)
        }

        return JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.wireName)
            put("path", path ?: JSONObject.NULL)
            put("authInfo", authInfo)
        }.toString()
    }

    fun logFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?
    ): String {
        val json = buildStructuredLog(error, operationType, path)
        Log.e(TAG, "Firestore Error: $json", error)
        return json
    }

    fun handleFirestoreError(
        error: Throwable,
        operationType: OperationType,
        path: String?
    ): Nothing {
        val json = logFirestoreError(error, operationType, path)
        throw RuntimeException("Firestore Error: $json", error)
    }
}
