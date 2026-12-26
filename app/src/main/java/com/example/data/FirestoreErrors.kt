package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
  CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(
  exception: Exception,
  operationType: OperationType,
  path: String?,
  auth: FirebaseAuth = Firebase.auth,
) {
  val user = auth.currentUser
  val providers = JSONArray()
  user?.providerData?.forEach { info ->
    providers.put(
      JSONObject().apply {
        put("providerId", info.providerId)
        put("displayName", info.displayName)
        put("email", info.email)
        put("photoUrl", info.photoUrl?.toString())
      }
    )
  }

  val payload = JSONObject().apply {
    put("error", exception.message ?: exception.toString())
    put("code", (exception as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN")
    put("operationType", operationType.name)
    put("path", path ?: JSONObject.NULL)
    put(
      "authInfo",
      JSONObject().apply {
        put("userId", user?.uid ?: JSONObject.NULL)
        put("email", user?.email ?: JSONObject.NULL)
        put("emailVerified", user?.isEmailVerified ?: false)
        put("isAnonymous", user?.isAnonymous ?: false)
        put("tenantId", user?.tenantId ?: JSONObject.NULL)
        put("providerInfo", providers)
      }
    )
  }
  Log.e("FirestoreError", payload.toString(), exception)
}

fun friendlyFirestoreMessage(throwable: Throwable): String {
  val fs = generateSequence(throwable) { it.cause }
    .filterIsInstance<FirebaseFirestoreException>()
    .firstOrNull()
  return when (fs?.code) {
    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
      "Permission denied. Make sure you are signed in with your authorized Google account."
    FirebaseFirestoreException.Code.UNAVAILABLE ->
      "Cannot reach Firestore right now. Check your connection and try again."
    FirebaseFirestoreException.Code.INVALID_ARGUMENT ->
      "Some fields are invalid or exceed length limits. Please review and try again."
    FirebaseFirestoreException.Code.NOT_FOUND ->
      "This record no longer exists."
    else -> fs?.localizedMessage ?: throwable.localizedMessage ?: "Something went wrong."
  }
}
