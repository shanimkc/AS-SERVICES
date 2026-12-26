package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
  trySend(currentUser)
  val listener = FirebaseAuth.AuthStateListener { auth ->
    trySend(auth.currentUser)
  }
  addAuthStateListener(listener)
  awaitClose { removeAuthStateListener(listener) }
}

sealed interface GoogleAuthResult {
  data object Success : GoogleAuthResult
  data object Cancelled : GoogleAuthResult
  data object NoSavedCredential : GoogleAuthResult
  data class Error(val message: String) : GoogleAuthResult
}

object GoogleAuthHelper {
  private const val TAG = "Auth"

  private suspend fun exchangeGoogleCredential(
    result: GetCredentialResponse,
    auth: FirebaseAuth = Firebase.auth,
  ): GoogleAuthResult {
    val credential = result.credential
    if (credential is CustomCredential &&
      credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      return try {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        auth.signInWithCredential(firebaseCredential).await()
        GoogleAuthResult.Success
      } catch (e: GoogleIdTokenParsingException) {
        Log.e(TAG, "Failed to parse Google ID token", e)
        GoogleAuthResult.Error("Invalid Google credential received.")
      }
    }
    return GoogleAuthResult.Error("Unsupported credential type returned.")
  }

  suspend fun attemptAutoSignIn(context: Context): GoogleAuthResult {
    if (Firebase.auth.currentUser != null) return GoogleAuthResult.Success
    val activity = context.findActivity() ?: return GoogleAuthResult.NoSavedCredential
    val serverClientId = context.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(activity)

    val googleIdOption = GetGoogleIdOption.Builder()
      .setFilterByAuthorizedAccounts(true)
      .setAutoSelectEnabled(true)
      .setServerClientId(serverClientId)
      .build()

    val request = GetCredentialRequest.Builder()
      .addCredentialOption(googleIdOption)
      .build()

    return try {
      val result = credentialManager.getCredential(activity, request)
      exchangeGoogleCredential(result)
    } catch (e: NoCredentialException) {
      Log.i(TAG, "No authorized Google account for silent sign-in")
      GoogleAuthResult.NoSavedCredential
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "Silent sign-in cancelled", e)
      GoogleAuthResult.Cancelled
    } catch (e: CancellationException) {
      throw e
    } catch (e: GetCredentialException) {
      Log.w(TAG, "Silent sign-in unavailable: ${e.message}")
      GoogleAuthResult.NoSavedCredential
    } catch (e: Exception) {
      Log.e(TAG, "Unexpected silent sign-in error", e)
      GoogleAuthResult.NoSavedCredential
    }
  }

  suspend fun signInWithGoogle(context: Context): GoogleAuthResult {
    val activity = context.findActivity()
      ?: return GoogleAuthResult.Error("Unable to access screen for Google Sign-In.")
    val serverClientId = context.getString(R.string.default_web_client_id)
    val credentialManager = CredentialManager.create(activity)

    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId)
      .build()

    val request = GetCredentialRequest.Builder()
      .addCredentialOption(signInOption)
      .build()

    return try {
      val result = credentialManager.getCredential(activity, request)
      exchangeGoogleCredential(result)
    } catch (e: GetCredentialCancellationException) {
      Log.w(TAG, "User cancelled Google Sign-In", e)
      GoogleAuthResult.Cancelled
    } catch (e: NoCredentialException) {
      Log.w(TAG, "No Google account available on device", e)
      GoogleAuthResult.Error("No Google account found on this device. Add one in Settings to continue.")
    } catch (e: CancellationException) {
      throw e
    } catch (e: GetCredentialException) {
      Log.e(TAG, "CredentialManager sign-in failed", e)
      GoogleAuthResult.Error(e.errorMessage?.toString() ?: "Google Sign-In failed. Please try again.")
    } catch (e: Exception) {
      Log.e(TAG, "Firebase sign-in failed", e)
      GoogleAuthResult.Error(e.localizedMessage ?: "Sign-in failed. Please try again.")
    }
  }

  suspend fun signOut(context: Context) {
    withContext(NonCancellable) {
      try {
        CredentialManager.create(context.applicationContext)
          .clearCredentialState(ClearCredentialStateRequest())
      } catch (e: ClearCredentialException) {
        Log.w(TAG, "Failed to clear credential state", e)
      } catch (e: Exception) {
        Log.w(TAG, "Credential clear warning", e)
      }
      Firebase.auth.signOut()
    }
  }
}
