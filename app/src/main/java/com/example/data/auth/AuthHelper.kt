package com.example.data.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.security.MessageDigest
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference

private const val AUTH_TAG = "Auth"
private val activeAutoSignInJob = AtomicReference<Job?>(null)

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    trySend(currentUser)
    awaitClose { removeAuthStateListener(listener) }
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    if (resId == 0) return null
    return runCatching { context.getString(resId) }
        .getOrNull()
        ?.trim()
        ?.takeIf { it.isNotEmpty() && !it.startsWith("YOUR_") }
}

fun isFirebaseConfigured(context: Context): Boolean =
    isFirebaseInitialized(context) && resolveDefaultWebClientId(context) != null

/** Returns the SHA-1 signing certificate fingerprint (AA:BB:...) of the currently installed APK. */
fun getAppSigningSha1(context: Context): String? = runCatching {
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        val signingInfo = pkgInfo.signingInfo ?: return@runCatching null
        val certs = if (signingInfo.hasMultipleSigners()) {
            signingInfo.apkContentsSigners
        } else {
            signingInfo.signingCertificateHistory
        }
        certs?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        pkgInfo.signatures?.firstOrNull()?.toByteArray()
    } ?: return@runCatching null

    val digest = MessageDigest.getInstance("SHA-1").digest(sigBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

private fun isFirebaseInitialized(context: Context): Boolean {
    return runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (!isFirebaseInitialized(context)) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val activity = findActivity(context)
    if (activity == null) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    val job = scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (signInFirebaseWithCredential(cred)) {
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(AUTH_TAG, "Silent auto sign-in skipped: ${e.javaClass.simpleName}: ${e.message}")
            onUnauthenticated()
        }
    }
    activeAutoSignInJob.getAndSet(job)?.cancel()
    job.invokeOnCompletion { activeAutoSignInJob.compareAndSet(job, null) }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    // Cancel any in-flight silent auto-sign-in so two Credential Manager sheets never collide.
    activeAutoSignInJob.getAndSet(null)?.cancel()

    if (!isFirebaseInitialized(context)) {
        onAuthError(
            "Firebase config (google-services.json) is missing in this APK. " +
                "Download the APK from AI Studio (or add GOOGLE_SERVICES_JSON_BASE64 + DEBUG_KEYSTORE_BASE64 in GitHub Secrets), or tap Continue Offline below."
        )
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null) {
        onAuthError(
            "Google Sign-In Web Client ID (default_web_client_id) is missing in this build. " +
                "Check google-services.json or use Continue Offline below."
        )
        return
    }
    val activity = findActivity(context)
    if (activity == null) {
        onAuthError("Unable to open Google Sign-In screen. Please restart the app and try again.")
        return
    }

    scope.launch {
        try {
            val cred = requestInteractiveGoogleCredential(activity, credentialManager, clientId)
            if (signInFirebaseWithCredential(cred)) {
                onAuthSuccess()
            } else {
                onAuthError("Unexpected Google credential type received. Please try again.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            val raw = e.message.orEmpty()
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: $raw", e)
            val lower = raw.lowercase()
            if ("28444" in raw || "developer" in lower || "sha-1" in lower || "reauth" in lower) {
                onAuthError(formatGoogleSignInError(e, getAppSigningSha1(context)))
            } else {
                onAuthCancelled()
                onAuthError(
                    buildSha1HintMessage(
                        "Account select karne ke baad sign-in cancel/block ho gaya. " +
                            "Agar aap GitHub se bana Debug APK use kar rahe hain, to is APK ka SHA-1 Firebase Console mein add karna zaroori hai.",
                        getAppSigningSha1(context)
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(AUTH_TAG, "Google Sign-In failed (${e.javaClass.simpleName})", e)
            onAuthError(formatGoogleSignInError(e, getAppSigningSha1(context)))
        }
    }
}

/**
 * Keeps strictly ONE credential option per GetCredentialRequest for Android 16 (API 36) safety.
 * Primary path uses GetSignInWithGoogleOption; if the device reports NoCredentialException or
 * GetCredentialUnsupportedException, retries once with an interactive all-accounts GetGoogleIdOption.
 */
private suspend fun requestInteractiveGoogleCredential(
    activity: Activity,
    credentialManager: CredentialManager,
    clientId: String
): Credential {
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return try {
        credentialManager.getCredential(activity, primaryRequest).credential
    } catch (e: NoCredentialException) {
        Log.w(AUTH_TAG, "Primary Sign-In button reported NoCredentialException; retrying with GetGoogleIdOption", e)
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        credentialManager.getCredential(activity, fallbackRequest).credential
    } catch (e: GetCredentialUnsupportedException) {
        Log.w(AUTH_TAG, "Primary Sign-In button unsupported; retrying with GetGoogleIdOption", e)
        val fallbackOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        credentialManager.getCredential(activity, fallbackRequest).credential
    }
}

private suspend fun signInFirebaseWithCredential(cred: Credential): Boolean {
    if (cred !is CustomCredential || cred.type != TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        return false
    }
    val idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
    if (idToken.isBlank()) return false
    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    return true
}

private fun buildSha1HintMessage(base: String, sha1: String?): String =
    if (!sha1.isNullOrBlank()) "$base\n\nIs APK ka SHA-1: $sha1" else base

private fun formatGoogleSignInError(e: Exception, sha1: String? = null): String {
    val raw = e.message.orEmpty()
    val lower = raw.lowercase()
    return when {
        e is FirebaseNetworkException || "network" in lower || "timeout" in lower || "unable to resolve host" in lower ->
            "Internet connection nahi hai ya slow hai. Network check karke dobara try karo, ya Continue Offline use karo."
        "28444" in raw || "developer console is not set up" in lower || "developer_error" in lower || "sha-1" in lower || "apiexception: 10" in lower || "16:" in raw ->
            buildSha1HintMessage(
                "Is APK ka signing certificate (SHA-1) Firebase Console mein registered nahi hai. Niche 'Copy SHA-1' dabakar Firebase Console > Project Settings > Android App mein add karein, ya abhi 'Continue Offline' dabayein.",
                sha1
            )
        e is NoCredentialException || "cannot find a matching credential" in lower ->
            "Is phone par koi Google account ready nahi mila. Phone Settings > Accounts mein Google account add karke retry karo, ya Continue Offline dabao."
        e is GetCredentialProviderConfigurationException || e is GetCredentialUnsupportedException ->
            "Google Play Services Credential Manager ready nahi hai. Play Store se Google Play Services update karo, ya Continue Offline use karo."
        e is GetCredentialInterruptedException ->
            "Sign-in beech mein ruk gaya. Ek baar aur 'Sign in with Google' dabao."
        e is GoogleIdTokenParsingException ->
            "Google ID token parse nahi ho paaya. Dobara try karo."
        e is FirebaseAuthException && e.errorCode == "ERROR_OPERATION_NOT_ALLOWED" ->
            "Firebase Console mein Google Sign-In provider enabled nahi hai."
        e is GetCredentialException && raw.isNotBlank() ->
            buildSha1HintMessage("Google Sign-In failed: $raw", sha1)
        else ->
            buildSha1HintMessage(
                e.localizedMessage ?: "Google Sign-In failed. Dobara try karo ya Continue Offline use karo.",
                sha1
            )
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    activeAutoSignInJob.getAndSet(null)?.cancel()
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

private tailrec fun findActivity(context: Context): Activity? = when (context) {
    is Activity -> context
    is ContextWrapper -> findActivity(context.baseContext)
    else -> null
}
