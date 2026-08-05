package com.android.finance.vault.auth

import android.content.Context
import android.content.Intent
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.android.finance.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.services.drive.DriveScopes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveAuthManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val driveScope = Scope(DriveScopes.DRIVE_FILE)
    private val auth = FirebaseAuth.getInstance()
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "safe_vault_auth",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    val signInClient: GoogleSignInClient
        get() = GoogleSignIn.getClient(context, signInOptions())

    fun signInIntent(): Intent = signInClient.signInIntent

    fun currentAccount(): GoogleSignInAccount? {
        val account = GoogleSignIn.getLastSignedInAccount(context)
        return if (account != null && GoogleSignIn.hasPermissions(account, driveScope)) account else null
    }

    fun currentFirebaseUid(): String? = auth.currentUser?.uid

    suspend fun handleSignInResult(data: Intent?): GoogleSignInAccount {
        val account = GoogleSignIn.getSignedInAccountFromIntent(data).await()
        if (!GoogleSignIn.hasPermissions(account, driveScope)) {
            throw IllegalStateException("Google Drive permission was not granted.")
        }
        val token = account.idToken ?: throw IllegalStateException("Missing Google ID token.")
        auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
        persistAccount(account)
        return account
    }

    suspend fun signOut() {
        signInClient.signOut().await()
        auth.signOut()
        prefs.edit().clear().apply()
    }

    fun requireAccount(): GoogleSignInAccount {
        return currentAccount() ?: throw IllegalStateException("Sign in to Google Drive to open Safe Vault.")
    }

    private fun persistAccount(account: GoogleSignInAccount) {
        prefs.edit()
            .putString(KEY_ACCOUNT_NAME, account.email)
            .putString(KEY_ACCOUNT_ID, account.id)
            .apply()
    }

    private fun signInOptions(): GoogleSignInOptions {
        return GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestScopes(driveScope)
            .build()
    }

    private companion object {
        const val KEY_ACCOUNT_NAME = "account_name"
        const val KEY_ACCOUNT_ID = "account_id"
    }
}
